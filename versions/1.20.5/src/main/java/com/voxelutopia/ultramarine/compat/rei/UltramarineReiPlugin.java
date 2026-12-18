package com.voxelutopia.ultramarine.compat.rei;

import com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe;
import com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe;
import com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe;
import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import com.voxelutopia.ultramarine.world.entity.TravellingMerchant;
import java.util.List;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

public class UltramarineReiPlugin implements REIClientPlugin {

    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new me.shedaniel.rei.api.client.registry.display.DisplayCategory<?>[]{
                new UltramarineCategory<>(UltramarineReiCategories.WOODWORKING, UltramarineReiCategories.WOODWORKING_TITLE,
                        new ItemStack(ItemRegistry.WOODWORKING_WORKBENCH.get())),
                new UltramarineCategory<>(UltramarineReiCategories.CHISEL_TABLE, UltramarineReiCategories.CHISEL_TABLE_TITLE,
                        new ItemStack(ItemRegistry.CHISEL_TABLE.get())),
                new UltramarineCategory<>(UltramarineReiCategories.COMPOSITE_SMELTING, UltramarineReiCategories.COMPOSITE_SMELTING_TITLE,
                        new ItemStack(ItemRegistry.BRICK_KILN.get())),
                new UltramarineCategory<>(UltramarineReiCategories.TRAVELLING_MERCHANT, UltramarineReiCategories.TRAVELLING_MERCHANT_TITLE,
                        new ItemStack(ItemRegistry.TEAHOUSE_FLAG.get()))});
        registry.addWorkstations(UltramarineReiCategories.WOODWORKING, EntryStacks.of(ItemRegistry.WOODWORKING_WORKBENCH.get()));
        registry.addWorkstations(UltramarineReiCategories.CHISEL_TABLE, EntryStacks.of(ItemRegistry.CHISEL_TABLE.get()));
        registry.addWorkstations(UltramarineReiCategories.COMPOSITE_SMELTING, EntryStacks.of(ItemRegistry.BRICK_KILN.get()));
        registry.addWorkstations(UltramarineReiCategories.TRAVELLING_MERCHANT, EntryStacks.of(ItemRegistry.TEAHOUSE_FLAG.get()));
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        RecipeManager recipeManager = minecraft.level.getRecipeManager();

        for (RecipeHolder<WoodworkingRecipe> recipeHolder : recipeManager.getAllRecipesFor(RecipeTypeRegistry.WOODWORKING.get())) {
            WoodworkingRecipe woodworking = recipeHolder.value();
            registry.add(new UltramarineReiDisplays.Woodworking(
                    List.of(EntryIngredients.ofIngredient(woodworking.getIngredient())),
                    List.of(EntryIngredients.of(woodworking.getResultItem(minecraft.level.registryAccess())))));
        }
        for (RecipeHolder<ChiselTableRecipe> recipeHolder : recipeManager.getAllRecipesFor(RecipeTypeRegistry.CHISEL_TABLE.get())) {
            ChiselTableRecipe chisel = recipeHolder.value();
            List<EntryIngredient> inputs = new ArrayList<>();
            inputs.add(EntryIngredients.ofIngredient(chisel.getMaterial()));
            inputs.add(EntryIngredients.ofIngredient(chisel.getTemplate()));
            chisel.getColors().stream().map(EntryIngredients::ofIngredient).forEach(inputs::add);
            registry.add(new UltramarineReiDisplays.ChiselTable(
                    inputs,
                    List.of(EntryIngredients.of(chisel.getResultItem(minecraft.level.registryAccess())))));
        }
        for (RecipeHolder<CompositeSmeltingRecipe> recipeHolder : recipeManager.getAllRecipesFor(RecipeTypeRegistry.COMPOSITE_SMELTING.get())) {
            CompositeSmeltingRecipe smelting = recipeHolder.value();
            registry.add(new UltramarineReiDisplays.CompositeSmelting(
                    List.of(EntryIngredients.ofIngredient(smelting.getPrimaryIngredient()),
                            EntryIngredients.ofIngredient(smelting.getSecondaryIngredient())),
                    List.of(EntryIngredients.of(smelting.getResultItem(minecraft.level.registryAccess())))));
        }
        for (var offer : TravellingMerchant.getTradeOptions()) {
            registry.add(new UltramarineReiDisplays.TravellingMerchant(
                    List.of(EntryIngredients.of(offer.getBaseCostA().copy())),
                    List.of(EntryIngredients.of(offer.getResult()))));
        }
    }
}
