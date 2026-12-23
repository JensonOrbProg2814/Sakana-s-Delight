package com.sakanadelight.fish;

import com.sakanadelight.block.JapaneseFeastBlock;
import com.sakanadelight.block.PyramidStackBlock;
import com.sakanadelight.registry.ModBlocks;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraft.world.level.block.CauldronBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EnchantmentTableBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.SmithingTableBlock;
import net.minecraft.world.level.block.StonecutterBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Allows placing vanilla Raw Cod ({@link Items#COD}) directly into the world as a full-size 3D Cod block
 * that stacks into a 4-3-2-1 fishmonger pyramid when right-clicked with additional Raw Cod.
 * Carefully yields to interactive blocks (Hinoki Manaita, Cooking Pots, Skillets, chests, tables, etc.).
 */
public final class RawCodPlacementHandler {
    private RawCodPlacementHandler() {
    }

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (player.isSpectator()) {
                return InteractionResult.PASS;
            }
            ItemStack held = player.getItemInHand(hand);
            if (!held.is(Items.COD)) {
                return InteractionResult.PASS;
            }

            BlockPos hitPos = hitResult.getBlockPos();
            BlockState clicked = world.getBlockState(hitPos);

            // Let PyramidStackBlock.use() handle stacking onto an existing Raw Cod pyramid!
            if (clicked.is(ModBlocks.COD_PILE)) {
                return InteractionResult.PASS;
            }

            // Do not hijack right-clicks on cutting boards, containers, cooking pots, or interactive blocks
            if (!player.isShiftKeyDown() && isInteractiveBlock(world, hitPos, clicked)) {
                return InteractionResult.PASS;
            }

            BlockPos placePos = clicked.canBeReplaced() ? hitPos : hitPos.relative(hitResult.getDirection());
            if (!world.mayInteract(player, placePos)) {
                return InteractionResult.PASS;
            }
            BlockState existing = world.getBlockState(placePos);
            if (!existing.canBeReplaced()) {
                return InteractionResult.PASS;
            }

            FluidState fluid = world.getFluidState(placePos);
            Direction facing = player.getDirection().getOpposite();
            BlockState placed = ModBlocks.COD_PILE.defaultBlockState()
                    .setValue(PyramidStackBlock.FACING, facing)
                    .setValue(PyramidStackBlock.WATERLOGGED, fluid.getType() == Fluids.WATER)
                    .setValue(PyramidStackBlock.COUNT, 1);

            if (!world.isUnobstructed(placed, placePos, CollisionContext.of(player))) {
                return InteractionResult.PASS;
            }

            if (!world.isClientSide()) {
                world.setBlock(placePos, placed, Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                world.playSound(null, placePos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 0.75F, 0.95F);
            }
            return InteractionResult.sidedSuccess(world.isClientSide());
        });
    }

    private static boolean isInteractiveBlock(Level level, BlockPos pos, BlockState state) {
        if (state.is(ModBlocks.FISH_CUTTING_BOARD)) {
            return true;
        }
        if (level.getBlockEntity(pos) != null) {
            return true;
        }
        Block block = state.getBlock();
        return block instanceof CraftingTableBlock
                || block instanceof AnvilBlock
                || block instanceof DoorBlock
                || block instanceof TrapDoorBlock
                || block instanceof FenceGateBlock
                || block instanceof ButtonBlock
                || block instanceof LeverBlock
                || block instanceof NoteBlock
                || block instanceof BellBlock
                || block instanceof CakeBlock
                || block instanceof JapaneseFeastBlock
                || block instanceof PyramidStackBlock
                || block instanceof BedBlock
                || block instanceof EnchantmentTableBlock
                || block instanceof GrindstoneBlock
                || block instanceof LoomBlock
                || block instanceof CartographyTableBlock
                || block instanceof SmithingTableBlock
                || block instanceof StonecutterBlock
                || block instanceof ComposterBlock
                || block instanceof CauldronBlock
                || block instanceof FlowerPotBlock
                || block instanceof RespawnAnchorBlock
                || block instanceof CandleBlock;
    }
}
