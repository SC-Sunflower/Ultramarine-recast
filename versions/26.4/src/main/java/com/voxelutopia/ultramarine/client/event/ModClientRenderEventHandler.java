package com.voxelutopia.ultramarine.client.event;

import com.voxelutopia.ultramarine.client.render.SeatEntityRenderer;
import com.voxelutopia.ultramarine.client.screen.BrickKilnScreen;
import com.voxelutopia.ultramarine.client.screen.ChiselTableScreen;
import com.voxelutopia.ultramarine.client.screen.ContainerDecorativeBlockScreen;
import com.voxelutopia.ultramarine.client.screen.WoodworkingWorkbenchScreen;
import com.voxelutopia.ultramarine.data.registry.EntityTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.MenuTypeRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.WanderingTraderRenderer;
import net.minecraft.core.WritableRegistry;

public class ModClientRenderEventHandler {
    public static void onClientSetup() {
        registerMenuScreens();
        registerEntityRenderers();
    }

    private static void registerMenuScreens() {
        var screens = (WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN;
        MenuScreens.register(screens, MenuTypeRegistry.CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X1.get(), ContainerDecorativeBlockScreen::new);
        MenuScreens.register(screens, MenuTypeRegistry.CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X3.get(), ContainerDecorativeBlockScreen::new);
        MenuScreens.register(screens, MenuTypeRegistry.CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X6.get(), ContainerDecorativeBlockScreen::new);
        MenuScreens.register(screens, MenuTypeRegistry.CONTAINER_DECORATIVE_BLOCK_MENU_FOOD_9X3.get(), ContainerDecorativeBlockScreen::new);
        MenuScreens.register(screens, MenuTypeRegistry.CONTAINER_DECORATIVE_BLOCK_MENU_FOOD_9X6.get(), ContainerDecorativeBlockScreen::new);
        MenuScreens.register(screens, MenuTypeRegistry.BRICK_KILN.get(), BrickKilnScreen::new);
        MenuScreens.register(screens, MenuTypeRegistry.CHISEL_TABLE.get(), ChiselTableScreen::new);
        MenuScreens.register(screens, MenuTypeRegistry.WOODWORKING_WORKBENCH.get(), WoodworkingWorkbenchScreen::new);
    }

    private static void registerEntityRenderers() {
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityTypeRegistry.SEAT.get(), SeatEntityRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityTypeRegistry.TRAVELLING_MERCHANT.get(), WanderingTraderRenderer::new);
    }
}
