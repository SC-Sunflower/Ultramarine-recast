package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.BuiltInRegistries;

import com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe;
import com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe;
import com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
public class RecipeSerializerRegistry {
public static final Registered<RecipeSerializer<WoodworkingRecipe>> WOODWORKING_SERIALIZER =
            RegistrySupport.register(BuiltInRegistries.RECIPE_SERIALIZER, "woodworking", () -> WoodworkingRecipe.Serializer.INSTANCE);

    public static final Registered<RecipeSerializer<CompositeSmeltingRecipe>> COMPOSITE_SMELTING_SERIALIZER =
            RegistrySupport.register(BuiltInRegistries.RECIPE_SERIALIZER, "composite_smelting", () -> CompositeSmeltingRecipe.Serializer.INSTANCE);

    public static final Registered<RecipeSerializer<ChiselTableRecipe>> CHISEL_TABLE_SERIALIZER =
            RegistrySupport.register(BuiltInRegistries.RECIPE_SERIALIZER, "chisel_table", () -> ChiselTableRecipe.Serializer.INSTANCE);

}
