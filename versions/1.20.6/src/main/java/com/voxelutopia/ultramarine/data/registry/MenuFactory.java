package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

interface MenuFactory<T extends AbstractContainerMenu> extends MenuType.MenuSupplier<T> {
    T create(int containerId, Inventory inventory, FriendlyByteBuf data);

    @Override
    default T create(int containerId, Inventory inventory) {
        return create(containerId, inventory, null);
    }
}
