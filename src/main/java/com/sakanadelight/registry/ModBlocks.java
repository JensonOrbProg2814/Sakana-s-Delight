package com.sakanadelight.registry;

import com.sakanadelight.SakanaDelight;
import com.sakanadelight.block.FishCuttingBoardBlock;
import com.sakanadelight.block.FishHeadBlock;
import com.sakanadelight.block.FishSkeletonBlock;
import com.sakanadelight.block.JapaneseFeastBlock;
import com.sakanadelight.block.PyramidStackBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
    public static Block FISH_CUTTING_BOARD;
    public static Block COD_HEAD;
    public static Block COD_PILE;
    public static Block SALMON_HEAD;
    public static Block SALMON_PILE;
    public static Block PUFFERFISH_HEAD;
    public static Block COD_SKELETON;
    public static Block SALMON_SKELETON;
    public static Block PUFFERFISH_SKELETON;

    // Placeable Multi-Serving Japanese Feast Blocks
    public static Block ARA_JIRU_POT;
    public static Block ARA_DASHI_POT;
    public static Block TESSA_PLATTER_BLOCK;
    public static Block IKURA_DON_DAI;
    public static Block TARA_NABE_POT;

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

        COD_HEAD = register("cod_head", new PyramidStackBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_LIGHT_GRAY)
                        .strength(0.4F)
                        .sound(SoundType.SLIME_BLOCK)
                        .noOcclusion(),
                PyramidStackBlock.Mode.COD_HEAD,
                () -> ModItems.COD_HEAD
        ));

        COD_PILE = register("cod_pile", new PyramidStackBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_LIGHT_GRAY)
                        .strength(0.35F)
                        .sound(SoundType.SLIME_BLOCK)
                        .noOcclusion(),
                PyramidStackBlock.Mode.RAW_COD,
                () -> Items.COD
        ));

        SALMON_HEAD = register("salmon_head", new PyramidStackBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_RED)
                        .strength(0.4F)
                        .sound(SoundType.SLIME_BLOCK)
                        .noOcclusion(),
                PyramidStackBlock.Mode.SALMON_HEAD,
                () -> ModItems.SALMON_HEAD
        ));

        SALMON_PILE = register("salmon_pile", new PyramidStackBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_RED)
                        .strength(0.35F)
                        .sound(SoundType.SLIME_BLOCK)
                        .noOcclusion(),
                PyramidStackBlock.Mode.RAW_SALMON,
                () -> Items.SALMON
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

        ARA_JIRU_POT = register("ara_jiru_pot", new JapaneseFeastBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_GRAY)
                        .strength(0.5F)
                        .sound(SoundType.STONE)
                        .noOcclusion(),
                () -> ModItems.ARA_JIRU,
                Block.box(2.0, 0.0, 2.0, 14.0, 7.2, 14.0),
                Block.box(2.0, 0.0, 2.0, 14.0, 7.0, 14.0),
                6000,
                true
        ));

        ARA_DASHI_POT = register("ara_dashi_pot", new JapaneseFeastBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.TERRACOTTA_ORANGE)
                        .strength(0.5F)
                        .sound(SoundType.STONE)
                        .noOcclusion(),
                () -> ModItems.ARA_DASHI,
                Block.box(2.5, 0.0, 2.5, 13.5, 7.0, 13.5),
                Block.box(2.5, 0.0, 2.5, 13.5, 6.8, 13.5),
                3600,
                true
        ));

        TESSA_PLATTER_BLOCK = register("tessa_platter_block", new JapaneseFeastBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.SNOW)
                        .strength(0.4F)
                        .sound(SoundType.GLASS)
                        .noOcclusion(),
                () -> ModItems.TESSA_PLATTER,
                Block.box(1.8, 0.0, 1.8, 14.2, 3.0, 14.2),
                Block.box(1.8, 0.0, 1.8, 14.2, 2.0, 14.2),
                6000,
                false
        ));

        IKURA_DON_DAI = register("ikura_don_dai", new JapaneseFeastBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.WOOD)
                        .strength(0.5F)
                        .sound(SoundType.WOOD)
                        .noOcclusion(),
                () -> ModItems.IKURA_DON,
                Block.box(2.0, 0.0, 2.0, 14.0, 8.2, 14.0),
                Block.box(2.0, 0.0, 2.0, 14.0, 6.2, 14.0),
                4800,
                false
        ));

        TARA_NABE_POT = register("tara_nabe_pot", new JapaneseFeastBlock(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_BROWN)
                        .strength(0.6F)
                        .sound(SoundType.STONE)
                        .noOcclusion(),
                () -> ModItems.TARA_NABE,
                Block.box(1.5, 0.0, 1.5, 14.5, 8.2, 14.5),
                Block.box(1.5, 0.0, 1.5, 14.5, 6.8, 14.5),
                9600,
                9600,
                true
        ));
    }

    private static <T extends Block> T register(String path, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, SakanaDelight.id(path), block);
    }
}
