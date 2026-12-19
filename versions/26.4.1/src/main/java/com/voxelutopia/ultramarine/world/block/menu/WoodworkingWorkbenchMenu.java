package com.voxelutopia.ultramarine.world.block.menu;

import com.google.common.collect.Lists;
import com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe;
import com.voxelutopia.ultramarine.data.RecipeManagerAccess;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.MenuTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.SoundRegistry;
import com.voxelutopia.ultramarine.data.storage.ItemHandlerHelper;
import com.voxelutopia.ultramarine.network.WoodworkingRecipesS2CPayload;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.SimpleContainer;

public class WoodworkingWorkbenchMenu extends AbstractContainerMenu {
    public static final int INPUT_SLOT = 0;
    public static final int RESULT_SLOT = 1;
    private static final int INV_SLOT_START = 2;
    private static final int INV_SLOT_END = 29;
    private static final int USE_ROW_SLOT_START = 29;
    private static final int USE_ROW_SLOT_END = 38;
    private final ContainerLevelAccess access;
    private final DataSlot selectedRecipeIndex = DataSlot.standalone();
    private final Level level;
    private final Player player;

    private List<RecipeHolder<WoodworkingRecipe>> recipes = Lists.newArrayList();

    private List<ItemStack> clientResults = List.of();
    private List<Identifier> clientRecipeIds = List.of();
    private ItemStack input = ItemStack.EMPTY;
    final Slot inputSlot;
    final Slot resultSlot;
    Runnable slotUpdateListener = () -> {};
    public final Container container = new SimpleContainer(1) {
        public void setChanged() {
            super.setChanged();
            WoodworkingWorkbenchMenu.this.slotsChanged(this);
            WoodworkingWorkbenchMenu.this.slotUpdateListener.run();
        }
    };
    final ResultContainer resultContainer = new ResultContainer();
    private final WoodworkingMenuSession session = new WoodworkingMenuSession();
    private RecipeManager lastRecipeManager;
    private long clientRevision;
    private long lastSoundTime;

    public WoodworkingWorkbenchMenu(int pId, Inventory inventory) {
        this(pId, inventory, ContainerLevelAccess.NULL);
    }

    public WoodworkingWorkbenchMenu(int id, Inventory inventory, ContainerLevelAccess levelAccess) {
        super(MenuTypeRegistry.WOODWORKING_WORKBENCH.get(), id);
        this.access = levelAccess;
        this.level = inventory.player.level();
        this.player = inventory.player;
        this.inputSlot = this.addSlot(new Slot(this.container, 0, 20, 33, Slot.Section.INPUT));
        this.resultSlot = this.addSlot(new Slot(this.resultContainer, 1, 143, 33, Slot.Section.RESULT) {
            @Override
            public boolean mayPickup(Player player) {
                return WoodworkingWorkbenchMenu.this.isCurrentRecipeValid();
            }

            @Override
            public boolean mayPlace(ItemStack itemStack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack itemStack) {

                ItemStack remainder = WoodworkingWorkbenchMenu.this.resultContainer.removeItemNoUpdate(1);
                ItemHandlerHelper.giveItemToPlayer(player, remainder);
                itemStack.onCraftedBy(player, itemStack.getCount());
                WoodworkingWorkbenchMenu.this.resultContainer.awardUsedRecipes(player, List.of(itemStack));
                ItemStack itemstack = WoodworkingWorkbenchMenu.this.inputSlot.remove(1);
                if (!itemstack.isEmpty()) {
                    WoodworkingWorkbenchMenu.this.setupResultSlot();
                }

                super.onTake(player, itemStack);
                levelAccess.execute((level, pos) -> {
                    long l = level.getGameTime();
                    if (WoodworkingWorkbenchMenu.this.lastSoundTime != l) {
                        level.playSound(null, pos, SoundRegistry.WOODWORK.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                        WoodworkingWorkbenchMenu.this.lastSoundTime = l;
                    }
                });
            }
        });

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18, Slot.Section.INVENTORY));
            }
        }

        for (int k = 0; k < 9; k++) {
            this.addSlot(new Slot(inventory, k, 8 + k * 18, 142, Slot.Section.HOTBAR));
        }

        this.addDataSlot(this.selectedRecipeIndex);
    }

    @Override
    public void broadcastChanges() {
        this.refreshRecipesAfterReload();
        super.broadcastChanges();
    }

    private void refreshRecipesAfterReload() {
        if (this.level.isClientSide()) {
            return;
        }
        RecipeManager manager = RecipeManagerAccess.get(this.level);
        if (manager == null || manager == this.lastRecipeManager) {
            return;
        }
        Identifier selectedId = this.isValidRecipeIndex(this.selectedRecipeIndex.get()) ? this.recipes.get(this.selectedRecipeIndex.get()).id().identifier() : null;
        this.setupRecipeList(this.container, this.inputSlot.getItem());
        if (selectedId != null) {
            for (int index = 0; index < this.recipes.size(); index++) {
                if (this.recipes.get(index).id().identifier().equals(selectedId)) {
                    this.selectedRecipeIndex.set(index);
                    break;
                }
            }
        }
        this.setupResultSlot();
    }

    public int getSelectedRecipeIndex() {
        return this.selectedRecipeIndex.get();
    }

    public List<RecipeHolder<WoodworkingRecipe>> getRecipes() {
        return this.recipes;
    }

    public int getNumRecipes() {
        return this.level.isClientSide() ? this.clientResults.size() : this.recipes.size();
    }

    public ItemStack getRecipeResult(int index) {
        if (this.level.isClientSide()) {
            return index >= 0 && index < this.clientResults.size() ? this.clientResults.get(index).copy() : ItemStack.EMPTY;
        }
        return index >= 0 && index < this.recipes.size() ? this.recipes.get(index).value().getResultStack() : ItemStack.EMPTY;
    }

    public boolean hasInputItem() {
        return this.inputSlot.hasItem() && this.getNumRecipes() > 0;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return stillValid(this.access, pPlayer, BlockRegistry.WOODWORKING_WORKBENCH.get());
    }

    @Override
    public boolean clickMenuButton(Player pPlayer, int pId) {
        if (this.isValidRecipeIndex(pId)) {
            this.selectedRecipeIndex.set(pId);
            this.setupResultSlot();
        }

        return true;
    }

    private boolean isValidRecipeIndex(int p_40335_) {
        return p_40335_ >= 0 && p_40335_ < this.getNumRecipes();
    }

    @Override
    public void slotsChanged(Container pInventory) {
        ItemStack itemstack = this.inputSlot.getItem();
        if (!itemstack.is(this.input.getItem())) {
            this.input = itemstack.copy();
            this.setupRecipeList(pInventory, itemstack);
        }
    }

    private void setupRecipeList(Container pInventory, ItemStack pStack) {
        this.recipes.clear();
        this.lastRecipeManager = this.level.isClientSide() ? null : RecipeManagerAccess.get(this.level);
        this.clientResults = WoodworkingMenuSession.retainClientCandidatesOnInputSync(this.level.isClientSide(), this.clientResults);
        this.clientRecipeIds = WoodworkingMenuSession.retainClientCandidatesOnInputSync(this.level.isClientSide(), this.clientRecipeIds);
        this.selectedRecipeIndex.set(-1);
        this.resultSlot.set(ItemStack.EMPTY);
        if (this.level.isClientSide()) {

            return;
        }

        if (!pStack.isEmpty()) {
            RecipeManager recipeManager = RecipeManagerAccess.get(this.level);
            if (recipeManager == null) {
                return;
            }
            SingleRecipeInput input = new SingleRecipeInput(pStack);
            this.recipes = recipeManager.getRecipes().stream()
                    .filter(holder -> holder.value() instanceof WoodworkingRecipe)
                    .map(holder -> (RecipeHolder<WoodworkingRecipe>)holder)
                    .filter(holder -> holder.value().matches(input, this.level))
                    .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        }

        if (this.player instanceof ServerPlayer serverPlayer) {
            List<ItemStack> results = this.recipes.stream().map(holder -> holder.value().getResultStack()).toList();
            List<Identifier> ids = this.recipes.stream().map(holder -> holder.id().identifier()).toList();
            ServerPlayNetworking.send(serverPlayer, new WoodworkingRecipesS2CPayload(this.containerId, this.session.nextRevision(), results, ids));
        }
    }

    public void receiveRecipes(int menuId, long revision, List<ItemStack> results, List<Identifier> ids) {
        if (!this.level.isClientSide()) {
            return;
        }
        if (!WoodworkingMenuSession.accepts(this.containerId, menuId, revision, this.clientRevision)
                || results.size() != ids.size()) {
            return;
        }
        // A reload can move the selected recipe without changing its result stack.
        int selected = this.selectedRecipeIndex.get();
        if (this.isValidRecipeIndex(selected)) {
            this.selectedRecipeIndex.set(ids.indexOf(this.clientRecipeIds.get(selected)));
        }
        this.clientRevision = revision;
        this.clientResults = results;
        this.clientRecipeIds = ids;
        if (selected >= 0) {
            this.setupResultSlot();
        }
        this.slotUpdateListener.run();
    }

    void setupResultSlot() {
        if (this.getNumRecipes() > 0 && this.isValidRecipeIndex(this.selectedRecipeIndex.get())) {
            if (this.level.isClientSide()) {
                this.resultSlot.set(this.clientResults.get(this.selectedRecipeIndex.get()).copy());
            } else {
                RecipeHolder<WoodworkingRecipe> holder = this.recipes.get(this.selectedRecipeIndex.get());
                this.resultContainer.setRecipeUsed(holder);
                this.resultSlot.set(holder.value().assemble(new SingleRecipeInput(this.container.getItem(0))));
            }
        } else {
            this.resultSlot.set(ItemStack.EMPTY);
        }

        this.broadcastChanges();
    }

    @Override
    public MenuType<?> getType() {
        return MenuTypeRegistry.WOODWORKING_WORKBENCH.get();
    }

    public void registerUpdateListener(Runnable pListener) {
        this.slotUpdateListener = pListener;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack pStack, Slot pSlot) {
        return pSlot.container != this.resultContainer && super.canTakeItemForPickAll(pStack, pSlot);
    }

    @Override
    public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = (Slot)this.slots.get(pIndex);
        if (slot.hasItem()) {
            ItemStack slotItem = slot.getItem();
            Item item = slotItem.getItem();
            itemstack = slotItem.copy();
            if (pIndex == 1) {
                if (!this.isCurrentRecipeValid()) {
                    return ItemStack.EMPTY;
                }
                if (!this.canFitResultInPlayerInventory(slotItem)) { return ItemStack.EMPTY; }
                if (!this.moveItemStackTo(slotItem, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickCraft(slotItem, itemstack);
            } else if (pIndex == 0) {
                if (!this.moveItemStackTo(slotItem, 2, 38, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.acceptsInput(slotItem)) {
                if (!this.moveItemStackTo(slotItem, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (pIndex >= 2 && pIndex < 29) {
                if (!this.moveItemStackTo(slotItem, 29, 38, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (pIndex >= 29 && pIndex < 38 && !this.moveItemStackTo(slotItem, 2, 29, false)) {
                return ItemStack.EMPTY;
            }

            if (slotItem.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            }

            slot.setChanged();
            if (slotItem.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(pPlayer, pIndex == RESULT_SLOT ? itemstack : slotItem);
            this.broadcastChanges();
        }

        return itemstack;
    }

    private boolean isCurrentRecipeValid() {
        if (this.level.isClientSide()) {
            return true;
        }
        if (!this.isValidRecipeIndex(this.selectedRecipeIndex.get())) {
            return false;
        }
        RecipeManager recipeManager = RecipeManagerAccess.get(this.level);
        if (recipeManager == null) {
            return false;
        }
        RecipeHolder<WoodworkingRecipe> selected = this.recipes.get(this.selectedRecipeIndex.get());
        SingleRecipeInput currentInput = new SingleRecipeInput(this.inputSlot.getItem());
        ItemStack preview = this.resultSlot.getItem();
        return recipeManager.getRecipes().stream()
                .filter(holder -> holder.id().equals(selected.id()))
                .filter(holder -> holder.value() instanceof WoodworkingRecipe)
                .map(holder -> (RecipeHolder<WoodworkingRecipe>)holder)
                .anyMatch(holder -> holder.value().matches(currentInput, this.level)
                        && WoodworkingMenuSession.matchesPreview(holder.value().assemble(currentInput), preview));
    }
    private boolean canFitResultInPlayerInventory(ItemStack stack) {
        int remaining = stack.getCount();
        for (int i = INV_SLOT_START; i < 38 && remaining > 0; i++) {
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

    private boolean acceptsInput(ItemStack stack) {
        if (this.level.isClientSide()) {
            return this.level.recipeAccess().getSynchronizedRecipes()
                    .getAllMatches(RecipeTypeRegistry.WOODWORKING.get(), new SingleRecipeInput(stack), this.level)
                    .findAny().isPresent();
        }
        RecipeManager recipeManager = RecipeManagerAccess.get(this.level);
        if (recipeManager == null) {
            return false;
        }
        return recipeManager.getRecipes().stream()
                .filter(holder -> holder.value() instanceof WoodworkingRecipe)
                .anyMatch(holder -> ((WoodworkingRecipe)holder.value()).matches(new SingleRecipeInput(stack), this.level));
    }

    @Override
    public void removed(Player pPlayer) {
        super.removed(pPlayer);
        this.resultContainer.removeItemNoUpdate(1);
        this.access.execute((p_40313_, p_40314_) -> this.clearContainer(pPlayer, this.container));
    }
}
