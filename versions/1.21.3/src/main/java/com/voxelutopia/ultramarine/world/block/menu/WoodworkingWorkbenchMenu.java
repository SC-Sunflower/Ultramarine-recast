package com.voxelutopia.ultramarine.world.block.menu;

import com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe;
import com.voxelutopia.ultramarine.data.RecipeManagerAccess;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.MenuTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.SoundRegistry;
import com.voxelutopia.ultramarine.data.storage.ItemHandlerHelper;
import com.voxelutopia.ultramarine.network.WoodworkingRecipesS2CPayload;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.SimpleContainer;
import org.jetbrains.annotations.NotNull;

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
    private final List<Ingredient> clientInputs;
    private List<RecipeHolder<WoodworkingRecipe>> recipes = List.of();
    private List<ItemStack> clientResults = List.of();
    private List<ResourceLocation> clientRecipeIds = List.of();
    private final WoodworkingMenuSession session = new WoodworkingMenuSession();
    private long clientRevision;
    private ItemStack pendingInput = ItemStack.EMPTY;
    private List<ItemStack> pendingResults = List.of();
    private List<ResourceLocation> pendingRecipeIds = List.of();
    private long pendingRevision;
    private ItemStack input = ItemStack.EMPTY;
    final Slot inputSlot;
    final Slot resultSlot;
    Runnable slotUpdateListener = () -> {
    };
    public final Container container = new SimpleContainer(1) {
        public void setChanged() {
            super.setChanged();
            WoodworkingWorkbenchMenu.this.slotsChanged(this);
            WoodworkingWorkbenchMenu.this.slotUpdateListener.run();
        }
    };
    final ResultContainer resultContainer = new ResultContainer();
    private long lastSoundTime;

    public WoodworkingWorkbenchMenu(int id, Inventory inventory, List<Ingredient> inputs) {
        this(id, inventory, ContainerLevelAccess.NULL, inputs);
    }

    public WoodworkingWorkbenchMenu(int id, Inventory inventory, ContainerLevelAccess levelAccess) {
        this(id, inventory, levelAccess, List.of());
    }

    private WoodworkingWorkbenchMenu(int id, Inventory inventory, ContainerLevelAccess levelAccess, List<Ingredient> inputs) {
        super(MenuTypeRegistry.WOODWORKING_WORKBENCH.get(), id);
        this.clientInputs = inputs;
        this.access = levelAccess;
        this.level = inventory.player.level();
        this.player = inventory.player;
        this.inputSlot = this.addSlot(new Slot(this.container, INPUT_SLOT, 20, 33));
        this.resultSlot = this.addSlot(new Slot(this.resultContainer, RESULT_SLOT, 143, 33) {
            @Override
            public boolean mayPickup(Player player) {
                return WoodworkingWorkbenchMenu.this.isCurrentRecipeValid();
            }

            @Override
            public boolean mayPlace(@NotNull ItemStack itemStack) {
                return false;
            }

            @Override
            public void onTake(@NotNull Player player, @NotNull ItemStack itemStack) {
                ItemStack remainder = WoodworkingWorkbenchMenu.this.resultContainer.removeItemNoUpdate(1);
                ItemHandlerHelper.giveItemToPlayer(player, remainder);
                itemStack.onCraftedBy(player.level(), player, itemStack.getCount());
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

        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for (int k = 0; k < 9; ++k) {
            this.addSlot(new Slot(inventory, k, 8 + k * 18, 142));
        }

        this.addDataSlot(this.selectedRecipeIndex);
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
            return index >= 0 && index < this.clientResults.size()
                    ? this.clientResults.get(index).copy()
                    : ItemStack.EMPTY;
        }
        return index >= 0 && index < this.recipes.size()
                ? this.recipes.get(index).value().getResultItem(this.level.registryAccess())
                : ItemStack.EMPTY;
    }

    public void receiveRecipes(int menuId, long revision, ItemStack input, List<ItemStack> results, List<ResourceLocation> ids) {
        long latestRevision = Math.max(this.clientRevision, this.pendingRevision);
        if (!this.level.isClientSide()
                || !WoodworkingMenuSession.accepts(this.containerId, menuId, revision, latestRevision)
                || results.size() != ids.size()) {
            return;
        }
        this.pendingInput = input.copy();
        this.pendingResults = results.stream().map(ItemStack::copy).toList();
        this.pendingRecipeIds = List.copyOf(ids);
        this.pendingRevision = revision;
        if (!WoodworkingMenuSession.matchesInput(this.pendingInput, this.inputSlot.getItem())) {
            this.clientResults = List.of();
            this.clientRecipeIds = List.of();
            this.selectedRecipeIndex.set(-1);
            this.resultSlot.set(ItemStack.EMPTY);
            this.slotUpdateListener.run();
        }
        this.applyPendingRecipes();
    }

    private void applyPendingRecipes() {
        if (!this.level.isClientSide()
                || this.pendingRevision == 0
                || !WoodworkingMenuSession.matchesInput(this.pendingInput, this.inputSlot.getItem())) {
            return;
        }
        // A reload can move the selected recipe without changing its result stack.
        int selected = this.selectedRecipeIndex.get();
        if (this.isValidRecipeIndex(selected)) {
            this.selectedRecipeIndex.set(this.pendingRecipeIds.indexOf(this.clientRecipeIds.get(selected)));
        }
        this.clientRevision = this.pendingRevision;
        this.clientResults = this.pendingResults;
        this.clientRecipeIds = this.pendingRecipeIds;
        this.pendingInput = ItemStack.EMPTY;
        this.pendingResults = List.of();
        this.pendingRecipeIds = List.of();
        this.pendingRevision = 0;
        if (selected >= 0) {
            this.setupResultSlot();
        }
        this.slotUpdateListener.run();
    }
    public boolean hasInputItem() {
        return this.inputSlot.hasItem() && this.getNumRecipes() > 0;
    }

    @Override
    public boolean stillValid(@NotNull Player pPlayer) {
        return stillValid(this.access, pPlayer, BlockRegistry.WOODWORKING_WORKBENCH.get());
    }

    @Override
    public boolean clickMenuButton(@NotNull Player pPlayer, int pId) {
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
    public void slotsChanged(@NotNull Container pInventory) {
        ItemStack itemstack = this.inputSlot.getItem();
        if (!ItemStack.isSameItemSameComponents(itemstack, this.input)) {
            this.input = itemstack.copy();
            this.setupRecipeList(pInventory, itemstack);
        }
        this.applyPendingRecipes();
    }

    public void refreshRecipesAfterReload() {
        int selected = this.selectedRecipeIndex.get();
        var selectedId = this.isValidRecipeIndex(selected) ? this.recipes.get(selected).id() : null;
        this.setupRecipeList(this.container, this.inputSlot.getItem());
        if (selectedId != null) {
            for (int i = 0; i < this.recipes.size(); i++) {
                if (this.recipes.get(i).id().equals(selectedId)) {
                    this.selectedRecipeIndex.set(i);
                    break;
                }
            }
        }
        this.setupResultSlot();
    }

    private void setupRecipeList(Container pInventory, ItemStack pStack) {
        this.recipes = List.of();
        this.clientResults = WoodworkingMenuSession.retainClientCandidatesOnInputSync(this.level.isClientSide(), this.clientResults);
        this.clientRecipeIds = WoodworkingMenuSession.retainClientCandidatesOnInputSync(this.level.isClientSide(), this.clientRecipeIds);
        this.selectedRecipeIndex.set(-1);
        this.resultSlot.set(ItemStack.EMPTY);
        if (this.level.isClientSide()) {
            if (this.pendingRevision == 0
                    || !WoodworkingMenuSession.matchesInput(this.pendingInput, pStack)) {
                this.clientResults = List.of();
                this.clientRecipeIds = List.of();
            }
            return;
        }

        if (!pStack.isEmpty()) {
            var recipeManager = RecipeManagerAccess.get(this.level);
            if (recipeManager != null) {
                SingleRecipeInput input = new SingleRecipeInput(pStack);
                this.recipes = recipeManager.getRecipes().stream()
                        .filter(holder -> holder.value() instanceof WoodworkingRecipe recipe
                                && recipe.matches(input, this.level))
                        .map(holder -> (RecipeHolder<WoodworkingRecipe>) holder)
                        .toList();
            }
        }

        if (this.player instanceof ServerPlayer serverPlayer) {
            List<ItemStack> results = this.recipes.stream()
                    .map(holder -> holder.value().getResultItem(this.level.registryAccess()))
                    .toList();
            List<ResourceLocation> ids = this.recipes.stream()
                    .map(holder -> holder.id().location())
                    .toList();
            ServerPlayNetworking.send(serverPlayer, new WoodworkingRecipesS2CPayload(
                    this.containerId, this.session.nextRevision(), pStack.copy(), results, ids));
        }
    }

    void setupResultSlot() {
        if (this.getNumRecipes() > 0 && this.isValidRecipeIndex(this.selectedRecipeIndex.get())) {
            if (this.level.isClientSide()) {
                this.resultSlot.set(this.clientResults.get(this.selectedRecipeIndex.get()).copy());
            } else {
                RecipeHolder<WoodworkingRecipe> woodworkingRecipe = this.recipes.get(this.selectedRecipeIndex.get());
                this.resultContainer.setRecipeUsed(woodworkingRecipe);
                this.resultSlot.set(woodworkingRecipe.value().assemble(
                        new SingleRecipeInput(this.container.getItem(0)), this.level.registryAccess()));
            }
        } else {
            this.resultSlot.set(ItemStack.EMPTY);
        }

        this.broadcastChanges();
    }

    private boolean isCurrentRecipeValid() {
        if (this.level.isClientSide()) {
            return true;
        }
        if (!this.isValidRecipeIndex(this.selectedRecipeIndex.get())) {
            return false;
        }
        var recipeManager = RecipeManagerAccess.get(this.level);
        if (recipeManager == null) {
            return false;
        }
        RecipeHolder<WoodworkingRecipe> selected = this.recipes.get(this.selectedRecipeIndex.get());
        SingleRecipeInput currentInput = new SingleRecipeInput(this.inputSlot.getItem());
        ItemStack preview = this.resultSlot.getItem();
        return recipeManager.getRecipes().stream()
                .filter(holder -> holder.id().equals(selected.id()))
                .filter(holder -> holder.value() instanceof WoodworkingRecipe)
                .map(holder -> (RecipeHolder<WoodworkingRecipe>) holder)
                .anyMatch(holder -> holder.value().matches(currentInput, this.level)
                        && WoodworkingMenuSession.matchesPreview(
                                holder.value().assemble(currentInput, this.level.registryAccess()), preview));
    }

    @Override
    public @NotNull MenuType<?> getType() {
        return MenuTypeRegistry.WOODWORKING_WORKBENCH.get();
    }

    public void registerUpdateListener(Runnable pListener) {
        this.slotUpdateListener = pListener;
    }

    @Override
    public boolean canTakeItemForPickAll(@NotNull ItemStack pStack, Slot pSlot) {
        return pSlot.container != this.resultContainer && super.canTakeItemForPickAll(pStack, pSlot);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player pPlayer, int pIndex) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(pIndex);
        if (slot.hasItem()) {
            ItemStack slotItem = slot.getItem();
            Item item = slotItem.getItem();
            itemstack = slotItem.copy();
            if (pIndex == RESULT_SLOT) {
                if (!this.isCurrentRecipeValid()) {
                    return ItemStack.EMPTY;
                }
                if (!canFitResultInInventory(slotItem, this.slots, INV_SLOT_START, USE_ROW_SLOT_END)) {
                    return ItemStack.EMPTY;
                }
                item.onCraftedBy(slotItem, pPlayer.level(), pPlayer);
                if (!this.moveItemStackTo(slotItem, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickCraft(slotItem, itemstack);
            } else if (pIndex == INPUT_SLOT) {
                if (!this.moveItemStackTo(slotItem, INV_SLOT_START, USE_ROW_SLOT_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (this.canQuickMoveInput(slotItem)) {
                if (!this.moveItemStackTo(slotItem, INPUT_SLOT, INPUT_SLOT + 1, false)) {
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

    private boolean canQuickMoveInput(ItemStack stack) {
        if (this.level.isClientSide()) {
            return WoodworkingMenuSession.shouldQuickMoveInput(this.clientInputs, stack);
        }
        var recipeManager = RecipeManagerAccess.get(this.level);
        if (recipeManager == null) {
            return false;
        }
        SingleRecipeInput input = new SingleRecipeInput(stack);
        return recipeManager.getRecipes().stream()
                .anyMatch(holder -> holder.value() instanceof WoodworkingRecipe recipe
                        && recipe.matches(input, this.level));
    }
    static boolean canFitResultInInventory(ItemStack stack, List<Slot> slots, int start, int end) {
        int remaining = stack.getCount();
        for (int i = start; i < end && remaining > 0; i++) {
            Slot target = slots.get(i);
            if (!target.mayPlace(stack)) continue;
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
    public void removed(@NotNull Player pPlayer) {
        super.removed(pPlayer);
        this.resultContainer.removeItemNoUpdate(1);
        this.access.execute((p_40313_, p_40314_) -> {
            this.clearContainer(pPlayer, this.container);
        });
    }
}
