package com.sakanadelight.fish;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Persistently tracks each player's live-fish Ikejime count across sessions and boards.
 * Completing 5 Ikejimes on live bucket fish grants a full Minecraft day (24,000 ticks) of Haste II!
 */
public final class IkejimeProgressData extends SavedData {
    public static final int IKEJIME_GOAL = 5;
    /** One full Minecraft day (20 real minutes) of Haste II. */
    public static final int HASTE_DURATION_TICKS = 24_000;
    private static final String DATA_NAME = "sakana_delight_ikejime";

    private final Map<UUID, Integer> counts = new HashMap<>();

    public IkejimeProgressData() {
    }

    public static IkejimeProgressData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(IkejimeProgressData::load, IkejimeProgressData::new, DATA_NAME);
    }

    public static IkejimeProgressData load(CompoundTag tag) {
        IkejimeProgressData data = new IkejimeProgressData();
        CompoundTag map = tag.getCompound("players");
        for (String key : map.getAllKeys()) {
            try {
                data.counts.put(UUID.fromString(key), map.getInt(key));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag map = new CompoundTag();
        for (Map.Entry<UUID, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > 0) {
                map.putInt(entry.getKey().toString(), entry.getValue());
            }
        }
        tag.put("players", map);
        return tag;
    }

    /**
     * Records a successful live Ikejime for {@code player}.
     * Returns {@code 1..4} while building progress, or {@code 5} when mastery triggers (granting Full-Day Haste II and resetting the counter).
     */
    public int recordIkejime(ServerPlayer player) {
        UUID id = player.getUUID();
        int next = counts.getOrDefault(id, 0) + 1;
        if (next >= IKEJIME_GOAL) {
            counts.put(id, 0);
            setDirty();
            // Amplifier 1 = Haste II, duration 24,000 ticks = 1 full Minecraft day!
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, HASTE_DURATION_TICKS, 1, false, true, true));
            return IKEJIME_GOAL;
        }
        counts.put(id, next);
        setDirty();
        return next;
    }
}
