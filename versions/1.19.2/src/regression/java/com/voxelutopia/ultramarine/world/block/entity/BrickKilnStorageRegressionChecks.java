package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class BrickKilnStorageRegressionChecks {
    private BrickKilnStorageRegressionChecks() {
    }

    public static int run() {
        checksGeneralStorageInsertionRoutesFuelToFuelSlot();
        checksMissingSlotDoesNotPopulatePrimary();
        checksLoadSkipsInvalidEntriesAndPreservesFirstValidSlot();
        com.voxelutopia.ultramarine.world.block.menu.BrickKilnSlotChecks.run();
        return 4;
    }

    private static void checksMissingSlotDoesNotPopulatePrimary() {
        BrickKilnBlockEntity kiln = new BrickKilnBlockEntity(
                BlockPos.ZERO,
                BlockRegistry.BRICK_KILN.get().defaultBlockState());
        ListTag items = new ListTag();
        CompoundTag missingSlot = new ItemStack(Items.EMERALD, 2).save(new CompoundTag());
        items.add(missingSlot);
        CompoundTag neighbor = new ItemStack(Items.DIAMOND, 6).save(new CompoundTag());
        neighbor.putByte("Slot", (byte) BrickKilnBlockEntity.SLOT_INPUT_SECONDARY);
        items.add(neighbor);
        CompoundTag saved = new CompoundTag();
        saved.put("Items", items);

        kiln.load(saved);

        require(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_PRIMARY).isEmpty(),
                "an item with no Slot field does not populate kiln slot 0");
        require(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_SECONDARY).getItem() == Items.DIAMOND
                        && kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_SECONDARY).getCount() == 6,
                "a valid neighboring item survives a missing Slot entry");
    }

    private static void checksLoadSkipsInvalidEntriesAndPreservesFirstValidSlot() {
        BrickKilnBlockEntity kiln = new BrickKilnBlockEntity(
                BlockPos.ZERO,
                BlockRegistry.BRICK_KILN.get().defaultBlockState());
        ListTag items = new ListTag();
        CompoundTag first = new ItemStack(Items.WATER_BUCKET, 4).save(new CompoundTag());
        first.putByte("Slot", (byte) BrickKilnBlockEntity.SLOT_INPUT_PRIMARY);
        items.add(first);
        CompoundTag duplicate = new ItemStack(Items.COAL, 5).save(new CompoundTag());
        duplicate.putByte("Slot", (byte) BrickKilnBlockEntity.SLOT_INPUT_PRIMARY);
        items.add(duplicate);
        CompoundTag missingSlot = new ItemStack(Items.EMERALD, 2).save(new CompoundTag());
        items.add(missingSlot);
        CompoundTag outOfRange = new ItemStack(Items.GOLD_INGOT, 3).save(new CompoundTag());
        outOfRange.putByte("Slot", (byte) 9);
        items.add(outOfRange);
        CompoundTag neighbor = new ItemStack(Items.DIAMOND, 6).save(new CompoundTag());
        neighbor.putByte("Slot", (byte) BrickKilnBlockEntity.SLOT_INPUT_SECONDARY);
        items.add(neighbor);
        CompoundTag saved = new CompoundTag();
        saved.put("Items", items);

        kiln.load(saved);

        require(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_PRIMARY).getItem() == Items.WATER_BUCKET
                        && kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_PRIMARY).getCount() == 1,
                "kiln load preserves the first valid duplicate slot and normalizes its item count");
        require(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_SECONDARY).getItem() == Items.DIAMOND
                        && kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_SECONDARY).getCount() == 6,
                "kiln load preserves valid neighboring slots while skipping missing and out-of-range indices");
    }

    private static void checksGeneralStorageInsertionRoutesFuelToFuelSlot() {
        BrickKilnBlockEntity kiln = new BrickKilnBlockEntity(
                BlockPos.ZERO,
                BlockRegistry.BRICK_KILN.get().defaultBlockState());
        Storage<ItemVariant> storage = kiln;
        try (Transaction transaction = Transaction.openOuter()) {
            require(storage.insert(ItemVariant.of(Items.COAL), 3, transaction) == 3,
                    "general storage insertion accepts fuel");
            transaction.commit();
        }

        require(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_FUEL).getItem() == Items.COAL
                        && kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_FUEL).getCount() == 3,
                "fuel is stored in brick kiln slot 2");
        require(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_PRIMARY).isEmpty()
                        && kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_SECONDARY).isEmpty(),
                "fuel does not enter ingredient slots");
    }

}
