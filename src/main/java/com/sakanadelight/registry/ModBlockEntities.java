package com.sakanadelight.registry;

import com.sakanadelight.SakanaDelight;
import com.sakanadelight.block.FishCuttingBoardBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    public static BlockEntityType<FishCuttingBoardBlockEntity> FISH_CUTTING_BOARD;

    private ModBlockEntities() {
    }

    public static void register() {
        FISH_CUTTING_BOARD = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                SakanaDelight.id("fish_cutting_board"),
                FabricBlockEntityTypeBuilder.create(FishCuttingBoardBlockEntity::new, ModBlocks.FISH_CUTTING_BOARD).build()
        );
    }
}
