package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

import net.fabricmc.fabric.api.object.builder.v1.villager.VillagerProfessionBuilder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.npc.VillagerProfession;
public class VillagerProfessionRegistry {
    public static final Registered<VillagerProfession> COOK = RegistrySupport.register(Registry.VILLAGER_PROFESSION, "cook",
            () -> VillagerProfessionBuilder.create().id(new ResourceLocation("ultramarine", "cook"))
                    .workstation(PoiTypeRegistry.COOKING_POI.get())
                    .workSound(SoundEvents.VILLAGER_WORK_BUTCHER).build());
}
