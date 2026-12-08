package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.event.EntityEvents;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerTrades.ItemListing;
import net.minecraft.world.level.gamerules.GameRules;
import com.voxelutopia.ultramarine.Assertions;

public final class TradeAndGameRuleRegressionChecks {
    private static int checks;

    private TradeAndGameRuleRegressionChecks() {
    }

    public static int run() {
        require(GameRules.SPAWN_WANDERING_TRADERS.defaultValue(),
                "wandering trader spawning remains enabled by the target game rule");
        require(GameRules.SPAWN_MOBS.defaultValue(),
                "mob spawning remains enabled by the target game rule");
        require(GameRules.ADVANCE_TIME.defaultValue(),
                "daylight progression remains enabled by the target game rule");

        var itemListingMethod = java.util.Arrays.stream(ItemListing.class.getMethods())
                .filter(method -> method.getName().equals("getOffer"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("villager item listing exposes getOffer"));
        require(itemListingMethod.getParameterCount() == 3,
                "1.21.11 trade listings receive level, entity, and random source");

        Int2ObjectOpenHashMap<List<ItemListing>> masonTrades = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= 5; level++) {
            masonTrades.put(level, new ArrayList<>());
        }
        var mason = BuiltInRegistries.VILLAGER_PROFESSION.get(VillagerProfession.MASON)
                .orElseThrow().value();
        EntityEvents.VILLAGER_TRADE.invoker().modifyVillagerTrade(masonTrades, mason);
        require(masonTrades.get(4).size() == 2,
                "mason expert trade callback adds the two ore offers");
        require(masonTrades.get(5).size() == 1,
                "mason master trade callback adds the jade offer");
        return checks;
    }

    private static void require(boolean condition, String message) {
        checks++;
        Assertions.require(condition, message);
    }
}
