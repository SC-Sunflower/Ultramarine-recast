package com.voxelutopia.ultramarine.data.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import com.voxelutopia.ultramarine.data.registry.RecipeSerializerRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class CompositeSmeltingRecipe implements Recipe<RecipeInput> {
    protected final String group;
    protected final Ingredient primaryIngredient;
    protected final Ingredient secondaryIngredient;
    // Resolve result stacks after the registry has bound default item components.
    private final ItemStackTemplate result;
    protected final float experience;
    protected final int cookingTime;

    public CompositeSmeltingRecipe(String pGroup, Ingredient primaryIngredient, Ingredient secondaryIngredient, ItemStack pResult, float pExperience, int pCookingTime) {
        this(pGroup, primaryIngredient, secondaryIngredient, ItemStackTemplate.fromNonEmptyStack(pResult), pExperience, pCookingTime);
    }

    private CompositeSmeltingRecipe(String pGroup, Ingredient primaryIngredient, Ingredient secondaryIngredient, ItemStackTemplate pResult, float pExperience, int pCookingTime) {
        this.group = pGroup;
        this.primaryIngredient = primaryIngredient;
        this.secondaryIngredient = secondaryIngredient;
        this.result = pResult;
        this.experience = pExperience;
        this.cookingTime = pCookingTime;
    }

    @Override
    public boolean matches(RecipeInput pContainer, @NotNull Level pLevel) {
        return this.primaryIngredient.test(pContainer.getItem(BrickKilnBlockEntity.SLOT_INPUT_PRIMARY)) &&
                this.secondaryIngredient.test(pContainer.getItem(BrickKilnBlockEntity.SLOT_INPUT_SECONDARY));
    }

    public boolean partialMatch(RecipeInput pContainer) {
        return primaryIngredient.test(pContainer.getItem(0)) || secondaryIngredient.test(pContainer.getItem(0));
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull RecipeInput pContainer) {
        return getResult();
    }

    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public String group() { return group; }

    public String getGroup() { return group; }

    @Override
    public boolean showNotification() { return true; }

    @Override
    public PlacementInfo placementInfo() { return PlacementInfo.create(java.util.List.of(primaryIngredient, secondaryIngredient)); }

    @Override
    public RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.FURNACE_MISC; }

    public Ingredient getPrimaryIngredient() {
        return primaryIngredient;
    }

    public Ingredient getSecondaryIngredient() {
        return secondaryIngredient;
    }

    public ItemStack getResult() {
        return result.create();
    }

    public ItemStack getResultStack() { return getResult(); }

    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider provider) {
        return getResult();
    }

    @Override
    public @NotNull RecipeSerializer<CompositeSmeltingRecipe> getSerializer() {
        return RecipeSerializerRegistry.COMPOSITE_SMELTING_SERIALIZER.get();
    }

    @Override
    public @NotNull RecipeType<CompositeSmeltingRecipe> getType() {
        return RecipeTypeRegistry.COMPOSITE_SMELTING.get();
    }

    public int getCookingTime() {
        return cookingTime;
    }

    public float getExp() {
        return experience;
    }

    public static final class Serializer {
        public static final MapCodec<CompositeSmeltingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(CompositeSmeltingRecipe::getGroup),
                Ingredient.CODEC.fieldOf("primary_ingredient").forGetter(CompositeSmeltingRecipe::getPrimaryIngredient),
                Ingredient.CODEC.fieldOf("secondary_ingredient").forGetter(CompositeSmeltingRecipe::getSecondaryIngredient),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
                Codec.FLOAT.optionalFieldOf("experience", 0f).forGetter(CompositeSmeltingRecipe::getExp),
                Codec.INT.optionalFieldOf("cookingtime", 200).forGetter(CompositeSmeltingRecipe::getCookingTime)
        ).apply(i, CompositeSmeltingRecipe::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, CompositeSmeltingRecipe> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8, CompositeSmeltingRecipe::getGroup,
                        Ingredient.CONTENTS_STREAM_CODEC, CompositeSmeltingRecipe::getPrimaryIngredient,
                        Ingredient.CONTENTS_STREAM_CODEC, CompositeSmeltingRecipe::getSecondaryIngredient,
                        ItemStack.STREAM_CODEC, CompositeSmeltingRecipe::getResult,
                        ByteBufCodecs.FLOAT, CompositeSmeltingRecipe::getExp,
                        ByteBufCodecs.INT, CompositeSmeltingRecipe::getCookingTime,
                        CompositeSmeltingRecipe::new
                );

        public static final RecipeSerializer<CompositeSmeltingRecipe> INSTANCE = new RecipeSerializer<>(CODEC, STREAM_CODEC);
    }
}
