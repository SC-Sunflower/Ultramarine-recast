package com.voxelutopia.ultramarine.world.block.entity;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import com.voxelutopia.ultramarine.Assertions;

public final class KilnFuelRegressionChecks {
    private static int checks;

    private KilnFuelRegressionChecks() {
    }

    public static int run() {
        checks = 0;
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
