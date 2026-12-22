package com.sakanadelight.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Ingredient or organ item with a clean culinary tooltip (and optional red danger styling for toxic Fugu organs).
 */
public class LoreItem extends Item {
    private final String tooltipKey;
    private final boolean warning;

    public LoreItem(Properties properties, String tooltipKey, boolean warning) {
        super(properties);
        this.tooltipKey = tooltipKey;
        this.warning = warning;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (tooltipKey != null && !tooltipKey.isEmpty()) {
            tooltip.add(Component.translatable(tooltipKey).withStyle(
                    warning ? ChatFormatting.RED : ChatFormatting.GRAY,
                    warning ? ChatFormatting.BOLD : ChatFormatting.ITALIC
            ));
        }
    }
}
