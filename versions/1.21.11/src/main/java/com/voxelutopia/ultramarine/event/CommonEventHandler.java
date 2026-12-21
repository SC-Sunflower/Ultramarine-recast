package com.voxelutopia.ultramarine.event;

import com.voxelutopia.ultramarine.data.ModBlockTags;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.EntityTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import com.voxelutopia.ultramarine.data.registry.PoiTypeRegistry;
import com.voxelutopia.ultramarine.data.registry.VillagerProfessionRegistry;
import com.voxelutopia.ultramarine.world.block.DecorativeBlock;
import com.voxelutopia.ultramarine.world.entity.TravellingMerchant;
import com.voxelutopia.ultramarine.world.saveddata.TravellingMerchantSpawnData;
import java.util.List;
import java.util.Optional;
import com.voxelutopia.ultramarine.world.block.menu.ChiselTableMenu;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingWorkbenchMenu;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerTrades.ItemListing;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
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
        villagerTraders();
    }

    public static void refreshMenuRecipes(AbstractContainerMenu menu) {
        if (menu instanceof ChiselTableMenu chisel) {
            chisel.createResult();
        } else if (menu instanceof WoodworkingWorkbenchMenu woodworking) {
            woodworking.refreshRecipesAfterReload();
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
        ServerTickEvents.START_WORLD_TICK.register(world -> {
            if (world.isClientSide() || world.dimension() != Level.OVERWORLD) {
                return;
            }
            ServerLevel level = (ServerLevel) world;
            if (!level.getGameRules().get(GameRules.SPAWN_WANDERING_TRADERS)
                || !level.getGameRules().get(GameRules.SPAWN_MOBS)
                || !level.getGameRules().get(GameRules.ADVANCE_TIME)) {
                return;
            }
            if (level.getDayTime() % 24000 != 0) return;
            TravellingMerchantSpawnData spawnData = level.getDataStorage().computeIfAbsent(TravellingMerchantSpawnData.TYPE);
            if (level.random.nextInt(100) < spawnData.getSpawnChance()) {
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
                poi -> poi.value() == PoiTypeRegistry.TRADE_POI.get(),
                pos -> true,
                blockpos,
                32,
                PoiManager.Occupancy.ANY
            )
            .ifPresent(pos -> {
                BlockPos potentialSpawn = null;
                for (int i = 0; i < 10; ++i) {
                    int x = pos.getX() + world.random.nextInt(8) - 4;
                    int z = pos.getZ() + world.random.nextInt(8) - 4;
                    int y = world.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                    BlockPos rolledPos = new BlockPos(x, y, z);
                    if (SpawnPlacements.isSpawnPositionOk(EntityType.WANDERING_TRADER, world, rolledPos)) {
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
                    merchant.setWanderTarget(potentialSpawn);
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

    private static void villagerTraders() {
        EntityEvents.VILLAGER_TRADE
            .register(
                (EntityEvents.VillagerTrade)(trades, profession) -> {
                    if (profession == BuiltInRegistries.VILLAGER_PROFESSION.get(VillagerProfession.MASON).orElseThrow().value()) {
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 5), new ItemStack(ItemRegistry.RAW_HEMATITE.get(), 2), 12, 10, 0.05F));
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 5), new ItemStack(ItemRegistry.MAGNESITE.get(), 2), 12, 10, 0.05F));
                        ((List<ItemListing>)trades.get(5))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 10), new ItemStack(ItemRegistry.JADE.get(), 1), 6, 20, 0.05F));
                    }

                    if (profession == BuiltInRegistries.VILLAGER_PROFESSION.get(VillagerProfession.TOOLSMITH).orElseThrow().value()) {
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 6), new ItemStack(ItemRegistry.BRONZE_INGOT.get(), 1), 12, 10, 0.05F));
                        ((List<ItemListing>)trades.get(5))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 40), new ItemStack(ItemRegistry.CARRIAGE.get(), 1), 1, 10, 0.05F));
                    }

                    if (profession == BuiltInRegistries.VILLAGER_PROFESSION.get(VillagerProfession.FARMER).orElseThrow().value()) {
                        ((List<ItemListing>)trades.get(3))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 4), new ItemStack(ItemRegistry.POLISHED_ROSEWOOD_PLANK.get(), 8), 12, 5, 0.05F));
                        ((List<ItemListing>)trades.get(3))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 4), new ItemStack(ItemRegistry.POLISHED_EBONY_PLANK.get(), 8), 12, 5, 0.05F));
                        ((List<ItemListing>)trades.get(3))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 30), new ItemStack(ItemRegistry.SILK.get(), 4), 4, 10, 0.05F));
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost((ItemRegistry.EMPTY_BAMBOO_TEA_BASKET.get()), 1), Optional.of(new ItemCost(Items.EMERALD, 20)), new ItemStack(ItemRegistry.BAMBOO_TEA_BASKET.get(), 1), 4, 10, 0.05F));
                    }

                    if (profession == BuiltInRegistries.VILLAGER_PROFESSION.get(VillagerProfession.LIBRARIAN).orElseThrow().value()) {
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 20), new ItemStack(ItemRegistry.XUAN_PAPER.get(), 4), 10, 20, 0.05F));
                        ((List<ItemListing>)trades.get(5))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 30), new ItemStack(ItemRegistry.PORCELAIN_TEAPOT.get(), 1), 2, 20, 0.05F));
                    }

                    if (profession == BuiltInRegistries.VILLAGER_PROFESSION.get(VillagerProfession.CLERIC).orElseThrow().value()) {
                        ((List<ItemListing>)trades.get(5))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 40), new ItemStack(ItemRegistry.SUNDIAL.get(), 1), 1, 20, 0.05F));
                    }

                    if (profession == VillagerProfessionRegistry.COOK.get()) {
                        ((List<ItemListing>)trades.get(1))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost((ItemRegistry.RAW_MEAT.get()), 10), new ItemStack(Items.EMERALD, 1), 12, 2, 0.05F));
                        ((List<ItemListing>)trades.get(1))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.PORKCHOP, 15), new ItemStack(Items.EMERALD, 1), 12, 2, 0.05F));
                        ((List<ItemListing>)trades.get(1))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.BEEF, 15), new ItemStack(Items.EMERALD, 1), 12, 2, 0.05F));
                        ((List<ItemListing>)trades.get(1))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.CHICKEN, 20), new ItemStack(Items.EMERALD, 1), 12, 2, 0.05F));
                        ((List<ItemListing>)trades.get(1))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 8), new ItemStack(ItemRegistry.COOKED_MEAT.get(), 4), 12, 2, 0.05F));
                        ((List<ItemListing>)trades.get(2))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.MUTTON, 15), new ItemStack(Items.EMERALD, 1), 12, 4, 0.05F));
                        ((List<ItemListing>)trades.get(2))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.RABBIT, 15), new ItemStack(Items.EMERALD, 1), 12, 4, 0.05F));
                        ((List<ItemListing>)trades.get(2))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 6), new ItemStack(ItemRegistry.GREASE.get(), 2), 8, 5, 0.05F));
                        ((List<ItemListing>)trades.get(2))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 6), new ItemStack(ItemRegistry.FUR.get(), 2), 8, 5, 0.05F));
                        ((List<ItemListing>)trades.get(3))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.DRIED_KELP, 40), new ItemStack(Items.EMERALD, 2), 15, 8, 0.05F));
                        ((List<ItemListing>)trades.get(3))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.SUGAR, 40), new ItemStack(Items.EMERALD, 1), 20, 8, 0.05F));
                        ((List<ItemListing>)trades.get(3))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EGG, 16), new ItemStack(Items.EMERALD, 1), 20, 8, 0.05F));
                        ((List<ItemListing>)trades.get(3))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12), new ItemStack(ItemRegistry.MUNG_BEAN_CAKE.get(), 4), 12, 10, 0.05F));
                        ((List<ItemListing>)trades.get(3))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12), new ItemStack(ItemRegistry.MOONCAKE.get(), 4), 12, 10, 0.05F));
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12), new ItemStack(ItemRegistry.CABBAGE_BASKET.get(), 1), 3, 20, 0.05F));
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12), new ItemStack(ItemRegistry.CELERY_BASKET.get(), 1), 3, 20, 0.05F));
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12), new ItemStack(ItemRegistry.ORANGE_BASKET.get(), 1), 3, 20, 0.05F));
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12), new ItemStack(ItemRegistry.APPLE_BASKET.get(), 1), 3, 20, 0.05F));
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12), new ItemStack(ItemRegistry.EGGPLANT_BASKET.get(), 1), 3, 20, 0.05F));
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12), new ItemStack(ItemRegistry.PEAR_BASKET.get(), 1), 3, 20, 0.05F));
                        ((List<ItemListing>)trades.get(4))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 5), new ItemStack(ItemRegistry.BAOZI.get(), 2), 6, 20, 0.05F));
                        ((List<ItemListing>)trades.get(5))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 25), new ItemStack(ItemRegistry.XIAOLONGBAO.get(), 1), 2, 30, 0.05F));
                        ((List<ItemListing>)trades.get(5))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 30), new ItemStack(ItemRegistry.WINE_POT.get(), 1), 2, 20, 0.05F));
                        ((List<ItemListing>)trades.get(5))
                            .add((tradeLevel, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 40), new ItemStack(ItemRegistry.BOTTLE_GOURD.get(), 1), 1, 30, 0.05F));
                    }

                    return trades;
                }
            );
    }
}
