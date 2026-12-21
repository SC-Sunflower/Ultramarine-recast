package com.voxelutopia.ultramarine.event;

import com.voxelutopia.ultramarine.data.registry.EntityTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.PoiTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.VillagerTradingsRegister;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.world.block.DecorativeBlock;
import com.voxelutopia.ultramarine.data.loot.ModLootModifiers;
import com.voxelutopia.ultramarine.world.block.SnowRoofRidge;
import com.voxelutopia.ultramarine.world.worldgen.ModBiomeModifiers;
import com.voxelutopia.ultramarine.world.entity.TravellingMerchant;
import com.voxelutopia.ultramarine.world.saveddata.TravellingMerchantSpawnData;
import io.github.fabricators_of_create.porting_lib.event.common.BlockEvents;
import com.voxelutopia.ultramarine.world.block.menu.ChiselTableMenu;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingWorkbenchMenu;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import com.voxelutopia.ultramarine.data.ModBlockTags;

public final class CommonEventHandler {
    private CommonEventHandler() {
    }

    public static void init() {
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            if (success) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    refreshMenuRecipes(player.containerMenu);
                }
            }
        });
        ModCommonEventHandler.init();
        VillagerTradingsRegister.register();
        ModLootModifiers.register();
        ModBiomeModifiers.register();
        PlayerEvents.BREAK_SPEED.register((player, state, pos, speed) ->
                state.is(ModBlockTags.MINEABLE_WITH_SHEARS)
                        && PlayerEvents.isShearsTool(player.getItemInHand(player.getUsedItemHand()))
                        ? speed * 4.0F : speed);
        registerSnowRoofHooks();
        registerTravellingMerchantSpawn();
    }

    public static void refreshMenuRecipes(AbstractContainerMenu menu) {
        if (menu instanceof ChiselTableMenu chisel) {
            chisel.createResult();
            chisel.broadcastChanges();
        } else if (menu instanceof WoodworkingWorkbenchMenu woodworking) {
            woodworking.refreshRecipesAfterReload();
        }
    }


    private static void registerSnowRoofHooks() {
        BlockEvents.AFTER_PLACE.register(context -> {
            BlockState placedState = context.getLevel().getBlockState(context.getClickedPos());
            if (!placedState.is(BlockRegistry.BRUSH_AND_INKSTONE.get())) {
                return;
            }

            BlockPos belowPos = context.getClickedPos().below();
            BlockState belowState = context.getLevel().getBlockState(belowPos);
            if (belowState.is(BlockRegistry.PORCELAIN_INLAID_TABLE.get())) {
                context.getLevel().setBlock(context.getClickedPos(),
                        BlockRegistry.CHISEL_TABLE.get().defaultBlockState()
                                .setValue(DecorativeBlock.FACING, placedState.getValue(DecorativeBlock.FACING)), 3);
            }
        });
        BlockEvents.BLOCK_BREAK.register(event -> {
            BlockState brokenState = event.getState();
            if (!brokenState.is(BlockRegistry.PORCELAIN_INLAID_TABLE.get())) {
                return;
            }

            BlockPos upperPos = event.getPos().above();
            if (event.getLevel().getBlockState(upperPos).is(BlockRegistry.CHISEL_TABLE.get())) {
                event.getLevel().setBlock(upperPos,
                        BlockRegistry.BRUSH_AND_INKSTONE.get().defaultBlockState()
                                .setValue(DecorativeBlock.FACING, brokenState.getValue(DecorativeBlock.FACING)), 3);
            }
        });
        BlockEvents.NEIGHBORS_NOTIFY.register(event -> {
            BlockState fallenSnow = event.getState();
            if (event.getLevel().isClientSide() || !fallenSnow.is(Blocks.SNOW)) {
                return;
            }

            BlockPos ridgePos = event.getPos().below();
            BlockState ridgeState = event.getLevel().getBlockState(ridgePos);
            if (!(ridgeState.getBlock() instanceof SnowRoofRidge ridge)
                    || ridgeState.getValue(SnowRoofRidge.SNOW_LAYERS) >= 15) {
                return;
            }

            ridge.handleSnow(ridgeState, event.getLevel(), ridgePos);
            BlockState replacement = SnowRoofRidge.consumeOneSnowLayer(fallenSnow);
            event.getLevel().setBlock(event.getPos(), replacement, 3);
            event.setCanceled(true);
        });
    }

    private static void registerTravellingMerchantSpawn() {
        ServerTickEvents.START_WORLD_TICK.register(world -> {
            if (world.isClientSide() || world.dimension() != Level.OVERWORLD
                    || world.getDayTime() % 24000 != 0
                    || !world.getGameRules().getBoolean(GameRules.RULE_DO_TRADER_SPAWNING)
                    || !world.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                    || !world.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
                return;
            }

            ServerLevel serverLevel = (ServerLevel) world;
            ServerLevelData levelData = (ServerLevelData) serverLevel.getLevelData();
            TravellingMerchantSpawnData spawnData = serverLevel.getDataStorage().computeIfAbsent(
                    TravellingMerchantSpawnData::load, TravellingMerchantSpawnData::create,
                    TravellingMerchantSpawnData.FILE_NAME);
            if (serverLevel.random.nextInt(100) < spawnData.getSpawnChance()) {
                spawnTrader(serverLevel);
                spawnData.resetSpawnChance();
            } else {
                spawnData.increaseSpawnChance();
            }
        });
    }

    private static void spawnTrader(ServerLevel world) {
        ServerPlayer player = world.getRandomPlayer();
        if (player == null) {
            return;
        }

        BlockPos playerPos = player.blockPosition();
        world.getPoiManager().find(
                poi -> poi.value() == PoiTypeRegistry.TRADE_POI.get(),
                pos -> true,
                playerPos,
                32,
                PoiManager.Occupancy.ANY
        ).ifPresent(poiPos -> {
            BlockPos spawnPos = null;
            for (int attempt = 0; attempt < 10; attempt++) {
                int x = poiPos.getX() + world.random.nextInt(8) - 4;
                int z = poiPos.getZ() + world.random.nextInt(8) - 4;
                BlockPos candidate = new BlockPos(x, world.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
                if (NaturalSpawner.isSpawnPositionOk(
                        SpawnPlacements.Type.ON_GROUND, world, candidate, EntityType.WANDERING_TRADER)) {
                    spawnPos = candidate;
                    break;
                }
            }
            if (spawnPos == null || world.getBiome(poiPos).is(Biomes.THE_VOID)) {
                return;
            }

            for (BlockPos occupied : BlockPos.betweenClosed(spawnPos, spawnPos.offset(1, 2, 1))) {
                if (!world.getBlockState(occupied).getCollisionShape(world, occupied).isEmpty()) {
                    return;
                }
            }

            TravellingMerchant merchant = EntityTypeRegistry.TRAVELLING_MERCHANT.get()
                    .spawn(world, spawnPos, MobSpawnType.EVENT);
            if (merchant != null) {
                merchant.setDespawnDelay(12000);
                merchant.setWanderTarget(spawnPos);
                merchant.restrictTo(spawnPos, 8);
            }
        });
    }
}
