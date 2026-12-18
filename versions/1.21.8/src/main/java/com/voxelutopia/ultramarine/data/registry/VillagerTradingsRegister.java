package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.event.EntityEvents;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

public final class VillagerTradingsRegister {
    private static final List<ItemListing> WANDERER_RARE_TRADES = new ArrayList<>();
    private static boolean wanderingTradesRegistered;
    private static boolean villagerTradesRegistered;

    public static void registerWandererTrades() {
        if (wanderingTradesRegistered) return;
        if (WANDERER_RARE_TRADES.isEmpty()) {
            WANDERER_RARE_TRADES.add((trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 6), new ItemStack(ItemRegistry.INCENSE.get(), 1), 6, 30, 0.05F));
            WANDERER_RARE_TRADES.add((trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 6), new ItemStack(ItemRegistry.SILK.get(), 1), 8, 30, 0.05F));
            WANDERER_RARE_TRADES.add((trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 10), new ItemStack(ItemRegistry.JADE.get(), 1), 2, 30, 0.05F));
            WANDERER_RARE_TRADES.add((trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 12), new ItemStack(ItemRegistry.PAINTING_SCROLL.get(), 1), 1, 30, 0.05F));
            WANDERER_RARE_TRADES.add((trader, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 20), new ItemStack(ItemRegistry.BLUE_AND_WHITE_PORCELAIN_VASE.get(), 1), 1, 30, 0.05F));
        }
        TradeOfferHelper.registerWanderingTraderOffers(builder -> builder.addOffersToPool(
            TradeOfferHelper.WanderingTraderOffersBuilder.SELL_SPECIAL_ITEMS_POOL, WANDERER_RARE_TRADES));
        wanderingTradesRegistered = true;
    }

    public static void loadTrades() {
        if (villagerTradesRegistered) return;
        for (VillagerProfession profession : BuiltInRegistries.VILLAGER_PROFESSION) {
            Int2ObjectMap<List<ItemListing>> offersByLevel = new Int2ObjectOpenHashMap<>();
            for (int level = 1; level <= 5; level++) offersByLevel.put(level, NonNullList.create());
            offersByLevel = ((EntityEvents.VillagerTrade)EntityEvents.VILLAGER_TRADE.invoker())
                .modifyVillagerTrade(offersByLevel, profession);
            for (Int2ObjectMap.Entry<List<ItemListing>> entry : offersByLevel.int2ObjectEntrySet()) {
                if (entry.getValue().isEmpty()) continue;
                int level = entry.getIntKey();
                List<ItemListing> offers = List.copyOf(entry.getValue());
                ResourceKey<VillagerProfession> professionKey = BuiltInRegistries.VILLAGER_PROFESSION.getResourceKey(profession)
                    .orElseThrow(() -> new IllegalStateException("Unregistered villager profession: " + profession));
                TradeOfferHelper.registerVillagerOffers(professionKey, level, factories -> factories.addAll(offers));
            }
        }
        villagerTradesRegistered = true;
    }

    private VillagerTradingsRegister() {}
}
