package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class ContainerPersistenceRegressionChecks {
    private ContainerPersistenceRegressionChecks() {
    }

    public static int run() {
        var provider = RegistryAccess.EMPTY;
        ContainerDecorativeBlockEntity entity = new ContainerDecorativeBlockEntity(BlockPos.ZERO, BlockRegistry.WOODEN_CRATE.get().defaultBlockState());
        NonNullList<ItemStack> saved = NonNullList.withSize(256, ItemStack.EMPTY);
        saved.set(255, new ItemStack(Items.DIAMOND, 3));
        TagValueOutput source = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
        ContainerHelper.saveAllItems(source, saved);
        entity.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, provider, source.buildResult()));
        require(entity.getItem(0).getItem() == Items.DIAMOND && entity.getItem(0).getCount() == 3,
                "an out-of-range saved slot is recovered into an available container slot");
        checkOverflowPersistsWhenContainerIsFull(provider);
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

    private static void checkOverflowPersistsWhenContainerIsFull(RegistryAccess provider) {
        ContainerDecorativeBlockEntity entity = new ContainerDecorativeBlockEntity(BlockPos.ZERO, BlockRegistry.WOODEN_CRATE.get().defaultBlockState());
        NonNullList<ItemStack> saved = NonNullList.withSize(28, ItemStack.EMPTY);
        for (int slot = 0; slot < 27; slot++) saved.set(slot, new ItemStack(Items.EMERALD));
        saved.set(27, new ItemStack(Items.DIAMOND, 3));
        TagValueOutput source = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
        ContainerHelper.saveAllItems(source, saved);
        entity.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, provider, source.buildResult()));
        TagValueOutput roundTrip = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
        entity.saveAdditional(roundTrip);
        ValueInput overflow = TagValueInput.create(ProblemReporter.DISCARDING, provider, roundTrip.buildResult()).childOrEmpty("OverflowItems");
        NonNullList<ItemStack> savedOverflow = NonNullList.withSize(128, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(overflow, savedOverflow);
        require(savedOverflow.stream().anyMatch(stack -> stack.getItem() == Items.DIAMOND && stack.getCount() == 3),
                "items beyond a full container capacity remain saved for recovery");
        ContainerDecorativeBlockEntity reloaded = new ContainerDecorativeBlockEntity(BlockPos.ZERO, BlockRegistry.WOODEN_CRATE.get().defaultBlockState());
        reloaded.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, provider, roundTrip.buildResult()));
        require(reloaded.removeItem(0, 1).getItem() == Items.EMERALD
                        && reloaded.getItem(0).getItem() == Items.DIAMOND,
                "overflow items become accessible when a visible slot is freed");
    }

}
