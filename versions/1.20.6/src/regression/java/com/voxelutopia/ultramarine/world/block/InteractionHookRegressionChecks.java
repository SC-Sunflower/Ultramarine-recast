package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class InteractionHookRegressionChecks {
    private InteractionHookRegressionChecks() {
    }

    public static int run() {
        int checks = 0;
        Class<?>[] defaultInteractionBlocks = {
                BrickKiln.class, ChiselTableMedium.class, ContainerDecorativeBlock.class,
                ConsumableDecorativeBlock.class, OpeningBlock.class, WoodworkingWorkBench.class
        };
        for (Class<?> blockClass : defaultInteractionBlocks) {
            requireHook(blockClass, "useWithoutItem", InteractionResult.class,
                    BlockState.class, Level.class, BlockPos.class, Player.class, BlockHitResult.class);
            checks++;
        }
        Class<?>[] itemInteractionBlocks = {
                CandleStick.class, Censer.class, HangingLantern.class, RoofTiles.class,
                RoofRidge.class, RoofRidgeConnection.class, RoofMainRidgeConnection.class
        };
        for (Class<?> blockClass : itemInteractionBlocks) {
            requireHook(blockClass, "useItemOn", ItemInteractionResult.class,
                    ItemStack.class, BlockState.class, Level.class, BlockPos.class,
                    Player.class, InteractionHand.class, BlockHitResult.class);
            checks++;
        }
        Block[] itemBlocks = {
                BlockRegistry.RED_CANDLE.get(), BlockRegistry.BRONZE_CENSER.get(),
                BlockRegistry.HANGING_RED_LANTERN_STREETLIGHT.get(),
                BlockRegistry.GRAY_ROOF_TILES.get(), BlockRegistry.BLACK_ROOF_RIDGE_UPPER.get(),
                BlockRegistry.BLACK_ROOF_RIDGE_CONNECTION.get(), BlockRegistry.BLACK_MAIN_ROOF_RIDGE_CONNECTION.get()
        };
        BlockHitResult hit = new BlockHitResult(Vec3.ZERO, Direction.UP, BlockPos.ZERO, false);
        for (Block block : itemBlocks) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemInteractionResult result = block.defaultBlockState().useItemOn(
                        new ItemStack(Items.STICK), null, null, hand, hit);
                if (result != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
                    throw new AssertionError(block.getClass().getSimpleName()
                            + " must leave unrelated held items to normal interaction for " + hand);
                }
                checks++;
            }
        }
        return checks;
    }

    private static void requireHook(Class<?> blockClass, String name, Class<?> returnType, Class<?>... parameters) {
        try {
            Method method = blockClass.getDeclaredMethod(name, parameters);
            if (method.getReturnType() != returnType) {
                throw new AssertionError(blockClass.getSimpleName() + " has an incompatible " + name + " result");
            }
        } catch (NoSuchMethodException missing) {
            throw new AssertionError(blockClass.getSimpleName() + " does not override Minecraft 1.20.5 " + name, missing);
        }
    }
}
