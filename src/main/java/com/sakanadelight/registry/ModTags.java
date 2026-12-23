package com.sakanadelight.registry;

import com.sakanadelight.SakanaDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
    /** Conventional Fabric + Farmer's Delight knife tag; matches all FD knives plus our Deba & Yanagiba knives. */
    public static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM, new ResourceLocation("c", "tools/knives"));
    public static final TagKey<Item> FD_KNIVES = TagKey.create(Registries.ITEM, new ResourceLocation("farmersdelight", "tools/knives"));

    public static final TagKey<Item> FISH_HEADS = TagKey.create(Registries.ITEM, SakanaDelight.id("fish_heads"));
    public static final TagKey<Item> FISH_SKELETONS = TagKey.create(Registries.ITEM, SakanaDelight.id("fish_skeletons"));
    public static final TagKey<Item> FISH_BONES = TagKey.create(Registries.ITEM, SakanaDelight.id("fish_bones"));
    public static final TagKey<Item> FISH_SCALES = TagKey.create(Registries.ITEM, SakanaDelight.id("fish_scales"));
    public static final TagKey<Item> FISH_HEARTS = TagKey.create(Registries.ITEM, SakanaDelight.id("fish_hearts"));
    public static final TagKey<Item> FISH_LIVERS = TagKey.create(Registries.ITEM, SakanaDelight.id("fish_livers"));
    public static final TagKey<Item> FISH_ORGANS = TagKey.create(Registries.ITEM, SakanaDelight.id("fish_organs"));
    public static final TagKey<Item> COD_MILT_OR_ROE = TagKey.create(Registries.ITEM, SakanaDelight.id("cod_milt_or_roe"));
    public static final TagKey<Item> COD_TRIPE = TagKey.create(Registries.ITEM, SakanaDelight.id("cod_tripe"));

    private ModTags() {
    }
}
