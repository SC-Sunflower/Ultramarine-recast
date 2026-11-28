package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.event.EntityEvents;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.entity.npc.villager.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.trading.ItemCost;
import org.apache.commons.lang3.tuple.Pair;

public class VillagerTradingsRegister {
   // Trades added by this mod, kept separate from the vanilla tables so the live
   // tables can be merged instead of replaced (other mods may register trades too).
   private static final List<ItemListing> WANDERER_RARE_TRADES = new ArrayList<>();
   private static boolean wanderingTradesApplied;
   private static boolean villagerTradesApplied;

   public static void loadTrades() {
      ServerLifecycleEvents.SERVER_STARTING.register((ServerStarting)server -> {
         postWandererEvent();
         postVillagerEvents();
      });
   }

   public static void registerWandererTrades() {
      if (!WANDERER_RARE_TRADES.isEmpty()) {
         return;
      }
      WANDERER_RARE_TRADES.add((level, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 6), new ItemStack(ItemRegistry.INCENSE, 1), 6, 30, 0.05F));
      WANDERER_RARE_TRADES.add((level, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 6), new ItemStack(ItemRegistry.SILK, 1), 8, 30, 0.05F));
      WANDERER_RARE_TRADES.add((level, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 10), new ItemStack(ItemRegistry.JADE, 1), 2, 30, 0.05F));
      WANDERER_RARE_TRADES.add((level, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12), new ItemStack(ItemRegistry.PAINTING_SCROLL, 1), 1, 30, 0.05F));
      WANDERER_RARE_TRADES.add((level, trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 20), new ItemStack(ItemRegistry.BLUE_AND_WHITE_PORCELAIN_VASE, 1), 1, 30, 0.05F));
   }

   private static void postWandererEvent() {
      if (wanderingTradesApplied) {
         return;
      }
      // The pair's integer is the number drawn, not a tier. Two vanilla
      // pools draw two offers, so address the special pool by Fabric's stable ID.
      TradeOfferHelper.registerWanderingTraderOffers(builder -> builder.addOffersToPool(
         TradeOfferHelper.WanderingTraderOffersBuilder.SELL_SPECIAL_ITEMS_POOL, WANDERER_RARE_TRADES));
      wanderingTradesApplied = true;
   }

   private static void postVillagerEvents() {
      if (villagerTradesApplied) {
         return;
      }
      if (!(VillagerTrades.EXPERIMENTAL_TRADES instanceof HashMap)) {
         Map<ResourceKey<VillagerProfession>, Int2ObjectMap<ItemListing[]>> experimental = new HashMap<>(VillagerTrades.EXPERIMENTAL_TRADES);
         for (Map.Entry<ResourceKey<VillagerProfession>, Int2ObjectMap<ItemListing[]>> entry : VillagerTrades.TRADES.entrySet()) {
            experimental.putIfAbsent(entry.getKey(), entry.getValue());
         }
         VillagerTrades.EXPERIMENTAL_TRADES = experimental;
      }
      for (VillagerProfession prof : BuiltInRegistries.VILLAGER_PROFESSION) {
         ResourceKey<VillagerProfession> key = BuiltInRegistries.VILLAGER_PROFESSION.getResourceKey(prof).orElse(null);
         if (key == null) {
            continue;
         }
         // Keep vanilla and experimental trade rebalance tables aligned while
         // preserving offers registered by other mods in each table.
         VillagerTrades.TRADES.put(key, modifyVillagerTrades(prof, VillagerTrades.TRADES.get(key)));
         VillagerTrades.EXPERIMENTAL_TRADES.put(key, modifyVillagerTrades(prof, VillagerTrades.EXPERIMENTAL_TRADES.get(key)));
      }
      villagerTradesApplied = true;
   }

   private static Int2ObjectMap<ItemListing[]> modifyVillagerTrades(VillagerProfession prof, Int2ObjectMap<ItemListing[]> current) {
      Int2ObjectMap<List<ItemListing>> mutableTrades = new Int2ObjectOpenHashMap<>();
      for (int i = 1; i < 6; i++) {
         mutableTrades.put(i, NonNullList.create());
      }
      if (current != null) {
         for (Int2ObjectMap.Entry<ItemListing[]> entry : current.int2ObjectEntrySet()) {
            mutableTrades.computeIfAbsent(entry.getIntKey(), key -> NonNullList.create())
               .addAll(Arrays.asList(safeTrades(entry.getValue())));
         }
      }
      ((EntityEvents.VillagerTrade)EntityEvents.VILLAGER_TRADE.invoker()).modifyVillagerTrade(mutableTrades, prof);
      Int2ObjectMap<ItemListing[]> updated = new Int2ObjectOpenHashMap<>();
      for (Int2ObjectMap.Entry<List<ItemListing>> entry : mutableTrades.int2ObjectEntrySet()) {
         updated.put(entry.getIntKey(), entry.getValue().toArray(new ItemListing[0]));
      }
      return updated;
   }

   private static ItemListing[] safeTrades(ItemListing[] arr) {
      return arr == null ? new ItemListing[0] : arr;
   }
}
