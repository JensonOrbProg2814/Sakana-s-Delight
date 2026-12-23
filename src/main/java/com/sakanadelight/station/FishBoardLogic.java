package com.sakanadelight.station;

import com.pockyl.diegesis.api.state.SlotRef;
import com.pockyl.diegesis.api.state.StationState;
import com.pockyl.diegesis.api.station.StationContext;
import com.pockyl.diegesis.api.station.StationLogic;
import com.sakanadelight.fish.FishBucketHandler;
import com.sakanadelight.fish.FishKillHelper;
import com.sakanadelight.fish.FishSpecies;
import com.sakanadelight.fish.IkejimeProgressData;
import com.sakanadelight.fish.LiveFishMotion;
import com.sakanadelight.fish.PrepStage;
import com.sakanadelight.fish.StrokeValidator;
import com.sakanadelight.item.JapaneseKnifeItem;
import com.sakanadelight.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Optional;

/**
 * Authoritative server-side rules for Japanese fish preparation on the Hinoki Manaita.
 */
public final class FishBoardLogic implements StationLogic {
    private static final int ACTION_COOLDOWN_TICKS = 3;
    private long lastActionTick = -ACTION_COOLDOWN_TICKS;

    public FishBoardLogic(StationContext station) {
    }

    @Override
    public boolean mayPlace(StationContext station, Player player, SlotRef slot, ItemStack stack) {
        return false;
    }

    @Override
    public boolean mayTake(StationContext station, Player player, SlotRef slot) {
        return false;
    }

    @Override
    public void onCustomAction(StationContext station, Player player, String action, CompoundTag data) {
        if (station.isClientSide()) {
            return;
        }
        switch (action) {
            case FishBoardStation.ACTION_PLACE -> handlePlace(
                    station, player,
                    data.contains(FishBoardStation.PAYLOAD_FROM) ? data.getInt(FishBoardStation.PAYLOAD_FROM) : -1,
                    data.getBoolean(FishBoardStation.PAYLOAD_BY_USE)
            );
            case FishBoardStation.ACTION_TAKE -> handleTake(station, player);
            case FishBoardStation.ACTION_SCOOP_LIVE -> handleScoopLive(station, player);
            case FishBoardStation.ACTION_IKEJIME -> handleIkejime(station, player, data);
            case FishBoardStation.ACTION_OPEN_BELLY -> handleOpenBelly(station, player, data);
            case FishBoardStation.ACTION_EXTRACT_ORGAN -> handleExtractOrgan(station, player, data);
            case FishBoardStation.ACTION_SCRAPE_SCALES -> handleScrapeScales(station, player, data);
            case FishBoardStation.ACTION_TRIM_FIN -> handleTrimFin(station, player, data);
            case FishBoardStation.ACTION_FILLET -> handleFillet(station, player, data);
            case FishBoardStation.ACTION_SEPARATE_HEAD -> handleSeparateHead(station, player, data);
            case FishBoardStation.ACTION_SPLIT_HEAD -> handleSplitHead(station, player, data);
            case FishBoardStation.ACTION_SCOOP_EYE -> handleScoopEye(station, player, data);
            default -> {
            }
        }
    }

    private boolean throttle(StationContext station) {
        long now = station.level().getGameTime();
        if (now - lastActionTick < ACTION_COOLDOWN_TICKS) {
            return true;
        }
        lastActionTick = now;
        return false;
    }

    private void handlePlace(StationContext station, Player player, int fromSlot, boolean byUse) {
        if (fromSlot >= Inventory.INVENTORY_SIZE && fromSlot != Inventory.SLOT_OFFHAND) {
            return;
        }
        StationState state = station.state();
        CompoundTag boardData = state.data();
        PrepStage stage = PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE));
        if (stage != PrepStage.EMPTY) {
            if (!byUse) {
                station.effect(FishBoardStation.EFFECT_REFUSED, "surface", reasonTag("board_occupied"));
            }
            return;
        }

        ItemStack source = fromSlot >= 0 ? player.getInventory().getItem(fromSlot) : player.inventoryMenu.getCarried();

        // Placing a whole Cod Head onto the Manaita lets the cook split it in half and scoop out the Cod Eyes!
        if (FishSpecies.isCodHead(source)) {
            if (!player.getAbilities().instabuild) {
                source.shrink(1);
                if (fromSlot >= 0) {
                    player.getInventory().setItem(fromSlot, source.isEmpty() ? ItemStack.EMPTY : source);
                } else {
                    player.inventoryMenu.setCarried(source.isEmpty() ? ItemStack.EMPTY : source);
                }
            }
            boardData.putString(FishBoardStation.KEY_SPECIES, FishSpecies.COD.id());
            boardData.putString(FishBoardStation.KEY_STAGE, PrepStage.SPLIT_HEAD.id());
            boardData.putInt(FishBoardStation.KEY_ORGANS_MASK, 0);
            boardData.putInt(FishBoardStation.KEY_FINS_MASK, 0);
            boardData.putInt(FishBoardStation.KEY_SCALE_PROGRESS, 0);
            boardData.putBoolean(FishBoardStation.KEY_TAINTED, false);
            boardData.putBoolean(FishBoardStation.KEY_FEMALE, false);
            boardData.putLong(FishBoardStation.KEY_LIVE_START_TICK, 0L);
            boardData.putInt(FishBoardStation.KEY_LIVE_DODGE, 0);
            state.setData(boardData);

            CompoundTag fx = new CompoundTag();
            fx.putBoolean(FishBoardStation.PAYLOAD_WATER, false);
            fx.putString(FishBoardStation.KEY_SPECIES, FishSpecies.COD.id());
            station.effect(FishBoardStation.EFFECT_PLACED, "fish", fx);
            return;
        }

        Optional<FishSpecies> optSpecies = FishSpecies.fromInput(source);
        if (optSpecies.isEmpty()) {
            if (!byUse) {
                station.effect(FishBoardStation.EFFECT_REFUSED, "surface", reasonTag("only_supported_fish"));
            }
            return;
        }

        FishSpecies species = optSpecies.get();
        // Bucket fish are ALIVE -> require dancing Ikejime challenge (5x grants Full-Day Haste II!).
        // Raw fish items are already slain -> skip Ikejime and go straight into gutting!
        boolean fromBucket = FishSpecies.isBucket(source);
        // 50/50 roll for Male (Shirako) vs Female (Tarako) Cod!
        boolean female = species == FishSpecies.COD && station.level().getRandom().nextBoolean();

        if (!player.getAbilities().instabuild) {
            source.shrink(1);
            if (fromSlot >= 0) {
                player.getInventory().setItem(fromSlot, source.isEmpty() ? ItemStack.EMPTY : source);
            } else {
                player.inventoryMenu.setCarried(source.isEmpty() ? ItemStack.EMPTY : source);
            }
            if (fromBucket) {
                give(player, new ItemStack(Items.BUCKET));
            }
        }

        boardData.putString(FishBoardStation.KEY_SPECIES, species.id());
        boardData.putString(FishBoardStation.KEY_STAGE, (fromBucket ? PrepStage.LIVE : PrepStage.OPEN_BELLY).id());
        boardData.putInt(FishBoardStation.KEY_ORGANS_MASK, 0);
        boardData.putInt(FishBoardStation.KEY_FINS_MASK, 0);
        boardData.putInt(FishBoardStation.KEY_SCALE_PROGRESS, 0);
        boardData.putBoolean(FishBoardStation.KEY_TAINTED, false);
        boardData.putBoolean(FishBoardStation.KEY_FEMALE, female);
        boardData.putLong(FishBoardStation.KEY_LIVE_START_TICK, station.level().getGameTime());
        boardData.putInt(FishBoardStation.KEY_LIVE_DODGE, 0);
        state.setData(boardData);

        CompoundTag fx = new CompoundTag();
        fx.putBoolean(FishBoardStation.PAYLOAD_WATER, fromBucket);
        fx.putString(FishBoardStation.KEY_SPECIES, species.id());
        station.effect(FishBoardStation.EFFECT_PLACED, "fish", fx);
    }

    private void handleTake(StationContext station, Player player) {
        StationState state = station.state();
        CompoundTag boardData = state.data();
        PrepStage stage = PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE));
        Optional<FishSpecies> optSpecies = FishSpecies.byId(boardData.getString(FishBoardStation.KEY_SPECIES));
        if (optSpecies.isEmpty() || stage == PrepStage.EMPTY) {
            return;
        }
        FishSpecies species = optSpecies.get();
        // Intact Cod Head placed for splitting can be picked back up cleanly before cutting.
        if (stage == PrepStage.SPLIT_HEAD) {
            give(player, new ItemStack(ModItems.COD_HEAD));
            clearBoard(state);
            station.effect(FishBoardStation.EFFECT_TAKEN, "fish", new CompoundTag());
            return;
        }
        // After filleting, players can right-click to keep the entire Whole Fish Skeleton (Head + Bones) intact!
        if (stage == PrepStage.SEPARATE_HEAD) {
            give(player, new ItemStack(species.skeletonItem()));
            clearBoard(state);
            CompoundTag fx = new CompoundTag();
            fx.putBoolean(FishBoardStation.PAYLOAD_SKELETON, true);
            fx.putString(FishBoardStation.KEY_SPECIES, species.id());
            station.effect(FishBoardStation.EFFECT_TAKEN, "fish", fx);
            return;
        }
        // Whole fishes (live or freshly dispatched) can also be picked back up intact.
        if (stage != PrepStage.LIVE && stage != PrepStage.OPEN_BELLY) {
            station.effect(FishBoardStation.EFFECT_REFUSED, "fish", reasonTag("already_gutted"));
            return;
        }
        ItemStack returned = new ItemStack(species.rawItem());
        if (stage == PrepStage.OPEN_BELLY) {
            FishKillHelper.markSlain(returned);
        }
        give(player, returned);
        clearBoard(state);
        station.effect(FishBoardStation.EFFECT_TAKEN, "fish", new CompoundTag());
    }

    private void handleScoopLive(StationContext station, Player player) {
        StationState state = station.state();
        CompoundTag boardData = state.data();
        if (PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE)) != PrepStage.LIVE) {
            return;
        }
        Optional<FishSpecies> optSpecies = FishSpecies.byId(boardData.getString(FishBoardStation.KEY_SPECIES));
        if (optSpecies.isEmpty()) {
            return;
        }
        ItemStack carried = player.inventoryMenu.getCarried();
        if (!FishBucketHandler.isScoopBucket(carried)) {
            return;
        }
        FishSpecies species = optSpecies.get();
        if (!player.getAbilities().instabuild) {
            carried.shrink(1);
            player.inventoryMenu.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
        }
        give(player, new ItemStack(species.bucketItem()));
        clearBoard(state);
        CompoundTag fx = new CompoundTag();
        fx.putBoolean(FishBoardStation.PAYLOAD_WATER, true);
        station.effect(FishBoardStation.EFFECT_TAKEN, "fish", fx);
    }

    private void handleIkejime(StationContext station, Player player, CompoundTag data) {
        if (throttle(station)) {
            return;
        }
        StationState state = station.state();
        CompoundTag boardData = state.data();
        if (PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE)) != PrepStage.LIVE) {
            return;
        }
        Optional<FishSpecies> optSpecies = FishSpecies.byId(boardData.getString(FishBoardStation.KEY_SPECIES));
        if (optSpecies.isEmpty()) {
            return;
        }
        KnifeRef knife = findKnife(player);
        if (knife == null) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish", reasonTag("need_knife"));
            return;
        }

        FishSpecies species = optSpecies.get();
        float hx = data.getFloat(FishBoardStation.PAYLOAD_EX);
        float hz = data.getFloat(FishBoardStation.PAYLOAD_EZ);
        long startTick = boardData.getLong(FishBoardStation.KEY_LIVE_START_TICK);
        int dodge = boardData.getInt(FishBoardStation.KEY_LIVE_DODGE);
        float elapsedSec = Math.max(0.0F, (station.level().getGameTime() - startTick) / 20.0F);

        if (!LiveFishMotion.isHeadHit(species, hx, hz, elapsedSec, dodge)) {
            // Startle the live fish so it darts away on a miss!
            boardData.putInt(FishBoardStation.KEY_LIVE_DODGE, dodge + 1);
            state.setData(boardData);
            station.effect(FishBoardStation.EFFECT_WRONG, "fish", reasonTag("hit_head"));
            return;
        }

        wearKnife(player, knife, station);
        boardData.putString(FishBoardStation.KEY_STAGE, PrepStage.OPEN_BELLY.id());
        state.setData(boardData);

        int count = 0;
        boolean mastery = false;
        if (station.level() instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            count = IkejimeProgressData.get(serverLevel).recordIkejime(serverPlayer);
            mastery = count >= IkejimeProgressData.IKEJIME_GOAL;
        }

        CompoundTag fx = new CompoundTag();
        fx.putFloat(FishBoardStation.PAYLOAD_EX, hx);
        fx.putFloat(FishBoardStation.PAYLOAD_EZ, hz);
        fx.putInt(FishBoardStation.PAYLOAD_COUNT, count);
        fx.putBoolean(FishBoardStation.PAYLOAD_MASTERY, mastery);
        station.effect(FishBoardStation.EFFECT_IKEJIME, "fish", fx);
    }

    private void handleOpenBelly(StationContext station, Player player, CompoundTag data) {
        if (throttle(station)) {
            return;
        }
        StationState state = station.state();
        CompoundTag boardData = state.data();
        if (PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE)) != PrepStage.OPEN_BELLY) {
            return;
        }
        Optional<FishSpecies> optSpecies = FishSpecies.byId(boardData.getString(FishBoardStation.KEY_SPECIES));
        if (optSpecies.isEmpty()) {
            return;
        }
        KnifeRef knife = findKnife(player);
        if (knife == null) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish", reasonTag("need_knife"));
            return;
        }

        float[] dir = StrokeValidator.requiredDirection(PrepStage.OPEN_BELLY);
        StrokeValidator.Result check = StrokeValidator.validate(
                data.getFloat(FishBoardStation.PAYLOAD_SX),
                data.getFloat(FishBoardStation.PAYLOAD_SZ),
                data.getFloat(FishBoardStation.PAYLOAD_EX),
                data.getFloat(FishBoardStation.PAYLOAD_EZ),
                dir[0], dir[1]
        );
        if (check != StrokeValidator.Result.VALID) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish",
                    reasonTag(check == StrokeValidator.Result.TOO_SHORT ? "stroke_too_short" : "wrong_dir_belly"));
            return;
        }

        wearKnife(player, knife, station);
        FishSpecies species = optSpecies.get();
        boardData.putString(FishBoardStation.KEY_STAGE, PrepStage.EXTRACT_ORGANS.id());
        boardData.putInt(FishBoardStation.KEY_ORGANS_MASK, species.fullOrganMask());
        state.setData(boardData);

        station.effect(FishBoardStation.EFFECT_BELLY_OPENED, "fish", new CompoundTag());
    }

    private void handleExtractOrgan(StationContext station, Player player, CompoundTag data) {
        if (throttle(station)) {
            return;
        }
        StationState state = station.state();
        CompoundTag boardData = state.data();
        if (PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE)) != PrepStage.EXTRACT_ORGANS) {
            return;
        }
        Optional<FishSpecies> optSpecies = FishSpecies.byId(boardData.getString(FishBoardStation.KEY_SPECIES));
        if (optSpecies.isEmpty()) {
            return;
        }
        FishSpecies species = optSpecies.get();
        boolean female = boardData.getBoolean(FishBoardStation.KEY_FEMALE);
        var organs = species.organsFor(female);
        int index = data.getInt(FishBoardStation.PAYLOAD_INDEX);
        if (index < 0 || index >= organs.size()) {
            return;
        }
        int mask = boardData.getInt(FishBoardStation.KEY_ORGANS_MASK);
        if ((mask & (1 << index)) == 0) {
            return;
        }
        boolean careful = data.getBoolean(FishBoardStation.PAYLOAD_CAREFUL);
        FishSpecies.OrganDef organ = organs.get(index);

        if (organ.toxic()) {
            mask &= ~(1 << index);
            boardData.putInt(FishBoardStation.KEY_ORGANS_MASK, mask);
            if (careful) {
                // Careful right-click extraction lifts delicate/toxic organ intact!
                give(player, new ItemStack(organ.item()));
                CompoundTag fx = new CompoundTag();
                fx.putInt(FishBoardStation.PAYLOAD_INDEX, index);
                fx.putBoolean(FishBoardStation.PAYLOAD_CAREFUL, true);
                station.effect(FishBoardStation.EFFECT_ORGAN_EXTRACTED, "fish", fx);
            } else if (organ.isBile()) {
                // Popping the Cod Gall Bladder splashes caustic bitter bile and hurts the cutter!
                player.hurt(station.level().damageSources().generic(), 4.0F);
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
                CompoundTag fx = new CompoundTag();
                fx.putInt(FishBoardStation.PAYLOAD_INDEX, index);
                station.effect(FishBoardStation.EFFECT_BILE_RUPTURE, "fish", fx);
            } else {
                // Slashing a toxic pufferfish organ ruptures tetrodotoxin!
                boardData.putBoolean(FishBoardStation.KEY_TAINTED, true);
                player.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0));
                CompoundTag fx = new CompoundTag();
                fx.putInt(FishBoardStation.PAYLOAD_INDEX, index);
                station.effect(FishBoardStation.EFFECT_TOXIN_RUPTURE, "fish", fx);
            }
        } else {
            KnifeRef knife = findKnife(player);
            if (knife == null) {
                station.effect(FishBoardStation.EFFECT_WRONG, "fish", reasonTag("need_knife"));
                return;
            }
            wearKnife(player, knife, station);
            mask &= ~(1 << index);
            boardData.putInt(FishBoardStation.KEY_ORGANS_MASK, mask);
            give(player, new ItemStack(organ.item()));

            CompoundTag fx = new CompoundTag();
            fx.putInt(FishBoardStation.PAYLOAD_INDEX, index);
            fx.putBoolean(FishBoardStation.PAYLOAD_CAREFUL, false);
            station.effect(FishBoardStation.EFFECT_ORGAN_EXTRACTED, "fish", fx);
        }

        if (mask == 0) {
            boardData.putString(FishBoardStation.KEY_STAGE, PrepStage.DESCALE_SIDE_1.id());
            boardData.putInt(FishBoardStation.KEY_SCALE_PROGRESS, 0);
        }
        state.setData(boardData);
    }

    private void handleScrapeScales(StationContext station, Player player, CompoundTag data) {
        if (throttle(station)) {
            return;
        }
        StationState state = station.state();
        CompoundTag boardData = state.data();
        PrepStage stage = PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE));
        if (!stage.isDescaling()) {
            return;
        }
        Optional<FishSpecies> optSpecies = FishSpecies.byId(boardData.getString(FishBoardStation.KEY_SPECIES));
        if (optSpecies.isEmpty()) {
            return;
        }
        KnifeRef knife = findKnife(player);
        if (knife == null) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish", reasonTag("need_knife"));
            return;
        }

        float[] dir = StrokeValidator.requiredDirection(stage);
        StrokeValidator.Result check = StrokeValidator.validate(
                data.getFloat(FishBoardStation.PAYLOAD_SX),
                data.getFloat(FishBoardStation.PAYLOAD_SZ),
                data.getFloat(FishBoardStation.PAYLOAD_EX),
                data.getFloat(FishBoardStation.PAYLOAD_EZ),
                dir[0], dir[1]
        );
        if (check != StrokeValidator.Result.VALID) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish",
                    reasonTag(check == StrokeValidator.Result.TOO_SHORT ? "stroke_too_short"
                            : optSpecies.get().isPufferfish() ? "wrong_dir_skin" : "wrong_dir_scales"));
            return;
        }

        FishSpecies species = optSpecies.get();
        int progress = boardData.getInt(FishBoardStation.KEY_SCALE_PROGRESS) + 1;
        boolean sideDone = progress >= FishBoardStation.SCALE_PASSES_PER_SIDE;
        boolean allDone = false;
        int flippedToSide = 0;

        if (sideDone) {
            if (stage == PrepStage.DESCALE_SIDE_1) {
                // Side 1 clean -> flip fish over to descale Side 2 (empty belly stays visibly open!)
                boardData.putInt(FishBoardStation.KEY_SCALE_PROGRESS, 0);
                boardData.putString(FishBoardStation.KEY_STAGE, PrepStage.DESCALE_SIDE_2.id());
                flippedToSide = 2;
            } else {
                // Both sides descaled -> collect scales/skin, flip upright, and manually trim dorsal & caudal fins!
                wearKnife(player, knife, station);
                give(player, new ItemStack(species.scalesItem()));
                boardData.putInt(FishBoardStation.KEY_SCALE_PROGRESS, FishBoardStation.SCALE_PASSES_PER_SIDE);
                boardData.putInt(FishBoardStation.KEY_FINS_MASK, species.fullFinMask());
                boardData.putString(FishBoardStation.KEY_STAGE, PrepStage.TRIM_FINS.id());
                allDone = true;
                flippedToSide = 1;
            }
        } else {
            boardData.putInt(FishBoardStation.KEY_SCALE_PROGRESS, progress);
        }
        state.setData(boardData);

        CompoundTag fx = new CompoundTag();
        fx.putInt(FishBoardStation.PAYLOAD_PROGRESS, progress);
        fx.putBoolean(FishBoardStation.PAYLOAD_DONE, allDone);
        fx.putInt(FishBoardStation.PAYLOAD_COLOR, species.scaleColor());
        station.effect(FishBoardStation.EFFECT_SCALES_SCRAPED, "fish", fx);

        if (flippedToSide > 0) {
            CompoundTag flipFx = new CompoundTag();
            flipFx.putInt(FishBoardStation.PAYLOAD_SIDE, flippedToSide);
            station.effect(FishBoardStation.EFFECT_FLIPPED, "fish", flipFx);
        }
    }

    private void handleTrimFin(StationContext station, Player player, CompoundTag data) {
        if (throttle(station)) {
            return;
        }
        StationState state = station.state();
        CompoundTag boardData = state.data();
        if (PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE)) != PrepStage.TRIM_FINS) {
            return;
        }
        Optional<FishSpecies> optSpecies = FishSpecies.byId(boardData.getString(FishBoardStation.KEY_SPECIES));
        if (optSpecies.isEmpty()) {
            return;
        }
        KnifeRef knife = findKnife(player);
        if (knife == null) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish", reasonTag("need_knife"));
            return;
        }

        FishSpecies species = optSpecies.get();
        int index = data.getInt(FishBoardStation.PAYLOAD_INDEX);
        if (index < 0 || index >= species.fins().size()) {
            return;
        }
        int mask = boardData.getInt(FishBoardStation.KEY_FINS_MASK);
        if ((mask & (1 << index)) == 0) {
            return;
        }

        mask &= ~(1 << index);
        boardData.putInt(FishBoardStation.KEY_FINS_MASK, mask);
        boolean allTrimmed = mask == 0;
        if (allTrimmed) {
            wearKnife(player, knife, station);
            if (species.isPufferfish()) {
                // Trimming pufferfish dorsal & caudal fins yields an extra Fugu Fin for Hire-zake!
                give(player, new ItemStack(ModItems.FUGU_FIN));
            }
            boardData.putString(FishBoardStation.KEY_STAGE, PrepStage.FILLET_S1_UPPER.id());
        }
        state.setData(boardData);

        CompoundTag fx = new CompoundTag();
        fx.putInt(FishBoardStation.PAYLOAD_INDEX, index);
        fx.putBoolean(FishBoardStation.PAYLOAD_DONE, allTrimmed);
        fx.putString(FishBoardStation.KEY_SPECIES, species.id());
        station.effect(FishBoardStation.EFFECT_FIN_TRIMMED, "fish", fx);
    }

    private void handleFillet(StationContext station, Player player, CompoundTag data) {
        if (throttle(station)) {
            return;
        }
        StationState state = station.state();
        CompoundTag boardData = state.data();
        PrepStage stage = PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE));
        if (!stage.isFilleting()) {
            return;
        }
        Optional<FishSpecies> optSpecies = FishSpecies.byId(boardData.getString(FishBoardStation.KEY_SPECIES));
        if (optSpecies.isEmpty()) {
            return;
        }
        KnifeRef knife = findKnife(player);
        if (knife == null) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish", reasonTag("need_knife"));
            return;
        }

        float[] dir = StrokeValidator.requiredDirection(stage);
        StrokeValidator.Result check = StrokeValidator.validate(
                data.getFloat(FishBoardStation.PAYLOAD_SX),
                data.getFloat(FishBoardStation.PAYLOAD_SZ),
                data.getFloat(FishBoardStation.PAYLOAD_EX),
                data.getFloat(FishBoardStation.PAYLOAD_EZ),
                dir[0], dir[1]
        );
        if (check != StrokeValidator.Result.VALID) {
            String wrongKey = stage.isUpperFillet() ? "wrong_dir_fillet_dorsal" : "wrong_dir_fillet_ventral";
            station.effect(FishBoardStation.EFFECT_WRONG, "fish",
                    reasonTag(check == StrokeValidator.Result.TOO_SHORT ? "stroke_too_short" : wrongKey));
            return;
        }

        FishSpecies species = optSpecies.get();
        boolean tainted = boardData.getBoolean(FishBoardStation.KEY_TAINTED);
        boolean yanagiba = knife.stack().getItem() instanceof JapaneseKnifeItem j && j.isYanagiba();
        // Two-sided Sanmai-oroshi: 4 clean quarter-loins across both sides (+1 bonus on Side 1 upper with Yanagiba!)
        int count = (stage == PrepStage.FILLET_S1_UPPER && yanagiba && !tainted) ? 2 : 1;

        wearKnife(player, knife, station);
        give(player, new ItemStack(species.filletItem(tainted), count));

        PrepStage next = switch (stage) {
            case FILLET_S1_UPPER -> PrepStage.FILLET_S1_LOWER;
            case FILLET_S1_LOWER -> PrepStage.FILLET_S2_UPPER;
            case FILLET_S2_UPPER -> PrepStage.FILLET_S2_LOWER;
            case FILLET_S2_LOWER -> PrepStage.SEPARATE_HEAD;
            default -> PrepStage.SEPARATE_HEAD;
        };
        boardData.putString(FishBoardStation.KEY_STAGE, next.id());
        state.setData(boardData);

        CompoundTag fx = new CompoundTag();
        fx.putString(FishBoardStation.KEY_STAGE, stage.id());
        station.effect(FishBoardStation.EFFECT_FILLETED, "fish", fx);

        if (stage == PrepStage.FILLET_S1_LOWER) {
            CompoundTag flipFx = new CompoundTag();
            flipFx.putInt(FishBoardStation.PAYLOAD_SIDE, 2);
            station.effect(FishBoardStation.EFFECT_FLIPPED, "fish", flipFx);
        } else if (stage == PrepStage.FILLET_S2_LOWER) {
            CompoundTag flipFx = new CompoundTag();
            flipFx.putInt(FishBoardStation.PAYLOAD_SIDE, 1);
            station.effect(FishBoardStation.EFFECT_FLIPPED, "fish", flipFx);
        }
    }

    private void handleSeparateHead(StationContext station, Player player, CompoundTag data) {
        if (throttle(station)) {
            return;
        }
        StationState state = station.state();
        CompoundTag boardData = state.data();
        if (PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE)) != PrepStage.SEPARATE_HEAD) {
            return;
        }
        Optional<FishSpecies> optSpecies = FishSpecies.byId(boardData.getString(FishBoardStation.KEY_SPECIES));
        if (optSpecies.isEmpty()) {
            return;
        }
        KnifeRef knife = findKnife(player);
        if (knife == null) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish", reasonTag("need_knife"));
            return;
        }

        FishSpecies species = optSpecies.get();
        float collarX = species.collarX();
        boolean clickedNearCollar = Math.abs(data.getFloat(FishBoardStation.PAYLOAD_EX) - collarX) <= 2.4F;
        // Also accept a vertical slice across the neck collar in either Z direction.
        float[] dir = StrokeValidator.requiredDirection(PrepStage.SEPARATE_HEAD);
        boolean verticalSlice = StrokeValidator.validate(
                data.getFloat(FishBoardStation.PAYLOAD_SX), data.getFloat(FishBoardStation.PAYLOAD_SZ),
                data.getFloat(FishBoardStation.PAYLOAD_EX), data.getFloat(FishBoardStation.PAYLOAD_EZ),
                dir[0], dir[1], 1.8F, 0.5F
        ) == StrokeValidator.Result.VALID || StrokeValidator.validate(
                data.getFloat(FishBoardStation.PAYLOAD_SX), data.getFloat(FishBoardStation.PAYLOAD_SZ),
                data.getFloat(FishBoardStation.PAYLOAD_EX), data.getFloat(FishBoardStation.PAYLOAD_EZ),
                -dir[0], -dir[1], 1.8F, 0.5F
        ) == StrokeValidator.Result.VALID;

        if (!clickedNearCollar && !verticalSlice) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish", reasonTag("chop_collar"));
            return;
        }

        wearKnife(player, knife, station);
        give(player, new ItemStack(species.headItem()));
        give(player, new ItemStack(species.bonesItem()));
        clearBoard(state);

        CompoundTag fx = new CompoundTag();
        fx.putString(FishBoardStation.KEY_SPECIES, species.id());
        station.effect(FishBoardStation.EFFECT_HEAD_SEPARATED, "fish", fx);
    }

    private void handleSplitHead(StationContext station, Player player, CompoundTag data) {
        if (throttle(station)) {
            return;
        }
        StationState state = station.state();
        CompoundTag boardData = state.data();
        if (PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE)) != PrepStage.SPLIT_HEAD) {
            return;
        }
        KnifeRef knife = findKnife(player);
        if (knife == null) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish", reasonTag("need_knife"));
            return;
        }

        float[] dir = StrokeValidator.requiredDirection(PrepStage.SPLIT_HEAD);
        StrokeValidator.Result fwd = StrokeValidator.validate(
                data.getFloat(FishBoardStation.PAYLOAD_SX), data.getFloat(FishBoardStation.PAYLOAD_SZ),
                data.getFloat(FishBoardStation.PAYLOAD_EX), data.getFloat(FishBoardStation.PAYLOAD_EZ),
                dir[0], dir[1], 2.0F, 0.55F
        );
        StrokeValidator.Result rev = StrokeValidator.validate(
                data.getFloat(FishBoardStation.PAYLOAD_SX), data.getFloat(FishBoardStation.PAYLOAD_SZ),
                data.getFloat(FishBoardStation.PAYLOAD_EX), data.getFloat(FishBoardStation.PAYLOAD_EZ),
                -dir[0], -dir[1], 2.0F, 0.55F
        );
        if (fwd != StrokeValidator.Result.VALID && rev != StrokeValidator.Result.VALID) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish",
                    reasonTag(fwd == StrokeValidator.Result.TOO_SHORT ? "stroke_too_short" : "wrong_dir_split_head"));
            return;
        }

        wearKnife(player, knife, station);
        boardData.putString(FishBoardStation.KEY_STAGE, PrepStage.SCOOP_EYES.id());
        boardData.putInt(FishBoardStation.KEY_ORGANS_MASK, FishSpecies.fullCodEyeMask());
        state.setData(boardData);
        station.effect(FishBoardStation.EFFECT_HEAD_SPLIT, "fish", new CompoundTag());
    }

    private void handleScoopEye(StationContext station, Player player, CompoundTag data) {
        if (throttle(station)) {
            return;
        }
        StationState state = station.state();
        CompoundTag boardData = state.data();
        if (PrepStage.byId(boardData.getString(FishBoardStation.KEY_STAGE)) != PrepStage.SCOOP_EYES) {
            return;
        }
        KnifeRef knife = findKnife(player);
        if (knife == null) {
            station.effect(FishBoardStation.EFFECT_WRONG, "fish", reasonTag("need_knife"));
            return;
        }
        int index = data.getInt(FishBoardStation.PAYLOAD_INDEX);
        if (index < 0 || index >= FishSpecies.COD_EYES.size()) {
            return;
        }
        int mask = boardData.getInt(FishBoardStation.KEY_ORGANS_MASK);
        if ((mask & (1 << index)) == 0) {
            return;
        }

        wearKnife(player, knife, station);
        mask &= ~(1 << index);
        give(player, new ItemStack(ModItems.COD_EYE));

        boolean allScooped = mask == 0;
        if (allScooped) {
            // Head has been split into 2 non-placeable Cut Cod Head halves!
            give(player, new ItemStack(ModItems.CUT_COD_HEAD, 2));
            clearBoard(state);
        } else {
            boardData.putInt(FishBoardStation.KEY_ORGANS_MASK, mask);
            state.setData(boardData);
        }

        CompoundTag fx = new CompoundTag();
        fx.putInt(FishBoardStation.PAYLOAD_INDEX, index);
        fx.putBoolean(FishBoardStation.PAYLOAD_DONE, allScooped);
        station.effect(FishBoardStation.EFFECT_EYE_SCOOPED, "fish", fx);
    }

    private static void clearBoard(StationState state) {
        CompoundTag empty = new CompoundTag();
        empty.putString(FishBoardStation.KEY_SPECIES, "");
        empty.putString(FishBoardStation.KEY_STAGE, PrepStage.EMPTY.id());
        empty.putInt(FishBoardStation.KEY_ORGANS_MASK, 0);
        empty.putInt(FishBoardStation.KEY_FINS_MASK, 0);
        empty.putInt(FishBoardStation.KEY_SCALE_PROGRESS, 0);
        empty.putBoolean(FishBoardStation.KEY_TAINTED, false);
        empty.putBoolean(FishBoardStation.KEY_FEMALE, false);
        empty.putLong(FishBoardStation.KEY_LIVE_START_TICK, 0L);
        empty.putInt(FishBoardStation.KEY_LIVE_DODGE, 0);
        state.setData(empty);
    }

    private record KnifeRef(int slot, ItemStack stack) {
    }

    public static int findKnifeSlot(Inventory inv) {
        if (FishKillHelper.isKnife(inv.getSelected())) {
            return inv.selected;
        }
        if (FishKillHelper.isKnife(inv.getItem(Inventory.SLOT_OFFHAND))) {
            return Inventory.SLOT_OFFHAND;
        }
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            if (FishKillHelper.isKnife(inv.getItem(i))) {
                return i;
            }
        }
        return -1;
    }

    private static KnifeRef findKnife(Player player) {
        ItemStack carried = player.inventoryMenu.getCarried();
        if (FishKillHelper.isKnife(carried)) {
            return new KnifeRef(-1, carried);
        }
        int slot = findKnifeSlot(player.getInventory());
        return slot >= 0 ? new KnifeRef(slot, player.getInventory().getItem(slot)) : null;
    }

    private static void wearKnife(Player player, KnifeRef knife, StationContext station) {
        if (player.getAbilities().instabuild) {
            return;
        }
        ItemStack stack = knife.stack();
        if (stack.getItem() instanceof JapaneseKnifeItem j && j.isDeba() && station.level().getRandom().nextFloat() < 0.35F) {
            return;
        }
        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        if (knife.slot() < 0) {
            player.inventoryMenu.setCarried(stack.isEmpty() ? ItemStack.EMPTY : stack);
        } else {
            player.getInventory().setItem(knife.slot(), stack.isEmpty() ? ItemStack.EMPTY : stack);
        }
    }

    private static void give(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static CompoundTag reasonTag(String reason) {
        CompoundTag tag = new CompoundTag();
        tag.putString(FishBoardStation.PAYLOAD_REASON, reason);
        return tag;
    }
}
