package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.Ultramarine;
import com.voxelutopia.ultramarine.world.block.menu.BrickKilnMenu;
import com.voxelutopia.ultramarine.world.block.menu.ChiselTableMenu;
import com.voxelutopia.ultramarine.world.block.menu.ContainerDecorativeBlockMenu;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingWorkbenchMenu;
import java.util.List;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.MenuType;
import com.voxelutopia.ultramarine.util.IMenuType;

public class MenuTypeRegistry {

    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, Ultramarine.MOD_ID);

    public static final DeferredHolder<MenuType<?>,MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X1 = MENU_TYPES.register("container_decorative_block_menu_generic_9x1",
            () -> IMenuType.create((windowId, inv, data) -> ContainerDecorativeBlockMenu.genericOneRow(windowId, inv)));
    public static final DeferredHolder<MenuType<?>,MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X3 = MENU_TYPES.register("container_decorative_block_menu_generic_9x3",
            () -> IMenuType.create((windowId, inv, data) -> ContainerDecorativeBlockMenu.genericThreeRows(windowId, inv)));
    public static final DeferredHolder<MenuType<?>,MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X6 = MENU_TYPES.register("container_decorative_block_menu_generic_9x6",
            () -> IMenuType.create((windowId, inv, data) -> ContainerDecorativeBlockMenu.genericSixRows(windowId, inv)));
    public static final DeferredHolder<MenuType<?>,MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_FOOD_9X3 = MENU_TYPES.register("container_decorative_block_menu_food_9x3",
            () -> IMenuType.create((windowId, inv, data) -> ContainerDecorativeBlockMenu.foodThreeRows(windowId, inv)));
    public static final DeferredHolder<MenuType<?>,MenuType<ContainerDecorativeBlockMenu>> CONTAINER_DECORATIVE_BLOCK_MENU_FOOD_9X6 = MENU_TYPES.register("container_decorative_block_menu_food_9x6",
            () -> IMenuType.create((windowId, inv, data) -> ContainerDecorativeBlockMenu.foodSixRows(windowId, inv)));
    public static final DeferredHolder<MenuType<?>,MenuType<WoodworkingWorkbenchMenu>> WOODWORKING_WORKBENCH = MENU_TYPES.register("woodworking_workbench",
            () -> new ExtendedScreenHandlerType<WoodworkingWorkbenchMenu, List<Ingredient>>(
                    WoodworkingWorkbenchMenu::new, Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list())));
    public static final DeferredHolder<MenuType<?>,MenuType<BrickKilnMenu>> BRICK_KILN = MENU_TYPES.register("brick_kiln",
            () -> new ExtendedScreenHandlerType<>((windowId, inv, pos) -> new BrickKilnMenu(windowId, pos, inv), BlockPos.STREAM_CODEC));
    public static final DeferredHolder<MenuType<?>,MenuType<ChiselTableMenu>> CHISEL_TABLE = MENU_TYPES.register("chisel_table",
            () -> IMenuType.create((windowId, inv, data) -> new ChiselTableMenu(windowId, inv)));

}
