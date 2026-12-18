package com.voxelutopia.ultramarine.data.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.voxelutopia.ultramarine.world.block.GameplayRegressionChecks;
import com.voxelutopia.ultramarine.world.block.RailingRegressionChecks;
import com.voxelutopia.ultramarine.client.screen.ScreenCallbackRegressionChecks;
import com.voxelutopia.ultramarine.world.block.menu.MenuRegressionChecks;
import com.voxelutopia.ultramarine.world.block.DecorationRegressionChecks;
import com.voxelutopia.ultramarine.world.block.ExtendedBlockHitRegressionChecks;
import com.voxelutopia.ultramarine.world.block.ExtendedPlacementRegressionChecks;
import net.minecraft.world.item.ItemStack;
import com.voxelutopia.ultramarine.Assertions;

public final class RecipeRegressionChecks {
    private static int checks;

    private RecipeRegressionChecks() {
    }

    public static void run() {
        checks += RailingRegressionChecks.run();
        checks += ScreenCallbackRegressionChecks.run();
        checks += MenuRegressionChecks.run();
        checks += DecorationRegressionChecks.run();
        checks += ExtendedBlockHitRegressionChecks.run();
        checks += ExtendedPlacementRegressionChecks.run();
        checkWoodworkingCountDefaultsToOne();
        checkWoodworkingPreservesExplicitCount();
        checkWoodworkingRejectsInvalidResultId();
        checkWoodworkingRejectsUnknownResultItem();
        checks += GameplayRegressionChecks.run();
        System.out.println("Passed " + checks + " production regression checks.");
    }

    private static void checkWoodworkingCountDefaultsToOne() {
        ItemStack result = WoodworkingRecipe.parseResult(woodworkingRecipeJson("minecraft:stick"));
        require(result.getCount() == 1,
                "woodworking recipes without a count produce one item");
    }

    private static void checkWoodworkingPreservesExplicitCount() {
        JsonObject json = woodworkingRecipeJson("minecraft:stick");
        json.addProperty("count", 3);

        ItemStack result = WoodworkingRecipe.parseResult(json);
        require(result.getCount() == 3,
                "woodworking recipes preserve an explicit result count");
    }

    private static void checkWoodworkingRejectsInvalidResultId() {
        expectJsonSyntaxError(() -> WoodworkingRecipe.parseResult(woodworkingRecipeJson("not an item id")),
                "woodworking recipes reject malformed result item IDs");
    }

    private static void checkWoodworkingRejectsUnknownResultItem() {
        expectJsonSyntaxError(() -> WoodworkingRecipe.parseResult(woodworkingRecipeJson("ultramarine:missing_test_item")),
                "woodworking recipes reject unregistered result items");
    }

    private static JsonObject woodworkingRecipeJson(String resultId) {
        JsonObject json = new JsonObject();
        json.addProperty("result", resultId);
        return json;
    }

    private static void expectJsonSyntaxError(Runnable action, String message) {
        boolean rejected = false;
        try {
            action.run();
        } catch (JsonSyntaxException expected) {
            rejected = true;
        }
        require(rejected, message);
    }

    private static void require(boolean condition, String message) {
        checks++;
        Assertions.require(condition, message);
    }
}
