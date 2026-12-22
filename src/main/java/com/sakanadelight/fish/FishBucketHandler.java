package com.sakanadelight.fish;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Forces right-clicking a live Cod, Salmon, or Pufferfish with EITHER an empty Bucket OR a Water Bucket
 * to reliably scoop the fish into its Fish Bucket — even underwater where vanilla fluid raycasts or empty buckets fail.
 */
public final class FishBucketHandler {
    private static final double FISH_SCOOP_REACH = 5.0;

    private FishBucketHandler() {
    }

    public static void register() {
        // 1. Direct right-click on a Cod, Salmon, or Pufferfish entity with Bucket or Water Bucket
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (player.isSpectator()) {
                return InteractionResult.PASS;
            }
            ItemStack held = player.getItemInHand(hand);
            if (!isScoopBucket(held) || !isSupportedLiveFish(entity)) {
                return InteractionResult.PASS;
            }
            return scoopFish(player, world, hand, held, (LivingEntity & Bucketable) entity);
        });

        // 2. Fallback item-use raycast before vanilla BucketItem.use() scoops/dumps water over a swimming fish!
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack held = player.getItemInHand(hand);
            if (player.isSpectator() || !isScoopBucket(held)) {
                return InteractionResultHolder.pass(held);
            }
            LivingEntity fish = findLookedAtFish(player);
            if (fish == null) {
                return InteractionResultHolder.pass(held);
            }
            InteractionResult res = scoopFish(player, world, hand, held, (LivingEntity & Bucketable) fish);
            if (res.consumesAction()) {
                return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), world.isClientSide());
            }
            return InteractionResultHolder.pass(held);
        });
    }

    public static boolean isScoopBucket(ItemStack stack) {
        return stack.is(Items.BUCKET) || stack.is(Items.WATER_BUCKET);
    }

    private static boolean isSupportedLiveFish(Entity entity) {
        return entity instanceof Bucketable
                && entity.isAlive()
                && (entity instanceof Cod || entity instanceof Salmon || entity instanceof Pufferfish);
    }

    private static LivingEntity findLookedAtFish(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(FISH_SCOOP_REACH));
        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(FISH_SCOOP_REACH)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                player.level(),
                player,
                eye,
                end,
                searchBox,
                FishBucketHandler::isSupportedLiveFish,
                0.45F
        );
        if (hit != null && hit.getEntity() instanceof LivingEntity living && isSupportedLiveFish(living)) {
            return living;
        }
        return null;
    }

    private static <T extends LivingEntity & Bucketable> InteractionResult scoopFish(
            Player player,
            Level level,
            InteractionHand hand,
            ItemStack heldBucket,
            T fish
    ) {
        fish.playSound(fish.getPickupSound(), 1.0F, 1.0F);
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        ItemStack fishBucket = fish.getBucketItemStack();
        fish.saveToBucketTag(fishBucket);
        ItemStack result = ItemUtils.createFilledResult(heldBucket, player, fishBucket, false);
        player.setItemInHand(hand, result);
        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer, fishBucket);
        }
        fish.discard();
        return InteractionResult.CONSUME;
    }
}
