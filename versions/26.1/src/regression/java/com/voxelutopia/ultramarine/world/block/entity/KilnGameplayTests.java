package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

public final class KilnGameplayTests {
    @GameTest
    public void hoppersUseDedicatedKilnSlots(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(pos, BlockRegistry.BRICK_KILN.get().defaultBlockState());
        var kiln = (BrickKilnBlockEntity) level.getBlockEntity(pos);
        kiln.setStackInSlot(BrickKilnBlockEntity.SLOT_RESULT, new ItemStack(ItemRegistry.BLACK_PORCELAIN_PLATE.get()));
        var hopper = Blocks.HOPPER.defaultBlockState();
        level.setBlockAndUpdate(pos.above(), hopper);
        level.setBlockAndUpdate(pos.west(), hopper.setValue(HopperBlock.FACING, Direction.EAST));
        level.setBlockAndUpdate(pos.below(), hopper);
        var top = (HopperBlockEntity) level.getBlockEntity(pos.above());
        var side = (HopperBlockEntity) level.getBlockEntity(pos.west());
        var bottom = (HopperBlockEntity) level.getBlockEntity(pos.below());
        top.setItem(0, new ItemStack(Items.COAL));
        side.setItem(0, new ItemStack(ItemRegistry.CLAY_PLATE.get()));
        helper.runAtTickTime(10, () -> {
            helper.assertTrue(top.isEmpty() && kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_FUEL).getItem() == Items.COAL,
                    "Top hopper supplied fuel");
            helper.assertTrue(side.isEmpty() && kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_PRIMARY).getItem() == ItemRegistry.CLAY_PLATE.get(),
                    "Side hopper supplied the first ingredient");
            helper.assertTrue(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_RESULT).isEmpty()
                    && bottom.getItem(0).getItem() == ItemRegistry.BLACK_PORCELAIN_PLATE.get(), "Bottom hopper received the result");
            helper.succeed();
        });
    }

    @GameTest
    public void kilnSidedTransfersAndSmelting(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(pos, BlockRegistry.BRICK_KILN.get().defaultBlockState());
        var kiln = (BrickKilnBlockEntity) level.getBlockEntity(pos);
        var top = ItemStorage.SIDED.find(level, pos, Direction.UP);
        var side = ItemStorage.SIDED.find(level, pos, Direction.NORTH);
        var bottom = ItemStorage.SIDED.find(level, pos, Direction.DOWN);
        helper.assertTrue(top != null && side != null && bottom != null, "Kiln supplies sided item storage");
        helper.assertTrue(ItemStorage.SIDED.find(level, pos, null) == null, "Unsided access is not exposed");
        for (var horizontal : new Direction[] { Direction.WEST, Direction.EAST, Direction.SOUTH }) {
            helper.assertTrue(ItemStorage.SIDED.find(level, pos, horizontal) == side, "Horizontal access shares ingredients");
        }

        var coal = ItemVariant.of(new ItemStack(Items.COAL));
        var plate = ItemVariant.of(new ItemStack(ItemRegistry.CLAY_PLATE.get()));
        var dye = ItemVariant.of(new ItemStack(Items.BLACK_DYE));
        var product = ItemVariant.of(new ItemStack(ItemRegistry.BLACK_PORCELAIN_PLATE.get()));
        try (var transaction = Transaction.openOuter()) {
            helper.assertTrue(top.insert(plate, 1, transaction) == 0, "Fuel slot rejects ingredients");
            helper.assertTrue(bottom.insert(product, 1, transaction) == 0, "Output rejects insertion");
            helper.assertTrue(top.insert(coal, 1, transaction) == 1, "Simulated fuel accepted");
            helper.assertTrue(side.insert(plate, 1, transaction) == 1, "Simulated ingredient accepted");
        }
        helper.assertTrue(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_FUEL).isEmpty()
                && kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_PRIMARY).isEmpty(), "Simulation was rolled back");
        try (var transaction = Transaction.openOuter()) {
            helper.assertTrue(top.insert(coal, 1, transaction) == 1, "Fuel enters from above");
            helper.assertTrue(top.extract(coal, 1, transaction) == 0, "Fuel cannot be extracted directly");
            for (var view : top) {
                helper.assertTrue(view.extract(coal, 1, transaction) == 0, "Fuel view prevents extraction");
            }
            helper.assertTrue(side.insert(plate, 2, transaction) == 2, "Primary ingredient enters horizontally");
            helper.assertTrue(side.extract(plate, 1, transaction) == 1, "Primary ingredient available horizontally");
            helper.assertTrue(side.insert(dye, 1, transaction) == 1, "Secondary ingredient enters horizontally");
            helper.assertTrue(bottom.extract(plate, 1, transaction) == 0, "Bottom cannot drain ingredients");
            transaction.commit();
        }
        for (int tick = 0; tick < 200; tick++) {
            BrickKilnBlockEntity.serverTick(level, pos, level.getBlockState(pos), kiln);
        }
        helper.assertTrue(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_FUEL).isEmpty()
                && kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_PRIMARY).isEmpty()
                && kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_SECONDARY).isEmpty(), "The recipe consumed both inputs and coal");
        try (var transaction = Transaction.openOuter()) {
            helper.assertTrue(side.extract(product, 1, transaction) == 0, "Horizontal access excludes result");
            helper.assertTrue(bottom.extract(product, 1, transaction) == 1, "Simulated result extraction");
        }
        try (var transaction = Transaction.openOuter()) {
            helper.assertTrue(bottom.extract(product, 2, transaction) == 1, "Bottom drains exactly one fired plate");
            transaction.commit();
        }
        helper.assertTrue(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_RESULT).isEmpty(), "Result cleared on commit");
        helper.succeed();
    }

    @GameTest
    public void loadedKilnResultsSurviveNetworkRoundTrip(GameTestHelper helper) {
        var level = helper.getLevel();
        var codec = CompositeSmeltingRecipe.Serializer.STREAM_CODEC;
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
        int tested = 0;
        try {
            for (var holder : level.recipeAccess().getRecipes()) {
                if (!(holder.value() instanceof CompositeSmeltingRecipe recipe)) continue;
                buffer.clear();
                codec.encode(buffer, recipe);
                var decoded = codec.decode(buffer);
                helper.assertTrue(ItemStack.matches(decoded.getResult(), recipe.getResultStack()),
                        "Network result changed for " + holder.id());
                tested++;
            }
        } finally {
            buffer.release();
        }
        helper.assertTrue(tested == 24, "The server loaded brick kiln recipes");
        System.out.println("Verified " + tested + " loaded brick kiln recipes.");
        helper.succeed();
    }
}
