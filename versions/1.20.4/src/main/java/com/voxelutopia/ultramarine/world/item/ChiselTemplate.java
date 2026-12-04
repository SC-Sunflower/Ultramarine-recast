package com.voxelutopia.ultramarine.world.item;

import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;

public class ChiselTemplate extends Item {

    public ChiselTemplate() {
        super(new Item.Properties());
    }

    @Override
    public boolean hasCraftingRemainingItem() {
        return true;
    }

    @Override
    public @NotNull Item getCraftingRemainingItem() {
        return this;
    }
}
