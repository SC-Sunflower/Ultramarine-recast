package com.voxelutopia.ultramarine.world.block.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import com.voxelutopia.ultramarine.world.block.ContainerDecorativeBlock;
import com.voxelutopia.ultramarine.world.block.menu.ContainerDecorativeBlockMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;

public class ContainerDecorativeBlockEntity extends RandomizableContainerBlockEntity {
    public static final Codec<ContainerDecorativeBlockEntity> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(entity -> entity.worldPosition),
                BlockState.CODEC.fieldOf("blockState").forGetter(BlockEntity::getBlockState),
                Codec.INT.fieldOf("rows").forGetter(entity -> entity.rows),
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(entity -> entity.block)
            )
            .apply(instance, (pos, state, rows, block) -> {
                ContainerDecorativeBlockEntity entity = new ContainerDecorativeBlockEntity(pos, state, rows);
                entity.block = block;
                return entity;
            })
    );
    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
    private NonNullList<ItemStack> overflowItems = NonNullList.create();
    private int rows = 3;
    private Block block;

    public void setCustomName(Component name) {
        this.setComponents(DataComponentMap.builder().addAll(this.components()).set(DataComponents.CUSTOM_NAME, name).build());
    }

    public ContainerDecorativeBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.CONTAINER_DECORATIVE_BLOCK.get(), pos, state);
        this.block = state.getBlock();
        this.rows = Math.max(1, Math.min(6, this.block instanceof ContainerDecorativeBlock container ? container.getContainerType().getRows() : 3));
        this.items = NonNullList.withSize(this.rows * 9, ItemStack.EMPTY);
    }

    public ContainerDecorativeBlockEntity(BlockPos pos, BlockState state, int rows) {
        this(pos, state);
        this.block = state.getBlock();
        this.rows = Math.max(1, Math.min(6, rows));
        this.items = NonNullList.withSize(this.rows * 9, ItemStack.EMPTY);
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> pItemStacks) {
        this.items = pItemStacks;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container." + BuiltInRegistries.BLOCK.getKey(this.block).getPath());
    }

    @Override
    protected AbstractContainerMenu createMenu(int pContainerId, Inventory pInventory) {
        return this.block instanceof ContainerDecorativeBlock container
            ? container.getContainerType().createMenu(pContainerId, pInventory, this)
            : ContainerDecorativeBlockMenu.genericThreeRows(pContainerId, pInventory, this);
    }

    @Override
    public int getContainerSize() {
        return this.rows * 9;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = super.removeItem(slot, amount);
        promoteOverflowItems();
        return removed;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return this.block instanceof ContainerDecorativeBlock container
            ? container.getContainerType().check(stack)
            : super.canPlaceItem(slot, stack);
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider provider) {
        super.saveAdditional(nbt, provider);
        nbt.putString("Block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
        nbt.putByte("Rows", (byte)this.rows);
        if (!this.trySaveLootTable(nbt)) {
            ContainerHelper.saveAllItems(nbt, this.items, provider);
        }
        saveOverflowItems(nbt, provider);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider) {
        super.loadAdditional(nbt, provider);

        this.block = this.getBlockState().getBlock();
        this.rows = Math.max(1, Math.min(6, this.block instanceof ContainerDecorativeBlock container
            ? container.getContainerType().getRows()
            : nbt.contains("Rows") ? nbt.getByte("Rows") : 3));
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        this.overflowItems = NonNullList.create();
        if (!this.tryLoadLootTable(nbt)) {
            NonNullList<ItemStack> loaded = NonNullList.withSize(256, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(nbt, loaded, provider);
            recoverLoadedItems(loaded, true);
        }
        CompoundTag overflowTag = nbt.getCompound("OverflowItems");
        NonNullList<ItemStack> loadedOverflow = NonNullList.withSize(256, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(overflowTag, loadedOverflow, provider);
        recoverLoadedItems(loadedOverflow, false);
    }

    public void dropOverflowItems(Level level, BlockPos pos) {
        if (level.isClientSide()) return;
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

    private void saveOverflowItems(CompoundTag nbt, HolderLookup.Provider provider) {
        if (this.overflowItems.isEmpty()) return;
        CompoundTag overflowTag = new CompoundTag();
        ContainerHelper.saveAllItems(overflowTag, this.overflowItems, provider);
        nbt.put("OverflowItems", overflowTag);
    }
}
