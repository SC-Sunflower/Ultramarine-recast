package com.voxelutopia.ultramarine;

import com.voxelutopia.ultramarine.client.screen.ScreenCallbackRegressionChecks;
import com.voxelutopia.ultramarine.data.registry.ItemNameRegressionChecks;
import com.voxelutopia.ultramarine.data.registry.PoiTypeMappingRegressionChecks;
import com.voxelutopia.ultramarine.data.storage.StorageRegressionChecks;
import com.voxelutopia.ultramarine.world.block.DecorationRegressionChecks;
import com.voxelutopia.ultramarine.world.block.ContainerRemovalCallbackRegressionChecks;
import com.voxelutopia.ultramarine.world.block.ExtendedBlockHitRegressionChecks;
import com.voxelutopia.ultramarine.world.block.ExtendedPlacementRegressionChecks;
import com.voxelutopia.ultramarine.world.block.RailingRegressionChecks;
import com.voxelutopia.ultramarine.world.block.entity.BottleGourdRegressionChecks;
import com.voxelutopia.ultramarine.world.block.entity.CenserRegressionChecks;
import com.voxelutopia.ultramarine.world.block.entity.ContainerPersistenceRegressionChecks;
import com.voxelutopia.ultramarine.world.block.menu.MenuRegressionChecks;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingMenuSessionRegressionChecks;
import com.voxelutopia.ultramarine.world.item.HandDurabilityRegressionChecks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;

public final class RegressionTestInitializer implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            try {
                int checks = RailingRegressionChecks.run();
                checks += ItemNameRegressionChecks.run();
                checks += ScreenCallbackRegressionChecks.run();
                checks += ContainerRemovalCallbackRegressionChecks.run();
                checks += HandDurabilityRegressionChecks.run();
                checks += MenuRegressionChecks.run();
                checks += com.voxelutopia.ultramarine.world.block.menu.ChiselTableRegressionChecks.run();
                checks += WoodworkingMenuSessionRegressionChecks.run();
                checks += DecorationRegressionChecks.run();
                checks += ExtendedBlockHitRegressionChecks.run();
                checks += ExtendedPlacementRegressionChecks.run();
                checks += BottleGourdRegressionChecks.run();
                checks += PoiTypeMappingRegressionChecks.run();
                checks += CenserRegressionChecks.run();
                checks += StorageRegressionChecks.run();
                checks += ContainerPersistenceRegressionChecks.run();
            Assertions.require(checks > 0, "no production regression checks were executed");
            System.out.println("Passed " + checks + " production regression checks.");
                java.nio.file.Files.writeString(java.nio.file.Path.of("regression-success.txt"), "passed\n");
            } catch (Throwable failure) {
                throw new IllegalStateException("Production regression checks failed", failure);
            } finally {
                Minecraft.getInstance().stop();
            }
        });
    }
}
