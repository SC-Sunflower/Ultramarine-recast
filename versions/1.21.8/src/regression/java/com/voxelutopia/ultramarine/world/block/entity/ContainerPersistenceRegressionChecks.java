package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class ContainerPersistenceRegressionChecks {
    private ContainerPersistenceRegressionChecks() {
    }

    public static int run() {
        ContainerDecorativeBlockEntity entity = new ContainerDecorativeBlockEntity(BlockPos.ZERO, BlockRegistry.WOODEN_CRATE.get().defaultBlockState());
        NonNullList<ItemStack> saved = NonNullList.withSize(256, ItemStack.EMPTY);
        saved.set(255, new ItemStack(Items.DIAMOND, 3));
        var provider = RegistryAccess.EMPTY;
        CompoundTag tag = saveItems(saved, provider);
        loadAdditional(entity, tag, provider);
        require(entity.getItem(0).getItem() == Items.DIAMOND && entity.getItem(0).getCount() == 3,
                "an out-of-range saved slot is recovered into an available container slot");
        checkOverflowPersistsWhenContainerIsFull();
        checkAutomationFilters();
        return 5;
    }

    private static void checkAutomationFilters() {
        var apple = new ItemStack(Items.APPLE);
        var stone = new ItemStack(Items.STONE);
        for (var block : java.util.List.of(BlockRegistry.FRUIT_BOX.get(), BlockRegistry.FOOD_HAMPER.get())) {
            var food = new ContainerDecorativeBlockEntity(BlockPos.ZERO, block.defaultBlockState());
            require(food.canPlaceItem(0, apple) && !food.canPlaceItem(food.getContainerSize() - 1, stone),
                    "food containers apply the menu filter to automated insertion");
        }
        var crate = new ContainerDecorativeBlockEntity(BlockPos.ZERO, BlockRegistry.WOODEN_CRATE.get().defaultBlockState());
        require(crate.canPlaceItem(0, stone), "ordinary storage still accepts non-food items");
    }

    private static void checkOverflowPersistsWhenContainerIsFull() {
        var provider = RegistryAccess.EMPTY;
        ContainerDecorativeBlockEntity entity = new ContainerDecorativeBlockEntity(BlockPos.ZERO, BlockRegistry.WOODEN_CRATE.get().defaultBlockState());
        NonNullList<ItemStack> saved = NonNullList.withSize(28, ItemStack.EMPTY);
        for (int slot = 0; slot < 27; slot++) saved.set(slot, new ItemStack(Items.EMERALD));
        saved.set(27, new ItemStack(Items.DIAMOND, 3));
        CompoundTag source = saveItems(saved, provider);
        loadAdditional(entity, source, provider);
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
        entity.saveAdditional(output);
        CompoundTag roundTrip = output.buildResult();
        require(roundTrip.contains("OverflowItems")
                        && roundTrip.getCompoundOrEmpty("OverflowItems").getListOrEmpty("Items").size() == 1,
                "items beyond a full container capacity remain saved for recovery");
        ContainerDecorativeBlockEntity reloaded = new ContainerDecorativeBlockEntity(BlockPos.ZERO, BlockRegistry.WOODEN_CRATE.get().defaultBlockState());
        loadAdditional(reloaded, roundTrip, provider);
        require(reloaded.removeItem(0, 1).getItem() == Items.EMERALD
                        && reloaded.getItem(0).getItem() == Items.DIAMOND,
                "overflow items become accessible when a visible slot is freed");
    }


    private static CompoundTag saveItems(NonNullList<ItemStack> items, RegistryAccess provider) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
        ContainerHelper.saveAllItems(output, items);
        return output.buildResult();
    }

    private static void loadAdditional(ContainerDecorativeBlockEntity entity, CompoundTag tag, RegistryAccess provider) {
        entity.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, provider, tag));
    }
}
