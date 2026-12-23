package com.sakanadelight;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.pockyl.diegesis.api.scene.SceneDefinition;
import com.sakanadelight.fish.FishKillHelper;
import com.sakanadelight.fish.FishSpecies;
import com.sakanadelight.fish.PrepStage;
import com.sakanadelight.fish.StrokeValidator;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class SakanaDelightTest {

    @BeforeAll
    static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void prepStageRoundTripAndLegacyMigration() {
        for (PrepStage stage : PrepStage.values()) {
            assertEquals(stage, PrepStage.byId(stage.id()));
        }
        assertEquals(PrepStage.DESCALE_SIDE_1, PrepStage.byId("descale"));
        assertEquals(PrepStage.FILLET_S1_UPPER, PrepStage.byId("fillet_dorsal"));
        assertEquals(PrepStage.FILLET_S1_LOWER, PrepStage.byId("fillet_ventral"));
        assertEquals(PrepStage.EMPTY, PrepStage.byId(""));
        assertEquals(PrepStage.EMPTY, PrepStage.byId(null));
        assertEquals(PrepStage.EMPTY, PrepStage.byId("unknown_stage"));
    }

    @Test
    void directionalStrokeValidationEnforcesTwoSidedJapaneseTechnique() {
        // 1. Open belly: vent (-X) -> gills (+X)
        float[] belly = StrokeValidator.requiredDirection(PrepStage.OPEN_BELLY);
        assertEquals(StrokeValidator.Result.VALID, StrokeValidator.validate(-3.0F, -1.5F, 2.5F, -1.4F, belly[0], belly[1]));
        assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(2.5F, -1.5F, -3.0F, -1.5F, belly[0], belly[1]));
        assertEquals(StrokeValidator.Result.TOO_SHORT, StrokeValidator.validate(0.0F, 0.0F, 1.0F, 0.0F, belly[0], belly[1]));

        // 2. Two-sided descaling: strictly TAIL (-X) -> HEAD (+X) on BOTH Side 1 & Side 2
        for (PrepStage ds : new PrepStage[] {PrepStage.DESCALE_SIDE_1, PrepStage.DESCALE_SIDE_2}) {
            float[] scales = StrokeValidator.requiredDirection(ds);
            assertEquals(StrokeValidator.Result.VALID, StrokeValidator.validate(-3.5F, 0.0F, 2.5F, 0.2F, scales[0], scales[1]));
            assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(2.5F, 0.0F, -3.5F, 0.0F, scales[0], scales[1]));
            assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(0.0F, -3.0F, 0.0F, 3.0F, scales[0], scales[1]));
        }

        // 3. Two-sided Sanmai-oroshi upper fillets: HEAD (+X) -> TAIL (-X)
        for (PrepStage up : new PrepStage[] {PrepStage.FILLET_S1_UPPER, PrepStage.FILLET_S2_UPPER}) {
            float[] dir = StrokeValidator.requiredDirection(up);
            assertEquals(StrokeValidator.Result.VALID, StrokeValidator.validate(2.2F, 1.0F, -3.4F, 0.9F, dir[0], dir[1]));
            assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(-3.4F, 1.0F, 2.2F, 1.0F, dir[0], dir[1]));
        }

        // 4. Two-sided Sanmai-oroshi lower fillets: TAIL (-X) -> HEAD (+X)
        for (PrepStage low : new PrepStage[] {PrepStage.FILLET_S1_LOWER, PrepStage.FILLET_S2_LOWER}) {
            float[] dir = StrokeValidator.requiredDirection(low);
            assertEquals(StrokeValidator.Result.VALID, StrokeValidator.validate(-3.4F, -1.0F, 2.2F, -0.9F, dir[0], dir[1]));
            assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(2.2F, -1.0F, -3.4F, -1.0F, dir[0], dir[1]));
        }

        // Verify flipped Side 2 guide Z sign flips relative to Side 1 for elongated fish
        float[] s1Up = StrokeValidator.guideSegment(PrepStage.FILLET_S1_UPPER, FishSpecies.COD);
        float[] s2Up = StrokeValidator.guideSegment(PrepStage.FILLET_S2_UPPER, FishSpecies.COD);
        assertTrue(s1Up[1] > 0.0F && s2Up[1] < 0.0F, "Side 2 upper guide should flip to -Z dorsal side");

        // 5. Collar separation: across the neck (+Z -> -Z)
        float[] collar = StrokeValidator.requiredDirection(PrepStage.SEPARATE_HEAD);
        assertEquals(StrokeValidator.Result.VALID, StrokeValidator.validate(2.1F, 2.5F, 2.1F, -2.5F, collar[0], collar[1]));
        assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(-3.0F, 0.0F, 3.0F, 0.0F, collar[0], collar[1]));
    }

    @Test
    void fishSpeciesAnatomyFinsAndOrganMasks() {
        // Cod has 7 organs: Heart, Liver, Gall Bladder (BILE), Shirako/Tarako (50/50 sex), Swim Bladder, Stomach, Intestines
        assertEquals(7, FishSpecies.COD.organs().size());
        assertEquals(0b1111111, FishSpecies.COD.fullOrganMask());
        assertEquals(2, FishSpecies.COD.fins().size());
        assertEquals(0b11, FishSpecies.COD.fullFinMask());
        assertEquals(1L, FishSpecies.COD.organs().stream().filter(FishSpecies.OrganDef::isBile).count());
        assertTrue(FishSpecies.COD.organsFor(false).stream().anyMatch(o -> "cod_shirako".equals(o.id())));
        assertTrue(FishSpecies.COD.organsFor(false).stream().noneMatch(o -> "cod_tarako".equals(o.id())));
        assertTrue(FishSpecies.COD.organsFor(true).stream().anyMatch(o -> "cod_tarako".equals(o.id())));
        assertTrue(FishSpecies.COD.organsFor(true).stream().noneMatch(o -> "cod_shirako".equals(o.id())));
        assertTrue(FishSpecies.COD.organsFor(true).stream().anyMatch(o -> "cod_intestines".equals(o.id())));
        assertTrue(FishSpecies.COD.organsFor(true).stream().anyMatch(o -> "cod_gall_bladder".equals(o.id()) && o.isBile() && o.toxic()));
        assertEquals(2, FishSpecies.COD_EYES.size());
        assertEquals(0b11, FishSpecies.fullCodEyeMask());

        assertEquals(5, FishSpecies.SALMON.organs().size());
        assertEquals(0b11111, FishSpecies.SALMON.fullOrganMask());
        assertEquals(2, FishSpecies.SALMON.fins().size());
        assertEquals(0b11, FishSpecies.SALMON.fullFinMask());
        assertTrue(FishSpecies.SALMON.organs().stream().noneMatch(FishSpecies.OrganDef::toxic));

        assertEquals(4, FishSpecies.PUFFERFISH.organs().size());
        assertEquals(0b1111, FishSpecies.PUFFERFISH.fullOrganMask());
        assertEquals(2, FishSpecies.PUFFERFISH.fins().size());
        assertEquals(0b11, FishSpecies.PUFFERFISH.fullFinMask());
        assertEquals(2L, FishSpecies.PUFFERFISH.organs().stream().filter(FishSpecies.OrganDef::isTetrodotoxin).count());
        assertEquals(2L, FishSpecies.PUFFERFISH.organs().stream().filter(o -> !o.toxic()).count());

        assertEquals(FishSpecies.COD, FishSpecies.fromInput(new ItemStack(Items.COD)).orElseThrow());
        assertEquals(FishSpecies.COD, FishSpecies.fromInput(new ItemStack(Items.COD_BUCKET)).orElseThrow());
        assertEquals(FishSpecies.SALMON, FishSpecies.fromInput(new ItemStack(Items.SALMON)).orElseThrow());
        assertEquals(FishSpecies.SALMON, FishSpecies.fromInput(new ItemStack(Items.SALMON_BUCKET)).orElseThrow());
        assertEquals(FishSpecies.PUFFERFISH, FishSpecies.fromInput(new ItemStack(Items.PUFFERFISH)).orElseThrow());
        assertEquals(FishSpecies.PUFFERFISH, FishSpecies.fromInput(new ItemStack(Items.PUFFERFISH_BUCKET)).orElseThrow());
        assertTrue(FishSpecies.fromInput(new ItemStack(Items.TROPICAL_FISH)).isEmpty());
    }

    @Test
    void pyramidStackLayerMathMatches4321() {
        assertArrayEquals(new int[] {1, 0, 0, 0}, com.sakanadelight.block.PyramidStackBlock.pyramidLayerCounts(1));
        assertArrayEquals(new int[] {4, 0, 0, 0}, com.sakanadelight.block.PyramidStackBlock.pyramidLayerCounts(4));
        assertArrayEquals(new int[] {4, 1, 0, 0}, com.sakanadelight.block.PyramidStackBlock.pyramidLayerCounts(5));
        assertArrayEquals(new int[] {4, 3, 0, 0}, com.sakanadelight.block.PyramidStackBlock.pyramidLayerCounts(7));
        assertArrayEquals(new int[] {4, 3, 2, 0}, com.sakanadelight.block.PyramidStackBlock.pyramidLayerCounts(9));
        assertArrayEquals(new int[] {4, 3, 2, 1}, com.sakanadelight.block.PyramidStackBlock.pyramidLayerCounts(10));
    }

    @Test
    void swordKillMarkingAndWeaponDetection() {
        ItemStack cod = new ItemStack(Items.COD);
        assertFalse(FishKillHelper.isSlain(cod));
        FishKillHelper.markSlain(cod);
        assertTrue(FishKillHelper.isSlain(cod));

        assertTrue(FishKillHelper.isDispatchWeapon(new ItemStack(Items.IRON_SWORD)));
        assertTrue(FishKillHelper.isDispatchWeapon(new ItemStack(Items.DIAMOND_SWORD)));
        assertFalse(FishKillHelper.isDispatchWeapon(new ItemStack(Items.IRON_PICKAXE)));
        assertFalse(FishKillHelper.isDispatchWeapon(new ItemStack(Items.FISHING_ROD)));
    }

    @Test
    void diegesisSceneParsesStrictlyThroughRealCodec() throws Exception {
        try (InputStream in = getClass().getClassLoader()
                .getResourceAsStream("assets/sakana_delight/diegesis/scenes/fish_board.json")) {
            assertNotNull(in, "fish_board.json must exist on classpath");
            JsonElement json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            DataResult<SceneDefinition> parsed = SceneDefinition.CODEC.parse(JsonOps.INSTANCE, json);
            assertTrue(parsed.result().isPresent(),
                    () -> "Diegesis strict scene codec rejected fish_board.json: " + parsed.error().map(DataResult.PartialResult::message).orElse("unknown"));
            SceneDefinition scene = parsed.result().get();
            assertTrue(scene.idleVisible(), "Manaita scene should be idle_visible");
            assertTrue(scene.nodes().stream().anyMatch(n -> "work_zone".equals(n.id())), "Missing work_zone node");
            for (int i = 0; i < 7; i++) {
                String nid = "organ_" + i;
                assertTrue(scene.nodes().stream().anyMatch(n -> nid.equals(n.id())), "Missing " + nid + " node");
            }
            assertTrue(scene.nodes().stream().anyMatch(n -> "fin_dorsal".equals(n.id())), "Missing fin_dorsal node");
            assertTrue(scene.nodes().stream().anyMatch(n -> "fin_caudal".equals(n.id())), "Missing fin_caudal node");
            assertTrue(scene.nodes().stream().anyMatch(n -> "fish".equals(n.id())), "Missing fish node");
            assertTrue(scene.nodes().stream().anyMatch(n -> "knife_turn".equals(n.id())), "Missing knife_turn node");
            assertTrue(scene.nodes().stream().anyMatch(n -> "book_open".equals(n.id())), "Missing book_open Cook Book node");
        }
    }

    @Test
    void all3dFindrekFishHeadFinOrganPyramidAndFeastModelsExistAndParse() throws Exception {
        for (FishSpecies species : FishSpecies.values()) {
            // Every stage 3D model (including flipped Side 2 descaling, filleting, and Cod Head split stages!)
            for (PrepStage stage : PrepStage.values()) {
                if (stage == PrepStage.EMPTY || (stage.isHeadPrep() && species != FishSpecies.COD)) {
                    continue;
                }
                assertModelValid("assets/" + species.stageModel(stage).getNamespace()
                        + "/models/" + species.stageModel(stage).getPath() + ".json");
            }
            // Progressive 3D scales / pufferfish spikes for BOTH sides
            for (PrepStage sideStage : new PrepStage[] {PrepStage.DESCALE_SIDE_1, PrepStage.DESCALE_SIDE_2}) {
                for (int rem = 1; rem <= 2; rem++) {
                    assertModelValid("assets/" + species.scaleOverlayModel(sideStage, rem).getNamespace()
                            + "/models/" + species.scaleOverlayModel(sideStage, rem).getPath() + ".json");
                }
            }
            // Separate cuttable 3D Dorsal & Caudal fin models
            for (FishSpecies.FinDef fin : species.fins()) {
                assertModelValid("assets/" + species.finModel(fin).getNamespace()
                        + "/models/" + species.finModel(fin).getPath() + ".json");
            }
            // Exact Findrek 3D Fish Head & Whole Skeleton block models
            assertModelValid("assets/sakana_delight/models/block/" + species.id() + "_head.json");
            assertModelValid("assets/sakana_delight/models/block/" + species.id() + "_skeleton.json");
            // Every 3D blocky organ Diegesis model + crisp 2D sprite inventory item model (including Female Cod Tarako!)
            for (FishSpecies.OrganDef organ : species.allOrganDefs()) {
                assertModelValid("assets/" + organ.modelId().getNamespace()
                        + "/models/" + organ.modelId().getPath() + ".json");
                try (InputStream in = getClass().getClassLoader()
                        .getResourceAsStream("assets/sakana_delight/models/item/" + organ.id() + ".json")) {
                    assertNotNull(in, "Missing 2D item model for organ " + organ.id());
                    JsonElement el = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                    assertEquals("minecraft:item/generated",
                            el.getAsJsonObject().get("parent").getAsString(),
                            "Organ inventory icon must use 2D generated sprite to prevent slot overflow");
                }
            }
        }

        // Cod Eye 3D Diegesis model + 2D item model + Cod Head splitting models
        assertModelValid("assets/sakana_delight/models/diegesis/organ_cod_eye.json");
        assertModelValid("assets/sakana_delight/models/diegesis/cod_head_whole.json");
        assertModelValid("assets/sakana_delight/models/diegesis/cod_head_split.json");

        // Full-size 4-3-2-1 Pyramid models for Cod Head (1..10) & Raw Cod (1..10)
        assertNotNull(getClass().getClassLoader().getResourceAsStream("assets/sakana_delight/blockstates/cod_head.json"));
        assertNotNull(getClass().getClassLoader().getResourceAsStream("assets/sakana_delight/blockstates/cod_pile.json"));
        assertNotNull(getClass().getClassLoader().getResourceAsStream("data/sakana_delight/loot_tables/blocks/cod_pile.json"));
        for (int c = 1; c <= 10; c++) {
            assertModelValid("assets/sakana_delight/models/block/cod_head_pyramid_" + c + ".json");
            assertModelValid("assets/sakana_delight/models/block/cod_pile_" + c + ".json");
        }

        // New Cod Update recipes (Skillet campfire_cooking, Cod Fish Head Stick, Fish Eye Soup, 9-item Tara Nabe Pot!)
        assertNotNull(getClass().getClassLoader().getResourceAsStream("data/sakana_delight/recipes/grilled_cut_cod_head_campfire.json"));
        assertNotNull(getClass().getClassLoader().getResourceAsStream("data/sakana_delight/recipes/cod_fish_head_stick.json"));
        assertNotNull(getClass().getClassLoader().getResourceAsStream("data/sakana_delight/recipes/cooking/fish_eye_soup.json"));
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("data/sakana_delight/recipes/tara_nabe_pot.json")) {
            assertNotNull(in, "Missing tara_nabe_pot.json recipe");
            JsonElement el = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            assertEquals(9, el.getAsJsonObject().getAsJsonArray("ingredients").size(),
                    "Tara Nabe recipe must use all 9 slots of the 3x3 crafting grid");
        }

        // All 5 placeable Japanese Feast Dish blocks (5 serving stages each + blockstates + loot tables + recipes!)
        for (String feast : new String[] {"ara_jiru_pot", "ara_dashi_pot", "tessa_platter_block", "ikura_don_dai", "tara_nabe_pot"}) {
            assertNotNull(getClass().getClassLoader().getResourceAsStream(
                    "assets/sakana_delight/blockstates/" + feast + ".json"), "Missing feast blockstate: " + feast);
            assertNotNull(getClass().getClassLoader().getResourceAsStream(
                    "assets/sakana_delight/models/item/" + feast + ".json"), "Missing feast item model: " + feast);
            assertNotNull(getClass().getClassLoader().getResourceAsStream(
                    "data/sakana_delight/loot_tables/blocks/" + feast + ".json"), "Missing feast loot table: " + feast);
            assertNotNull(getClass().getClassLoader().getResourceAsStream(
                    "data/sakana_delight/recipes/" + feast + ".json"), "Missing feast recipe: " + feast);
            for (int stage = 0; stage <= 4; stage++) {
                assertModelValid("assets/sakana_delight/models/block/" + feast + "_stage" + stage + ".json");
            }
        }
    }

    @Test
    void liveFishMotionDancesAcrossBoardAndRequiresTimedHeadStrike() {
        for (FishSpecies species : FishSpecies.values()) {
            com.sakanadelight.fish.LiveFishMotion.Pose p0 = com.sakanadelight.fish.LiveFishMotion.sample(species, 0.25F, 0);
            com.sakanadelight.fish.LiveFishMotion.Pose p1 = com.sakanadelight.fish.LiveFishMotion.sample(species, 1.35F, 0);
            double travel = Math.hypot(p1.headX() - p0.headX(), p1.headZ() - p0.headZ());
            assertTrue(travel > 1.5, "Live " + species.id() + " should move significantly across the board (moved " + travel + ")");

            // Exact timed strike on the dancing head succeeds
            assertTrue(com.sakanadelight.fish.LiveFishMotion.isHeadHit(species, p1.headX(), p1.headZ(), 1.35F, 0));
            // Striking far away from the current head position misses
            assertFalse(com.sakanadelight.fish.LiveFishMotion.isHeadHit(species, p1.headX() + 5.0F, p1.headZ() - 5.0F, 1.35F, 0));
        }
    }

    private void assertModelValid(String resourcePath) throws Exception {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            assertNotNull(in, "Missing 3D model resource: " + resourcePath);
            JsonElement el = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            assertTrue(el.isJsonObject(), "Model is not JSON object: " + resourcePath);
            assertTrue(el.getAsJsonObject().has("elements"), "3D model missing elements: " + resourcePath);
            assertTrue(el.getAsJsonObject().getAsJsonArray("elements").size() > 0, "3D model has 0 elements: " + resourcePath);
        }
    }
}
