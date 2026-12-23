package com.sakanadelight.registry;

import com.sakanadelight.SakanaDelight;
import com.sakanadelight.item.FishHeadBlockItem;
import com.sakanadelight.item.JapaneseDishItem;
import com.sakanadelight.item.JapaneseKnifeItem;
import com.sakanadelight.item.LoreItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;

public final class ModItems {
    // Blocks
    public static Item FISH_CUTTING_BOARD;
    public static Item COD_HEAD;
    public static Item SALMON_HEAD;
    public static Item PUFFERFISH_HEAD;
    public static Item COD_SKELETON;
    public static Item SALMON_SKELETON;
    public static Item PUFFERFISH_SKELETON;
    public static Item ARA_JIRU_POT;
    public static Item ARA_DASHI_POT;
    public static Item TESSA_PLATTER_BLOCK;
    public static Item IKURA_DON_DAI;
    public static Item TARA_NABE_POT;

    // Traditional Japanese Knives
    public static Item DEBA_KNIFE;
    public static Item YANAGIBA_KNIFE;

    // Cod Major Organs (8 total across Male Shirako / Female Tarako)
    public static Item COD_LIVER;
    public static Item COD_SHIRAKO;
    public static Item COD_TARAKO;
    public static Item COD_HEART;
    public static Item COD_STOMACH;
    public static Item COD_INTESTINES;
    public static Item COD_SWIM_BLADDER;
    public static Item COD_GALL_BLADDER;

    // Cod Head Processing Parts (non-placeable)
    public static Item CUT_COD_HEAD;
    public static Item GRILLED_CUT_COD_HEAD;
    public static Item COD_EYE;

    // Salmon Major Organs (5)
    public static Item SALMON_ROE;
    public static Item SALMON_KIDNEY;
    public static Item SALMON_LIVER;
    public static Item SALMON_HEART;
    public static Item SALMON_STOMACH;

    // Pufferfish / Fugu Major Organs & Cuts (7)
    public static Item FUGU_POISON_SAC;
    public static Item FUGU_LIVER;
    public static Item FUGU_SHIRAKO;
    public static Item FUGU_FIN;
    public static Item FUGU_SKIN;
    public static Item FUGU_SLICE;
    public static Item TAINTED_FUGU_SLICE;

    // Scales & Bones (5)
    public static Item COD_SCALES;
    public static Item SALMON_SCALES;
    public static Item COD_BONES;
    public static Item SALMON_BONES;
    public static Item PUFFERFISH_BONES;

    // Intermediates
    public static Item RAW_FISH_HEART_SKEWER;

    // Authentic Japanese Dishes (23 + 5 Placeable Feast Blocks)
    public static Item TARA_KIMO_PONZU;
    public static Item SHIRAKO_PONZU;
    public static Item GRILLED_SHIRAKO;
    public static Item SAKANA_HATSU_KUSHI;
    public static Item CHANJA;
    public static Item UKIBUKURO_NIMONO;
    public static Item COD_FISH_HEAD_STICK;
    public static Item FISH_EYE_SOUP;
    public static Item TARA_NABE;
    public static Item IKURA_DON;
    public static Item MEFUN;
    public static Item SAKE_KIMO_SHIGURENI;
    public static Item SAKE_MOTSU_NIKOMI;
    public static Item TESSA_PLATTER;
    public static Item FUGU_KAWA_PONZU;
    public static Item YAKI_SHIRAKO;
    public static Item HIRE_ZAKE;
    public static Item KABUTOYAKI;
    public static Item ARA_JIRU;
    public static Item ARA_DASHI;
    public static Item HONE_SENBEI;
    public static Item UROKO_SENBEI;
    public static Item FORBIDDEN_FUGU_KIMO;

    private ModItems() {
    }

    public static void register() {
        // Block items (Fish Skeletons are non-placeable LoreItems for now!)
        FISH_CUTTING_BOARD = register("fish_cutting_board", new BlockItem(ModBlocks.FISH_CUTTING_BOARD, new Item.Properties()));
        COD_HEAD = register("cod_head", new FishHeadBlockItem(ModBlocks.COD_HEAD, new Item.Properties(), "tooltip.sakana_delight.cod_head"));
        SALMON_HEAD = register("salmon_head", new FishHeadBlockItem(ModBlocks.SALMON_HEAD, new Item.Properties(), "tooltip.sakana_delight.fish_head"));
        PUFFERFISH_HEAD = register("pufferfish_head", new FishHeadBlockItem(ModBlocks.PUFFERFISH_HEAD, new Item.Properties(), "tooltip.sakana_delight.fish_head"));
        COD_SKELETON = register("cod_skeleton", new LoreItem(new Item.Properties(), "tooltip.sakana_delight.fish_skeleton", false));
        SALMON_SKELETON = register("salmon_skeleton", new LoreItem(new Item.Properties(), "tooltip.sakana_delight.fish_skeleton", false));
        PUFFERFISH_SKELETON = register("pufferfish_skeleton", new LoreItem(new Item.Properties(), "tooltip.sakana_delight.fish_skeleton", false));
        ARA_JIRU_POT = register("ara_jiru_pot", new FishHeadBlockItem(ModBlocks.ARA_JIRU_POT, new Item.Properties().stacksTo(1), "tooltip.sakana_delight.feast_pot"));
        ARA_DASHI_POT = register("ara_dashi_pot", new FishHeadBlockItem(ModBlocks.ARA_DASHI_POT, new Item.Properties().stacksTo(1), "tooltip.sakana_delight.feast_pot"));
        TESSA_PLATTER_BLOCK = register("tessa_platter_block", new FishHeadBlockItem(ModBlocks.TESSA_PLATTER_BLOCK, new Item.Properties().stacksTo(1), "tooltip.sakana_delight.feast_plate"));
        IKURA_DON_DAI = register("ikura_don_dai", new FishHeadBlockItem(ModBlocks.IKURA_DON_DAI, new Item.Properties().stacksTo(1), "tooltip.sakana_delight.feast_tub"));
        TARA_NABE_POT = register("tara_nabe_pot", new FishHeadBlockItem(ModBlocks.TARA_NABE_POT, new Item.Properties().stacksTo(1), "tooltip.sakana_delight.feast_tara_nabe"));

        // Japanese knives
        DEBA_KNIFE = register("deba_knife", new JapaneseKnifeItem(
                Tiers.IRON, 2, -2.2F,
                new Item.Properties().durability(360),
                true, false, "tooltip.sakana_delight.deba_knife"
        ));
        YANAGIBA_KNIFE = register("yanagiba_knife", new JapaneseKnifeItem(
                Tiers.DIAMOND, 1, -1.6F,
                new Item.Properties().durability(900),
                false, true, "tooltip.sakana_delight.yanagiba_knife"
        ));

        // Raw edible properties for organs (safe raw fish organs vs bitter bile vs toxic fugu organs)
        FoodProperties rawOrgan = new FoodProperties.Builder().nutrition(1).saturationMod(0.2F).fast().build();
        FoodProperties bitterBile = new FoodProperties.Builder().nutrition(1).saturationMod(0.1F)
                .effect(new MobEffectInstance(MobEffects.CONFUSION, 180, 0), 1.0F)
                .effect(new MobEffectInstance(MobEffects.HUNGER, 200, 0), 0.75F)
                .alwaysEat().build();
        FoodProperties toxicOrgan = new FoodProperties.Builder().nutrition(1).saturationMod(0.1F)
                .effect(new MobEffectInstance(MobEffects.POISON, 600, 2), 1.0F)
                .effect(new MobEffectInstance(MobEffects.CONFUSION, 300, 0), 1.0F)
                .alwaysEat().build();
        FoodProperties cleanFuguRaw = new FoodProperties.Builder().nutrition(2).saturationMod(0.4F).fast().build();
        FoodProperties taintedFuguRaw = new FoodProperties.Builder().nutrition(1).saturationMod(0.2F)
                .effect(new MobEffectInstance(MobEffects.POISON, 200, 1), 1.0F)
                .effect(new MobEffectInstance(MobEffects.CONFUSION, 140, 0), 0.85F)
                .build();

        // Cod organs (Male gets Shirako; Female gets Tarako; Gall Bladder must be right-clicked carefully!)
        COD_LIVER = register("cod_liver", new LoreItem(new Item.Properties().food(rawOrgan), "dish.sakana_delight.hint.tara_kimo_ponzu", false));
        COD_SHIRAKO = register("cod_shirako", new LoreItem(new Item.Properties().food(rawOrgan), "dish.sakana_delight.hint.shirako_ponzu", false));
        COD_TARAKO = register("cod_tarako", new LoreItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationMod(0.4F).fast().build()), "dish.sakana_delight.hint.cod_tarako", false));
        COD_HEART = register("cod_heart", new LoreItem(new Item.Properties().food(rawOrgan), "dish.sakana_delight.hint.sakana_hatsu_kushi", false));
        COD_STOMACH = register("cod_stomach", new LoreItem(new Item.Properties().food(rawOrgan), "dish.sakana_delight.hint.chanja", false));
        COD_INTESTINES = register("cod_intestines", new LoreItem(new Item.Properties().food(rawOrgan), "dish.sakana_delight.hint.cod_intestines", false));
        COD_SWIM_BLADDER = register("cod_swim_bladder", new LoreItem(new Item.Properties().food(rawOrgan), "dish.sakana_delight.hint.ukibukuro_nimono", false));
        COD_GALL_BLADDER = register("cod_gall_bladder", new LoreItem(new Item.Properties().food(bitterBile), "dish.sakana_delight.hint.cod_gall_bladder", true));

        // Cod Head Split Parts (non-placeable items)
        CUT_COD_HEAD = register("cut_cod_head", new LoreItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationMod(0.25F).build()), "tooltip.sakana_delight.cut_cod_head", false));
        GRILLED_CUT_COD_HEAD = register("grilled_cut_cod_head", snackDish(6, 0.75F, "tooltip.sakana_delight.grilled_cut_cod_head", null));
        COD_EYE = register("cod_eye", new LoreItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(1).saturationMod(0.3F).fast().build()), "dish.sakana_delight.hint.fish_eye_soup", false));

        // Salmon organs
        SALMON_ROE = register("salmon_roe", new LoreItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationMod(0.4F).fast().build()), "dish.sakana_delight.hint.ikura_don", false));
        SALMON_KIDNEY = register("salmon_kidney", new LoreItem(new Item.Properties().food(rawOrgan), "dish.sakana_delight.hint.mefun", false));
        SALMON_LIVER = register("salmon_liver", new LoreItem(new Item.Properties().food(rawOrgan), "dish.sakana_delight.hint.sake_kimo_shigureni", false));
        SALMON_HEART = register("salmon_heart", new LoreItem(new Item.Properties().food(rawOrgan), "dish.sakana_delight.hint.sakana_hatsu_kushi", false));
        SALMON_STOMACH = register("salmon_stomach", new LoreItem(new Item.Properties().food(rawOrgan), "dish.sakana_delight.hint.sake_motsu_nikomi", false));

        // Pufferfish / Fugu organs & cuts
        FUGU_POISON_SAC = register("fugu_poison_sac", new LoreItem(new Item.Properties().food(toxicOrgan), "dish.sakana_delight.hint.fugu_poison_sac", true));
        FUGU_LIVER = register("fugu_liver", new LoreItem(new Item.Properties().food(toxicOrgan), "dish.sakana_delight.hint.fugu_liver", true));
        FUGU_SHIRAKO = register("fugu_shirako", new LoreItem(new Item.Properties().food(rawOrgan), "dish.sakana_delight.hint.yaki_shirako", false));
        FUGU_FIN = register("fugu_fin", new LoreItem(new Item.Properties(), "dish.sakana_delight.hint.hire_zake", false));
        FUGU_SKIN = register("fugu_skin", new LoreItem(new Item.Properties(), "dish.sakana_delight.hint.fugu_kawa_ponzu", false));
        FUGU_SLICE = register("fugu_slice", new LoreItem(new Item.Properties().food(cleanFuguRaw), "dish.sakana_delight.hint.tessa_platter", false));
        TAINTED_FUGU_SLICE = register("tainted_fugu_slice", new LoreItem(new Item.Properties().food(taintedFuguRaw), "tooltip.sakana_delight.tainted_fugu", true));

        // Scales & Bones
        COD_SCALES = register("cod_scales", new LoreItem(new Item.Properties(), "tooltip.sakana_delight.fish_scales", false));
        SALMON_SCALES = register("salmon_scales", new LoreItem(new Item.Properties(), "tooltip.sakana_delight.fish_scales", false));
        COD_BONES = register("cod_bones", new LoreItem(new Item.Properties(), "tooltip.sakana_delight.fish_bones", false));
        SALMON_BONES = register("salmon_bones", new LoreItem(new Item.Properties(), "tooltip.sakana_delight.fish_bones", false));
        PUFFERFISH_BONES = register("pufferfish_bones", new LoreItem(new Item.Properties(), "tooltip.sakana_delight.fish_bones", false));

        // Raw skewer
        RAW_FISH_HEART_SKEWER = register("raw_fish_heart_skewer", new LoreItem(
                new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationMod(0.25F).build()),
                "tooltip.sakana_delight.raw_skewer", false
        ));

        // Japanese Dishes
        TARA_KIMO_PONZU = register("tara_kimo_ponzu", bowlDish(8, 0.85F, 3600, "tooltip.sakana_delight.tara_kimo_ponzu", null));
        SHIRAKO_PONZU = register("shirako_ponzu", bowlDish(8, 0.85F, 3600, "tooltip.sakana_delight.shirako_ponzu", null));
        GRILLED_SHIRAKO = register("grilled_shirako", snackDish(6, 0.8F, "tooltip.sakana_delight.grilled_shirako", null));
        SAKANA_HATSU_KUSHI = register("sakana_hatsu_kushi", new JapaneseDishItem(
                new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationMod(0.8F).fast()
                        .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 0), 1.0F).build()),
                Items.STICK, false, 0, "tooltip.sakana_delight.sakana_hatsu_kushi"
        ));
        CHANJA = register("chanja", bowlDish(7, 0.75F, 2400, "tooltip.sakana_delight.chanja",
                new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 0)));
        UKIBUKURO_NIMONO = register("ukibukuro_nimono", bowlDish(7, 0.8F, 2400, "tooltip.sakana_delight.ukibukuro_nimono",
                new MobEffectInstance(MobEffects.REGENERATION, 200, 0)));

        // New Cod Update Dishes!
        COD_FISH_HEAD_STICK = register("cod_fish_head_stick", new JapaneseDishItem(
                new Item.Properties().food(new FoodProperties.Builder().nutrition(9).saturationMod(0.9F)
                        .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 0), 1.0F)
                        .effect(new MobEffectInstance(MobEffects.REGENERATION, 160, 0), 1.0F).build()),
                Items.STICK, false, 2400, "tooltip.sakana_delight.cod_fish_head_stick"
        ));
        FISH_EYE_SOUP = register("fish_eye_soup", bowlDish(10, 0.9F, 4800, "tooltip.sakana_delight.fish_eye_soup",
                new MobEffectInstance(MobEffects.NIGHT_VISION, 3600, 0)));
        TARA_NABE = register("tara_nabe", new JapaneseDishItem(
                new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL)
                        .food(new FoodProperties.Builder().nutrition(14).saturationMod(1.1F).alwaysEat()
                                .effect(new MobEffectInstance(MobEffects.WATER_BREATHING, 7200, 0), 1.0F)
                                .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 6000, 0), 1.0F)
                                .effect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 4800, 0), 1.0F)
                                .effect(new MobEffectInstance(MobEffects.ABSORPTION, 4800, 1), 1.0F)
                                .effect(new MobEffectInstance(MobEffects.REGENERATION, 600, 0), 1.0F).build()),
                Items.BOWL, false, 9600, 9600, "tooltip.sakana_delight.tara_nabe"
        ));

        IKURA_DON = register("ikura_don", bowlDish(11, 0.9F, 4800, "tooltip.sakana_delight.ikura_don", null));
        MEFUN = register("mefun", bowlDish(8, 0.8F, 2400, "tooltip.sakana_delight.mefun",
                new MobEffectInstance(MobEffects.WATER_BREATHING, 1200, 0)));
        SAKE_KIMO_SHIGURENI = register("sake_kimo_shigureni", bowlDish(8, 0.85F, 3600, "tooltip.sakana_delight.sake_kimo_shigureni", null));
        SAKE_MOTSU_NIKOMI = register("sake_motsu_nikomi", bowlDish(9, 0.85F, 4800, "tooltip.sakana_delight.sake_motsu_nikomi", null));

        TESSA_PLATTER = register("tessa_platter", bowlDish(12, 1.0F, 6000, "tooltip.sakana_delight.tessa_platter",
                new MobEffectInstance(MobEffects.ABSORPTION, 1200, 0)));
        FUGU_KAWA_PONZU = register("fugu_kawa_ponzu", bowlDish(7, 0.8F, 2400, "tooltip.sakana_delight.fugu_kawa_ponzu",
                new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 900, 0)));
        YAKI_SHIRAKO = register("yaki_shirako", snackDish(9, 0.95F, "tooltip.sakana_delight.yaki_shirako",
                new MobEffectInstance(MobEffects.REGENERATION, 300, 0)));
        HIRE_ZAKE = register("hire_zake", new JapaneseDishItem(
                new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)
                        .food(new FoodProperties.Builder().nutrition(5).saturationMod(0.8F).alwaysEat()
                                .effect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 900, 0), 1.0F)
                                .effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 900, 0), 1.0F).build()),
                Items.GLASS_BOTTLE, true, 2400, "tooltip.sakana_delight.hire_zake"
        ));

        KABUTOYAKI = register("kabutoyaki", snackDish(9, 0.85F, "tooltip.sakana_delight.kabutoyaki", null));
        ARA_JIRU = register("ara_jiru", bowlDish(12, 0.95F, 6000, "tooltip.sakana_delight.ara_jiru", null));
        ARA_DASHI = register("ara_dashi", bowlDish(7, 0.85F, 3600, "tooltip.sakana_delight.ara_dashi", null));
        HONE_SENBEI = register("hone_senbei", snackDish(5, 0.7F, "tooltip.sakana_delight.hone_senbei", null));
        UROKO_SENBEI = register("uroko_senbei", snackDish(4, 0.6F, "tooltip.sakana_delight.uroko_senbei", null));

        FORBIDDEN_FUGU_KIMO = register("forbidden_fugu_kimo", new JapaneseDishItem(
                new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL)
                        .food(new FoodProperties.Builder().nutrition(14).saturationMod(1.2F).alwaysEat()
                                .effect(new MobEffectInstance(MobEffects.POISON, 160, 1), 0.75F)
                                .effect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1), 1.0F)
                                .effect(new MobEffectInstance(MobEffects.LUCK, 1200, 1), 1.0F).build()),
                Items.BOWL, false, 6000, "tooltip.sakana_delight.forbidden_fugu_kimo"
        ));
    }

    private static Item bowlDish(int nutrition, float saturation, int nourishmentTicks, String tooltipKey, MobEffectInstance extraEffect) {
        FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation);
        if (extraEffect != null) {
            food.effect(extraEffect, 1.0F);
        }
        return new JapaneseDishItem(
                new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL).food(food.build()),
                Items.BOWL, false, nourishmentTicks, tooltipKey
        );
    }

    private static Item snackDish(int nutrition, float saturation, String tooltipKey, MobEffectInstance extraEffect) {
        FoodProperties.Builder food = new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation).fast();
        if (extraEffect != null) {
            food.effect(extraEffect, 1.0F);
        }
        return new JapaneseDishItem(new Item.Properties().food(food.build()), null, false, 0, tooltipKey);
    }

    private static <T extends Item> T register(String path, T item) {
        return Registry.register(BuiltInRegistries.ITEM, SakanaDelight.id(path), item);
    }
}
