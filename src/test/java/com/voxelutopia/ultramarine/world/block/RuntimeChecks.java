package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Integration checks that require Fabric's transformed Item classes. No world is opened. */
public final class RuntimeChecks implements ModInitializer {
   private int checks;

   @Override
   public void onInitialize() {
      if (Boolean.getBoolean("ultramarine.worldChecks")) {
         WorldRuntimeChecks.register();
      }
      persistence();
      transactions();
      burnConservation();
      System.out.println("ULTRAMARINE_RUNTIME_PASS: " + checks + " Fabric-loaded production assertions; no world started");
   }

   private BrickKilnBlockEntity kiln() {
      return new BrickKilnBlockEntity(BlockPos.ZERO, BlockRegistry.BRICK_KILN.defaultBlockState());
   }

   private void persistence() {
      BrickKilnBlockEntity kiln = kiln();
      kiln.setStackInSlot(0, new ItemStack(Items.BRICK, 13));
      kiln.setStackInSlot(1, new ItemStack(Items.CLAY_BALL, 5));
      kiln.setStackInSlot(2, new ItemStack(Items.STICK, 2));
      kiln.setStackInSlot(3, new ItemStack(Items.TERRACOTTA, 7));
      CompoundTag saved = kiln.saveWithoutMetadata();
      CompoundTag usage = new CompoundTag();
      usage.putInt("minecraft:brick", 4);
      usage.putInt("INVALID ID", 3);
      usage.putInt("minecraft:stone", -1);
      saved.put("RecipesUsed", usage);
      BrickKilnBlockEntity restored = kiln();
      restored.load(saved);
      for (int slot = 0; slot < BrickKilnBlockEntity.NUM_SLOTS; slot++) {
         require(ItemStack.matches(kiln.getStackInSlot(slot), restored.getStackInSlot(slot)), "inventory persistence slot " + slot);
      }
      CompoundTag validUsage = restored.saveWithoutMetadata().getCompound("RecipesUsed");
      require(validUsage.getInt("minecraft:brick") == 4 && validUsage.size() == 1, "bad recipe usage skipped");
      restored.load(new CompoundTag());
      for (int slot = 0; slot < BrickKilnBlockEntity.NUM_SLOTS; slot++) {
         require(restored.getStackInSlot(slot).isEmpty(), "reload clears missing slot " + slot);
      }
      require(restored.saveWithoutMetadata().getCompound("RecipesUsed").isEmpty(), "reload clears old recipes");
   }

   private void transactions() {
      BrickKilnBlockEntity kiln = kiln();
      ItemVariant bricks = ItemVariant.of(Items.BRICK);
      try (Transaction transaction = Transaction.openOuter()) {
         require(kiln.insert(bricks, 100, transaction) == 100, "insert across ingredient slots");
      }
      require(kiln.getStackInSlot(0).isEmpty() && kiln.getStackInSlot(1).isEmpty(), "cancelled insert rolls back");
      try (Transaction transaction = Transaction.openOuter()) {
         require(kiln.insert(bricks, 130, transaction) == 128, "capacity capped at 128");
         transaction.commit();
      }
      require(kiln.getStackInSlot(0).getCount() == 64 && kiln.getStackInSlot(1).getCount() == 64, "committed insert exact");
      try (Transaction transaction = Transaction.openOuter()) {
         require(kiln.getSlot(3).insert(bricks, 1, transaction) == 0, "no output insertion");
         require(kiln.extract(bricks, 70, transaction) == 70, "extract across slots");
      }
      require(kiln.getStackInSlot(0).getCount() == 64 && kiln.getStackInSlot(1).getCount() == 64, "cancelled extraction rolls back");
      try (Transaction transaction = Transaction.openOuter()) {
         require(kiln.extract(bricks, 70, transaction) == 70, "committed extraction amount");
         transaction.commit();
      }
      require(kiln.getStackInSlot(0).getCount() + kiln.getStackInSlot(1).getCount() == 58, "extraction conserves inventory");
   }

   private void burnConservation() {
      BrickKilnBlockEntity kiln = kiln();
      kiln.setStackInSlot(0, new ItemStack(Items.CLAY_BALL, 5));
      kiln.setStackInSlot(1, new ItemStack(Items.SAND, 4));
      kiln.setStackInSlot(3, new ItemStack(Items.BRICK, 63));
      try {
         var burn = BrickKilnBlockEntity.class.getDeclaredMethod("burn", ItemStack.class, BrickKilnBlockEntity.class, ItemStack.class, ItemStack.class, ItemStack.class, int.class);
         burn.setAccessible(true);
         boolean blocked = (boolean) burn.invoke(kiln, new ItemStack(Items.BRICK, 2), kiln, kiln.getStackInSlot(0), kiln.getStackInSlot(1), kiln.getStackInSlot(3), 64);
         require(!blocked, "blocked full result");
         require(kiln.getStackInSlot(0).getCount() == 5 && kiln.getStackInSlot(1).getCount() == 4 && kiln.getStackInSlot(3).getCount() == 63, "blocked burn consumes nothing");
         kiln.setStackInSlot(3, new ItemStack(Items.BRICK, 62));
         boolean complete = (boolean) burn.invoke(kiln, new ItemStack(Items.BRICK, 2), kiln, kiln.getStackInSlot(0), kiln.getStackInSlot(1), kiln.getStackInSlot(3), 64);
         require(complete, "exact output capacity");
         require(kiln.getStackInSlot(0).getCount() == 4 && kiln.getStackInSlot(1).getCount() == 3 && kiln.getStackInSlot(3).getCount() == 64, "burn conserves complete result");
      } catch (ReflectiveOperationException exception) {
         throw new IllegalStateException("Unable to exercise production burn", exception);
      }
   }

   private void require(boolean condition, String message) {
      checks++;
      if (!condition) throw new AssertionError(message);
   }
}
