package com.sakanadelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * Full-size 4-3-2-1 pyramid-stackable block (up to 10 items) used for placed Cod Heads and placed Raw Cod.
 * Right-clicking with the matching item adds to the pyramid without shrinking any item's 3D dimensions:
 * Level 1 (base) holds up to 4, Level 2 holds up to 3, Level 3 holds up to 2, and Level 4 holds the peak 1.
 */
public class PyramidStackBlock extends Block implements SimpleWaterloggedBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final int MAX_COUNT = 10;
    public static final IntegerProperty COUNT = IntegerProperty.create("count", 1, MAX_COUNT);

    public enum Mode {
        COD_HEAD,
        RAW_COD,
        SALMON_HEAD,
        RAW_SALMON
    }

    private final Mode mode;
    private final Supplier<Item> stackItem;

    public PyramidStackBlock(Properties properties, Mode mode, Supplier<Item> stackItem) {
        super(properties);
        this.mode = mode;
        this.stackItem = stackItem;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false)
                .setValue(COUNT, 1));
    }

    /** Returns the number of items on each pyramid level {base(max 4), lvl2(max 3), lvl3(max 2), peak(max 1)}. */
    public static int[] pyramidLayerCounts(int totalCount) {
        int clamped = Math.max(0, Math.min(MAX_COUNT, totalCount));
        int l1 = Math.min(4, clamped);
        int l2 = Math.max(0, Math.min(3, clamped - 4));
        int l3 = Math.max(0, Math.min(2, clamped - 7));
        int l4 = Math.max(0, Math.min(1, clamped - 9));
        return new int[] {l1, l2, l3, l4};
    }

    public Mode mode() {
        return mode;
    }

    public Item stackItem() {
        return stackItem.get();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        int count = state.getValue(COUNT);

        // Right-clicking with the matching item stacks it onto the pyramid (up to 4 + 3 + 2 + 1 = 10)
        if (held.is(stackItem.get()) && count < MAX_COUNT) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(COUNT, count + 1), Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS,
                        0.75F, 0.92F + count * 0.045F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        // Sneak + empty hand pops the topmost item cleanly off the pyramid
        if (player.isShiftKeyDown() && held.isEmpty()) {
            if (!level.isClientSide()) {
                ItemStack popped = new ItemStack(stackItem.get());
                if (!player.getInventory().add(popped)) {
                    player.drop(popped, false);
                }
                if (count <= 1) {
                    level.removeBlock(pos, false);
                } else {
                    level.setBlock(pos, state.setValue(COUNT, count - 1), Block.UPDATE_ALL);
                }
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.65F, 1.15F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        return InteractionResult.PASS;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(stackItem.get());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return buildShape(state, false);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return buildShape(state, true);
    }

    private VoxelShape buildShape(BlockState state, boolean clampCollision) {
        Direction facing = state.getValue(FACING);
        boolean ew = facing == Direction.EAST || facing == Direction.WEST;
        int count = state.getValue(COUNT);
        int[] layers = pyramidLayerCounts(count);

        if (mode == Mode.COD_HEAD || mode == Mode.SALMON_HEAD) {
            boolean salmon = mode == Mode.SALMON_HEAD;
            double layerH = salmon ? 7.25 : 6.4;
            double pitch = salmon ? 4.6 : 3.8;
            double headW = salmon ? 4.4 : 3.4;
            VoxelShape shape = Shapes.empty();
            for (int lvl = 0; lvl < 4; lvl++) {
                int n = layers[lvl];
                if (n <= 0) {
                    continue;
                }
                double halfW = ((n - 1) * pitch + headW) * 0.5;
                double minAcross = Math.max(0.0, 8.0 - halfW);
                double maxAcross = Math.min(16.0, 8.0 + halfW);
                double y0 = lvl * layerH;
                double y1 = y0 + layerH;
                if (clampCollision && y0 >= 24.0) {
                    continue;
                }
                if (clampCollision) {
                    y1 = Math.min(24.0, y1);
                }
                VoxelShape box = ew
                        ? Block.box(3.8, y0, minAcross, 12.4, y1, maxAcross)
                        : Block.box(minAcross, y0, 3.8, maxAcross, y1, 12.4);
                shape = Shapes.or(shape, box);
            }
            return shape.isEmpty() ? Block.box(4.5, 0.0, 3.8, 11.5, layerH, 12.4) : shape;
        }

        // RAW_COD (3.2px thick, 6.4px wide) and RAW_SALMON (4.35px thick, 7.25px wide) — exact 1:1 head-matched scale!
        boolean salmon = mode == Mode.RAW_SALMON;
        double layerH = salmon ? 4.35 : 3.2;
        double pitch = salmon ? 7.4 : 6.6;
        double bodyW = salmon ? 7.25 : 6.4;
        VoxelShape shape = Shapes.empty();
        for (int lvl = 0; lvl < 4; lvl++) {
            int n = layers[lvl];
            if (n <= 0) {
                continue;
            }
            double halfW = ((n - 1) * pitch + bodyW) * 0.5;
            double minAcross = Math.max(0.0, 8.0 - halfW);
            double maxAcross = Math.min(16.0, 8.0 + halfW);
            double y0 = lvl * layerH;
            double y1 = y0 + layerH;
            VoxelShape box = ew
                    ? Block.box(minAcross, y0, 0.0, maxAcross, y1, 16.0)
                    : Block.box(0.0, y0, minAcross, 16.0, y1, maxAcross);
            shape = Shapes.or(shape, box);
        }
        return shape.isEmpty() ? Block.box(0.0, 0.0, 4.4, 16.0, layerH, 11.6) : shape;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER)
                .setValue(COUNT, 1);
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
        builder.add(FACING, WATERLOGGED, COUNT);
    }
}
