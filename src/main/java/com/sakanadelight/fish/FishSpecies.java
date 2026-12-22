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
                    new OrganDef("cod_heart", () -> ModItems.COD_HEART, 1.85F, 0.42F, -0.60F, 0.42F, false, "dish.sakana_delight.hint.sakana_hatsu_kushi"),
                    new OrganDef("cod_liver", () -> ModItems.COD_LIVER, 0.70F, 0.42F, -0.05F, 0.44F, false, "dish.sakana_delight.hint.tara_kimo_ponzu"),
                    new OrganDef("cod_shirako", () -> ModItems.COD_SHIRAKO, -0.30F, 0.42F, -0.90F, 0.44F, false, "dish.sakana_delight.hint.shirako_ponzu"),
                    new OrganDef("cod_swim_bladder", () -> ModItems.COD_SWIM_BLADDER, -1.00F, 0.42F, 0.15F, 0.44F, false, "dish.sakana_delight.hint.ukibukuro_nimono"),
                    new OrganDef("cod_stomach", () -> ModItems.COD_STOMACH, -1.95F, 0.42F, -0.65F, 0.44F, false, "dish.sakana_delight.hint.chanja")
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
                    new OrganDef("salmon_heart", () -> ModItems.SALMON_HEART, 3.10F, 0.42F, -0.35F, 0.42F, false, "dish.sakana_delight.hint.sakana_hatsu_kushi"),
                    new OrganDef("salmon_liver", () -> ModItems.SALMON_LIVER, 1.65F, 0.42F, -0.30F, 0.45F, false, "dish.sakana_delight.hint.sake_kimo_shigureni"),
                    new OrganDef("salmon_roe", () -> ModItems.SALMON_ROE, 0.05F, 0.42F, -0.65F, 0.48F, false, "dish.sakana_delight.hint.ikura_don"),
                    new OrganDef("salmon_kidney", () -> ModItems.SALMON_KIDNEY, -0.30F, 0.42F, 0.22F, 0.46F, false, "dish.sakana_delight.hint.mefun"),
                    new OrganDef("salmon_stomach", () -> ModItems.SALMON_STOMACH, -1.90F, 0.42F, -0.45F, 0.46F, false, "dish.sakana_delight.hint.sake_motsu_nikomi")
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
                    new OrganDef("fugu_poison_sac", () -> ModItems.FUGU_POISON_SAC, -1.10F, 3.08F, -1.05F, 0.65F, true, "dish.sakana_delight.hint.fugu_poison_sac"),
                    new OrganDef("fugu_liver", () -> ModItems.FUGU_LIVER, 1.10F, 3.08F, -1.05F, 0.65F, true, "dish.sakana_delight.hint.fugu_liver"),
                    new OrganDef("fugu_shirako", () -> ModItems.FUGU_SHIRAKO, -1.10F, 3.08F, 1.05F, 0.65F, false, "dish.sakana_delight.hint.yaki_shirako"),
                    new OrganDef("fugu_fin", () -> ModItems.FUGU_FIN, 1.10F, 3.08F, 1.05F, 0.65F, false, "dish.sakana_delight.hint.hire_zake")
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
            /** 3D blocky model scale inside the open fish cavity. */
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
            List<OrganDef> organs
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

    public int fullOrganMask() {
        return (1 << organs.size()) - 1;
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
                case EXTRACT_ORGANS -> 4.90F;
                case FILLET_VENTRAL -> 4.55F;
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
            case DESCALE -> "gutted";
            case FILLET_DORSAL -> "descaled";
            case FILLET_VENTRAL -> "half_fillet";
            case SEPARATE_HEAD -> "skeleton";
            default -> "whole";
        };
        return SakanaDelight.id("diegesis/" + id + "_" + suffix);
    }

    /** Progressive 3D scale / pufferfish spike overlay model (remaining = 3, 2, or 1). */
    public ResourceLocation scaleOverlayModel(int remaining) {
        int clamped = Math.max(1, Math.min(3, remaining));
        String kind = isPufferfish() ? "spikes" : "scales";
        return SakanaDelight.id("diegesis/" + id + "_" + kind + "_" + clamped);
    }

    public ResourceLocation stageSprite(PrepStage stage) {
        String suffix = switch (stage) {
            case LIVE, OPEN_BELLY -> "whole";
            case EXTRACT_ORGANS -> "open";
            case DESCALE -> "gutted";
            case FILLET_DORSAL -> "descaled";
            case FILLET_VENTRAL -> "half_fillet";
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
