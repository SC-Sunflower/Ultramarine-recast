package com.voxelutopia.ultramarine.data;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;

public final class ModTiers {
    public static final ToolMaterial BLUE_AND_WHITE_PORCELAIN = new ToolMaterial(
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("ultramarine", "incorrect_with_porcelain")),
            16, 14.0F, 5.0F, 24, ModItemTags.BLUE_AND_WHITE_PORCELAIN_REPAIR);

    private ModTiers() { }
}
