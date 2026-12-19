package com.voxelutopia.ultramarine.compat.rei;

import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import com.voxelutopia.ultramarine.world.entity.TravellingMerchant;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import me.shedaniel.math.Rectangle;
import com.voxelutopia.ultramarine.client.screen.BrickKilnScreen;
import com.voxelutopia.ultramarine.client.screen.ChiselTableScreen;
import com.voxelutopia.ultramarine.client.screen.WoodworkingWorkbenchScreen;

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
        for (MerchantOffer offer : TravellingMerchant.getTradeOptions()) {
            List<EntryIngredient> inputs = new ArrayList<>();
            inputs.add(EntryIngredients.of(offer.getBaseCostA()));
            if (!offer.getCostB().isEmpty()) {
                inputs.add(EntryIngredients.of(offer.getCostB()));
            }
            registry.add(new UltramarineReiDisplays.RecipeDisplay("travelling_merchant", inputs,
                    List.of(EntryIngredients.of(offer.getResult())), Optional.empty()));
        }
    }

    @Override
    public void registerScreens(ScreenRegistry registry) {
        registry.registerContainerClickArea(new Rectangle(52, 14, 64, 54), WoodworkingWorkbenchScreen.class,
                UltramarineReiCategories.WOODWORKING);
        registry.registerContainerClickArea(new Rectangle(78, 32, 28, 23), BrickKilnScreen.class,
                UltramarineReiCategories.COMPOSITE_SMELTING);
        registry.registerContainerClickArea(new Rectangle(79, 24, 18, 30), ChiselTableScreen.class,
                UltramarineReiCategories.CHISEL_TABLE);
    }
}
