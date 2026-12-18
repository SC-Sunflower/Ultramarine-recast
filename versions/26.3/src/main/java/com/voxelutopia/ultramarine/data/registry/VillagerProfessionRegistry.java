package com.voxelutopia.ultramarine.data.registry;

import com.google.common.collect.ImmutableSet;
import com.voxelutopia.ultramarine.Ultramarine;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;

public class VillagerProfessionRegistry {
    public static final DeferredRegister<VillagerProfession> PROFESSIONS = DeferredRegister.create(Registries.VILLAGER_PROFESSION, Ultramarine.MOD_ID);
    public static final DeferredHolder<VillagerProfession, VillagerProfession> COOK = PROFESSIONS.register("cook", () -> {
        Int2ObjectOpenHashMap<ResourceKey<TradeSet>> trades = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= 5; level++) {
            trades.put(level, ResourceKey.create(Registries.TRADE_SET, Identifier.fromNamespaceAndPath(Ultramarine.MOD_ID, "cook/level_" + level)));
        }
        return new VillagerProfession(Component.translatable("entity.minecraft.villager.ultramarine.cook"),
                poi -> poi.is(BuiltInRegistries.POINT_OF_INTEREST_TYPE.getResourceKey(PoiTypeRegistry.COOKING_POI).orElseThrow()),
                poi -> poi.is(BuiltInRegistries.POINT_OF_INTEREST_TYPE.getResourceKey(PoiTypeRegistry.COOKING_POI).orElseThrow()),
                ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_BUTCHER, trades);
    });
}
