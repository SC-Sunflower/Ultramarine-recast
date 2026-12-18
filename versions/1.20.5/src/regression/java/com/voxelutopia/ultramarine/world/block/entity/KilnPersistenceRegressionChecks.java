package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.storage.SlotItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class KilnPersistenceRegressionChecks {
    private KilnPersistenceRegressionChecks() {
    }

    public static int run() {
        HolderLookup.Provider provider = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        TestKiln original = new TestKiln();
        ItemStack named = new ItemStack(Items.STICK, 12);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Saved kiln input"));
        original.setStackInSlot(0, named);
        original.setStackInSlot(1, new ItemStack(Items.IRON_INGOT, 3));
        original.setStackInSlot(2, new ItemStack(Items.COAL, 8));
        original.setStackInSlot(3, new ItemStack(Items.BRICK, 7));

        CompoundTag saved = new CompoundTag();
        original.saveAdditional(saved, provider);
        TestKiln restored = new TestKiln();
        restored.loadAdditional(saved, provider);
        for (int slot = 0; slot < BrickKilnBlockEntity.NUM_SLOTS; slot++) {
            require(ItemStack.matches(original.getStackInSlot(slot), restored.getStackInSlot(slot)),
                    "kiln save/load preserves item, count and components in slot " + slot);
        }

        SlotItemHandler menuSlot = new SlotItemHandler(restored, 0, 0, 0);
        restored.changed = 0;
        menuSlot.getItem().shrink(1);
        menuSlot.setChanged();
        require(restored.changed > 0,
                "in-place menu merges and removals notify the kiln that its inventory changed");
        return 5;
    }


    private static final class TestKiln extends BrickKilnBlockEntity {
        int changed;

        TestKiln() {
            super(BlockPos.ZERO, BlockRegistry.BRICK_KILN.get().defaultBlockState());
        }

        @Override
        public void setChanged() {
            changed++;
        }
    }
}
