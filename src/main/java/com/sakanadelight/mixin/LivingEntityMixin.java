package com.sakanadelight.mixin;

import com.sakanadelight.fish.FishKillHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Flags fish mob loot drops when a Cod, Salmon, or Pufferfish is killed with a Sword or Deba Knife
 * so the dropped fish is marked cleanly slain and ready to gut on the Manaita.
 */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Inject(method = "dropFromLootTable", at = @At("HEAD"))
    private void sakana$beginFishLoot(DamageSource damageSource, boolean attackedRecently, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (FishKillHelper.isSupportedFishEntity(self) && FishKillHelper.wasKilledBySword(damageSource.getEntity())) {
            FishKillHelper.SLAIN_DROP.set(Boolean.TRUE);
        }
    }

    @Inject(method = "dropFromLootTable", at = @At("RETURN"))
    private void sakana$endFishLoot(DamageSource damageSource, boolean attackedRecently, CallbackInfo ci) {
        FishKillHelper.SLAIN_DROP.remove();
    }
}
