package com.voxelutopia.ultramarine.data.registry;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Blocks;

public final class TeahouseFlagGameplayTests implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
    public void allFlagStatesAreTradeSites(GameTestHelper helper) {
        for (var state : BlockRegistry.TEAHOUSE_FLAG.get().getStateDefinition().getPossibleStates()) {
            var poi = PoiTypes.forState(state);
            helper.assertTrue(poi.isPresent(), "Missing trade POI for " + state);
            helper.assertTrue(poi.orElseThrow().is(PoiTypeRegistry.TRADE_POI),
                    "Flag state must resolve to the travelling merchant's POI");
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void placedAndPreviouslyUnindexedFlagsAreFound(GameTestHelper helper) {
        var level = helper.getLevel();
        var pois = level.getPoiManager();
        var target = helper.absolutePos(new BlockPos(3, 2, 3));
        var chunk = level.getChunkAt(target);
        helper.setBlock(3, 2, 3, BlockRegistry.TEAHOUSE_FLAG.get());
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                pois.find(poi -> poi.is(PoiTypeRegistry.TRADE_POI), target::equals,
                        target, 32, PoiManager.Occupancy.ANY).isPresent(), "Merchant can find a placed flag"))
            .thenExecute(() -> {
                pois.remove(target);
                ServerChunkEvents.CHUNK_LOAD.invoker().onChunkLoad(level, chunk);
                helper.assertTrue(pois.exists(target, poi -> poi.is(PoiTypeRegistry.TRADE_POI)),
                        "Loading an old section restores its unindexed flag");
                helper.setBlock(3, 2, 3, Blocks.AIR);
            }).thenWaitUntil(() -> helper.assertTrue(pois.getType(target).isEmpty(),
                    "Removing the flag also removes its POI")).thenSucceed();
    }
}
