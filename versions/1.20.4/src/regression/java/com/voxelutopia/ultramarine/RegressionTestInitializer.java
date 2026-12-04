package com.voxelutopia.ultramarine;

import com.voxelutopia.ultramarine.data.recipe.RecipeRegressionChecks;
import com.voxelutopia.ultramarine.data.storage.ItemStackHandlerRegressionChecks;
import com.voxelutopia.ultramarine.event.ChiselTableEventRegressionChecks;
import com.voxelutopia.ultramarine.world.block.entity.ContainerPersistenceRegressionChecks;
import com.voxelutopia.ultramarine.world.block.entity.BrickKilnStorageRegressionChecks;
import com.voxelutopia.ultramarine.world.block.BlockCodecRegressionChecks;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class RegressionTestInitializer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        try {
            int checks = 0;
            checks += BrickKilnStorageRegressionChecks.run();
            RecipeRegressionChecks.run();
            checks += ItemStackHandlerRegressionChecks.run();
            checks += ChiselTableEventRegressionChecks.run();
            checks += ContainerPersistenceRegressionChecks.run();
            checks += BlockCodecRegressionChecks.run();
            Assertions.require(checks > 0, "no production regression checks were executed");
            java.nio.file.Files.writeString(java.nio.file.Path.of("regression-success.txt"), "passed\n");
        } catch (Throwable failure) {
            throw new IllegalStateException("Production regression checks failed", failure);
        }
        ServerLifecycleEvents.SERVER_STARTED.register(server -> server.execute(() -> server.halt(false)));
    }
}
