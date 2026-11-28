package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.event.EntityEvents;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarting;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

public class VillagerTradingsRegister {
   // Trades added by this mod, kept separate from the vanilla tables so the live
   // tables can be merged instead of replaced (other mods may register trades too).
   private static final List<ItemListing> WANDERER_RARE_TRADES = new ArrayList<>();
   private static boolean tradesApplied;

   public static void loadTrades() {
      ServerLifecycleEvents.SERVER_STARTING.register((ServerStarting)server -> {
         postWandererEvent();
         postVillagerEvents();
      });
   }

   // Ported from Ultramarine 0.5.1 (Forge WandererTradesEvent): rare trades for the vanilla
   // wandering trader. Must be called before the server starts (from the mod initializer).
   public static void registerWandererTrades() {
      WANDERER_RARE_TRADES.add((trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 6), new ItemStack(ItemRegistry.INCENSE, 1), 6, 30, 0.05F));
      WANDERER_RARE_TRADES.add((trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 6), new ItemStack(ItemRegistry.SILK, 1), 8, 30, 0.05F));
      WANDERER_RARE_TRADES.add((trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 10), new ItemStack(ItemRegistry.JADE, 1), 2, 30, 0.05F));
      WANDERER_RARE_TRADES.add((trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12), new ItemStack(ItemRegistry.PAINTING_SCROLL, 1), 1, 30, 0.05F));
      WANDERER_RARE_TRADES.add((trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 20), new ItemStack(ItemRegistry.BLUE_AND_WHITE_PORCELAIN_VASE, 1), 1, 30, 0.05F));
   }

   private static void postWandererEvent() {
      if (tradesApplied) {
         return;
      }
      TradeOfferHelper.registerWanderingTraderOffers(2, offers -> offers.addAll(WANDERER_RARE_TRADES));
      TradeOfferHelper.registerRebalancedWanderingTraderOffers(builder -> builder.addOffersToPool(
         TradeOfferHelper.WanderingTraderOffersBuilder.SELL_SPECIAL_ITEMS_POOL, WANDERER_RARE_TRADES));
   }

   private static void postVillagerEvents() {
      if (tradesApplied) {
         return;
      }
      for (VillagerProfession profession : BuiltInRegistries.VILLAGER_PROFESSION) {
         Int2ObjectMap<List<ItemListing>> offersByLevel = new Int2ObjectOpenHashMap<>();
         for (int level = 1; level <= 5; level++) {
            offersByLevel.put(level, NonNullList.create());
         }
         offersByLevel = ((EntityEvents.VillagerTrade)EntityEvents.VILLAGER_TRADE.invoker())
            .modifyVillagerTrade(offersByLevel, profession);
         for (Int2ObjectMap.Entry<List<ItemListing>> entry : offersByLevel.int2ObjectEntrySet()) {
            if (entry.getValue().isEmpty()) {
               continue;
            }
            int level = entry.getIntKey();
            List<ItemListing> offers = List.copyOf(entry.getValue());
            TradeOfferHelper.registerVillagerOffers(profession, level, factories -> factories.addAll(offers));
         }
      }
      tradesApplied = true;
   }

   private static ItemListing[] safeTrades(ItemListing[] arr) {
      return arr == null ? new ItemListing[0] : arr;
   }
}
