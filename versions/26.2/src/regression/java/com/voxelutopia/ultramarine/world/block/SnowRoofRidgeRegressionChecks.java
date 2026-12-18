package com.voxelutopia.ultramarine.world.block;

import com.mojang.authlib.GameProfile;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class SnowRoofRidgeRegressionChecks {
    private SnowRoofRidgeRegressionChecks() {
    }

    public static int run() {
        int checks = 0;
        BlockPos pos = BlockPos.ZERO;
        BlockHitResult hit = new BlockHitResult(Vec3.ZERO, Direction.UP, pos, false);

        for (var ridge : List.of(BlockRegistry.YELLOW_ROOF_RIDGE_UPPER.get(),
                BlockRegistry.BLACK_ROOF_RIDGE_CONNECTION.get(), BlockRegistry.YELLOW_MAIN_ROOF_RIDGE_CONNECTION.get())) {
            TestLevel level = TestLevel.create(false);
            BlockState almostFull = ridge.defaultBlockState().setValue(SnowRoofRidge.SNOW_LAYERS, 14);
            level.states.put(pos, almostFull);
            ItemStack snowballs = new ItemStack(Items.SNOWBALL, 2);
            TestPlayer player = TestPlayer.create(snowballs);
            require(almostFull.useItemOn(snowballs, level, player, InteractionHand.OFF_HAND, hit).consumesAction(),
                    "using a snowball on a roof ridge must prevent a snowball throw");
            BlockState full = level.getBlockState(pos);
            require(full == almostFull.setValue(SnowRoofRidge.SNOW_LAYERS, 15), "a snowball adds one layer to the hit ridge");
            require(snowballs.getCount() == 1, "adding one layer consumes one snowball");

            require(full.useItemOn(snowballs, level, player, InteractionHand.OFF_HAND, hit).consumesAction(),
                    "a full roof ridge still handles the snowball interaction");
            require(snowballs.getCount() == 1, "a snowball is not consumed when a roof ridge is full");
            require(level.getBlockState(pos) == full, "a full roof ridge stays at its layer limit");

            TestLevel client = TestLevel.create(true);
            client.states.put(pos, almostFull);
            require(almostFull.useItemOn(snowballs, client, player, InteractionHand.MAIN_HAND, hit).consumesAction(),
                    "the client recognizes snowball use on the ridge");
            require(client.getBlockState(pos) == almostFull && snowballs.getCount() == 1,
                    "only the server updates the ridge and consumes the snowball");
            checks += 8;
        }

        require(!SnowRoofRidge.canRemoveSnow(0), "a shovel cannot remove snow from an empty roof ridge");
        require(SnowRoofRidge.canRemoveSnow(1), "a shovel can remove snow while layers remain");
        return checks + 2;
    }

    private static final class TestPlayer extends Player {
        private ItemStack heldItem;

        private TestPlayer() {
            super(null, new GameProfile(java.util.UUID.randomUUID(), "snow-test"));
        }

        static TestPlayer create(ItemStack stack) {
            try {
                var field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                field.setAccessible(true);
                TestPlayer player = (TestPlayer) ((sun.misc.Unsafe) field.get(null)).allocateInstance(TestPlayer.class);
                player.heldItem = stack;
                return player;
            } catch (ReflectiveOperationException failure) {
                throw new AssertionError(failure);
            }
        }

        @Override public ItemStack getItemInHand(InteractionHand hand) { return this.heldItem; }
        @Override public boolean isCreative() { return false; }
        @Override public GameType gameMode() { return GameType.SURVIVAL; }
    }

    private static final class TestLevel extends ServerLevel {
        private Map<BlockPos, BlockState> states;
        private boolean clientSide;

        private TestLevel() {
            super(null, null, null, null, null, null, false, 0L, List.of(), false);
            throw new AssertionError("Use the isolated block-state fixture");
        }

        static TestLevel create(boolean clientSide) {
            try {
                var field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                field.setAccessible(true);
                TestLevel level = (TestLevel) ((sun.misc.Unsafe) field.get(null)).allocateInstance(TestLevel.class);
                level.states = new HashMap<>();
                level.clientSide = clientSide;
                return level;
            } catch (ReflectiveOperationException failure) {
                throw new AssertionError(failure);
            }
        }

        @Override public boolean isClientSide() { return this.clientSide; }
        @Override public BlockState getBlockState(BlockPos pos) { return this.states.getOrDefault(pos, Blocks.AIR.defaultBlockState()); }
        @Override public FluidState getFluidState(BlockPos pos) { return getBlockState(pos).getFluidState(); }
        @Override public boolean setBlock(BlockPos pos, BlockState state, int flags, int recursionLeft) {
            this.states.put(pos, state);
            return true;
        }
    }

}
