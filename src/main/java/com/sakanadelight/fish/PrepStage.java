package com.sakanadelight.fish;

/**
 * Sequential Japanese fish preparation stages on the Hinoki Manaita.
 */
public enum PrepStage {
    EMPTY("empty"),
    /** Live flopping fish: strike its head with a knife (Ikejime). Skipped if slain by a sword. */
    LIVE("live"),
    /** Dispatched whole fish: slice along the belly from vent toward gills. */
    OPEN_BELLY("open_belly"),
    /** Open belly cavity: visibly inspect and extract each individual organ. */
    EXTRACT_ORGANS("extract_organs"),
    /** Gutted fish: scrape scales (tail -> head) or peel pufferfish spiky skin. */
    DESCALE("descale"),
    /** Clean descaled fish: first Sanmai-oroshi fillet cut along the dorsal spine (head -> tail). */
    FILLET_DORSAL("fillet_dorsal"),
    /** Half-filleted fish: second Sanmai-oroshi fillet cut along the ventral belly (tail -> head). */
    FILLET_VENTRAL("fillet_ventral"),
    /** Exposed skeleton with head attached: cleave the neck collar to separate head block and bones. */
    SEPARATE_HEAD("separate_head");

    private final String id;

    PrepStage(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static PrepStage byId(String id) {
        if (id == null || id.isEmpty()) {
            return EMPTY;
        }
        for (PrepStage stage : values()) {
            if (stage.id.equals(id)) {
                return stage;
            }
        }
        return EMPTY;
    }
}
