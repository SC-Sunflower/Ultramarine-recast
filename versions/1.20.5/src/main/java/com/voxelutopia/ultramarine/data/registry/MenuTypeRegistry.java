package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.BuiltInRegistries;

import com.voxelutopia.ultramarine.world.block.menu.BrickKilnMenu;
import com.voxelutopia.ultramarine.world.block.menu.ChiselTableMenu;
import com.voxelutopia.ultramarine.world.block.menu.ContainerDecorativeBlockMenu;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingWorkbenchMenu;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class MenuTypeRegistry {
public static final Registered<MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X1 = RegistrySupport.register(BuiltInRegistries.MENU, "container_decorative_block_menu_generic_9x1",
            () -> new MenuType<>((MenuFactory<ContainerDecorativeBlockMenu>) (windowId, inv, data) -> ContainerDecorativeBlockMenu.genericOneRow(windowId, inv), FeatureFlags.DEFAULT_FLAGS));
    public static final Registered<MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X3 = RegistrySupport.register(BuiltInRegistries.MENU, "container_decorative_block_menu_generic_9x3",
            () -> new MenuType<>((MenuFactory<ContainerDecorativeBlockMenu>) (windowId, inv, data) -> ContainerDecorativeBlockMenu.genericThreeRows(windowId, inv), FeatureFlags.DEFAULT_FLAGS));
    public static final Registered<MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X6 = RegistrySupport.register(BuiltInRegistries.MENU, "container_decorative_block_menu_generic_9x6",
            () -> new MenuType<>((MenuFactory<ContainerDecorativeBlockMenu>) (windowId, inv, data) -> ContainerDecorativeBlockMenu.genericSixRows(windowId, inv), FeatureFlags.DEFAULT_FLAGS));
    public static final Registered<MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_FOOD_9X3 = RegistrySupport.register(BuiltInRegistries.MENU, "container_decorative_block_menu_food_9x3",
            () -> new MenuType<>((MenuFactory<ContainerDecorativeBlockMenu>) (windowId, inv, data) -> ContainerDecorativeBlockMenu.foodThreeRows(windowId, inv), FeatureFlags.DEFAULT_FLAGS));
    public static final Registered<MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_FOOD_9X6 = RegistrySupport.register(BuiltInRegistries.MENU, "container_decorative_block_menu_food_9x6",
            () -> new MenuType<>((MenuFactory<ContainerDecorativeBlockMenu>) (windowId, inv, data) -> ContainerDecorativeBlockMenu.foodSixRows(windowId, inv), FeatureFlags.DEFAULT_FLAGS));
    public static final Registered<MenuType<WoodworkingWorkbenchMenu>> WOODWORKING_WORKBENCH = RegistrySupport.register(BuiltInRegistries.MENU, "woodworking_workbench",
            () -> new MenuType<>((MenuFactory<WoodworkingWorkbenchMenu>) (windowId, inv, data) -> new WoodworkingWorkbenchMenu(windowId, inv), FeatureFlags.DEFAULT_FLAGS));
    public static final Registered<MenuType<BrickKilnMenu>> BRICK_KILN = RegistrySupport.register(BuiltInRegistries.MENU, "brick_kiln",
            () -> new ExtendedScreenHandlerType<>((windowId, inv, pos) -> new BrickKilnMenu(windowId, pos, inv), BlockPos.STREAM_CODEC.cast()));
    public static final Registered<MenuType<ChiselTableMenu>> CHISEL_TABLE = RegistrySupport.register(BuiltInRegistries.MENU, "chisel_table",
            () -> new MenuType<>((MenuFactory<ChiselTableMenu>) (windowId, inv, data) -> new ChiselTableMenu(windowId, inv), FeatureFlags.DEFAULT_FLAGS));

}
