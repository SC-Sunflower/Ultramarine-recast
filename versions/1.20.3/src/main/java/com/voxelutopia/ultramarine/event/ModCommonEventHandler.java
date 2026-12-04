package com.voxelutopia.ultramarine.event;

import com.voxelutopia.ultramarine.data.registry.EntityTypeRegistry;
import com.voxelutopia.ultramarine.world.entity.TravellingMerchant;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public final class ModCommonEventHandler {
    private ModCommonEventHandler() {
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(
                EntityTypeRegistry.TRAVELLING_MERCHANT.get(),
                TravellingMerchant.setCustomAttributes()
        );
    }
}
