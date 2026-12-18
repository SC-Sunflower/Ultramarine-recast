package com.voxelutopia.ultramarine.data;

import com.voxelutopia.ultramarine.Ultramarine;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTiers {
    private static final TagKey<Block> INCORRECT_BLOCKS = TagKey.create(
            Registries.BLOCK,
            ResourceLocation.tryBuild(Ultramarine.MOD_ID, "incorrect_with_porcelain")
    );
    private static final TagKey<Item> REPAIR_ITEMS = TagKey.create(
            Registries.ITEM,
            ResourceLocation.tryBuild(Ultramarine.MOD_ID, "porcelain_repair")
    );

    public static final ToolMaterial BLUE_AND_WHITE_PORCELAIN = new ToolMaterial(
            INCORRECT_BLOCKS,
            16,
            14.0F,
            5.0F,
            24,
            REPAIR_ITEMS
    );

    private ModTiers() {
    }
}
