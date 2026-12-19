package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.Registry;

import com.voxelutopia.ultramarine.world.block.menu.BrickKilnMenu;
import com.voxelutopia.ultramarine.world.block.menu.ChiselTableMenu;
import com.voxelutopia.ultramarine.world.block.menu.ContainerDecorativeBlockMenu;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingWorkbenchMenu;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.world.inventory.MenuType;

public class MenuTypeRegistry {
public static final Registered<MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X1 = RegistrySupport.register(Registry.MENU, "container_decorative_block_menu_generic_9x1",
            () -> new MenuType<>((MenuFactory<ContainerDecorativeBlockMenu>) (windowId, inv, data) -> ContainerDecorativeBlockMenu.genericOneRow(windowId, inv)));
    public static final Registered<MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X3 = RegistrySupport.register(Registry.MENU, "container_decorative_block_menu_generic_9x3",
            () -> new MenuType<>((MenuFactory<ContainerDecorativeBlockMenu>) (windowId, inv, data) -> ContainerDecorativeBlockMenu.genericThreeRows(windowId, inv)));
    public static final Registered<MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X6 = RegistrySupport.register(Registry.MENU, "container_decorative_block_menu_generic_9x6",
            () -> new MenuType<>((MenuFactory<ContainerDecorativeBlockMenu>) (windowId, inv, data) -> ContainerDecorativeBlockMenu.genericSixRows(windowId, inv)));
    public static final Registered<MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_FOOD_9X3 = RegistrySupport.register(Registry.MENU, "container_decorative_block_menu_food_9x3",
            () -> new MenuType<>((MenuFactory<ContainerDecorativeBlockMenu>) (windowId, inv, data) -> ContainerDecorativeBlockMenu.foodThreeRows(windowId, inv)));
    public static final Registered<MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_FOOD_9X6 = RegistrySupport.register(Registry.MENU, "container_decorative_block_menu_food_9x6",
            () -> new MenuType<>((MenuFactory<ContainerDecorativeBlockMenu>) (windowId, inv, data) -> ContainerDecorativeBlockMenu.foodSixRows(windowId, inv)));
    public static final Registered<MenuType<WoodworkingWorkbenchMenu>> WOODWORKING_WORKBENCH = RegistrySupport.register(Registry.MENU, "woodworking_workbench",
            () -> new MenuType<>((MenuFactory<WoodworkingWorkbenchMenu>) (windowId, inv, data) -> new WoodworkingWorkbenchMenu(windowId, inv)));
    public static final Registered<MenuType<BrickKilnMenu>> BRICK_KILN = RegistrySupport.register(Registry.MENU, "brick_kiln",
            () -> new ExtendedScreenHandlerType<>((windowId, inv, data) -> new BrickKilnMenu(windowId, data.readBlockPos(), inv)));
    public static final Registered<MenuType<ChiselTableMenu>> CHISEL_TABLE = RegistrySupport.register(Registry.MENU, "chisel_table",
            () -> new MenuType<>((MenuFactory<ChiselTableMenu>) (windowId, inv, data) -> new ChiselTableMenu(windowId, inv)));

}
