package com.sakanadelight.client;

import com.pockyl.diegesis.api.client.DiegesisParticles;
import com.pockyl.diegesis.api.client.MeshShape;
import com.pockyl.diegesis.api.client.NodeView;
import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.event.SceneEvent;
import com.pockyl.diegesis.api.scene.Visual;
import com.pockyl.diegesis.api.state.StationState;
import com.sakanadelight.fish.FishBucketHandler;
import com.sakanadelight.fish.FishKillHelper;
import com.sakanadelight.fish.FishSpecies;
import com.sakanadelight.fish.IkejimeProgressData;
import com.sakanadelight.fish.LiveFishMotion;
import com.sakanadelight.fish.PrepStage;
import com.sakanadelight.fish.StrokeValidator;
import com.sakanadelight.registry.ModItems;
import com.sakanadelight.station.FishBoardLogic;
import com.sakanadelight.station.FishBoardStation;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Vector3f;
import vectorwing.farmersdelight.common.registry.ModSounds;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Interactive 3D client behavior for the Hinoki Manaita fish preparation station.
 * Renders Findrek-accurate 3D Cod, Salmon, and Pufferfish across every preparation stage,
 * animates live bucket fish dancing across the cutting board for timed Ikejime strikes,
 * displays cramped clickable 3D blocky organs inside tight ventral cavities, preserves the visible
 * empty belly through two-sided descaling, lets players manually cut dorsal & caudal fins,
 * tracks two-sided directional knife fillet strokes, and lets players either slice off the head
 * or keep the entire Whole Fish Skeleton intact.
 */
public final class FishBoardBehavior implements StationBehavior {
    private static final float BOARD_TOP = 2.02F;
    private static final float CENTER_X = 8.0F;
    private static final float CENTER_Z = 8.0F;
    private static final int OFFERED_TINT = 0xAAFFFFFF;
    private static final int REST_TINT = 0xCCFFFFFF;
    private static final int MAX_ORGANS = 12;
    private static final int FLY_GHOSTS = 3;

    /** Ready-rest position on the right side of the Manaita so the knife remains visibly present in the cutting UI. */
    private static final float KNIFE_REST_X = -4.65F;
    private static final float KNIFE_REST_Z = -1.65F;

    private float clock;
    private float nextFlopSoundAt = 0.45F;
    private float chopAnim = Float.NaN;
    private float guideTick;
    private int flyCursor;

    private FishSpecies shownSpecies;
    private PrepStage shownStage = PrepStage.EMPTY;
    private int shownOrgansMask = -1;
    private int shownFinsMask = -1;
    private int shownScaleProgress = -1;
    private boolean shownTainted;
    private boolean shownFemale;
    private long shownLiveStartTick;
    private int shownLiveDodge;

    // Smooth sub-tick timer synchronized with level.getGameTime() for LiveFishMotion
    private long lastGameTime = -1L;
    private float subTickSec;

    // Knife smoothing
    private Item shownKnife;
    private float knifeX = KNIFE_REST_X;
    private float knifeZ = KNIFE_REST_Z;
    private float knifeY = 2.4F;

    // Directional drag stroke state (works for both SceneEvent.Stroke and carried-knife dragging!)
    private boolean dragging;
    private boolean carriedDrag;
    private float dragStartX;
    private float dragStartZ;
    private float dragCurX;
    private float dragCurZ;
    private float particleAccum;

    private String hoveredOrgan;
    private String hoveredFin;
    private boolean hoveringBook;
    private final List<DelayedTask> tasks = new ArrayList<>();

    private record DelayedTask(float at, Runnable run) {
    }

    public FishBoardBehavior(StationView view) {
    }

    private List<FishSpecies.OrganDef> activeOrgans() {
        if (shownStage == PrepStage.SCOOP_EYES && shownSpecies != null) {
            return shownSpecies.headParts();
        }
        if (shownStage == PrepStage.EXTRACT_SPINAL_CORD) {
            return FishSpecies.SALMON_SPINAL_CORD_PARTS;
        }
        if (shownSpecies != null && shownStage == PrepStage.EXTRACT_ORGANS) {
            return shownSpecies.organsFor(shownFemale);
        }
        return List.of();
    }

    private float currentFishHeight() {
        if (shownSpecies == null || shownStage == PrepStage.EMPTY) {
            return 0.0F;
        }
        return shownSpecies.surfaceHeight(shownStage);
    }

    private float liveElapsedSeconds(StationView view) {
        long now = view.level().getGameTime();
        return Math.max(0.0F, (now - shownLiveStartTick) / 20.0F + subTickSec);
    }

    @Override
    public void onSceneReady(StationView view) {
        shownSpecies = null;
        shownStage = PrepStage.EMPTY;
        shownOrgansMask = -1;
        shownFinsMask = -1;
        shownScaleProgress = -1;
        shownFemale = false;
        shownLiveStartTick = 0L;
        shownLiveDodge = 0;
        lastGameTime = -1L;
        subTickSec = 0.0F;
        shownKnife = null;
        dragging = false;
        carriedDrag = false;
        hoveredOrgan = null;
        hoveredFin = null;
        hoveringBook = false;
        knifeX = KNIFE_REST_X;
        knifeZ = KNIFE_REST_Z;
        knifeY = 2.4F;
        tasks.clear();
        refreshState(view, true);
    }

    @Override
    public void onOpen(StationView view) {
        view.setInventoryFilter(stack -> FishSpecies.isBoardInput(stack)
                || FishKillHelper.isKnife(stack)
                || FishBucketHandler.isScoopBucket(stack)
                || stack.is(net.minecraft.world.item.Items.GLASS_BOTTLE));
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && view.openedByUse() && player.inventoryMenu.getCarried().isEmpty()) {
            ItemStack main = player.getMainHandItem();
            ItemStack off = player.getOffhandItem();
            if (FishSpecies.isBoardInput(main)) {
                CompoundTag data = new CompoundTag();
                data.putInt(FishBoardStation.PAYLOAD_FROM, player.getInventory().selected);
                data.putBoolean(FishBoardStation.PAYLOAD_BY_USE, true);
                view.sendAction(FishBoardStation.ACTION_PLACE, data);
            } else if (FishSpecies.isBoardInput(off)) {
                CompoundTag data = new CompoundTag();
                data.putInt(FishBoardStation.PAYLOAD_FROM, Inventory.SLOT_OFFHAND);
                data.putBoolean(FishBoardStation.PAYLOAD_BY_USE, true);
                view.sendAction(FishBoardStation.ACTION_PLACE, data);
            }
        }
        updateStageCaption(view);
    }

    @Override
    public void onClose(StationView view) {
        dragging = false;
        carriedDrag = false;
        hoveringBook = false;
        hoveredOrgan = null;
        hoveredFin = null;
        view.node("trail").ifPresent(n -> n.setVisible(false));
        view.node("guide").ifPresent(n -> n.setVisible(false));
        view.node("knife").ifPresent(n -> n.setVisible(false));
        view.setCarriedHidden(false);
        view.releaseNode();
        view.showCaption(null, 0);
    }

    @Override
    public void onStateChanged(StationView view, StationState.Changes changes) {
        refreshState(view, false);
        if (view.isFocused()) {
            updateStageCaption(view);
        }
    }

    private void refreshState(StationView view, boolean force) {
        CompoundTag data = view.state().data();
        FishSpecies species = FishSpecies.byId(data.getString(FishBoardStation.KEY_SPECIES)).orElse(null);
        PrepStage stage = species == null ? PrepStage.EMPTY : PrepStage.byId(data.getString(FishBoardStation.KEY_STAGE));
        int mask = data.getInt(FishBoardStation.KEY_ORGANS_MASK);
        int finsMask = data.getInt(FishBoardStation.KEY_FINS_MASK);
        int scaleProgress = data.getInt(FishBoardStation.KEY_SCALE_PROGRESS);
        boolean tainted = data.getBoolean(FishBoardStation.KEY_TAINTED);
        boolean female = data.getBoolean(FishBoardStation.KEY_FEMALE);
        long liveStart = data.getLong(FishBoardStation.KEY_LIVE_START_TICK);
        int liveDodge = data.getInt(FishBoardStation.KEY_LIVE_DODGE);

        boolean changed = force
                || species != shownSpecies
                || stage != shownStage
                || mask != shownOrgansMask
                || finsMask != shownFinsMask
                || scaleProgress != shownScaleProgress
                || tainted != shownTainted
                || female != shownFemale
                || liveStart != shownLiveStartTick
                || liveDodge != shownLiveDodge;

        if (!changed) {
            return;
        }
        boolean stageChanged = stage != shownStage || species != shownSpecies;
        shownSpecies = species;
        shownStage = stage;
        shownOrgansMask = mask;
        shownFinsMask = finsMask;
        shownScaleProgress = scaleProgress;
        shownTainted = tainted;
        shownFemale = female;
        shownLiveStartTick = liveStart;
        shownLiveDodge = liveDodge;

        if (stageChanged) {
            dragging = false;
            carriedDrag = false;
            hoveredOrgan = null;
            hoveredFin = null;
            view.node("trail").ifPresent(n -> n.setVisible(false));
        }

        updateFishModel(view);
        updateScaleOverlay(view);
        updateOrganNodes(view);
        updateFinNodes(view);
        updateInteractiveZones(view);
    }

    private void updateFishModel(StationView view) {
        NodeView fishNode = view.node("fish").orElse(null);
        if (fishNode == null) {
            return;
        }
        if (shownSpecies == null || shownStage == PrepStage.EMPTY) {
            fishNode.setVisible(false);
            return;
        }
        fishNode.setShape(null, null);
        // Render Findrek-accurate 3D fish block model (double-sided so thin 3D fins/tail never cull)
        fishNode.setVisual(Visual.ofModel(shownSpecies.stageModel(shownStage)).asDoubleSided());
        fishNode.setTint(shownTainted && shownSpecies.isPufferfish() ? 0xFFD4E8B8 : 0xFFFFFFFF);
        fishNode.setVisible(true);
        if (shownStage != PrepStage.LIVE) {
            fishNode.rotateTo(0.0F, 0.0F, 0.0F, 0.14F);
            fishNode.moveTo(0.0F, 0.0F, 0.0F, 0.14F);
        }
    }

    private void updateScaleOverlay(StationView view) {
        NodeView scalesNode = view.node("scales").orElse(null);
        if (scalesNode == null) {
            return;
        }
        if (shownSpecies == null || !shownStage.isDescaling()) {
            scalesNode.setVisible(false);
            return;
        }
        int remaining = Math.max(0, FishBoardStation.SCALE_PASSES_PER_SIDE - shownScaleProgress);
        if (remaining <= 0) {
            scalesNode.setVisible(false);
            return;
        }
        scalesNode.setShape(null, null);
        Visual overlay = Visual.ofModel(shownSpecies.scaleOverlayModel(shownStage, remaining));
        overlay = shownSpecies.isPufferfish() ? overlay.asDoubleSided() : overlay.asTranslucent();
        scalesNode.setVisual(overlay);
        scalesNode.setTint(0xFFFFFFFF);
        scalesNode.moveTo(0.0F, 0.0F, 0.0F, 0.0F);
        scalesNode.setVisible(true);
    }

    private void updateOrganNodes(StationView view) {
        boolean showOrgans = shownStage == PrepStage.SCOOP_EYES
                || shownStage == PrepStage.EXTRACT_SPINAL_CORD
                || (shownSpecies != null && shownStage == PrepStage.EXTRACT_ORGANS);
        boolean headOrCord = shownStage == PrepStage.SCOOP_EYES || shownStage == PrepStage.EXTRACT_SPINAL_CORD;
        List<FishSpecies.OrganDef> organs = showOrgans ? activeOrgans() : List.of();
        for (int i = 0; i < MAX_ORGANS; i++) {
            int idx = i;
            view.node("organ_" + i).ifPresent(node -> {
                if (!showOrgans || idx >= organs.size() || (shownOrgansMask & (1 << idx)) == 0) {
                    node.setVisible(false);
                    node.setEnabled(false);
                    node.setOutlined(false);
                    return;
                }
                FishSpecies.OrganDef organ = organs.get(idx);
                node.setShape(null, null);
                Visual organVisual = Visual.ofModel(organ.modelId());
                if (organ.toxic()) {
                    organVisual = organVisual.asEmissive();
                }
                node.setVisual(organVisual);
                node.moveTo(organ.offsetX(), organ.offsetY(), organ.offsetZ(), 0.0F);
                node.scaleTo(organ.scale(), 0.0F);
                int tint = organ.isBile() ? 0xFFD8FF9A
                        : (organ.isSpleen() ? 0xFFFFB0C8
                        : (organ.toxic() ? 0xFFE8FFCC : 0xFFFFFFFF));
                node.setTint(tint);
                node.setVisible(true);
                node.setEnabled(true);
                node.setOutlined(headOrCord || organ.toxic());
                node.setTooltip(buildOrganTooltip(organ, headOrCord));
            });
        }
    }

    private void updateFinNodes(StationView view) {
        boolean showFins = shownSpecies != null && shownStage == PrepStage.TRIM_FINS;
        List<FishSpecies.FinDef> fins = showFins ? shownSpecies.fins() : List.of();
        String[] nodeIds = {"fin_dorsal", "fin_caudal"};
        for (int i = 0; i < nodeIds.length; i++) {
            int idx = i;
            view.node(nodeIds[i]).ifPresent(node -> {
                if (!showFins || idx >= fins.size() || (shownFinsMask & (1 << idx)) == 0) {
                    node.setVisible(false);
                    node.setEnabled(false);
                    node.setOutlined(false);
                    return;
                }
                FishSpecies.FinDef fin = fins.get(idx);
                node.setShape(null, null);
                node.setVisual(Visual.ofModel(shownSpecies.finModel(fin)).asDoubleSided());
                node.moveTo(fin.offsetX(), fin.offsetY(), fin.offsetZ(), 0.0F);
                node.scaleTo(1.0F, 0.0F);
                node.setTint(0xFFFFFFFF);
                node.setVisible(true);
                node.setEnabled(true);
                node.setOutlined(true);
                node.setTooltip(buildFinTooltip(fin));
            });
        }
    }

    private static Component buildFinTooltip(FishSpecies.FinDef fin) {
        return Component.empty()
                .append(Component.translatable(fin.tooltipKey()).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
                .append("\n")
                .append(Component.translatable("tooltip.sakana_delight.fin.cut_hint").withStyle(ChatFormatting.YELLOW));
    }

    private static Component buildOrganTooltip(FishSpecies.OrganDef organ, boolean headOrCord) {
        Component name = new ItemStack(organ.item()).getHoverName();
        if (organ.requiresBottle()) {
            return Component.empty()
                    .append(name.copy().withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
                    .append("\n")
                    .append(Component.translatable("tooltip.sakana_delight.organ.bottle_hint").withStyle(ChatFormatting.LIGHT_PURPLE))
                    .append("\n")
                    .append(Component.translatable(organ.dishHintKey()).withStyle(ChatFormatting.GRAY));
        }
        if (headOrCord) {
            return Component.empty()
                    .append(name.copy().withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
                    .append("\n")
                    .append(Component.translatable("tooltip.sakana_delight.eye.scoop_hint").withStyle(ChatFormatting.YELLOW))
                    .append("\n")
                    .append(Component.translatable(organ.dishHintKey()).withStyle(ChatFormatting.GRAY));
        }
        if (organ.isBile()) {
            return Component.empty()
                    .append(name.copy().withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD))
                    .append("\n")
                    .append(Component.translatable("tooltip.sakana_delight.organ.bile_warning").withStyle(ChatFormatting.RED))
                    .append("\n")
                    .append(Component.translatable(organ.dishHintKey()).withStyle(ChatFormatting.GRAY));
        }
        if (organ.isSpleen()) {
            return Component.empty()
                    .append(name.copy().withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD))
                    .append("\n")
                    .append(Component.translatable("tooltip.sakana_delight.organ.spleen_warning").withStyle(ChatFormatting.RED))
                    .append("\n")
                    .append(Component.translatable(organ.dishHintKey()).withStyle(ChatFormatting.GRAY));
        }
        if (organ.toxic()) {
            return Component.empty()
                    .append(name.copy().withStyle(ChatFormatting.RED, ChatFormatting.BOLD))
                    .append("\n")
                    .append(Component.translatable("tooltip.sakana_delight.organ.toxic_warning").withStyle(ChatFormatting.LIGHT_PURPLE))
                    .append("\n")
                    .append(Component.translatable(organ.dishHintKey()).withStyle(ChatFormatting.GRAY));
        }
        return Component.empty()
                .append(name.copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
                .append("\n")
                .append(Component.translatable("tooltip.sakana_delight.organ.extract_hint").withStyle(ChatFormatting.AQUA))
                .append("\n")
                .append(Component.translatable(organ.dishHintKey()).withStyle(ChatFormatting.GRAY));
    }

    private void updateInteractiveZones(StationView view) {
        boolean strokeZoneActive = shownSpecies != null
                && shownStage != PrepStage.EMPTY
                && shownStage != PrepStage.EXTRACT_ORGANS
                && shownStage != PrepStage.TRIM_FINS
                && shownStage != PrepStage.SCOOP_EYES
                && shownStage != PrepStage.EXTRACT_SPINAL_CORD;
        view.node("work_zone").ifPresent(node -> node.setEnabled(strokeZoneActive));
    }

    @Override
    public void frame(StationView view, float dt) {
        clock += dt;
        long now = view.level().getGameTime();
        if (now != lastGameTime) {
            lastGameTime = now;
            subTickSec = 0.0F;
        } else {
            subTickSec = Math.min(0.055F, subTickSec + dt);
        }

        runTasks();
        animateLiveFish(view);
        animateOrgans(view);
        animateFins(view);
        updateCarriedDrag(view, dt);
        if (view.isFocused()) {
            updateGuide(view, dt);
            updateKnife(view, dt);
        } else {
            view.node("guide").ifPresent(n -> n.setVisible(false));
            view.node("trail").ifPresent(n -> n.setVisible(false));
            view.node("knife").ifPresent(n -> n.setVisible(false));
        }
    }

    private void runTasks() {
        if (tasks.isEmpty()) {
            return;
        }
        List<DelayedTask> due = tasks.stream().filter(t -> t.at <= clock).toList();
        if (!due.isEmpty()) {
            tasks.removeAll(due);
            due.forEach(t -> t.run.run());
        }
    }

    private void after(float seconds, Runnable run) {
        tasks.add(new DelayedTask(clock + seconds, run));
    }

    private void animateLiveFish(StationView view) {
        if (shownSpecies == null || shownStage != PrepStage.LIVE) {
            return;
        }
        NodeView fish = view.node("fish").orElse(null);
        if (fish == null) {
            return;
        }
        LiveFishMotion.Pose pose = LiveFishMotion.sample(shownSpecies, liveElapsedSeconds(view), shownLiveDodge);
        fish.moveTo(pose.posX(), pose.hopY(), pose.posZ(), 0.0F);
        fish.rotateTo(0.0F, pose.yawDeg(), pose.rollDeg(), 0.0F);

        // Water splashes & lively flop sounds as the fish dances around the Manaita!
        if (pose.hopY() > 1.15F && clock >= nextFlopSoundAt) {
            nextFlopSoundAt = clock + 0.65F;
            Vector3f at = new Vector3f(CENTER_X + pose.posX(), BOARD_TOP + pose.hopY() + 0.4F, CENTER_Z + pose.posZ());
            view.spawnParticles(DiegesisParticles.DROPLET, at, new Vector3f(0.0F, 5.5F, 0.0F), 3.0F, 4, 0xCC55B5FF);
            if (view.isFocused()) {
                view.playSound(SoundEvents.COD_FLOP, "fish", 0.35F, 1.05F);
            }
        }
    }

    private void animateOrgans(StationView view) {
        if (shownStage != PrepStage.EXTRACT_ORGANS
                && shownStage != PrepStage.SCOOP_EYES
                && shownStage != PrepStage.EXTRACT_SPINAL_CORD) {
            return;
        }
        boolean headOrCord = shownStage == PrepStage.SCOOP_EYES || shownStage == PrepStage.EXTRACT_SPINAL_CORD;
        List<FishSpecies.OrganDef> organs = activeOrgans();
        for (int i = 0; i < organs.size(); i++) {
            if ((shownOrgansMask & (1 << i)) == 0) {
                continue;
            }
            String id = "organ_" + i;
            FishSpecies.OrganDef organ = organs.get(i);
            boolean hovered = id.equals(hoveredOrgan);
            view.node(id).ifPresent(node -> {
                float bob = hovered ? 0.34F : (organ.toxic() ? 0.08F * Mth.sin(clock * 6.5F) : (headOrCord ? 0.04F * Mth.sin(clock * 5.0F) : 0.0F));
                node.moveTo(organ.offsetX(), organ.offsetY() + bob, organ.offsetZ(), 0.06F);
                node.scaleTo(organ.scale() * (hovered ? 1.18F : 1.0F), 0.06F);
                node.setOutlined(hovered || organ.toxic() || headOrCord);
                if (organ.isBile()) {
                    float pulse = 0.5F + 0.5F * Mth.sin(clock * 7.5F);
                    int r = (int) Mth.lerp(pulse, 150.0F, 215.0F);
                    int g = (int) Mth.lerp(pulse, 215.0F, 255.0F);
                    node.setTint(0xFF000000 | (r << 16) | (g << 8) | 0x80);
                } else if (organ.isSpleen()) {
                    float pulse = 0.5F + 0.5F * Mth.sin(clock * 7.2F);
                    int r = (int) Mth.lerp(pulse, 195.0F, 255.0F);
                    int gb = (int) Mth.lerp(pulse, 90.0F, 155.0F);
                    node.setTint(0xFF000000 | (r << 16) | (gb << 8) | gb);
                } else if (organ.toxic()) {
                    float pulse = 0.5F + 0.5F * Mth.sin(clock * 7.0F);
                    int g = (int) Mth.lerp(pulse, 190.0F, 255.0F);
                    int r = (int) Mth.lerp(pulse, 165.0F, 230.0F);
                    node.setTint(0xFF000000 | (r << 16) | (g << 8) | 0xB0);
                }
            });
        }
    }

    private void animateFins(StationView view) {
        if (shownSpecies == null || shownStage != PrepStage.TRIM_FINS) {
            return;
        }
        List<FishSpecies.FinDef> fins = shownSpecies.fins();
        for (int i = 0; i < fins.size(); i++) {
            if ((shownFinsMask & (1 << i)) == 0) {
                continue;
            }
            FishSpecies.FinDef fin = fins.get(i);
            boolean hovered = fin.nodeId().equals(hoveredFin);
            view.node(fin.nodeId()).ifPresent(node -> {
                float lift = hovered ? 0.22F : 0.04F * Mth.sin(clock * 5.0F);
                node.moveTo(fin.offsetX(), fin.offsetY() + lift, fin.offsetZ(), 0.06F);
                node.setOutlined(true);
                if (hovered) {
                    node.setTint(0xFFFFF0A8);
                } else {
                    float pulse = 0.5F + 0.5F * Mth.sin(clock * 4.5F);
                    int b = 255;
                    int rg = (int) Mth.lerp(pulse, 215.0F, 255.0F);
                    node.setTint(0xFF000000 | (rg << 16) | (rg << 8) | b);
                }
            });
        }
    }

    private void updateGuide(StationView view, float dt) {
        NodeView guide = view.node("guide").orElse(null);
        if (guide == null) {
            return;
        }
        if (shownSpecies == null
                || shownStage == PrepStage.EMPTY
                || shownStage == PrepStage.EXTRACT_ORGANS
                || shownStage == PrepStage.TRIM_FINS
                || shownStage == PrepStage.SCOOP_EYES
                || shownStage == PrepStage.EXTRACT_SPINAL_CORD) {
            guide.setVisible(false);
            return;
        }
        // During LIVE stage, update every frame so the target crosshair stays tightly locked onto the dancing head!
        if (shownStage != PrepStage.LIVE) {
            guideTick += dt;
            if (guideTick < 0.05F && guide.isVisible()) {
                return;
            }
            guideTick = 0.0F;
        }

        MeshShape shape;
        int color;
        if (shownStage == PrepStage.LIVE) {
            LiveFishMotion.Pose pose = LiveFishMotion.sample(shownSpecies, liveElapsedSeconds(view), shownLiveDodge);
            float pulse = 1.0F + 0.12F * Mth.sin(clock * 9.0F);
            float guideY = currentFishHeight() + pose.hopY() + 0.16F;
            shape = SpriteVoxels.targetCrosshair(pose.headX(), pose.headZ(), guideY, 0.85F * pulse);
            color = 0xE6FF3838;
        } else {
            float guideY = currentFishHeight() + 0.16F;
            float[] seg = StrokeValidator.guideSegment(shownStage, shownSpecies);
            shape = SpriteVoxels.directionalArrow(seg[0], seg[1], seg[2], seg[3], guideY, clock);
            color = switch (shownStage) {
                case OPEN_BELLY -> 0xE0FF8855;
                case DESCALE_SIDE_1 -> 0xE066E8FF;
                case DESCALE_SIDE_2 -> 0xE044D4FF;
                case FILLET_S1_UPPER -> 0xE0FFE066;
                case FILLET_S1_LOWER -> 0xE088FF88;
                case FILLET_S2_UPPER -> 0xE0FFCC44;
                case FILLET_S2_LOWER -> 0xE066FFAA;
                case SEPARATE_HEAD -> 0xE0FFFFFF;
                case SPLIT_HEAD -> 0xE8FFEE66;
                case SLICE_CARTILAGE -> 0xE8AAEEFF;
                default -> 0xC0FFFFFF;
            };
        }
        guide.setShape(shape, SpriteVoxels.WHITE_SPRITE, true);
        guide.setTint(color);
        guide.setVisible(true);
    }

    private Optional<ItemStack> activeKnife() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return Optional.empty();
        }
        ItemStack carried = player.inventoryMenu.getCarried();
        if (FishKillHelper.isKnife(carried)) {
            return Optional.of(carried);
        }
        if (!carried.isEmpty()) {
            return Optional.empty();
        }
        int slot = FishBoardLogic.findKnifeSlot(player.getInventory());
        return slot >= 0 ? Optional.of(player.getInventory().getItem(slot)) : Optional.empty();
    }

    private boolean isKnifeOfferedOnly() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.inventoryMenu.getCarried().isEmpty();
    }

    private void updateKnife(StationView view, float dt) {
        NodeView knifeNode = view.node("knife").orElse(null);
        NodeView knifeTurn = view.node("knife_turn").orElse(null);
        if (knifeNode == null || knifeTurn == null) {
            return;
        }
        Optional<ItemStack> tool = activeKnife();
        view.setHandItem(tool.orElse(ItemStack.EMPTY));
        if (tool.isEmpty()) {
            knifeNode.setVisible(false);
            view.setCarriedHidden(false);
            view.releaseNode();
            return;
        }

        // Keep the knife ALWAYS visible in the cutting interface whenever the player has a knife!
        Item item = tool.get().getItem();
        if (item != shownKnife) {
            shownKnife = item;
            knifeNode.setVisual(Visual.ofItem(item).withAnchor(new Vector3f(8.0F, 8.0F, 8.0F)));
        }
        knifeNode.setVisible(true);

        boolean hasFish = shownSpecies != null && shownStage != PrepStage.EMPTY;
        Optional<Vector3f> cursor = hoveringBook ? Optional.empty() : fishCursor(view);
        boolean activeOverBoard = dragging || !Float.isNaN(chopAnim) || (hasFish && cursor.isPresent());
        view.setCarriedHidden(activeOverBoard);
        if (activeOverBoard) {
            view.holdNode("knife");
        } else {
            view.releaseNode();
        }

        boolean offered = isKnifeOfferedOnly();
        int tint;
        if (!activeOverBoard) {
            tint = REST_TINT;
        } else if (offered && !dragging && Float.isNaN(chopAnim)) {
            tint = OFFERED_TINT;
        } else {
            tint = 0xFFFFFFFF;
        }
        knifeNode.setTint(tint);

        float surfaceY = currentFishHeight();
        float wantX;
        float wantZ;
        float wantY;
        if (dragging) {
            wantX = dragCurX;
            wantZ = dragCurZ;
            wantY = surfaceY + 0.55F;
        } else if (hasFish && cursor.isPresent()) {
            wantX = cursor.get().x;
            wantZ = cursor.get().z;
            wantY = surfaceY + 2.35F;
        } else {
            // Poised visibly on the right side of the Manaita when browsing the Cook Book or empty board!
            wantX = KNIFE_REST_X;
            wantZ = KNIFE_REST_Z;
            wantY = (hasFish ? Math.min(surfaceY, 3.8F) + 2.05F : 1.35F) + 0.12F * Mth.sin(clock * 2.4F);
        }

        float follow = 1.0F - (float) Math.exp(-dt * 24.0F);
        knifeX += (wantX - knifeX) * follow;
        knifeZ += (wantZ - knifeZ) * follow;
        knifeY += (wantY - knifeY) * follow;

        float y = knifeY;
        if (!Float.isNaN(chopAnim)) {
            chopAnim += dt;
            float down = chopAnim < 0.06F ? chopAnim / 0.06F : Math.max(0.0F, 1.0F - (chopAnim - 0.06F) / 0.14F);
            y += (surfaceY - knifeY) * down;
            if (chopAnim >= 0.20F) {
                chopAnim = Float.NaN;
            }
        }

        // Dynamic authentic knife angles per Japanese preparation step
        float yawDeg = 0.0F;
        float pitchDeg = 20.0F;
        float rollDeg = -135.0F;
        if (!activeOverBoard && !hasFish) {
            yawDeg = -18.0F;
            pitchDeg = 42.0F;
            rollDeg = -125.0F;
        } else {
            switch (shownStage) {
                case LIVE -> {
                    pitchDeg = 0.0F;
                    rollDeg = -135.0F;
                }
                case OPEN_BELLY -> {
                    yawDeg = 180.0F;
                    pitchDeg = 28.0F;
                    rollDeg = -120.0F;
                }
                case DESCALE_SIDE_1, DESCALE_SIDE_2 -> {
                    yawDeg = 180.0F;
                    pitchDeg = 58.0F;
                    rollDeg = -115.0F;
                }
                case TRIM_FINS -> {
                    yawDeg = 35.0F;
                    pitchDeg = 16.0F;
                    rollDeg = -130.0F;
                }
                case FILLET_S1_UPPER, FILLET_S2_UPPER -> {
                    yawDeg = 0.0F;
                    pitchDeg = 68.0F;
                    rollDeg = -135.0F;
                }
                case FILLET_S1_LOWER, FILLET_S2_LOWER -> {
                    yawDeg = 180.0F;
                    pitchDeg = 68.0F;
                    rollDeg = -135.0F;
                }
                case SEPARATE_HEAD -> {
                    yawDeg = 90.0F;
                    pitchDeg = 12.0F;
                    rollDeg = -135.0F;
                }
                default -> {
                    yawDeg = -12.0F;
                    pitchDeg = 24.0F;
                    rollDeg = -135.0F;
                }
            }
        }
        knifeTurn.moveTo(knifeX, y + 0.9F, knifeZ, 0.0F);
        knifeTurn.rotateTo(0.0F, yawDeg, 0.0F, 0.0F);
        knifeNode.rotateTo(pitchDeg, 0.0F, rollDeg, 0.05F);
    }

    private Optional<Vector3f> fishCursor(StationView view) {
        float y = BOARD_TOP + currentFishHeight();
        if (shownSpecies != null && shownStage == PrepStage.LIVE) {
            y += LiveFishMotion.sample(shownSpecies, liveElapsedSeconds(view), shownLiveDodge).hopY();
        }
        return view.cursorOn(y)
                .filter(p -> Math.abs(p.x - CENTER_X) <= 7.5F && Math.abs(p.z - CENTER_Z) <= 6.8F)
                .map(p -> new Vector3f(p.x - CENTER_X, 0.0F, p.z - CENTER_Z));
    }

    private void updateCarriedDrag(StationView view, float dt) {
        if (!carriedDrag || !dragging) {
            return;
        }
        if (!view.isPointerHeld() || !view.isFocused()) {
            finishStroke(view);
            carriedDrag = false;
            return;
        }
        fishCursor(view).ifPresent(pt -> updateDragProgress(view, pt.x, pt.z, dt));
    }

    private void startStroke(StationView view, float x, float z) {
        dragging = true;
        dragStartX = x;
        dragStartZ = z;
        dragCurX = x;
        dragCurZ = z;
        particleAccum = 0.0F;
    }

    private void updateDragProgress(StationView view, float x, float z, float dt) {
        float stepDist = (float) Math.hypot(x - dragCurX, z - dragCurZ);
        dragCurX = x;
        dragCurZ = z;

        float trailY = currentFishHeight() + 0.20F;
        NodeView trail = view.node("trail").orElse(null);
        if (trail != null) {
            float[] dir = StrokeValidator.requiredDirection(shownStage);
            StrokeValidator.Result preview = StrokeValidator.validate(dragStartX, dragStartZ, dragCurX, dragCurZ, dir[0], dir[1], 0.8F, 0.55F);
            if ((shownStage == PrepStage.SPLIT_HEAD || shownStage == PrepStage.SLICE_CARTILAGE) && preview != StrokeValidator.Result.VALID) {
                StrokeValidator.Result rev = StrokeValidator.validate(dragStartX, dragStartZ, dragCurX, dragCurZ, -dir[0], -dir[1], 0.8F, 0.55F);
                if (rev == StrokeValidator.Result.VALID) {
                    preview = rev;
                }
            }
            int color = switch (preview) {
                case VALID -> 0xE855FF88;
                case WRONG_DIRECTION -> 0xE8FF4455;
                case TOO_SHORT -> 0xCCFFEE88;
            };
            trail.setShape(SpriteVoxels.strokeLine(dragStartX, dragStartZ, dragCurX, dragCurZ, trailY), SpriteVoxels.WHITE_SPRITE, true);
            trail.setTint(color);
            trail.setVisible(true);
        }

        particleAccum += stepDist;
        if (particleAccum >= 0.9F) {
            particleAccum = 0.0F;
            Vector3f at = new Vector3f(CENTER_X + x, BOARD_TOP + currentFishHeight() + 0.2F, CENTER_Z + z);
            if (shownStage.isDescaling() && shownSpecies != null) {
                view.spawnParticles(DiegesisParticles.SPARK, at, new Vector3f(0.0F, 6.0F, 0.0F), 3.0F, 2, shownSpecies.scaleColor());
            } else {
                view.spawnParticles(DiegesisParticles.DROPLET, at, new Vector3f(0.0F, 4.0F, 0.0F), 2.0F, 1, 0xCCEE6666);
            }
        }
    }

    private void finishStroke(StationView view) {
        dragging = false;
        view.node("trail").ifPresent(n -> n.setVisible(false));
        if (shownSpecies == null || shownStage == PrepStage.EMPTY) {
            return;
        }
        CompoundTag payload = new CompoundTag();
        payload.putFloat(FishBoardStation.PAYLOAD_SX, dragStartX);
        payload.putFloat(FishBoardStation.PAYLOAD_SZ, dragStartZ);
        payload.putFloat(FishBoardStation.PAYLOAD_EX, dragCurX);
        payload.putFloat(FishBoardStation.PAYLOAD_EZ, dragCurZ);

        switch (shownStage) {
            case LIVE -> {
                chopAnim = 0.0F;
                view.sendAction(FishBoardStation.ACTION_IKEJIME, payload);
            }
            case OPEN_BELLY -> view.sendAction(FishBoardStation.ACTION_OPEN_BELLY, payload);
            case DESCALE_SIDE_1, DESCALE_SIDE_2 -> view.sendAction(FishBoardStation.ACTION_SCRAPE_SCALES, payload);
            case FILLET_S1_UPPER, FILLET_S1_LOWER, FILLET_S2_UPPER, FILLET_S2_LOWER ->
                    view.sendAction(FishBoardStation.ACTION_FILLET, payload);
            case SEPARATE_HEAD -> {
                chopAnim = 0.0F;
                view.sendAction(FishBoardStation.ACTION_SEPARATE_HEAD, payload);
            }
            case SPLIT_HEAD -> {
                chopAnim = 0.0F;
                view.sendAction(FishBoardStation.ACTION_SPLIT_HEAD, payload);
            }
            case SLICE_CARTILAGE -> {
                chopAnim = 0.0F;
                view.sendAction(FishBoardStation.ACTION_SLICE_CARTILAGE, payload);
            }
            default -> {
            }
        }
    }

    private boolean canTakeWithRightClick() {
        return shownStage == PrepStage.LIVE
                || shownStage == PrepStage.OPEN_BELLY
                || shownStage == PrepStage.SEPARATE_HEAD
                || shownStage == PrepStage.SPLIT_HEAD
                || (shownStage == PrepStage.SLICE_CARTILAGE && shownScaleProgress == 0)
                || shownStage == PrepStage.EXTRACT_SPINAL_CORD;
    }

    private static int finIndexForNode(String node) {
        if ("fin_dorsal".equals(node)) {
            return 0;
        }
        if ("fin_caudal".equals(node)) {
            return 1;
        }
        return -1;
    }

    @Override
    public void onEvent(StationView view, SceneEvent event) {
        if (event instanceof SceneEvent.Hover hover) {
            hoveringBook = "book_open".equals(hover.node());
            hoveredOrgan = (hover.node() != null && hover.node().startsWith("organ_")) ? hover.node() : null;
            hoveredFin = finIndexForNode(hover.node()) >= 0 ? hover.node() : null;
            return;
        }
        if (event instanceof SceneEvent.Click click) {
            if ("book_open".equals(click.node())) {
                return;
            }
            handleClick(view, click.node(), click.button());
            return;
        }
        if (event instanceof SceneEvent.Stroke stroke && "work_zone".equals(stroke.node())) {
            handleStrokeEvent(view, stroke);
        }
    }

    private void handleClick(StationView view, String node, int button) {
        if (node != null && node.startsWith("organ_") && shownStage == PrepStage.EXTRACT_ORGANS) {
            int idx = Integer.parseInt(node.substring("organ_".length()));
            sendExtractOrgan(view, idx, button == 1);
            return;
        }
        if (node != null && node.startsWith("organ_") && shownStage == PrepStage.SCOOP_EYES && (button == 0 || button == 1)) {
            int idx = Integer.parseInt(node.substring("organ_".length()));
            sendScoopEye(view, idx);
            return;
        }
        if (node != null && node.startsWith("organ_") && shownStage == PrepStage.EXTRACT_SPINAL_CORD && (button == 0 || button == 1)) {
            view.sendAction(FishBoardStation.ACTION_EXTRACT_SPINAL_CORD, new CompoundTag());
            return;
        }
        int finIdx = finIndexForNode(node);
        if (finIdx >= 0 && shownStage == PrepStage.TRIM_FINS && button == 0) {
            sendTrimFin(view, finIdx);
            return;
        }
        if ("surface".equals(node) && button == 1 && canTakeWithRightClick()) {
            view.sendAction(FishBoardStation.ACTION_TAKE, new CompoundTag());
        }
    }

    private void handleStrokeEvent(StationView view, SceneEvent.Stroke stroke) {
        if (stroke.button() == 1) {
            if (stroke.phase() == SceneEvent.Stroke.Phase.START && canTakeWithRightClick()) {
                view.sendAction(FishBoardStation.ACTION_TAKE, new CompoundTag());
            }
            return;
        }
        if (stroke.button() != 0) {
            return;
        }
        Optional<Vector3f> pt = fishCursor(view);
        if (stroke.phase() == SceneEvent.Stroke.Phase.START) {
            if (activeKnife().isEmpty()) {
                showHint(view, "caption.sakana_delight.need_knife", ChatFormatting.RED);
                view.playSound(SoundEvents.WOOD_HIT, "fish", 0.35F, 1.3F);
                return;
            }
            if (pt.isEmpty()) {
                return;
            }
            if (shownStage == PrepStage.LIVE) {
                chopAnim = 0.0F;
                CompoundTag tag = new CompoundTag();
                tag.putFloat(FishBoardStation.PAYLOAD_EX, pt.get().x);
                tag.putFloat(FishBoardStation.PAYLOAD_EZ, pt.get().z);
                view.sendAction(FishBoardStation.ACTION_IKEJIME, tag);
                return;
            }
            startStroke(view, pt.get().x, pt.get().z);
        } else if (stroke.phase() == SceneEvent.Stroke.Phase.MOVE && dragging) {
            pt.ifPresent(v -> updateDragProgress(view, v.x, v.z, 0.016F));
        } else if (stroke.phase() == SceneEvent.Stroke.Phase.END && dragging) {
            pt.ifPresent(v -> {
                dragCurX = v.x;
                dragCurZ = v.z;
            });
            finishStroke(view);
        }
    }

    @Override
    public boolean onItemClick(StationView view, String node, ItemStack stack, int button, boolean shift) {
        // Never intercept clicks on the floating Cook Book so Diegesis's Book behavior handles them!
        if ("book_open".equals(node)) {
            return false;
        }
        if (FishSpecies.isBoardInput(stack)) {
            if (button == 0 || button == 1) {
                view.sendAction(FishBoardStation.ACTION_PLACE, new CompoundTag());
                return true;
            }
            return false;
        }
        if (FishBucketHandler.isScoopBucket(stack) && shownStage == PrepStage.LIVE) {
            if (button == 0 || button == 1) {
                view.sendAction(FishBoardStation.ACTION_SCOOP_LIVE, new CompoundTag());
                return true;
            }
            return false;
        }
        // Glass Bottle scoops out the tiny Salmon Brain (in SCOOP_EYES) or Gelatinous Spinal Cord (in EXTRACT_SPINAL_CORD)!
        if (stack.is(Items.GLASS_BOTTLE) && (button == 0 || button == 1)) {
            if (node != null && node.startsWith("organ_") && shownStage == PrepStage.SCOOP_EYES) {
                int idx = Integer.parseInt(node.substring("organ_".length()));
                sendScoopEye(view, idx);
                return true;
            }
            if (shownStage == PrepStage.EXTRACT_SPINAL_CORD && ("surface".equals(node) || "work_zone".equals(node) || (node != null && node.startsWith("organ_")))) {
                view.sendAction(FishBoardStation.ACTION_EXTRACT_SPINAL_CORD, new CompoundTag());
                return true;
            }
        }
        if (FishKillHelper.isKnife(stack)) {
            if (node != null && node.startsWith("organ_") && shownStage == PrepStage.EXTRACT_ORGANS) {
                int idx = Integer.parseInt(node.substring("organ_".length()));
                sendExtractOrgan(view, idx, button == 1);
                return true;
            }
            if (node != null && node.startsWith("organ_") && shownStage == PrepStage.SCOOP_EYES && button == 0) {
                int idx = Integer.parseInt(node.substring("organ_".length()));
                sendScoopEye(view, idx);
                return true;
            }
            int finIdx = finIndexForNode(node);
            if (finIdx >= 0 && shownStage == PrepStage.TRIM_FINS && button == 0) {
                sendTrimFin(view, finIdx);
                return true;
            }
            // Right-clicking at SEPARATE_HEAD keeps the Whole Fish Skeleton intact even while holding a knife!
            if (button == 1 && shownStage == PrepStage.SEPARATE_HEAD) {
                view.sendAction(FishBoardStation.ACTION_TAKE, new CompoundTag());
                return true;
            }
            if (button == 0 && shownSpecies != null
                    && shownStage != PrepStage.EMPTY
                    && shownStage != PrepStage.EXTRACT_ORGANS
                    && shownStage != PrepStage.TRIM_FINS
                    && shownStage != PrepStage.SCOOP_EYES
                    && shownStage != PrepStage.EXTRACT_SPINAL_CORD) {
                Optional<Vector3f> pt = fishCursor(view);
                if (pt.isPresent()) {
                    if (shownStage == PrepStage.LIVE) {
                        chopAnim = 0.0F;
                        CompoundTag tag = new CompoundTag();
                        tag.putFloat(FishBoardStation.PAYLOAD_EX, pt.get().x);
                        tag.putFloat(FishBoardStation.PAYLOAD_EZ, pt.get().z);
                        view.sendAction(FishBoardStation.ACTION_IKEJIME, tag);
                    } else {
                        carriedDrag = true;
                        startStroke(view, pt.get().x, pt.get().z);
                    }
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    @Override
    public boolean onInventoryShiftClick(StationView view, int slot, ItemStack stack) {
        if (shownStage == PrepStage.EMPTY && FishSpecies.isBoardInput(stack)) {
            CompoundTag data = new CompoundTag();
            data.putInt(FishBoardStation.PAYLOAD_FROM, slot);
            view.sendAction(FishBoardStation.ACTION_PLACE, data);
            return true;
        }
        return false;
    }

    private void sendExtractOrgan(StationView view, int index, boolean careful) {
        if (!careful && activeKnife().isEmpty()) {
            showHint(view, "caption.sakana_delight.need_knife", ChatFormatting.RED);
            return;
        }
        chopAnim = careful ? Float.NaN : 0.0F;
        CompoundTag data = new CompoundTag();
        data.putInt(FishBoardStation.PAYLOAD_INDEX, index);
        data.putBoolean(FishBoardStation.PAYLOAD_CAREFUL, careful);
        view.sendAction(FishBoardStation.ACTION_EXTRACT_ORGAN, data);
    }

    private void sendScoopEye(StationView view, int index) {
        List<FishSpecies.OrganDef> parts = activeOrgans();
        boolean needsBottle = index >= 0 && index < parts.size() && parts.get(index).requiresBottle();
        if (!needsBottle && activeKnife().isEmpty()) {
            showHint(view, "caption.sakana_delight.need_knife", ChatFormatting.RED);
            view.playSound(SoundEvents.WOOD_HIT, "fish", 0.35F, 1.3F);
            return;
        }
        if (!needsBottle) {
            chopAnim = 0.0F;
        }
        CompoundTag data = new CompoundTag();
        data.putInt(FishBoardStation.PAYLOAD_INDEX, index);
        view.sendAction(FishBoardStation.ACTION_SCOOP_EYE, data);
    }

    private void sendTrimFin(StationView view, int index) {
        if (activeKnife().isEmpty()) {
            showHint(view, "caption.sakana_delight.need_knife", ChatFormatting.RED);
            view.playSound(SoundEvents.WOOD_HIT, "fish", 0.35F, 1.3F);
            return;
        }
        chopAnim = 0.0F;
        CompoundTag data = new CompoundTag();
        data.putInt(FishBoardStation.PAYLOAD_INDEX, index);
        view.sendAction(FishBoardStation.ACTION_TRIM_FIN, data);
    }

    @Override
    public void onEffect(StationView view, ResourceLocation effect, String node, CompoundTag data) {
        float surfaceY = currentFishHeight();
        if (FishBoardStation.EFFECT_PLACED.equals(effect)) {
            view.playSound(ModSounds.BLOCK_CUTTING_BOARD_PLACE.get(), "fish", 0.85F, 1.0F);
            if (data.getBoolean(FishBoardStation.PAYLOAD_WATER)) {
                view.playSound(SoundEvents.BUCKET_EMPTY_FISH, "fish", 0.7F, 1.05F);
                view.spawnParticles(DiegesisParticles.SPLASH, "fish", 12, 0xCC4DA8FF);
            }
            view.node("fish").ifPresent(n -> {
                n.moveTo(0.0F, 3.0F, 0.0F, 0.0F);
                n.hopTo(0.0F, 0.0F, 0.0F, 0.8F, 0.22F);
            });
        } else if (FishBoardStation.EFFECT_TAKEN.equals(effect)) {
            if (data.getBoolean(FishBoardStation.PAYLOAD_WATER)) {
                view.playSound(SoundEvents.BUCKET_FILL_FISH, "fish", 0.75F, 1.05F);
                view.spawnParticles(DiegesisParticles.SPLASH, "fish", 8, 0xCC4DA8FF);
            } else {
                view.playSound(SoundEvents.ITEM_PICKUP, "fish", 0.55F, 1.25F);
            }
            if (data.getBoolean(FishBoardStation.PAYLOAD_SKELETON)) {
                FishSpecies.byId(data.getString(FishBoardStation.KEY_SPECIES)).ifPresent(sp ->
                        launchFlyItem(view, sp.skeletonItem(), 0.0F, 1.8F, 0.0F));
                if (view.isFocused()) {
                    showHint(view, "caption.sakana_delight.kept_skeleton", ChatFormatting.GREEN);
                }
            }
        } else if (FishBoardStation.EFFECT_IKEJIME.equals(effect)) {
            view.playSound(ModSounds.BLOCK_CUTTING_BOARD_KNIFE.get(), "fish", 1.0F, 0.75F);
            view.playSound(SoundEvents.PLAYER_ATTACK_CRIT, "fish", 0.55F, 1.35F);
            view.node("fish").ifPresent(n -> n.shake(0.55F, 0.18F));
            float hx = data.getFloat(FishBoardStation.PAYLOAD_EX);
            float hz = data.getFloat(FishBoardStation.PAYLOAD_EZ);
            boolean mastery = data.getBoolean(FishBoardStation.PAYLOAD_MASTERY);
            int count = data.getInt(FishBoardStation.PAYLOAD_COUNT);
            view.spawnParticles(DiegesisParticles.SPARK,
                    new Vector3f(CENTER_X + hx, BOARD_TOP + surfaceY + 0.2F, CENTER_Z + hz),
                    new Vector3f(0.0F, 10.0F, 0.0F), 4.0F, mastery ? 22 : 10, 0xFFFFDD66);
            if (mastery) {
                view.playSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, "fish", 0.85F, 1.0F);
                view.playSound(SoundEvents.PLAYER_LEVELUP, "fish", 0.65F, 1.15F);
                view.spawnParticles(DiegesisParticles.GLINT, "fish", 18, 0xFFFFEE55);
                if (view.isFocused()) {
                    showHint(view, "caption.sakana_delight.ikejime_mastery", ChatFormatting.GOLD);
                }
            } else if (count > 0 && view.isFocused()) {
                view.showCaption(Component.translatable("caption.sakana_delight.ikejime_progress",
                        count, IkejimeProgressData.IKEJIME_GOAL).withStyle(ChatFormatting.GOLD), 2.5F);
                after(2.6F, () -> updateStageCaption(view));
            }
        } else if (FishBoardStation.EFFECT_BELLY_OPENED.equals(effect)) {
            view.playSound(ModSounds.BLOCK_CUTTING_BOARD_KNIFE.get(), "fish", 0.9F, 1.15F);
            view.playSound(SoundEvents.SLIME_SQUISH_SMALL, "fish", 0.65F, 0.9F);
            view.node("fish").ifPresent(n -> n.shake(0.3F, 0.14F));
            view.spawnParticles(DiegesisParticles.DROPLET, "fish", 10, 0xCCDD4455);
        } else if (FishBoardStation.EFFECT_ORGAN_EXTRACTED.equals(effect)) {
            int idx = data.getInt(FishBoardStation.PAYLOAD_INDEX);
            boolean careful = data.getBoolean(FishBoardStation.PAYLOAD_CAREFUL);
            view.playSound(careful ? SoundEvents.ITEM_PICKUP : ModSounds.BLOCK_CUTTING_BOARD_KNIFE.get(), "fish", 0.75F, careful ? 1.45F : 1.25F);
            view.playSound(SoundEvents.SLIME_SQUISH_SMALL, "fish", 0.45F, 1.2F);
            if (shownSpecies != null) {
                List<FishSpecies.OrganDef> organs = shownSpecies.organsFor(shownFemale);
                if (idx >= 0 && idx < organs.size()) {
                    FishSpecies.OrganDef organ = organs.get(idx);
                    launchFlyItem(view, organ.item(), organ.offsetX(), organ.offsetY() + 0.4F, organ.offsetZ());
                    view.spawnParticles(DiegesisParticles.GLINT,
                            new Vector3f(CENTER_X + organ.offsetX(), BOARD_TOP + organ.offsetY() + 0.8F, CENTER_Z + organ.offsetZ()),
                            new Vector3f(0.0F, 8.0F, 0.0F), 2.5F, 6, careful ? 0xFF88FFCC : 0xFFFFCC88);
                }
            }
        } else if (FishBoardStation.EFFECT_BILE_RUPTURE.equals(effect)) {
            view.playSound(SoundEvents.SLIME_SQUISH, "fish", 0.95F, 0.7F);
            view.playSound(SoundEvents.PLAYER_HURT, "fish", 0.85F, 1.0F);
            view.node("fish").ifPresent(n -> n.shake(0.75F, 0.32F));
            view.spawnParticles(DiegesisParticles.SPLASH, "fish", 20, 0xEE99DD22);
            view.spawnParticles(DiegesisParticles.SMOKE, "fish", 10, 0xCC77AA22);
            if (view.isFocused()) {
                showHint(view, "caption.sakana_delight.bile_ruptured", ChatFormatting.RED);
            }
        } else if (FishBoardStation.EFFECT_SPLEEN_RUPTURE.equals(effect)) {
            view.playSound(SoundEvents.SLIME_SQUISH, "fish", 0.95F, 0.65F);
            view.playSound(SoundEvents.PLAYER_HURT, "fish", 0.85F, 0.95F);
            view.node("fish").ifPresent(n -> n.shake(0.75F, 0.32F));
            view.spawnParticles(DiegesisParticles.SPLASH, "fish", 20, 0xEE991830);
            view.spawnParticles(DiegesisParticles.SMOKE, "fish", 10, 0xCC661122);
            if (view.isFocused()) {
                showHint(view, "caption.sakana_delight.spleen_ruptured", ChatFormatting.RED);
            }
        } else if (FishBoardStation.EFFECT_TOXIN_RUPTURE.equals(effect)) {
            view.playSound(SoundEvents.PUFFER_FISH_STING, "fish", 1.0F, 0.85F);
            view.playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE, "fish", 0.75F, 0.75F);
            view.node("fish").ifPresent(n -> n.shake(0.8F, 0.35F));
            view.spawnParticles(DiegesisParticles.SPLASH, "fish", 22, 0xEE77FF33);
            view.spawnParticles(DiegesisParticles.SMOKE, "fish", 14, 0xCCAA44FF);
            if (view.isFocused()) {
                showHint(view, "caption.sakana_delight.toxin_ruptured", ChatFormatting.RED);
            }
        } else if (FishBoardStation.EFFECT_SCALES_SCRAPED.equals(effect)) {
            boolean done = data.getBoolean(FishBoardStation.PAYLOAD_DONE);
            int color = data.getInt(FishBoardStation.PAYLOAD_COLOR);
            view.playSound(SoundEvents.GRINDSTONE_USE, "fish", 0.35F, 1.75F);
            view.playSound(ModSounds.BLOCK_CUTTING_BOARD_KNIFE.get(), "fish", 0.55F, 1.4F);
            view.node("fish").ifPresent(n -> n.shake(0.2F, 0.1F));
            view.spawnParticles(DiegesisParticles.SPARK, "fish", done ? 16 : 9, color);
            if (done && shownSpecies != null) {
                launchFlyItem(view, shownSpecies.scalesItem(), 0.0F, surfaceY + 0.3F, 0.0F);
            }
        } else if (FishBoardStation.EFFECT_FIN_TRIMMED.equals(effect)) {
            int idx = data.getInt(FishBoardStation.PAYLOAD_INDEX);
            boolean done = data.getBoolean(FishBoardStation.PAYLOAD_DONE);
            view.playSound(SoundEvents.SHEEP_SHEAR, "fish", 0.85F, 1.25F);
            view.playSound(ModSounds.BLOCK_CUTTING_BOARD_KNIFE.get(), "fish", 0.75F, 1.35F);
            view.node("fish").ifPresent(n -> n.shake(0.25F, 0.12F));
            FishSpecies sp = FishSpecies.byId(data.getString(FishBoardStation.KEY_SPECIES)).orElse(shownSpecies);
            if (sp != null && idx >= 0 && idx < sp.fins().size()) {
                FishSpecies.FinDef fin = sp.fins().get(idx);
                view.spawnParticles(DiegesisParticles.SPARK,
                        new Vector3f(CENTER_X + fin.offsetX(), BOARD_TOP + fin.offsetY() + 0.4F, CENTER_Z + fin.offsetZ()),
                        new Vector3f(0.0F, 7.5F, 0.0F), 3.0F, 10, sp.scaleColor());
                if (done && sp.isPufferfish()) {
                    launchFlyItem(view, ModItems.FUGU_FIN, fin.offsetX(), fin.offsetY() + 0.4F, fin.offsetZ());
                }
            }
        } else if (FishBoardStation.EFFECT_FLIPPED.equals(effect)) {
            int side = data.getInt(FishBoardStation.PAYLOAD_SIDE);
            view.playSound(SoundEvents.COD_FLOP, "fish", 0.55F, 1.15F);
            view.playSound(ModSounds.BLOCK_CUTTING_BOARD_PLACE.get(), "fish", 0.65F, 1.12F);
            view.spawnParticles(DiegesisParticles.SPLASH, "fish", 8, 0xAA88D4FF);
            view.node("fish").ifPresent(n -> n.hopTo(0.0F, 0.0F, 0.0F, 2.35F, 0.28F));
            if (view.isFocused() && side == 2) {
                showHint(view, "caption.sakana_delight.flipped_side_2", ChatFormatting.GOLD);
            }
        } else if (FishBoardStation.EFFECT_FILLETED.equals(effect)) {
            view.playSound(ModSounds.BLOCK_CUTTING_BOARD_KNIFE.get(), "fish", 1.0F, 1.05F);
            view.playSound(ModSounds.BLOCK_FOOD_SLICE.get(), "fish", 0.85F, 1.0F);
            view.node("fish").ifPresent(n -> n.shake(0.35F, 0.14F));
            view.spawnParticles(DiegesisParticles.GLINT, "fish", 10, 0xFFFFEEAA);
            if (shownSpecies != null) {
                PrepStage cutStage = PrepStage.byId(data.getString(FishBoardStation.KEY_STAGE));
                boolean upperZ = (cutStage == PrepStage.FILLET_S1_UPPER || cutStage == PrepStage.FILLET_S2_LOWER);
                launchFlyItem(view, shownSpecies.filletItem(shownTainted), 0.0F, surfaceY + 0.3F, upperZ ? 1.5F : -1.5F);
            }
        } else if (FishBoardStation.EFFECT_HEAD_SEPARATED.equals(effect)) {
            view.playSound(ModSounds.BLOCK_CUTTING_BOARD_KNIFE.get(), "fish", 1.0F, 0.7F);
            view.playSound(SoundEvents.SKELETON_HURT, "fish", 0.55F, 1.25F);
            view.spawnParticles(DiegesisParticles.SPARK, "fish", 14, 0xFFFFFFFF);
            FishSpecies.byId(data.getString(FishBoardStation.KEY_SPECIES)).ifPresent(sp -> {
                launchFlyItem(view, sp.headItem(), sp.collarX(), 2.0F, 0.0F);
                launchFlyItem(view, sp.bonesItem(), -2.0F, 2.0F, 0.0F);
            });
            if (view.isFocused()) {
                showHint(view, "caption.sakana_delight.prep_complete", ChatFormatting.GREEN);
            }
        } else if (FishBoardStation.EFFECT_HEAD_SPLIT.equals(effect)) {
            view.playSound(ModSounds.BLOCK_CUTTING_BOARD_KNIFE.get(), "fish", 1.0F, 0.78F);
            view.playSound(SoundEvents.SKELETON_HURT, "fish", 0.55F, 1.1F);
            view.node("fish").ifPresent(n -> n.hopTo(0.0F, 0.0F, 0.0F, 1.4F, 0.22F));
            view.spawnParticles(DiegesisParticles.SPARK, "fish", 14, 0xFFFFEEDD);
            view.spawnParticles(DiegesisParticles.DROPLET, "fish", 8, 0xCCDD5566);
        } else if (FishBoardStation.EFFECT_EYE_SCOOPED.equals(effect)) {
            int idx = data.getInt(FishBoardStation.PAYLOAD_INDEX);
            boolean done = data.getBoolean(FishBoardStation.PAYLOAD_DONE);
            FishSpecies sp = FishSpecies.byId(data.getString(FishBoardStation.KEY_SPECIES)).orElse(shownSpecies != null ? shownSpecies : FishSpecies.COD);
            List<FishSpecies.OrganDef> parts = sp.headParts();
            boolean bottled = idx >= 0 && idx < parts.size() && parts.get(idx).requiresBottle();
            view.playSound(bottled ? SoundEvents.BOTTLE_FILL : ModSounds.BLOCK_CUTTING_BOARD_KNIFE.get(), "fish", 0.85F, 1.25F);
            view.playSound(SoundEvents.SLIME_SQUISH_SMALL, "fish", 0.55F, 1.25F);
            if (idx >= 0 && idx < parts.size()) {
                FishSpecies.OrganDef part = parts.get(idx);
                launchFlyItem(view, part.item(), part.offsetX(), part.offsetY() + 0.4F, part.offsetZ());
                view.spawnParticles(DiegesisParticles.GLINT,
                        new Vector3f(CENTER_X + part.offsetX(), BOARD_TOP + part.offsetY() + 0.6F, CENTER_Z + part.offsetZ()),
                        new Vector3f(0.0F, 7.0F, 0.0F), 2.5F, 8, bottled ? 0xFFAADDFF : 0xFFCCF0FF);
            }
            if (done) {
                Item cutHead = sp == FishSpecies.SALMON ? ModItems.CUT_SALMON_HEAD : ModItems.CUT_COD_HEAD;
                launchFlyItem(view, cutHead, 0.0F, 1.9F, 2.2F);
                launchFlyItem(view, cutHead, 0.0F, 1.9F, -2.2F);
                if (view.isFocused()) {
                    showHint(view, sp == FishSpecies.SALMON
                            ? "caption.sakana_delight.salmon_head_complete"
                            : "caption.sakana_delight.cod_head_complete", ChatFormatting.GREEN);
                }
            }
        } else if (FishBoardStation.EFFECT_CARTILAGE_SLICED.equals(effect)) {
            boolean done = data.getBoolean(FishBoardStation.PAYLOAD_DONE);
            view.playSound(ModSounds.BLOCK_CUTTING_BOARD_KNIFE.get(), "fish", 0.9F, 1.45F);
            view.playSound(ModSounds.BLOCK_FOOD_SLICE.get(), "fish", 0.8F, 1.3F);
            view.node("fish").ifPresent(n -> n.shake(0.25F, 0.12F));
            view.spawnParticles(DiegesisParticles.SPARK, "fish", done ? 16 : 8, 0xFFEEF7FF);
            if (done) {
                launchFlyItem(view, ModItems.THIN_SALMON_CARTILAGE, 0.0F, 1.6F, 0.0F);
                if (view.isFocused()) {
                    showHint(view, "caption.sakana_delight.cartilage_complete", ChatFormatting.GREEN);
                }
            }
        } else if (FishBoardStation.EFFECT_SPINAL_CORD_EXTRACTED.equals(effect)) {
            view.playSound(SoundEvents.BOTTLE_FILL, "fish", 0.95F, 1.15F);
            view.playSound(SoundEvents.SLIME_SQUISH_SMALL, "fish", 0.65F, 1.35F);
            view.spawnParticles(DiegesisParticles.GLINT, "fish", 14, 0xFFCCEEFF);
            launchFlyItem(view, ModItems.SALMON_SPINAL_CORD, 0.0F, 1.6F, 0.0F);
            if (view.isFocused()) {
                showHint(view, "caption.sakana_delight.spinal_cord_complete", ChatFormatting.GREEN);
            }
        } else if (FishBoardStation.EFFECT_WRONG.equals(effect) || FishBoardStation.EFFECT_REFUSED.equals(effect)) {
            view.playSound(SoundEvents.WOOD_HIT, "fish", 0.45F, 1.45F);
            view.node("fish").ifPresent(n -> n.shake(0.3F, 0.15F));
            String reason = data.getString(FishBoardStation.PAYLOAD_REASON);
            if (view.isFocused() && !reason.isEmpty()) {
                showHint(view, "caption.sakana_delight." + reason, ChatFormatting.RED);
            }
        }
    }

    private void launchFlyItem(StationView view, Item item, float startX, float startY, float startZ) {
        flyCursor = (flyCursor + 1) % FLY_GHOSTS;
        view.node("fly_" + flyCursor).ifPresent(node -> {
            node.setShape(null, null);
            node.setVisual(Visual.ofItem(item).withAnchor(new Vector3f(8.0F, 8.0F, 8.0F)));
            node.scaleTo(0.45F, 0.0F);
            node.moveTo(startX, startY, startZ, 0.0F);
            node.setVisible(true);
            node.hopTo(startX, startY + 2.6F, startZ - 1.5F, 1.6F, 0.28F);
            after(0.28F, () -> {
                node.moveTo(startX, startY + 3.8F, startZ - 3.0F, 0.18F);
                node.scaleTo(0.0F, 0.18F);
            });
            after(0.48F, () -> node.setVisible(false));
        });
    }

    private void updateStageCaption(StationView view) {
        if (!view.isFocused()) {
            return;
        }
        boolean puffer = shownSpecies != null && shownSpecies.isPufferfish();
        boolean cod = shownSpecies == FishSpecies.COD;
        boolean salmon = shownSpecies == FishSpecies.SALMON;
        String key = switch (shownStage) {
            case EMPTY -> "caption.sakana_delight.stage.empty";
            case LIVE -> "caption.sakana_delight.stage.live";
            case OPEN_BELLY -> "caption.sakana_delight.stage.open_belly";
            case EXTRACT_ORGANS -> puffer
                    ? "caption.sakana_delight.stage.extract_organs_fugu"
                    : (cod
                        ? (shownFemale
                            ? "caption.sakana_delight.stage.extract_organs_cod_female"
                            : "caption.sakana_delight.stage.extract_organs_cod_male")
                        : (salmon
                            ? (shownFemale
                                ? "caption.sakana_delight.stage.extract_organs_salmon_female"
                                : "caption.sakana_delight.stage.extract_organs_salmon_male")
                            : "caption.sakana_delight.stage.extract_organs"));
            case DESCALE_SIDE_1 -> puffer
                    ? "caption.sakana_delight.stage.peel_skin_s1"
                    : "caption.sakana_delight.stage.descale_s1";
            case DESCALE_SIDE_2 -> puffer
                    ? "caption.sakana_delight.stage.peel_skin_s2"
                    : "caption.sakana_delight.stage.descale_s2";
            case TRIM_FINS -> "caption.sakana_delight.stage.trim_fins";
            case FILLET_S1_UPPER -> "caption.sakana_delight.stage.fillet_s1_upper";
            case FILLET_S1_LOWER -> "caption.sakana_delight.stage.fillet_s1_lower";
            case FILLET_S2_UPPER -> "caption.sakana_delight.stage.fillet_s2_upper";
            case FILLET_S2_LOWER -> "caption.sakana_delight.stage.fillet_s2_lower";
            case SEPARATE_HEAD -> "caption.sakana_delight.stage.separate_head";
            case SPLIT_HEAD -> salmon
                    ? "caption.sakana_delight.stage.split_head_salmon"
                    : "caption.sakana_delight.stage.split_head";
            case SCOOP_EYES -> salmon
                    ? "caption.sakana_delight.stage.scoop_eyes_salmon"
                    : "caption.sakana_delight.stage.scoop_eyes";
            case SLICE_CARTILAGE -> "caption.sakana_delight.stage.slice_cartilage";
            case EXTRACT_SPINAL_CORD -> "caption.sakana_delight.stage.extract_spinal_cord";
        };
        ChatFormatting color = shownStage == PrepStage.LIVE ? ChatFormatting.GOLD : ChatFormatting.AQUA;
        if (shownStage.isDescaling()) {
            view.showCaption(Component.translatable(key, shownScaleProgress, FishBoardStation.SCALE_PASSES_PER_SIDE).withStyle(color), 0);
        } else if (shownStage == PrepStage.SLICE_CARTILAGE) {
            view.showCaption(Component.translatable(key, shownScaleProgress, FishBoardStation.CARTILAGE_SLICES_REQUIRED).withStyle(ChatFormatting.YELLOW), 0);
        } else if (shownStage == PrepStage.TRIM_FINS) {
            int total = shownSpecies != null ? shownSpecies.fins().size() : 2;
            int done = Math.max(0, total - Integer.bitCount(shownFinsMask));
            view.showCaption(Component.translatable(key, done, total).withStyle(ChatFormatting.YELLOW), 0);
        } else if (shownStage == PrepStage.SCOOP_EYES) {
            int total = shownSpecies != null ? shownSpecies.headParts().size() : FishSpecies.COD_EYES.size();
            int done = Math.max(0, total - Integer.bitCount(shownOrgansMask));
            view.showCaption(Component.translatable(key, done, total).withStyle(ChatFormatting.YELLOW), 0);
        } else {
            view.showCaption(Component.translatable(key).withStyle(color), 0);
        }
    }

    private void showHint(StationView view, String key, ChatFormatting color) {
        view.showCaption(Component.translatable(key).withStyle(color), 2.5F);
        after(2.6F, () -> updateStageCaption(view));
    }
}
