package com.voxelutopia.ultramarine.world.item;

import com.voxelutopia.ultramarine.data.registry.ItemRegistry;

public final class ItemComponentRegressionChecks {
    private ItemComponentRegressionChecks() {
    }

    public static int run() {
        int checked = 0;
        for (var entry : ItemRegistry.ITEMS.getEntries()) {
            if (!entry.get().builtInRegistryHolder().areComponentsBound()) {
                throw new AssertionError("Default components are not bound for " + entry.getId());
            }
            checked++;
        }
        if (checked == 0) throw new AssertionError("No registered mod items were checked");
        return checked;
    }
}
