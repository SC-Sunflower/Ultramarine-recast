package com.voxelutopia.ultramarine.data.storage;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;

/** A slot whose changes commit atomically, including nested transactions. */
public class ItemStackHandlerSlot extends SnapshotParticipant<ItemStack> implements SingleSlotStorage<ItemVariant> {
    private final ItemStackHandler handler;
    private final int index;
    private ItemStack stack;

    ItemStackHandlerSlot(ItemStackHandler handler, int index, ItemStack stack) {
        this.handler = handler;
        this.index = index;
        this.stack = normalize(stack);
    }

    private ItemStack normalize(ItemStack value) {
        java.util.Objects.requireNonNull(value, "stack");
        if (value.isEmpty()) { return ItemStack.EMPTY; }
        int maximum = Math.max(0, Math.min(this.handler.getSlotLimit(this.index), value.getMaxStackSize()));
        return value.getCount() > maximum ? value.copyWithCount(maximum) : value;
    }

    public ItemStack getStack() { return this.stack; }
    public int getIndex() { return this.index; }

    public void setStack(ItemStack stack) {
        this.stack = normalize(stack);
        // Menu merging can mutate a live stack before writing it back.
        this.handler.onStackChanged(this);
    }

    @Override
    protected ItemStack createSnapshot() { return this.stack.copy(); }

    @Override
    protected void readSnapshot(ItemStack snapshot) { this.stack = snapshot; }

    @Override
    protected void onFinalCommit() { this.handler.onStackChanged(this); }

    @Override
    public boolean isResourceBlank() { return this.stack.isEmpty(); }
    @Override
    public ItemVariant getResource() { return ItemVariant.of(this.stack); }
    @Override
    public long getAmount() { return this.stack.getCount(); }
    @Override
    public long getCapacity() {
        return Math.min(this.handler.getSlotLimit(this.index), this.stack.isEmpty() ? 64 : this.stack.getMaxStackSize());
    }

    @Override
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        if (maxAmount == 0 || !this.handler.isItemValid(this.index, resource, (int)Math.min(Integer.MAX_VALUE, maxAmount))) {
            return 0;
        }
        if (!this.stack.isEmpty() && !ItemVariant.of(this.stack).equals(resource)) { return 0; }
        long limit = this.handler.getStackLimit(this.index, resource);
        long amount = Math.min(maxAmount, Math.max(0, limit - this.stack.getCount()));
        if (amount == 0) { return 0; }
        if (transaction != null) { this.updateSnapshots(transaction); }
        this.stack = resource.toStack(this.stack.getCount() + (int)amount);
        if (transaction == null) { this.handler.onStackChanged(this); }
        return amount;
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        if (maxAmount == 0 || this.stack.isEmpty() || !ItemVariant.of(this.stack).equals(resource)) { return 0; }
        long amount = Math.min(maxAmount, this.stack.getCount());
        if (transaction != null) { this.updateSnapshots(transaction); }
        this.stack = this.stack.copyWithCount(this.stack.getCount() - (int)amount);
        if (transaction == null) { this.handler.onStackChanged(this); }
        return amount;
    }
}
