package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.BuiltInRegistries;

import com.google.common.collect.ImmutableSet;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.npc.VillagerProfession;
public class VillagerProfessionRegistry {
public static final Registered<VillagerProfession> COOK = RegistrySupport.register(BuiltInRegistries.VILLAGER_PROFESSION, "cook",
            () -> new VillagerProfession("cook",
                      poi -> poi.is(PoiTypeRegistry.COOKING_POI.getKey()),
                    poi -> poi.is(PoiTypeRegistry.COOKING_POI.getKey()),
                    ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_BUTCHER));
}
