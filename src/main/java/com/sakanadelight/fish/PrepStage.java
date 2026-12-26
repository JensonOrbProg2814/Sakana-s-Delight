package com.sakanadelight.fish;

/**
 * Sequential Japanese fish preparation stages on the Hinoki Manaita.
 */
public enum PrepStage {
    EMPTY("empty"),
    /** Live flopping bucket fish: strike its dancing head with a knife (Ikejime). Skipped for raw slain fish. */
    LIVE("live"),
    /** Dispatched whole fish: slice a tight ventral incision along the belly from vent toward gills. */
    OPEN_BELLY("open_belly"),
    /** Open tight belly cavity: visibly inspect and extract each cramped 3D organ. */
    EXTRACT_ORGANS("extract_organs"),
    /** Gutted Side 1 (empty belly visible): scrape scales (tail -> head) or peel pufferfish spiky skin. */
    DESCALE_SIDE_1("descale_side_1"),
    /** Gutted Side 2 (flipped, empty belly still visible): scrape remaining scales / peel back spiky skin. */
    DESCALE_SIDE_2("descale_side_2"),
    /** Clean descaled fish: manually cut off the dorsal and caudal (tail) fins with your knife. */
    TRIM_FINS("trim_fins"),
    /** Finless descaled fish, Side 1 upper half: slice dorsal fillet (head -> tail). */
    FILLET_S1_UPPER("fillet_s1_upper"),
    /** Finless fish, Side 1 lower half: slice ventral fillet (tail -> head). */
    FILLET_S1_LOWER("fillet_s1_lower"),
    /** Flipped onto Side 2, upper half: slice Side 2 dorsal fillet (head -> tail). */
    FILLET_S2_UPPER("fillet_s2_upper"),
    /** Flipped onto Side 2, lower half: slice Side 2 ventral fillet (tail -> head). */
    FILLET_S2_LOWER("fillet_s2_lower"),
    /** Exposed finless skeleton with head attached: cleave collar or right-click to keep whole skeleton. */
    SEPARATE_HEAD("separate_head"),
    /** Whole Cod or Salmon Head placed on Manaita: slice down the midline to split it in half. */
    SPLIT_HEAD("split_head"),
    /** Halved Cod or Salmon Head: harvest eyes (and gills, bottled brain & nasal cartilage on Salmon). */
    SCOOP_EYES("scoop_eyes"),
    /** Salmon Nasal Cartilage (Hizu): slice paper-thin with 3 crisp knife strokes. */
    SLICE_CARTILAGE("slice_cartilage"),
    /** Salmon Bones on Manaita: click with a Glass Bottle to extract the gelatinous spinal cord. */
    EXTRACT_SPINAL_CORD("extract_spinal_cord");

    private final String id;

    PrepStage(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public boolean isDescaling() {
        return this == DESCALE_SIDE_1 || this == DESCALE_SIDE_2;
    }

    public boolean isFilleting() {
        return this == FILLET_S1_UPPER
                || this == FILLET_S1_LOWER
                || this == FILLET_S2_UPPER
                || this == FILLET_S2_LOWER;
    }

    public boolean isUpperFillet() {
        return this == FILLET_S1_UPPER || this == FILLET_S2_UPPER;
    }

    public boolean isSide2() {
        return this == DESCALE_SIDE_2 || this == FILLET_S2_UPPER || this == FILLET_S2_LOWER;
    }

    public boolean isHeadPrep() {
        return this == SPLIT_HEAD || this == SCOOP_EYES;
    }

    public boolean isSpecialPrep() {
        return isHeadPrep() || this == SLICE_CARTILAGE || this == EXTRACT_SPINAL_CORD;
    }

    public static PrepStage byId(String id) {
        if (id == null || id.isEmpty()) {
            return EMPTY;
        }
        // Seamless migration for worlds upgrading from earlier builds mid-prep
        if ("descale".equals(id)) {
            return DESCALE_SIDE_1;
        }
        if ("fillet_dorsal".equals(id)) {
            return FILLET_S1_UPPER;
        }
        if ("fillet_ventral".equals(id)) {
            return FILLET_S1_LOWER;
        }
        for (PrepStage stage : values()) {
            if (stage.id.equals(id)) {
                return stage;
            }
        }
        return EMPTY;
    }
}
