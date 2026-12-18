package com.voxelutopia.ultramarine;

import com.voxelutopia.ultramarine.client.event.ModClientRenderEventHandler;
import com.voxelutopia.ultramarine.network.WoodworkingRecipesS2CPayload;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingWorkbenchMenu;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.api.ClientModInitializer;

public final class UltramarineClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModClientRenderEventHandler.onClientSetup();
        ClientPlayNetworking.registerGlobalReceiver(WoodworkingRecipesS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                if (context.client().player != null
                        && context.client().player.containerMenu instanceof WoodworkingWorkbenchMenu menu) {
                    menu.receiveRecipes(payload.menuId(), payload.revision(), payload.input(), payload.results(), payload.recipeIds());
                }
            });
        });
    }
}
