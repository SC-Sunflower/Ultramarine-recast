package com.voxelutopia.ultramarine.data.recipe;

import com.google.gson.JsonObject;
import com.voxelutopia.ultramarine.world.block.GameplayRegressionChecks;
import com.voxelutopia.ultramarine.world.block.DecorationRegressionChecks;
import com.voxelutopia.ultramarine.world.block.ExtendedBlockHitRegressionChecks;
import com.voxelutopia.ultramarine.world.block.ExtendedPlacementRegressionChecks;
import com.voxelutopia.ultramarine.world.block.RailingRegressionChecks;
import com.voxelutopia.ultramarine.client.screen.ScreenCallbackRegressionChecks;
import com.voxelutopia.ultramarine.world.block.menu.MenuRegressionChecks;
import com.voxelutopia.ultramarine.world.block.InteractionHookRegressionChecks;
import com.voxelutopia.ultramarine.world.block.entity.KilnPersistenceRegressionChecks;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.RegistryOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.voxelutopia.ultramarine.Assertions;

public final class RecipeRegressionChecks {
    private static int checks;

    private RecipeRegressionChecks() {
    }

    public static void run() {
        checks += ExtendedBlockHitRegressionChecks.run();
        checks += ExtendedPlacementRegressionChecks.run();
        checks += RailingRegressionChecks.run();
        checks += ScreenCallbackRegressionChecks.run();
        checks += MenuRegressionChecks.run();
        checkWoodworkingCountDefaultsToOne();
        checkWoodworkingPreservesExplicitCount();
        checkWoodworkingParsesPotionContentsComponent();
        checkWoodworkingRejectsInvalidResultId();
        checkWoodworkingRejectsUnknownResultItem();
        checks += GameplayRegressionChecks.run();
        checks += DecorationRegressionChecks.run();
        checks += KilnPersistenceRegressionChecks.run();
        checks += InteractionHookRegressionChecks.run();
        System.out.println("Passed " + checks + " production regression checks.");
    }

    private static void checkWoodworkingCountDefaultsToOne() {
        JsonObject json = woodworkingRecipeJson("minecraft:stick");
        json.getAsJsonObject("result").remove("count");
        ItemStack result = parseWoodworkingRecipe(json).getResultStack();
        require(result.getCount() == 1,
                "woodworking recipes without a count produce one item");
    }

    private static void checkWoodworkingPreservesExplicitCount() {
        JsonObject json = woodworkingRecipeJson("minecraft:stick", 3, null);

        ItemStack result = parseWoodworkingRecipe(json).getResultStack();
        require(result.getCount() == 3,
                "woodworking recipes preserve an explicit result count");
    }

    private static void checkWoodworkingParsesPotionContentsComponent() {
        JsonObject potionContents = new JsonObject();
        potionContents.addProperty("potion", "minecraft:healing");
        JsonObject components = new JsonObject();
        components.add("minecraft:potion_contents", potionContents);

        ItemStack result = parseWoodworkingRecipe(woodworkingRecipeJson("minecraft:potion", 2, components)).getResultStack();
        require(result.getItem() == Items.POTION && result.getCount() == 2,
                "woodworking results preserve the item id and count in a component item stack");
        require(result.has(DataComponents.POTION_CONTENTS),
                "woodworking results deserialize typed potion contents");
    }

    private static void checkWoodworkingRejectsInvalidResultId() {
        expectCodecError(() -> parseWoodworkingRecipe(woodworkingRecipeJson("not an item id")),
                "woodworking recipes reject malformed result item IDs");
    }

    private static void checkWoodworkingRejectsUnknownResultItem() {
        expectCodecError(() -> parseWoodworkingRecipe(woodworkingRecipeJson("ultramarine:missing_test_item")),
                "woodworking recipes reject unregistered result items");
    }

    private static JsonObject woodworkingRecipeJson(String resultId) {
        return woodworkingRecipeJson(resultId, 1, null);
    }

    private static JsonObject woodworkingRecipeJson(String resultId, int count, JsonObject components) {
        JsonObject json = new JsonObject();
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", "minecraft:stick");
        json.add("ingredient", ingredient);
        json.addProperty("group", "");
        JsonObject result = new JsonObject();
        result.addProperty("id", resultId);
        result.addProperty("count", count);
        if (components != null) {
            result.add("components", components);
        }
        json.add("result", result);
        return json;
    }

    private static WoodworkingRecipe parseWoodworkingRecipe(JsonObject json) {
        RegistryOps<com.google.gson.JsonElement> ops = RegistryOps.create(
                JsonOps.INSTANCE,
                RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
        return WoodworkingRecipe.Serializer.CODEC.codec().parse(ops, json)
                .getOrThrow();
    }

    private static void expectCodecError(Runnable action, String message) {
        boolean rejected = false;
        try {
            action.run();
        } catch (RuntimeException expected) {
            rejected = true;
        }
        require(rejected, message);
    }

    private static void require(boolean condition, String message) {
        checks++;
        Assertions.require(condition, message);
    }
}
