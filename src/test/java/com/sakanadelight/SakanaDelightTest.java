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
    void prepStageRoundTripAndFallback() {
        for (PrepStage stage : PrepStage.values()) {
            assertEquals(stage, PrepStage.byId(stage.id()));
        }
        assertEquals(PrepStage.EMPTY, PrepStage.byId(""));
        assertEquals(PrepStage.EMPTY, PrepStage.byId(null));
        assertEquals(PrepStage.EMPTY, PrepStage.byId("unknown_stage"));
    }

    @Test
    void directionalStrokeValidationEnforcesJapaneseTechnique() {
        // 1. Open belly: vent (-X) -> gills (+X)
        float[] belly = StrokeValidator.requiredDirection(PrepStage.OPEN_BELLY);
        assertEquals(StrokeValidator.Result.VALID, StrokeValidator.validate(-3.0F, -1.5F, 2.5F, -1.4F, belly[0], belly[1]));
        assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(2.5F, -1.5F, -3.0F, -1.5F, belly[0], belly[1]));
        assertEquals(StrokeValidator.Result.TOO_SHORT, StrokeValidator.validate(0.0F, 0.0F, 1.0F, 0.0F, belly[0], belly[1]));

        // 2. Descaling: strictly TAIL (-X) -> HEAD (+X) against the grain
        float[] scales = StrokeValidator.requiredDirection(PrepStage.DESCALE);
        assertEquals(StrokeValidator.Result.VALID, StrokeValidator.validate(-3.5F, 0.0F, 2.5F, 0.2F, scales[0], scales[1]));
        assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(2.5F, 0.0F, -3.5F, 0.0F, scales[0], scales[1]));
        assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(0.0F, -3.0F, 0.0F, 3.0F, scales[0], scales[1]));

        // 3. Sanmai-oroshi dorsal fillet: HEAD (+X) -> TAIL (-X)
        float[] dorsal = StrokeValidator.requiredDirection(PrepStage.FILLET_DORSAL);
        assertEquals(StrokeValidator.Result.VALID, StrokeValidator.validate(2.2F, 1.2F, -3.4F, 1.1F, dorsal[0], dorsal[1]));
        assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(-3.4F, 1.2F, 2.2F, 1.2F, dorsal[0], dorsal[1]));

        // 4. Sanmai-oroshi ventral fillet: TAIL (-X) -> HEAD (+X)
        float[] ventral = StrokeValidator.requiredDirection(PrepStage.FILLET_VENTRAL);
        assertEquals(StrokeValidator.Result.VALID, StrokeValidator.validate(-3.4F, -1.2F, 2.2F, -1.1F, ventral[0], ventral[1]));
        assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(2.2F, -1.2F, -3.4F, -1.2F, ventral[0], ventral[1]));

        // 5. Collar separation: across the neck (+Z -> -Z)
        float[] collar = StrokeValidator.requiredDirection(PrepStage.SEPARATE_HEAD);
        assertEquals(StrokeValidator.Result.VALID, StrokeValidator.validate(2.1F, 2.5F, 2.1F, -2.5F, collar[0], collar[1]));
        assertEquals(StrokeValidator.Result.WRONG_DIRECTION, StrokeValidator.validate(-3.0F, 0.0F, 3.0F, 0.0F, collar[0], collar[1]));
    }

    @Test
    void fishSpeciesAnatomyAndOrganMasks() {
        assertEquals(5, FishSpecies.COD.organs().size());
        assertEquals(0b11111, FishSpecies.COD.fullOrganMask());
        assertTrue(FishSpecies.COD.organs().stream().noneMatch(FishSpecies.OrganDef::toxic));

        assertEquals(5, FishSpecies.SALMON.organs().size());
        assertEquals(0b11111, FishSpecies.SALMON.fullOrganMask());
        assertTrue(FishSpecies.SALMON.organs().stream().noneMatch(FishSpecies.OrganDef::toxic));

        assertEquals(4, FishSpecies.PUFFERFISH.organs().size());
        assertEquals(0b1111, FishSpecies.PUFFERFISH.fullOrganMask());
        assertEquals(2L, FishSpecies.PUFFERFISH.organs().stream().filter(FishSpecies.OrganDef::toxic).count());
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
            assertTrue(scene.nodes().stream().anyMatch(n -> "organ_0".equals(n.id())), "Missing organ_0 node");
            assertTrue(scene.nodes().stream().anyMatch(n -> "organ_4".equals(n.id())), "Missing organ_4 node");
            assertTrue(scene.nodes().stream().anyMatch(n -> "fish".equals(n.id())), "Missing fish node");
            assertTrue(scene.nodes().stream().anyMatch(n -> "knife_turn".equals(n.id())), "Missing knife_turn node");
            assertTrue(scene.nodes().stream().anyMatch(n -> "book_open".equals(n.id())), "Missing book_open Cook Book node");
        }
    }

    @Test
    void all3dFindrekFishHeadAndOrganModelsExistAndParse() throws Exception {
        for (FishSpecies species : FishSpecies.values()) {
            // Every stage 3D model
            for (PrepStage stage : PrepStage.values()) {
                if (stage == PrepStage.EMPTY) {
                    continue;
                }
                assertModelValid("assets/" + species.stageModel(stage).getNamespace()
                        + "/models/" + species.stageModel(stage).getPath() + ".json");
            }
            // Progressive 3D scales / pufferfish spikes
            for (int rem = 1; rem <= 3; rem++) {
                assertModelValid("assets/" + species.scaleOverlayModel(rem).getNamespace()
                        + "/models/" + species.scaleOverlayModel(rem).getPath() + ".json");
            }
            // Exact Findrek 3D Fish Head & Whole Skeleton block models
            assertModelValid("assets/sakana_delight/models/block/" + species.id() + "_head.json");
            assertModelValid("assets/sakana_delight/models/block/" + species.id() + "_skeleton.json");
            assertNotNull(getClass().getClassLoader().getResourceAsStream(
                    "assets/sakana_delight/blockstates/" + species.id() + "_skeleton.json"),
                    "Missing skeleton blockstate for " + species.id());
            // Every 3D blocky organ Diegesis model + crisp 2D sprite inventory item model
            for (FishSpecies.OrganDef organ : species.organs()) {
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
