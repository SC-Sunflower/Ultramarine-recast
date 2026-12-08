package com.voxelutopia.ultramarine.data.storage;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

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

    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag nbt = new CompoundTag();
        nbt.putInt("Size", this.slots.size());
        ListTag items = new ListTag();
        for (ItemStackHandlerSlot slot : this.slots) {
            if (!slot.getStack().isEmpty()) {
                Tag encodedStack = ItemStack.CODEC.encodeStart(
                        provider.createSerializationContext(NbtOps.INSTANCE), slot.getStack()).result().orElseThrow();
                CompoundTag tag = (CompoundTag) encodedStack;
                tag.putInt("Slot", slot.getIndex());
                items.add(tag);
            }
        }
        nbt.put("Items", items);
        return nbt;
    }

    public void deserializeNBT(CompoundTag nbt, HolderLookup.Provider provider) {
        ListTag items = nbt.getList("Items").orElseGet(ListTag::new);
        List<ItemStack> loaded = new ArrayList<>(this.slots.size());
        for (int slot = 0; slot < this.slots.size(); slot++) loaded.add(ItemStack.EMPTY);
        boolean[] seen = new boolean[this.slots.size()];
        for (int i = 0; i < items.size(); i++) {
            CompoundTag tag = items.getCompound(i).orElse(null);
            if (tag == null) continue;
            int index = tag.getInt("Slot").orElse(0);
            if (index < 0 || index >= this.slots.size()) {
                throw new IllegalArgumentException("Saved inventory slot " + index + " exceeds capacity " + this.slots.size());
            }
            if (seen[index]) throw new IllegalArgumentException("Duplicate saved inventory slot " + index);
            seen[index] = true;
            loaded.set(index, ItemStack.CODEC.parse(
                    provider.createSerializationContext(NbtOps.INSTANCE), tag).result().orElse(ItemStack.EMPTY));
        }
        for (int slot = 0; slot < this.slots.size(); slot++) this.slots.get(slot).setStack(loaded.get(slot));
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
