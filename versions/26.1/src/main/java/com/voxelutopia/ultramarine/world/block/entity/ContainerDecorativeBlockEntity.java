package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import com.voxelutopia.ultramarine.world.block.ContainerDecorativeBlock;
import com.voxelutopia.ultramarine.world.block.menu.ContainerDecorativeBlockMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;

public class ContainerDecorativeBlockEntity extends RandomizableContainerBlockEntity {

    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
    private NonNullList<ItemStack> overflowItems = NonNullList.create();
    private int rows = 3;
    private Block block;

    public ContainerDecorativeBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.CONTAINER_DECORATIVE_BLOCK.get(), pos, state);
        this.block = state.getBlock();
        this.rows = Math.max(1, Math.min(6, this.block instanceof ContainerDecorativeBlock container ? container.getContainerType().getRows() : 3));
        this.items = NonNullList.withSize(this.rows * 9, ItemStack.EMPTY);
    }

    public ContainerDecorativeBlockEntity(BlockPos pos, BlockState state, int rows) {
        this(pos, state);
        block = state.getBlock();
        this.rows = Math.max(1, Math.min(6, rows));
        this.items = NonNullList.withSize(this.rows * 9, ItemStack.EMPTY);
    }

    @Override
    protected @NotNull NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(@NotNull NonNullList<ItemStack> pItemStacks) {
        this.items = pItemStacks;
    }

    @Override
    protected @NotNull Component getDefaultName() {
        return Component.translatable("container." + BuiltInRegistries.BLOCK.getKey(block).getPath());
    }

    @Override
    public @NotNull AbstractContainerMenu createMenu(int pContainerId, @NotNull Inventory pInventory) {
        if (block instanceof ContainerDecorativeBlock container) {
            return container.getContainerType().createMenu(pContainerId, pInventory, this);
        }
        return ContainerDecorativeBlockMenu.genericThreeRows(pContainerId, pInventory, this);
    }

    @Override
    public @NotNull AbstractContainerMenu createMenu(int pContainerId, @NotNull Inventory pInventory, Player player) {
        return createMenu(pContainerId, pInventory);
    }

    @Override
    public int getContainerSize() {
        return rows * 9;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return this.block instanceof ContainerDecorativeBlock container
            ? container.getContainerType().check(stack)
            : super.canPlaceItem(slot, stack);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = super.removeItem(slot, amount);
        promoteOverflowItems();
        return removed;
    }

    @Override
    protected void saveAdditional(ValueOutput nbt) {
        super.saveAdditional(nbt);
        nbt.putString("Block", BuiltInRegistries.BLOCK.getKey(block).toString());
        nbt.putByte("Rows", (byte) rows);
        if (!this.trySaveLootTable(nbt)) {
            ContainerHelper.saveAllItems(nbt, this.items);
        }
        if (!this.overflowItems.isEmpty()) {
            ContainerHelper.saveAllItems(nbt.child("OverflowItems"), this.overflowItems);
        }
    }

    @Override
    protected void loadAdditional(ValueInput nbt) {
        super.loadAdditional(nbt);
        this.block = this.getBlockState().getBlock();
        this.rows = Math.max(1, Math.min(6, this.block instanceof ContainerDecorativeBlock container ? container.getContainerType().getRows() : 3));
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        this.overflowItems = NonNullList.create();
        if (!this.tryLoadLootTable(nbt)) {
            NonNullList<ItemStack> loaded = NonNullList.withSize(256, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(nbt, loaded);
            recoverLoadedItems(loaded, true);
        }
        NonNullList<ItemStack> loadedOverflow = NonNullList.withSize(256, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(nbt.childOrEmpty("OverflowItems"), loadedOverflow);
        recoverLoadedItems(loadedOverflow, false);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level instanceof ServerLevel serverLevel) dropOverflowItems(serverLevel, pos);
    }

    private void dropOverflowItems(ServerLevel level, BlockPos pos) {
        for (ItemStack stack : this.overflowItems) {
            if (!stack.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy());
        }
        this.overflowItems.clear();
        this.setChanged();
    }

    private void recoverLoadedItems(NonNullList<ItemStack> loaded, boolean preserveSavedSlots) {
        for (int savedSlot = 0; savedSlot < loaded.size(); savedSlot++) {
            ItemStack stack = loaded.get(savedSlot);
            if (stack.isEmpty()) continue;
            int emptySlot = preserveSavedSlots && savedSlot < this.items.size() && this.items.get(savedSlot).isEmpty()
                    ? savedSlot : firstEmptySlot();
            if (emptySlot >= 0) this.items.set(emptySlot, stack);
            else this.overflowItems.add(stack);
        }
    }

    private int firstEmptySlot() {
        for (int slot = 0; slot < this.items.size(); slot++) {
            if (this.items.get(slot).isEmpty()) return slot;
        }
        return -1;
    }

    private void promoteOverflowItems() {
        boolean changed = false;
        while (!this.overflowItems.isEmpty()) {
            int emptySlot = firstEmptySlot();
            if (emptySlot < 0) break;
            this.items.set(emptySlot, this.overflowItems.remove(0));
            changed = true;
        }
        if (changed) this.setChanged();
    }
}
