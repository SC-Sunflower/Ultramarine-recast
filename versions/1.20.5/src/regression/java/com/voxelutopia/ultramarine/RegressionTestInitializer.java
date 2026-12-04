package com.voxelutopia.ultramarine;

import com.voxelutopia.ultramarine.data.recipe.RecipeRegressionChecks;
import com.voxelutopia.ultramarine.data.storage.StorageRegressionChecks;
import com.voxelutopia.ultramarine.world.block.entity.ContainerPersistenceRegressionChecks;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class RegressionTestInitializer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        try {
            int checks = 0;
            RecipeRegressionChecks.run();
            checks += ContainerPersistenceRegressionChecks.run();
            checks += StorageRegressionChecks.run();
            Assertions.require(checks > 0, "no production regression checks were executed");
            java.nio.file.Files.writeString(java.nio.file.Path.of("regression-success.txt"), "passed\n");
        } catch (Throwable failure) {
            throw new IllegalStateException("Production regression checks failed", failure);
        }
        ServerLifecycleEvents.SERVER_STARTED.register(server -> server.execute(() -> server.halt(false)));
    }
}
