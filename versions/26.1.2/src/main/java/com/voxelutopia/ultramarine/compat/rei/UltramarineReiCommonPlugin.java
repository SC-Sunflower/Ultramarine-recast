package com.voxelutopia.ultramarine.compat.rei;

import com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe;
import com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe;
import com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;

public final class UltramarineReiCommonPlugin implements REICommonPlugin {
    @Override
    public void registerDisplays(ServerDisplayRegistry registry) {
        registry.beginRecipeFiller(WoodworkingRecipe.class)
                .filterType(RecipeTypeRegistry.WOODWORKING.get())
                .fill(holder -> new UltramarineReiDisplays.RecipeDisplay("woodworking",
                        List.of(EntryIngredients.ofIngredient(holder.value().getIngredient())),
                        List.of(EntryIngredients.of(holder.value().getResult())), location(holder)));

        registry.beginRecipeFiller(ChiselTableRecipe.class)
                .filterType(RecipeTypeRegistry.CHISEL_TABLE.get())
                .fill(holder -> {
                    List<EntryIngredient> inputs = new ArrayList<>();
                    inputs.add(EntryIngredients.ofIngredient(holder.value().getMaterial()));
                    inputs.add(EntryIngredients.ofIngredient(holder.value().getTemplate()));
                    holder.value().getColors().stream().map(EntryIngredients::ofIngredient).forEach(inputs::add);
                    return new UltramarineReiDisplays.RecipeDisplay("chisel_table", inputs,
                            List.of(EntryIngredients.of(holder.value().getResult())), location(holder));
                });

        registry.beginRecipeFiller(CompositeSmeltingRecipe.class)
                .filterType(RecipeTypeRegistry.COMPOSITE_SMELTING.get())
                .fill(holder -> new UltramarineReiDisplays.RecipeDisplay("composite_smelting",
                        List.of(EntryIngredients.ofIngredient(holder.value().getPrimaryIngredient()),
                                EntryIngredients.ofIngredient(holder.value().getSecondaryIngredient())),
                        List.of(EntryIngredients.of(holder.value().getResult())), location(holder)));
    }

    private static Optional<Identifier> location(RecipeHolder<?> holder) {
        return Optional.of(holder.id().identifier());
    }

    @Override
    public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
        registry.register(Identifier.fromNamespaceAndPath("ultramarine", "recipe_display"),
                UltramarineReiDisplays.RecipeDisplay.SERIALIZER);
    }
}
