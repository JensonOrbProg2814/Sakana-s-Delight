package com.sakanadelight.fish;

import com.sakanadelight.item.JapaneseKnifeItem;
import com.sakanadelight.registry.ModTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;

/**
 * Tracks whether a raw Cod, Salmon, or Pufferfish was slain cleanly with a sword (or Deba knife).
 * Cleanly slain fish skip the Ikejime head-strike stage on the Hinoki Manaita.
 */
public final class FishKillHelper {
    public static final String NBT_SLAIN = "SakanaSlain";
    public static final ThreadLocal<Boolean> SLAIN_DROP = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private FishKillHelper() {
    }

    public static boolean isSupportedFishEntity(Entity entity) {
        return entity instanceof Cod || entity instanceof Salmon || entity instanceof Pufferfish;
    }

    public static boolean isSupportedRawFish(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.PUFFERFISH);
    }

    /** A Sword or our heavy Deba Knife counts as a clean dispatching blade when killing fish mobs. */
    public static boolean isDispatchWeapon(ItemStack weapon) {
        if (weapon.isEmpty()) {
            return false;
        }
        return weapon.getItem() instanceof SwordItem
                || (weapon.getItem() instanceof JapaneseKnifeItem knife && knife.isDeba());
    }

    public static boolean isKnife(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.is(ModTags.KNIVES) || stack.is(ModTags.FD_KNIVES);
    }

    public static boolean isSlain(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(NBT_SLAIN);
    }

    public static ItemStack markSlain(ItemStack stack) {
        if (isSupportedRawFish(stack)) {
            stack.getOrCreateTag().putBoolean(NBT_SLAIN, true);
        }
        return stack;
    }

    public static boolean wasKilledBySword(Entity killer) {
        return killer instanceof Player player && isDispatchWeapon(player.getMainHandItem());
    }
}
