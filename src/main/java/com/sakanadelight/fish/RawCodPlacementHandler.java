package com.sakanadelight.fish;

import com.sakanadelight.block.JapaneseFeastBlock;
import com.sakanadelight.block.PyramidStackBlock;
import com.sakanadelight.registry.ModBlocks;
import com.sakanadelight.registry.ModItems;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraft.world.level.block.CauldronBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EnchantmentTableBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.SmithingTableBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Allows placing vanilla Raw Cod ({@link Items#COD}) and Raw Salmon ({@link Items#SALMON}) directly into the world
 * as full-size 1:1 head-matched 3D fish blocks that stack into 4-3-2-1 pyramids when right-clicked with more fish.
 * Also supports extracting Gelatinous Salmon Spinal Cord directly by right-clicking while holding Salmon Bones
 * in one hand and a Glass Bottle in the other!
 */
public final class RawCodPlacementHandler {
    private RawCodPlacementHandler() {
    }

    public static void register() {
        // 1. Place Raw Cod or Raw Salmon as full-size 4-3-2-1 pyramid pile blocks
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (player.isSpectator()) {
                return InteractionResult.PASS;
            }
            ItemStack held = player.getItemInHand(hand);
            Block pileBlock;
            if (held.is(Items.COD)) {
                pileBlock = ModBlocks.COD_PILE;
            } else if (held.is(Items.SALMON)) {
                pileBlock = ModBlocks.SALMON_PILE;
            } else {
                return InteractionResult.PASS;
            }

            BlockPos hitPos = hitResult.getBlockPos();
            BlockState clicked = world.getBlockState(hitPos);

            // Let PyramidStackBlock.use() handle stacking onto an existing matching fish pyramid!
            if (clicked.is(pileBlock)) {
                return InteractionResult.PASS;
            }

            // Do not hijack right-clicks on cutting boards, containers, cooking pots, or interactive blocks
            if (!player.isShiftKeyDown() && isInteractiveBlock(world, hitPos, clicked)) {
                return InteractionResult.PASS;
            }

            BlockPos placePos = clicked.canBeReplaced() ? hitPos : hitPos.relative(hitResult.getDirection());
            if (!world.mayInteract(player, placePos)) {
                return InteractionResult.PASS;
            }
            BlockState existing = world.getBlockState(placePos);
            if (!existing.canBeReplaced()) {
                return InteractionResult.PASS;
            }

            FluidState fluid = world.getFluidState(placePos);
            Direction facing = player.getDirection().getOpposite();
            BlockState placed = pileBlock.defaultBlockState()
                    .setValue(PyramidStackBlock.FACING, facing)
                    .setValue(PyramidStackBlock.WATERLOGGED, fluid.getType() == Fluids.WATER)
                    .setValue(PyramidStackBlock.COUNT, 1);

            if (!world.isUnobstructed(placed, placePos, CollisionContext.of(player))) {
                return InteractionResult.PASS;
            }

            if (!world.isClientSide()) {
                world.setBlock(placePos, placed, Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                world.playSound(null, placePos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 0.75F, 0.95F);
            }
            return InteractionResult.sidedSuccess(world.isClientSide());
        });

        // 2. Quick hand-extraction: Right-clicking with a Glass Bottle + Salmon Bones in main/offhand extracts Salmon Spinal Cord!
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (player.isSpectator()) {
                return InteractionResultHolder.pass(player.getItemInHand(hand));
            }
            InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            ItemStack main = player.getItemInHand(hand);
            ItemStack other = player.getItemInHand(otherHand);
            boolean bottleInHand = main.is(Items.GLASS_BOTTLE) && other.is(ModItems.SALMON_BONES);
            boolean bonesInHand = main.is(ModItems.SALMON_BONES) && other.is(Items.GLASS_BOTTLE);
            if (!bottleInHand && !bonesInHand) {
                return InteractionResultHolder.pass(main);
            }
            if (!world.isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    main.shrink(1);
                    other.shrink(1);
                }
                ItemStack cord = new ItemStack(ModItems.SALMON_SPINAL_CORD);
                if (!player.getInventory().add(cord)) {
                    player.drop(cord, false);
                }
                world.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.85F, 1.25F);
                world.playSound(null, player.blockPosition(), SoundEvents.SLIME_SQUISH_SMALL, SoundSource.PLAYERS, 0.55F, 1.15F);
            }
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), world.isClientSide());
        });
    }

    private static boolean isInteractiveBlock(Level level, BlockPos pos, BlockState state) {
        if (state.is(ModBlocks.FISH_CUTTING_BOARD)) {
            return true;
        }
        if (level.getBlockEntity(pos) != null) {
            return true;
        }
        Block block = state.getBlock();
        return block instanceof CraftingTableBlock
                || block instanceof AnvilBlock
                || block instanceof DoorBlock
                || block instanceof TrapDoorBlock
                || block instanceof FenceGateBlock
                || block instanceof ButtonBlock
                || block instanceof LeverBlock
                || block instanceof NoteBlock
                || block instanceof BellBlock
                || block instanceof CakeBlock
                || block instanceof JapaneseFeastBlock
                || block instanceof PyramidStackBlock
                || block instanceof BedBlock
                || block instanceof EnchantmentTableBlock
                || block instanceof GrindstoneBlock
                || block instanceof LoomBlock
                || block instanceof CartographyTableBlock
                || block instanceof SmithingTableBlock
                || block instanceof StonecutterBlock
                || block instanceof ComposterBlock
                || block instanceof CauldronBlock
                || block instanceof FlowerPotBlock
                || block instanceof RespawnAnchorBlock
                || block instanceof CandleBlock;
    }
}
