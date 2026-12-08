package com.voxelutopia.ultramarine.world.item;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import com.voxelutopia.ultramarine.data.registry.ItemIdContext;

public class DyePowder extends Item {

    private final DyeColor color;

    public DyePowder(DyeColor color) {
        super(ItemIdContext.properties());
        this.color = color;
    }

    public DyeColor getColor() {
        return color;
    }
}
