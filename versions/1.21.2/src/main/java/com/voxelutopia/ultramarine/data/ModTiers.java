package com.voxelutopia.ultramarine.data;

import com.voxelutopia.ultramarine.Ultramarine;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;

public final class ModTiers {
    public static final TagKey<Block> BLUE_AND_WHITE_PORCELAIN_INCORRECT_BLOCKS = TagKey.create(
            Registries.BLOCK,
            ResourceLocation.tryBuild(Ultramarine.MOD_ID, "incorrect_with_porcelain"));
    public static final TagKey<Item> BLUE_AND_WHITE_PORCELAIN_REPAIR_ITEMS = TagKey.create(
            Registries.ITEM,
            ResourceLocation.tryBuild(Ultramarine.MOD_ID, "repair_items/blue_and_white_porcelain_piece"));
    public static final ToolMaterial BLUE_AND_WHITE_PORCELAIN = new ToolMaterial(
            BLUE_AND_WHITE_PORCELAIN_INCORRECT_BLOCKS,
            16,
            14.0F,
            5.0F,
            24,
            BLUE_AND_WHITE_PORCELAIN_REPAIR_ITEMS);

    private ModTiers() {
    }
}
