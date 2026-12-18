package com.voxelutopia.ultramarine.data.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import com.voxelutopia.ultramarine.data.registry.RecipeSerializerRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class WoodworkingRecipe extends SingleItemRecipe {

    protected final Ingredient ingredient;
    protected final ItemStackTemplate result;
    protected final String group;

    public WoodworkingRecipe(String pGroup, Ingredient pIngredient, ItemStackTemplate pResult) {
        super(new Recipe.CommonInfo(true), pIngredient, pResult);
        this.group = pGroup;
        this.ingredient = pIngredient;
        this.result = pResult;
    }

    @Override
    public boolean matches(SingleRecipeInput pContainer, @NotNull Level pLevel) {
        return ingredient.test(pContainer.getItem(0));
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull SingleRecipeInput pContainer) {
        return result.create();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public ItemStackTemplate getResult() {
        return result;
    }

    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider provider) {
        return result.create();
    }

    @Override
    public @NotNull RecipeType<WoodworkingRecipe> getType() {
        return RecipeTypeRegistry.WOODWORKING.get();
    }

    @Override
    public @NotNull RecipeSerializer<WoodworkingRecipe> getSerializer() {
        return RecipeSerializerRegistry.WOODWORKING_SERIALIZER.get();
    }

    public static final class Serializer {
        public static final MapCodec<WoodworkingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(WoodworkingRecipe::getGroup),
                Ingredient.CODEC.fieldOf("ingredient").forGetter(WoodworkingRecipe::getIngredient),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(WoodworkingRecipe::getResult)
        ).apply(i, WoodworkingRecipe::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, WoodworkingRecipe> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8, WoodworkingRecipe::getGroup,
                        Ingredient.CONTENTS_STREAM_CODEC, WoodworkingRecipe::getIngredient,
                        ItemStackTemplate.STREAM_CODEC, WoodworkingRecipe::getResult,
                        WoodworkingRecipe::new
                );

        public static final RecipeSerializer<WoodworkingRecipe> INSTANCE = new RecipeSerializer<>(CODEC, STREAM_CODEC);
    }

    public String getGroup() { return group; }

    @Override
    public String group() { return group; }

    @Override
    public RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.STONECUTTER; }

    public ItemStack getResultStack() { return result.create(); }

}
