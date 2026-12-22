package com.sakanadelight.block;

import com.pockyl.diegesis.api.state.StationHost;
import com.pockyl.diegesis.api.state.StationState;
import com.sakanadelight.registry.ModBlockEntities;
import com.sakanadelight.station.FishBoardStation;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity backing the Hinoki Manaita; implements Diegesis {@link StationHost} so fish prep state persists in NBT
 * and renders live in-world even while idle.
 */
public class FishCuttingBoardBlockEntity extends BlockEntity implements StationHost {
    private static final String TAG_STATION = "SakanaStation";
    private final StationState stationState = new StationState(FishBoardStation.SCHEMA);

    public FishCuttingBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FISH_CUTTING_BOARD, pos, state);
    }

    @Override
    public StationState stationState() {
        return stationState;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put(TAG_STATION, stationState.save());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains(TAG_STATION)) {
            stationState.load(tag.getCompound(TAG_STATION));
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
