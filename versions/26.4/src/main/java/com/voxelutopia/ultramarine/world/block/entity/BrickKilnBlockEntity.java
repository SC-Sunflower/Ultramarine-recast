package com.voxelutopia.ultramarine.world.block.entity;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe;
import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import com.voxelutopia.ultramarine.data.storage.ItemStackHandler;
import com.voxelutopia.ultramarine.data.storage.RecipeWrapper;
import com.voxelutopia.ultramarine.data.storage.SlottedStackStorage;
import com.voxelutopia.ultramarine.Ultramarine;
import com.voxelutopia.ultramarine.world.block.menu.BrickKilnMenu;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.ParametersAreNonnullByDefault;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

@ParametersAreNonnullByDefault
public class BrickKilnBlockEntity extends BlockEntity implements ExtendedMenuProvider<BlockPos>, SlottedStackStorage {
    private static final ContextKeySet FUEL_LOOT_CONTEXT_PARAMS = new ContextKeySet.Builder()
        .required(LootContextParams.BLOCK_STATE)
        .required(LootContextParams.ORIGIN)
        .optional(LootContextParams.BLOCK_ENTITY)
        .build();
    public static final int SLOT_INPUT_PRIMARY = 0;
    public static final int SLOT_INPUT_SECONDARY = 1;
    public static final int SLOT_FUEL = 2;
    public static final int SLOT_RESULT = 3;
    public static final int DATA_LIT_TIME = 0;
    public static final int DATA_LIT_DURATION = 1;
    public static final int DATA_COOKING_PROGRESS = 2;
    public static final int DATA_COOKING_TOTAL_TIME = 3;
    public static final int NUM_DATA_VALUES = 4;
    public static final int NUM_SLOTS = 4;
    public static final int BURN_TIME_STANDARD = 200;
    public static final int BURN_COOL_SPEED = 2;
    private static final Component CONTAINER_TITLE = Component.translatable("container.brick_kiln");
    int litTime;
    int litDuration;
    int cookingProgress;
    int cookingTotalTime;
    private final ItemStackHandler ingredientsHandler = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            BrickKilnBlockEntity.this.setChanged();
        }
    };
    @Nullable
    private RecipeManager.CachedCheck<RecipeInput, CompositeSmeltingRecipe> recipeCheck;
    @Nullable
    private CompositeSmeltingRecipe cachedResultRecipe;
    private ItemStack cachedRecipeResult = ItemStack.EMPTY;
    @Nullable
    private CompositeSmeltingRecipe lastProgressRecipe;
    private boolean hasProgressRecipeSnapshot;
    @Nullable
    private ItemStack lastPrimaryInput;
    @Nullable
    private ItemStack lastSecondaryInput;
    private final ItemStackHandler fuelHandler = new ItemStackHandler(1) {
        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            return 0L;
        }

        @Override
        protected void onContentsChanged(int slot) {
            BrickKilnBlockEntity.this.setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemVariant resource, int amount) {
            ItemStack stack = resource.toStack(amount);
            return BrickKilnBlockEntity.this.getBurnTime(stack) > 0;
        }
    };
    private final StorageView<ItemVariant> fuelAutomationView = new StorageView<>() {
        private final StorageView<ItemVariant> delegate = BrickKilnBlockEntity.this.fuelHandler.getSlot(0);

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            return 0L;
        }

        @Override
        public boolean isResourceBlank() {
            return this.delegate.isResourceBlank();
        }

        @Override
        public ItemVariant getResource() {
            return this.delegate.getResource();
        }

        @Override
        public long getAmount() {
            return this.delegate.getAmount();
        }

        @Override
        public long getCapacity() {
            return this.delegate.getCapacity();
        }
    };
    private final Storage<ItemVariant> fuelInsertionStorage = new Storage<>() {
        @Override
        public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            return BrickKilnBlockEntity.this.fuelHandler.insert(resource, maxAmount, transaction);
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
            return 0L;
        }

        @Override
        public boolean supportsExtraction() {
            return false;
        }

        @Override
        public java.util.Iterator<StorageView<ItemVariant>> iterator() {
            return java.util.Collections.<StorageView<ItemVariant>>singleton(BrickKilnBlockEntity.this.fuelAutomationView).iterator();
        }
    };

    private final ItemStackHandler resultHandler = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            BrickKilnBlockEntity.this.setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemVariant resource, int count) {
            return false;
        }
    };
    protected final ContainerData dataAccess = new ContainerData() {
        public int get(int key) {
            return switch (key) {
                case 0 -> BrickKilnBlockEntity.this.litTime;
                case 1 -> BrickKilnBlockEntity.this.litDuration;
                case 2 -> BrickKilnBlockEntity.this.cookingProgress;
                case 3 -> BrickKilnBlockEntity.this.cookingTotalTime;
                default -> 0;
            };
        }

        @Override
        public void set(int key, int value) {
            switch (key) {
                case 0:
                    BrickKilnBlockEntity.this.litTime = value;
                    break;
                case 1:
                    BrickKilnBlockEntity.this.litDuration = value;
                    break;
                case 2:
                    BrickKilnBlockEntity.this.cookingProgress = value;
                    break;
                case 3:
                    BrickKilnBlockEntity.this.cookingTotalTime = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };
    private final Object2IntOpenHashMap<Identifier> recipesUsed = new Object2IntOpenHashMap<>();

    public BrickKilnBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityRegistry.BRICK_KILN.get(), blockPos, blockState);
    }

    public static void serverTick(ServerLevel pLevel, BlockPos pPos, BlockState pState, BrickKilnBlockEntity pBlockEntity) {
        boolean lit = pBlockEntity.isLit();
        int previousProgress = pBlockEntity.cookingProgress;
        boolean changed = false;
        ItemStack fuelItem = pBlockEntity.fuelHandler.getStackInSlot(0);
        ItemStack primaryItem = pBlockEntity.ingredientsHandler.getStackInSlot(0);
        ItemStack secondaryItem = pBlockEntity.ingredientsHandler.getStackInSlot(1);
        ItemStack resultItem = pBlockEntity.resultHandler.getStackInSlot(0);
        if (pBlockEntity.lastPrimaryInput == null || pBlockEntity.lastSecondaryInput == null) {

            pBlockEntity.lastPrimaryInput = primaryItem.copy();
            pBlockEntity.lastSecondaryInput = secondaryItem.copy();
        } else if (!ItemStack.isSameItemSameComponents(pBlockEntity.lastPrimaryInput, primaryItem)
            || !ItemStack.isSameItemSameComponents(pBlockEntity.lastSecondaryInput, secondaryItem)) {
            pBlockEntity.cookingProgress = 0;
            pBlockEntity.lastPrimaryInput = primaryItem.copy();
            pBlockEntity.lastSecondaryInput = secondaryItem.copy();
        }

        RecipeHolder<CompositeSmeltingRecipe> holder = null;
        CompositeSmeltingRecipe recipe = null;
        ItemStack recipeResult = ItemStack.EMPTY;
        if (!primaryItem.isEmpty() && !secondaryItem.isEmpty()) {
            RecipeManager recipeManager = pLevel.getServer().getRecipeManager();
            if (pBlockEntity.recipeCheck == null) {
                pBlockEntity.recipeCheck = recipeManager.createCheck(RecipeTypeRegistry.COMPOSITE_SMELTING.get());
            }
            holder = pBlockEntity.recipeCheck.getRecipeFor(pBlockEntity.getRecipeInput(), pLevel).orElse(null);
            recipe = holder == null ? null : holder.value();
            if (recipe != pBlockEntity.cachedResultRecipe) {
                pBlockEntity.cachedResultRecipe = recipe;
                pBlockEntity.cachedRecipeResult = recipe == null
                    ? ItemStack.EMPTY
                    : recipe.assemble(pBlockEntity.getRecipeInput());
            }
            recipeResult = pBlockEntity.cachedRecipeResult;
        }
        if (pBlockEntity.hasProgressRecipeSnapshot && recipe != pBlockEntity.lastProgressRecipe) {
            pBlockEntity.cookingProgress = 0;
        }
        pBlockEntity.lastProgressRecipe = recipe;
        pBlockEntity.hasProgressRecipeSnapshot = true;
        if (pBlockEntity.isLit()) {
            pBlockEntity.litTime--;
            changed = true;
        }

        if (recipe != null) {
            pBlockEntity.cookingTotalTime = Math.max(1, recipe.getCookingTime());
        }

        if (pBlockEntity.isLit() || !fuelItem.isEmpty() && !primaryItem.isEmpty() && !secondaryItem.isEmpty()) {
            int maxStack = 64;
            if (!pBlockEntity.isLit() && recipe != null && pBlockEntity.canBurn(recipeResult, resultItem, maxStack)) {
                pBlockEntity.litTime = pBlockEntity.getBurnTime(fuelItem);
                pBlockEntity.litDuration = pBlockEntity.litTime;
                if (pBlockEntity.isLit()) {
                    changed = true;
                    pBlockEntity.fuelHandler.setStackInSlot(0, consumeFuel(fuelItem));
                }
            }

            if (pBlockEntity.isLit() && pBlockEntity.canBurn(recipeResult, resultItem, maxStack)) {
                pBlockEntity.cookingProgress++;
                changed = true;
                if (pBlockEntity.cookingProgress >= pBlockEntity.cookingTotalTime) {
                    pBlockEntity.cookingProgress = 0;
                    pBlockEntity.cookingTotalTime = Math.max(1, recipe.getCookingTime());
                    if (pBlockEntity.burn(recipeResult, pBlockEntity, primaryItem, secondaryItem, resultItem, maxStack)) {
                        pBlockEntity.setRecipeUsed(holder);
                    }

                    changed = true;
                }
            } else {
                pBlockEntity.cookingProgress = 0;
            }
        } else if (!pBlockEntity.isLit() && pBlockEntity.cookingProgress > 0) {
            pBlockEntity.cookingProgress = Math.clamp(pBlockEntity.cookingProgress - 2, 0, pBlockEntity.cookingTotalTime);
        }

        if (lit != pBlockEntity.isLit()) {
            changed = true;
            pState = (BlockState)pState.setValue(AbstractFurnaceBlock.LIT, pBlockEntity.isLit());
            pLevel.setBlock(pPos, pState, 3);
        }

        if (changed || previousProgress != pBlockEntity.cookingProgress) {
            setChanged(pLevel, pPos, pState);
        }
    }

    static ItemStack consumeFuel(ItemStack fuelItem) {
        var fuel = fuelItem.getItem();
        fuelItem.shrink(1);
        if (!fuelItem.isEmpty()) {
            return fuelItem;
        }
        var remainder = fuel.getCraftingRemainder();
        return remainder == null ? ItemStack.EMPTY : remainder.create();
    }

    private RecipeInput getRecipeInput() {
        return new RecipeInput() {
            @Override
            public ItemStack getItem(int slot) {
                return slot == 0 ? ingredientsHandler.getStackInSlot(0)
                        : slot == 1 ? ingredientsHandler.getStackInSlot(1) : ItemStack.EMPTY;
            }

            @Override
            public int size() {
                return 2;
            }
        };
    }

    public int getCookingProgress() {
        return this.cookingProgress;
    }

    public int getCookingTotalTime() {
        return this.cookingTotalTime;
    }

    public ItemStack getItem(int slot) {
        return this.getStackInSlot(slot);
    }

    private boolean canBurn(ItemStack result, ItemStack resultPrev, int maxStackSize) {
        if (result.isEmpty()) {
            return false;
        } else if (resultPrev.isEmpty()) {
            return result.getCount() <= Math.min(maxStackSize, result.getMaxStackSize());
        } else if (!ItemStack.isSameItemSameComponents(resultPrev, result)) {
            return false;
        } else {
            return resultPrev.getCount() + result.getCount() <= maxStackSize
                    && resultPrev.getCount() + result.getCount() <= resultPrev.getMaxStackSize();
        }
    }

    private boolean burn(
        ItemStack newResult, BrickKilnBlockEntity entity, ItemStack primary, ItemStack secondary, ItemStack resultPrev, int maxStackSize
    ) {
        if (this.canBurn(newResult, resultPrev, maxStackSize)) {
            if (resultPrev.isEmpty()) {
                entity.resultHandler.setStackInSlot(0, newResult.copy());
            } else if (ItemStack.isSameItemSameComponents(resultPrev, newResult)) {
                entity.resultHandler.setStackInSlot(0, resultPrev.copyWithCount(resultPrev.getCount() + newResult.getCount()));
            }

            primary.shrink(1);
            secondary.shrink(1);
            entity.ingredientsHandler.setStackInSlot(0, primary);
            entity.ingredientsHandler.setStackInSlot(1, secondary);
            return true;
        } else {
            return false;
        }
    }

    public void setRecipeUsed(@Nullable RecipeHolder<?> pRecipe) {
        if (pRecipe != null) {
            Identifier resourcelocation = pRecipe.id().identifier();
            this.recipesUsed.addTo(resourcelocation, 1);
        }
    }

    public void awardUsedRecipesAndPopExperience(ServerPlayer pPlayer) {
        if (!pPlayer.level().isClientSide()) {
            List<RecipeHolder<?>> list = this.getRecipesToAwardAndPopExperience((ServerLevel)pPlayer.level(), pPlayer.position());
            pPlayer.awardRecipes(list);
            this.recipesUsed.clear();
            this.setChanged();
        }
    }

    public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(ServerLevel pLevel, Vec3 pos) {
        List<RecipeHolder<?>> list = Lists.newArrayList();
        for (Entry<Identifier> entry : this.recipesUsed.object2IntEntrySet()) {
            pLevel.getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, entry.getKey())).ifPresent(p_155023_ -> {
                list.add(p_155023_);
                if (p_155023_.value() instanceof CompositeSmeltingRecipe smeltingRecipe) {
                    createExperience(pLevel, pos, entry.getIntValue(), smeltingRecipe.getExp());
                } else if (p_155023_.value() instanceof AbstractCookingRecipe cookingRecipe) {
                    createExperience(pLevel, pos, entry.getIntValue(), cookingRecipe.experience());
                }
            });
        }

        return list;
    }

    private static void createExperience(ServerLevel pLevel, Vec3 p_155000_, int p_155001_, float p_155002_) {
        int i = Mth.floor(p_155001_ * p_155002_);
        float f = Mth.frac(p_155001_ * p_155002_);
        if (f != 0.0F && pLevel.getRandom().nextFloat() < f) {
            i++;
        }

        ExperienceOrb.award(pLevel, p_155000_, i);
    }

    private boolean isLit() {
        return this.litTime > 0;
    }

    @Override
    public Component getDisplayName() {
        return CONTAINER_TITLE;
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player) {
        return this.worldPosition;
    }

    @Override
    @Nullable
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pInventory, Player pPlayer) {
        return new BrickKilnMenu(pContainerId, this.worldPosition, pInventory, this, this.dataAccess);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level instanceof ServerLevel serverLevel) {
            Containers.dropContents(serverLevel, pos, new RecipeWrapper(this.wrapHandlers()));
            this.getRecipesToAwardAndPopExperience(serverLevel, Vec3.atCenterOf(pos));
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.litTime = input.getIntOr("BurnTime", 0);
        this.cookingProgress = input.getIntOr("CookTime", 0);
        this.cookingTotalTime = input.getIntOr("CookTimeTotal", 0);
        this.cachedResultRecipe = null;
        this.cachedRecipeResult = ItemStack.EMPTY;
        this.hasProgressRecipeSnapshot = false;
        this.lastPrimaryInput = null;
        this.lastSecondaryInput = null;
        for (int slot = 0; slot < NUM_SLOTS; slot++) this.setStackInSlot(slot, ItemStack.EMPTY);
        for (ValueInput itemTag : input.childrenListOrEmpty("Items")) {
            int slot = itemTag.getByteOr("Slot", (byte)-1) & 255;
            if (slot < NUM_SLOTS) {
                this.setStackInSlot(slot, itemTag.read(ItemStack.MAP_CODEC).orElse(ItemStack.EMPTY));
            }
        }
        this.litDuration = input.getIntOr("BurnDuration", Math.max(this.litTime, this.getBurnTime(this.fuelHandler.getStackInSlot(0))));
        Map<String, Integer> recipesMap = input.read("RecipesUsed", Codec.unboundedMap(Codec.STRING, Codec.INT)).orElse(Map.of());
        this.recipesUsed.clear();
        boolean invalid = false;
        for (Map.Entry<String, Integer> entry : recipesMap.entrySet()) {
            Identifier id = Identifier.tryParse(entry.getKey());
            if (id != null && entry.getValue() > 0) this.recipesUsed.put(id, entry.getValue());
            else invalid = true;
        }
        if (invalid) Ultramarine.LOGGER.warn("Ignored invalid recipe usage data in brick kiln at {}", this.worldPosition);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("BurnTime", this.litTime);
        output.putInt("BurnDuration", this.litDuration);
        output.putInt("CookTime", this.cookingProgress);
        output.putInt("CookTimeTotal", this.cookingTotalTime);
        ValueOutput.ValueOutputList items = output.childrenList("Items");
        for (int slot = 0; slot < NUM_SLOTS; slot++) {
            ItemStack stack = this.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                ValueOutput child = items.addChild();
                child.putByte("Slot", (byte)slot);
                child.store(ItemStack.MAP_CODEC, stack);
            }
        }
        Map<String, Integer> recipesMap = new HashMap<>();
        this.recipesUsed.forEach((id, count) -> recipesMap.put(id.toString(), count));
        output.store("RecipesUsed", Codec.unboundedMap(Codec.STRING, Codec.INT), recipesMap);
    }

    private int getBurnTime(ItemStack stack) {
        if (stack.isEmpty() || !(this.level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        LootContext context = new LootContext.Builder(new LootParams.Builder(serverLevel)
            .withParameter(LootContextParams.BLOCK_STATE, this.getBlockState())
            .withParameter(LootContextParams.BLOCK_ENTITY, this)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.getBlockPos()))
            .create(FUEL_LOOT_CONTEXT_PARAMS))
            .create(Optional.empty());
        return ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
    }

    public ItemStackHandler getIngredientsHandler() {
        return this.ingredientsHandler;
    }

    public ItemStackHandler getFuelHandler() {
        return this.fuelHandler;
    }

    public Storage<ItemVariant> getFuelStorage() {
        return this.fuelInsertionStorage;
    }

    public ItemStackHandler getResultHandler() {
        return this.resultHandler;
    }

    @Override
    public int getSlotCount() {
        return 4;
    }

    @Override
    public SingleSlotStorage<ItemVariant> getSlot(int slot) {
        return switch (slot) {
            case 0 -> this.ingredientsHandler.getSlot(0);
            case 1 -> this.ingredientsHandler.getSlot(1);
            case 2 -> this.fuelHandler.getSlot(0);
            case 3 -> this.resultHandler.getSlot(0);
            default -> throw new IndexOutOfBoundsException("Unknown brick kiln slot: " + slot);
        };
    }

    @Override
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        long inserted = 0L;
        if (inserted < maxAmount) {
            inserted += this.ingredientsHandler.insert(resource, maxAmount - inserted, transaction);
        }

        if (inserted < maxAmount && resource.toStack(1).has(DataComponents.COOKING_FUEL)) {
            inserted += this.fuelHandler.insert(resource, maxAmount - inserted, transaction);
        }

        return inserted;
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
        long extracted = 0L;
        extracted += this.resultHandler.extract(resource, maxAmount - extracted, transaction);
        if (extracted < maxAmount) {
            extracted += this.ingredientsHandler.extract(resource, maxAmount - extracted, transaction);
        }

        if (extracted < maxAmount) {
            extracted += this.fuelHandler.extract(resource, maxAmount - extracted, transaction);
        }

        return extracted;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return switch (slot) {
            case 0 -> this.ingredientsHandler.getStackInSlot(0);
            case 1 -> this.ingredientsHandler.getStackInSlot(1);
            case 2 -> this.fuelHandler.getStackInSlot(0);
            case 3 -> this.resultHandler.getStackInSlot(0);
            default -> ItemStack.EMPTY;
        };
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        switch (slot) {
            case 0:
                this.ingredientsHandler.setStackInSlot(0, stack);
                break;
            case 1:
                this.ingredientsHandler.setStackInSlot(1, stack);
                break;
            case 2:
                this.fuelHandler.setStackInSlot(0, stack);
                break;
            case 3:
                this.resultHandler.setStackInSlot(0, stack);
        }
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }

    @Override
    public boolean isItemValid(int slot, ItemVariant resource, int count) {
        return switch (slot) {
            case 0, 1 -> true;
            case 2 -> resource.toStack(1).has(DataComponents.COOKING_FUEL);
            case 3 -> false;
            default -> false;
        };
    }

    public ItemStackHandler wrapHandlers() {
        ItemStackHandler combined = new ItemStackHandler(4);
        combined.setStackInSlot(0, this.ingredientsHandler.getStackInSlot(0));
        combined.setStackInSlot(1, this.ingredientsHandler.getStackInSlot(1));
        combined.setStackInSlot(2, this.fuelHandler.getStackInSlot(0));
        combined.setStackInSlot(3, this.resultHandler.getStackInSlot(0));
        return combined;
    }
}
