package com.sakanadelight.fish;

/**
 * Deterministic, shared client-and-server dancing/flopping trajectory for a live fish placed from a bucket
 * onto the Hinoki Manaita. Because both client visuals and server hit detection sample the same curve from
 * {@code liveStartTick}, players must time their Ikejime strike onto the moving fish's head as it thrashes
 * across the cutting board.
 */
public final class LiveFishMotion {
    /** Tighter strike radius (scene pixels) so players must time their hit on the dancing head. */
    public static final float HEAD_HIT_RADIUS = 1.65F;
    /** Small latency forgiveness window (seconds) around server tick time when validating a strike. */
    public static final float PING_WINDOW_SEC = 0.16F;

    private LiveFishMotion() {
    }

    public record Pose(
            float posX,
            float hopY,
            float posZ,
            float yawDeg,
            float rollDeg,
            float headX,
            float headZ
    ) {
    }

    public static Pose sample(FishSpecies species, float timeSec, int dodgeSeed) {
        float t = Math.max(0.0F, timeSec);
        float phase = dodgeSeed * 1.43F;

        // Distinct agility per species: Salmon is swift & slippery, Cod flops briskly, Pufferfish bounces wildly!
        float speed = switch (species) {
            case SALMON -> 1.85F;
            case COD -> 1.68F;
            case PUFFERFISH -> 1.58F;
        };
        float ampX = species.isPufferfish() ? 3.55F : 2.35F;
        float ampZ = species.isPufferfish() ? 3.15F : 3.25F;

        float u = t * speed + phase;
        // Slippery dart-and-pause cadence: bursts quickly, briefly settles on the board, then darts again!
        float dart = u + 0.34F * (float) Math.sin(u * 2.0F);

        float posX = ampX * (0.68F * (float) Math.sin(dart * 1.18F) + 0.32F * (float) Math.cos(dart * 2.41F + 0.75F));
        float posZ = ampZ * (0.64F * (float) Math.cos(dart * 0.96F + 0.45F) + 0.36F * (float) Math.sin(dart * 2.13F));
        float yawDeg = 62.0F * (float) Math.sin(dart * 1.52F + 0.55F) + 28.0F * (float) Math.cos(dart * 2.83F);

        float hopWave = Math.max(0.0F, (float) Math.sin(u * 2.0F));
        float hopY = hopWave * hopWave * (species.isPufferfish() ? 2.15F : 1.75F);
        float rollDeg = (species.isPufferfish() ? 18.0F : 14.0F)
                * (float) Math.sin(u * 4.2F)
                * (hopWave > 0.15F ? 1.0F : 0.3F);

        // Rotate species' local head target by Diegesis's right-handed Y rotation (JOML rotationYXZ)
        float rad = (float) Math.toRadians(yawDeg);
        float cos = (float) Math.cos(rad);
        float sin = (float) Math.sin(rad);
        float lx = species.headTargetX();
        float lz = species.headTargetZ();
        float headX = posX + lx * cos + lz * sin;
        float headZ = posZ - lx * sin + lz * cos;

        return new Pose(posX, hopY, posZ, yawDeg, rollDeg, headX, headZ);
    }

    /**
     * Validates a player's Ikejime head-strike against the live fish's moving head within a small ping tolerance window.
     */
    public static boolean isHeadHit(FishSpecies species, float clickX, float clickZ, float serverTimeSec, int dodgeSeed) {
        int steps = 8;
        for (int i = -steps; i <= steps; i++) {
            float sampleTime = serverTimeSec + (PING_WINDOW_SEC * i) / steps;
            Pose pose = sample(species, sampleTime, dodgeSeed);
            float dist = (float) Math.hypot(clickX - pose.headX(), clickZ - pose.headZ());
            if (dist <= HEAD_HIT_RADIUS) {
                return true;
            }
        }
        return false;
    }
}
