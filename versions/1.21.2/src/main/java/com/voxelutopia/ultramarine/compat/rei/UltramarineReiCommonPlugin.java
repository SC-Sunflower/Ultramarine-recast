package com.voxelutopia.ultramarine.compat.rei;

import com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe;
import com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe;
import com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe;
import java.util.ArrayList;
import java.util.List;
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

public final class UltramarineReiCommonPlugin implements REICommonPlugin {
    @Override
    public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
        registry.register(id("woodworking"), UltramarineReiDisplays.Woodworking.SERIALIZER);
        registry.register(id("chisel_table"), UltramarineReiDisplays.ChiselTable.SERIALIZER);
        registry.register(id("composite_smelting"), UltramarineReiDisplays.CompositeSmelting.SERIALIZER);
        registry.register(id("travelling_merchant"), UltramarineReiDisplays.TravellingMerchant.SERIALIZER);
    }

    @Override
    public void registerDisplays(ServerDisplayRegistry registry) {
        registry.beginRecipeFiller(recipeClass())
                .filter(holder -> holder.value() instanceof WoodworkingRecipe)
                .fill(holder -> {
                    WoodworkingRecipe recipe = (WoodworkingRecipe) holder.value();
                    return new UltramarineReiDisplays.Woodworking(
                            List.of(EntryIngredients.ofIngredient(recipe.getIngredient())),
                            List.of(EntryIngredients.of(recipe.getResult())));
                });
        registry.beginRecipeFiller(recipeClass())
                .filter(holder -> holder.value() instanceof ChiselTableRecipe)
                .fill(holder -> {
                    ChiselTableRecipe recipe = (ChiselTableRecipe) holder.value();
                    List<EntryIngredient> inputs = new ArrayList<>();
                    inputs.add(EntryIngredients.ofIngredient(recipe.getMaterial()));
                    inputs.add(EntryIngredients.ofIngredient(recipe.getTemplate()));
                    recipe.getColors().stream().map(EntryIngredients::ofIngredient).forEach(inputs::add);
                    return new UltramarineReiDisplays.ChiselTable(inputs, List.of(EntryIngredients.of(recipe.getResult())));
                });
        registry.beginRecipeFiller(recipeClass())
                .filter(holder -> holder.value() instanceof CompositeSmeltingRecipe)
                .fill(holder -> {
                    CompositeSmeltingRecipe recipe = (CompositeSmeltingRecipe) holder.value();
                    return new UltramarineReiDisplays.CompositeSmelting(
                            List.of(EntryIngredients.ofIngredient(recipe.getPrimaryIngredient()),
                                    EntryIngredients.ofIngredient(recipe.getSecondaryIngredient())),
                            List.of(EntryIngredients.of(recipe.getResult())));
                });
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("ultramarine", path);
    }

    @SuppressWarnings("unchecked")
    private static Class<Recipe<?>> recipeClass() {
        return (Class<Recipe<?>>) (Class<?>) Recipe.class;
    }
}
