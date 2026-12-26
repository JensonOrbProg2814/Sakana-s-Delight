package com.sakanadelight.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * Bottled culinary preparation (such as Paper-Thin Salmon Nasal Cartilage) that naturally cures/pickles
 * over time in inventory until transforming automatically into its finished Japanese delicacy (Hizu-namasu).
 */
public class AgingBottleItem extends Item {
    public static final String TAG_AGE_TICKS = "SakanaAgeTicks";
    /** 2 minutes (2400 ticks) of curing/pickling time to turn into Hizu-namasu. */
    public static final int DEFAULT_CURE_TICKS = 2400;

    private final Supplier<Item> finishedItem;
    private final int cureTicks;
    private final String tooltipKey;
    private final String readyCaptionKey;

    public AgingBottleItem(Properties properties, Supplier<Item> finishedItem, int cureTicks,
                           String tooltipKey, String readyCaptionKey) {
        super(properties);
        this.finishedItem = finishedItem;
        this.cureTicks = Math.max(20, cureTicks);
        this.tooltipKey = tooltipKey;
        this.readyCaptionKey = readyCaptionKey;
    }

    public int cureTicks() {
        return cureTicks;
    }

    public static int getAgeTicks(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getInt(TAG_AGE_TICKS) : 0;
    }

    public static void setAgeTicks(ItemStack stack, int ticks) {
        stack.getOrCreateTag().putInt(TAG_AGE_TICKS, Math.max(0, ticks));
    }

    public static float progress(ItemStack stack, int cureTicks) {
        return Mth.clamp(getAgeTicks(stack) / (float) Math.max(20, cureTicks), 0.0F, 1.0F);
    }

    public float progress(ItemStack stack) {
        return progress(stack, cureTicks);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide() || !(entity instanceof Player player)) {
            return;
        }
        int age = getAgeTicks(stack) + 1;
        if (age >= cureTicks) {
            ItemStack cured = new ItemStack(finishedItem.get(), stack.getCount());
            player.getInventory().setItem(slotId, cured);
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.7F, 1.25F);
            if (readyCaptionKey != null && !readyCaptionKey.isEmpty()) {
                player.displayClientMessage(Component.translatable(readyCaptionKey).withStyle(ChatFormatting.AQUA), true);
            }
        } else {
            // Update NBT once per second (20 ticks) to avoid constant inventory re-sync churn while ticking accurately!
            if (age % 20 == 0 || age == 1) {
                setAgeTicks(stack, age);
            } else {
                // Keep exact tick progression in NBT without forcing extra slot animations
                stack.getOrCreateTag().putInt(TAG_AGE_TICKS, age);
            }
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getAgeTicks(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(progress(stack) * 13.0F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(0.45F + progress(stack) * 0.12F, 0.75F, 0.95F);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (tooltipKey != null && !tooltipKey.isEmpty()) {
            tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
        int age = getAgeTicks(stack);
        int pct = Math.min(99, Math.round(progress(stack) * 100.0F));
        int remSec = Math.max(1, (cureTicks - age + 19) / 20);
        tooltip.add(Component.translatable("tooltip.sakana_delight.aging_progress", pct, remSec)
                .withStyle(ChatFormatting.AQUA));
    }
}
