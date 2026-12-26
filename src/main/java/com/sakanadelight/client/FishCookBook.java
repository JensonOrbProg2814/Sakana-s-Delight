package com.sakanadelight.client;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.BookTab;
import com.sakanadelight.SakanaDelight;
import com.sakanadelight.fish.FishSpecies;
import com.sakanadelight.fish.PrepStage;
import com.sakanadelight.registry.ModItems;
import com.sakanadelight.registry.ModTags;
import com.sakanadelight.station.FishBoardStation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Interactive 3D Japanese Fish Cook Book floating on the left side of the Hinoki Manaita.
 * Lists all Cod, Salmon, and Pufferfish butchery yields (organs, fillets, heads, bones, scales)
 * plus every authentic Japanese organ, head, bone, and knife recipe.
 * Clicking a fish prep entry places that fish (or fish bucket) from inventory straight onto an empty Manaita!
 */
public final class FishCookBook implements BookSource {
    private static final String TAB_PREP = "prep";
    private static final String TAB_ORGANS = "organs";
    private static final String TAB_KABUTO = "kabuto";

    private static final ResourceLocation FD_COOKING_POT_ITEM = new ResourceLocation("farmersdelight", "cooking_pot");
    private static final ResourceLocation FD_COOKING_TYPE = new ResourceLocation("farmersdelight", "cooking");

    private Level cachedLevel;
    private int cachedRecipeCount = -1;
    private List<BookPage> cachedPages = List.of();
    private final Map<Object, FishSpecies> prepPageSpecies = new HashMap<>();

    public FishCookBook(StationView view) {
    }

    @Override
    public boolean openByDefault() {
        return true;
    }

    @Override
    public String memory() {
        return FishBoardStation.ID.toString();
    }

    @Override
    public boolean hasFilter() {
        return true;
    }

    @Override
    public ItemStack filterIcon() {
        return new ItemStack(ModItems.FISH_CUTTING_BOARD);
    }

    @Override
    public List<BookTab> tabs(StationView view) {
        return List.of(
                BookTab.all(new ItemStack(Items.COMPASS), Component.translatable("sakana_delight.book.tab.all")),
                new BookTab(TAB_PREP, new ItemStack(ModItems.DEBA_KNIFE), Component.translatable("sakana_delight.book.tab.prep")),
                new BookTab(TAB_ORGANS, new ItemStack(ModItems.IKURA_DON), Component.translatable("sakana_delight.book.tab.organs")),
                new BookTab(TAB_KABUTO, new ItemStack(ModItems.KABUTOYAKI), Component.translatable("sakana_delight.book.tab.kabuto"))
        );
    }

    @Override
    public List<BookPage> pages(StationView view) {
        Level level = view.level();
        int recipeCount = level.getRecipeManager().getRecipes().size();
        if (level == cachedLevel && recipeCount == cachedRecipeCount && !cachedPages.isEmpty()) {
            return cachedPages;
        }
        cachedLevel = level;
        cachedRecipeCount = recipeCount;
        prepPageSpecies.clear();

        List<BookPage> pages = new ArrayList<>();
        addFishPrepPages(pages);
        addModDishPages(level, pages);
        cachedPages = List.copyOf(pages);
        return cachedPages;
    }

    private void addFishPrepPages(List<BookPage> pages) {
        Ingredient knifeIng = Ingredient.of(ModTags.KNIVES);
        ItemStack boardIcon = new ItemStack(ModItems.FISH_CUTTING_BOARD);

        for (FishSpecies species : FishSpecies.values()) {
            Ingredient fishIng = Ingredient.of(species.rawItem(), species.bucketItem());
            List<Ingredient> prepInputs = List.of(fishIng, knifeIng);

            // Primary fillet page for this fish (shows Head, Bones, Scales in the foot!)
            ResourceLocation mainKey = SakanaDelight.id("prep/" + species.id());
            List<ItemStack> mainFoot = List.of(
                    new ItemStack(species.headItem()),
                    new ItemStack(species.bonesItem()),
                    new ItemStack(species.scalesItem())
            );
            pages.add(new BookPage(
                    mainKey,
                    new ItemStack(species.filletItem(false), 4),
                    prepInputs,
                    mainFoot,
                    null,
                    TAB_PREP,
                    null
            ));
            prepPageSpecies.put(mainKey, species);

            // Individual organ pages so clicking an organ inside ANY Japanese dish jumps straight to how to butcher it!
            for (FishSpecies.OrganDef organ : species.allOrganDefs()) {
                ResourceLocation orgKey = SakanaDelight.id("prep/" + species.id() + "/" + organ.id());
                Component note = Component.translatable(
                        organ.toxic() ? "sakana_delight.book.note.extract_careful" : "sakana_delight.book.note.extract_knife"
                );
                pages.add(new BookPage(
                        orgKey,
                        new ItemStack(organ.item()),
                        prepInputs,
                        List.of(boardIcon),
                        note,
                        TAB_PREP,
                        null
                ));
                prepPageSpecies.put(orgKey, species);
            }

            // Head, Bones, Whole Skeleton & Scales / Skin yield pages
            addYieldPage(pages, species, "skeleton", species.skeletonItem(), prepInputs, boardIcon, "sakana_delight.book.note.keep_skeleton");
            addYieldPage(pages, species, "head", species.headItem(), prepInputs, boardIcon, "sakana_delight.book.note.chop_collar");
            addYieldPage(pages, species, "bones", species.bonesItem(), prepInputs, boardIcon, "sakana_delight.book.note.chop_collar");
            addYieldPage(pages, species, "scales", species.scalesItem(), prepInputs, boardIcon,
                    species.isPufferfish() ? "sakana_delight.book.note.peel_skin" : "sakana_delight.book.note.scrape_scales");
        }

        // Cod Head Splitting -> Cut Cod Head (x2) & Cod Eye (x2) on the Hinoki Manaita!
        List<Ingredient> headSplitInputs = List.of(Ingredient.of(ModItems.COD_HEAD), knifeIng);
        ResourceLocation cutHeadKey = SakanaDelight.id("prep/cod_head/cut_cod_head");
        pages.add(new BookPage(
                cutHeadKey,
                new ItemStack(ModItems.CUT_COD_HEAD, 2),
                headSplitInputs,
                List.of(new ItemStack(ModItems.COD_EYE, 2), boardIcon),
                Component.translatable("sakana_delight.book.note.split_head"),
                TAB_PREP,
                null
        ));
        ResourceLocation codEyeKey = SakanaDelight.id("prep/cod_head/cod_eye");
        pages.add(new BookPage(
                codEyeKey,
                new ItemStack(ModItems.COD_EYE, 2),
                headSplitInputs,
                List.of(new ItemStack(ModItems.CUT_COD_HEAD, 2), boardIcon),
                Component.translatable("sakana_delight.book.note.scoop_eyes"),
                TAB_PREP,
                null
        ));
        // Salmon Head Splitting -> Cut Salmon Head (x2), Salmon Eye (x2), Gills, Brain (Bottle), Nasal Cartilage!
        List<Ingredient> salmonHeadInputs = List.of(Ingredient.of(ModItems.SALMON_HEAD), knifeIng);
        List<Ingredient> salmonHeadBottleInputs = List.of(Ingredient.of(ModItems.SALMON_HEAD), knifeIng, Ingredient.of(Items.GLASS_BOTTLE));
        pages.add(new BookPage(
                SakanaDelight.id("prep/salmon_head/cut_salmon_head"),
                new ItemStack(ModItems.CUT_SALMON_HEAD, 2),
                salmonHeadInputs,
                List.of(new ItemStack(ModItems.SALMON_EYE, 2), new ItemStack(ModItems.SALMON_GILLS), boardIcon),
                Component.translatable("sakana_delight.book.note.split_head_salmon"),
                TAB_PREP,
                null
        ));
        pages.add(new BookPage(
                SakanaDelight.id("prep/salmon_head/salmon_eye"),
                new ItemStack(ModItems.SALMON_EYE, 2),
                salmonHeadInputs,
                List.of(new ItemStack(ModItems.CUT_SALMON_HEAD, 2), boardIcon),
                Component.translatable("sakana_delight.book.note.scoop_eyes_salmon"),
                TAB_PREP,
                null
        ));
        pages.add(new BookPage(
                SakanaDelight.id("prep/salmon_head/salmon_gills"),
                new ItemStack(ModItems.SALMON_GILLS),
                salmonHeadInputs,
                List.of(boardIcon),
                Component.translatable("sakana_delight.book.note.scoop_eyes_salmon"),
                TAB_PREP,
                null
        ));
        pages.add(new BookPage(
                SakanaDelight.id("prep/salmon_head/salmon_brain_bottle"),
                new ItemStack(ModItems.SALMON_BRAIN_BOTTLE),
                salmonHeadBottleInputs,
                List.of(boardIcon),
                Component.translatable("sakana_delight.book.note.scoop_brain_bottle"),
                TAB_PREP,
                null
        ));
        pages.add(new BookPage(
                SakanaDelight.id("prep/salmon_head/salmon_nasal_cartilage"),
                new ItemStack(ModItems.SALMON_NASAL_CARTILAGE),
                salmonHeadInputs,
                List.of(boardIcon),
                Component.translatable("sakana_delight.book.note.scoop_eyes_salmon"),
                TAB_PREP,
                null
        ));

        // Salmon Nasal Cartilage -> Paper-Thin Slices on Manaita -> Bottled -> Ages into Hizu-Namasu!
        pages.add(new BookPage(
                SakanaDelight.id("prep/salmon_cartilage/thin_salmon_cartilage"),
                new ItemStack(ModItems.THIN_SALMON_CARTILAGE),
                List.of(Ingredient.of(ModItems.SALMON_NASAL_CARTILAGE), knifeIng),
                List.of(boardIcon),
                Component.translatable("sakana_delight.book.note.slice_cartilage"),
                TAB_PREP,
                null
        ));
        pages.add(new BookPage(
                SakanaDelight.id("prep/salmon_cartilage/hizu_namasu"),
                new ItemStack(ModItems.HIZU_NAMASU),
                List.of(Ingredient.of(ModItems.BOTTLED_SALMON_CARTILAGE)),
                List.of(new ItemStack(Items.CLOCK)),
                Component.translatable("sakana_delight.book.note.age_hizu_namasu"),
                TAB_ORGANS,
                null
        ));

        // Salmon Bones + Glass Bottle -> Gelatinous Spinal Cord!
        pages.add(new BookPage(
                SakanaDelight.id("prep/salmon_bones/salmon_spinal_cord"),
                new ItemStack(ModItems.SALMON_SPINAL_CORD),
                List.of(Ingredient.of(ModItems.SALMON_BONES), Ingredient.of(Items.GLASS_BOTTLE)),
                List.of(boardIcon),
                Component.translatable("sakana_delight.book.note.extract_spinal_cord"),
                TAB_PREP,
                null
        ));
    }

    private void addYieldPage(
            List<BookPage> pages,
            FishSpecies species,
            String suffix,
            Item yieldItem,
            List<Ingredient> inputs,
            ItemStack boardIcon,
            String noteKey
    ) {
        ResourceLocation key = SakanaDelight.id("prep/" + species.id() + "/" + suffix);
        pages.add(new BookPage(
                key,
                new ItemStack(yieldItem),
                inputs,
                List.of(boardIcon),
                Component.translatable(noteKey),
                TAB_PREP,
                null
        ));
        prepPageSpecies.put(key, species);
    }

    private void addModDishPages(Level level, List<BookPage> pages) {
        RegistryAccess access = level.registryAccess();
        Item fishStew = BuiltInRegistries.ITEM.get(new ResourceLocation("farmersdelight", "fish_stew"));
        Set<Item> kabutoItems = Set.of(
                ModItems.KABUTOYAKI,
                ModItems.GRILLED_CUT_COD_HEAD,
                ModItems.COD_FISH_HEAD_STICK,
                ModItems.GRILLED_COD_HEART,
                ModItems.COD_HEARTS_ON_A_STICK,
                ModItems.GRILLED_SALMON_HEART,
                ModItems.SALMON_HEART_ON_A_STICK,
                ModItems.FISH_EYE_SOUP,
                ModItems.SAKE_KABUTO_NI,
                ModItems.SAKE_MEDAMA_NI,
                ModItems.SAKE_ERA_KARAAGE,
                ModItems.TARA_NABE_POT,
                ModItems.ARA_JIRU,
                ModItems.ARA_DASHI,
                ModItems.ARA_JIRU_POT,
                ModItems.ARA_DASHI_POT,
                ModItems.HONE_SENBEI,
                ModItems.UROKO_SENBEI,
                ModItems.DEBA_KNIFE,
                ModItems.YANAGIBA_KNIFE,
                ModItems.FISH_CUTTING_BOARD,
                Items.BONE_MEAL,
                fishStew
        );

        // Deduplicate furnace/campfire/smoker variants per output item, while keeping distinct Cooking Pot recipes!
        Map<String, Recipe<?>> bestByKey = new LinkedHashMap<>();
        List<Recipe<?>> modRecipes = new ArrayList<>();
        for (Recipe<?> recipe : level.getRecipeManager().getRecipes()) {
            if (SakanaDelight.MOD_ID.equals(recipe.getId().getNamespace())) {
                modRecipes.add(recipe);
            }
        }
        modRecipes.sort(Comparator.comparing(r -> r.getId().toString()));

        for (Recipe<?> recipe : modRecipes) {
            ItemStack out = recipe.getResultItem(access);
            if (out.isEmpty()) {
                continue;
            }
            ResourceLocation typeId = BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType());
            String dedupeKey = FD_COOKING_TYPE.equals(typeId)
                    ? recipe.getId().toString()
                    : BuiltInRegistries.ITEM.getKey(out.getItem()).toString();
            Recipe<?> prev = bestByKey.get(dedupeKey);
            if (prev == null || recipePriority(recipe) > recipePriority(prev)) {
                bestByKey.put(dedupeKey, recipe);
            }
        }

        Item potItem = BuiltInRegistries.ITEM.get(FD_COOKING_POT_ITEM);
        for (Recipe<?> recipe : bestByKey.values()) {
            ItemStack result = recipe.getResultItem(access).copy();
            List<Ingredient> ingredients = new ArrayList<>();
            for (Ingredient ing : recipe.getIngredients()) {
                if (!ing.isEmpty()) {
                    ingredients.add(ing);
                }
            }
            if (ingredients.isEmpty()) {
                continue;
            }
            ResourceLocation typeId = BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType());
            ItemStack stationIcon;
            Component stationNote;
            if (FD_COOKING_TYPE.equals(typeId)) {
                stationIcon = new ItemStack(potItem == Items.AIR ? Items.CAULDRON : potItem);
                stationNote = Component.translatable("sakana_delight.book.station.pot");
            } else if (recipe.getType() == RecipeType.CRAFTING) {
                stationIcon = new ItemStack(Items.CRAFTING_TABLE);
                stationNote = Component.translatable("sakana_delight.book.station.craft");
            } else {
                stationIcon = new ItemStack(Items.CAMPFIRE);
                stationNote = Component.translatable("sakana_delight.book.station.grill");
            }

            String tab = kabutoItems.contains(result.getItem()) ? TAB_KABUTO : TAB_ORGANS;
            pages.add(new BookPage(
                    recipe.getId(),
                    result,
                    ingredients,
                    List.of(stationIcon),
                    stationNote,
                    tab,
                    null
            ));
        }
    }

    private static int recipePriority(Recipe<?> recipe) {
        ResourceLocation typeId = BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType());
        if (FD_COOKING_TYPE.equals(typeId)) {
            return 4;
        }
        if (recipe.getType() == RecipeType.CRAFTING) {
            return 3;
        }
        if (recipe.getType() == RecipeType.CAMPFIRE_COOKING) {
            return 2;
        }
        if (recipe.getType() == RecipeType.SMOKING) {
            return 1;
        }
        return 0;
    }

    @Override
    public void picked(StationView view, BookPage page, boolean shift) {
        PrepStage stage = PrepStage.byId(view.state().data().getString(FishBoardStation.KEY_STAGE));
        if (stage != PrepStage.EMPTY) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (page.key() instanceof ResourceLocation rl) {
            Item directInput = null;
            if (rl.getPath().startsWith("prep/cod_head/")) {
                directInput = ModItems.COD_HEAD;
            } else if (rl.getPath().startsWith("prep/salmon_head/")) {
                directInput = ModItems.SALMON_HEAD;
            } else if (rl.getPath().equals("prep/salmon_cartilage/thin_salmon_cartilage")) {
                directInput = ModItems.SALMON_NASAL_CARTILAGE;
            } else if (rl.getPath().startsWith("prep/salmon_bones/")) {
                directInput = ModItems.SALMON_BONES;
            }
            if (directInput != null) {
                int slot = findItemSlot(player.getInventory(), directInput);
                if (slot >= 0) {
                    CompoundTag payload = new CompoundTag();
                    payload.putInt(FishBoardStation.PAYLOAD_FROM, slot);
                    payload.putBoolean(FishBoardStation.PAYLOAD_BY_USE, false);
                    view.sendAction(FishBoardStation.ACTION_PLACE, payload);
                }
                return;
            }
        }
        FishSpecies species = prepPageSpecies.get(page.key());
        if (species == null) {
            return;
        }
        int slot = findFishSlot(player.getInventory(), species);
        if (slot < 0) {
            return;
        }
        CompoundTag payload = new CompoundTag();
        payload.putInt(FishBoardStation.PAYLOAD_FROM, slot);
        payload.putBoolean(FishBoardStation.PAYLOAD_BY_USE, false);
        view.sendAction(FishBoardStation.ACTION_PLACE, payload);
    }

    private static int findItemSlot(Inventory inv, Item item) {
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.is(item)) {
                return i;
            }
        }
        return -1;
    }

    private static int findFishSlot(Inventory inv, FishSpecies species) {
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && (st.is(species.rawItem()) || st.is(species.bucketItem()))) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Object current(StationView view) {
        PrepStage stage = PrepStage.byId(view.state().data().getString(FishBoardStation.KEY_STAGE));
        Optional<FishSpecies> sp = FishSpecies.byId(view.state().data().getString(FishBoardStation.KEY_SPECIES));
        if (stage.isHeadPrep()) {
            return sp.orElse(FishSpecies.COD) == FishSpecies.SALMON
                    ? SakanaDelight.id("prep/salmon_head/cut_salmon_head")
                    : SakanaDelight.id("prep/cod_head/cut_cod_head");
        }
        if (stage == PrepStage.SLICE_CARTILAGE) {
            return SakanaDelight.id("prep/salmon_cartilage/thin_salmon_cartilage");
        }
        if (stage == PrepStage.EXTRACT_SPINAL_CORD) {
            return SakanaDelight.id("prep/salmon_bones/salmon_spinal_cord");
        }
        return sp.map(s -> SakanaDelight.id("prep/" + s.id())).orElse(null);
    }

    @Override
    public List<ItemStack> inStation(StationView view) {
        PrepStage stage = PrepStage.byId(view.state().data().getString(FishBoardStation.KEY_STAGE));
        Optional<FishSpecies> sp = FishSpecies.byId(view.state().data().getString(FishBoardStation.KEY_SPECIES));
        if (stage.isHeadPrep()) {
            return List.of(new ItemStack(sp.orElse(FishSpecies.COD) == FishSpecies.SALMON ? ModItems.SALMON_HEAD : ModItems.COD_HEAD));
        }
        if (stage == PrepStage.SLICE_CARTILAGE) {
            return List.of(new ItemStack(ModItems.SALMON_NASAL_CARTILAGE));
        }
        if (stage == PrepStage.EXTRACT_SPINAL_CORD) {
            return List.of(new ItemStack(ModItems.SALMON_BONES));
        }
        return sp.map(s -> List.of(new ItemStack(s.rawItem()))).orElse(List.of());
    }
}
