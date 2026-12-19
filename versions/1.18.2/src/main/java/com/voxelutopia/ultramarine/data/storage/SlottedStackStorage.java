package com.voxelutopia.ultramarine.data.storage;

import java.util.Iterator;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.ItemStack;

public interface SlottedStackStorage extends Storage<ItemVariant> {
    int getSlotCount();

    SingleSlotStorage<ItemVariant> getSlot(int slot);

    default List<SingleSlotStorage<ItemVariant>> getSlots() {
        return java.util.stream.IntStream.range(0, getSlotCount()).mapToObj(this::getSlot).toList();
    }

    static ItemStack copyWithCount(ItemStack stack, int count) {
        if (stack.isEmpty() || count <= 0) return ItemStack.EMPTY;
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    ItemStack getStackInSlot(int slot);

    void setStackInSlot(int slot, ItemStack stack);

    int getSlotLimit(int slot);

    default boolean isItemValid(int slot, ItemVariant resource, int count) {
        return true;
    }

    default long insertSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext transaction) {
        return this.getSlot(slot).insert(resource, maxAmount, transaction);
    }

    default long extractSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext transaction) {
        return this.getSlot(slot).extract(resource, maxAmount, transaction);
    }

    @Override
    default Iterator<? extends StorageView<ItemVariant>> iterator(TransactionContext transaction) {
        return this.getSlots().iterator();
    }
}
