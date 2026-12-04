package com.voxelutopia.ultramarine;

import com.voxelutopia.ultramarine.event.CommonEventHandler;
import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.CreativeTabRegistry;
import com.voxelutopia.ultramarine.data.registry.EntityTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import com.voxelutopia.ultramarine.data.registry.MenuTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.PoiTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeSerializerRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.SoundRegistry;
import com.voxelutopia.ultramarine.data.registry.VillagerProfessionRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Ultramarine implements ModInitializer {
    public static final String MOD_ID = "ultramarine";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        BlockRegistry.CYAN_BRICKS.get();
        ItemRegistry.CYAN_BRICKS.get();
        BlockEntityRegistry.CONTAINER_DECORATIVE_BLOCK.get();
        ItemStorage.SIDED.registerForBlockEntity((kiln, direction) -> {
            if (direction == null) return null;
            return switch (direction) {
                case UP -> kiln.getFuelStorage();
                case DOWN -> kiln.getResultHandler();
                case NORTH, SOUTH, EAST, WEST -> kiln.getIngredientsHandler();
            };
        }, BlockEntityRegistry.BRICK_KILN.get());
        EntityTypeRegistry.SEAT.get();
        PoiTypeRegistry.COOKING_POI.get();
        VillagerProfessionRegistry.COOK.get();
        MenuTypeRegistry.CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X1.get();
        RecipeTypeRegistry.WOODWORKING.get();
        RecipeSerializerRegistry.WOODWORKING_SERIALIZER.get();
        SoundRegistry.BAMBOO_WOOD_HIT.get();
        CreativeTabRegistry.MATERIALS.get();
        LOGGER.info("Ultramarine Mod Loading...");
        CommonEventHandler.init();
    }

    public static Logger getLogger() {
        return LOGGER;
    }
}
