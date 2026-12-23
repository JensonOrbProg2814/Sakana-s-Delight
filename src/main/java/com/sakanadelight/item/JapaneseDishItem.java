package com.sakanadelight.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.registry.ModEffects;

import java.util.List;

/**
 * Authentic Japanese culinary dish item supporting optional bowl/bottle container returns,
 * drink animation (Hire-zake), and lazy application of Farmer's Delight's Nourishment effect.
 */
public class JapaneseDishItem extends Item {
    @Nullable
    private final Item containerItem;
    private final boolean drink;
    private final int nourishmentTicks;
    private final int comfortTicks;
    private final String tooltipKey;

    public JapaneseDishItem(Properties properties, @Nullable Item containerItem, boolean drink,
                            int nourishmentTicks, String tooltipKey) {
        this(properties, containerItem, drink, nourishmentTicks, 0, tooltipKey);
    }

    public JapaneseDishItem(Properties properties, @Nullable Item containerItem, boolean drink,
                            int nourishmentTicks, int comfortTicks, String tooltipKey) {
        super(properties);
        this.containerItem = containerItem;
        this.drink = drink;
        this.nourishmentTicks = nourishmentTicks;
        this.comfortTicks = comfortTicks;
        this.tooltipKey = tooltipKey;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return drink ? UseAnim.DRINK : super.getUseAnimation(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            if (nourishmentTicks > 0) {
                MobEffect nourishment = ModEffects.NOURISHMENT.get();
                if (nourishment != null) {
                    entity.addEffect(new MobEffectInstance(nourishment, nourishmentTicks, 0));
                }
            }
            if (comfortTicks > 0) {
                MobEffect comfort = ModEffects.COMFORT.get();
                if (comfort != null) {
                    entity.addEffect(new MobEffectInstance(comfort, comfortTicks, 0));
                }
            }
        }
        if (containerItem != null) {
            if (entity instanceof Player player) {
                if (!player.getAbilities().instabuild) {
                    ItemStack remainder = new ItemStack(containerItem);
                    if (result.isEmpty()) {
                        return remainder;
                    }
                    if (!player.getInventory().add(remainder)) {
                        player.drop(remainder, false);
                    }
                }
            } else if (result.isEmpty()) {
                return new ItemStack(containerItem);
            }
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (tooltipKey != null && !tooltipKey.isEmpty()) {
            tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
        }
    }
}
