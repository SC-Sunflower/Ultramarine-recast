package com.voxelutopia.ultramarine.compat.rei;

import com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe;
import com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe;
import com.voxelutopia.ultramarine.data.RecipeManagerAccess;
import com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe;
import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import com.voxelutopia.ultramarine.world.entity.TravellingMerchant;
import java.util.List;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.trading.MerchantOffer;
import me.shedaniel.math.Rectangle;
import com.voxelutopia.ultramarine.client.screen.BrickKilnScreen;
import com.voxelutopia.ultramarine.client.screen.ChiselTableScreen;

public class UltramarineReiPlugin implements REIClientPlugin {

    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new UltramarineCategory<>(UltramarineReiCategories.WOODWORKING,
                UltramarineReiCategories.WOODWORKING_TITLE, new ItemStack(ItemRegistry.WOODWORKING_WORKBENCH.get())));
        registry.add(new UltramarineCategory<>(UltramarineReiCategories.CHISEL_TABLE,
                UltramarineReiCategories.CHISEL_TABLE_TITLE, new ItemStack(ItemRegistry.CHISEL_TABLE.get())));
        registry.add(new UltramarineCategory<>(UltramarineReiCategories.COMPOSITE_SMELTING,
                UltramarineReiCategories.COMPOSITE_SMELTING_TITLE, new ItemStack(ItemRegistry.BRICK_KILN.get())));
        registry.add(new UltramarineCategory<>(UltramarineReiCategories.TRAVELLING_MERCHANT,
                UltramarineReiCategories.TRAVELLING_MERCHANT_TITLE, new ItemStack(ItemRegistry.TEAHOUSE_FLAG.get())));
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
        RecipeManager recipeManager = RecipeManagerAccess.get(minecraft.level);

        for (var holder : RecipeManagerAccess.getAllRecipesFor(recipeManager, RecipeTypeRegistry.WOODWORKING.get())) {
            WoodworkingRecipe woodworking = holder.value();
            registry.add(new UltramarineReiDisplays.Woodworking(
                    List.of(EntryIngredients.ofIngredient(woodworking.getIngredient())),
                    List.of(EntryIngredients.of(woodworking.getResult()))));
        }
        for (var holder : RecipeManagerAccess.getAllRecipesFor(recipeManager, RecipeTypeRegistry.CHISEL_TABLE.get())) {
            ChiselTableRecipe chisel = holder.value();
            List<EntryIngredient> inputs = new ArrayList<>();
            inputs.add(EntryIngredients.ofIngredient(chisel.getMaterial()));
            inputs.add(EntryIngredients.ofIngredient(chisel.getTemplate()));
            chisel.getColors().stream().map(EntryIngredients::ofIngredient).forEach(inputs::add);
            registry.add(new UltramarineReiDisplays.ChiselTable(
                    inputs,
                    List.of(EntryIngredients.of(chisel.getResult()))));
        }
        for (var holder : RecipeManagerAccess.getAllRecipesFor(recipeManager, RecipeTypeRegistry.COMPOSITE_SMELTING.get())) {
            CompositeSmeltingRecipe smelting = holder.value();
            registry.add(new UltramarineReiDisplays.CompositeSmelting(
                    List.of(EntryIngredients.ofIngredient(smelting.getPrimaryIngredient()),
                            EntryIngredients.ofIngredient(smelting.getSecondaryIngredient())),
                    List.of(EntryIngredients.of(smelting.getResult()))));
        }
        for (MerchantOffer offer : TravellingMerchant.getTradeOptions()) {
            registry.add(new UltramarineReiDisplays.TravellingMerchant(
                    List.of(EntryIngredients.of(offer.getBaseCostA())),
                    List.of(EntryIngredients.of(offer.getResult()))));
        }
    }

    @Override
    public void registerScreens(ScreenRegistry registry) {
        registry.registerContainerClickArea(new Rectangle(78, 32, 28, 23), BrickKilnScreen.class,
                UltramarineReiCategories.COMPOSITE_SMELTING);
        registry.registerContainerClickArea(new Rectangle(79, 24, 18, 30), ChiselTableScreen.class,
                UltramarineReiCategories.CHISEL_TABLE);
    }
}
