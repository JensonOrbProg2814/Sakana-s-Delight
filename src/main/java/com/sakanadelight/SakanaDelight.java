package com.sakanadelight;

import com.sakanadelight.fish.FishBucketHandler;
import com.sakanadelight.fish.RawCodPlacementHandler;
import com.sakanadelight.registry.ModBlockEntities;
import com.sakanadelight.registry.ModBlocks;
import com.sakanadelight.registry.ModCreativeTab;
import com.sakanadelight.registry.ModItems;
import com.sakanadelight.station.FishBoardStation;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SakanaDelight implements ModInitializer {
    public static final String MOD_ID = "sakana_delight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModBlockEntities.register();
        ModItems.register();
        ModCreativeTab.register();
        FishBoardStation.register();
        FishBucketHandler.register();
        RawCodPlacementHandler.register();
        LOGGER.info("Sakana Delight initialized — Manaita fish preparation ready.");
    }
}
