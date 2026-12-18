package com.voxelutopia.ultramarine.data;

import com.voxelutopia.ultramarine.Ultramarine;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;

public final class ModTiers {
    public static final ToolMaterial BLUE_AND_WHITE_PORCELAIN = new ToolMaterial(
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(Ultramarine.MOD_ID, "incorrect_with_porcelain")),
            16,
            14.0F,
            5.0F,
            24,
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(Ultramarine.MOD_ID, "repairs/blue_and_white_porcelain"))
    );

    private ModTiers() {
    }
}
