package com.voxelutopia.ultramarine.world.block;

import com.google.common.collect.ImmutableMap;
import com.voxelutopia.ultramarine.world.block.state.ModBlockStateProperties;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public interface SnowRoofRidge {
    IntegerProperty SNOW_LAYERS = ModBlockStateProperties.SNOW_LAYERS;
    ImmutableMap<Integer, Integer> SNOW_STAGES = ImmutableMap.ofEntries(
            Map.entry(0, 0),
            Map.entry(1, 0),
            Map.entry(2, 1),
            Map.entry(3, 1),
            Map.entry(4, 1),
            Map.entry(5, 2),
            Map.entry(6, 2),
            Map.entry(7, 2),
            Map.entry(8, 3),
            Map.entry(9, 3),
            Map.entry(10, 3),
            Map.entry(11, 4),
            Map.entry(12, 4),
            Map.entry(13, 4),
            Map.entry(14, 5),
            Map.entry(15, 5)
    );
    int MAX_SNOW_STAGES = 5;

    static boolean canAddSnow(BlockState state) {
        return state.getValue(SNOW_LAYERS) < 15;
    }

    static boolean canRemoveSnow(BlockState state) {
        return state.getValue(SNOW_LAYERS) > 0;
    }

    static BlockState consumeOneSnowLayer(BlockState snowState) {
        int remainingLayers = snowState.getValue(SnowLayerBlock.LAYERS) - 1;
        return remainingLayers == 0
            ? Blocks.AIR.defaultBlockState()
            : snowState.setValue(SnowLayerBlock.LAYERS, remainingLayers);
    }

    default void handleSnow(BlockState pState, Level pLevel, BlockPos pPos) {
        if (!pLevel.isClientSide()) {
            int snow = (Integer)pState.getValue(SNOW_LAYERS);
            BlockState newState = (BlockState)pState.setValue(SNOW_LAYERS, Math.min(15, ++snow));
            pLevel.setBlockAndUpdate(pPos, newState);
        }
    }

    default void handleSnow(BlockState pState, LevelAccessor pLevel, BlockPos pPos) {
        if (!pLevel.isClientSide()) {
            int snow = (Integer)pState.getValue(SNOW_LAYERS);
            BlockState newState = (BlockState)pState.setValue(SNOW_LAYERS, Math.min(15, ++snow));
            pLevel.setBlock(pPos, newState, 3);
        }
    }

    default void onNeighborChanged(BlockState ridgeState, Level level, BlockPos ridgePos, BlockPos changedPos) {
        if (level.isClientSide() || !changedPos.equals(ridgePos.above()) || !canAddSnow(ridgeState)) {
            return;
        }
        BlockState snowState = level.getBlockState(changedPos);
        if (!snowState.is(Blocks.SNOW)) {
            return;
        }
        this.handleSnow(ridgeState, level, ridgePos);
        level.setBlock(changedPos, consumeOneSnowLayer(snowState), Block.UPDATE_CLIENTS);
    }

    default void removeSnow(BlockState pState, Level pLevel, BlockPos pPos) {
        if (!pLevel.isClientSide()) {
            int snow = (Integer)pState.getValue(SNOW_LAYERS);
            BlockState newState = (BlockState)pState.setValue(SNOW_LAYERS, Math.max(0, --snow));
            pLevel.setBlockAndUpdate(pPos, newState);
        }
    }

    default ItemInteractionResult useItemOn(ItemStack item, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (item.is(Items.SNOWBALL)) {
            if (!canAddSnow(pState)) {
                return ItemInteractionResult.sidedSuccess(pLevel.isClientSide());
            }
            if (pLevel.isClientSide()) {
                return ItemInteractionResult.SUCCESS;
            }
            this.handleSnow(pState, pLevel, pPos);
            if (!pPlayer.isCreative()) {
                item.shrink(1);
            }

            return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
        } else if (item.getItem() instanceof ShovelItem) {
            if (!canRemoveSnow(pState)) {
                return ItemInteractionResult.sidedSuccess(pLevel.isClientSide());
            }
            if (pLevel.isClientSide()) {
                return ItemInteractionResult.SUCCESS;
            }
            this.removeSnow(pState, pLevel, pPos);
            if (!pPlayer.isCreative()) {
                item.hurtAndBreak(1, pPlayer, pPlayer.getSlotForHand(pHand));
            }

            return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
        } else {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
    }

    DyeColor getColor();

    SnowRoofRidge.RoofRidgeType getType();

    enum RoofRidgeType implements StringRepresentable {
        UPPER("roof_ridge_upper"),
        LOWER("roof_ridge_lower"),
        CONNECTION("roof_ridge_connection"),
        MAIN_CONNECTION("main_roof_ridge_connection");

        String name;

        RoofRidgeType(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}
