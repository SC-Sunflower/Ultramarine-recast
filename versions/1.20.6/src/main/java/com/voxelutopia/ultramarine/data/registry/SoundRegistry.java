package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.BuiltInRegistries;

import com.voxelutopia.ultramarine.Ultramarine;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
public class SoundRegistry {
private static Registered<SoundEvent> register(String name) {
        return RegistrySupport.register(BuiltInRegistries.SOUND_EVENT, name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Ultramarine.MOD_ID, name)));
    }

    public static Registered<SoundEvent> BAMBOO_WOOD_HIT = register("bamboo_wood_hit");
    public static Registered<SoundEvent> BAMBOO_WOOD_FALL = register("bamboo_wood_fall");
    public static Registered<SoundEvent> BAMBOO_WOOD_STEP = register("bamboo_wood_step");
    public static Registered<SoundEvent> BAMBOO_WOOD_PLACE = register("bamboo_wood_place");
    public static Registered<SoundEvent> BAMBOO_WOOD_BREAK = register("bamboo_wood_break");
    public static Registered<SoundEvent> WOOD_HAMMER = register("wood_hammer");
    public static Registered<SoundEvent> WOODWORK = register("woodwork");
    public static Registered<SoundEvent> SACK_BREAK = register("sack_break");
    public static Registered<SoundEvent> SACK_PLACE = register("sack_place");

    public static final SoundType BAMBOO_WOOD = new SoundType(1, 1,
            BAMBOO_WOOD_BREAK.get(), BAMBOO_WOOD_STEP.get(), BAMBOO_WOOD_PLACE.get(), BAMBOO_WOOD_HIT.get(), BAMBOO_WOOD_FALL.get());
    public static final SoundType PORCELAIN = new SoundType(1, 1,
            SoundEvents.GLASS_BREAK, SoundEvents.COPPER_STEP, SoundEvents.COPPER_PLACE, SoundEvents.COPPER_HIT, SoundEvents.COPPER_FALL);
    public static final SoundType FLAX = new SoundType(0.35F, 1.2F,
            SACK_BREAK.get(), SoundEvents.WOOL_STEP, SACK_PLACE.get(), SoundEvents.WOOL_HIT, SoundEvents.WOOL_FALL);
}
