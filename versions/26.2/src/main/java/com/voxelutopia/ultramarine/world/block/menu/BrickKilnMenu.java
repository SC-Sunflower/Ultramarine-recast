package com.voxelutopia.ultramarine.world.block.menu;

import com.voxelutopia.ultramarine.data.RecipeManagerAccess;

import net.minecraft.world.level.Level;

import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity;
import com.voxelutopia.ultramarine.data.registry.MenuTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import com.voxelutopia.ultramarine.data.storage.ItemStackHandler;
import com.voxelutopia.ultramarine.data.storage.SlotItemHandler;
import com.voxelutopia.ultramarine.data.storage.SlottedStackStorage;
import javax.annotation.Nonnull;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

public class BrickKilnMenu extends AbstractContainerMenu {
   public static final int SLOT_INPUT_PRIMARY = 0;
   public static final int SLOT_INPUT_SECONDARY = 1;
   public static final int SLOT_FUEL = 2;
   public static final int SLOT_RESULT = 3;
   private static final int INV_SLOT_START = 4;
   private static final int INV_SLOT_END = 31;
   private static final int USE_ROW_SLOT_START = 31;
   private static final int USE_ROW_SLOT_END = 40;
   private final BlockEntity blockEntity;
   private final Player playerEntity;
   private final ContainerData data;

   public BrickKilnMenu(int pId, BlockPos pos, Inventory inventory) {
      this(pId, pos, inventory, new ItemStackHandler(4), new SimpleContainerData(4));
   }

   public BrickKilnMenu(int id, BlockPos pos, Inventory inventory, SlottedStackStorage container, ContainerData containerData) {
      super(MenuTypeRegistry.BRICK_KILN, id);
      this.playerEntity = inventory.player;
      this.blockEntity = shouldResolveBlockEntity(this.playerEntity.level().isClientSide())
            ? this.playerEntity.level().getBlockEntity(pos)
            : null;
      this.data = containerData;
      this.addSlot(new BrickKilnMenu.IngredientSlot(container, 0, 46, 17));
      this.addSlot(new BrickKilnMenu.IngredientSlot(container, 1, 66, 17));
      this.addSlot(new BrickKilnMenu.FuelSlot(this.playerEntity.level(), container, 2, 56, 53));
      this.addSlot(new BrickKilnMenu.OutputSlot(container, 3, 116, 35));

      for (int r = 0; r < 3; r++) {
         for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(inventory, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
         }
      }

      for (int k = 0; k < 9; k++) {
         this.addSlot(new Slot(inventory, k, 8 + k * 18, 142));
      }

      this.addDataSlots(this.data);
   }

   public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
      ItemStack itemstack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(pIndex);
      if (slot.hasItem()) {
         ItemStack slotItem = slot.getItem();
         itemstack = slotItem.copy();
         if (pIndex == 3) {
            if (!this.moveItemStackTo(slotItem, 4, 40, true)) {
               return ItemStack.EMPTY;
            }

            slot.onQuickCraft(slotItem, itemstack);
         } else if (pIndex != 2 && pIndex != 0 && pIndex != 1) {
            if (this.canProcess(slotItem)) {
               if (!this.tryInsertIngredient(slotItem)) {
                  return ItemStack.EMPTY;
               }
            } else if (this.blockEntity != null && this.blockEntity.getLevel() != null && this.blockEntity.getLevel().fuelValues().isFuel(slotItem)) {
               if (!this.moveItemStackTo(slotItem, 2, 3, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (pIndex >= 4 && pIndex < 31) {
               if (!this.moveItemStackTo(slotItem, 31, 40, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (pIndex >= 31 && pIndex < 40 && !this.moveItemStackTo(slotItem, 4, 31, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(slotItem, 4, 40, false)) {
            return ItemStack.EMPTY;
         }

         slot.set(slotItem.isEmpty() ? ItemStack.EMPTY : slotItem.copy());
         if (this.blockEntity instanceof com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity kiln) {
            for (int slotIndex = 0; slotIndex < INV_SLOT_START; slotIndex++) {
               kiln.setStackInSlot(slotIndex, this.slots.get(slotIndex).getItem().copy());
            }
         }

         if (slotItem.getCount() == itemstack.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.onTake(pPlayer, slotItem);
      }

      return itemstack;
   }

   protected boolean canProcess(ItemStack item) {
      if (this.blockEntity == null || this.blockEntity.getLevel() == null || this.blockEntity.getLevel().isClientSide()) {
         return false;
      }
      RecipeManager recipeManager = RecipeManagerAccess.get(this.blockEntity.getLevel());
      return recipeManager != null && recipeManager.getRecipes().stream()
            .filter(holder -> holder.value() instanceof CompositeSmeltingRecipe)
            .anyMatch(holder -> ((CompositeSmeltingRecipe)holder.value()).partialMatch(CraftingInput.of(2, 1, java.util.List.of(item, ItemStack.EMPTY)), this.blockEntity.getLevel()));
   }

      private boolean tryInsertIngredient(ItemStack item) {
      if (this.blockEntity != null && this.blockEntity.getLevel() != null && !this.blockEntity.getLevel().isClientSide()) {
         RecipeManager recipeManager = RecipeManagerAccess.get(this.blockEntity.getLevel());
         if (recipeManager != null) {
            for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
               if (!(holder.value() instanceof CompositeSmeltingRecipe recipe)) {
                  continue;
               }
               boolean asPrimary = recipe.getPrimaryIngredient().test(item);
               boolean asSecondary = recipe.getSecondaryIngredient().test(item);
               if (asPrimary && !asSecondary) {
                  if (this.moveItemStackTo(item, 0, 1, false)) {
                     return true;
                  }
                  return this.moveItemStackTo(item, 1, 2, false);
               }
               if (asSecondary && !asPrimary) {
                  if (this.moveItemStackTo(item, 1, 2, false)) {
                     return true;
                  }
                  return this.moveItemStackTo(item, 0, 1, false);
               }
            }
         }
      }
      return this.moveItemStackTo(item, 0, 2, false);
   }

   public boolean stillValid(Player pPlayer) {
      if (pPlayer.level().isClientSide()) {
         return true;
      }
      return this.blockEntity instanceof BrickKilnBlockEntity kiln
            && kiln.getLevel() != null
            && kiln.getBlockState().is(BlockRegistry.BRICK_KILN)
            && kiln.getLevel().getBlockEntity(kiln.getBlockPos()) == kiln
         && stillValid(ContainerLevelAccess.create(kiln.getLevel(), kiln.getBlockPos()), pPlayer, BlockRegistry.BRICK_KILN);
   }

   public static boolean shouldResolveBlockEntity(boolean clientSide) {
      return !clientSide;
   }

   public boolean isLit() {
      return this.data.get(0) > 0;
   }

   public int getBurnProgress() {
      int i = this.data.get(2);
      int j = this.data.get(3);
      return j != 0 && i != 0 ? i * 24 / j : 0;
   }

   public int getLitProgress() {
      int i = this.data.get(1);
      if (i == 0) {
         i = 200;
      }

      return this.data.get(0) * 13 / i;
   }

   static class FuelSlot extends SlotItemHandler {
      private final Level level;

      public FuelSlot(Level level, SlottedStackStorage itemHandler, int index, int xPosition, int yPosition) {
         super(itemHandler, index, xPosition, yPosition);
         this.level = level;
      }

      public boolean mayPlace(@Nonnull ItemStack stack) {
         return this.level != null && this.level.fuelValues().isFuel(stack);
      }
   }

   static class IngredientSlot extends SlotItemHandler {
      public IngredientSlot(SlottedStackStorage itemHandler, int index, int xPosition, int yPosition) {
         super(itemHandler, index, xPosition, yPosition);
      }
   }

   class OutputSlot extends SlotItemHandler {
      private int removeCount;

      public OutputSlot(SlottedStackStorage itemHandler, int index, int xPosition, int yPosition) {
         super(itemHandler, index, xPosition, yPosition);
      }

      @Override
      public boolean mayPlace(@Nonnull ItemStack stack) { return false; }

      @Override
      public ItemStack remove(int amount) {
         ItemStack removed = super.remove(amount);
         this.removeCount += removed.getCount();
         return removed;
      }

      @Override
      public void onTake(Player player, ItemStack stack) {
         this.checkTakeAchievements(stack);
         super.onTake(player, stack);
      }

      @Override
      protected void onQuickCraft(ItemStack stack, int amount) {
         this.removeCount += amount;
         this.checkTakeAchievements(stack);
      }

      @Override
      protected void checkTakeAchievements(ItemStack stack) {
         if (this.removeCount > 0) {
            stack.onCraftedBy(BrickKilnMenu.this.playerEntity, this.removeCount);
            if (BrickKilnMenu.this.playerEntity instanceof net.minecraft.server.level.ServerPlayer player
                  && BrickKilnMenu.this.blockEntity instanceof com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity kiln) {
               kiln.awardUsedRecipesAndPopExperience(player);
            }
            this.removeCount = 0;
         }
      }
   }
}
