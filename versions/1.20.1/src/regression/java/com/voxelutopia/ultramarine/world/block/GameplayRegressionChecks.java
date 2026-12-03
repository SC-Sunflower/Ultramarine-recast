package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class GameplayRegressionChecks {
    private GameplayRegressionChecks() {
    }

    public static int run() {
        int checks = 0;
        checks += checkPlacementOffsets();
        checks += checkSnowTransfersOneLayer();
        checks += checkBottleGourdPathfinding();
        checks += checkConsumableActionsAreServerOnly();
        checks += checkCenserUsesBothParticleIntervals();
        return checks;
    }

    private static int checkPlacementOffsets() {
        BlockPos target = new BlockPos(4, 10, -3);
        require(DecorativeBlock.placementOffset(target, Direction.UP).equals(target.above()),
                "upward block placement offsets move to the block above the target");
        require(DecorativeBlock.placementOffset(target, Direction.DOWN).equals(target.below()),
                "downward block placement offsets move to the block below the target");
        require(DecorativeBlock.placementOffset(target, null).equals(target),
                "blocks without a placement offset keep the original target position");
        return 3;
    }

    private static int checkSnowTransfersOneLayer() {
        BlockState fourLayers = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 4);
        BlockState remainder = SnowRoofRidge.consumeOneSnowLayer(fourLayers);
        require(remainder.getValue(SnowLayerBlock.LAYERS) == 3, "roof ridge consumes one snow layer");

        BlockState lastLayerRemainder = SnowRoofRidge.consumeOneSnowLayer(
                Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 1));
        require(lastLayerRemainder.isAir(), "last snow layer is removed after transfer");
        return 2;
    }

    private static int checkBottleGourdPathfinding() {
        int pathChecks = 0;
        for (var gourdState : BlockRegistry.BOTTLE_GOURD.get().getStateDefinition().getPossibleStates()) {
            for (var pathType : PathComputationType.values()) {
                require(!gourdState.isPathfindable(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, pathType), "gourd collision must be avoided by pathfinding");
                pathChecks++;
            }
        }
        return pathChecks;
    }

    private static int checkConsumableActionsAreServerOnly() {
        require(!ConsumableDecorativeBlock.shouldRunConsumeActions(true),
                "consumable decorative blocks skip client-side side effects");
        require(ConsumableDecorativeBlock.shouldRunConsumeActions(false),
                "consumable decorative blocks run server-side effects");
        return 2;
    }

    private static int checkCenserUsesBothParticleIntervals() {
        RandomSource random = RandomSource.create(0L);
        boolean sawTwoTicks = false;
        boolean sawThreeTicks = false;
        for (int i = 0; i < 64; i++) {
            int interval = Censer.particleInterval(random);
            require(interval == 2 || interval == 3, "censer particle interval stays in its intended range");
            sawTwoTicks |= interval == 2;
            sawThreeTicks |= interval == 3;
        }
        require(sawTwoTicks && sawThreeTicks, "censer particle interval varies between both tick values");
        return 66;
    }

}
