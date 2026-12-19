package com.voxelutopia.ultramarine.world.block.menu;

import com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.MenuTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import com.voxelutopia.ultramarine.data.storage.SlotItemHandler;
import com.voxelutopia.ultramarine.data.storage.SlottedStackStorage;
import com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity;
import javax.annotation.Nonnull;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.SimpleContainer;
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
        this(pId, pos, inventory, null, new SimpleContainerData(4));
    }

    public BrickKilnMenu(int id, BlockPos pos, Inventory inventory, SlottedStackStorage container, ContainerData containerData) {
        super(MenuTypeRegistry.BRICK_KILN.get(), id);
        this.playerEntity = inventory.player;
        this.blockEntity = this.playerEntity.getCommandSenderWorld().getBlockEntity(pos);

        this.data = containerData;
        if (container == null) {
            clientSlots().forEach(this::addSlot);
        } else {
            this.addSlot(new BrickKilnMenu.IngredientSlot(container, 0, 46, 17));
            this.addSlot(new BrickKilnMenu.IngredientSlot(container, 1, 66, 17));
            this.addSlot(new BrickKilnMenu.FuelSlot(container, 2, 56, 53));
            this.addSlot(new BrickKilnMenu.OutputSlot(container, 3, 116, 35));
        }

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

    static java.util.List<Slot> clientSlots() {
        SimpleContainer inventory = new SimpleContainer(INV_SLOT_START);
        return java.util.List.of(
            new Slot(inventory, SLOT_INPUT_PRIMARY, 46, 17),
            new Slot(inventory, SLOT_INPUT_SECONDARY, 66, 17),
            new Slot(inventory, SLOT_FUEL, 56, 53) {
                @Override
                public boolean mayPlace(@Nonnull ItemStack stack) {
                    return isFuel(stack);
                }
            },
            new Slot(inventory, SLOT_RESULT, 116, 35) {
                @Override
                public boolean mayPlace(@Nonnull ItemStack stack) {
                    return false;
                }
            }
        );
    }

    @Override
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
                } else if (isFuel(slotItem)) {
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

            if (!pPlayer.level.isClientSide && this.blockEntity instanceof BrickKilnBlockEntity kiln) {
                for (int i = 0; i < INV_SLOT_START; i++) {
                    kiln.setStackInSlot(i, this.slots.get(i).getItem().copy());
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
        var level = this.playerEntity.getCommandSenderWorld();
        return level.getRecipeManager()
            .getAllRecipesFor(RecipeTypeRegistry.COMPOSITE_SMELTING.get())
            .stream()
            .anyMatch(recipe -> recipe.partialMatch(new SimpleContainer(new ItemStack[]{item}), level));
    }

    private boolean tryInsertIngredient(ItemStack item) {
        boolean primary = false;
        boolean secondary = false;
        ItemStack left = this.slots.get(SLOT_INPUT_PRIMARY).getItem();
        ItemStack right = this.slots.get(SLOT_INPUT_SECONDARY).getItem();
        var level = this.playerEntity.getCommandSenderWorld();
        for (CompositeSmeltingRecipe recipe : level.getRecipeManager().getAllRecipesFor(RecipeTypeRegistry.COMPOSITE_SMELTING.get())) {
            // These versions also allow a reversed pair when the other ingredient is already present.
            if (recipe.getPrimaryIngredient().test(item)) {
                primary = true;
                secondary |= !left.isEmpty() && recipe.getSecondaryIngredient().test(left);
            }
            if (recipe.getSecondaryIngredient().test(item)) {
                secondary = true;
                primary |= !right.isEmpty() && recipe.getPrimaryIngredient().test(right);
            }
            if (primary && secondary) {
                break;
            }
        }
        return (primary && this.moveItemStackTo(item, SLOT_INPUT_PRIMARY, SLOT_INPUT_PRIMARY + 1, false))
                || (secondary && this.moveItemStackTo(item, SLOT_INPUT_SECONDARY, SLOT_INPUT_SECONDARY + 1, false));
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return this.blockEntity != null && this.blockEntity.getLevel() != null
            ? stillValid(
                ContainerLevelAccess.create(this.blockEntity.getLevel(), this.blockEntity.getBlockPos()), this.playerEntity, BlockRegistry.BRICK_KILN.get()
            )
            : false;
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

    private static boolean isFuel(@NotNull ItemStack stack) {
        return FuelRegistry.INSTANCE.get(stack.getItem()) != null;
    }

    static class FuelSlot extends SlotItemHandler {
        public FuelSlot(SlottedStackStorage itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
        }

        @Override
        public boolean mayPlace(@Nonnull ItemStack stack) {
            return BrickKilnMenu.isFuel(stack);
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
        public boolean mayPlace(@Nonnull ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            this.checkTakeAchievements(stack);
            super.onTake(player, stack);
        }

        @Override
        public ItemStack remove(int amount) {
            ItemStack removed = super.remove(amount);
            this.removeCount += removed.getCount();
            return removed;
        }

        @Override
        protected void onQuickCraft(ItemStack stack, int amount) {
            this.removeCount += amount;
            this.checkTakeAchievements(stack);
        }

        @Override
        protected void checkTakeAchievements(ItemStack stack) {
            if (this.removeCount > 0) {
                stack.onCraftedBy(BrickKilnMenu.this.playerEntity.level, BrickKilnMenu.this.playerEntity, this.removeCount);
                if (BrickKilnMenu.this.playerEntity instanceof ServerPlayer serverPlayer) {
                    BrickKilnMenu.this.awardKilnExperience(serverPlayer);
                }
                this.removeCount = 0;
            }
        }
    }

    private void awardKilnExperience(ServerPlayer player) {
        if (this.blockEntity instanceof BrickKilnBlockEntity kiln) {
            kiln.awardUsedRecipesAndPopExperience(player);
        }
    }
}
