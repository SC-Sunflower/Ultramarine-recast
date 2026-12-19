package com.voxelutopia.ultramarine;

import com.voxelutopia.ultramarine.client.screen.ScreenCallbackRegressionChecks;
import com.voxelutopia.ultramarine.data.registry.VillagerTradeSetRegressionChecks;
import com.voxelutopia.ultramarine.world.block.DecorationRegressionChecks;
import com.voxelutopia.ultramarine.world.block.entity.BottleGourdRegressionChecks;
import com.voxelutopia.ultramarine.world.block.entity.CenserRegressionChecks;
import com.voxelutopia.ultramarine.world.block.entity.ContainerPersistenceRegressionChecks;
import com.voxelutopia.ultramarine.world.block.entity.KilnFuelRegressionChecks;
import com.voxelutopia.ultramarine.world.block.ExtendedBlockHitRegressionChecks;
import com.voxelutopia.ultramarine.world.block.ExtendedPlacementRegressionChecks;
import com.voxelutopia.ultramarine.world.block.menu.MenuRegressionChecks;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingMenuSessionRegressionChecks;
import com.voxelutopia.ultramarine.world.block.RailingRegressionChecks;
import com.voxelutopia.ultramarine.world.block.SnowRoofRidgeRegressionChecks;
import com.voxelutopia.ultramarine.world.item.ItemComponentRegressionChecks;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class RegressionTestInitializer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        if (System.getProperty("fabric-api.gametest") != null) {
            return;
        }
        try {
            int checks = ItemComponentRegressionChecks.run();
            checks += KilnFuelRegressionChecks.run();
            checks += RailingRegressionChecks.runWithoutTagLookups();
            checks += ScreenCallbackRegressionChecks.run();
            checks += MenuRegressionChecks.run();
            checks += com.voxelutopia.ultramarine.world.block.menu.ChiselTableRegressionChecks.run();
            checks += WoodworkingMenuSessionRegressionChecks.run();
            checks += com.voxelutopia.ultramarine.world.block.SeatInteractionRegressionChecks.run();
            checks += DecorationRegressionChecks.run();
            checks += ExtendedBlockHitRegressionChecks.run();
            checks += ExtendedPlacementRegressionChecks.run();
            checks += SnowRoofRidgeRegressionChecks.run();
            checks += BottleGourdRegressionChecks.run();
            checks += VillagerTradeSetRegressionChecks.run();
            checks += CenserRegressionChecks.run();
            checks += ContainerPersistenceRegressionChecks.run();
            Assertions.require(checks > 0, "no production regression checks were executed");
            System.out.println("Passed " + checks + " production regression checks.");
            java.nio.file.Files.writeString(java.nio.file.Path.of("regression-success.txt"), "passed\n");
        } catch (Throwable failure) {
            throw new IllegalStateException("Production regression checks failed", failure);
        }
        ServerLifecycleEvents.SERVER_STARTED.register(server -> server.execute(() -> server.halt(false)));
    }
}
