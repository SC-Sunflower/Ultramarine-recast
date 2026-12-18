package com.voxelutopia.ultramarine.data.registry;

import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import java.util.Optional;

public final class VillagerTradingsRegister {
    private static boolean registered;

    private VillagerTradingsRegister() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        add(VillagerProfession.MASON, 4, Items.EMERALD, 5, ItemRegistry.RAW_HEMATITE.get(), 2, 12, 10);
        add(VillagerProfession.MASON, 4, Items.EMERALD, 5, ItemRegistry.MAGNESITE.get(), 2, 12, 10);
        add(VillagerProfession.MASON, 5, Items.EMERALD, 10, ItemRegistry.JADE.get(), 1, 6, 20);
        add(VillagerProfession.TOOLSMITH, 4, Items.EMERALD, 6, ItemRegistry.BRONZE_INGOT.get(), 1, 12, 10);
        add(VillagerProfession.TOOLSMITH, 5, Items.EMERALD, 40, ItemRegistry.CARRIAGE.get(), 1, 1, 10);

        add(VillagerProfession.FARMER, 3, Items.EMERALD, 4, ItemRegistry.POLISHED_ROSEWOOD_PLANK.get(), 8, 12, 5);
        add(VillagerProfession.FARMER, 3, Items.EMERALD, 4, ItemRegistry.POLISHED_EBONY_PLANK.get(), 8, 12, 5);
        add(VillagerProfession.FARMER, 3, Items.EMERALD, 30, ItemRegistry.SILK.get(), 4, 4, 10);
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.FARMER, 4, factories -> factories.add((trader, random) ->
                new MerchantOffer(new ItemCost(ItemRegistry.EMPTY_BAMBOO_TEA_BASKET.get()),
                        Optional.of(new ItemCost(Items.EMERALD, 20)), new ItemStack(ItemRegistry.BAMBOO_TEA_BASKET.get()), 4, 10, 0.05F)));

        add(VillagerProfession.LIBRARIAN, 4, Items.EMERALD, 20, ItemRegistry.XUAN_PAPER.get(), 4, 10, 20);
        add(VillagerProfession.LIBRARIAN, 5, Items.EMERALD, 30, ItemRegistry.PORCELAIN_TEAPOT.get(), 1, 2, 20);
        add(VillagerProfession.CLERIC, 5, Items.EMERALD, 40, ItemRegistry.SUNDIAL.get(), 1, 1, 20);

        VillagerProfession cook = VillagerProfessionRegistry.COOK.get();
        add(cook, 1, ItemRegistry.RAW_MEAT.get(), 10, Items.EMERALD, 1, 12, 2);
        add(cook, 1, Items.PORKCHOP, 15, Items.EMERALD, 1, 12, 2);
        add(cook, 1, Items.BEEF, 15, Items.EMERALD, 1, 12, 2);
        add(cook, 1, Items.CHICKEN, 20, Items.EMERALD, 1, 12, 2);
        add(cook, 1, Items.EMERALD, 8, ItemRegistry.COOKED_MEAT.get(), 4, 12, 2);
        add(cook, 2, Items.MUTTON, 15, Items.EMERALD, 1, 12, 4);
        add(cook, 2, Items.RABBIT, 15, Items.EMERALD, 1, 12, 4);
        add(cook, 2, Items.EMERALD, 6, ItemRegistry.GREASE.get(), 2, 8, 5);
        add(cook, 2, Items.EMERALD, 6, ItemRegistry.FUR.get(), 2, 8, 5);
        add(cook, 3, Items.DRIED_KELP, 40, Items.EMERALD, 2, 15, 8);
        add(cook, 3, Items.SUGAR, 40, Items.EMERALD, 1, 20, 8);
        add(cook, 3, Items.EGG, 16, Items.EMERALD, 1, 20, 8);
        add(cook, 3, Items.EMERALD, 12, ItemRegistry.MUNG_BEAN_CAKE.get(), 4, 12, 10);
        add(cook, 3, Items.EMERALD, 12, ItemRegistry.MOONCAKE.get(), 4, 12, 10);
        add(cook, 4, Items.EMERALD, 12, ItemRegistry.CABBAGE_BASKET.get(), 1, 3, 20);
        add(cook, 4, Items.EMERALD, 12, ItemRegistry.CELERY_BASKET.get(), 1, 3, 20);
        add(cook, 4, Items.EMERALD, 12, ItemRegistry.ORANGE_BASKET.get(), 1, 3, 20);
        add(cook, 4, Items.EMERALD, 12, ItemRegistry.APPLE_BASKET.get(), 1, 3, 20);
        add(cook, 4, Items.EMERALD, 12, ItemRegistry.EGGPLANT_BASKET.get(), 1, 3, 20);
        add(cook, 4, Items.EMERALD, 12, ItemRegistry.PEAR_BASKET.get(), 1, 3, 20);
        add(cook, 4, Items.EMERALD, 5, ItemRegistry.BAOZI.get(), 2, 6, 20);
        add(cook, 5, Items.EMERALD, 25, ItemRegistry.XIAOLONGBAO.get(), 1, 2, 30);
        add(cook, 5, Items.EMERALD, 30, ItemRegistry.WINE_POT.get(), 1, 2, 20);
        add(cook, 5, Items.EMERALD, 40, ItemRegistry.BOTTLE_GOURD.get(), 1, 1, 30);

        addWandering(Items.EMERALD, 6, ItemRegistry.INCENSE.get(), 1, 6);
        addWandering(Items.EMERALD, 6, ItemRegistry.SILK.get(), 1, 8);
        addWandering(Items.EMERALD, 10, ItemRegistry.JADE.get(), 1, 2);
        addWandering(Items.EMERALD, 12, ItemRegistry.PAINTING_SCROLL.get(), 1, 1);
        addWandering(Items.EMERALD, 20, ItemRegistry.BLUE_AND_WHITE_PORCELAIN_VASE.get(), 1, 1);
    }

    private static void add(VillagerProfession profession, int level, Item cost, int costCount,
                            Item result, int resultCount, int maxUses, int xp) {
        TradeOfferHelper.registerVillagerOffers(profession, level, factories -> factories.add((trader, random) ->
                new MerchantOffer(new ItemCost(cost, costCount), new ItemStack(result, resultCount), maxUses, xp, 0.05F)));
    }

    private static void addWandering(Item cost, int costCount, Item result, int resultCount, int maxUses) {
        TradeOfferHelper.registerWanderingTraderOffers(2, factories -> factories.add((trader, random) ->
                new MerchantOffer(new ItemCost(cost, costCount), new ItemStack(result, resultCount), maxUses, 30, 0.05F)));
    }
}
