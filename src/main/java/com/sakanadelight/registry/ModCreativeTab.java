package com.sakanadelight.registry;

import com.sakanadelight.SakanaDelight;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Dedicated Creative Mode tab grouping every item related to Sakana Delight:
 * the Hinoki Manaita, Japanese knives, live fish buckets & raw fish, fillets,
 * placeable 3D heads & whole skeletons, bones, scales, all 14 fish organs, and all 20 Japanese dishes.
 */
public final class ModCreativeTab {
    public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            SakanaDelight.id("main")
    );
    public static CreativeModeTab TAB;

    private ModCreativeTab() {
    }

    public static void register() {
        TAB = Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                TAB_KEY,
                FabricItemGroup.builder()
                        .title(Component.translatable("itemGroup.sakana_delight.main"))
                        .icon(() -> new ItemStack(ModItems.DEBA_KNIFE))
                        .displayItems((params, out) -> {
                            // Station & Japanese Knives
                            out.accept(ModItems.FISH_CUTTING_BOARD);
                            out.accept(ModItems.DEBA_KNIFE);
                            out.accept(ModItems.YANAGIBA_KNIFE);

                            // Supported Live Fish Buckets & Raw Fish
                            out.accept(Items.COD_BUCKET);
                            out.accept(Items.SALMON_BUCKET);
                            out.accept(Items.PUFFERFISH_BUCKET);
                            out.accept(Items.COD);
                            out.accept(Items.SALMON);
                            out.accept(Items.PUFFERFISH);

                            // Fillets (Farmer's Delight slices + Pure/Tainted Fugu)
                            acceptIfPresent(out, new ResourceLocation("farmersdelight", "cod_slice"));
                            acceptIfPresent(out, new ResourceLocation("farmersdelight", "salmon_slice"));
                            out.accept(ModItems.FUGU_SLICE);
                            out.accept(ModItems.TAINTED_FUGU_SLICE);

                            // Placeable 3D Fish Heads & Whole Fish Skeletons (Head + Bones Intact)
                            out.accept(ModItems.COD_HEAD);
                            out.accept(ModItems.SALMON_HEAD);
                            out.accept(ModItems.PUFFERFISH_HEAD);
                            out.accept(ModItems.COD_SKELETON);
                            out.accept(ModItems.SALMON_SKELETON);
                            out.accept(ModItems.PUFFERFISH_SKELETON);

                            // Bones, Scales & Fugu Skin
                            out.accept(ModItems.COD_BONES);
                            out.accept(ModItems.SALMON_BONES);
                            out.accept(ModItems.PUFFERFISH_BONES);
                            out.accept(ModItems.COD_SCALES);
                            out.accept(ModItems.SALMON_SCALES);
                            out.accept(ModItems.FUGU_SKIN);

                            // Cod Head Cut Parts, Grilled Heart & Cod Organs
                            out.accept(ModItems.CUT_COD_HEAD);
                            out.accept(ModItems.GRILLED_CUT_COD_HEAD);
                            out.accept(ModItems.COD_EYE);
                            out.accept(ModItems.GRILLED_COD_HEART);
                            out.accept(ModItems.COD_LIVER);
                            out.accept(ModItems.COD_SHIRAKO);
                            out.accept(ModItems.COD_TARAKO);
                            out.accept(ModItems.COD_HEART);
                            out.accept(ModItems.COD_STOMACH);
                            out.accept(ModItems.COD_INTESTINES);
                            out.accept(ModItems.COD_SWIM_BLADDER);
                            out.accept(ModItems.COD_GALL_BLADDER);

                            // Salmon Head Parts, Cartilage, Spinal Cord & Salmon Organs
                            out.accept(ModItems.CUT_SALMON_HEAD);
                            out.accept(ModItems.SALMON_EYE);
                            out.accept(ModItems.SALMON_GILLS);
                            out.accept(ModItems.SALMON_BRAIN_BOTTLE);
                            out.accept(ModItems.SALMON_NASAL_CARTILAGE);
                            out.accept(ModItems.THIN_SALMON_CARTILAGE);
                            out.accept(ModItems.BOTTLED_SALMON_CARTILAGE);
                            out.accept(ModItems.SALMON_SPINAL_CORD);
                            out.accept(ModItems.GRILLED_SALMON_HEART);
                            out.accept(ModItems.SALMON_ROE);
                            out.accept(ModItems.SALMON_MILT);
                            out.accept(ModItems.SALMON_KIDNEY);
                            out.accept(ModItems.SALMON_LIVER);
                            out.accept(ModItems.SALMON_HEART);
                            out.accept(ModItems.SALMON_STOMACH);
                            out.accept(ModItems.SALMON_INTESTINES);
                            out.accept(ModItems.SALMON_PYLORIC_CAECA);
                            out.accept(ModItems.SALMON_SWIM_BLADDER);
                            out.accept(ModItems.SALMON_GALL_BLADDER);
                            out.accept(ModItems.SALMON_SPLEEN);
                            out.accept(ModItems.SALMON_ULTIMOBRANCHIAL_GLAND);
                            out.accept(ModItems.SALMON_HEAD_KIDNEY);

                            // Pufferfish / Fugu Organs (4)
                            out.accept(ModItems.FUGU_POISON_SAC);
                            out.accept(ModItems.FUGU_LIVER);
                            out.accept(ModItems.FUGU_SHIRAKO);
                            out.accept(ModItems.FUGU_FIN);

                            // Placeable Multi-Serving Japanese Feast Dishes (5)
                            out.accept(ModItems.TARA_NABE_POT);
                            out.accept(ModItems.ARA_JIRU_POT);
                            out.accept(ModItems.ARA_DASHI_POT);
                            out.accept(ModItems.TESSA_PLATTER_BLOCK);
                            out.accept(ModItems.IKURA_DON_DAI);

                            // Intermediates & Authentic Japanese Dishes
                            out.accept(ModItems.RAW_FISH_HEART_SKEWER);
                            out.accept(ModItems.TARA_NABE);
                            out.accept(ModItems.COD_FISH_HEAD_STICK);
                            out.accept(ModItems.COD_HEARTS_ON_A_STICK);
                            out.accept(ModItems.FISH_EYE_SOUP);
                            out.accept(ModItems.TARA_KIMO_PONZU);
                            out.accept(ModItems.SHIRAKO_PONZU);
                            out.accept(ModItems.GRILLED_SHIRAKO);
                            out.accept(ModItems.SAKANA_HATSU_KUSHI);
                            out.accept(ModItems.CHANJA);
                            out.accept(ModItems.UKIBUKURO_NIMONO);
                            out.accept(ModItems.IKURA_DON);
                            out.accept(ModItems.MEFUN);
                            out.accept(ModItems.SAKE_KIMO_SHIGURENI);
                            out.accept(ModItems.SAKE_MOTSU_NIKOMI);
                            out.accept(ModItems.SAKE_SHIRAKO_PONZU);
                            out.accept(ModItems.SAKE_MOTSU_YAKI);
                            out.accept(ModItems.SALMON_HEART_ON_A_STICK);
                            out.accept(ModItems.YUMONSUI_SHIO_NI);
                            out.accept(ModItems.SAKE_UKIBUKURO_SUIMONO);
                            out.accept(ModItems.SAKE_KABUTO_NI);
                            out.accept(ModItems.SAKE_MEDAMA_NI);
                            out.accept(ModItems.SAKE_ERA_KARAAGE);
                            out.accept(ModItems.HIZU_NAMASU);
                            out.accept(ModItems.TESSA_PLATTER);
                            out.accept(ModItems.FUGU_KAWA_PONZU);
                            out.accept(ModItems.YAKI_SHIRAKO);
                            out.accept(ModItems.HIRE_ZAKE);
                            out.accept(ModItems.KABUTOYAKI);
                            out.accept(ModItems.ARA_JIRU);
                            out.accept(ModItems.ARA_DASHI);
                            out.accept(ModItems.HONE_SENBEI);
                            out.accept(ModItems.UROKO_SENBEI);
                            out.accept(ModItems.FORBIDDEN_FUGU_KIMO);
                        })
                        .build()
        );
    }

    private static void acceptIfPresent(CreativeModeTab.Output out, ResourceLocation id) {
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item != Items.AIR) {
            out.accept(item);
        }
    }
}
