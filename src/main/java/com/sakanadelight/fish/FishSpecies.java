package com.sakanadelight.fish;

import com.sakanadelight.SakanaDelight;
import com.sakanadelight.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Defines the three supported fish species (Cod, Salmon, Pufferfish), their Findrek-accurate 3D stage models,
 * 3D blocky anatomical organs (with exact cavity coordinates), and resulting cuts/parts.
 */
public enum FishSpecies {
    COD(
            "cod",
            () -> Items.COD,
            () -> Items.COD_BUCKET,
            () -> BuiltInRegistries.ITEM.get(new ResourceLocation("farmersdelight", "cod_slice")),
            () -> BuiltInRegistries.ITEM.get(new ResourceLocation("farmersdelight", "cod_slice")),
            () -> ModItems.COD_SCALES,
            () -> ModItems.COD_HEAD,
            () -> ModItems.COD_BONES,
            () -> ModItems.COD_SKELETON,
            4.35F, 0.0F, 3.15F,
            0xFFB8C7CC,
            List.of(
                    new OrganDef("cod_heart", () -> ModItems.COD_HEART, 2.10F, 0.38F, -0.96F, 0.28F, OrganHazard.NONE, "dish.sakana_delight.hint.sakana_hatsu_kushi"),
                    new OrganDef("cod_liver", () -> ModItems.COD_LIVER, 1.38F, 0.38F, -1.36F, 0.29F, OrganHazard.NONE, "dish.sakana_delight.hint.tara_kimo_ponzu"),
                    new OrganDef("cod_gall_bladder", () -> ModItems.COD_GALL_BLADDER, 0.72F, 0.42F, -0.90F, 0.26F, OrganHazard.BILE, "dish.sakana_delight.hint.cod_gall_bladder"),
                    new OrganDef("cod_shirako", () -> ModItems.COD_SHIRAKO, 0.05F, 0.38F, -1.38F, 0.30F, OrganHazard.NONE, "dish.sakana_delight.hint.shirako_ponzu"),
                    new OrganDef("cod_swim_bladder", () -> ModItems.COD_SWIM_BLADDER, -0.62F, 0.38F, -0.92F, 0.28F, OrganHazard.NONE, "dish.sakana_delight.hint.ukibukuro_nimono"),
                    new OrganDef("cod_stomach", () -> ModItems.COD_STOMACH, -1.24F, 0.38F, -1.36F, 0.28F, OrganHazard.NONE, "dish.sakana_delight.hint.chanja"),
                    new OrganDef("cod_intestines", () -> ModItems.COD_INTESTINES, -1.78F, 0.38F, -0.96F, 0.28F, OrganHazard.NONE, "dish.sakana_delight.hint.cod_intestines")
            ),
            List.of(
                    new FinDef("dorsal", "fin_dorsal", 1.35F, 1.62F, 2.28F, "tooltip.sakana_delight.fin.dorsal"),
                    new FinDef("caudal", "fin_caudal", -4.95F, 0.90F, -0.18F, "tooltip.sakana_delight.fin.caudal")
            )
    ),
    SALMON(
            "salmon",
            () -> Items.SALMON,
            () -> Items.SALMON_BUCKET,
            () -> BuiltInRegistries.ITEM.get(new ResourceLocation("farmersdelight", "salmon_slice")),
            () -> BuiltInRegistries.ITEM.get(new ResourceLocation("farmersdelight", "salmon_slice")),
            () -> ModItems.SALMON_SCALES,
            () -> ModItems.SALMON_HEAD,
            () -> ModItems.SALMON_BONES,
            () -> ModItems.SALMON_SKELETON,
            5.45F, 0.0F, 4.94F,
            0xFFD98B7C,
            List.of(
                    // Dorsal/inner belly row (6 organs from throat to vent)
                    new OrganDef("salmon_head_kidney", () -> ModItems.SALMON_HEAD_KIDNEY, 3.85F, 0.38F, -0.56F, 0.22F, OrganHazard.NONE, false, "tooltip.sakana_delight.salmon_head_kidney"),
                    new OrganDef("salmon_ultimobranchial_gland", () -> ModItems.SALMON_ULTIMOBRANCHIAL_GLAND, 2.85F, 0.40F, -0.56F, 0.21F, OrganHazard.NONE, false, "tooltip.sakana_delight.salmon_ultimobranchial_gland"),
                    new OrganDef("salmon_gall_bladder", () -> ModItems.SALMON_GALL_BLADDER, 1.85F, 0.42F, -0.56F, 0.23F, OrganHazard.BILE, false, "dish.sakana_delight.hint.salmon_gall_bladder"),
                    new OrganDef("salmon_spleen", () -> ModItems.SALMON_SPLEEN, 0.85F, 0.42F, -0.56F, 0.23F, OrganHazard.SPLEEN, false, "dish.sakana_delight.hint.salmon_spleen"),
                    new OrganDef("salmon_swim_bladder", () -> ModItems.SALMON_SWIM_BLADDER, -0.25F, 0.38F, -0.56F, 0.23F, OrganHazard.NONE, false, "dish.sakana_delight.hint.sake_ukibukuro_suimono"),
                    new OrganDef("salmon_kidney", () -> ModItems.SALMON_KIDNEY, -1.35F, 0.38F, -0.56F, 0.23F, OrganHazard.NONE, false, "dish.sakana_delight.hint.mefun"),
                    // Ventral/lower belly row (6 organs from throat to vent; slot 9 swaps Male Milt <-> Female Roe 50/50!)
                    new OrganDef("salmon_heart", () -> ModItems.SALMON_HEART, 3.40F, 0.38F, -0.96F, 0.23F, OrganHazard.NONE, false, "dish.sakana_delight.hint.salmon_heart"),
                    new OrganDef("salmon_liver", () -> ModItems.SALMON_LIVER, 2.38F, 0.38F, -0.96F, 0.23F, OrganHazard.NONE, false, "dish.sakana_delight.hint.sake_kimo_shigureni"),
                    new OrganDef("salmon_pyloric_caeca", () -> ModItems.SALMON_PYLORIC_CAECA, 1.36F, 0.38F, -0.96F, 0.23F, OrganHazard.NONE, false, "dish.sakana_delight.hint.yumonsui_shio_ni"),
                    new OrganDef("salmon_milt", () -> ModItems.SALMON_MILT, 0.30F, 0.38F, -0.98F, 0.24F, OrganHazard.NONE, false, "dish.sakana_delight.hint.sake_shirako_ponzu"),
                    new OrganDef("salmon_stomach", () -> ModItems.SALMON_STOMACH, -0.72F, 0.38F, -0.96F, 0.23F, OrganHazard.NONE, false, "dish.sakana_delight.hint.sake_motsu_nikomi"),
                    new OrganDef("salmon_intestines", () -> ModItems.SALMON_INTESTINES, -1.68F, 0.38F, -0.96F, 0.23F, OrganHazard.NONE, false, "dish.sakana_delight.hint.sake_motsu_yaki")
            ),
            List.of(
                    new FinDef("dorsal", "fin_dorsal", 0.52F, 1.38F, 1.978F, "tooltip.sakana_delight.fin.dorsal"),
                    new FinDef("caudal", "fin_caudal", -4.94F, 0.78F, -0.052F, "tooltip.sakana_delight.fin.caudal")
            )
    ),
    PUFFERFISH(
            "pufferfish",
            () -> Items.PUFFERFISH,
            () -> Items.PUFFERFISH_BUCKET,
            () -> ModItems.FUGU_SLICE,
            () -> ModItems.TAINTED_FUGU_SLICE,
            () -> ModItems.FUGU_SKIN,
            () -> ModItems.PUFFERFISH_HEAD,
            () -> ModItems.PUFFERFISH_BONES,
            () -> ModItems.PUFFERFISH_SKELETON,
            0.0F, -1.2F, 1.50F,
            0xFFE6C85C,
            List.of(
                    new OrganDef("fugu_poison_sac", () -> ModItems.FUGU_POISON_SAC, -0.76F, 4.23F, -0.76F, 0.50F, OrganHazard.TETRODOTOXIN, false, "dish.sakana_delight.hint.fugu_poison_sac"),
                    new OrganDef("fugu_liver", () -> ModItems.FUGU_LIVER, 0.76F, 4.23F, -0.76F, 0.50F, OrganHazard.TETRODOTOXIN, false, "dish.sakana_delight.hint.fugu_liver"),
                    new OrganDef("fugu_shirako", () -> ModItems.FUGU_SHIRAKO, -0.76F, 4.23F, 0.76F, 0.50F, OrganHazard.NONE, false, "dish.sakana_delight.hint.yaki_shirako"),
                    new OrganDef("fugu_fin", () -> ModItems.FUGU_FIN, 0.76F, 4.23F, 0.76F, 0.50F, OrganHazard.NONE, false, "dish.sakana_delight.hint.hire_zake")
            ),
            List.of(
                    new FinDef("dorsal", "fin_dorsal", 0.0F, 5.038F, 2.365F, "tooltip.sakana_delight.fin.dorsal"),
                    new FinDef("caudal", "fin_caudal", 0.0F, 3.11F, 4.24F, "tooltip.sakana_delight.fin.caudal")
            )
    );

    /** Female Cod roe (Tarako) replacing Male Cod milt (Shirako) at slot 3 on a 50/50 roll. */
    public static final OrganDef COD_TARAKO_DEF = new OrganDef(
            "cod_tarako", () -> ModItems.COD_TARAKO, 0.05F, 0.38F, -1.38F, 0.30F,
            OrganHazard.NONE, false, "dish.sakana_delight.hint.cod_tarako"
    );

    /** Female Salmon roe (Sujiko) replacing Male Salmon milt (Sake Shirako) at slot 9 on a 50/50 roll. */
    public static final OrganDef SALMON_ROE_DEF = new OrganDef(
            "salmon_roe", () -> ModItems.SALMON_ROE, 0.30F, 0.38F, -0.98F, 0.24F,
            OrganHazard.NONE, false, "dish.sakana_delight.hint.ikura_don"
    );

    /** Clickable 3D Cod Eyes nestled in the two halves of a split Cod Head during SCOOP_EYES. */
    public static final List<OrganDef> COD_EYES = List.of(
            new OrganDef("cod_eye", () -> ModItems.COD_EYE, 2.10F, 1.55F, 2.60F, 0.54F, OrganHazard.NONE, false, "dish.sakana_delight.hint.fish_eye_soup"),
            new OrganDef("cod_eye", () -> ModItems.COD_EYE, 2.10F, 1.55F, -2.60F, 0.54F, OrganHazard.NONE, false, "dish.sakana_delight.hint.fish_eye_soup")
    );

    /** Clickable 3D Salmon Head parts on a split Salmon Head: 2 Eyes, Gills, Bottled Brain, and Nasal Cartilage! */
    public static final List<OrganDef> SALMON_HEAD_PARTS = List.of(
            new OrganDef("salmon_eye", () -> ModItems.SALMON_EYE, 1.95F, 1.65F, 2.65F, 0.54F, OrganHazard.NONE, false, "dish.sakana_delight.hint.sake_medama_ni"),
            new OrganDef("salmon_eye", () -> ModItems.SALMON_EYE, 1.95F, 1.65F, -2.65F, 0.54F, OrganHazard.NONE, false, "dish.sakana_delight.hint.sake_medama_ni"),
            new OrganDef("salmon_gills", () -> ModItems.SALMON_GILLS, -2.05F, 1.65F, 0.0F, 0.52F, OrganHazard.NONE, false, "dish.sakana_delight.hint.sake_era_karaage"),
            new OrganDef("salmon_brain", () -> ModItems.SALMON_BRAIN_BOTTLE, 0.45F, 1.58F, 0.0F, 0.44F, OrganHazard.NONE, true, "tooltip.sakana_delight.salmon_brain_bottle"),
            new OrganDef("salmon_nasal_cartilage", () -> ModItems.SALMON_NASAL_CARTILAGE, 3.55F, 1.58F, 0.0F, 0.46F, OrganHazard.NONE, false, "tooltip.sakana_delight.salmon_nasal_cartilage")
    );

    /** Clickable 3D gelatinous spinal cord on placed Salmon Bones (extracted using a Glass Bottle!). */
    public static final List<OrganDef> SALMON_SPINAL_CORD_PARTS = List.of(
            new OrganDef("salmon_spinal_cord", () -> ModItems.SALMON_SPINAL_CORD, 0.0F, 0.95F, 0.0F, 0.62F, OrganHazard.NONE, true, "tooltip.sakana_delight.salmon_spinal_cord")
    );

    public enum OrganHazard {
        NONE,
        /** Toxic pufferfish sac/liver: must Right-Click carefully; slashing ruptures tetrodotoxin & taints fugu! */
        TETRODOTOXIN,
        /** Delicate Gall Bladder (Cod / Salmon): must Right-Click carefully; popping splashes bitter bile & hurts cutter! */
        BILE,
        /** Delicate Salmon Spleen: must Right-Click carefully; rupturing afflicts the cutter with weakness & nausea! */
        SPLEEN
    }

    public record OrganDef(
            String id,
            Supplier<Item> itemSupplier,
            /** Anatomical X offset from fish center in scene pixels (+X toward head / cook's left). */
            float offsetX,
            /** Anatomical Y offset above board top (cavity floor height in scene pixels). */
            float offsetY,
            /** Anatomical Z offset from fish center in scene pixels (+Z dorsal, -Z belly). */
            float offsetZ,
            /** 3D blocky model scale inside the tight open fish belly cavity. */
            float scale,
            /** Hazard handling mode: NONE (left-click knife), TETRODOTOXIN, BILE, or SPLEEN (must right-click carefully!). */
            OrganHazard hazard,
            /** If true (Salmon Brain, Gelatinous Spinal Cord), requires a Glass Bottle to scoop/extract! */
            boolean requiresBottle,
            String dishHintKey
    ) {
        public OrganDef(String id, Supplier<Item> itemSupplier, float offsetX, float offsetY, float offsetZ,
                        float scale, OrganHazard hazard, String dishHintKey) {
            this(id, itemSupplier, offsetX, offsetY, offsetZ, scale, hazard, false, dishHintKey);
        }

        public Item item() {
            return itemSupplier.get();
        }

        public boolean toxic() {
            return hazard != OrganHazard.NONE;
        }

        public boolean isBile() {
            return hazard == OrganHazard.BILE;
        }

        public boolean isSpleen() {
            return hazard == OrganHazard.SPLEEN;
        }

        public boolean isTetrodotoxin() {
            return hazard == OrganHazard.TETRODOTOXIN;
        }

        public ResourceLocation modelId() {
            return SakanaDelight.id("diegesis/organ_" + id);
        }
    }

    public record FinDef(
            /** "dorsal" or "caudal" */
            String partId,
            /** Scene node id: "fin_dorsal" or "fin_caudal" */
            String nodeId,
            float offsetX,
            float offsetY,
            float offsetZ,
            String tooltipKey
    ) {
    }

    private final String id;
    private final Supplier<Item> rawItem;
    private final Supplier<Item> bucketItem;
    private final Supplier<Item> cleanFilletItem;
    private final Supplier<Item> taintedFilletItem;
    private final Supplier<Item> scalesItem;
    private final Supplier<Item> headItem;
    private final Supplier<Item> bonesItem;
    private final Supplier<Item> skeletonItem;
    private final float headTargetX;
    private final float headTargetZ;
    private final float collarX;
    private final int scaleColor;
    private final List<OrganDef> organs;
    private final List<FinDef> fins;

    FishSpecies(
            String id,
            Supplier<Item> rawItem,
            Supplier<Item> bucketItem,
            Supplier<Item> cleanFilletItem,
            Supplier<Item> taintedFilletItem,
            Supplier<Item> scalesItem,
            Supplier<Item> headItem,
            Supplier<Item> bonesItem,
            Supplier<Item> skeletonItem,
            float headTargetX,
            float headTargetZ,
            float collarX,
            int scaleColor,
            List<OrganDef> organs,
            List<FinDef> fins
    ) {
        this.id = id;
        this.rawItem = rawItem;
        this.bucketItem = bucketItem;
        this.cleanFilletItem = cleanFilletItem;
        this.taintedFilletItem = taintedFilletItem;
        this.scalesItem = scalesItem;
        this.headItem = headItem;
        this.bonesItem = bonesItem;
        this.skeletonItem = skeletonItem;
        this.headTargetX = headTargetX;
        this.headTargetZ = headTargetZ;
        this.collarX = collarX;
        this.scaleColor = scaleColor;
        this.organs = organs;
        this.fins = fins;
    }

    public String id() {
        return id;
    }

    public Item rawItem() {
        return rawItem.get();
    }

    public Item bucketItem() {
        return bucketItem.get();
    }

    public Item filletItem(boolean tainted) {
        Item item = tainted ? taintedFilletItem.get() : cleanFilletItem.get();
        return item == Items.AIR ? rawItem() : item;
    }

    public Item scalesItem() {
        return scalesItem.get();
    }

    public Item headItem() {
        return headItem.get();
    }

    public Item bonesItem() {
        return bonesItem.get();
    }

    public Item skeletonItem() {
        return skeletonItem.get();
    }

    public float headTargetX() {
        return headTargetX;
    }

    public float headTargetZ() {
        return headTargetZ;
    }

    public float collarX() {
        return collarX;
    }

    public int scaleColor() {
        return scaleColor;
    }

    public List<OrganDef> organs() {
        return organs;
    }

    /** Returns the species' organ list, swapping Male Milt <-> Female Roe on Cod & Salmon (50/50 sex roll). */
    public List<OrganDef> organsFor(boolean female) {
        if (this == COD && female) {
            List<OrganDef> list = new java.util.ArrayList<>(organs);
            for (int i = 0; i < list.size(); i++) {
                if ("cod_shirako".equals(list.get(i).id())) {
                    list.set(i, COD_TARAKO_DEF);
                    break;
                }
            }
            return List.copyOf(list);
        }
        if (this == SALMON && female) {
            List<OrganDef> list = new java.util.ArrayList<>(organs);
            for (int i = 0; i < list.size(); i++) {
                if ("salmon_milt".equals(list.get(i).id())) {
                    list.set(i, SALMON_ROE_DEF);
                    break;
                }
            }
            return List.copyOf(list);
        }
        return organs;
    }

    /** Returns every possible organ for this species (including female Cod Tarako & female Salmon Roe). */
    public List<OrganDef> allOrganDefs() {
        if (this == COD) {
            List<OrganDef> list = new java.util.ArrayList<>(organs);
            list.add(COD_TARAKO_DEF);
            return List.copyOf(list);
        }
        if (this == SALMON) {
            List<OrganDef> list = new java.util.ArrayList<>(organs);
            list.add(SALMON_ROE_DEF);
            return List.copyOf(list);
        }
        return organs;
    }

    public List<OrganDef> headParts() {
        return this == SALMON ? SALMON_HEAD_PARTS : COD_EYES;
    }

    public int fullHeadPartsMask() {
        return (1 << headParts().size()) - 1;
    }

    public List<FinDef> fins() {
        return fins;
    }

    public int fullOrganMask() {
        return (1 << organs.size()) - 1;
    }

    public static int fullCodEyeMask() {
        return (1 << COD_EYES.size()) - 1;
    }

    public int fullFinMask() {
        return (1 << fins.size()) - 1;
    }

    public ResourceLocation finModel(FinDef fin) {
        return SakanaDelight.id("diegesis/" + id + "_fin_" + fin.partId());
    }

    public boolean isPufferfish() {
        return this == PUFFERFISH;
    }

    /** Exact top height (in scene pixels above board top) of each 3D Findrek model stage, so guides and knife never clip! */
    public float surfaceHeight(PrepStage stage) {
        if (stage == PrepStage.SPLIT_HEAD) {
            return this == SALMON ? 7.30F : 6.45F;
        }
        if (stage == PrepStage.SCOOP_EYES) {
            return this == SALMON ? 1.80F : 1.72F;
        }
        if (stage == PrepStage.SLICE_CARTILAGE) {
            return 1.45F;
        }
        if (stage == PrepStage.EXTRACT_SPINAL_CORD) {
            return 1.35F;
        }
        return switch (this) {
            case COD -> 1.82F;
            case SALMON -> 1.58F;
            case PUFFERFISH -> switch (stage) {
                case LIVE, OPEN_BELLY -> 6.86F;
                case EXTRACT_ORGANS, DESCALE_SIDE_1, DESCALE_SIDE_2, TRIM_FINS, FILLET_S1_UPPER -> 5.18F;
                case FILLET_S2_UPPER -> 4.80F;
                case FILLET_S1_LOWER, FILLET_S2_LOWER -> 4.55F;
                case SEPARATE_HEAD -> 5.58F;
                default -> 6.86F;
            };
        };
    }

    /** Diegesis 3D model resource location (auto-loaded from models/diegesis/) for the given cutting stage. */
    public ResourceLocation stageModel(PrepStage stage) {
        if (stage == PrepStage.SPLIT_HEAD) {
            return SakanaDelight.id("diegesis/" + (this == SALMON ? "salmon_head_whole" : "cod_head_whole"));
        }
        if (stage == PrepStage.SCOOP_EYES) {
            return SakanaDelight.id("diegesis/" + (this == SALMON ? "salmon_head_split" : "cod_head_split"));
        }
        if (stage == PrepStage.SLICE_CARTILAGE) {
            return SakanaDelight.id("diegesis/salmon_cartilage_whole");
        }
        if (stage == PrepStage.EXTRACT_SPINAL_CORD) {
            return SakanaDelight.id("diegesis/salmon_bones_cord");
        }
        String suffix = switch (stage) {
            case LIVE, OPEN_BELLY -> "whole";
            case EXTRACT_ORGANS -> "open";
            case DESCALE_SIDE_1 -> "gutted";
            case DESCALE_SIDE_2 -> "gutted_flipped";
            case TRIM_FINS, FILLET_S1_UPPER -> "descaled";
            case FILLET_S1_LOWER -> "half_fillet";
            case FILLET_S2_UPPER -> "fillet_s2_start";
            case FILLET_S2_LOWER -> "fillet_s2_half";
            case SEPARATE_HEAD -> "skeleton";
            default -> "whole";
        };
        return SakanaDelight.id("diegesis/" + id + "_" + suffix);
    }

    /** Progressive 3D scale / pufferfish spike overlay model for Side 1 or Side 2 (remaining = 2 or 1). */
    public ResourceLocation scaleOverlayModel(PrepStage stage, int remaining) {
        int clamped = Math.max(1, Math.min(2, remaining));
        String side = stage == PrepStage.DESCALE_SIDE_2 ? "s2" : "s1";
        String kind = isPufferfish() ? "spikes" : "scales";
        return SakanaDelight.id("diegesis/" + id + "_" + kind + "_" + side + "_" + clamped);
    }

    public ResourceLocation stageSprite(PrepStage stage) {
        String suffix = switch (stage) {
            case LIVE, OPEN_BELLY -> "whole";
            case EXTRACT_ORGANS -> "open";
            case DESCALE_SIDE_1, DESCALE_SIDE_2 -> "gutted";
            case TRIM_FINS, FILLET_S1_UPPER, FILLET_S2_UPPER -> "descaled";
            case FILLET_S1_LOWER, FILLET_S2_LOWER -> "half_fillet";
            case SEPARATE_HEAD -> "skeleton";
            default -> "whole";
        };
        return SakanaDelight.id("fish_prep/" + id + "_" + suffix);
    }

    public static Optional<FishSpecies> fromInput(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        Item item = stack.getItem();
        for (FishSpecies species : values()) {
            if (item == species.rawItem() || item == species.bucketItem()) {
                return Optional.of(species);
            }
        }
        return Optional.empty();
    }

    public static boolean isCodHead(ItemStack stack) {
        return !stack.isEmpty() && ModItems.COD_HEAD != null && stack.is(ModItems.COD_HEAD);
    }

    public static boolean isSalmonHead(ItemStack stack) {
        return !stack.isEmpty() && ModItems.SALMON_HEAD != null && stack.is(ModItems.SALMON_HEAD);
    }

    public static boolean isSalmonCartilage(ItemStack stack) {
        return !stack.isEmpty() && ModItems.SALMON_NASAL_CARTILAGE != null && stack.is(ModItems.SALMON_NASAL_CARTILAGE);
    }

    public static boolean isSalmonBones(ItemStack stack) {
        return !stack.isEmpty() && ModItems.SALMON_BONES != null && stack.is(ModItems.SALMON_BONES);
    }

    public static boolean isBoardInput(ItemStack stack) {
        return fromInput(stack).isPresent()
                || isCodHead(stack)
                || isSalmonHead(stack)
                || isSalmonCartilage(stack)
                || isSalmonBones(stack);
    }

    public static boolean isBucket(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        for (FishSpecies species : values()) {
            if (item == species.bucketItem()) {
                return true;
            }
        }
        return false;
    }

    public static Optional<FishSpecies> byId(String id) {
        if (id == null || id.isEmpty()) {
            return Optional.empty();
        }
        for (FishSpecies species : values()) {
            if (species.id.equals(id)) {
                return Optional.of(species);
            }
        }
        return Optional.empty();
    }
}
