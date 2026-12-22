package com.sakanadelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Placeable 3D Whole Fish Skeleton block (Head + Spine + Ribs + Tail kept intact after filleting).
 * Can be displayed decoratively or simmered whole in Japanese fish soups (Ara-jiru, Ara-dashi, Fish Stew).
 */
public class FishSkeletonBlock extends Block implements SimpleWaterloggedBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    // Cod & Salmon skeletons lie horizontally across X (head +X, tail -X) when facing NORTH
    private static final VoxelShape SHAPE_FLAT_NS = Block.box(1.0, 0.0, 5.5, 15.0, 2.2, 10.5);
    private static final VoxelShape SHAPE_FLAT_EW = Block.box(5.5, 0.0, 1.0, 10.5, 2.2, 15.0);
    // Pufferfish skeleton has its chunky upright 3D head attached to the spine
    private static final VoxelShape SHAPE_PUFFER_NS = Block.box(3.0, 0.0, 5.0, 13.5, 5.8, 11.0);
    private static final VoxelShape SHAPE_PUFFER_EW = Block.box(5.0, 0.0, 3.0, 11.0, 5.8, 13.5);

    private final boolean tall;

    public FishSkeletonBlock(Properties properties, boolean tall) {
        super(properties);
        this.tall = tall;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        boolean ew = facing == Direction.EAST || facing == Direction.WEST;
        if (tall) {
            return ew ? SHAPE_PUFFER_EW : SHAPE_PUFFER_NS;
        }
        return ew ? SHAPE_FLAT_EW : SHAPE_FLAT_NS;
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
}
