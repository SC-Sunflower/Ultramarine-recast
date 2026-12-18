package com.voxelutopia.ultramarine;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;

public final class RegressionBootstrap {
    private RegressionBootstrap() {
    }

    public static void bindDefaultComponents() {
        var lookup = VanillaRegistries.createLookup();
        for (var pending : BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(lookup)) {
            pending.forEach((holder, components) -> {
                if (!holder.areComponentsBound()) holder.bindComponents(components);
            });
        }
    }
}
