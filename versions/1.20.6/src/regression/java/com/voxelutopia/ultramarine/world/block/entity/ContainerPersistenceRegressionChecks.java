package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class ContainerPersistenceRegressionChecks {
    private ContainerPersistenceRegressionChecks() {
    }

    public static int run() {
        ContainerDecorativeBlockEntity entity = new ContainerDecorativeBlockEntity(BlockPos.ZERO, BlockRegistry.WOODEN_CRATE.get().defaultBlockState());
        NonNullList<ItemStack> saved = NonNullList.withSize(256, ItemStack.EMPTY);
        saved.set(255, new ItemStack(Items.DIAMOND, 3));
        CompoundTag tag = new CompoundTag();
        var provider = RegistryAccess.EMPTY;
        ContainerHelper.saveAllItems(tag, saved, provider);
        entity.loadAdditional(tag, provider);
        require(entity.getItem(0).getItem() == Items.DIAMOND && entity.getItem(0).getCount() == 3,
                "an out-of-range saved slot is recovered into an available container slot");
        checkOverflowPersistsWhenContainerIsFull();
        return 2;
    }

    private static void checkOverflowPersistsWhenContainerIsFull() {
        var provider = RegistryAccess.EMPTY;
        ContainerDecorativeBlockEntity entity = new ContainerDecorativeBlockEntity(BlockPos.ZERO, BlockRegistry.WOODEN_CRATE.get().defaultBlockState());
        NonNullList<ItemStack> saved = NonNullList.withSize(28, ItemStack.EMPTY);
        for (int slot = 0; slot < 27; slot++) saved.set(slot, new ItemStack(Items.EMERALD));
        saved.set(27, new ItemStack(Items.DIAMOND, 3));
        CompoundTag source = new CompoundTag();
        ContainerHelper.saveAllItems(source, saved, provider);
        entity.loadAdditional(source, provider);
        CompoundTag roundTrip = new CompoundTag();
        entity.saveAdditional(roundTrip, provider);
        require(roundTrip.contains("OverflowItems")
                        && roundTrip.getCompound("OverflowItems").getList("Items", 10).size() == 1,
                "items beyond a full container capacity remain saved for recovery");
        ContainerDecorativeBlockEntity reloaded = new ContainerDecorativeBlockEntity(BlockPos.ZERO, BlockRegistry.WOODEN_CRATE.get().defaultBlockState());
        reloaded.loadAdditional(roundTrip, provider);
        require(reloaded.removeItem(0, 1).getItem() == Items.EMERALD
                        && reloaded.getItem(0).getItem() == Items.DIAMOND,
                "overflow items become accessible when a visible slot is freed");
    }

}
