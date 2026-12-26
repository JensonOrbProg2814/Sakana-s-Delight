package com.sakanadelight.client;

import com.pockyl.diegesis.api.client.DiegesisClient;
import com.sakanadelight.fish.FishKillHelper;
import com.sakanadelight.fish.FishSpecies;
import com.sakanadelight.registry.ModBlocks;
import com.sakanadelight.station.FishBoardStation;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;

public final class SakanaDelightClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DiegesisClient.registerBehavior(FishBoardStation.ID, FishBoardBehavior::new);
        DiegesisClient.addBook(FishBoardStation.ID, FishCookBook::new);

        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.FISH_CUTTING_BOARD, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.COD_HEAD, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.COD_PILE, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.SALMON_HEAD, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.SALMON_PILE, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.PUFFERFISH_HEAD, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.COD_SKELETON, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.SALMON_SKELETON, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.PUFFERFISH_SKELETON, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.ARA_JIRU_POT, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.ARA_DASHI_POT, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TESSA_PLATTER_BLOCK, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.IKURA_DON_DAI, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.TARA_NABE_POT, RenderType.cutout());

        // Clear Manaita tooltips: Raw fish are already slain (ready to gut), Fish Buckets are live (Ikejime -> Haste II!)
        ItemTooltipCallback.EVENT.register((stack, flag, lines) -> {
            if (FishKillHelper.isSupportedRawFish(stack)) {
                lines.add(Component.translatable("tooltip.sakana_delight.fish_slain")
                        .withStyle(ChatFormatting.GOLD));
                if (stack.is(net.minecraft.world.item.Items.COD)) {
                    lines.add(Component.translatable("tooltip.sakana_delight.cod_pyramid")
                            .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
                } else if (stack.is(net.minecraft.world.item.Items.SALMON)) {
                    lines.add(Component.translatable("tooltip.sakana_delight.salmon_pyramid")
                            .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
                }
            } else if (FishSpecies.isBucket(stack)) {
                lines.add(Component.translatable("tooltip.sakana_delight.fish_bucket")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
            }
        });
    }
}
