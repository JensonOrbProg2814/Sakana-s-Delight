package com.sakanadelight.registry;

import com.sakanadelight.SakanaDelight;
import com.sakanadelight.block.FishCuttingBoardBlock;
import com.sakanadelight.block.FishHeadBlock;
import com.sakanadelight.block.FishSkeletonBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
    public static Block FISH_CUTTING_BOARD;
    public static Block COD_HEAD;
    public static Block SALMON_HEAD;
    public static Block PUFFERFISH_HEAD;
    public static Block COD_SKELETON;
    public static Block SALMON_SKELETON;
    public static Block PUFFERFISH_SKELETON;

    private ModBlocks() {
    }

    public static void register() {
        FISH_CUTTING_BOARD = register("fish_cutting_board", new FishCuttingBoardBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.SAND)
                        .strength(1.5F, 2.0F)
                        .sound(SoundType.WOOD)
                        .noOcclusion()
        ));

        COD_HEAD = register("cod_head", new FishHeadBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_LIGHT_GRAY)
                        .strength(0.4F)
                        .sound(SoundType.SLIME_BLOCK)
                        .noOcclusion(),
                false
        ));

        SALMON_HEAD = register("salmon_head", new FishHeadBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_RED)
                        .strength(0.4F)
                        .sound(SoundType.SLIME_BLOCK)
                        .noOcclusion(),
                false
        ));

        PUFFERFISH_HEAD = register("pufferfish_head", new FishHeadBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_YELLOW)
                        .strength(0.4F)
                        .sound(SoundType.SLIME_BLOCK)
                        .noOcclusion(),
                true
        ));

        COD_SKELETON = register("cod_skeleton", new FishSkeletonBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.QUARTZ)
                        .strength(0.4F)
                        .sound(SoundType.BONE_BLOCK)
                        .noOcclusion(),
                false
        ));

        SALMON_SKELETON = register("salmon_skeleton", new FishSkeletonBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.QUARTZ)
                        .strength(0.4F)
                        .sound(SoundType.BONE_BLOCK)
                        .noOcclusion(),
                false
        ));

        PUFFERFISH_SKELETON = register("pufferfish_skeleton", new FishSkeletonBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_YELLOW)
                        .strength(0.4F)
                        .sound(SoundType.BONE_BLOCK)
                        .noOcclusion(),
                true
        ));
    }

    private static <T extends Block> T register(String path, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, SakanaDelight.id(path), block);
    }
}
