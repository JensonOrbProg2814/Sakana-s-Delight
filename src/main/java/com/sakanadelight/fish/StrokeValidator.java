package com.sakanadelight.fish;

/**
 * Pure directional stroke validation shared by client visual feedback and server-side action checks.
 * Board local coordinates: +X points to the cook's left (HEAD end), -X points to the cook's right (TAIL end),
 * +Z points away from the cook (DORSAL / back side), -Z points toward the cook (VENTRAL / belly side).
 */
public final class StrokeValidator {
    /** Minimum stroke travel in board-local scene pixels to register as a deliberate cut or scrape. */
    public static final float MIN_LENGTH = 2.6F;
    /** Minimum cosine similarity with the required direction (~49 degrees cone). */
    public static final float MIN_ALIGNMENT = 0.65F;

    private StrokeValidator() {
    }

    public enum Result {
        VALID,
        TOO_SHORT,
        WRONG_DIRECTION
    }

    public static Result validate(float startX, float startZ, float endX, float endZ, float expectedDirX, float expectedDirZ) {
        return validate(startX, startZ, endX, endZ, expectedDirX, expectedDirZ, MIN_LENGTH, MIN_ALIGNMENT);
    }

    public static Result validate(
            float startX, float startZ,
            float endX, float endZ,
            float expectedDirX, float expectedDirZ,
            float minLength, float minAlignment
    ) {
        float dx = endX - startX;
        float dz = endZ - startZ;
        float lenSq = dx * dx + dz * dz;
        if (lenSq < minLength * minLength) {
            return Result.TOO_SHORT;
        }
        float expLen = (float) Math.hypot(expectedDirX, expectedDirZ);
        if (expLen < 1.0e-5F) {
            return Result.VALID;
        }
        float len = (float) Math.sqrt(lenSq);
        float cos = (dx * expectedDirX + dz * expectedDirZ) / (len * expLen);
        return cos >= minAlignment ? Result.VALID : Result.WRONG_DIRECTION;
    }

    /**
     * Required stroke direction vector {dirX, dirZ} for directional stages, in fish-local scene pixels:
     * Fish lies horizontally with HEAD on +X (cook's left), TAIL on -X (cook's right),
     * DORSAL (back) on +Z (far side), VENTRAL (belly) on -Z (near side).
     */
    public static float[] requiredDirection(PrepStage stage) {
        return switch (stage) {
            // Tight belly incision: from vent (tail side, -X) toward gills (head side, +X)
            case OPEN_BELLY -> new float[] {1.0F, 0.0F};
            // Two-sided descaling / peeling: strictly TAIL (-X) toward HEAD (+X) against the grain on both sides
            case DESCALE_SIDE_1, DESCALE_SIDE_2 -> new float[] {1.0F, 0.0F};
            // Sanmai-oroshi upper fillet on Side 1 or Side 2: HEAD (+X) toward TAIL (-X)
            case FILLET_S1_UPPER, FILLET_S2_UPPER -> new float[] {-1.0F, 0.0F};
            // Sanmai-oroshi lower fillet on Side 1 or Side 2: TAIL (-X) toward HEAD (+X)
            case FILLET_S1_LOWER, FILLET_S2_LOWER -> new float[] {1.0F, 0.0F};
            // Collar chop: straight across the neck from dorsal (+Z) toward ventral (-Z)
            case SEPARATE_HEAD -> new float[] {0.0F, -1.0F};
            // Cod/Salmon Head midline split: straight lengthwise from snout (+X) toward collar (-X)
            case SPLIT_HEAD -> new float[] {-1.0F, 0.0F};
            // Paper-thin Hizu nasal cartilage slicing: crisp downward cuts across the cartilage (+Z -> -Z)
            case SLICE_CARTILAGE -> new float[] {0.0F, -1.0F};
            default -> new float[] {0.0F, 0.0F};
        };
    }

    /**
     * Guide segment {startX, startZ, endX, endZ} relative to fish center (0, 0) for rendering arrows and hit feedback.
     */
    public static float[] guideSegment(PrepStage stage, FishSpecies species) {
        boolean pufferfish = species.isPufferfish();
        float halfX = pufferfish ? 3.1F : 4.2F;
        float bellyZ = pufferfish ? -1.45F : (species == FishSpecies.SALMON ? -0.95F : -1.35F);
        float backZ = pufferfish ? 1.55F : (species == FishSpecies.SALMON ? 0.95F : 1.35F);
        float dorsalScaleZ = pufferfish ? 0.0F : (species == FishSpecies.SALMON ? 0.55F : 0.72F);
        return switch (stage) {
            case OPEN_BELLY -> new float[] {-halfX * 0.65F, bellyZ, halfX * 0.55F, bellyZ};
            case DESCALE_SIDE_1 -> new float[] {-halfX * 0.85F, dorsalScaleZ, halfX * 0.65F, dorsalScaleZ};
            case DESCALE_SIDE_2 -> new float[] {-halfX * 0.85F, -dorsalScaleZ, halfX * 0.65F, -dorsalScaleZ};
            case FILLET_S1_UPPER -> new float[] {halfX * 0.52F, backZ * 0.76F, -halfX * 0.85F, backZ * 0.76F};
            case FILLET_S1_LOWER -> new float[] {-halfX * 0.85F, bellyZ * 0.82F, halfX * 0.52F, bellyZ * 0.82F};
            case FILLET_S2_UPPER -> new float[] {halfX * 0.52F, -backZ * 0.76F, -halfX * 0.85F, -backZ * 0.76F};
            case FILLET_S2_LOWER -> new float[] {-halfX * 0.85F, -bellyZ * 0.82F, halfX * 0.52F, -bellyZ * 0.82F};
            case SEPARATE_HEAD -> {
                float collarX = species.collarX();
                yield new float[] {collarX, 2.8F, collarX, -2.8F};
            }
            case SPLIT_HEAD -> new float[] {4.0F, 0.0F, -4.0F, 0.0F};
            case SLICE_CARTILAGE -> new float[] {0.0F, 2.6F, 0.0F, -2.6F};
            default -> new float[] {0.0F, 0.0F, 0.0F, 0.0F};
        };
    }

    public static float[] guideSegment(PrepStage stage, boolean pufferfish) {
        return guideSegment(stage, pufferfish ? FishSpecies.PUFFERFISH : FishSpecies.COD);
    }
}
