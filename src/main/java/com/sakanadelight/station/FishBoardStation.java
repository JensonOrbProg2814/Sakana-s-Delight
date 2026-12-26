package com.sakanadelight.station;

import com.pockyl.diegesis.api.Diegesis;
import com.pockyl.diegesis.api.state.SlotRules;
import com.pockyl.diegesis.api.state.StationSchema;
import com.pockyl.diegesis.api.station.StationType;
import com.sakanadelight.SakanaDelight;
import com.sakanadelight.registry.ModBlocks;
import net.minecraft.resources.ResourceLocation;

/**
 * Diegesis 3D in-world station definition for the Hinoki Fish Cutting Board (Manaita).
 */
public final class FishBoardStation {
    public static final ResourceLocation ID = SakanaDelight.id("fish_board");

    /** Drop-zone slot catching dragged fish/buckets; server handles placement and leaves slot empty. */
    public static final String SLOT_HAND = "hand";

    // Synced station data keys (persisted in FishCuttingBoardBlockEntity via StationHost)
    public static final String KEY_SPECIES = "species";
    public static final String KEY_STAGE = "stage";
    public static final String KEY_ORGANS_MASK = "organs_mask";
    public static final String KEY_FINS_MASK = "fins_mask";
    public static final String KEY_SCALE_PROGRESS = "scale_progress";
    public static final String KEY_TAINTED = "tainted";
    public static final String KEY_FEMALE = "female";
    public static final String KEY_LIVE_START_TICK = "live_start_tick";
    public static final String KEY_LIVE_DODGE = "live_dodge";

    public static final int SCALE_PASSES_PER_SIDE = 2;
    public static final int CARTILAGE_SLICES_REQUIRED = 3;

    // Client -> Server custom actions
    public static final String ACTION_PLACE = "place";
    public static final String ACTION_TAKE = "take";
    public static final String ACTION_SCOOP_LIVE = "scoop_live";
    public static final String ACTION_IKEJIME = "ikejime";
    public static final String ACTION_OPEN_BELLY = "open_belly";
    public static final String ACTION_EXTRACT_ORGAN = "extract_organ";
    public static final String ACTION_SCRAPE_SCALES = "scrape_scales";
    public static final String ACTION_TRIM_FIN = "trim_fin";
    public static final String ACTION_FILLET = "fillet";
    public static final String ACTION_SEPARATE_HEAD = "separate_head";
    public static final String ACTION_SPLIT_HEAD = "split_head";
    public static final String ACTION_SCOOP_EYE = "scoop_eye";
    public static final String ACTION_SLICE_CARTILAGE = "slice_cartilage";
    public static final String ACTION_EXTRACT_SPINAL_CORD = "extract_spinal_cord";

    // Action & effect payload keys
    public static final String PAYLOAD_FROM = "from";
    public static final String PAYLOAD_BY_USE = "by_use";
    public static final String PAYLOAD_SX = "sx";
    public static final String PAYLOAD_SZ = "sz";
    public static final String PAYLOAD_EX = "ex";
    public static final String PAYLOAD_EZ = "ez";
    public static final String PAYLOAD_INDEX = "index";
    public static final String PAYLOAD_CAREFUL = "careful";
    public static final String PAYLOAD_WATER = "water";
    public static final String PAYLOAD_REASON = "reason";
    public static final String PAYLOAD_COLOR = "color";
    public static final String PAYLOAD_DONE = "done";
    public static final String PAYLOAD_PROGRESS = "progress";
    public static final String PAYLOAD_COUNT = "count";
    public static final String PAYLOAD_MASTERY = "mastery";
    public static final String PAYLOAD_SKELETON = "skeleton";
    public static final String PAYLOAD_SIDE = "side";

    // Server -> Client effects
    public static final ResourceLocation EFFECT_PLACED = SakanaDelight.id("fish_placed");
    public static final ResourceLocation EFFECT_TAKEN = SakanaDelight.id("fish_taken");
    public static final ResourceLocation EFFECT_IKEJIME = SakanaDelight.id("fish_ikejime");
    public static final ResourceLocation EFFECT_BELLY_OPENED = SakanaDelight.id("fish_belly_opened");
    public static final ResourceLocation EFFECT_ORGAN_EXTRACTED = SakanaDelight.id("fish_organ_extracted");
    public static final ResourceLocation EFFECT_TOXIN_RUPTURE = SakanaDelight.id("fish_toxin_rupture");
    public static final ResourceLocation EFFECT_BILE_RUPTURE = SakanaDelight.id("fish_bile_rupture");
    public static final ResourceLocation EFFECT_SPLEEN_RUPTURE = SakanaDelight.id("fish_spleen_rupture");
    public static final ResourceLocation EFFECT_SCALES_SCRAPED = SakanaDelight.id("fish_scales_scraped");
    public static final ResourceLocation EFFECT_FIN_TRIMMED = SakanaDelight.id("fish_fin_trimmed");
    public static final ResourceLocation EFFECT_FLIPPED = SakanaDelight.id("fish_flipped");
    public static final ResourceLocation EFFECT_FILLETED = SakanaDelight.id("fish_filleted");
    public static final ResourceLocation EFFECT_HEAD_SEPARATED = SakanaDelight.id("fish_head_separated");
    public static final ResourceLocation EFFECT_HEAD_SPLIT = SakanaDelight.id("cod_head_split");
    public static final ResourceLocation EFFECT_EYE_SCOOPED = SakanaDelight.id("cod_eye_scooped");
    public static final ResourceLocation EFFECT_CARTILAGE_SLICED = SakanaDelight.id("salmon_cartilage_sliced");
    public static final ResourceLocation EFFECT_SPINAL_CORD_EXTRACTED = SakanaDelight.id("salmon_spinal_cord_extracted");
    public static final ResourceLocation EFFECT_WRONG = SakanaDelight.id("fish_wrong");
    public static final ResourceLocation EFFECT_REFUSED = SakanaDelight.id("fish_refused");

    public static final StationSchema SCHEMA = StationSchema.builder()
            .slots(SLOT_HAND, 1, SlotRules.DEFAULT.accepts(stack -> false))
            .build();

    public static StationType TYPE;

    private FishBoardStation() {
    }

    public static void register() {
        TYPE = Diegesis.station(ID)
                .block(() -> ModBlocks.FISH_CUTTING_BOARD)
                .schema(SCHEMA)
                .logic(FishBoardLogic::new)
                .orientation(StationType.Orientation.PLAYER)
                .openWhen((player, pos, state) -> !player.isSecondaryUseActive())
                .register();
    }
}
