package com.voxelutopia.ultramarine.data.storage;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.ListTag;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class ItemStackHandlerRegressionChecks {
    private ItemStackHandlerRegressionChecks() {
    }

    public static int run() {
        checksInsertionAndExtractionRespectCapacity();
        checksNonStackableCapacityMatchesInsertionLimit();
        checksSlotValidationAppliesToStorageInsertion();
        checksLegacyNbtRoundTripPreservesSlots();
        checksMalformedNbtEntriesAreSkippedAndCountsNormalized();
        return 5;
    }

    private static void checksNonStackableCapacityMatchesInsertionLimit() {
        ItemStackHandler handler = new ItemStackHandler(1);
        ItemVariant bucket = ItemVariant.of(Items.WATER_BUCKET);
        try (Transaction transaction = Transaction.openOuter()) {
            require(handler.insert(bucket, 4, transaction) == 1, "nonstackable insertion is capped at one");
            transaction.commit();
        }
        require(handler.getSlot(0).getCapacity() == 1, "nonstackable item capacity is one");
        require(handler.getStackInSlot(0).getItem() == Items.WATER_BUCKET
                        && handler.getStackInSlot(0).getCount() == 1,
                "only one nonstackable item is stored");
    }

    private static void checksInsertionAndExtractionRespectCapacity() {
        ItemStackHandler handler = new ItemStackHandler(1);
        ItemVariant diamond = ItemVariant.of(Items.DIAMOND);
        try (Transaction transaction = Transaction.openOuter()) {
            require(handler.insert(diamond, 70, transaction) == 64, "insertion is capped at the slot limit");
            transaction.commit();
        }
        try (Transaction transaction = Transaction.openOuter()) {
            require(handler.extract(diamond, 70, transaction) == 64, "extraction is capped at the stored amount");
            transaction.commit();
        }
        require(handler.getStackInSlot(0).isEmpty(), "extraction empties the slot");
    }

    private static void checksSlotValidationAppliesToStorageInsertion() {
        ItemStackHandler handler = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemVariant resource, int count) {
                return resource.getItem() == Items.EMERALD;
            }
        };
        try (Transaction transaction = Transaction.openOuter()) {
            require(handler.insert(ItemVariant.of(Items.DIAMOND), 1, transaction) == 0,
                    "slot validation rejects invalid storage insertion");
            require(handler.insert(ItemVariant.of(Items.EMERALD), 1, transaction) == 1,
                    "slot validation permits valid storage insertion");
        }
    }

    private static void checksLegacyNbtRoundTripPreservesSlots() {
        ItemStackHandler original = new ItemStackHandler(3);
        original.setStackInSlot(2, new ItemStack(Items.DIAMOND, 5));
        CompoundTag saved = original.serializeNBT();
        ItemStackHandler restored = new ItemStackHandler(3);
        restored.deserializeNBT(saved);
        require(restored.getStackInSlot(2).getItem() == Items.DIAMOND
                        && restored.getStackInSlot(2).getCount() == 5,
                "legacy NBT restores the item and count in its original slot");
    }

    private static void checksMalformedNbtEntriesAreSkippedAndCountsNormalized() {
        ItemStackHandler handler = new ItemStackHandler(3);
        CompoundTag saved = new CompoundTag();
        ListTag items = new ListTag();
        CompoundTag malformed = new CompoundTag();
        malformed.putInt("Slot", 0);
        items.add(malformed);
        CompoundTag first = new ItemStack(Items.DIAMOND, 7).save(new CompoundTag());
        first.putInt("Slot", 0);
        items.add(first);
        CompoundTag duplicate = new ItemStack(Items.EMERALD, 9).save(new CompoundTag());
        duplicate.putInt("Slot", 0);
        items.add(duplicate);
        CompoundTag outOfRange = new ItemStack(Items.GOLD_INGOT, 5).save(new CompoundTag());
        outOfRange.putInt("Slot", 8);
        items.add(outOfRange);
        CompoundTag nonstackable = new ItemStack(Items.WATER_BUCKET, 4).save(new CompoundTag());
        nonstackable.putInt("Slot", 2);
        items.add(nonstackable);
        saved.put("Items", items);

        handler.deserializeNBT(saved);

        require(handler.getStackInSlot(0).getItem() == Items.DIAMOND
                        && handler.getStackInSlot(0).getCount() == 7,
                "malformed entries are ignored and the first valid duplicate slot entry is preserved");
        require(handler.getStackInSlot(1).isEmpty(), "invalid saved indices are ignored");
        require(handler.getStackInSlot(2).getItem() == Items.WATER_BUCKET
                        && handler.getStackInSlot(2).getCount() == 1,
                "loaded counts are normalized to the item maximum");

        ItemStackHandler limited = new ItemStackHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return 2;
            }
        };
        CompoundTag oversized = new ItemStack(Items.DIAMOND, 6).save(new CompoundTag());
        oversized.putInt("Slot", 0);
        CompoundTag limitedSaved = new CompoundTag();
        ListTag limitedItems = new ListTag();
        limitedItems.add(oversized);
        limitedSaved.put("Items", limitedItems);
        limited.deserializeNBT(limitedSaved);
        require(limited.getStackInSlot(0).getCount() == 2,
                "loaded counts are normalized to the slot maximum");
    }

}
