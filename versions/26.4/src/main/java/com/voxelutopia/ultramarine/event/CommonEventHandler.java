package com.voxelutopia.ultramarine.event;

import com.voxelutopia.ultramarine.data.ModBlockTags;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.EntityTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.PoiTypeRegistry;
import com.voxelutopia.ultramarine.world.block.DecorativeBlock;
import com.voxelutopia.ultramarine.world.entity.TravellingMerchant;
import com.voxelutopia.ultramarine.world.saveddata.TravellingMerchantSpawnData;
import com.voxelutopia.ultramarine.world.block.menu.ChiselTableMenu;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public class CommonEventHandler {
    public static void init() {
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            if (success) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    refreshMenuRecipes(player.containerMenu);
                }
            }
        });
        breakSpeed();
        travellingMerchantSpawnAttempt();
        registerEntityAttributes();
    }

    public static void refreshMenuRecipes(AbstractContainerMenu menu) {
        if (menu instanceof ChiselTableMenu chisel) {
            chisel.createResult();
        }
    }

    private static void breakSpeed() {
        PlayerEvents.BREAK_SPEED.register((PlayerEvents.BreakSpeed)(player, state, pos, speed) -> {
            if (state.is(ModBlockTags.MINEABLE_WITH_SHEARS)
                 && PlayerEvents.isShearsTool(player.getItemInHand(player.getUsedItemHand()))) {
                speed *= 4.0F;
            }

            return speed;
        });
    }

    private static void travellingMerchantSpawnAttempt() {
        ServerTickEvents.START_LEVEL_TICK.register(world -> {
            if (world.isClientSide() || world.dimension() != Level.OVERWORLD) {
                return;
            }
            ServerLevel level = (ServerLevel) world;
            if (!level.getGameRules().get(GameRules.SPAWN_WANDERING_TRADERS)
                || !level.getGameRules().get(GameRules.SPAWN_MOBS)
                || !level.getGameRules().get(GameRules.ADVANCE_TIME)) {
                return;
            }
            if (level.getOverworldClockTime() % 24000 != 0) {
                return;
            }

            TravellingMerchantSpawnData spawnData = level.getDataStorage()
                .computeIfAbsent(TravellingMerchantSpawnData.TYPE);
            if (level.getRandom().nextInt(100) < spawnData.getSpawnChance()) {
                spawnTrader(level);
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
        BlockPos blockpos = player.blockPosition();
        world.getPoiManager()
            .find(
                poi -> poi.value() == PoiTypeRegistry.TRADE_POI,
                pos -> true,
                blockpos,
                32,
                PoiManager.Occupancy.ANY
            )
            .ifPresent(pos -> {
                BlockPos potentialSpawn = null;
                for (int i = 0; i < 10; ++i) {
                    int x = pos.getX() + world.getRandom().nextInt(8) - 4;
                    int z = pos.getZ() + world.getRandom().nextInt(8) - 4;
                    int y = world.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                    BlockPos rolledPos = new BlockPos(x, y, z);
                    EntityType<?> wanderingTrader = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("wandering_trader"));
                    if (SpawnPlacements.isSpawnPositionOk(wanderingTrader, world, rolledPos)) {
                        potentialSpawn = rolledPos;
                        break;
                    }
                }
                if (potentialSpawn == null) {
                    return;
                }

                boolean hasSpaceAtSpawn = true;
                for (BlockPos checkPos : BlockPos.betweenClosed(potentialSpawn, potentialSpawn.offset(1, 2, 1))) {
                    if (!world.getBlockState(checkPos).getCollisionShape(world, checkPos).isEmpty()) {
                        hasSpaceAtSpawn = false;
                        break;
                    }
                }

                if (hasSpaceAtSpawn && !world.getBiome(pos).is(Biomes.THE_VOID)) {
                    TravellingMerchant merchant = EntityTypeRegistry.TRAVELLING_MERCHANT.get().spawn(world, potentialSpawn, EntitySpawnReason.EVENT);
                    if (merchant == null) {
                        return;
                    }
                    merchant.setDespawnDelay(12000);
                    merchant.setWanderTarget(potentialSpawn);
                    merchant.setHomeTo(potentialSpawn, 8);
                }
            });
    }

    public static void afterBlockPlaced(Level level, BlockPos pos, BlockState placedState) {
        if (!placedState.is(BlockRegistry.BRUSH_AND_INKSTONE.get())) return;
        var below = level.getBlockState(pos.below());
        if (below.is(BlockRegistry.PORCELAIN_INLAID_TABLE.get())) {
            level.setBlock(pos, BlockRegistry.CHISEL_TABLE.get().defaultBlockState()
                 .setValue(DecorativeBlock.FACING,
                         placedState.getValue(DecorativeBlock.FACING)), 3);
        }
    }

    public static void beforeBlockBroken(Level level, BlockPos pos, BlockState brokenState) {
        if (!brokenState.is(BlockRegistry.PORCELAIN_INLAID_TABLE.get())) return;
        BlockPos upperPos = pos.above();
        if (level.getBlockState(upperPos).is(BlockRegistry.CHISEL_TABLE.get())) {
            level.setBlock(upperPos, BlockRegistry.BRUSH_AND_INKSTONE.get().defaultBlockState()
                 .setValue(DecorativeBlock.FACING,
                         brokenState.getValue(DecorativeBlock.FACING)), 3);
        }
    }

    private static void registerEntityAttributes() {
        FabricDefaultAttributeRegistry.register(EntityTypeRegistry.TRAVELLING_MERCHANT.get(), TravellingMerchant.setCustomAttributes());
    }

}
