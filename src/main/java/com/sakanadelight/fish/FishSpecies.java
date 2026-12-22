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
                    new OrganDef("cod_heart", () -> ModItems.COD_HEART, 1.95F, 0.38F, -1.06F, 0.34F, false, "dish.sakana_delight.hint.sakana_hatsu_kushi"),
                    new OrganDef("cod_liver", () -> ModItems.COD_LIVER, 1.12F, 0.38F, -1.00F, 0.35F, false, "dish.sakana_delight.hint.tara_kimo_ponzu"),
                    new OrganDef("cod_shirako", () -> ModItems.COD_SHIRAKO, 0.22F, 0.38F, -1.24F, 0.35F, false, "dish.sakana_delight.hint.shirako_ponzu"),
                    new OrganDef("cod_swim_bladder", () -> ModItems.COD_SWIM_BLADDER, -0.62F, 0.38F, -0.96F, 0.34F, false, "dish.sakana_delight.hint.ukibukuro_nimono"),
                    new OrganDef("cod_stomach", () -> ModItems.COD_STOMACH, -1.48F, 0.38F, -1.20F, 0.35F, false, "dish.sakana_delight.hint.chanja")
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
                    new OrganDef("salmon_heart", () -> ModItems.SALMON_HEART, 3.35F, 0.38F, -0.72F, 0.29F, false, "dish.sakana_delight.hint.sakana_hatsu_kushi"),
                    new OrganDef("salmon_liver", () -> ModItems.SALMON_LIVER, 2.15F, 0.38F, -0.68F, 0.30F, false, "dish.sakana_delight.hint.sake_kimo_shigureni"),
                    new OrganDef("salmon_roe", () -> ModItems.SALMON_ROE, 0.90F, 0.38F, -0.78F, 0.31F, false, "dish.sakana_delight.hint.ikura_don"),
                    new OrganDef("salmon_kidney", () -> ModItems.SALMON_KIDNEY, -0.30F, 0.38F, -0.64F, 0.30F, false, "dish.sakana_delight.hint.mefun"),
                    new OrganDef("salmon_stomach", () -> ModItems.SALMON_STOMACH, -1.35F, 0.38F, -0.76F, 0.30F, false, "dish.sakana_delight.hint.sake_motsu_nikomi")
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
                    new OrganDef("fugu_poison_sac", () -> ModItems.FUGU_POISON_SAC, -0.76F, 4.23F, -0.76F, 0.50F, true, "dish.sakana_delight.hint.fugu_poison_sac"),
                    new OrganDef("fugu_liver", () -> ModItems.FUGU_LIVER, 0.76F, 4.23F, -0.76F, 0.50F, true, "dish.sakana_delight.hint.fugu_liver"),
                    new OrganDef("fugu_shirako", () -> ModItems.FUGU_SHIRAKO, -0.76F, 4.23F, 0.76F, 0.50F, false, "dish.sakana_delight.hint.yaki_shirako"),
                    new OrganDef("fugu_fin", () -> ModItems.FUGU_FIN, 0.76F, 4.23F, 0.76F, 0.50F, false, "dish.sakana_delight.hint.hire_zake")
            ),
            List.of(
                    new FinDef("dorsal", "fin_dorsal", 0.0F, 5.038F, 2.365F, "tooltip.sakana_delight.fin.dorsal"),
                    new FinDef("caudal", "fin_caudal", 0.0F, 3.11F, 4.24F, "tooltip.sakana_delight.fin.caudal")
            )
    );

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
            /** Toxic fugu organ: must be carefully lifted with right-click; knife slash ruptures toxin! */
            boolean toxic,
            String dishHintKey
    ) {
        public Item item() {
            return itemSupplier.get();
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

    public List<FinDef> fins() {
        return fins;
    }

    public int fullOrganMask() {
        return (1 << organs.size()) - 1;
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
