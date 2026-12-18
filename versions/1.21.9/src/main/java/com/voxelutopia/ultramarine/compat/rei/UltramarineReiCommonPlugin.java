package com.voxelutopia.ultramarine.compat.rei;

import com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe;
import com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe;
import com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe;
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public final class UltramarineReiCommonPlugin implements REICommonPlugin {
    private static final ResourceLocation WOODWORKING_DISPLAY = id("woodworking");
    private static final ResourceLocation CHISEL_TABLE_DISPLAY = id("chisel_table");
    private static final ResourceLocation COMPOSITE_SMELTING_DISPLAY = id("composite_smelting");
    private static final ResourceLocation TRAVELLING_MERCHANT_DISPLAY = id("travelling_merchant");

    @Override
    public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
        registry.register(WOODWORKING_DISPLAY, UltramarineReiDisplays.Woodworking.serializer());
        registry.register(CHISEL_TABLE_DISPLAY, UltramarineReiDisplays.ChiselTable.serializer());
        registry.register(COMPOSITE_SMELTING_DISPLAY, UltramarineReiDisplays.CompositeSmelting.serializer());
        registry.register(TRAVELLING_MERCHANT_DISPLAY, UltramarineReiDisplays.TravellingMerchant.serializer());
    }

    @Override
    public void registerDisplays(ServerDisplayRegistry registry) {
        registry.beginRecipeFiller(WoodworkingRecipe.class)
                .fill(holder -> {
                    WoodworkingRecipe recipe = holder.value();
                    return new UltramarineReiDisplays.Woodworking(
                            List.of(EntryIngredients.ofIngredient(recipe.getIngredient())),
                            List.of(EntryIngredients.of(recipe.getResult())));
                });

        registry.beginRecipeFiller(ChiselTableRecipe.class)
                .fill(holder -> {
                    ChiselTableRecipe recipe = holder.value();
                    List<EntryIngredient> inputs = new ArrayList<>();
                    inputs.add(EntryIngredients.ofIngredient(recipe.getMaterial()));
                    inputs.add(EntryIngredients.ofIngredient(recipe.getTemplate()));
                    recipe.getColors().stream().map(EntryIngredients::ofIngredient).forEach(inputs::add);
                    return new UltramarineReiDisplays.ChiselTable(inputs, List.of(EntryIngredients.of(recipe.getResult())));
                });

        registry.beginRecipeFiller(CompositeSmeltingRecipe.class)
                .fill(holder -> {
                    CompositeSmeltingRecipe recipe = holder.value();
                    return new UltramarineReiDisplays.CompositeSmelting(
                            List.of(EntryIngredients.ofIngredient(recipe.getPrimaryIngredient()),
                                    EntryIngredients.ofIngredient(recipe.getSecondaryIngredient())),
                            List.of(EntryIngredients.of(recipe.getResult())));
                });
    }

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("ultramarine", path);
    }
}
