package com.voxelutopia.ultramarine.world.block.entity;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.entity.FuelValues;

import java.util.List;
import java.util.stream.Stream;
import com.voxelutopia.ultramarine.Assertions;

public final class KilnFuelRegressionChecks {
    private static int checks;

    private KilnFuelRegressionChecks() {
    }

    public static int run() {
        checks = 0;
        HolderLookup.Provider itemLookup = HolderLookup.Provider.create(
                Stream.<HolderLookup.RegistryLookup<?>>of(BuiltInRegistries.ITEM));
        FuelValues fuels = new FuelValues.Builder(itemLookup, FeatureFlags.DEFAULT_FLAGS)
                .add(Items.COAL, 1600)
                .add(Items.LAVA_BUCKET, 20000)
                .build();
        require(BrickKilnBlockEntity.isFuel(fuels, new ItemStack(Items.COAL)), "coal is accepted by vanilla 26.2 fuel values");
        require(BrickKilnBlockEntity.burnDuration(fuels, new ItemStack(Items.COAL)) == 1600,
                "coal keeps its vanilla 26.2 burn duration");
        require(BrickKilnBlockEntity.isFuel(fuels, new ItemStack(Items.LAVA_BUCKET)), "lava bucket is accepted as kiln fuel");
        require(BrickKilnBlockEntity.burnDuration(fuels, new ItemStack(Items.LAVA_BUCKET)) == 20000,
                "lava bucket keeps its vanilla burn duration");
        require(!BrickKilnBlockEntity.isFuel(fuels, new ItemStack(Items.STONE)), "non-fuel stone is rejected by the kiln");
        require(BrickKilnBlockEntity.burnDuration(fuels, new ItemStack(Items.STONE)) == 0,
                "non-fuel items have zero burn duration");
        require(BrickKilnBlockEntity.burnDuration(fuels, ItemStack.EMPTY) == 0,
                "empty stacks have zero burn duration");
        for (Item item : List.of(Items.COAL, Items.CHARCOAL, Items.STICK, Items.BLAZE_ROD)) {
            ItemStack remaining = BrickKilnBlockEntity.consumeFuel(new ItemStack(item));
            require(remaining.isEmpty(), "last ordinary fuel burns without a container remainder: " + item);
        }
        ItemStack coal = new ItemStack(Items.COAL, 3);
        ItemStack remainingCoal = BrickKilnBlockEntity.consumeFuel(coal);
        require(remainingCoal.is(Items.COAL) && remainingCoal.getCount() == 2,
                "igniting the kiln consumes exactly one item from a fuel stack");

        ItemStack lava = new ItemStack(Items.LAVA_BUCKET);
        ItemStack bucket = BrickKilnBlockEntity.consumeFuel(lava);
        require(lava.isEmpty(), "lava fuel is consumed");
        require(bucket.is(Items.BUCKET) && bucket.getCount() == 1, "lava fuel leaves one empty bucket");
        ItemStack anotherBucket = BrickKilnBlockEntity.consumeFuel(new ItemStack(Items.LAVA_BUCKET));
        bucket.shrink(1);
        require(anotherBucket.is(Items.BUCKET) && anotherBucket.getCount() == 1,
                "separate lava fuel uses produce independent remainder stacks");

        ItemStack stackedBuckets = BrickKilnBlockEntity.consumeFuel(new ItemStack(Items.LAVA_BUCKET, 2));
        require(stackedBuckets.is(Items.LAVA_BUCKET) && stackedBuckets.getCount() == 1,
                "a remaining fuel stack is not replaced by its container remainder");
        return checks;
    }

    private static void require(boolean condition, String message) {
        checks++;
        Assertions.require(condition, message);
    }
}
