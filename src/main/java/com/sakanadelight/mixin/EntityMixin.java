package com.sakanadelight.mixin;

import com.sakanadelight.fish.FishKillHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class EntityMixin {
    @Inject(method = "spawnAtLocation(Lnet/minecraft/world/item/ItemStack;F)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("HEAD"))
    private void sakana$markSlainFishDrop(ItemStack stack, float offsetY, CallbackInfoReturnable<ItemEntity> cir) {
        if (Boolean.TRUE.equals(FishKillHelper.SLAIN_DROP.get()) && FishKillHelper.isSupportedRawFish(stack)) {
            FishKillHelper.markSlain(stack);
        }
    }
}
