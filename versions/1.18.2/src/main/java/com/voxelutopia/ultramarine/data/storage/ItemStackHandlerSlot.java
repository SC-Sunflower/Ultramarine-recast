package com.voxelutopia.ultramarine.data.storage;

import static com.voxelutopia.ultramarine.data.storage.SlottedStackStorage.copyWithCount;

import java.util.Objects;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;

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
        Objects.requireNonNull(value, "stack");
        if (value.isEmpty()) return ItemStack.EMPTY;
        int maximum = Math.min(handler.getSlotLimit(index), value.getMaxStackSize());
        return value.getCount() > maximum ? copyWithCount(value, maximum) : value;
    }

    public ItemStack getStack() { return this.stack; }
    public int getIndex() { return this.index; }

    public void setStack(ItemStack stack) {
        ItemStack old = this.stack;
        this.stack = normalize(stack);
        if (!ItemStack.matches(old, this.stack)) this.handler.onStackChanged(this);
    }

    @Override public boolean isResourceBlank() { return this.stack.isEmpty(); }
    @Override public ItemVariant getResource() { return ItemVariant.of(this.stack); }
    @Override public long getAmount() { return this.stack.getCount(); }
    @Override public long getCapacity() {
        return this.stack.isEmpty()
                ? this.handler.getSlotLimit(this.index)
                : this.handler.getStackLimit(this.index, ItemVariant.of(this.stack));
    }
    @Override protected ItemStack createSnapshot() { return this.stack.copy(); }
    @Override protected void readSnapshot(ItemStack snapshot) { this.stack = snapshot; }
    @Override protected void onFinalCommit() { this.handler.onStackChanged(this); }

    @Override
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        Objects.requireNonNull(transaction, "transaction");
        if (maxAmount < 0) throw new IllegalArgumentException("maxAmount must be nonnegative");
        if (resource.isBlank() || maxAmount == 0 || !this.handler.isItemValid(this.index, resource, (int)Math.min(maxAmount, Integer.MAX_VALUE))) return 0;
        if (!this.stack.isEmpty() && !ItemVariant.of(this.stack).equals(resource)) return 0;
        long available = Math.min(this.handler.getSlotLimit(this.index), resource.toStack(1).getMaxStackSize()) - this.stack.getCount();
        long inserted = Math.min(maxAmount, available);
        if (inserted <= 0) return 0;
        this.updateSnapshots(transaction);
        this.stack = resource.toStack(this.stack.getCount() + (int)inserted);
        return inserted;
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        Objects.requireNonNull(transaction, "transaction");
        if (maxAmount < 0) throw new IllegalArgumentException("maxAmount must be nonnegative");
        if (resource.isBlank() || maxAmount == 0 || this.stack.isEmpty() || !ItemVariant.of(this.stack).equals(resource)) return 0;
        long extracted = Math.min(maxAmount, this.stack.getCount());
        this.updateSnapshots(transaction);
        this.stack = copyWithCount(this.stack, this.stack.getCount() - (int)extracted);
        return extracted;
    }
}
