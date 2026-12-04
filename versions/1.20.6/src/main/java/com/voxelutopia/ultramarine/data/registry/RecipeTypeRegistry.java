package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.BuiltInRegistries;

import com.voxelutopia.ultramarine.Ultramarine;
import com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe;
import com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe;
import com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
public class RecipeTypeRegistry {
public static final Registered<RecipeType<WoodworkingRecipe>> WOODWORKING = register("woodworking");
    public static final Registered<RecipeType<CompositeSmeltingRecipe>> COMPOSITE_SMELTING = register("composite_smelting");
    public static final Registered<RecipeType<ChiselTableRecipe>> CHISEL_TABLE = register("chisel_table");

    private static <T extends Recipe<?>> Registered<RecipeType<T>> register(String name) {
        return RegistrySupport.register(BuiltInRegistries.RECIPE_TYPE, name, () -> new RecipeType<>() {
            @Override
            public String toString() {
                return new ResourceLocation(Ultramarine.MOD_ID, name).toString();
            }
        });
    }

}
