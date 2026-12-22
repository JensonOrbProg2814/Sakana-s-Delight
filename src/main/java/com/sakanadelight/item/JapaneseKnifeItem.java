package com.sakanadelight.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Traditional Japanese fish-butchery knives (tagged in c:tools/knives and farmersdelight:tools/knives so they
 * work seamlessly with Farmer's Delight, Hands-On Delight, and the Hinoki Manaita).
 * - Deba: heavy single-bevel blade that cleanly dispatches fish mobs (like a sword) and excels on the Manaita.
 * - Yanagiba: long slender sashimi blade granting a bonus fillet slice when cleanly filleting on the Manaita.
 */
public class JapaneseKnifeItem extends SwordItem {
    private final boolean deba;
    private final boolean yanagiba;
    private final String tooltipKey;

    public JapaneseKnifeItem(Tier tier, int attackDamage, float attackSpeed, Properties properties,
                             boolean deba, boolean yanagiba, String tooltipKey) {
        super(tier, attackDamage, attackSpeed, properties);
        this.deba = deba;
        this.yanagiba = yanagiba;
        this.tooltipKey = tooltipKey;
    }

    public boolean isDeba() {
        return deba;
    }

    public boolean isYanagiba() {
        return yanagiba;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
