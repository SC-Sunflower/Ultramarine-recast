package com.voxelutopia.ultramarine;

import com.voxelutopia.ultramarine.data.loot.LootTableHandler;
import com.voxelutopia.ultramarine.data.registry.*;
import com.voxelutopia.ultramarine.event.CommonEventHandler;
import com.voxelutopia.ultramarine.network.WoodworkingRecipesS2CPayload;
import com.voxelutopia.ultramarine.world.worldgen.ModBiomeModifiers;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Ultramarine implements ModInitializer {
    public static final String MOD_ID = "ultramarine";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(
                WoodworkingRecipesS2CPayload.TYPE,
                WoodworkingRecipesS2CPayload.STREAM_CODEC);
        BlockRegistry.BLOCKS.registerAll();
        ItemRegistry.ITEMS.registerAll();
        SoundRegistry.SOUND_EVENT.registerAll();
        CreativeTabRegistry.CREATIVE_TABS.registerAll();
        BlockEntityRegistry.BLOCK_ENTITIES.registerAll();
        ItemStorage.SIDED.registerForBlockEntity((kiln, direction) -> {
            if (direction == null) return null;
            return switch (direction) {
                case UP -> kiln.getFuelStorage();
                case DOWN -> kiln.getResultHandler();
                case NORTH, SOUTH, EAST, WEST -> kiln.getIngredientsHandler();
            };
        }, BlockEntityRegistry.BRICK_KILN.get());
        EntityTypeRegistry.ENTITIES.registerAll();
        PoiTypeRegistry.registerModPOI();
        VillagerProfessionRegistry.PROFESSIONS.registerAll();
        MenuTypeRegistry.MENU_TYPES.registerAll();
        RecipeTypeRegistry.RECIPE_TYPES.registerAll();
        RecipeSerializerRegistry.RECIPE_SERIALIZERS.registerAll();
        net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization.synchronizeRecipeSerializer(
                RecipeSerializerRegistry.WOODWORKING_SERIALIZER.get());
        ModBiomeModifiers.register();
        LootTableHandler.register();
        bindDefaultItemComponents();
        CommonEventHandler.init();

        LOGGER.info("Ultramarine Mod Loading...");
    }

    public static Logger getLogger() {
        return LOGGER;
    }

    private static void bindDefaultItemComponents() {
        var lookup = VanillaRegistries.createWorldLookup();
        for (var pending : BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(lookup)) {
            pending.forEach((holder, components) -> {
                if (!holder.areComponentsBound()) holder.bindComponents(components);
            });
        }
    }
}
