package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.BuiltInRegistries;

import com.voxelutopia.ultramarine.data.ModCreativeTab;
import com.voxelutopia.ultramarine.data.ModFoods;
import com.voxelutopia.ultramarine.data.ModTiers;
import com.voxelutopia.ultramarine.world.block.DecorativeBlock;
import com.voxelutopia.ultramarine.world.item.*;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public class ItemRegistry {

    // BRICKS
    public static final Registered<Item> CYAN_BRICKS = fromBlock(BlockRegistry.CYAN_BRICKS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> CYAN_BRICK_SLAB = fromBlock(BlockRegistry.CYAN_BRICK_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> CYAN_BRICK_STAIRS = fromBlock(BlockRegistry.CYAN_BRICK_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> CYAN_BRICK_WALL = fromBlock(BlockRegistry.CYAN_BRICK_WALL, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> BLACK_BRICKS = fromBlock(BlockRegistry.BLACK_BRICKS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_BRICK_SLAB = fromBlock(BlockRegistry.BLACK_BRICK_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_BRICK_STAIRS = fromBlock(BlockRegistry.BLACK_BRICK_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_BRICK_WALL = fromBlock(BlockRegistry.BLACK_BRICK_WALL, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> BROWNISH_RED_STONE_BRICKS = fromBlock(BlockRegistry.BROWNISH_RED_STONE_BRICKS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BROWNISH_RED_STONE_BRICK_SLAB = fromBlock(BlockRegistry.BROWNISH_RED_STONE_BRICK_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BROWNISH_RED_STONE_BRICK_STAIRS = fromBlock(BlockRegistry.BROWNISH_RED_STONE_BRICK_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BROWNISH_RED_STONE_BRICK_WALL = fromBlock(BlockRegistry.BROWNISH_RED_STONE_BRICK_WALL, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> WHITE_AND_PINK_MIXED_BRICKS = fromBlock(BlockRegistry.WHITE_AND_PINK_MIXED_BRICKS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> WHITE_AND_PINK_MIXED_BRICK_SLAB = fromBlock(BlockRegistry.WHITE_AND_PINK_MIXED_BRICK_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> WHITE_AND_PINK_MIXED_BRICK_STAIRS = fromBlock(BlockRegistry.WHITE_AND_PINK_MIXED_BRICK_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> WHITE_AND_PINK_MIXED_BRICK_WALL = fromBlock(BlockRegistry.WHITE_AND_PINK_MIXED_BRICK_WALL, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> GREEN_WEATHERED_BRICKS = fromBlock(BlockRegistry.GREEN_WEATHERED_BRICKS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> GREEN_WEATHERED_BRICK_SLAB = fromBlock(BlockRegistry.GREEN_WEATHERED_BRICK_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> GREEN_WEATHERED_BRICK_STAIRS = fromBlock(BlockRegistry.GREEN_WEATHERED_BRICK_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> GREEN_WEATHERED_BRICK_WALL = fromBlock(BlockRegistry.GREEN_WEATHERED_BRICK_WALL, ModCreativeTab.BUILDING_BLOCKS);

    // STONES
    public static final Registered<Item> PALE_YELLOW_STONE = fromBlock(BlockRegistry.PALE_YELLOW_STONE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> PALE_YELLOW_STONE_SLAB = fromBlock(BlockRegistry.PALE_YELLOW_STONE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> PALE_YELLOW_STONE_STAIRS = fromBlock(BlockRegistry.PALE_YELLOW_STONE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> VARIEGATED_ROCKS = fromBlock(BlockRegistry.VARIEGATED_ROCKS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> VARIEGATED_ROCK_SLAB = fromBlock(BlockRegistry.VARIEGATED_ROCK_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> VARIEGATED_ROCK_STAIRS = fromBlock(BlockRegistry.VARIEGATED_ROCK_STAIRS, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> WEATHERED_STONE = fromBlock(BlockRegistry.WEATHERED_STONE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> WEATHERED_STONE_SLAB = fromBlock(BlockRegistry.WEATHERED_STONE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> WEATHERED_STONE_STAIRS = fromBlock(BlockRegistry.WEATHERED_STONE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> POLISHED_WEATHERED_STONE = fromBlock(BlockRegistry.POLISHED_WEATHERED_STONE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> POLISHED_WEATHERED_STONE_SLAB = fromBlock(BlockRegistry.POLISHED_WEATHERED_STONE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> POLISHED_WEATHERED_STONE_STAIRS = fromBlock(BlockRegistry.POLISHED_WEATHERED_STONE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> POLISHED_WEATHERED_STONE_WALL = fromBlock(BlockRegistry.POLISHED_WEATHERED_STONE_WALL, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> GREEN_WEATHERED_STONE = fromBlock(BlockRegistry.GREEN_WEATHERED_STONE, ModCreativeTab.BUILDING_BLOCKS);

    // FLOOR TILES
    public static final Registered<Item> LIGHT_CYAN_FLOOR_TILE = fromBlock(BlockRegistry.LIGHT_CYAN_FLOOR_TILE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> LIGHT_CYAN_FLOOR_TILE_SLAB = fromBlock(BlockRegistry.LIGHT_CYAN_FLOOR_TILE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> LIGHT_CYAN_FLOOR_TILE_STAIRS = fromBlock(BlockRegistry.LIGHT_CYAN_FLOOR_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> LIGHT_CYAN_FLOOR_TILE_WALL = fromBlock(BlockRegistry.LIGHT_CYAN_FLOOR_TILE_WALL, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> CYAN_FLOOR_TILE = fromBlock(BlockRegistry.CYAN_FLOOR_TILE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> CYAN_FLOOR_TILE_SLAB = fromBlock(BlockRegistry.CYAN_FLOOR_TILE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> CYAN_FLOOR_TILE_STAIRS = fromBlock(BlockRegistry.CYAN_FLOOR_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> CYAN_FLOOR_TILE_WALL = fromBlock(BlockRegistry.CYAN_FLOOR_TILE_WALL, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> DARK_CYAN_FLOOR_TILE = fromBlock(BlockRegistry.DARK_CYAN_FLOOR_TILE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> DARK_CYAN_FLOOR_TILE_SLAB = fromBlock(BlockRegistry.DARK_CYAN_FLOOR_TILE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> DARK_CYAN_FLOOR_TILE_STAIRS = fromBlock(BlockRegistry.DARK_CYAN_FLOOR_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> DARK_CYAN_FLOOR_TILE_WALL = fromBlock(BlockRegistry.DARK_CYAN_FLOOR_TILE_WALL, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> LAYERED_CYAN_FLOOR_TILES = fromBlock(BlockRegistry.LAYERED_CYAN_FLOOR_TILES, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> VERTICAL_CYAN_FLOOR_TILES = fromBlock(BlockRegistry.VERTICAL_CYAN_FLOOR_TILES, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> MIXED_CYAN_FLOOR_TILES = fromBlock(BlockRegistry.MIXED_CYAN_FLOOR_TILES, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> CHISELED_CYAN_FLOOR_TILE = fromBlock(BlockRegistry.CHISELED_CYAN_FLOOR_TILE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> CUT_CYAN_FLOOR_TILES = fromBlock(BlockRegistry.CUT_CYAN_FLOOR_TILES, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> WEATHERED_RED_STONE_TILE = fromBlock(BlockRegistry.WEATHERED_RED_STONE_TILE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> WEATHERED_RED_STONE_TILE_SLAB = fromBlock(BlockRegistry.WEATHERED_RED_STONE_TILE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> WEATHERED_RED_STONE_TILE_STAIRS = fromBlock(BlockRegistry.WEATHERED_RED_STONE_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> WEATHERED_RED_STONE_TILE_WALL = fromBlock(BlockRegistry.WEATHERED_RED_STONE_TILE_WALL, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> RED_FLOOR_TILE = fromBlock(BlockRegistry.RED_FLOOR_TILE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> RED_FLOOR_TILE_SLAB = fromBlock(BlockRegistry.RED_FLOOR_TILE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> RED_FLOOR_TILE_STAIRS = fromBlock(BlockRegistry.RED_FLOOR_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> RED_FLOOR_TILE_WALL = fromBlock(BlockRegistry.RED_FLOOR_TILE_WALL, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> BLUE_AND_BLACK_TILE = fromBlock(BlockRegistry.BLUE_AND_BLACK_TILE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLUE_AND_BLACK_TILE_SLAB = fromBlock(BlockRegistry.BLUE_AND_BLACK_TILE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLUE_AND_BLACK_TILE_STAIRS = fromBlock(BlockRegistry.BLUE_AND_BLACK_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLUE_AND_BLACK_TILE_WALL = fromBlock(BlockRegistry.BLUE_AND_BLACK_TILE_WALL, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> GREEN_GLAZED_TILES = fromBlock(BlockRegistry.GREEN_GLAZED_TILES, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> GREEN_GLAZED_TILE_SLAB = fromBlock(BlockRegistry.GREEN_GLAZED_TILE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> GREEN_GLAZED_TILE_STAIRS = fromBlock(BlockRegistry.GREEN_GLAZED_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);

    public static final Registered<Item> BLACK_FLOOR_TILES = fromBlock(BlockRegistry.BLACK_FLOOR_TILES, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_FLOOR_TILES_LITTLE_MOSSY = fromBlock(BlockRegistry.BLACK_FLOOR_TILES_LITTLE_MOSSY, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_FLOOR_TILES_MODERATE_MOSSY = fromBlock(BlockRegistry.BLACK_FLOOR_TILES_MODERATE_MOSSY, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_FLOOR_TILES_VERY_MOSSY = fromBlock(BlockRegistry.BLACK_FLOOR_TILES_VERY_MOSSY, ModCreativeTab.BUILDING_BLOCKS);

    // WOODEN
    public static final Registered<Item> ROSEWOOD_PLANKS = fromBlock(BlockRegistry.ROSEWOOD_PLANKS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> ROSEWOOD_SLAB = fromBlock(BlockRegistry.ROSEWOOD_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> ROSEWOOD_STAIRS = fromBlock(BlockRegistry.ROSEWOOD_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> ROSEWOOD_FENCE = fromBlock(BlockRegistry.ROSEWOOD_FENCE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> VARNISHED_ROSEWOOD = fromBlock(BlockRegistry.VARNISHED_ROSEWOOD, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BAMBOO_MAT = fromBlock(BlockRegistry.BAMBOO_MAT, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BAMBOO_MAT_SLAB = fromBlock(BlockRegistry.BAMBOO_MAT_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BAMBOO_MAT_STAIRS = fromBlock(BlockRegistry.BAMBOO_MAT_STAIRS, ModCreativeTab.BUILDING_BLOCKS);

    // ROOF TILES
    public static final Registered<Item> GRAY_ROOF_TILES = fromBlock(BlockRegistry.GRAY_ROOF_TILES, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> GRAY_ROOF_TILE_STAIRS = fromBlock(BlockRegistry.GRAY_ROOF_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> GRAY_ROOF_TILE_EDGE = fromBlock(BlockRegistry.GRAY_ROOF_TILE_EDGE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_ROOF_TILES = fromBlock(BlockRegistry.YELLOW_ROOF_TILES, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_ROOF_TILE_STAIRS = fromBlock(BlockRegistry.YELLOW_ROOF_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_ROOF_TILE_EDGE = fromBlock(BlockRegistry.YELLOW_ROOF_TILE_EDGE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> GREEN_ROOF_TILES = fromBlock(BlockRegistry.GREEN_ROOF_TILES, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> GREEN_ROOF_TILE_STAIRS = fromBlock(BlockRegistry.GREEN_ROOF_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> GREEN_ROOF_TILE_EDGE = fromBlock(BlockRegistry.GREEN_ROOF_TILE_EDGE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLUE_ROOF_TILES = fromBlock(BlockRegistry.BLUE_ROOF_TILES, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLUE_ROOF_TILE_STAIRS = fromBlock(BlockRegistry.BLUE_ROOF_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLUE_ROOF_TILE_EDGE = fromBlock(BlockRegistry.BLUE_ROOF_TILE_EDGE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> CYAN_ROOF_TILES = fromBlock(BlockRegistry.CYAN_ROOF_TILES, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> CYAN_ROOF_TILE_STAIRS = fromBlock(BlockRegistry.CYAN_ROOF_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> CYAN_ROOF_TILE_EDGE = fromBlock(BlockRegistry.CYAN_ROOF_TILE_EDGE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_ROOF_TILES = fromBlock(BlockRegistry.BLACK_ROOF_TILES, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_ROOF_TILE_STAIRS = fromBlock(BlockRegistry.BLACK_ROOF_TILE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_ROOF_TILE_EDGE = fromBlock(BlockRegistry.BLACK_ROOF_TILE_EDGE, ModCreativeTab.BUILDING_BLOCKS);

    // ROOF RIDGE
    public static final Registered<Item> BLACK_ROOF_RIDGE_UPPER = fromBlock(BlockRegistry.BLACK_ROOF_RIDGE_UPPER, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_ROOF_RIDGE_LOWER = fromBlock(BlockRegistry.BLACK_ROOF_RIDGE_LOWER, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_ROOF_RIDGE_CONNECTION = fromBlock(BlockRegistry.BLACK_ROOF_RIDGE_CONNECTION, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_MAIN_ROOF_RIDGE_CONNECTION = fromBlock(BlockRegistry.BLACK_MAIN_ROOF_RIDGE_CONNECTION, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_ROOF_RIDGE_UPPER_SLAB = fromBlock(BlockRegistry.BLACK_ROOF_RIDGE_UPPER_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_MAIN_ROOF_RIDGE_SLAB = fromBlock(BlockRegistry.BLACK_MAIN_ROOF_RIDGE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_MAIN_ROOF_RIDGE_PANEL = fromBlock(BlockRegistry.BLACK_MAIN_ROOF_RIDGE_PANEL, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_MAIN_ROOF_RIDGE_PLATE = fromBlock(BlockRegistry.BLACK_MAIN_ROOF_RIDGE_PLATE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> BLACK_MAIN_ROOF_RIDGE_STAIRS = fromBlock(BlockRegistry.BLACK_MAIN_ROOF_RIDGE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_ROOF_RIDGE_UPPER = fromBlock(BlockRegistry.YELLOW_ROOF_RIDGE_UPPER, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_ROOF_RIDGE_LOWER = fromBlock(BlockRegistry.YELLOW_ROOF_RIDGE_LOWER, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_ROOF_RIDGE_CONNECTION = fromBlock(BlockRegistry.YELLOW_ROOF_RIDGE_CONNECTION, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_MAIN_ROOF_RIDGE_CONNECTION = fromBlock(BlockRegistry.YELLOW_MAIN_ROOF_RIDGE_CONNECTION, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_ROOF_RIDGE_UPPER_SLAB = fromBlock(BlockRegistry.YELLOW_ROOF_RIDGE_UPPER_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_MAIN_ROOF_RIDGE_SLAB = fromBlock(BlockRegistry.YELLOW_MAIN_ROOF_RIDGE_SLAB, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_MAIN_ROOF_RIDGE_PANEL = fromBlock(BlockRegistry.YELLOW_MAIN_ROOF_RIDGE_PANEL, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_MAIN_ROOF_RIDGE_PLATE = fromBlock(BlockRegistry.YELLOW_MAIN_ROOF_RIDGE_PLATE, ModCreativeTab.BUILDING_BLOCKS);
    public static final Registered<Item> YELLOW_MAIN_ROOF_RIDGE_STAIRS = fromBlock(BlockRegistry.YELLOW_MAIN_ROOF_RIDGE_STAIRS, ModCreativeTab.BUILDING_BLOCKS);

    // SIMPLE WOODEN
    public static final Registered<Item> OAK_BRACKET = fromBlock(BlockRegistry.OAK_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> SPRUCE_BRACKET = fromBlock(BlockRegistry.SPRUCE_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BIRCH_BRACKET = fromBlock(BlockRegistry.BIRCH_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> JUNGLE_BRACKET = fromBlock(BlockRegistry.JUNGLE_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> ACACIA_BRACKET = fromBlock(BlockRegistry.ACACIA_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> DARK_OAK_BRACKET = fromBlock(BlockRegistry.DARK_OAK_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CRIMSON_BRACKET = fromBlock(BlockRegistry.CRIMSON_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WARPED_BRACKET = fromBlock(BlockRegistry.WARPED_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MANGROVE_BRACKET = fromBlock(BlockRegistry.MANGROVE_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CHERRY_BRACKET = fromBlock(BlockRegistry.CHERRY_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> VARNISHED_ROSEWOOD_BRACKET = fromBlock(BlockRegistry.VARNISHED_ROSEWOOD_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);

    // SIMPLE CARVED WOOD
    public static final Registered<Item> RED_CARVED_WOOD = fromBlock(BlockRegistry.RED_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_CARVED_WOODEN_SLAB = fromBlock(BlockRegistry.RED_CARVED_WOODEN_SLAB, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_CARVED_WOODEN_STAIRS = fromBlock(BlockRegistry.RED_CARVED_WOODEN_STAIRS, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_CARVED_WOOD = fromBlock(BlockRegistry.BLUE_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_CARVED_WOODEN_SLAB = fromBlock(BlockRegistry.BLUE_CARVED_WOODEN_SLAB, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_CARVED_WOODEN_STAIRS = fromBlock(BlockRegistry.BLUE_CARVED_WOODEN_STAIRS, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_CARVED_WOODEN_BRACKET = fromBlock(BlockRegistry.BLUE_CARVED_WOODEN_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_CARVED_WOODEN_BRACKET_STAIRS = fromBlock(BlockRegistry.BLUE_CARVED_WOODEN_BRACKET_STAIRS, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_CARVED_WOOD = fromBlock(BlockRegistry.CYAN_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_CARVED_WOODEN_SLAB = fromBlock(BlockRegistry.CYAN_CARVED_WOODEN_SLAB, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_CARVED_WOODEN_STAIRS = fromBlock(BlockRegistry.CYAN_CARVED_WOODEN_STAIRS, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_CARVED_WOODEN_BRACKET = fromBlock(BlockRegistry.CYAN_CARVED_WOODEN_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_CARVED_WOOD = fromBlock(BlockRegistry.GREEN_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_CARVED_WOODEN_SLAB = fromBlock(BlockRegistry.GREEN_CARVED_WOODEN_SLAB, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_CARVED_WOODEN_STAIRS = fromBlock(BlockRegistry.GREEN_CARVED_WOODEN_STAIRS, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_CARVED_WOODEN_BRACKET = fromBlock(BlockRegistry.GREEN_CARVED_WOODEN_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);

    // MIXED CARVED WOOD
    public static final Registered<Item> ORANGE_AND_BLUE_CARVED_WOOD = fromBlock(BlockRegistry.ORANGE_AND_BLUE_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> ORANGE_AND_GREEN_CARVED_WOOD = fromBlock(BlockRegistry.ORANGE_AND_GREEN_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_AND_BLUE_CARVED_WOOD = fromBlock(BlockRegistry.GREEN_AND_BLUE_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> DARK_GREEN_AND_DARK_BLUE_CARVED_WOOD = fromBlock(BlockRegistry.DARK_GREEN_AND_DARK_BLUE_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> DARK_BLUE_AND_DARK_GREEN_CARVED_WOOD = fromBlock(BlockRegistry.DARK_BLUE_AND_DARK_GREEN_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLACK_WHITE_GREEN_CARVED_WOOD = fromBlock(BlockRegistry.BLACK_WHITE_GREEN_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLACK_WHITE_BLUE_CARVED_WOOD = fromBlock(BlockRegistry.BLACK_WHITE_BLUE_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_AND_GREEN_CARVED_WOOD = fromBlock(BlockRegistry.RED_AND_GREEN_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_AND_RED_CARVED_WOOD = fromBlock(BlockRegistry.BLUE_AND_RED_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_WHITE_RED_CARVED_WOOD = fromBlock(BlockRegistry.BLUE_WHITE_RED_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_WHITE_RED_CARVED_WOOD = fromBlock(BlockRegistry.GREEN_WHITE_RED_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_AND_YELLOW_CARVED_WOOD_VARIANT_1 = fromBlock(BlockRegistry.BLUE_AND_YELLOW_CARVED_WOOD_VARIANT_1, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_AND_YELLOW_CARVED_WOOD_VARIANT_2 = fromBlock(BlockRegistry.BLUE_AND_YELLOW_CARVED_WOOD_VARIANT_2, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_AND_YELLOW_CARVED_WOOD_VARIANT_3 = fromBlock(BlockRegistry.BLUE_AND_YELLOW_CARVED_WOOD_VARIANT_3, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YELLOW_AND_GREEN_CARVED_WOOD = fromBlock(BlockRegistry.YELLOW_AND_GREEN_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YELLOW_GREEN_BLUE_CARVED_WOOD = fromBlock(BlockRegistry.YELLOW_GREEN_BLUE_CARVED_WOOD, ModCreativeTab.DECORATIVE_BLOCKS);

    // DARK OAK
    public static final Registered<Item> CARVED_DARK_OAK_BEAM = fromBlock(BlockRegistry.CARVED_DARK_OAK_BEAM, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CARVED_DARK_OAK_BEAM_EDGE = fromBlock(BlockRegistry.CARVED_DARK_OAK_BEAM_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GILDED_DARK_OAK = fromBlock(BlockRegistry.GILDED_DARK_OAK, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CHISELED_GILDED_DARK_OAK = fromBlock(BlockRegistry.CHISELED_GILDED_DARK_OAK, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GILDED_DARK_OAK_SLAB = fromBlock(BlockRegistry.GILDED_DARK_OAK_SLAB, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GILDED_DARK_OAK_STAIRS = fromBlock(BlockRegistry.GILDED_DARK_OAK_STAIRS, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GILDED_DARK_OAK_BRACKET = fromBlock(BlockRegistry.GILDED_DARK_OAK_BRACKET, ModCreativeTab.DECORATIVE_BLOCKS);

    // CARVED CARPETS
    public static final Registered<Item> RED_CARVED_CARPET = fromBlock(BlockRegistry.RED_CARVED_CARPET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_CARVED_CARPET = fromBlock(BlockRegistry.BLUE_CARVED_CARPET, ModCreativeTab.DECORATIVE_BLOCKS);

    // PILLARS
    public static final Registered<Item> CARVED_RED_PILLAR = fromBlock(BlockRegistry.CARVED_RED_PILLAR, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CARVED_RED_PILLAR_BASE = fromBlock(BlockRegistry.CARVED_RED_PILLAR_BASE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CARVED_RED_PILLAR_HEAD = fromBlock(BlockRegistry.CARVED_RED_PILLAR_HEAD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> SPRUCE_PILLAR_BASE = fromBlock(BlockRegistry.SPRUCE_PILLAR_BASE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> STRIPPED_DARK_OAK_PILLAR_BASE = fromBlock(BlockRegistry.STRIPPED_DARK_OAK_PILLAR_BASE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_1 = fromBlock(BlockRegistry.GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_1, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_2 = fromBlock(BlockRegistry.GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_2, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_3 = fromBlock(BlockRegistry.GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_3, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_4 = fromBlock(BlockRegistry.GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_4, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_5 = fromBlock(BlockRegistry.GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_5, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_AND_WHITE_PILLAR_BASE = fromBlock(BlockRegistry.CYAN_AND_WHITE_PILLAR_BASE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_AND_WHITE_DECORATED_PILLAR = fromBlock(BlockRegistry.CYAN_AND_WHITE_DECORATED_PILLAR, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_AND_WHITE_PILLAR_HEAD = fromBlock(BlockRegistry.CYAN_AND_WHITE_PILLAR_HEAD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> STONE_PILLAR_BASE = fromBlock(BlockRegistry.STONE_PILLAR_BASE, ModCreativeTab.DECORATIVE_BLOCKS);

    // FANGXIN
    public static final Registered<Item> GREEN_FANGXIN = fromBlock(BlockRegistry.GREEN_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_FANGXIN_EDGE = fromBlock(BlockRegistry.GREEN_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_FANGXIN = fromBlock(BlockRegistry.BLUE_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_FANGXIN_EDGE = fromBlock(BlockRegistry.BLUE_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_AND_BLUE_FANGXIN = fromBlock(BlockRegistry.CYAN_AND_BLUE_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_AND_BLUE_FANGXIN_EDGE = fromBlock(BlockRegistry.CYAN_AND_BLUE_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_AND_BLUE_FANGXIN_EDGE_VARIANT = fromBlock(BlockRegistry.CYAN_AND_BLUE_FANGXIN_EDGE_VARIANT, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_BLUE_WHITE_FANGXIN = fromBlock(BlockRegistry.CYAN_BLUE_WHITE_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_BLUE_WHITE_FANGXIN_EDGE = fromBlock(BlockRegistry.CYAN_BLUE_WHITE_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_AND_GREEN_FANGXIN_EDGE = fromBlock(BlockRegistry.BLUE_AND_GREEN_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YELLOW_AND_GREEN_FANGXIN_EDGE = fromBlock(BlockRegistry.YELLOW_AND_GREEN_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> DARK_BLUE_FANGXIN = fromBlock(BlockRegistry.DARK_BLUE_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> DARK_BLUE_FANGXIN_EDGE = fromBlock(BlockRegistry.DARK_BLUE_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_AND_WHITE_FANGXIN = fromBlock(BlockRegistry.BLUE_AND_WHITE_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_AND_DARK_BLUE_FANGXIN = fromBlock(BlockRegistry.GREEN_AND_DARK_BLUE_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WHITE_AND_CYAN_FANGXIN = fromBlock(BlockRegistry.WHITE_AND_CYAN_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WHITE_AND_CYAN_FANGXIN_EDGE = fromBlock(BlockRegistry.WHITE_AND_CYAN_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WHITE_AND_BLUE_FANGXIN = fromBlock(BlockRegistry.WHITE_AND_BLUE_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WHITE_AND_BLUE_FANGXIN_EDGE = fromBlock(BlockRegistry.WHITE_AND_BLUE_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_CYAN_BLUE_FANGXIN = fromBlock(BlockRegistry.RED_CYAN_BLUE_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_CYAN_BLUE_FANGXIN_EDGE = fromBlock(BlockRegistry.RED_CYAN_BLUE_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_CYAN_BLUE_FANGXIN_EDGE = fromBlock(BlockRegistry.BLUE_CYAN_BLUE_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_CYAN_RED_FANGXIN = fromBlock(BlockRegistry.BLUE_CYAN_RED_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_CYAN_RED_FANGXIN_EDGE = fromBlock(BlockRegistry.BLUE_CYAN_RED_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_BLUE_CYAN_FANGXIN = fromBlock(BlockRegistry.CYAN_BLUE_CYAN_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_BLUE_RED_FANGXIN = fromBlock(BlockRegistry.RED_BLUE_RED_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_AND_YELLOW_FANGXIN_EDGE = fromBlock(BlockRegistry.CYAN_AND_YELLOW_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MING_BLUE_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN_EDGE = fromBlock(BlockRegistry.MING_BLUE_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MING_BLUE_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN = fromBlock(BlockRegistry.MING_BLUE_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MING_BLUE_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN_EDGE = fromBlock(BlockRegistry.MING_BLUE_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MING_GREEN_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN = fromBlock(BlockRegistry.MING_GREEN_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MING_GREEN_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN_EDGE = fromBlock(BlockRegistry.MING_GREEN_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> QING_BLUE_PLAIN_JINZHUOMO_SHINIANYU_FANGXIN = fromBlock(BlockRegistry.QING_BLUE_PLAIN_JINZHUOMO_SHINIANYU_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_NIANYUZHUANG_FANGXIN = fromBlock(BlockRegistry.YUAN_NIANYUZHUANG_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_NIANYUZHUANG_FANGXIN_EDGE = fromBlock(BlockRegistry.YUAN_NIANYUZHUANG_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_PATTERNED_NIANYUZHUANG_FANGXIN = fromBlock(BlockRegistry.YUAN_PATTERNED_NIANYUZHUANG_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_PATTERNED_NIANYUZHUANG_FANGXIN_EDGE = fromBlock(BlockRegistry.YUAN_PATTERNED_NIANYUZHUANG_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_GREEN_NIANYUZHUANG_FANGXIN = fromBlock(BlockRegistry.YUAN_GREEN_NIANYUZHUANG_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_GREEN_NIANYUZHUANG_FANGXIN_EDGE = fromBlock(BlockRegistry.YUAN_GREEN_NIANYUZHUANG_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_PATTERNED_WUCHAIZHUANG_FANGXIN = fromBlock(BlockRegistry.YUAN_PATTERNED_WUCHAIZHUANG_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_PATTERNED_WUCHAIZHUANG_FANGXIN_EDGE = fromBlock(BlockRegistry.YUAN_PATTERNED_WUCHAIZHUANG_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_GREEN_WUCHAIZHUANG_FANGXIN = fromBlock(BlockRegistry.YUAN_GREEN_WUCHAIZHUANG_FANGXIN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_GREEN_WUCHAIZHUANG_FANGXIN_EDGE = fromBlock(BlockRegistry.YUAN_GREEN_WUCHAIZHUANG_FANGXIN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);

    // ZHAOTOU
    public static final Registered<Item> BLUE_ZHAOTOU_EDGE = fromBlock(BlockRegistry.BLUE_ZHAOTOU_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_AND_BLUE_ZHAOTOU = fromBlock(BlockRegistry.GREEN_AND_BLUE_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_AND_GREEN_ZHAOTOU = fromBlock(BlockRegistry.BLUE_AND_GREEN_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_AND_GREEN_DOUBLE_LAYERED_ZHAOTOU = fromBlock(BlockRegistry.BLUE_AND_GREEN_DOUBLE_LAYERED_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_AND_RED_ZHAOTOU = fromBlock(BlockRegistry.CYAN_AND_RED_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_AND_BLUE_ZHAOTOU = fromBlock(BlockRegistry.CYAN_AND_BLUE_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GRAY_BLACK_RED_ZHAOTOU = fromBlock(BlockRegistry.GRAY_BLACK_RED_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_GREEN_RED_ZHAOTOU = fromBlock(BlockRegistry.BLUE_GREEN_RED_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_AND_BLUE_ZHAOTOU = fromBlock(BlockRegistry.RED_AND_BLUE_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_AND_YELLOW_ZHAOTOU = fromBlock(BlockRegistry.GREEN_AND_YELLOW_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_GREEN_BLUE_ZHAOTOU = fromBlock(BlockRegistry.RED_GREEN_BLUE_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WHITE_BLUE_GREEN_ZHAOTOU = fromBlock(BlockRegistry.WHITE_BLUE_GREEN_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MING_YANZHUOMO_SHINIANYU_OUTER_ZHAOTOU = fromBlock(BlockRegistry.MING_YANZHUOMO_SHINIANYU_OUTER_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MING_YANZHUOMO_SHINIANYU_OUTER_ZHAOTOU_EDGE = fromBlock(BlockRegistry.MING_YANZHUOMO_SHINIANYU_OUTER_ZHAOTOU_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_NIANYUZHUANG_ZHAOTOU = fromBlock(BlockRegistry.YUAN_NIANYUZHUANG_ZHAOTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_NIANYUZHUANG_ZHAOTOU_CONNECTION = fromBlock(BlockRegistry.YUAN_NIANYUZHUANG_ZHAOTOU_CONNECTION, ModCreativeTab.DECORATIVE_BLOCKS);

    // GUTOU
    public static final Registered<Item> GREEN_BLUE_BLACK_GUTOU = fromBlock(BlockRegistry.GREEN_BLUE_BLACK_GUTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_GREEN_YELLOW_GUTOU = fromBlock(BlockRegistry.BLUE_GREEN_YELLOW_GUTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_AND_YELLOW_GUTOU = fromBlock(BlockRegistry.BLUE_AND_YELLOW_GUTOU, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MING_YANZHUOMO_SHINIANYU_OUTER_GUTOU_EDGE = fromBlock(BlockRegistry.MING_YANZHUOMO_SHINIANYU_OUTER_GUTOU_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YUAN_NIANYUZHUANG_GUTOU = fromBlock(BlockRegistry.YUAN_NIANYUZHUANG_GUTOU, ModCreativeTab.DECORATIVE_BLOCKS);

    // WOODEN RAFTERS
    public static final Registered<Item> OAK_RAFTER = fromBlock(BlockRegistry.OAK_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> OAK_RAFTER_END = fromBlock(BlockRegistry.OAK_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> SPRUCE_RAFTER = fromBlock(BlockRegistry.SPRUCE_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> SPRUCE_RAFTER_END = fromBlock(BlockRegistry.SPRUCE_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BIRCH_RAFTER = fromBlock(BlockRegistry.BIRCH_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BIRCH_RAFTER_END = fromBlock(BlockRegistry.BIRCH_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> JUNGLE_RAFTER = fromBlock(BlockRegistry.JUNGLE_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> JUNGLE_RAFTER_END = fromBlock(BlockRegistry.JUNGLE_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> ACACIA_RAFTER = fromBlock(BlockRegistry.ACACIA_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> ACACIA_RAFTER_END = fromBlock(BlockRegistry.ACACIA_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> DARK_OAK_RAFTER = fromBlock(BlockRegistry.DARK_OAK_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> DARK_OAK_RAFTER_END = fromBlock(BlockRegistry.DARK_OAK_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CRIMSON_RAFTER = fromBlock(BlockRegistry.CRIMSON_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CRIMSON_RAFTER_END = fromBlock(BlockRegistry.CRIMSON_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WARPED_RAFTER = fromBlock(BlockRegistry.WARPED_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WARPED_RAFTER_END = fromBlock(BlockRegistry.WARPED_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MANGROVE_RAFTER = fromBlock(BlockRegistry.MANGROVE_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MANGROVE_RAFTER_END = fromBlock(BlockRegistry.MANGROVE_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CHERRY_RAFTER = fromBlock(BlockRegistry.CHERRY_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CHERRY_RAFTER_END = fromBlock(BlockRegistry.CHERRY_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);

    // DECORATED RAFTERS
    public static final Registered<Item> GILDED_DARK_OAK_RAFTER = fromBlock(BlockRegistry.GILDED_DARK_OAK_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GILDED_DARK_OAK_RAFTER_END = fromBlock(BlockRegistry.GILDED_DARK_OAK_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_TIGER_EYE_RAFTER = fromBlock(BlockRegistry.BLUE_TIGER_EYE_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_TIGER_EYE_RAFTER_END = fromBlock(BlockRegistry.BLUE_TIGER_EYE_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_CARVED_TIGER_EYE_RAFTER = fromBlock(BlockRegistry.BLUE_CARVED_TIGER_EYE_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_CARVED_TIGER_EYE_RAFTER_END = fromBlock(BlockRegistry.BLUE_CARVED_TIGER_EYE_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_TIGER_EYE_RAFTER = fromBlock(BlockRegistry.GREEN_TIGER_EYE_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_TIGER_EYE_RAFTER_END = fromBlock(BlockRegistry.GREEN_TIGER_EYE_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_WANZI_RAFTER = fromBlock(BlockRegistry.GREEN_WANZI_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_WANZI_RAFTER_END = fromBlock(BlockRegistry.GREEN_WANZI_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_CARVED_WANZI_RAFTER = fromBlock(BlockRegistry.GREEN_CARVED_WANZI_RAFTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_CARVED_WANZI_RAFTER_END = fromBlock(BlockRegistry.GREEN_CARVED_WANZI_RAFTER_END, ModCreativeTab.DECORATIVE_BLOCKS);

    // BEAM HEAD
    public static final Registered<Item> GILDED_DARK_OAK_BEAM_HEAD = fromBlock(BlockRegistry.GILDED_DARK_OAK_BEAM_HEAD, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> QING_GREEN_BEAM_HEAD = fromBlock(BlockRegistry.QING_GREEN_BEAM_HEAD, ModCreativeTab.DECORATIVE_BLOCKS);

    // ARCHITRAVE
    public static final Registered<Item> RED_AND_CYAN_CARVED_ARCHITRAVE = fromBlock(BlockRegistry.RED_AND_CYAN_CARVED_ARCHITRAVE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_AND_CYAN_CARVED_ARCHITRAVE_SLAB = fromBlock(BlockRegistry.RED_AND_CYAN_CARVED_ARCHITRAVE_SLAB, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_AND_BLUE_CARVED_ARCHITRAVE = fromBlock(BlockRegistry.RED_AND_BLUE_CARVED_ARCHITRAVE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_AND_BLUE_CARVED_ARCHITRAVE_SLAB = fromBlock(BlockRegistry.RED_AND_BLUE_CARVED_ARCHITRAVE_SLAB, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> EMPTY_TUANHUA_SLAB = fromBlock(BlockRegistry.EMPTY_TUANHUA_SLAB, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> FULL_TUANHUA_SLAB = fromBlock(BlockRegistry.FULL_TUANHUA_SLAB, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_AND_CYAN_TUANHUA_SLAB = fromBlock(BlockRegistry.RED_AND_CYAN_TUANHUA_SLAB, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_CARVED_ARCHITRAVE = fromBlock(BlockRegistry.RED_CARVED_ARCHITRAVE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WHITE_AND_RED_SLAB = fromBlock(BlockRegistry.WHITE_AND_RED_SLAB, ModCreativeTab.DECORATIVE_BLOCKS);

    // TOP LAYER EAVES
    public static final Registered<Item> YELLOW_GREEN_GLAZED_TOP_LAYER_EAVES = fromBlock(BlockRegistry.YELLOW_GREEN_GLAZED_TOP_LAYER_EAVES, ModCreativeTab.DECORATIVE_BLOCKS);

    // QUETI
    public static final Registered<Item> LONG_GILDED_DARK_OAK_QUETI = fromBlock(BlockRegistry.LONG_GILDED_DARK_OAK_QUETI, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LONG_GILDED_DARK_OAK_QUETI_EDGE = fromBlock(BlockRegistry.LONG_GILDED_DARK_OAK_QUETI_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> HORIZONTAL_GILDED_DARK_OAK_QUETI = fromBlock(BlockRegistry.HORIZONTAL_GILDED_DARK_OAK_QUETI, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CENTRAL_GILDED_DARK_OAK_QUETI = fromBlock(BlockRegistry.CENTRAL_GILDED_DARK_OAK_QUETI, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> VERTICAL_GILDED_DARK_OAK_QUETI = fromBlock(BlockRegistry.VERTICAL_GILDED_DARK_OAK_QUETI, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WOODEN_QUETI = fromBlock(BlockRegistry.WOODEN_QUETI, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WOODEN_QUETI_EDGE = fromBlock(BlockRegistry.WOODEN_QUETI_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> TALL_WOODEN_QUETI_EDGE = fromBlock(BlockRegistry.TALL_WOODEN_QUETI_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LARGE_WOODEN_QUETI_EDGE = fromBlock(BlockRegistry.LARGE_WOODEN_QUETI_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> SHORT_GLAZED_QUETI = fromBlock(BlockRegistry.SHORT_GLAZED_QUETI, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> THICK_CARVED_QUETI = fromBlock(BlockRegistry.THICK_CARVED_QUETI, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> SHORT_THICK_GLAZED_QUETI = fromBlock(BlockRegistry.SHORT_THICK_GLAZED_QUETI, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WOODEN_GUALUO = fromBlock(BlockRegistry.WOODEN_GUALUO, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LARGE_WOODEN_GUALUO = fromBlock(BlockRegistry.LARGE_WOODEN_GUALUO, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LARGE_WOODEN_GUALUO_EDGE = fromBlock(BlockRegistry.LARGE_WOODEN_GUALUO_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CARVED_STONE_PANEL = fromBlock(BlockRegistry.CARVED_STONE_PANEL, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CARVED_STONE_PANEL_EDGE = fromBlock(BlockRegistry.CARVED_STONE_PANEL_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CARVED_STONE_PANEL_CENTER = fromBlock(BlockRegistry.CARVED_STONE_PANEL_CENTER, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CARVED_STONE_QUETI_PART = fromBlock(BlockRegistry.CARVED_STONE_QUETI_PART, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CARVED_STONE_BEAM = fromBlock(BlockRegistry.CARVED_STONE_BEAM, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CARVED_STONE_QUETI = fromBlock(BlockRegistry.CARVED_STONE_QUETI, ModCreativeTab.DECORATIVE_BLOCKS);

    // PATTERNS
    public static final Registered<Item> YELLOW_CARVED_PATTERN = fromBlock(BlockRegistry.YELLOW_CARVED_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CIRCULAR_YELLOW_CARVED_PATTERN = fromBlock(BlockRegistry.CIRCULAR_YELLOW_CARVED_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YELLOW_CARVED_FANGXIN_EDGE_PATTERN = fromBlock(BlockRegistry.YELLOW_CARVED_FANGXIN_EDGE_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YELLOW_CARVED_FANGXIN_PATTERN = fromBlock(BlockRegistry.YELLOW_CARVED_FANGXIN_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LARGE_YELLOW_CARVED_PATTERN = fromBlock(BlockRegistry.LARGE_YELLOW_CARVED_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MEDIUM_YELLOW_CARVED_PATTERN = fromBlock(BlockRegistry.MEDIUM_YELLOW_CARVED_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YELLOW_CARVED_ZHAOTOU_PATTERN = fromBlock(BlockRegistry.YELLOW_CARVED_ZHAOTOU_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LONG_YELLOW_CARVED_ZHAOTOU_PATTERN = fromBlock(BlockRegistry.LONG_YELLOW_CARVED_ZHAOTOU_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CARVED_ZHAOTOU_PATTERN = fromBlock(BlockRegistry.CARVED_ZHAOTOU_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> FLAME_ARCH_WALL_PATTERN = fromBlock(BlockRegistry.FLAME_ARCH_WALL_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GOLDEN_DRAGON_FANGXIN_PATTERN = fromBlock(BlockRegistry.GOLDEN_DRAGON_FANGXIN_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_FANGXIN_PATTERN = fromBlock(BlockRegistry.BLUE_FANGXIN_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BLUE_FANGXIN_PATTERN_EDGE = fromBlock(BlockRegistry.BLUE_FANGXIN_PATTERN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_FANGXIN_PATTERN = fromBlock(BlockRegistry.GREEN_FANGXIN_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_FANGXIN_PATTERN_EDGE = fromBlock(BlockRegistry.GREEN_FANGXIN_PATTERN_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LIGHT_BLUE_SU_STYLE_CAIHUA = fromBlock(BlockRegistry.LIGHT_BLUE_SU_STYLE_CAIHUA, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> YELLOW_SU_STYLE_CAIHUA = fromBlock(BlockRegistry.YELLOW_SU_STYLE_CAIHUA, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LIGHT_YELLOW_SU_STYLE_CAIHUA = fromBlock(BlockRegistry.LIGHT_YELLOW_SU_STYLE_CAIHUA, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> MEDIUM_SU_STYLE_CAIHUA = fromBlock(BlockRegistry.MEDIUM_SU_STYLE_CAIHUA, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LARGE_WHITE_SU_STYLE_CAIHUA = fromBlock(BlockRegistry.LARGE_WHITE_SU_STYLE_CAIHUA, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LARGE_GREEN_SU_STYLE_CAIHUA = fromBlock(BlockRegistry.LARGE_GREEN_SU_STYLE_CAIHUA, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LARGE_GRAY_SU_STYLE_CAIHUA = fromBlock(BlockRegistry.LARGE_GRAY_SU_STYLE_CAIHUA, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> LOONG_TUANHUA = fromBlock(BlockRegistry.LOONG_TUANHUA, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GLAZED_CENTRAL_WALL_PATTERN = fromBlock(BlockRegistry.GLAZED_CENTRAL_WALL_PATTERN, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GRASS_LUCKY_MOTIF_1 = fromBlock(BlockRegistry.GRASS_LUCKY_MOTIF_1, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GRASS_LUCKY_MOTIF_2 = fromBlock(BlockRegistry.GRASS_LUCKY_MOTIF_2, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GRASS_LUCKY_MOTIF_3 = fromBlock(BlockRegistry.GRASS_LUCKY_MOTIF_3, ModCreativeTab.DECORATIVE_BLOCKS);

    // CHUIHUA
    public static final Registered<Item> BLUE_AND_GREEN_CHUIHUA = fromBlock(BlockRegistry.BLUE_AND_GREEN_CHUIHUA, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CYAN_AND_YELLOW_CHUIHUA = fromBlock(BlockRegistry.CYAN_AND_YELLOW_CHUIHUA, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GILDED_DARK_OAK_CHUIHUA = fromBlock(BlockRegistry.GILDED_DARK_OAK_CHUIHUA, ModCreativeTab.DECORATIVE_BLOCKS);

    // ROOF CHARM
    public static final Registered<Item> GOLDEN_GLAZED_ROOF_CHARM = fromBlock(BlockRegistry.GOLDEN_GLAZED_ROOF_CHARM, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GOLDEN_GLAZED_ROOF_CHARM_ACCESSORY = fromBlock(BlockRegistry.GOLDEN_GLAZED_ROOF_CHARM_ACCESSORY, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> GREEN_GLAZED_ROOF_CHARM = fromBlock(BlockRegistry.GREEN_GLAZED_ROOF_CHARM, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> DARK_PRISMARINE_CHIWEI = fromBlock(BlockRegistry.DARK_PRISMARINE_CHIWEI, ModCreativeTab.DECORATIVE_BLOCKS);

    // CEILING
    public static final Registered<Item> QING_GOLDEN_DRAGON_CEILING = fromBlock(BlockRegistry.QING_GOLDEN_DRAGON_CEILING, ModCreativeTab.DECORATIVE_BLOCKS);

    // RAILING
    public static final Registered<Item> WHITE_MARBLE_RAILING = fromBlock(BlockRegistry.WHITE_MARBLE_RAILING, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WHITE_MARBLE_RAILING_SLANT = fromBlock(BlockRegistry.WHITE_MARBLE_RAILING_SLANT, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CARVED_WOODEN_RAILING = fromBlock(BlockRegistry.CARVED_WOODEN_RAILING, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_WOODEN_RAILING = fromBlock(BlockRegistry.RED_WOODEN_RAILING, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> RED_WOODEN_RAILING_EDGE = fromBlock(BlockRegistry.RED_WOODEN_RAILING_EDGE, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WOODEN_RAILING = fromBlock(BlockRegistry.WOODEN_RAILING, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> WOODEN_RAILING_VARIANT = fromBlock(BlockRegistry.WOODEN_RAILING_VARIANT, ModCreativeTab.DECORATIVE_BLOCKS);

    // GUARDIAN LION
    public static final Registered<Item> SMALL_WOODEN_GUARDIAN_LION = fromBlock(BlockRegistry.SMALL_WOODEN_GUARDIAN_LION, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> SMALL_STONE_GUARDIAN_LION = fromBlock(BlockRegistry.SMALL_STONE_GUARDIAN_LION, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> SMALL_JADE_GUARDIAN_LION = fromBlock(BlockRegistry.SMALL_JADE_GUARDIAN_LION, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> SMALL_YELLOW_GLAZED_GUARDIAN_LION = fromBlock(BlockRegistry.SMALL_YELLOW_GLAZED_GUARDIAN_LION, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> SMALL_GREEN_GLAZED_GUARDIAN_LION = fromBlock(BlockRegistry.SMALL_GREEN_GLAZED_GUARDIAN_LION, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> XUMI_STONE_MONOLITH = fromBlock(BlockRegistry.XUMI_STONE_MONOLITH, ModCreativeTab.DECORATIVE_BLOCKS);

    // MISC DECORATIONS
    public static final Registered<Item> CABBAGE_BASKET = fromBlock(BlockRegistry.CABBAGE_BASKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> CELERY_BASKET = fromBlock(BlockRegistry.CELERY_BASKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> ORANGE_BASKET = fromBlock(BlockRegistry.ORANGE_BASKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> APPLE_BASKET = fromBlock(BlockRegistry.APPLE_BASKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> EGGPLANT_BASKET = fromBlock(BlockRegistry.EGGPLANT_BASKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> PEAR_BASKET = fromBlock(BlockRegistry.PEAR_BASKET, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BOOKSHELF = fromBlock(BlockRegistry.BOOKSHELF, ModCreativeTab.DECORATIVE_BLOCKS);
    public static final Registered<Item> BOOKSHELF_VARIANT = fromBlock(BlockRegistry.BOOKSHELF_VARIANT, ModCreativeTab.DECORATIVE_BLOCKS);

    // STUDY
    public static final Registered<Item> ABACUS = fromBlock(BlockRegistry.ABACUS, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BRUSH_TOOLS = fromBlock(BlockRegistry.BRUSH_TOOLS, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BRUSH_AND_INKSTONE = fromBlock(BlockRegistry.BRUSH_AND_INKSTONE, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> RULER = fromBlock(BlockRegistry.RULER, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> PAINTING_SCROLL = fromBlock(BlockRegistry.PAINTING_SCROLL, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BOOK_STACK = fromBlock(BlockRegistry.BOOK_STACK, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> PAPER = fromBlock(BlockRegistry.PAPER, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BLUE_BOOK = fromBlock(BlockRegistry.BLUE_BOOK, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BAMBOO_SLIPS = fromBlock(BlockRegistry.BAMBOO_SLIPS, ModCreativeTab.DECORATIONS);

    // ROOM DECO
    public static final Registered<Item> BACK_CUSHION = fromBlock(BlockRegistry.BACK_CUSHION, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> CHESSBOARD = fromBlock(BlockRegistry.CHESSBOARD, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BLUE_AND_WHITE_PORCELAIN_VASE = fromBlock(BlockRegistry.BLUE_AND_WHITE_PORCELAIN_VASE, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> LARGE_BLUE_AND_WHITE_PORCELAIN_VASE = fromBlock(BlockRegistry.LARGE_BLUE_AND_WHITE_PORCELAIN_VASE, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> SHORT_BLUE_AND_WHITE_PORCELAIN_POT = fromBlock(BlockRegistry.SHORT_BLUE_AND_WHITE_PORCELAIN_POT, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> TALL_BLUE_AND_WHITE_PORCELAIN_POT = fromBlock(BlockRegistry.TALL_BLUE_AND_WHITE_PORCELAIN_POT, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BLUE_AND_WHITE_PORCELAIN_BOWL = fromBlock(BlockRegistry.BLUE_AND_WHITE_PORCELAIN_BOWL, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BRONZE_MIRROR = fromBlock(BlockRegistry.BRONZE_MIRROR, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> MEMORIAL_TABLET = fromBlock(BlockRegistry.MEMORIAL_TABLET, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BRONZE_CENSER = fromBlock(BlockRegistry.BRONZE_CENSER, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> ROYAL_CENSER = fromBlock(BlockRegistry.ROYAL_CENSER, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> PORCELAIN_TEAPOT = fromBlock(BlockRegistry.PORCELAIN_TEAPOT, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BOOTS = fromBlock(BlockRegistry.BOOTS, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> JADE_PENDANT = fromBlock(BlockRegistry.JADE_PENDANT, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> IMPERIAL_JADE_SEAL = fromBlock(BlockRegistry.IMPERIAL_JADE_SEAL, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> LONG_PILLOW = fromBlock(BlockRegistry.LONG_PILLOW, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> WIND_CHIME = fromBlock(BlockRegistry.WIND_CHIME, ModCreativeTab.DECORATIONS);

    // MISC OBJECTS
    public static final Registered<Item> RED_SILK_FABRIC_ROLL = fromBlock(BlockRegistry.RED_SILK_FABRIC_ROLL, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> GREEN_SILK_FABRIC_ROLL = fromBlock(BlockRegistry.GREEN_SILK_FABRIC_ROLL, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> PURPLE_SILK_FABRIC_ROLL = fromBlock(BlockRegistry.PURPLE_SILK_FABRIC_ROLL, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> CLAY_DOLL_MALE = fromBlock(BlockRegistry.CLAY_DOLL_MALE, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> CLAY_DOLL_FEMALE = fromBlock(BlockRegistry.CLAY_DOLL_FEMALE, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BOTTLE_GOURD = fromBlock(BlockRegistry.BOTTLE_GOURD, ModCreativeTab.DECORATIONS);

    // FLOWER POTS
    public static final Registered<Item> BLUE_AND_WHITE_PORCELAIN_FLOWERPOT = fromBlock(BlockRegistry.BLUE_AND_WHITE_PORCELAIN_FLOWERPOT, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> TERRACOTTA_FLOWERPOT = fromBlock(BlockRegistry.TERRACOTTA_FLOWERPOT, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BLACK_IRON_FLOWERPOT = fromBlock(BlockRegistry.BLACK_IRON_FLOWERPOT, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BLUE_PORCELAIN_FLOWERPOT = fromBlock(BlockRegistry.BLUE_PORCELAIN_FLOWERPOT, ModCreativeTab.DECORATIONS);

    // COURTYARD
    public static final Registered<Item> SACK = fromBlock(BlockRegistry.SACK, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BAMBOO_TEA_BASKET = fromBlock(BlockRegistry.BAMBOO_TEA_BASKET, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> EMPTY_BAMBOO_TEA_BASKET = fromBlock(BlockRegistry.EMPTY_BAMBOO_TEA_BASKET, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> STRAW_HAT = fromBlock(BlockRegistry.STRAW_HAT, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> KNIFE = fromBlock(BlockRegistry.KNIFE, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> SUNDIAL = fromBlock(BlockRegistry.SUNDIAL, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BROOM = fromBlock(BlockRegistry.BROOM, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> STONE_PEDESTAL = fromBlock(BlockRegistry.STONE_PEDESTAL, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> TERRACOTTA_POT = fromBlock(BlockRegistry.TERRACOTTA_POT, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> CHINESE_HERBS_BAG = fromBlock(BlockRegistry.CHINESE_HERBS_BAG, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> FRUIT_BOX = fromBlock(BlockRegistry.FRUIT_BOX, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> WOODEN_CRATE = fromBlock(BlockRegistry.WOODEN_CRATE, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> GUNNY_SACK = fromBlock(BlockRegistry.GUNNY_SACK, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> BRONZE_DING = fromBlock(BlockRegistry.BRONZE_DING, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> CARRIAGE = fromBlock(BlockRegistry.CARRIAGE, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> WOODEN_POLES = fromBlock(BlockRegistry.WOODEN_POLES, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> TEAHOUSE_FLAG = fromBlock(BlockRegistry.TEAHOUSE_FLAG, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> KNIFE_REST = fromBlock(BlockRegistry.KNIFE_REST, ModCreativeTab.DECORATIONS);

    // WALL HANGING
    public static final Registered<Item> LONG_HANGING_PAINTING = fromBlock(BlockRegistry.LONG_HANGING_PAINTING, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> WHITE_LANDSCAPE_PAINTING = fromBlock(BlockRegistry.WHITE_LANDSCAPE_PAINTING, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> HORIZONTAL_OLD_LANDSCAPE_PAINTING = fromBlock(BlockRegistry.HORIZONTAL_OLD_LANDSCAPE_PAINTING, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> HORIZONTAL_CALLIGRAPHY = fromBlock(BlockRegistry.HORIZONTAL_CALLIGRAPHY, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> HORIZONTAL_LANDSCAPE_PAINTING = fromBlock(BlockRegistry.HORIZONTAL_LANDSCAPE_PAINTING, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> LONG_YELLOW_HANGING_PAINTING = fromBlock(BlockRegistry.LONG_YELLOW_HANGING_PAINTING, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> DAMAGED_LANDSCAPE_PAINTING = fromBlock(BlockRegistry.DAMAGED_LANDSCAPE_PAINTING, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> PORTRAIT = fromBlock(BlockRegistry.PORTRAIT, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> HANGING_PAINTING_FAN = fromBlock(BlockRegistry.HANGING_PAINTING_FAN, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> SINCERE_CALLIGRAPHY = fromBlock(BlockRegistry.SINCERE_CALLIGRAPHY, ModCreativeTab.DECORATIONS);

    // FOOD
    public static final Registered<Item> FOOD_HAMPER = fromBlock(BlockRegistry.FOOD_HAMPER, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> PLATED_MOON_CAKES = fromBlock(BlockRegistry.PLATED_MOONCAKES, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> PLATED_MUNG_BEAN_CAKES = fromBlock(BlockRegistry.PLATED_MUNG_BEAN_CAKES, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> PLATED_HAM = fromBlock(BlockRegistry.PLATED_HAM, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> PLATED_FISH = fromBlock(BlockRegistry.PLATED_FISH, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> SCATTERED_CARROTS = fromBlock(BlockRegistry.SCATTERED_CARROTS, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> WINE_POT = fromBlock(BlockRegistry.WINE_POT, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> XIAOLONGBAO = fromBlock(BlockRegistry.XIAOLONGBAO, ModCreativeTab.DECORATIONS);

    // ICE
    public static final Registered<Item> ICICLE = fromBlock(BlockRegistry.ICICLE, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> LARGE_ICICLE = fromBlock(BlockRegistry.LARGE_ICICLE, ModCreativeTab.DECORATIONS);

    // CELEBRATION
    public static final Registered<Item> COUPLET = fromBlock(BlockRegistry.COUPLET, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> COUPLET_TOP = fromBlock(BlockRegistry.COUPLET_TOP, ModCreativeTab.DECORATIONS);
    public static final Registered<Item> FU_MARK = fromBlock(BlockRegistry.FU_MARK, ModCreativeTab.DECORATIONS);

    // CABINET
    public static final Registered<Item> OAK_CABINET = fromBlock(BlockRegistry.OAK_CABINET, ModCreativeTab.FURNITURE);
    public static final Registered<Item> WARPED_CABINET = fromBlock(BlockRegistry.WARPED_CABINET, ModCreativeTab.FURNITURE);
    public static final Registered<Item> EBONY_CABINET = fromBlock(BlockRegistry.EBONY_CABINET, ModCreativeTab.FURNITURE);

    // TABLE
    public static final Registered<Item> LARGE_TEA_TABLE = fromBlock(BlockRegistry.LARGE_TEA_TABLE, ModCreativeTab.FURNITURE);
    public static final Registered<Item> CHESS_TABLE = fromBlock(BlockRegistry.CHESS_TABLE, ModCreativeTab.FURNITURE);
    public static final Registered<Item> HIGH_TABLE_WITH_WHITE_TOP = fromBlock(BlockRegistry.HIGH_TABLE_WITH_WHITE_TOP, ModCreativeTab.FURNITURE);
    public static final Registered<Item> CENSER_TABLE = fromBlock(BlockRegistry.CENSER_TABLE, ModCreativeTab.FURNITURE);
    public static final Registered<Item> PORCELAIN_INLAID_TABLE = fromBlock(BlockRegistry.PORCELAIN_INLAID_TABLE, ModCreativeTab.FURNITURE);
    public static final Registered<Item> SMALL_TABLE = fromBlock(BlockRegistry.SMALL_TABLE, ModCreativeTab.FURNITURE);
    public static final Registered<Item> SMALL_EBONY_TABLE = fromBlock(BlockRegistry.SMALL_EBONY_TABLE, ModCreativeTab.FURNITURE);
    public static final Registered<Item> LARGE_TABLE = fromBlock(BlockRegistry.LARGE_TABLE, ModCreativeTab.FURNITURE);
    public static final Registered<Item> LONG_TABLE = fromBlock(BlockRegistry.LONG_TABLE, ModCreativeTab.FURNITURE);

    // CHAIR
    public static final Registered<Item> EBONY_CHAIR = fromBlock(BlockRegistry.EBONY_CHAIR, ModCreativeTab.FURNITURE);
    public static final Registered<Item> CHAIR_WITH_YELLOW_CUSHION = fromBlock(BlockRegistry.CHAIR_WITH_YELLOW_CUSHION, ModCreativeTab.FURNITURE);
    public static final Registered<Item> PAINTED_CHAIR = fromBlock(BlockRegistry.PAINTED_CHAIR, ModCreativeTab.FURNITURE);
    public static final Registered<Item> WOODEN_STOOL = fromBlock(BlockRegistry.WOODEN_STOOL, ModCreativeTab.FURNITURE);
    public static final Registered<Item> PORCELAIN_INLAID_GRAND_CHAIR = fromBlock(BlockRegistry.PORCELAIN_INLAID_GRAND_CHAIR, ModCreativeTab.FURNITURE);
    public static final Registered<Item> YELLOW_CUSHION = fromBlock(BlockRegistry.YELLOW_CUSHION, ModCreativeTab.FURNITURE);
    public static final Registered<Item> OAK_BED = fromBlock(BlockRegistry.OAK_BED, ModCreativeTab.FURNITURE);
    public static final Registered<Item> EBONY_BED = fromBlock(BlockRegistry.EBONY_BED, ModCreativeTab.FURNITURE);

    // SCREEN
    public static final Registered<Item> LARGE_LANDSCAPE_PAINTING_SCREEN = fromBlock(BlockRegistry.LARGE_LANDSCAPE_PAINTING_SCREEN, ModCreativeTab.FURNITURE);
    public static final Registered<Item> PAINTED_SCREEN = fromBlock(BlockRegistry.PAINTED_SCREEN, ModCreativeTab.FURNITURE);

    // DOOR
    public static final Registered<Item> CARVED_WOODEN_DOOR = fromBlock(BlockRegistry.CARVED_WOODEN_DOOR, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> SONG_WOODEN_DOOR = fromBlock(BlockRegistry.SONG_WOODEN_DOOR, ModCreativeTab.WINDOWS_AND_DOORS);

    // WINDOW
    public static final Registered<Item> SONG_WOODEN_WINDOW = fromBlock(BlockRegistry.SONG_WOODEN_WINDOW, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> ROYAL_ROSEWOOD_WINDOW = fromBlock(BlockRegistry.ROYAL_ROSEWOOD_WINDOW, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> TALL_ROYAL_ROSEWOOD_WINDOW = fromBlock(BlockRegistry.TALL_ROYAL_ROSEWOOD_WINDOW, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> GLAZED_TILE_GRID_WINDOW = fromBlock(BlockRegistry.GLAZED_TILE_GRID_WINDOW, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> STONE_FLOWER_WINDOW = fromBlock(BlockRegistry.STONE_FLOWER_WINDOW, ModCreativeTab.WINDOWS_AND_DOORS);

    // DOOR DECO
    public static final Registered<Item> KNOCKER = fromBlock(BlockRegistry.KNOCKER, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> ROSEWOOD_PANEL = fromBlock(BlockRegistry.ROSEWOOD_PANEL, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> ROSEWOOD_DOOR_PANEL = fromBlock(BlockRegistry.ROSEWOOD_DOOR_PANEL, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> LARGE_ROSEWOOD_PANEL = fromBlock(BlockRegistry.LARGE_ROSEWOOD_PANEL, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> LARGE_ROSEWOOD_PANEL_EDGE = fromBlock(BlockRegistry.LARGE_ROSEWOOD_PANEL_EDGE, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> CARVED_WOODEN_DOOR_PANEL = fromBlock(BlockRegistry.CARVED_WOODEN_DOOR_PANEL, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> PLAQUE = fromBlock(BlockRegistry.PLAQUE, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> PAPER_STRIP_SEAL = fromBlock(BlockRegistry.PAPER_STRIP_SEAL, ModCreativeTab.WINDOWS_AND_DOORS);

    // WINDOW DECO
    public static final Registered<Item> LARGE_BLUE_CURTAIN = fromBlock(BlockRegistry.LARGE_BLUE_CURTAIN, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> MEDIUM_BLUE_CURTAIN = fromBlock(BlockRegistry.MEDIUM_BLUE_CURTAIN, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> SMALL_BLUE_CURTAIN = fromBlock(BlockRegistry.SMALL_BLUE_CURTAIN, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> RED_CURTAIN = fromBlock(BlockRegistry.RED_CURTAIN, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> RED_CURTAIN_CORNER = fromBlock(BlockRegistry.RED_CURTAIN_CORNER, ModCreativeTab.WINDOWS_AND_DOORS);
    public static final Registered<Item> BAMBOO_CURTAIN = fromBlock(BlockRegistry.BAMBOO_CURTAIN, ModCreativeTab.WINDOWS_AND_DOORS);

    // LOTUS
    public static final Registered<Item> SMALL_LOTUS_LEAF = aquaticPlantItem(BlockRegistry.SMALL_LOTUS_LEAF, ModCreativeTab.PLANTS);
    public static final Registered<Item> SMALL_DARK_GREEN_LOTUS_LEAF = aquaticPlantItem(BlockRegistry.SMALL_DARK_GREEN_LOTUS_LEAF, ModCreativeTab.PLANTS);
    public static final Registered<Item> MEDIUM_LOTUS_LEAF = aquaticPlantItem(BlockRegistry.MEDIUM_LOTUS_LEAF, ModCreativeTab.PLANTS);
    public static final Registered<Item> LARGE_LOTUS_LEAF = aquaticPlantItem(BlockRegistry.LARGE_LOTUS_LEAF, ModCreativeTab.PLANTS);
    public static final Registered<Item> TILTED_LOTUS_LEAF = aquaticPlantItem(BlockRegistry.TILTED_LOTUS_LEAF, ModCreativeTab.PLANTS);
    public static final Registered<Item> SMALL_LOTUS_LEAF_CLUSTER = aquaticPlantItem(BlockRegistry.SMALL_LOTUS_LEAF_CLUSTER, ModCreativeTab.PLANTS);
    public static final Registered<Item> MEDIUM_LOTUS_LEAF_CLUSTER = aquaticPlantItem(BlockRegistry.MEDIUM_LOTUS_LEAF_CLUSTER, ModCreativeTab.PLANTS);
    public static final Registered<Item> LOTUS_BUD = aquaticPlantItem(BlockRegistry.LOTUS_BUD, ModCreativeTab.PLANTS);
    public static final Registered<Item> MEDIUM_LOTUS = aquaticPlantItem(BlockRegistry.MEDIUM_LOTUS, ModCreativeTab.PLANTS);

    // IVY
    public static final Registered<Item> SMALL_RED_IVY = fromBlock(BlockRegistry.SMALL_RED_IVY, ModCreativeTab.PLANTS);
    public static final Registered<Item> MEDIUM_RED_IVY = fromBlock(BlockRegistry.MEDIUM_RED_IVY, ModCreativeTab.PLANTS);
    public static final Registered<Item> LARGE_RED_IVY = fromBlock(BlockRegistry.LARGE_RED_IVY, ModCreativeTab.PLANTS);
    public static final Registered<Item> SMALL_YELLOW_IVY = fromBlock(BlockRegistry.SMALL_YELLOW_IVY, ModCreativeTab.PLANTS);
    public static final Registered<Item> MEDIUM_YELLOW_IVY = fromBlock(BlockRegistry.MEDIUM_YELLOW_IVY, ModCreativeTab.PLANTS);
    public static final Registered<Item> LARGE_YELLOW_IVY = fromBlock(BlockRegistry.LARGE_YELLOW_IVY, ModCreativeTab.PLANTS);
    public static final Registered<Item> SMALL_GREEN_IVY = fromBlock(BlockRegistry.SMALL_GREEN_IVY, ModCreativeTab.PLANTS);
    public static final Registered<Item> MEDIUM_GREEN_IVY = fromBlock(BlockRegistry.MEDIUM_GREEN_IVY, ModCreativeTab.PLANTS);
    public static final Registered<Item> LARGE_GREEN_IVY = fromBlock(BlockRegistry.LARGE_GREEN_IVY, ModCreativeTab.PLANTS);

    // LEAVES
    public static final Registered<Item> SMALL_LEAF_PILE = fromBlock(BlockRegistry.SMALL_LEAF_PILE, ModCreativeTab.PLANTS);
    public static final Registered<Item> MEDIUM_LEAF_PILE = fromBlock(BlockRegistry.MEDIUM_LEAF_PILE, ModCreativeTab.PLANTS);
    public static final Registered<Item> LARGE_LEAF_PILE = fromBlock(BlockRegistry.LARGE_LEAF_PILE, ModCreativeTab.PLANTS);

    // BONSAI
    public static final Registered<Item> SMALL_GREETING_PINE_BONSAI = fromBlock(BlockRegistry.SMALL_GREETING_PINE_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> MEDIUM_GREETING_PINE_BONSAI = fromBlock(BlockRegistry.MEDIUM_GREETING_PINE_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> LARGE_GREETING_PINE_BONSAI = fromBlock(BlockRegistry.LARGE_GREETING_PINE_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> SMALL_WHITE_PORCELAIN_VASE_BONSAI = fromBlock(BlockRegistry.SMALL_WHITE_PORCELAIN_VASE_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> MEDIUM_WHITE_PORCELAIN_VASE_BONSAI = fromBlock(BlockRegistry.MEDIUM_WHITE_PORCELAIN_VASE_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> LARGE_WHITE_PORCELAIN_VASE_BONSAI = fromBlock(BlockRegistry.LARGE_WHITE_PORCELAIN_VASE_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> SMALL_GREEN_PORCELAIN_VASE_BONSAI = fromBlock(BlockRegistry.SMALL_GREEN_PORCELAIN_VASE_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> GREEN_PORCELAIN_VASE_BONSAI = fromBlock(BlockRegistry.GREEN_PORCELAIN_VASE_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> RED_CORAL_BONSAI = fromBlock(BlockRegistry.RED_CORAL_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> RED_PLUM_BONSAI = fromBlock(BlockRegistry.RED_PLUM_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> BAMBOO_BONSAI = fromBlock(BlockRegistry.BAMBOO_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> TALL_BLUE_VASE_BONSAI = fromBlock(BlockRegistry.TALL_BLUE_VASE_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> TALL_BLUE_AND_WHITE_PORCELAIN_BONSAI = fromBlock(BlockRegistry.TALL_BLUE_AND_WHITE_PORCELAIN_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> MEDIUM_BONSAI = fromBlock(BlockRegistry.MEDIUM_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> LARGE_BONSAI = fromBlock(BlockRegistry.LARGE_BONSAI, ModCreativeTab.PLANTS);
    public static final Registered<Item> LOTUS_LEAVES_BOWL = fromBlock(BlockRegistry.LOTUS_LEAVES_BOWL, ModCreativeTab.PLANTS);

    // LANTERN
    public static final Registered<Item> OCTAGONAL_PALACE_LANTERN = fromBlock(BlockRegistry.OCTAGONAL_PALACE_LANTERN, ModCreativeTab.LAMPS);
    public static final Registered<Item> SQUARE_PALACE_LANTERN = fromBlock(BlockRegistry.SQUARE_PALACE_LANTERN, ModCreativeTab.LAMPS);
    public static final Registered<Item> SMALL_RED_LANTERN = fromBlock(BlockRegistry.SMALL_RED_LANTERN, ModCreativeTab.LAMPS);
    public static final Registered<Item> WHITE_SKY_LANTERN = fromBlock(BlockRegistry.WHITE_SKY_LANTERN, ModCreativeTab.LAMPS);
    public static final Registered<Item> RED_SKY_LANTERN = fromBlock(BlockRegistry.RED_SKY_LANTERN, ModCreativeTab.LAMPS);
    public static final Registered<Item> YELLOW_SKY_LANTERN = fromBlock(BlockRegistry.YELLOW_SKY_LANTERN, ModCreativeTab.LAMPS);

    // LAMP
    public static final Registered<Item> STANDING_LAMP = fromBlock(BlockRegistry.STANDING_LAMP, ModCreativeTab.LAMPS);
    public static final Registered<Item> SMALL_STANDING_LAMP = fromBlock(BlockRegistry.SMALL_STANDING_LAMP, ModCreativeTab.LAMPS);
    public static final Registered<Item> STONE_LAMP = fromBlock(BlockRegistry.STONE_LAMP, ModCreativeTab.LAMPS);

    // STREETLIGHT
    public static final Registered<Item> RED_LANTERN_STREETLIGHT = fromBlock(BlockRegistry.RED_LANTERN_STREETLIGHT, ModCreativeTab.LAMPS);
    public static final Registered<Item> HANGING_RED_LANTERN_STREETLIGHT = fromBlock(BlockRegistry.HANGING_RED_LANTERN_STREETLIGHT, ModCreativeTab.LAMPS);
    public static final Registered<Item> STREETLIGHT_POLE = fromBlock(BlockRegistry.STREETLIGHT_POLE, ModCreativeTab.LAMPS);

    // CANDLESTICK
    public static final Registered<Item> RED_CANDLE = fromBlock(BlockRegistry.RED_CANDLE, ModCreativeTab.LAMPS);
    public static final Registered<Item> TRICOLOR_CANDLESTICK = fromBlock(BlockRegistry.TRICOLOR_CANDLESTICK, ModCreativeTab.LAMPS);
    public static final Registered<Item> JADE_CANDLESTICK = fromBlock(BlockRegistry.JADE_CANDLESTICK, ModCreativeTab.LAMPS);

    // ORE BLOCK
    public static final Registered<Item> JADE_ORE = fromBlock(BlockRegistry.JADE_ORE, ModCreativeTab.MATERIALS);
    public static final Registered<Item> DEEPSLATE_JADE_ORE = fromBlock(BlockRegistry.DEEPSLATE_JADE_ORE, ModCreativeTab.MATERIALS);
    public static final Registered<Item> MAGNESITE_ORE = fromBlock(BlockRegistry.MAGNESITE_ORE, ModCreativeTab.MATERIALS);
    public static final Registered<Item> DEEPSLATE_MAGNESITE_ORE = fromBlock(BlockRegistry.DEEPSLATE_MAGNESITE_ORE, ModCreativeTab.MATERIALS);
    public static final Registered<Item> HEMATITE_ORE = fromBlock(BlockRegistry.HEMATITE_ORE, ModCreativeTab.MATERIALS);
    public static final Registered<Item> DEEPSLATE_HEMATITE_ORE = fromBlock(BlockRegistry.DEEPSLATE_HEMATITE_ORE, ModCreativeTab.MATERIALS);
    public static final Registered<Item> NETHER_COBALT_ORE = fromBlock(BlockRegistry.NETHER_COBALT_ORE, ModCreativeTab.MATERIALS);

    // ORE PRODUCT
    public static final Registered<Item> JADE = simpleItem("jade", ModCreativeTab.MATERIALS);
    public static final Registered<Item> MAGNESITE = simpleItem("magnesite", ModCreativeTab.MATERIALS);
    public static final Registered<Item> MAGNESITE_DUST = simpleItem("magnesite_dust", ModCreativeTab.MATERIALS);
    public static final Registered<Item> RAW_HEMATITE = simpleItem("raw_hematite", ModCreativeTab.MATERIALS);
    public static final Registered<Item> HEMATITE_DUST = simpleItem("hematite_dust", ModCreativeTab.MATERIALS);
    public static final Registered<Item> RAW_COBALT = simpleItem("raw_cobalt", ModCreativeTab.MATERIALS);
    public static final Registered<Item> COBALT_DUST = simpleItem("cobalt_dust", ModCreativeTab.MATERIALS);

    // BRICK
    public static final Registered<Item> CYAN_BRICK = simpleItem("cyan_brick", ModCreativeTab.MATERIALS);
    public static final Registered<Item> BLACK_BRICK = simpleItem("black_brick", ModCreativeTab.MATERIALS);
    public static final Registered<Item> BROWNISH_RED_STONE_BRICK = simpleItem("brownish_red_stone_brick", ModCreativeTab.MATERIALS);

    // BRICK MATERIAL
    public static final Registered<Item> UNFIRED_CLAY_BRICK = simpleItem("unfired_clay_brick", ModCreativeTab.MATERIALS);
    public static final Registered<Item> UNFIRED_RAW_CYAN_BRICK = simpleItem("unfired_cyan_brick", ModCreativeTab.MATERIALS);
    public static final Registered<Item> UNFIRED_BLACK_BRICK = simpleItem("unfired_black_brick", ModCreativeTab.MATERIALS);
    public static final Registered<Item> UNFIRED_RAW_BROWNISH_RED_STONE_BRICK = simpleItem("unfired_brownish_red_stone_brick", ModCreativeTab.MATERIALS);
    public static final Registered<Item> FIRED_BRICK = simpleItem("fired_brick", ModCreativeTab.MATERIALS);
    public static final Registered<Item> PRISMARINE_DUST = simpleItem("prismarine_dust", ModCreativeTab.MATERIALS);

    // ROOF TILE
    public static final Registered<Item> UNFIRED_ROOF_TILE = simpleItem("unfired_roof_tile", ModCreativeTab.MATERIALS);
    public static final Registered<Item> GRAY_ROOF_TILE = simpleItem("gray_roof_tile", ModCreativeTab.MATERIALS);
    public static final Registered<Item> YELLOW_ROOF_TILE = simpleItem("yellow_roof_tile", ModCreativeTab.MATERIALS);
    public static final Registered<Item> GREEN_ROOF_TILE = simpleItem("green_roof_tile", ModCreativeTab.MATERIALS);
    public static final Registered<Item> BLUE_ROOF_TILE = simpleItem("blue_roof_tile", ModCreativeTab.MATERIALS);
    public static final Registered<Item> CYAN_ROOF_TILE = simpleItem("cyan_roof_tile", ModCreativeTab.MATERIALS);
    public static final Registered<Item> BLACK_ROOF_TILE = simpleItem("black_roof_tile", ModCreativeTab.MATERIALS);

    // POLISHED PLANK
    public static final Registered<Item> POLISHED_OAK_PLANK = simpleItem("polished_oak_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> POLISHED_BIRCH_PLANK = simpleItem("polished_birch_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> POLISHED_SPRUCE_PLANK = simpleItem("polished_spruce_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> POLISHED_JUNGLE_PLANK = simpleItem("polished_jungle_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> POLISHED_ACACIA_PLANK = simpleItem("polished_acacia_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> POLISHED_DARK_OAK_PLANK = simpleItem("polished_dark_oak_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> POLISHED_WARPED_PLANK = simpleItem("polished_warped_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> POLISHED_CRIMSON_PLANK = simpleItem("polished_crimson_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> POLISHED_MANGROVE_PLANK = simpleItem("polished_mangrove_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> POLISHED_CHERRY_PLANK = simpleItem("polished_cherry_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> POLISHED_ROSEWOOD_PLANK = simpleItem("polished_rosewood_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> POLISHED_EBONY_PLANK = simpleItem("polished_ebony_plank", ModCreativeTab.MATERIALS);
    public static final Registered<Item> WOODEN_FRAME = simpleItem("wooden_frame", ModCreativeTab.MATERIALS);

    // PORCELAIN MATERIAL
    public static final Registered<Item> CALCITE_DUST = simpleItem("calcite_dust", ModCreativeTab.MATERIALS);
    public static final Registered<Item> BLUE_AND_WHITE_GLAZE_POWDER = simpleItem("blue_and_white_glaze_powder", ModCreativeTab.MATERIALS);
    public static final Registered<Item> SMALL_CLAY_VASE = simpleItem("small_clay_vase", ModCreativeTab.MATERIALS);
    public static final Registered<Item> MEDIUM_CLAY_VASE = simpleItem("medium_clay_vase", ModCreativeTab.MATERIALS);
    public static final Registered<Item> LARGE_CLAY_VASE = simpleItem("large_clay_vase", ModCreativeTab.MATERIALS);
    public static final Registered<Item> TALL_CLAY_VASE = simpleItem("tall_clay_vase", ModCreativeTab.MATERIALS);
    public static final Registered<Item> CLAY_POT = simpleItem("clay_pot", ModCreativeTab.MATERIALS);
    public static final Registered<Item> TALL_CLAY_POT = simpleItem("tall_clay_pot", ModCreativeTab.MATERIALS);
    public static final Registered<Item> CLAY_PLATE = simpleItem("clay_plate", ModCreativeTab.MATERIALS);
    public static final Registered<Item> CLAY_BOWL = simpleItem("clay_bowl", ModCreativeTab.MATERIALS);
    public static final Registered<Item> SMALL_WHITE_PORCELAIN_VASE = simpleItem("small_white_porcelain_vase", ModCreativeTab.MATERIALS);
    public static final Registered<Item> MEDIUM_WHITE_PORCELAIN_VASE = simpleItem("medium_white_porcelain_vase", ModCreativeTab.MATERIALS);
    public static final Registered<Item> LARGE_WHITE_PORCELAIN_VASE = simpleItem("large_white_porcelain_vase", ModCreativeTab.MATERIALS);
    public static final Registered<Item> SMALL_GREEN_PORCELAIN_VASE = simpleItem("small_green_porcelain_vase", ModCreativeTab.MATERIALS);
    public static final Registered<Item> MEDIUM_GREEN_PORCELAIN_VASE = simpleItem("medium_green_porcelain_vase", ModCreativeTab.MATERIALS);
    public static final Registered<Item> TALL_BLUE_PORCELAIN_VASE = simpleItem("tall_blue_porcelain_vase", ModCreativeTab.MATERIALS);
    public static final Registered<Item> TALL_BLUE_AND_WHITE_PORCELAIN_VASE = simpleItem("tall_blue_and_white_porcelain_vase", ModCreativeTab.MATERIALS);
    public static final Registered<Item> BLACK_PORCELAIN_PLATE = simpleItem("black_porcelain_plate", ModCreativeTab.MATERIALS);
    public static final Registered<Item> BLUE_AND_WHITE_PORCELAIN_PLATE = simpleItem("blue_and_white_porcelain_plate", ModCreativeTab.MATERIALS);

    // PORCELAIN
    public static final Registered<Item> BLUE_AND_WHITE_PORCELAIN_PIECE = simpleItem("blue_and_white_porcelain_piece", ModCreativeTab.MATERIALS);
    public static final Registered<Item> BLUE_AND_WHITE_PORCELAIN_SHARDS = simpleItem("blue_and_white_porcelain_shards", ModCreativeTab.MATERIALS);
    public static final Registered<Item> PORCELAIN_PIECE = simpleItem("porcelain_piece", ModCreativeTab.MATERIALS);

    // PARTS
    public static final Registered<Item> WOODEN_PARTS = simpleItem("wooden_parts", ModCreativeTab.MATERIALS);
    public static final Registered<Item> GOLD_PARTS = simpleItem("gold_parts", ModCreativeTab.MATERIALS);
    public static final Registered<Item> JADE_PARTS = simpleItem("jade_parts", ModCreativeTab.MATERIALS);
    public static final Registered<Item> PORCELAIN_PARTS = simpleItem("porcelain_parts", ModCreativeTab.MATERIALS);
    public static final Registered<Item> BRONZE_PARTS = simpleItem("bronze_parts", ModCreativeTab.MATERIALS);

    // DYE POWDERS
    public static final Registered<Item> WHITE_DYE_POWDER = dyePowderItem("white_dye_powder", DyeColor.WHITE);
    public static final Registered<Item> ORANGE_DYE_POWDER = dyePowderItem("orange_dye_powder", DyeColor.ORANGE);
    public static final Registered<Item> MAGENTA_DYE_POWDER = dyePowderItem("magenta_dye_powder", DyeColor.MAGENTA);
    public static final Registered<Item> LIGHT_BLUE_DYE_POWDER = dyePowderItem("light_blue_dye_powder", DyeColor.LIGHT_BLUE);
    public static final Registered<Item> YELLOW_DYE_POWDER = dyePowderItem("yellow_dye_powder", DyeColor.YELLOW);
    public static final Registered<Item> LIME_DYE_POWDER = dyePowderItem("lime_dye_powder", DyeColor.LIME);
    public static final Registered<Item> PINK_DYE_POWDER = dyePowderItem("pink_dye_powder", DyeColor.PINK);
    public static final Registered<Item> GRAY_DYE_POWDER = dyePowderItem("gray_dye_powder", DyeColor.GRAY);
    public static final Registered<Item> LIGHT_GRAY_DYE_POWDER = dyePowderItem("light_gray_dye_powder", DyeColor.LIGHT_GRAY);
    public static final Registered<Item> CYAN_DYE_POWDER = dyePowderItem("cyan_dye_powder", DyeColor.CYAN);
    public static final Registered<Item> PURPLE_DYE_POWDER = dyePowderItem("purple_dye_powder", DyeColor.PURPLE);
    public static final Registered<Item> BLUE_DYE_POWDER = dyePowderItem("blue_dye_powder", DyeColor.BLUE);
    public static final Registered<Item> BROWN_DYE_POWDER = dyePowderItem("brown_dye_powder", DyeColor.BROWN);
    public static final Registered<Item> GREEN_DYE_POWDER = dyePowderItem("green_dye_powder", DyeColor.GREEN);
    public static final Registered<Item> RED_DYE_POWDER = dyePowderItem("red_dye_powder", DyeColor.RED);
    public static final Registered<Item> BLACK_DYE_POWDER = dyePowderItem("black_dye_powder", DyeColor.BLACK);
    public static final Registered<Item> GOLD_DYE_POWDER = dyePowderItem("gold_dye_powder", DyeColor.YELLOW);

    // TEMPLATES
    public static final Registered<Item> CARVED_WOOD_TEMPLATE = chiselTemplateItem("carved_wood_template");
    public static final Registered<Item> CARVED_WOOL_TEMPLATE = chiselTemplateItem("carved_wool_template");
    public static final Registered<Item> FANGXIN_TEMPLATE = chiselTemplateItem("fangxin_template");
    public static final Registered<Item> FANGXIN_EDGE_TEMPLATE = chiselTemplateItem("fangxin_edge_template");
    public static final Registered<Item> ZHAOTOU_TEMPLATE = chiselTemplateItem("zhaotou_template");
    public static final Registered<Item> GUTOU_TEMPLATE = chiselTemplateItem("gutou_template");
    public static final Registered<Item> RAFTER_TEMPLATE = chiselTemplateItem("rafter_template");
    public static final Registered<Item> RAFTER_END_TEMPLATE = chiselTemplateItem("rafter_end_template");
    public static final Registered<Item> ARCHITRAVE_TEMPLATE = chiselTemplateItem("architrave_template");
    public static final Registered<Item> CAIHUA_TEMPLATE = chiselTemplateItem("caihua_template");

    // MATERIALS
    public static final Registered<Item> INCENSE = simpleItem("incense", ModCreativeTab.MATERIALS);
    public static final Registered<Item> FUR = simpleItem("fur", ModCreativeTab.MATERIALS);
    public static final Registered<Item> GREASE = simpleItem("grease", ModCreativeTab.MATERIALS);
    public static final Registered<Item> SILK = simpleItem("silk", ModCreativeTab.MATERIALS);
    public static final Registered<Item> XUAN_PAPER = simpleItem("xuan_paper", ModCreativeTab.MATERIALS);
    public static final Registered<Item> COPPER_CASH_COIN = simpleItem("copper_cash_coin", ModCreativeTab.MATERIALS);
    public static final Registered<Item> BRONZE_INGOT = simpleItem("bronze_ingot", ModCreativeTab.MATERIALS);
    public static final Registered<Item> BRONZE_DUST = simpleItem("bronze_dust", ModCreativeTab.MATERIALS);
    public static final Registered<Item> JADE_BLOCK = fromBlock(BlockRegistry.JADE_BLOCK, ModCreativeTab.MATERIALS);
    public static final Registered<Item> BRONZE_BLOCK = fromBlock(BlockRegistry.BRONZE_BLOCK, ModCreativeTab.MATERIALS);

    public static final Registered<Item> MOONCAKE = foodItem("mooncake", ModFoods.MOONCAKE);
    public static final Registered<Item> MUNG_BEAN_CAKE = foodItem("mung_bean_cake", ModFoods.MUNG_BEAN_CAKE);
    public static final Registered<Item> RAW_MEAT = foodItem("raw_meat", ModFoods.RAW_MEAT);
    public static final Registered<Item> COOKED_MEAT = foodItem("cooked_meat", ModFoods.COOKED_MEAT);
    public static final Registered<Item> BAOZI = foodItem("baozi", ModFoods.BAOZI);

    public static final Registered<Item> WOODEN_MALLET = register("wooden_mallet", WoodenMallet::new, ModCreativeTab.TOOLS);
    public static final Registered<Item> BLUE_AND_WHITE_PORCELAIN_SWORD = toolItem("blue_and_white_porcelain_sword",
            () -> new SwordItem(ModTiers.BLUE_AND_WHITE_PORCELAIN, new Item.Properties().attributes(SwordItem.createAttributes(ModTiers.BLUE_AND_WHITE_PORCELAIN, 3, -2.4F))));
    public static final Registered<Item> BLUE_AND_WHITE_PORCELAIN_SHOVEL = toolItem("blue_and_white_porcelain_shovel",
            () -> new ShovelItem(ModTiers.BLUE_AND_WHITE_PORCELAIN, new Item.Properties().attributes(
                    DiggerItem.createAttributes(ModTiers.BLUE_AND_WHITE_PORCELAIN, 1.5F, -3.0F))));
    public static final Registered<Item> BLUE_AND_WHITE_PORCELAIN_PICKAXE = toolItem("blue_and_white_porcelain_pickaxe",
            () -> new PickaxeItem(ModTiers.BLUE_AND_WHITE_PORCELAIN, new Item.Properties().attributes(SwordItem.createAttributes(ModTiers.BLUE_AND_WHITE_PORCELAIN, 1, -2.8F))));
    public static final Registered<Item> BLUE_AND_WHITE_PORCELAIN_AXE = toolItem("blue_and_white_porcelain_axe",
            () -> new AxeItem(ModTiers.BLUE_AND_WHITE_PORCELAIN, new Item.Properties().attributes(SwordItem.createAttributes(ModTiers.BLUE_AND_WHITE_PORCELAIN, 6, -3.0F))));
    public static final Registered<Item> BLUE_AND_WHITE_PORCELAIN_UPGRADE_SMITHING_TEMPLATE = register("blue_and_white_porcelain_upgrade_smithing_template",
            BlueAndWhitePorcelainUpgradeSmithingTemplate::new, ModCreativeTab.TOOLS);
    public static final Registered<Item> WOODWORKING_WORKBENCH = fromBlock(BlockRegistry.WOODWORKING_WORKBENCH, ModCreativeTab.TOOLS);
    public static final Registered<Item> BRICK_KILN = fromBlock(BlockRegistry.BRICK_KILN, ModCreativeTab.TOOLS);
    public static final Registered<Item> CHISEL_TABLE = fromBlock(BlockRegistry.CHISEL_TABLE, ModCreativeTab.TOOLS);

    private static Registered<Item> register(String name, Supplier<Item> itemSupplier, ModCreativeTab tab) {
        Registered<Item> registryObject = RegistrySupport.register(BuiltInRegistries.ITEM, name, itemSupplier);
        ModCreativeTab.putItemInSet(registryObject.get(), tab);
        return registryObject;
    }

    private static <B extends Block> Registered<Item> fromBlock(Registered<B> block, ModCreativeTab tabDef) {
        Registered<Item> registryObject = RegistrySupport.register(BuiltInRegistries.ITEM, block.getId().getPath(), () -> {
            Block value = block.get();
            if (value instanceof DecorativeBlock decorativeBlock && decorativeBlock.getOffsetDirection() != null) {
                return new OffsetDecorativeBlockItem(decorativeBlock, new Item.Properties());
            }
            return new BlockItem(value, new Item.Properties());
        });
        ModCreativeTab.putItemInSet(registryObject.get(), tabDef);
        return registryObject;
    }

    private static <B extends Block> Registered<Item> aquaticPlantItem(Registered<B> block, ModCreativeTab tabDef) {
        Registered<Item> registryObject = RegistrySupport.register(BuiltInRegistries.ITEM, block.getId().getPath(), () -> new AquaticPlantBlockItem(block.get(), new Item.Properties()));
        ModCreativeTab.putItemInSet(registryObject.get(), tabDef);
        return registryObject;
    }

    private static <B extends Block> Registered<Item> registerBlockItem(String name, BlockItem blockItem, ModCreativeTab tabDef) {
        Registered<Item> registryObject = RegistrySupport.register(BuiltInRegistries.ITEM, name, () -> blockItem);
        ModCreativeTab.putItemInSet(registryObject.get(), tabDef);
        return registryObject;
    }

    private static Registered<Item> simpleItem(String name, ModCreativeTab tabDef) {
        Registered<Item> registryObject = RegistrySupport.register(BuiltInRegistries.ITEM, name, () -> new Item(new Item.Properties()));
        ModCreativeTab.putItemInSet(registryObject.get(), tabDef);
        return registryObject;
    }

    private static Registered<Item> foodItem(String name, FoodProperties food) {
        Registered<Item> registryObject = RegistrySupport.register(BuiltInRegistries.ITEM, name, () -> new BaseFood(food));
        ModCreativeTab.putItemInSet(registryObject.get(), ModCreativeTab.MATERIALS);
        return registryObject;
    }

    private static Registered<Item> toolItem(String name, Supplier<Item> toolItemSupplier) {
        Registered<Item> registryObject = RegistrySupport.register(BuiltInRegistries.ITEM, name, toolItemSupplier);
        ModCreativeTab.putItemInSet(registryObject.get(), ModCreativeTab.TOOLS);
        return registryObject;
    }

    private static Registered<Item> dyePowderItem(String name, DyeColor color) {
        Registered<Item> registryObject = RegistrySupport.register(BuiltInRegistries.ITEM, name, () -> new DyePowder(color));
        ModCreativeTab.putItemInSet(registryObject.get(), ModCreativeTab.MATERIALS);
        return registryObject;
    }

    private static Registered<Item> chiselTemplateItem(String name) {
        Registered<Item> registryObject = RegistrySupport.register(BuiltInRegistries.ITEM, name, ChiselTemplate::new);
        ModCreativeTab.putItemInSet(registryObject.get(), ModCreativeTab.MATERIALS);
        return registryObject;
    }

}
