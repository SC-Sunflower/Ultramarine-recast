package com.voxelutopia.ultramarine.data.storage;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ItemStackHandler implements SlottedStackStorage {
    private final List<ItemStackHandlerSlot> slots;
    private final List<SingleSlotStorage<ItemVariant>> slotViews;

    public ItemStackHandler(int size) {
        this(createStacks(size));
    }

    public ItemStackHandler(ItemStack[] stacks) {
        validateSize(stacks.length);
        this.slots = new ArrayList<>(stacks.length);
        for (int i = 0; i < stacks.length; i++) {
            this.slots.add(new ItemStackHandlerSlot(this, i, stacks[i]));
        }
        this.slotViews = new ArrayList<>(this.slots);
    }

    @Override
    public int getSlotCount() {
        return this.slots.size();
    }

    @Override
    public ItemStackHandlerSlot getSlot(int slot) {
        return this.slots.get(slot);
    }

    @Override
    public List<SingleSlotStorage<ItemVariant>> getSlots() {
        return this.slotViews;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.slots.get(slot).getStack();
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        this.slots.get(slot).setStack(stack);
    }

    public ItemVariant getVariantInSlot(int slot) {
        return ItemVariant.of(this.getStackInSlot(slot));
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }

    public int getStackLimit(int slot, ItemVariant resource) {
        return Math.min(this.getSlotLimit(slot), (int) resource.toStack(1).getMaxStackSize());
    }

    @Override
    public boolean isItemValid(int slot, ItemVariant resource, int count) {
        return true;
    }

    protected void onContentsChanged(int slot) {
    }

    void onStackChanged(ItemStackHandlerSlot slot) {
        this.onContentsChanged(slot.getIndex());
    }

    protected void onLoad() {
    }

    public boolean empty() {
        for (ItemStackHandlerSlot slot : this.slots) {
            if (!slot.getStack().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public void setSize(int size) {
        validateSize(size);
        this.slots.clear();
        for (int i = 0; i < size; i++) {
            this.slots.add(new ItemStackHandlerSlot(this, i, ItemStack.EMPTY));
        }
        this.slotViews.clear();
        this.slotViews.addAll(this.slots);
    }

    @Override
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        long inserted = 0;
        for (ItemStackHandlerSlot slot : this.slots) {
            inserted += slot.insert(resource, maxAmount - inserted, transaction);
            if (inserted >= maxAmount) {
                break;
            }
        }
        return inserted;
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        long extracted = 0;
        for (ItemStackHandlerSlot slot : this.slots) {
            extracted += slot.extract(resource, maxAmount - extracted, transaction);
            if (extracted >= maxAmount) {
                break;
            }
        }
        return extracted;
    }

    public void saveTo(ValueOutput output) {
        output.putInt("Size", this.slots.size());
        var items = output.list("Items", ItemStackWithSlot.CODEC);
        for (ItemStackHandlerSlot slot : this.slots) {
            if (!slot.getStack().isEmpty()) items.add(new ItemStackWithSlot(slot.getIndex(), slot.getStack()));
        }
    }

    public void loadFrom(ValueInput input) {

        for (ItemStackHandlerSlot slot : this.slots) slot.setStack(ItemStack.EMPTY);
        for (ItemStackWithSlot item : input.listOrEmpty("Items", ItemStackWithSlot.CODEC)) {
            if (item.isValidInContainer(this.slots.size())) this.slots.get(item.slot()).setStack(item.stack());
        }
        this.onLoad();
    }

    private static void validateSize(int size) {
        if (size < 0 || size > 256) throw new IllegalArgumentException("Inventory size must be between 0 and 256 slots");
    }

    private static ItemStack[] createStacks(int size) {
        validateSize(size);
        ItemStack[] stacks = new ItemStack[size];
        for (int i = 0; i < size; i++) {
            stacks[i] = ItemStack.EMPTY;
        }
        return stacks;
    }
}
