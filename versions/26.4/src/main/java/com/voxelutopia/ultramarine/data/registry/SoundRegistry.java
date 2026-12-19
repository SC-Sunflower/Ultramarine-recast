package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.Ultramarine;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

public class SoundRegistry {
    public static final DeferredRegister<SoundEvent> SOUND_EVENT =
            DeferredRegister.create(Registries.SOUND_EVENT, Ultramarine.MOD_ID);

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENT.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(Ultramarine.MOD_ID, name)));
    }

    public static DeferredHolder<SoundEvent,SoundEvent> BAMBOO_WOOD_HIT = register("bamboo_wood_hit");
    public static DeferredHolder<SoundEvent,SoundEvent> BAMBOO_WOOD_FALL = register("bamboo_wood_fall");
    public static DeferredHolder<SoundEvent,SoundEvent> BAMBOO_WOOD_STEP = register("bamboo_wood_step");
    public static DeferredHolder<SoundEvent,SoundEvent> BAMBOO_WOOD_PLACE = register("bamboo_wood_place");
    public static DeferredHolder<SoundEvent,SoundEvent> BAMBOO_WOOD_BREAK = register("bamboo_wood_break");
    public static DeferredHolder<SoundEvent,SoundEvent> WOOD_HAMMER = register("wood_hammer");
    public static DeferredHolder<SoundEvent,SoundEvent> WOODWORK = register("woodwork");
    public static DeferredHolder<SoundEvent,SoundEvent> SACK_BREAK = register("sack_break");
    public static DeferredHolder<SoundEvent,SoundEvent> SACK_PLACE = register("sack_place");

    public static final ResourceKey<BlockSoundSet> BAMBOO_WOOD = soundSet("bamboo_wood");
    public static final ResourceKey<BlockSoundSet> PORCELAIN = soundSet("porcelain");
    public static final ResourceKey<BlockSoundSet> FLAX = soundSet("flax");

    private static ResourceKey<BlockSoundSet> soundSet(String name) {
        return ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(Ultramarine.MOD_ID, name));
    }
}
