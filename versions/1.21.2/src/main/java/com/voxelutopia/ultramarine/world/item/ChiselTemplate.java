package com.voxelutopia.ultramarine.world.item;

import net.minecraft.world.item.Item;
import com.voxelutopia.ultramarine.data.registry.ItemIdContext;
import org.jetbrains.annotations.Nullable;

public class ChiselTemplate extends Item {
    public ChiselTemplate() {
        super(ItemIdContext.properties());
    }

    public boolean hasCraftingRemainingItem() {
        return true;
    }

    @Nullable
    public Item getCraftingRemainingItem() {
        return this;
    }
}
