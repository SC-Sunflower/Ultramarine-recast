package com.voxelutopia.ultramarine.world.block.menu;

import com.voxelutopia.ultramarine.Ultramarine;
import com.voxelutopia.ultramarine.data.ModItemTags;
import com.voxelutopia.ultramarine.data.RecipeManagerAccess;
import com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.MenuTypeRegistry;
import com.voxelutopia.ultramarine.data.storage.ItemStackHandler;
import com.voxelutopia.ultramarine.data.storage.SlotItemHandler;
import com.voxelutopia.ultramarine.data.storage.SlottedStackStorage;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ChiselTableMenu extends AbstractContainerMenu {
    public static final int SLOT_MATERIAL = 0;
    public static final int SLOT_TEMPLATE = 1;
    public static final int SLOT_COLOR_START = 2;
    public static final int SLOT_COLOR_END = 6;
    public static final int SLOT_RESULT = 6;
    private static final int INV_SLOT_START = 7;
    private static final int INV_SLOT_END = 34;
    private static final int USE_ROW_SLOT_START = 34;
    private static final int USE_ROW_SLOT_END = 43;
    private static final Predicate<ItemStack> IS_WOOD = i -> i.is(ItemTags.LOGS) || i.is(ItemTags.WOOL) || i.is(ModItemTags.POLISHED_PLANKS);
    private static final Predicate<ItemStack> IS_TEMPLATE = i -> i.is(ModItemTags.CHISEL_TEMPLATES);
    private static final Predicate<ItemStack> IS_COLOR = i -> i.is(ModItemTags.COMMON_DYES) || i.is(ModItemTags.DYE_POWDER);
    private final ContainerLevelAccess access;
    private final Player player;
    private final ChiselInput crafting = new ChiselInput();
    private final ItemStackHandler result = new ItemStackHandler(1);

    private final ItemStack[] lastRecipeInputs = new ItemStack[SLOT_COLOR_END];
    private boolean batchingInputUpdates;

    public ChiselTableMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public ChiselTableMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(MenuTypeRegistry.CHISEL_TABLE.get(), id);

        this.access = access;
        this.player = inventory.player;
        for (int input = 0; input < this.lastRecipeInputs.length; input++) {
            this.lastRecipeInputs[input] = ItemStack.EMPTY;
        }
        this.addSlot(new ChiselTableMenu.MaterialSlot(this.crafting, 0, 26, 25));
        this.addSlot(new ChiselTableMenu.TemplateSlot(this.crafting, 1, 53, 25));
        int i = 2;

        for (int j = 0; i < 6; j++) {
            this.addSlot(new ChiselTableMenu.DyeSlot(this.crafting, i, 26 + j * 18, 52));
            i++;
        }

        this.addSlot(new ChiselTableMenu.OutputSlot(this.result, 0, 130, 34));

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(inventory, c + r * 9 + 9, 8 + c * 18, 84 + r * 18, Slot.Section.INVENTORY));
            }
        }

        for (int k = 0; k < 9; k++) {
            this.addSlot(new Slot(inventory, k, 8 + k * 18, 142, Slot.Section.HOTBAR));
        }
    }

    public void slotsChanged(SlotItemHandler slot) {
        if (this.batchingInputUpdates) {
            return;
        }
        if ((slot.getItemHandler() == this.crafting || slot.getItemHandler() == this.result) && this.recipeInputsChanged()) {
            this.createResult();
        }
        this.broadcastChanges();
    }

    private boolean recipeInputsChanged() {
        boolean changed = false;
        for (int i = 0; i < this.crafting.getSlotCount(); i++) {
            ItemStack current = this.crafting.getStackInSlot(i);

            ItemStack snapshot = current.isEmpty() ? ItemStack.EMPTY : current.copyWithCount(1);
            if (!ItemStack.matches(this.lastRecipeInputs[i], snapshot)) {
                this.lastRecipeInputs[i] = snapshot;
                changed = true;
            }
        }
        return changed;
    }

    public void createResult() {
        Level level = this.player.level();
        if (level.isClientSide()) {

            return;
        }
        RecipeManager recipeManager = RecipeManagerAccess.get(level);
        if (recipeManager == null) {
            return;
        }
        RecipeInput input = this.crafting;
        List<RecipeHolder<ChiselTableRecipe>> list = recipeManager.getRecipes().stream()
                .filter(holder -> holder.value() instanceof ChiselTableRecipe)
                .map(holder -> (RecipeHolder<ChiselTableRecipe>) holder)
                .filter(holder -> holder.value().matches(input, level)).toList();
        if (list.size() > 1) {
            Ultramarine.LOGGER.warn("Duplicate chisel table recipe: ");
            list.forEach(recipe -> Ultramarine.LOGGER.warn(recipe.id().identifier().getPath()));
        }

        if (list.isEmpty()) {
            if (!this.result.getStackInSlot(0).isEmpty()) {
                this.result.setStackInSlot(0, ItemStack.EMPTY);
            }
        } else {
            ChiselTableRecipe recipe = (ChiselTableRecipe)list.get(0).value();
            ItemStack resultItemStack = recipe.assemble(input);
            if (!ItemStack.matches(this.result.getStackInSlot(0), resultItemStack)) {
                this.result.setStackInSlot(0, resultItemStack);
            }
        }

        this.broadcastChanges();
    }

    protected void onTake(Player player, ItemStack itemStack, SlotItemHandler slot) {
        this.batchingInputUpdates = true;
        try {
            for (int i = 0; i < 6; i++) {
                ItemStack item = this.crafting.getStackInSlot(i);
                if (item.isEmpty()) {
                    continue;
                }

                if (i != 1) {
                    this.crafting.setStackInSlot(i, item.copyWithCount(item.getCount() - 1));
                }
            }
        } finally {
            this.batchingInputUpdates = false;
        }
        this.recipeInputsChanged();
        this.createResult();
        this.broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = (Slot)this.slots.get(pIndex);
        if (slot.hasItem()) {
            ItemStack slotItem = slot.getItem();
            itemstack = slotItem.copy();
            if (pIndex == 6) {
                if (!this.canFitResultInPlayerInventory(slotItem)) {
                    return ItemStack.EMPTY;
                }
                slotItem.onCraftedBy(pPlayer, slotItem.getCount());
                if (!this.moveItemStackTo(slotItem, 7, 43, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickCraft(slotItem, itemstack);
            } else if (pIndex > 6) {
                if (IS_WOOD.test(slotItem)) {
                    if (!this.moveItemStackTo(slotItem, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (IS_TEMPLATE.test(slotItem)) {
                    if (!this.moveItemStackTo(slotItem, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (IS_COLOR.test(slotItem)) {
                    if (!this.moveItemStackTo(slotItem, 2, 6, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (pIndex < 34) {
                    if (!this.moveItemStackTo(slotItem, 34, 43, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (pIndex < 43 && !this.moveItemStackTo(slotItem, 7, 34, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(slotItem, 7, 43, false)) {
                return ItemStack.EMPTY;
            }

            if (slotItem.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            }

            slot.setChanged();
            if (slotItem.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(pPlayer, slotItem);
            if (pIndex != SLOT_RESULT) {
                this.broadcastChanges();
            }
        }

        return itemstack;
    }

    private boolean canFitResultInPlayerInventory(ItemStack stack) {
        int remaining = stack.getCount();
        for (int i = INV_SLOT_START; i < USE_ROW_SLOT_END && remaining > 0; i++) {
            Slot target = this.slots.get(i);
            if (!target.mayPlace(stack)) {
                continue;
            }
            ItemStack existing = target.getItem();
            if (existing.isEmpty()) {
                remaining -= target.getMaxStackSize(stack);
            } else if (ItemStack.isSameItemSameComponents(existing, stack)) {
                remaining -= Math.max(0, target.getMaxStackSize(stack) - existing.getCount());
            }
        }
        return remaining <= 0;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack pStack, Slot pSlot) {
        return (!(pSlot instanceof SlotItemHandler handler) || handler.getItemHandler() != this.result) && super.canTakeItemForPickAll(pStack, pSlot);
    }

    @Override
    public void removed(Player pPlayer) {
        super.removed(pPlayer);
        this.access.execute((level, blockPos) -> this.clearContainer(pPlayer, this.wrapIngredients()));
    }

    private Container wrapIngredients() {
        SimpleContainer container = new SimpleContainer(6);

        for (int i = 0; i < 6; i++) {
            container.setItem(i, this.crafting.getStackInSlot(i));
        }

        return container;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return stillValid(this.access, pPlayer, BlockRegistry.CHISEL_TABLE.get());
    }

    // CraftingInput trims empty rows and columns, shifting the fixed material and template slots.
    static final class ChiselInput extends ItemStackHandler implements RecipeInput {
        ChiselInput() {
            super(SLOT_COLOR_END);
        }

        @Override
        public ItemStack getItem(int slot) {
            return getStackInSlot(slot);
        }

        @Override
        public int size() {
            return getSlotCount();
        }
    }

    class DyeSlot extends ChiselTableMenu.IngredientSlot {
        public DyeSlot(SlottedStackStorage itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
        }

        @Override
        public boolean mayPlace(@Nonnull ItemStack stack) {
            return ChiselTableMenu.IS_COLOR.test(stack);
        }
    }

    class IngredientSlot extends SlotItemHandler {
        public IngredientSlot(SlottedStackStorage itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition, index == 1 ? Slot.Section.SECOND_INPUT : Slot.Section.INPUT);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            ChiselTableMenu.this.slotsChanged(this);
        }
    }

    class MaterialSlot extends ChiselTableMenu.IngredientSlot {
        public MaterialSlot(SlottedStackStorage itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
        }

        @Override
        public boolean mayPlace(@Nonnull ItemStack stack) {
            return ChiselTableMenu.IS_WOOD.test(stack);
        }
    }

    class OutputSlot extends SlotItemHandler {
        public OutputSlot(SlottedStackStorage itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition, Slot.Section.RESULT);
        }

        @Override
        public boolean mayPlace(@Nonnull ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player pPlayer, ItemStack pStack) {
            super.onTake(pPlayer, pStack);
            ChiselTableMenu.this.onTake(pPlayer, pStack, this);
        }

        @Override
        public void onQuickCraft(@NotNull ItemStack oldStackIn, @NotNull ItemStack newStackIn) {
            int i = newStackIn.getCount() - oldStackIn.getCount();
            if (i > 0) {
                this.onQuickCraft(newStackIn, i);
            }
        }
    }

    class TemplateSlot extends ChiselTableMenu.IngredientSlot {
        public TemplateSlot(SlottedStackStorage itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
        }

        @Override
        public boolean mayPlace(@Nonnull ItemStack stack) {
            return ChiselTableMenu.IS_TEMPLATE.test(stack);
        }
    }
}
