package com.voxelutopia.ultramarine.data;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class RecipeManagerAccessRegressionChecks {
    private RecipeManagerAccessRegressionChecks() {
    }

    public static int run() {
        RecipeAccess synchronizedClientAccess = new RecipeAccess() {
            @Override
            public RecipePropertySet propertySet(ResourceKey<RecipePropertySet> key) {
                return RecipePropertySet.EMPTY;
            }

            @Override
            public SelectableRecipe.SingleInputSet<StonecutterRecipe> stonecutterRecipes() {
                return SelectableRecipe.SingleInputSet.empty();
            }
        };

        require(RecipeManagerAccess.asRecipeManager(synchronizedClientAccess) == null,
                "a synchronized non-manager recipe access does not crash menu updates");
        require(RecipeManagerAccess.asRecipeManager(null) == null,
                "an unavailable recipe access is treated as unavailable");
        require(RecipeManagerAccess.getAllRecipesFor(null, null).isEmpty(),
                "client recipe lists are empty while only a recipe access is synchronized");
        require(RecipeManagerAccess.getRecipesFor(null, null, null, null).isEmpty(),
                "input recipe lookup is safe without a full recipe manager");
        return 4;
    }

}
