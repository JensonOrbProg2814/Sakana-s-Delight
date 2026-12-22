package com.sakanadelight.block;

import com.sakanadelight.fish.FishKillHelper;
import com.sakanadelight.fish.FishSpecies;
import com.sakanadelight.fish.PrepStage;
import com.sakanadelight.station.FishBoardStation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * The Hinoki Fish Cutting Board (Manaita) — a dedicated Japanese fish preparation block powered by Diegesis.
 */
public class FishCuttingBoardBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    /** Thick Japanese Hinoki cypress cutting board slab (2px tall, centered cleanly on the block). */
    private static final VoxelShape SHAPE_NS = Block.box(1.0, 0.0, 2.0, 15.0, 2.0, 14.0);
    private static final VoxelShape SHAPE_EW = Block.box(2.0, 0.0, 1.0, 14.0, 2.0, 15.0);

    public FishCuttingBoardBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        return (facing == Direction.EAST || facing == Direction.WEST) ? SHAPE_EW : SHAPE_NS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FishCuttingBoardBlockEntity(pos, state);
    }

    @Override
    public net.minecraft.world.InteractionResult use(BlockState state, Level level, BlockPos pos,
                                                     net.minecraft.world.entity.player.Player player,
                                                     net.minecraft.world.InteractionHand hand,
                                                     net.minecraft.world.phys.BlockHitResult hit) {
        // Prevent vanilla fish buckets (e.g. held in off-hand) from accidentally waterlogging the Manaita
        if (!player.isSecondaryUseActive() && FishSpecies.isBucket(player.getItemInHand(hand))) {
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.use(state, level, pos, player, hand, hit);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof FishCuttingBoardBlockEntity board && !level.isClientSide()) {
                dropBoardFish(level, pos, board);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private static void dropBoardFish(Level level, BlockPos pos, FishCuttingBoardBlockEntity board) {
        CompoundTag data = board.stationState().data();
        PrepStage stage = PrepStage.byId(data.getString(FishBoardStation.KEY_STAGE));
        FishSpecies species = FishSpecies.byId(data.getString(FishBoardStation.KEY_SPECIES)).orElse(null);
        if (species == null || stage == PrepStage.EMPTY) {
            return;
        }
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.25;
        double z = pos.getZ() + 0.5;
        if (stage == PrepStage.LIVE || stage == PrepStage.OPEN_BELLY) {
            ItemStack fish = new ItemStack(species.rawItem());
            if (stage == PrepStage.OPEN_BELLY) {
                FishKillHelper.markSlain(fish);
            }
            Containers.dropItemStack(level, x, y, z, fish);
        } else {
            // Mid-prep or skeleton fish broken off the board: drop its intact Whole Fish Skeleton!
            Containers.dropItemStack(level, x, y, z, new ItemStack(species.skeletonItem()));
        }
    }
}
