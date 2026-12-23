package com.sakanadelight.block;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * Farmer's Delight-style placeable multi-serving Japanese Feast Block (4 servings down to 0 leftovers).
 * Right-clicking with a Bowl serves a full bowl dish item; right-clicking with an empty hand eats a
 * serving directly from the table, visibly reducing the block at every stage!
 */
public class JapaneseFeastBlock extends Block {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final int MAX_SERVINGS = 4;
    public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, MAX_SERVINGS);

    private static final ResourceLocation FD_NOURISHMENT_ID = new ResourceLocation("farmersdelight", "nourishment");
    private static final ResourceLocation FD_COMFORT_ID = new ResourceLocation("farmersdelight", "comfort");

    private final Supplier<Item> servingItem;
    private final VoxelShape fullShape;
    private final VoxelShape emptyShape;
    private final int nourishmentTicks;
    private final int comfortTicks;
    private final boolean liquidSoup;

    public JapaneseFeastBlock(
            Properties properties,
            Supplier<Item> servingItem,
            VoxelShape fullShape,
            VoxelShape emptyShape,
            int nourishmentTicks,
            boolean liquidSoup
    ) {
        this(properties, servingItem, fullShape, emptyShape, nourishmentTicks, 0, liquidSoup);
    }

    public JapaneseFeastBlock(
            Properties properties,
            Supplier<Item> servingItem,
            VoxelShape fullShape,
            VoxelShape emptyShape,
            int nourishmentTicks,
            int comfortTicks,
            boolean liquidSoup
    ) {
        super(properties);
        this.servingItem = servingItem;
        this.fullShape = fullShape;
        this.emptyShape = emptyShape;
        this.nourishmentTicks = nourishmentTicks;
        this.comfortTicks = comfortTicks;
        this.liquidSoup = liquidSoup;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(SERVINGS, MAX_SERVINGS));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(SERVINGS) == 0 ? emptyShape : fullShape;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int servings = state.getValue(SERVINGS);
        ItemStack held = player.getItemInHand(hand);

        // At 0 servings (leftovers), right-clicking clears the empty vessel cleanly!
        if (servings == 0) {
            if (!level.isClientSide()) {
                level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.7F, 1.1F);
                level.destroyBlock(pos, true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        // Option A: Right-click with a Bowl -> serve a full bowl dish item into inventory!
        if (held.is(Items.BOWL)) {
            if (!level.isClientSide()) {
                ItemStack dish = new ItemStack(servingItem.get());
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                if (!player.getInventory().add(dish)) {
                    player.drop(dish, false);
                }
                level.setBlock(pos, state.setValue(SERVINGS, servings - 1), Block.UPDATE_ALL);
                SoundEvent sound = liquidSoup ? SoundEvents.BUCKET_FILL : SoundEvents.ARMOR_EQUIP_GENERIC;
                level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.75F, 1.15F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        // Option B: Right-click with empty hand -> eat a serving straight from the feast block!
        if (held.isEmpty()) {
            if (!level.isClientSide()) {
                Item dishItem = servingItem.get();
                FoodProperties food = dishItem.getFoodProperties();
                if (food != null) {
                    player.getFoodData().eat(food.getNutrition(), food.getSaturationModifier());
                    for (Pair<MobEffectInstance, Float> eff : food.getEffects()) {
                        if (eff.getFirst() != null && level.getRandom().nextFloat() < eff.getSecond()) {
                            player.addEffect(new MobEffectInstance(eff.getFirst()));
                        }
                    }
                }
                if (nourishmentTicks > 0) {
                    MobEffect nourishment = BuiltInRegistries.MOB_EFFECT.get(FD_NOURISHMENT_ID);
                    if (nourishment != null) {
                        player.addEffect(new MobEffectInstance(nourishment, nourishmentTicks, 0));
                    }
                }
                if (comfortTicks > 0) {
                    MobEffect comfort = BuiltInRegistries.MOB_EFFECT.get(FD_COMFORT_ID);
                    if (comfort != null) {
                        player.addEffect(new MobEffectInstance(comfort, comfortTicks, 0));
                    }
                }
                level.setBlock(pos, state.setValue(SERVINGS, servings - 1), Block.UPDATE_ALL);
                SoundEvent sound = liquidSoup ? SoundEvents.GENERIC_DRINK : SoundEvents.GENERIC_EAT;
                level.playSound(null, pos, sound, SoundSource.PLAYERS, 0.85F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        return InteractionResult.PASS;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(SERVINGS) * 3;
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
        builder.add(FACING, SERVINGS);
    }
}
