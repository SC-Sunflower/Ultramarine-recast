package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.BuiltInRegistries;

import com.voxelutopia.ultramarine.data.ContainerType;
import com.voxelutopia.ultramarine.data.ModFoods;
import com.voxelutopia.ultramarine.data.shape.BlockShapes;
import com.voxelutopia.ultramarine.data.shape.RawVoxelShape;
import com.voxelutopia.ultramarine.data.shape.ShapeFunction;
import com.voxelutopia.ultramarine.world.block.*;
import com.voxelutopia.ultramarine.world.block.state.ModBlockStateProperties;
import net.minecraft.core.Direction;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
@SuppressWarnings("unused")
public class BlockRegistry {

    // BRICKS
    public static final Registered<BaseBlock> CYAN_BRICKS = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_bricks", () -> new BaseBlock());
    public static final Registered<Block> CYAN_BRICK_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_brick_slab", () -> new BaseSlab(CYAN_BRICKS.get()));
    public static final Registered<Block> CYAN_BRICK_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_brick_stairs", () -> new BaseStairs(CYAN_BRICKS.get()));
    public static final Registered<Block> CYAN_BRICK_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_brick_wall", () -> new BaseWall(CYAN_BRICKS.get()));

    public static final Registered<BaseBlock> BLACK_BRICKS = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_bricks", () -> new BaseBlock());
    public static final Registered<Block> BLACK_BRICK_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_brick_slab", () -> new BaseSlab(BLACK_BRICKS.get()));
    public static final Registered<Block> BLACK_BRICK_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_brick_stairs", () -> new BaseStairs(BLACK_BRICKS.get()));
    public static final Registered<Block> BLACK_BRICK_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_brick_wall", () -> new BaseWall(BLACK_BRICKS.get()));

    public static final Registered<BaseBlock> BROWNISH_RED_STONE_BRICKS = RegistrySupport.register(BuiltInRegistries.BLOCK, "brownish_red_stone_bricks", () -> new BaseBlock());
    public static final Registered<Block> BROWNISH_RED_STONE_BRICK_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "brownish_red_stone_brick_slab", () -> new BaseSlab(BROWNISH_RED_STONE_BRICKS.get()));
    public static final Registered<Block> BROWNISH_RED_STONE_BRICK_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "brownish_red_stone_brick_stairs", () -> new BaseStairs(BROWNISH_RED_STONE_BRICKS.get()));
    public static final Registered<Block> BROWNISH_RED_STONE_BRICK_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "brownish_red_stone_brick_wall", () -> new BaseWall(BROWNISH_RED_STONE_BRICKS.get()));

    public static final Registered<BaseBlock> WHITE_AND_PINK_MIXED_BRICKS = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_and_pink_mixed_bricks", () -> new BaseBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> WHITE_AND_PINK_MIXED_BRICK_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_and_pink_mixed_brick_slab", () -> new BaseSlab(WHITE_AND_PINK_MIXED_BRICKS.get()));
    public static final Registered<Block> WHITE_AND_PINK_MIXED_BRICK_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_and_pink_mixed_brick_stairs", () -> new BaseStairs(WHITE_AND_PINK_MIXED_BRICKS.get()));
    public static final Registered<Block> WHITE_AND_PINK_MIXED_BRICK_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_and_pink_mixed_brick_wall", () -> new BaseWall(WHITE_AND_PINK_MIXED_BRICKS.get()));

    public static final Registered<BaseBlock> GREEN_WEATHERED_BRICKS = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_weathered_bricks", () -> new BaseBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> GREEN_WEATHERED_BRICK_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_weathered_brick_slab", () -> new BaseSlab(GREEN_WEATHERED_BRICKS.get()));
    public static final Registered<Block> GREEN_WEATHERED_BRICK_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_weathered_brick_stairs", () -> new BaseStairs(GREEN_WEATHERED_BRICKS.get()));
    public static final Registered<Block> GREEN_WEATHERED_BRICK_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_weathered_brick_wall", () -> new BaseWall(GREEN_WEATHERED_BRICKS.get()));

    // STONES
    public static final Registered<BaseBlock> PALE_YELLOW_STONE = RegistrySupport.register(BuiltInRegistries.BLOCK, "pale_yellow_stone", () -> new BaseBlock());
    public static final Registered<Block> PALE_YELLOW_STONE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "pale_yellow_stone_slab", () -> new BaseSlab(PALE_YELLOW_STONE.get()));
    public static final Registered<Block> PALE_YELLOW_STONE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "pale_yellow_stone_stairs", () -> new BaseStairs(PALE_YELLOW_STONE.get()));
    public static final Registered<BaseBlock> VARIEGATED_ROCKS = RegistrySupport.register(BuiltInRegistries.BLOCK, "variegated_rocks", () -> new BaseBlock());
    public static final Registered<Block> VARIEGATED_ROCK_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "variegated_rock_slab", () -> new BaseSlab(VARIEGATED_ROCKS.get()));
    public static final Registered<Block> VARIEGATED_ROCK_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "variegated_rock_stairs", () -> new BaseStairs(VARIEGATED_ROCKS.get()));
    public static final Registered<BaseBlock> WEATHERED_STONE = RegistrySupport.register(BuiltInRegistries.BLOCK, "weathered_stone", () -> new BaseBlock());
    public static final Registered<Block> WEATHERED_STONE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "weathered_stone_slab", () -> new BaseSlab(WEATHERED_STONE.get()));
    public static final Registered<Block> WEATHERED_STONE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "weathered_stone_stairs", () -> new BaseStairs(WEATHERED_STONE.get()));
    public static final Registered<BaseBlock> POLISHED_WEATHERED_STONE = RegistrySupport.register(BuiltInRegistries.BLOCK, "polished_weathered_stone", () -> new BaseBlock());
    public static final Registered<Block> POLISHED_WEATHERED_STONE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "polished_weathered_stone_slab", () -> new BaseSlab(POLISHED_WEATHERED_STONE.get()));
    public static final Registered<Block> POLISHED_WEATHERED_STONE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "polished_weathered_stone_stairs", () -> new BaseStairs(POLISHED_WEATHERED_STONE.get()));
    public static final Registered<Block> POLISHED_WEATHERED_STONE_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "polished_weathered_stone_wall", () -> new BaseWall(POLISHED_WEATHERED_STONE.get()));
    public static final Registered<Block> GREEN_WEATHERED_STONE = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_weathered_stone", () -> new BaseBlock(BaseBlockProperty.stone()));

    // FLOOR TILES
    public static final Registered<BaseBlock> LIGHT_CYAN_FLOOR_TILE = RegistrySupport.register(BuiltInRegistries.BLOCK, "light_cyan_floor_tile", () -> new BaseBlock(BaseBlockProperty.tile()));
    public static final Registered<Block> LIGHT_CYAN_FLOOR_TILE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "light_cyan_floor_tile_slab", () -> new BaseSlab(LIGHT_CYAN_FLOOR_TILE.get()));
    public static final Registered<Block> LIGHT_CYAN_FLOOR_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "light_cyan_floor_tile_stairs", () -> new BaseStairs(LIGHT_CYAN_FLOOR_TILE.get()));
    public static final Registered<Block> LIGHT_CYAN_FLOOR_TILE_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "light_cyan_floor_tile_wall", () -> new BaseWall(LIGHT_CYAN_FLOOR_TILE.get()));
    public static final Registered<BaseBlock> CYAN_FLOOR_TILE = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_floor_tile", () -> new BaseBlock(BaseBlockProperty.tile()));
    public static final Registered<Block> CYAN_FLOOR_TILE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_floor_tile_slab", () -> new BaseSlab(CYAN_FLOOR_TILE.get()));
    public static final Registered<Block> CYAN_FLOOR_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_floor_tile_stairs", () -> new BaseStairs(CYAN_FLOOR_TILE.get()));
    public static final Registered<Block> CYAN_FLOOR_TILE_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_floor_tile_wall", () -> new BaseWall(CYAN_FLOOR_TILE.get()));
    public static final Registered<BaseBlock> DARK_CYAN_FLOOR_TILE = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_cyan_floor_tile", () -> new BaseBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> DARK_CYAN_FLOOR_TILE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_cyan_floor_tile_slab", () -> new BaseSlab(DARK_CYAN_FLOOR_TILE.get()));
    public static final Registered<Block> DARK_CYAN_FLOOR_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_cyan_floor_tile_stairs", () -> new BaseStairs(DARK_CYAN_FLOOR_TILE.get()));
    public static final Registered<Block> DARK_CYAN_FLOOR_TILE_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_cyan_floor_tile_wall", () -> new BaseWall(DARK_CYAN_FLOOR_TILE.get()));
    public static final Registered<Block> LAYERED_CYAN_FLOOR_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "layered_cyan_floor_tiles", () -> new BaseHorizontalDirectionalBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> VERTICAL_CYAN_FLOOR_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "vertical_cyan_floor_tiles", () -> new BaseHorizontalDirectionalBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> MIXED_CYAN_FLOOR_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "mixed_cyan_floor_tiles", () -> new BaseHorizontalDirectionalBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> CHISELED_CYAN_FLOOR_TILE = RegistrySupport.register(BuiltInRegistries.BLOCK, "chiseled_cyan_floor_tile", () -> new BaseBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> CUT_CYAN_FLOOR_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "cut_cyan_floor_tiles", () -> new BaseBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> WEATHERED_RED_STONE_TILE = RegistrySupport.register(BuiltInRegistries.BLOCK, "weathered_red_stone_tile", () -> new BaseBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> WEATHERED_RED_STONE_TILE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "weathered_red_stone_tile_slab", () -> new BaseSlab(DARK_CYAN_FLOOR_TILE.get()));
    public static final Registered<Block> WEATHERED_RED_STONE_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "weathered_red_stone_tile_stairs", () -> new BaseStairs(DARK_CYAN_FLOOR_TILE.get()));
    public static final Registered<Block> WEATHERED_RED_STONE_TILE_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "weathered_red_stone_tile_wall", () -> new BaseWall(DARK_CYAN_FLOOR_TILE.get()));
    public static final Registered<BaseBlock> RED_FLOOR_TILE = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_floor_tile", () -> new BaseBlock(BaseBlockProperty.tile()));
    public static final Registered<Block> RED_FLOOR_TILE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_floor_tile_slab", () -> new BaseSlab(RED_FLOOR_TILE.get()));
    public static final Registered<Block> RED_FLOOR_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_floor_tile_stairs", () -> new BaseStairs(RED_FLOOR_TILE.get()));
    public static final Registered<Block> RED_FLOOR_TILE_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_floor_tile_wall", () -> new BaseWall(RED_FLOOR_TILE.get()));
    public static final Registered<Block> BLUE_AND_BLACK_TILE = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_black_tile", () -> new BaseBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> BLUE_AND_BLACK_TILE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_black_tile_slab", () -> new BaseSlab(DARK_CYAN_FLOOR_TILE.get()));
    public static final Registered<Block> BLUE_AND_BLACK_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_black_tile_stairs", () -> new BaseStairs(DARK_CYAN_FLOOR_TILE.get()));
    public static final Registered<Block> BLUE_AND_BLACK_TILE_WALL = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_black_tile_wall", () -> new BaseWall(DARK_CYAN_FLOOR_TILE.get()));
    public static final Registered<BaseBlock> GREEN_GLAZED_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_glazed_tiles", () -> new BaseBlock(BaseBlockProperty.glazed()));
    public static final Registered<Block> GREEN_GLAZED_TILE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_glazed_tile_slab", () -> new BaseSlab(GREEN_GLAZED_TILES.get()));
    public static final Registered<Block> GREEN_GLAZED_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_glazed_tile_stairs", () -> new BaseStairs(GREEN_GLAZED_TILES.get()));
    public static final Registered<Block> BLACK_FLOOR_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_floor_tiles", () -> new BaseBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> BLACK_FLOOR_TILES_LITTLE_MOSSY = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_floor_tiles_little_mossy", () -> new BaseHorizontalDirectionalBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> BLACK_FLOOR_TILES_MODERATE_MOSSY = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_floor_tiles_moderate_mossy", () -> new BaseHorizontalDirectionalBlock(BaseBlockProperty.stone()));
    public static final Registered<Block> BLACK_FLOOR_TILES_VERY_MOSSY = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_floor_tiles_very_mossy", () -> new BaseHorizontalDirectionalBlock(BaseBlockProperty.stone()));

    // WOODEN
    public static final Registered<BaseBlock> ROSEWOOD_PLANKS = RegistrySupport.register(BuiltInRegistries.BLOCK, "rosewood_planks", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> ROSEWOOD_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "rosewood_slab", () -> new BaseSlab(ROSEWOOD_PLANKS.get()));
    public static final Registered<Block> ROSEWOOD_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "rosewood_stairs", () -> new BaseStairs(ROSEWOOD_PLANKS.get()));
    public static final Registered<Block> ROSEWOOD_FENCE = RegistrySupport.register(BuiltInRegistries.BLOCK, "rosewood_fence", () -> new BaseFence(ROSEWOOD_PLANKS.get()));
    public static final Registered<Block> VARNISHED_ROSEWOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "varnished_rosewood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<BaseBlock> BAMBOO_MAT = RegistrySupport.register(BuiltInRegistries.BLOCK, "bamboo_mat", () -> new BaseBlock(BaseBlockProperty.bamboo_wood()));
    public static final Registered<Block> BAMBOO_MAT_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "bamboo_mat_slab", () -> new BaseSlab(BAMBOO_MAT.get()));
    public static final Registered<Block> BAMBOO_MAT_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "bamboo_mat_stairs", () -> new BaseStairs(BAMBOO_MAT.get()));

    // ROOF TILES
    public static final Registered<Block> GRAY_ROOF_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "gray_roof_tiles", () -> new RoofTiles(DyeColor.GRAY, RoofTiles.RoofTileType.NORMAL));
    public static final Registered<Block> GRAY_ROOF_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "gray_roof_tile_stairs", () -> new RoofTiles(DyeColor.GRAY, RoofTiles.RoofTileType.STAIRS));
    public static final Registered<Block> GRAY_ROOF_TILE_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "gray_roof_tile_edge", () -> new RoofTiles(DyeColor.GRAY, RoofTiles.RoofTileType.EDGE));
    public static final Registered<Block> YELLOW_ROOF_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_roof_tiles", () -> new RoofTiles(DyeColor.YELLOW, RoofTiles.RoofTileType.NORMAL));
    public static final Registered<Block> YELLOW_ROOF_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_roof_tile_stairs", () -> new RoofTiles(DyeColor.YELLOW, RoofTiles.RoofTileType.STAIRS));
    public static final Registered<Block> YELLOW_ROOF_TILE_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_roof_tile_edge", () -> new RoofTiles(DyeColor.YELLOW, RoofTiles.RoofTileType.EDGE));
    public static final Registered<Block> GREEN_ROOF_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_roof_tiles", () -> new RoofTiles(DyeColor.GREEN, RoofTiles.RoofTileType.NORMAL));
    public static final Registered<Block> GREEN_ROOF_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_roof_tile_stairs", () -> new RoofTiles(DyeColor.GREEN, RoofTiles.RoofTileType.STAIRS));
    public static final Registered<Block> GREEN_ROOF_TILE_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_roof_tile_edge", () -> new RoofTiles(DyeColor.GREEN, RoofTiles.RoofTileType.EDGE));
    public static final Registered<Block> BLUE_ROOF_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_roof_tiles", () -> new RoofTiles(DyeColor.BLUE, RoofTiles.RoofTileType.NORMAL));
    public static final Registered<Block> BLUE_ROOF_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_roof_tile_stairs", () -> new RoofTiles(DyeColor.BLUE, RoofTiles.RoofTileType.STAIRS));
    public static final Registered<Block> BLUE_ROOF_TILE_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_roof_tile_edge", () -> new RoofTiles(DyeColor.BLUE, RoofTiles.RoofTileType.EDGE));
    public static final Registered<Block> CYAN_ROOF_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_roof_tiles", () -> new RoofTiles(DyeColor.CYAN, RoofTiles.RoofTileType.NORMAL));
    public static final Registered<Block> CYAN_ROOF_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_roof_tile_stairs", () -> new RoofTiles(DyeColor.CYAN, RoofTiles.RoofTileType.STAIRS));
    public static final Registered<Block> CYAN_ROOF_TILE_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_roof_tile_edge", () -> new RoofTiles(DyeColor.CYAN, RoofTiles.RoofTileType.EDGE));
    public static final Registered<Block> BLACK_ROOF_TILES = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_roof_tiles", () -> new RoofTiles(DyeColor.BLACK, RoofTiles.RoofTileType.NORMAL));
    public static final Registered<Block> BLACK_ROOF_TILE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_roof_tile_stairs", () -> new RoofTiles(DyeColor.BLACK, RoofTiles.RoofTileType.STAIRS));
    public static final Registered<Block> BLACK_ROOF_TILE_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_roof_tile_edge", () -> new RoofTiles(DyeColor.BLACK, RoofTiles.RoofTileType.EDGE));

    // ROOF RIDGE
    public static final Registered<Block> BLACK_ROOF_RIDGE_UPPER = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_roof_ridge_upper", () -> new RoofRidge(DyeColor.BLACK, RoofRidge.RoofRidgeType.UPPER));
    public static final Registered<Block> BLACK_ROOF_RIDGE_LOWER = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_roof_ridge_lower", () -> new RoofRidge(DyeColor.BLACK, RoofRidge.RoofRidgeType.LOWER));
    public static final Registered<Block> BLACK_ROOF_RIDGE_CONNECTION = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_roof_ridge_connection", () -> new RoofRidgeConnection(DyeColor.BLACK, SnowRoofRidge.RoofRidgeType.CONNECTION));
    public static final Registered<Block> BLACK_MAIN_ROOF_RIDGE_CONNECTION = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_main_roof_ridge_connection", () -> new RoofMainRidgeConnection(DyeColor.BLACK, SnowRoofRidge.RoofRidgeType.MAIN_CONNECTION));
    public static final Registered<Block> BLACK_ROOF_RIDGE_UPPER_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_roof_ridge_upper_slab", () -> new BaseSlab(BaseBlockProperty.stone()));
    public static final Registered<Block> BLACK_MAIN_ROOF_RIDGE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_main_roof_ridge_slab", () -> new BaseHorizontalDirectionalSlab(BaseBlockProperty.stone()));
    public static final Registered<Block> BLACK_MAIN_ROOF_RIDGE_PANEL = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_main_roof_ridge_panel", () -> new RoofRidgePanel(BaseBlockProperty.stone()));
    public static final Registered<Block> BLACK_MAIN_ROOF_RIDGE_PLATE = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_main_roof_ridge_plate", () -> new RoofRidgePlate(BaseBlockProperty.stone()));
    public static final Registered<Block> BLACK_MAIN_ROOF_RIDGE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_main_roof_ridge_stairs", () -> new StraightStairBlock(BaseBlockProperty.stone()));

    public static final Registered<Block> YELLOW_ROOF_RIDGE_UPPER = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_roof_ridge_upper", () -> new RoofRidge(DyeColor.YELLOW, RoofRidge.RoofRidgeType.UPPER));
    public static final Registered<Block> YELLOW_ROOF_RIDGE_LOWER = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_roof_ridge_lower", () -> new RoofRidge(DyeColor.YELLOW, RoofRidge.RoofRidgeType.LOWER));
    public static final Registered<Block> YELLOW_ROOF_RIDGE_CONNECTION = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_roof_ridge_connection", () -> new RoofRidgeConnection(DyeColor.YELLOW, SnowRoofRidge.RoofRidgeType.CONNECTION));
    public static final Registered<Block> YELLOW_MAIN_ROOF_RIDGE_CONNECTION = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_main_roof_ridge_connection", () -> new RoofMainRidgeConnection(DyeColor.YELLOW, SnowRoofRidge.RoofRidgeType.MAIN_CONNECTION));
    public static final Registered<Block> YELLOW_ROOF_RIDGE_UPPER_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_roof_ridge_upper_slab", () -> new BaseSlab(BaseBlockProperty.stone()));
    public static final Registered<Block> YELLOW_MAIN_ROOF_RIDGE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_main_roof_ridge_slab", () -> new BaseHorizontalDirectionalSlab(BaseBlockProperty.stone()));
    public static final Registered<Block> YELLOW_MAIN_ROOF_RIDGE_PANEL = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_main_roof_ridge_panel", () -> new RoofRidgePanel(BaseBlockProperty.stone()));
    public static final Registered<Block> YELLOW_MAIN_ROOF_RIDGE_PLATE = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_main_roof_ridge_plate", () -> new RoofRidgePlate(BaseBlockProperty.stone()));
    public static final Registered<Block> YELLOW_MAIN_ROOF_RIDGE_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_main_roof_ridge_stairs", () -> new StraightStairBlock(BaseBlockProperty.stone()));

    // SIMPLE WOODEN BRACKETS
    public static final Registered<Block> OAK_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "oak_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> SPRUCE_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "spruce_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> BIRCH_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "birch_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> JUNGLE_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "jungle_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> ACACIA_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "acacia_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> DARK_OAK_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_oak_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> CRIMSON_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "crimson_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> WARPED_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "warped_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> MANGROVE_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "mangrove_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> CHERRY_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "cherry_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> VARNISHED_ROSEWOOD_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "varnished_rosewood_bracket", () -> new Bracket(BaseBlockProperty.wood()));

    // SIMPLE CARVED WOOD
    public static final Registered<Block> RED_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_CARVED_WOODEN_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_carved_wooden_slab", () -> new BaseSlab(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_CARVED_WOODEN_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_carved_wooden_stairs", () -> new StraightStairBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_CARVED_WOODEN_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_carved_wooden_slab", () -> new BaseSlab(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_CARVED_WOODEN_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_carved_wooden_stairs", () -> new StraightStairBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_CARVED_WOODEN_BRACKET_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_carved_wooden_bracket_stairs", () -> new StraightStairBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_CARVED_WOODEN_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_carved_wooden_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_CARVED_WOODEN_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_carved_wooden_slab", () -> new BaseSlab(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_CARVED_WOODEN_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_carved_wooden_stairs", () -> new StraightStairBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_CARVED_WOODEN_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_carved_wooden_bracket", () -> new Bracket(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_CARVED_WOODEN_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_carved_wooden_slab", () -> new BaseSlab(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_CARVED_WOODEN_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_carved_wooden_stairs", () -> new StraightStairBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_CARVED_WOODEN_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_carved_wooden_bracket", () -> new Bracket(BaseBlockProperty.wood()));

    // MIXED CARVED WOOD
    public static final Registered<Block> ORANGE_AND_BLUE_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "orange_and_blue_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> ORANGE_AND_GREEN_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "orange_and_green_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_AND_BLUE_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_and_blue_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> DARK_GREEN_AND_DARK_BLUE_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_green_and_dark_blue_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> DARK_BLUE_AND_DARK_GREEN_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_blue_and_dark_green_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLACK_WHITE_GREEN_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_white_green_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLACK_WHITE_BLUE_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_white_blue_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_AND_GREEN_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_and_green_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_AND_RED_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_red_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));

    public static final Registered<Block> BLUE_WHITE_RED_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_white_red_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_WHITE_RED_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_white_red_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_AND_YELLOW_CARVED_WOOD_VARIANT_1 = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_yellow_carved_wood_variant_1", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_AND_YELLOW_CARVED_WOOD_VARIANT_2 = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_yellow_carved_wood_variant_2", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_AND_YELLOW_CARVED_WOOD_VARIANT_3 = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_yellow_carved_wood_variant_3", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YELLOW_AND_GREEN_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_and_green_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YELLOW_GREEN_BLUE_CARVED_WOOD = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_green_blue_carved_wood", () -> new BaseBlock(BaseBlockProperty.wood()));

    // DARK OAK
    public static final Registered<Block> CARVED_DARK_OAK_BEAM = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_dark_oak_beam", () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CARVED_DARK_OAK_BEAM_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_dark_oak_beam_edge", () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GILDED_DARK_OAK = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CHISELED_GILDED_DARK_OAK = RegistrySupport.register(BuiltInRegistries.BLOCK, "chiseled_gilded_dark_oak", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GILDED_DARK_OAK_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_slab", () -> new BaseSlab(BaseBlockProperty.wood()));
    public static final Registered<Block> GILDED_DARK_OAK_STAIRS = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_stairs", () -> new StraightStairBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GILDED_DARK_OAK_BRACKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_bracket", () -> new Bracket(BaseBlockProperty.wood()));

    // CARVED CARPETS
    public static final Registered<Block> RED_CARVED_CARPET = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_carved_carpet", () -> new CarvedCarpet(DyeColor.RED));
    public static final Registered<Block> BLUE_CARVED_CARPET = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_carved_carpet", () -> new CarvedCarpet(DyeColor.BLUE));

    // PILLARS
    public static final Registered<Block> CARVED_RED_PILLAR = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_red_pillar", () -> new BaseBlock(BaseBlockProperty.terracotta()));
    public static final Registered<Block> CARVED_RED_PILLAR_BASE = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_red_pillar_base", () -> new BaseBlock(BaseBlockProperty.terracotta()));
    public static final Registered<Block> CARVED_RED_PILLAR_HEAD = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_red_pillar_head", () -> new BaseDirectionalBlock(BaseBlockProperty.terracotta()));
    public static final Registered<Block> SPRUCE_PILLAR_BASE = RegistrySupport.register(BuiltInRegistries.BLOCK, "spruce_pillar_base", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> STRIPPED_DARK_OAK_PILLAR_BASE = RegistrySupport.register(BuiltInRegistries.BLOCK, "stripped_dark_oak_pillar_base", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_1 = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_pillar_head_variant_1", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_2 = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_pillar_head_variant_2", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_3 = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_pillar_head_variant_3", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_4 = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_pillar_head_variant_4", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GILDED_DARK_OAK_PILLAR_HEAD_VARIANT_5 = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_pillar_head_variant_5", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_AND_WHITE_PILLAR_BASE = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_and_white_pillar_base", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_AND_WHITE_DECORATED_PILLAR = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_and_white_decorated_pillar", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_AND_WHITE_PILLAR_HEAD = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_and_white_pillar_head", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> STONE_PILLAR_BASE = RegistrySupport.register(BuiltInRegistries.BLOCK, "stone_pillar_base", () -> new BaseBlock(BaseBlockProperty.stone()));

    // FANGXIN
    public static final Registered<Block> GREEN_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_fangxin", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_fangxin", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_fangxin_edge", () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_AND_BLUE_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_and_blue_fangxin", () -> new BasePillarBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_AND_BLUE_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_and_blue_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_AND_BLUE_FANGXIN_EDGE_VARIANT = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_and_blue_fangxin_edge_variant", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_BLUE_WHITE_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_blue_white_fangxin", () -> new BasePillarBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_BLUE_WHITE_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_blue_white_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_AND_GREEN_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_green_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YELLOW_AND_GREEN_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_and_green_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> DARK_BLUE_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_blue_fangxin", () -> new BasePillarBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> DARK_BLUE_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_blue_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_AND_WHITE_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_white_fangxin", () -> new BasePillarBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_AND_DARK_BLUE_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_and_dark_blue_fangxin", () -> new BasePillarBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> WHITE_AND_CYAN_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_and_cyan_fangxin", () -> new BasePillarBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> WHITE_AND_CYAN_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_and_cyan_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> WHITE_AND_BLUE_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_and_blue_fangxin", () -> new BasePillarBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> WHITE_AND_BLUE_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_and_blue_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_CYAN_BLUE_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_cyan_blue_fangxin", () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_CYAN_BLUE_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_cyan_blue_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_CYAN_BLUE_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_cyan_blue_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_CYAN_RED_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_cyan_red_fangxin", () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_CYAN_RED_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_cyan_red_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_BLUE_CYAN_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_blue_cyan_fangxin", () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_BLUE_RED_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_blue_red_fangxin", () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_AND_YELLOW_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_and_yellow_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> MING_BLUE_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "ming_blue_jinzhuomo_shinianyu_xuanzi_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> MING_BLUE_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "ming_blue_gilded_jinzhuomo_shinianyu_xuanzi_fangxin",
            () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> MING_BLUE_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "ming_blue_gilded_jinzhuomo_shinianyu_xuanzi_fangxin_edge",
            () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> MING_GREEN_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "ming_green_gilded_jinzhuomo_shinianyu_xuanzi_fangxin",
            () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> MING_GREEN_GILDED_JINZHUOMO_SHINIANYU_XUANZI_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "ming_green_gilded_jinzhuomo_shinianyu_xuanzi_fangxin_edge",
            () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> QING_BLUE_PLAIN_JINZHUOMO_SHINIANYU_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "qing_blue_plain_jinzhuomo_shinianyu_fangxin",
            () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_NIANYUZHUANG_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_nianyuzhuang_fangxin", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_NIANYUZHUANG_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_nianyuzhuang_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_PATTERNED_NIANYUZHUANG_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_patterned_nianyuzhuang_fangxin", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_PATTERNED_NIANYUZHUANG_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_patterned_nianyuzhuang_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_GREEN_NIANYUZHUANG_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_green_nianyuzhuang_fangxin", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_GREEN_NIANYUZHUANG_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_green_nianyuzhuang_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_PATTERNED_WUCHAIZHUANG_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_patterned_wuchaizhuang_fangxin", () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_PATTERNED_WUCHAIZHUANG_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_patterned_wuchaizhuang_fangxin_edge", () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_GREEN_WUCHAIZHUANG_FANGXIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_green_wuchaizhuang_fangxin", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_GREEN_WUCHAIZHUANG_FANGXIN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_green_wuchaizhuang_fangxin_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));

    // ZHAOTOU
    public static final Registered<Block> BLUE_ZHAOTOU_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_zhaotou_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_AND_BLUE_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_and_blue_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_AND_GREEN_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_green_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_AND_GREEN_DOUBLE_LAYERED_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_green_double_layered_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_AND_RED_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_and_red_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> CYAN_AND_BLUE_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_and_blue_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GRAY_BLACK_RED_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "gray_black_red_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_GREEN_RED_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_green_red_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_AND_BLUE_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_and_blue_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_AND_YELLOW_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_and_yellow_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_GREEN_BLUE_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_green_blue_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> WHITE_BLUE_GREEN_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_blue_green_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> MING_YANZHUOMO_SHINIANYU_OUTER_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "ming_yanzhuomo_shinianyu_outer_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> MING_YANZHUOMO_SHINIANYU_OUTER_ZHAOTOU_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "ming_yanzhuomo_shinianyu_outer_zhaotou_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_NIANYUZHUANG_ZHAOTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_nianyuzhuang_zhaotou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_NIANYUZHUANG_ZHAOTOU_CONNECTION = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_nianyuzhuang_zhaotou_connection", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));

    // GUTOU
    public static final Registered<Block> GREEN_BLUE_BLACK_GUTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_blue_black_gutou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_GREEN_YELLOW_GUTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_green_yellow_gutou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_AND_YELLOW_GUTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_yellow_gutou", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> MING_YANZHUOMO_SHINIANYU_OUTER_GUTOU_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "ming_yanzhuomo_shinianyu_outer_gutou_edge", () -> new BaseDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> YUAN_NIANYUZHUANG_GUTOU = RegistrySupport.register(BuiltInRegistries.BLOCK, "yuan_nianyuzhuang_gutou", () -> new ChiralDirectionalBlock(BaseBlockProperty.wood()));

    // WOODEN RAFTERS
    public static final Registered<Block> OAK_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "oak_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> OAK_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "oak_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> SPRUCE_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "spruce_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> SPRUCE_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "spruce_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> BIRCH_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "birch_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> BIRCH_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "birch_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> JUNGLE_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "jungle_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> JUNGLE_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "jungle_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> ACACIA_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "acacia_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> ACACIA_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "acacia_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> DARK_OAK_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_oak_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> DARK_OAK_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_oak_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> CRIMSON_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "crimson_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> CRIMSON_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "crimson_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> WARPED_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "warped_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> WARPED_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "warped_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> MANGROVE_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "mangrove_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> MANGROVE_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "mangrove_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> CHERRY_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "cherry_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> CHERRY_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "cherry_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));

    // DECORATED RAFTERS
    public static final Registered<Block> GILDED_DARK_OAK_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> GILDED_DARK_OAK_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_TIGER_EYE_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_tiger_eye_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_TIGER_EYE_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_tiger_eye_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_CARVED_TIGER_EYE_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_carved_tiger_eye_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> BLUE_CARVED_TIGER_EYE_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_carved_tiger_eye_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_TIGER_EYE_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_tiger_eye_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_TIGER_EYE_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_tiger_eye_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_WANZI_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_wanzi_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_WANZI_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_wanzi_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_CARVED_WANZI_RAFTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_carved_wanzi_rafter", () -> new Rafter(BaseBlockProperty.wood()));
    public static final Registered<Block> GREEN_CARVED_WANZI_RAFTER_END = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_carved_wanzi_rafter_end", () -> new RafterEnd(BaseBlockProperty.wood()));

    // BEAM HEAD
    public static final Registered<Block> GILDED_DARK_OAK_BEAM_HEAD = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_beam_head", () -> new BeamHead(BaseBlockProperty.wood()));
    public static final Registered<Block> QING_GREEN_BEAM_HEAD = RegistrySupport.register(BuiltInRegistries.BLOCK, "qing_green_beam_head", () -> new WallSideBlock(BaseBlockProperty.wood(), 14));

    // ARCHITRAVE
    public static final Registered<Block> RED_AND_CYAN_CARVED_ARCHITRAVE = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_and_cyan_carved_architrave", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_AND_CYAN_CARVED_ARCHITRAVE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_and_cyan_carved_architrave_slab", () -> new BaseSlab(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_AND_BLUE_CARVED_ARCHITRAVE = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_and_blue_carved_architrave", () -> new BaseBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_AND_BLUE_CARVED_ARCHITRAVE_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_and_blue_carved_architrave_slab", () -> new BaseSlab(BaseBlockProperty.wood()));
    public static final Registered<Block> EMPTY_TUANHUA_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "empty_tuanhua_slab", () -> new BaseSlab(BaseBlockProperty.wood()));
    public static final Registered<Block> FULL_TUANHUA_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "full_tuanhua_slab", () -> new BaseSlab(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_AND_CYAN_TUANHUA_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_and_cyan_tuanhua_slab", () -> new BaseSlab(BaseBlockProperty.wood()));
    public static final Registered<Block> RED_CARVED_ARCHITRAVE = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_carved_architrave", () -> new BaseSlab(BaseBlockProperty.wood()));
    public static final Registered<Block> WHITE_AND_RED_SLAB = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_and_red_slab", () -> new BaseSlab(BaseBlockProperty.wood()));

    // TOP LAYER EAVES
    public static final Registered<Block> YELLOW_GREEN_GLAZED_TOP_LAYER_EAVES = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_green_glazed_top_layer_eaves",
            () -> new WallSideBlock(BaseBlockProperty.glazed(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 12, 16, 16, 16))));

    // QUETI
    public static final Registered<Block> LONG_GILDED_DARK_OAK_QUETI = RegistrySupport.register(BuiltInRegistries.BLOCK, "long_gilded_dark_oak_queti", () -> new WallSideBlock(BaseBlockProperty.wood(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 4, 13, 16, 16, 15))));
    public static final Registered<Block> LONG_GILDED_DARK_OAK_QUETI_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "long_gilded_dark_oak_queti_edge", () -> new OrientableWallSideBlock(BaseBlockProperty.wood(), ShapeFunction.sideOrientedShape(new RawVoxelShape(0, -4, 12, 32, 16, 16))));
    public static final Registered<Block> HORIZONTAL_GILDED_DARK_OAK_QUETI = RegistrySupport.register(BuiltInRegistries.BLOCK, "horizontal_gilded_dark_oak_queti", () -> new SideAxialBlock(BaseBlockProperty.wood(),
            ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(6, 0, 0, 10, 16, 16)), ShapeFunction.cardinalRotations(new RawVoxelShape(6, 8, -16, 10, 16, 0)))));
    public static final Registered<Block> CENTRAL_GILDED_DARK_OAK_QUETI = RegistrySupport.register(BuiltInRegistries.BLOCK, "central_gilded_dark_oak_queti", () -> new CentralAxialBlock(BaseBlockProperty.wood(),
            ShapeFunction.exclude(ShapeFunction.axialRotations(new RawVoxelShape(-16, 0, 6, 32, 16, 10)), ShapeFunction.axialRotations(new RawVoxelShape(0, 0, 6, 16, 8, 10)))));
    public static final Registered<Block> VERTICAL_GILDED_DARK_OAK_QUETI = RegistrySupport.register(BuiltInRegistries.BLOCK, "vertical_gilded_dark_oak_queti", () -> new SideAxialBlock(BaseBlockProperty.wood(),
            ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(6, 0, 0, 10, 16, 16)), ShapeFunction.cardinalRotations(new RawVoxelShape(6, -16, 8, 10, 0, 16)))));
    public static final Registered<Block> WOODEN_QUETI = RegistrySupport.register(BuiltInRegistries.BLOCK, "wooden_queti", () -> new WallSideBlock(BaseBlockProperty.wood(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 11, 14, 16, 16, 15))));
    public static final Registered<Block> WOODEN_QUETI_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "wooden_queti_edge", () -> new OrientableWallSideBlock(BaseBlockProperty.wood(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 14, 16, 16, 15))));
    public static final Registered<Block> TALL_WOODEN_QUETI_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "tall_wooden_queti_edge", () -> new OrientableWallSideBlock(BaseBlockProperty.wood(),
            ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 14, 16, 16, 15)), ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 14, 8, 0, 15)))));
    public static final Registered<Block> LARGE_WOODEN_QUETI_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_wooden_queti_edge", () -> new OrientableWallSideBlock(BaseBlockProperty.wood(),
            ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 14, 16, 16, 15)), ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 14, 8, 0, 15)), ShapeFunction.cardinalRotations(new RawVoxelShape(16, 8, 14, 32, 16, 15)))));
    public static final Registered<Block> SHORT_GLAZED_QUETI = RegistrySupport.register(BuiltInRegistries.BLOCK, "short_glazed_queti", () -> new OrientableWallSideBlock(BaseBlockProperty.wood(), ShapeFunction.sideOrientedShape(new RawVoxelShape(0, 0, 14, 32, 16, 15))));
    public static final Registered<Block> THICK_CARVED_QUETI = RegistrySupport.register(BuiltInRegistries.BLOCK, "thick_carved_queti", () -> new SideAxialBlock(BaseBlockProperty.wood(), ShapeFunction.cardinalRotations(new RawVoxelShape(6, 0, -7, 10, 16, 32))));
    public static final Registered<Block> SHORT_THICK_GLAZED_QUETI = RegistrySupport.register(BuiltInRegistries.BLOCK, "short_thick_glazed_queti", () -> new SideAxialBlock(BaseBlockProperty.wood(), ShapeFunction.cardinalRotations(new RawVoxelShape(4, 0, -16, 12, 16, 16))));
    public static final Registered<Block> WOODEN_GUALUO = RegistrySupport.register(BuiltInRegistries.BLOCK, "wooden_gualuo", () -> new WallSideBlock(BaseBlockProperty.wood(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 13, 16, 16, 15))));
    public static final Registered<Block> LARGE_WOODEN_GUALUO = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_wooden_gualuo", () -> new WallSideBlock(BaseBlockProperty.wood(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 13, 16, 16, 15))));
    public static final Registered<Block> LARGE_WOODEN_GUALUO_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_wooden_gualuo_edge", () -> new OrientableWallSideBlock(BaseBlockProperty.wood(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 13, 16, 16, 15))));
    public static final Registered<Block> CARVED_STONE_PANEL = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_stone_panel", () -> new CentralAxialBlock(BaseBlockProperty.stone(), 8));
    public static final Registered<Block> CARVED_STONE_PANEL_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_stone_panel_edge", () -> new SideAxialBlock(BaseBlockProperty.stone(), 8));
    public static final Registered<Block> CARVED_STONE_PANEL_CENTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_stone_panel_center", () -> new CentralAxialBlock(BaseBlockProperty.stone(), 8));
    public static final Registered<Block> CARVED_STONE_QUETI_PART = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_stone_queti_part", () -> new SideAxialBlock(BaseBlockProperty.stone(), ShapeFunction.cardinalRotations(new RawVoxelShape(4, 0, -9, 12, 16, 31))));
    public static final Registered<Block> CARVED_STONE_BEAM = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_stone_beam", () -> new SideAxialBlock(BaseBlockProperty.stone(), ShapeFunction.cardinalRotations(new RawVoxelShape(3.5, 0, -16, 12.5, 16, 32))));
    public static final Registered<Block> CARVED_STONE_QUETI = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_stone_queti", () -> new SideAxialBlock(BaseBlockProperty.stone(), ShapeFunction.cardinalRotations(new RawVoxelShape(4, -16, 0, 12, 16, 16))));

    // PATTERNS
    public static final Registered<Block> YELLOW_CARVED_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_carved_pattern", () -> new WallSideBlock(BaseBlockProperty.dye(), ShapeFunction.cardinalRotations(new RawVoxelShape(-6, 2, 15, 22, 14, 16))));
    public static final Registered<Block> CIRCULAR_YELLOW_CARVED_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "circular_yellow_carved_pattern", () -> new SixSideBlock(BaseBlockProperty.dye()));
    public static final Registered<Block> YELLOW_CARVED_FANGXIN_EDGE_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_carved_fangxin_edge_pattern", () -> new OrientableSixSideBlock(BaseBlockProperty.dye()));
    public static final Registered<Block> YELLOW_CARVED_FANGXIN_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_carved_fangxin_pattern", () -> new OrientableSixSideBlock(BaseBlockProperty.dye()));
    public static final Registered<Block> LARGE_YELLOW_CARVED_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_yellow_carved_pattern", () -> new SixSideBlock(BaseBlockProperty.dye(),
            ShapeFunction.sixSideShape(new RawVoxelShape(-16, -16, 15, 32, 32, 16), new RawVoxelShape(-16, 0, -16, 32, 1, 32))));
    public static final Registered<Block> MEDIUM_YELLOW_CARVED_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_yellow_carved_pattern", () -> new OrientableSixSideBlock(BaseBlockProperty.dye(),
            ShapeFunction.orientedSixSideShape(new RawVoxelShape(-16, 0, 15, 32, 32, 16), new RawVoxelShape(-16, 0, -16, 32, 1, 16))));
    public static final Registered<Block> YELLOW_CARVED_ZHAOTOU_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_carved_zhaotou_pattern", () -> new OrientableSixSideBlock(BaseBlockProperty.dye()));
    public static final Registered<Block> LONG_YELLOW_CARVED_ZHAOTOU_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "long_yellow_carved_zhaotou_pattern", () -> new OrientableSixSideBlock(BaseBlockProperty.dye(),
            ShapeFunction.orientedSixSideShape(new RawVoxelShape(0, 0, 15, 16, 32, 16), new RawVoxelShape(0, 0, -16, 16, 1, 16))));
    public static final Registered<Block> CARVED_ZHAOTOU_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_zhaotou_pattern", () -> new OrientableSixSideBlock(BaseBlockProperty.dye()));
    public static final Registered<Block> FLAME_ARCH_WALL_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "flame_arch_wall_pattern", () -> new WallSideBlock(BaseBlockProperty.dye(), ShapeFunction.cardinalRotations(new RawVoxelShape(-4, 0, 15, 20, 16, 16))));
    public static final Registered<Block> GOLDEN_DRAGON_FANGXIN_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "golden_dragon_fangxin_pattern", () -> new WallSideBlock(BaseBlockProperty.dye(), ShapeFunction.cardinalRotations(new RawVoxelShape(-16, 0, 15, 32, 16, 16))));
    public static final Registered<Block> BLUE_FANGXIN_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_fangxin_pattern", () -> new OrientableSixSideBlock(BaseBlockProperty.dye()));
    public static final Registered<Block> BLUE_FANGXIN_PATTERN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_fangxin_pattern_edge", () -> new OrientableSixSideBlock(BaseBlockProperty.dye()));
    public static final Registered<Block> GREEN_FANGXIN_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_fangxin_pattern", () -> new OrientableSixSideBlock(BaseBlockProperty.dye()));
    public static final Registered<Block> GREEN_FANGXIN_PATTERN_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_fangxin_pattern_edge", () -> new OrientableSixSideBlock(BaseBlockProperty.dye()));
    public static final Registered<Block> LIGHT_BLUE_SU_STYLE_CAIHUA = RegistrySupport.register(BuiltInRegistries.BLOCK, "light_blue_su_style_caihua", () -> new WallSideBlock(BaseBlockProperty.dye(), ShapeFunction.cardinalRotations(new RawVoxelShape(-9, 0, 15, 23, 16, 16))));
    public static final Registered<Block> YELLOW_SU_STYLE_CAIHUA = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_su_style_caihua", () -> new WallSideBlock(BaseBlockProperty.dye(), ShapeFunction.cardinalRotations(new RawVoxelShape(-9, 0, 15, 23, 16, 16))));
    public static final Registered<Block> LIGHT_YELLOW_SU_STYLE_CAIHUA = RegistrySupport.register(BuiltInRegistries.BLOCK, "light_yellow_su_style_caihua", () -> new WallSideBlock(BaseBlockProperty.dye(), ShapeFunction.cardinalRotations(new RawVoxelShape(-9, 0, 15, 23, 16, 16))));
    public static final Registered<Block> MEDIUM_SU_STYLE_CAIHUA = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_su_style_caihua", () -> new WallSideBlock(BaseBlockProperty.dye(), ShapeFunction.cardinalRotations(new RawVoxelShape(-16, 8, 15, 32, 32, 16))));
    public static final Registered<Block> LARGE_WHITE_SU_STYLE_CAIHUA = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_white_su_style_caihua", () -> new WallSideBlock(BaseBlockProperty.dye(), ShapeFunction.cardinalRotations(new RawVoxelShape(-16, 0, 15, 32, 32, 16))));
    public static final Registered<Block> LARGE_GREEN_SU_STYLE_CAIHUA = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_green_su_style_caihua", () -> new WallSideBlock(BaseBlockProperty.dye(), ShapeFunction.cardinalRotations(new RawVoxelShape(-16, 0, 15, 32, 32, 16))));
    public static final Registered<Block> LARGE_GRAY_SU_STYLE_CAIHUA = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_gray_su_style_caihua", () -> new WallSideBlock(BaseBlockProperty.dye(), ShapeFunction.cardinalRotations(new RawVoxelShape(-16, 0, 15, 32, 32, 16))));
    public static final Registered<Block> LOONG_TUANHUA = RegistrySupport.register(BuiltInRegistries.BLOCK, "loong_tuanhua", () -> new ChiralOrientableSixSideBlock(BaseBlockProperty.dye(),
            ShapeFunction.sixSideShape(new RawVoxelShape(-16, -16, 15, 32, 32, 16), new RawVoxelShape(-16, 0, -16, 32, 1, 32))));
    public static final Registered<Block> GLAZED_CENTRAL_WALL_PATTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "glazed_central_wall_pattern", () -> new ChiralOrientableSixSideBlock(BaseBlockProperty.dye(),
            ShapeFunction.sixSideShape(new RawVoxelShape(-16, -16, 15, 32, 32, 16), new RawVoxelShape(-16, 0, -16, 32, 1, 32))));
    public static final Registered<Block> GRASS_LUCKY_MOTIF_1 = RegistrySupport.register(BuiltInRegistries.BLOCK, "grass_lucky_motif_1", () -> new OrientableWallSideBlock(BaseBlockProperty.dye(), ShapeFunction.sideShape(1)));
    public static final Registered<Block> GRASS_LUCKY_MOTIF_2 = RegistrySupport.register(BuiltInRegistries.BLOCK, "grass_lucky_motif_2", () -> new OrientableWallSideBlock(BaseBlockProperty.dye(), ShapeFunction.sideShape(1)));
    public static final Registered<Block> GRASS_LUCKY_MOTIF_3 = RegistrySupport.register(BuiltInRegistries.BLOCK, "grass_lucky_motif_3", () -> new OrientableWallSideBlock(BaseBlockProperty.dye(), ShapeFunction.sideShape(1)));

    // CHUIHUA
    public static final Registered<Block> BLUE_AND_GREEN_CHUIHUA = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_green_chuihua",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.diagonal(new RawVoxelShape(2, 2, 2, 14, 16, 14))).diagonallyPlaceable().noOcclusion().build());
    public static final Registered<Block> CYAN_AND_YELLOW_CHUIHUA = RegistrySupport.register(BuiltInRegistries.BLOCK, "cyan_and_yellow_chuihua",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.simpleShape(new RawVoxelShape(0, -16, 0, 16, 16, 16))).noOcclusion().build());
    public static final Registered<Block> GILDED_DARK_OAK_CHUIHUA = RegistrySupport.register(BuiltInRegistries.BLOCK, "gilded_dark_oak_chuihua", () -> new SixSideBlock(BaseBlockProperty.wood(),
            ShapeFunction.sixSideShape(new RawVoxelShape(2, 2, 2, 14, 14, 16), new RawVoxelShape(2, 0, 2, 14, 14, 14)), true));

    // ROOF CHARM
    public static final Registered<Block> GOLDEN_GLAZED_ROOF_CHARM = RegistrySupport.register(BuiltInRegistries.BLOCK, "golden_glazed_roof_charm",
            () -> DecorativeBlock.with(BaseBlockProperty.glazed()).shaped(
                            ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, -16, 16, 0, 32)), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, -16, 16, 16, 16)),
                                    ShapeFunction.cardinalRotations(new RawVoxelShape(4.5, 16, -7.5, 11.5, 29, -0.5)), ShapeFunction.cardinalRotations(new RawVoxelShape(1, 16, 7, 15, 31, 23))))
                    .directional().noOcclusion().build());
    public static final Registered<Block> GOLDEN_GLAZED_ROOF_CHARM_ACCESSORY = RegistrySupport.register(BuiltInRegistries.BLOCK, "golden_glazed_roof_charm_accessory", () -> new WallSideBlock(BaseBlockProperty.glazed(), ShapeFunction.cardinalRotations(new RawVoxelShape(6, 6, 10, 10, 10, 16))));
    public static final Registered<Block> GREEN_GLAZED_ROOF_CHARM = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_glazed_roof_charm",
            () -> DecorativeBlock.with(BaseBlockProperty.glazed()).shaped(
                            ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 0, 16, 4, 32)), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 0, 16, 16, 16)),
                                    ShapeFunction.cardinalRotations(new RawVoxelShape(0, 16, 0, 16, 22, 20)), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 12, 16, 34, 26))))
                    .directional().build());
    public static final Registered<Block> DARK_PRISMARINE_CHIWEI = RegistrySupport.register(BuiltInRegistries.BLOCK, "dark_prismarine_chiwei", () -> DecorativeBlock.with(BaseBlockProperty.stone())
            .shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, -16, 16, 30, 15))).directional().noOcclusion().build());

    // CEILING
    public static final Registered<Block> QING_GOLDEN_DRAGON_CEILING = RegistrySupport.register(BuiltInRegistries.BLOCK, "qing_golden_dragon_ceiling",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(BlockShapes.S16_H8).build());

    // RAILING
    public static final Registered<Block> WHITE_MARBLE_RAILING = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_marble_railing", () -> new RailingBlock(BaseBlockProperty.marble(), RailingBlock.MARBLE_SHAPES));
    public static final Registered<Block> WHITE_MARBLE_RAILING_SLANT = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_marble_railing_slant", () -> new RailingSlant(BaseBlockProperty.marble(), 4));
    public static final Registered<Block> CARVED_WOODEN_RAILING = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_wooden_railing", () -> new RailingBlock(BaseBlockProperty.wood(), RailingBlock.WOODEN_SHAPES));
    public static final Registered<Block> RED_WOODEN_RAILING = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_wooden_railing", () -> new CentralAxialBlock(BaseBlockProperty.wood(), 2, 15));
    public static final Registered<Block> RED_WOODEN_RAILING_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_wooden_railing_edge", () -> new CentralAxialBlock(BaseBlockProperty.wood(), 2, 15));
    public static final Registered<Block> WOODEN_RAILING = RegistrySupport.register(BuiltInRegistries.BLOCK, "wooden_railing", () -> new CentralAxialBlock(BaseBlockProperty.wood(), 2, 15));
    public static final Registered<Block> WOODEN_RAILING_VARIANT = RegistrySupport.register(BuiltInRegistries.BLOCK, "wooden_railing_variant", () -> new CentralAxialBlock(BaseBlockProperty.wood(), 2, 15));

    // GUARDIAN LION
    public static final Registered<Block> SMALL_WOODEN_GUARDIAN_LION = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_wooden_guardian_lion",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(BlockShapes.BACKWARD_3B_L).directional().noOcclusion().noFenceConnect().build());
    public static final Registered<Block> SMALL_STONE_GUARDIAN_LION = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_stone_guardian_lion",
            () -> DecorativeBlock.with(BaseBlockProperty.stone()).shaped(BlockShapes.BACKWARD_3B_L).directional().noOcclusion().noFenceConnect().build());
    public static final Registered<Block> SMALL_JADE_GUARDIAN_LION = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_jade_guardian_lion",
            () -> DecorativeBlock.with(BaseBlockProperty.jade()).shaped(BlockShapes.BACKWARD_3B_L).directional().noOcclusion().noFenceConnect().build());
    public static final Registered<Block> SMALL_YELLOW_GLAZED_GUARDIAN_LION = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_yellow_glazed_guardian_lion",
            () -> DecorativeBlock.with(BaseBlockProperty.glazed()).shaped(BlockShapes.BACKWARD_3B_L).directional().noOcclusion().noFenceConnect().build());
    public static final Registered<Block> SMALL_GREEN_GLAZED_GUARDIAN_LION = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_green_glazed_guardian_lion",
            () -> DecorativeBlock.with(BaseBlockProperty.glazed()).shaped(BlockShapes.BACKWARD_3B_L).directional().noOcclusion().noFenceConnect().build());
    public static final Registered<Block> XUMI_STONE_MONOLITH = RegistrySupport.register(BuiltInRegistries.BLOCK, "xumi_stone_monolith",
            () -> DecorativeBlock.with(BaseBlockProperty.stone()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(-8, 0, -1, 24, 32, 17))).directional().noOcclusion().noFenceConnect().build());

    // MISC DECORATIONS
    public static final Registered<Block> CABBAGE_BASKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "cabbage_basket", () -> new StackableHalfBlock(BaseBlockProperty.crop()));
    public static final Registered<Block> CELERY_BASKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "celery_basket", () -> new StackableHalfBlock(BaseBlockProperty.crop()));
    public static final Registered<Block> ORANGE_BASKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "orange_basket", () -> new StackableHalfBlock(BaseBlockProperty.crop()));
    public static final Registered<Block> APPLE_BASKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "apple_basket", () -> new StackableHalfBlock(BaseBlockProperty.crop()));
    public static final Registered<Block> EGGPLANT_BASKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "eggplant_basket", () -> new StackableHalfBlock(BaseBlockProperty.crop()));
    public static final Registered<Block> PEAR_BASKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "pear_basket", () -> new StackableHalfBlock(BaseBlockProperty.crop()));
    public static final Registered<Block> BOOKSHELF = RegistrySupport.register(BuiltInRegistries.BLOCK, "bookshelf", () -> new BaseHorizontalDirectionalBlock(BaseBlockProperty.wood()));
    public static final Registered<Block> BOOKSHELF_VARIANT = RegistrySupport.register(BuiltInRegistries.BLOCK, "bookshelf_variant", () -> new BaseHorizontalDirectionalBlock(BaseBlockProperty.wood()));

    // STUDY
    public static final Registered<Block> ABACUS = RegistrySupport.register(BuiltInRegistries.BLOCK, "abacus",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.eightRotations(new RawVoxelShape(-1, 0, 3.5, 17, 1.5, 12.5))).directional().diagonallyPlaceable().noOcclusion().noCollision().build());
    public static final Registered<Block> BRUSH_TOOLS = RegistrySupport.register(BuiltInRegistries.BLOCK, "brush_tools",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.eightRotations(new RawVoxelShape(0.5, 0, 4, 15.5, 13, 10))).directional().diagonallyPlaceable().noCollision().build());
    public static final Registered<Block> BRUSH_AND_INKSTONE = RegistrySupport.register(BuiltInRegistries.BLOCK, "brush_and_inkstone",
            () -> DecorativeBlock.with(BaseBlockProperty.paper()).shaped(BlockShapes.S16_H4).directional().noCollision().noOcclusion().build());
    public static final Registered<Block> RULER = RegistrySupport.register(BuiltInRegistries.BLOCK, "ruler",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(BlockShapes.S16_H1).directional().diagonallyPlaceable().noOcclusion().noCollision().build());
    public static final Registered<Block> PAINTING_SCROLL = RegistrySupport.register(BuiltInRegistries.BLOCK, "painting_scroll",
            () -> DecorativeBlock.with(BaseBlockProperty.paper()).shaped(BlockShapes.S16_H4).directional().diagonallyPlaceable().noOcclusion().noCollision().build());
    public static final Registered<Block> BOOK_STACK = RegistrySupport.register(BuiltInRegistries.BLOCK, "book_stack",
            () -> DecorativeBlock.with(BaseBlockProperty.paper()).shaped(BlockShapes.S16_H4).directional().noOcclusion().build());
    public static final Registered<Block> PAPER = RegistrySupport.register(BuiltInRegistries.BLOCK, "paper",
            () -> DecorativeBlock.with(BaseBlockProperty.paper()).shaped(BlockShapes.S16_H1).directional().diagonallyPlaceable().noOcclusion().noCollision().build());
    public static final Registered<Block> BLUE_BOOK = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_book",
            () -> DecorativeBlock.with(BaseBlockProperty.paper()).shaped(BlockShapes.S16_H2).directional().noOcclusion().noCollision().build());
    public static final Registered<Block> BAMBOO_SLIPS = RegistrySupport.register(BuiltInRegistries.BLOCK, "bamboo_slips",
            () -> DecorativeBlock.with(BaseBlockProperty.silk()).shaped(ShapeFunction.eightRotations(new RawVoxelShape(7, 0, 2, 14, 6, 14))).directional().diagonallyPlaceable().noCollision().noOcclusion().build());

    // ROOM DECO
    public static final Registered<Block> BACK_CUSHION = RegistrySupport.register(BuiltInRegistries.BLOCK, "back_cushion",
            () -> DecorativeBlock.with(BaseBlockProperty.silk()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(2, 0, 7, 14, 13, 16))).directional().noCollision().noOcclusion().noFenceConnect().build());
    public static final Registered<Block> CHESSBOARD = RegistrySupport.register(BuiltInRegistries.BLOCK, "chessboard",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.diagonalSquare(32, 1)).directional().diagonallyPlaceable().noCollision().noOcclusion().build());
    public static final Registered<Block> BLUE_AND_WHITE_PORCELAIN_VASE = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_white_porcelain_vase",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.or(ShapeFunction.diagonalSquare(8, 7), ShapeFunction.diagonalSquare(5, 14))).diagonallyPlaceable().build());
    public static final Registered<Block> LARGE_BLUE_AND_WHITE_PORCELAIN_VASE = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_blue_and_white_porcelain_vase",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.centeredSquare(12, 28)).directional().build());
    public static final Registered<Block> SHORT_BLUE_AND_WHITE_PORCELAIN_POT = RegistrySupport.register(BuiltInRegistries.BLOCK, "short_blue_and_white_porcelain_pot",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.centeredSquare(10, 10)).build());
    public static final Registered<Block> TALL_BLUE_AND_WHITE_PORCELAIN_POT = RegistrySupport.register(BuiltInRegistries.BLOCK, "tall_blue_and_white_porcelain_pot",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.diagonalSquare(6, 13)).directional().diagonallyPlaceable().build());
    public static final Registered<Block> BLUE_AND_WHITE_PORCELAIN_BOWL = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_white_porcelain_bowl",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.diagonalSquare(10, 6)).diagonallyPlaceable().build());
    public static final Registered<Block> BRONZE_MIRROR = RegistrySupport.register(BuiltInRegistries.BLOCK, "bronze_mirror",
            () -> DecorativeBlock.with(BaseBlockProperty.bronze()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 11, 16, 18, 13))).directional().build());
    public static final Registered<Block> MEMORIAL_TABLET = RegistrySupport.register(BuiltInRegistries.BLOCK, "memorial_tablet",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.eightRotations(new RawVoxelShape(1, 0, 11, 15, 16, 14), 180)).directional().diagonallyPlaceable().noCollision().noFenceConnect().build());
    public static final Registered<Block> BRONZE_CENSER = RegistrySupport.register(BuiltInRegistries.BLOCK, "bronze_censer",
            () -> new Censer(DecorativeBlock.with(BaseBlockProperty.bronze()).shaped(ShapeFunction.diagonalSquare(10, 8)).directional().diagonallyPlaceable().noOcclusion().luminous(), new Vec3(0.5, 0.7, 0.5)));
    public static final Registered<Block> ROYAL_CENSER = RegistrySupport.register(BuiltInRegistries.BLOCK, "royal_censer",
            () -> new Censer(DecorativeBlock.with(BaseBlockProperty.bronze()).shaped(ShapeFunction.centeredSquare(10, 15)).directional().luminous(), new Vec3(0.5, 0.5, 0.5)));
    public static final Registered<Block> PORCELAIN_TEAPOT = RegistrySupport.register(BuiltInRegistries.BLOCK, "porcelain_teapot",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.centeredSquare(10, 6)).directional().noCollision().build());
    public static final Registered<Block> BOOTS = RegistrySupport.register(BuiltInRegistries.BLOCK, "boots",
            () -> DecorativeBlock.with(BaseBlockProperty.silk()).shaped(ShapeFunction.centeredSquare(14, 8)).directional().noCollision().build());
    public static final Registered<Block> JADE_PENDANT = RegistrySupport.register(BuiltInRegistries.BLOCK, "jade_pendant",
            () -> DecorativeBlock.with(BaseBlockProperty.jade()).shaped(ShapeFunction.diagonalSquare(3, 16)).directional().diagonallyPlaceable().noCollision().build());
    public static final Registered<Block> IMPERIAL_JADE_SEAL = RegistrySupport.register(BuiltInRegistries.BLOCK, "imperial_jade_seal",
            () -> DecorativeBlock.with(BaseBlockProperty.jade()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(5, 0, 4, 10, 14, 10))).directional().build());
    public static final Registered<Block> LONG_PILLOW = RegistrySupport.register(BuiltInRegistries.BLOCK, "long_pillow",
            () -> DecorativeBlock.with(BaseBlockProperty.silk()).shaped(ShapeFunction.eightRotations(new RawVoxelShape(-4, 0, 4, 20, 8, 12))).directional().diagonallyPlaceable().noOcclusion().build());
    public static final Registered<Block> WIND_CHIME = RegistrySupport.register(BuiltInRegistries.BLOCK, "wind_chime", WindChime::new);

    // MISC OBJECTS
    public static final Registered<Block> RED_SILK_FABRIC_ROLL = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_silk_fabric_roll",
            () -> DecorativeBlock.with(BaseBlockProperty.silk()).shaped(ShapeFunction.eightRotations(new RawVoxelShape(-7, 0, 4, 23, 4, 12))).directional().diagonallyPlaceable().noCollision().noOcclusion().build());
    public static final Registered<Block> GREEN_SILK_FABRIC_ROLL = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_silk_fabric_roll",
            () -> DecorativeBlock.with(BaseBlockProperty.silk()).shaped(ShapeFunction.eightRotations(new RawVoxelShape(-7, 0, 4, 23, 4, 12))).directional().diagonallyPlaceable().noCollision().noOcclusion().build());
    public static final Registered<Block> PURPLE_SILK_FABRIC_ROLL = RegistrySupport.register(BuiltInRegistries.BLOCK, "purple_silk_fabric_roll",
            () -> DecorativeBlock.with(BaseBlockProperty.silk()).shaped(ShapeFunction.eightRotations(new RawVoxelShape(-7, 0, 4, 23, 4, 12))).directional().diagonallyPlaceable().noCollision().noOcclusion().build());
    public static final Registered<Block> CLAY_DOLL_MALE = RegistrySupport.register(BuiltInRegistries.BLOCK, "clay_doll_male",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.diagonalSquare(8, 16)).directional().diagonallyPlaceable().build());
    public static final Registered<Block> CLAY_DOLL_FEMALE = RegistrySupport.register(BuiltInRegistries.BLOCK, "clay_doll_female",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.diagonalSquare(8, 16)).directional().diagonallyPlaceable().build());
    public static final Registered<Block> BOTTLE_GOURD = RegistrySupport.register(BuiltInRegistries.BLOCK, "bottle_gourd",
            () -> new BottleGourd(DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.diagonalSquare(7, 12)).directional().diagonallyPlaceable()));

    // FLOWER POTS
    public static final Registered<Block> BLUE_AND_WHITE_PORCELAIN_FLOWERPOT = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_and_white_porcelain_flowerpot",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.diagonalSquare(10, 17)).diagonallyPlaceable().build());
    public static final Registered<Block> TERRACOTTA_FLOWERPOT = RegistrySupport.register(BuiltInRegistries.BLOCK, "terracotta_flowerpot",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.diagonalSquare(12, 17)).diagonallyPlaceable().noOcclusion().build());
    public static final Registered<Block> BLACK_IRON_FLOWERPOT = RegistrySupport.register(BuiltInRegistries.BLOCK, "black_iron_flowerpot",
            () -> DecorativeBlock.with(BaseBlockProperty.iron()).shaped(ShapeFunction.centeredSquare(8, 8)).directional().build());
    public static final Registered<Block> BLUE_PORCELAIN_FLOWERPOT = RegistrySupport.register(BuiltInRegistries.BLOCK, "blue_porcelain_flowerpot",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.centeredSquare(12, 17)).directional().build());

    // COURTYARD
    public static final Registered<Block> SACK = RegistrySupport.register(BuiltInRegistries.BLOCK, "sack",
            () -> ContainerDecorativeBlock.with(BaseBlockProperty.silk()).content(ContainerType.COMMON_SMALL).shaped(ShapeFunction.centeredSquare(6, 6)).directional().noCollision().build());
    public static final Registered<Block> BAMBOO_TEA_BASKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "bamboo_tea_basket",
            () -> ContainerDecorativeBlock.with(BaseBlockProperty.bamboo_wood()).content(ContainerType.FOOD_REGULAR).shaped(ShapeFunction.eightRotations(new RawVoxelShape(1, 0, 2, 15, 24, 16))).directional().diagonallyPlaceable().noOcclusion().build());
    public static final Registered<Block> EMPTY_BAMBOO_TEA_BASKET = RegistrySupport.register(BuiltInRegistries.BLOCK, "empty_bamboo_tea_basket",
            () -> ContainerDecorativeBlock.with(BaseBlockProperty.bamboo_wood()).content(ContainerType.FOOD_REGULAR).shaped(ShapeFunction.eightRotations(new RawVoxelShape(1, 0, 2, 15, 24, 16))).directional().diagonallyPlaceable().noOcclusion().build());
    public static final Registered<Block> STRAW_HAT = RegistrySupport.register(BuiltInRegistries.BLOCK, "straw_hat",
            () -> DecorativeBlock.with(BaseBlockProperty.flax()).shaped(ShapeFunction.diagonalSquare(14, 5)).diagonallyPlaceable().noCollision().noOcclusion().build());
    public static final Registered<Block> KNIFE = RegistrySupport.register(BuiltInRegistries.BLOCK, "knife",
            () -> DecorativeBlock.with(BaseBlockProperty.iron()).shaped(ShapeFunction.eightRotations(new RawVoxelShape(6.5, 0, -2.5, 9.5, 1, 18.5))).directional().diagonallyPlaceable().noCollision().noOcclusion().build());
    public static final Registered<Block> SUNDIAL = RegistrySupport.register(BuiltInRegistries.BLOCK, "sundial",
            () -> DecorativeBlock.with(BaseBlockProperty.stone()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(-3, 0, 4.5, 19, 20, 16))).directional().build());
    public static final Registered<Block> BROOM = RegistrySupport.register(BuiltInRegistries.BLOCK, "broom",
            () -> DecorativeBlock.with(BaseBlockProperty.stone()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(5, 0, 5, 11, 24, 16.5))).directional().build());
    public static final Registered<Block> STONE_PEDESTAL = RegistrySupport.register(BuiltInRegistries.BLOCK, "stone_pedestal",
            () -> DecorativeBlock.with(BaseBlockProperty.stone()).shaped(ShapeFunction.diagonalSquare(12, 8)).diagonallyPlaceable().noOcclusion().build());
    public static final Registered<Block> TERRACOTTA_POT = RegistrySupport.register(BuiltInRegistries.BLOCK, "terracotta_pot",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.centeredSquare(10, 13)).directional().build());
    public static final Registered<Block> CHINESE_HERBS_BAG = RegistrySupport.register(BuiltInRegistries.BLOCK, "chinese_herbs_bag",
            () -> DecorativeBlock.with(BaseBlockProperty.silk()).shaped(BlockShapes.S16_H8).directional().build());
    public static final Registered<Block> FRUIT_BOX = RegistrySupport.register(BuiltInRegistries.BLOCK, "fruit_box",
            () -> ContainerDecorativeBlock.with(BaseBlockProperty.wood()).content(ContainerType.FOOD_REGULAR).shaped(ShapeFunction.eightRotations(new RawVoxelShape(0, 0, 3, 16, 8, 13))).directional().diagonallyPlaceable().build());
    public static final Registered<Block> WOODEN_CRATE = RegistrySupport.register(BuiltInRegistries.BLOCK, "wooden_crate",
            () -> ContainerDecorativeBlock.with(BaseBlockProperty.wood()).content(ContainerType.COMMON_REGULAR).shaped(BlockShapes.S16_H16).build());
    public static final Registered<Block> GUNNY_SACK = RegistrySupport.register(BuiltInRegistries.BLOCK, "gunny_sack",
            () -> ContainerDecorativeBlock.with(BaseBlockProperty.flax()).content(ContainerType.COMMON_REGULAR).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(3, 0, 2, 15, 13, 14))).directional().build());
    public static final Registered<Block> BRONZE_DING = RegistrySupport.register(BuiltInRegistries.BLOCK, "bronze_ding",
            () -> DecorativeBlock.with(BaseBlockProperty.bronze()).shaped(
                            ShapeFunction.or(ShapeFunction.exclude(ShapeFunction.cardinalRotations(new RawVoxelShape(-7, -3, -7, 23, 16, 23)), ShapeFunction.cardinalRotations(new RawVoxelShape(-4, 1, -4, 20, 16, 20))),
                                    ShapeFunction.cardinalRotations(new RawVoxelShape(-5, -16, -5, 1, -3, 1)), ShapeFunction.cardinalRotations(new RawVoxelShape(15, -16, -5, 21, -3, 1)),
                                    ShapeFunction.cardinalRotations(new RawVoxelShape(-5, -16, 15, 1, -3, 21)), ShapeFunction.cardinalRotations(new RawVoxelShape(15, -16, 15, 21, -3, 21)),
                                    ShapeFunction.cardinalRotations(new RawVoxelShape(-7, 16, 3, -4, 24, 13)), ShapeFunction.cardinalRotations(new RawVoxelShape(20, 16, 3, 23, 24, 13))))
                    .placeOffset(Direction.UP).directional().noOcclusion().build());
    public static final Registered<Block> CARRIAGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "carriage",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(
                    ShapeFunction.or(
                            ShapeFunction.cardinalRotations(new RawVoxelShape(-7, 4, 20, 23, 7.5, 16)), ShapeFunction.cardinalRotations(new RawVoxelShape(-7, 5.5, 16, 23, 9, 12)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(-7, 7, 12, 23, 10.5, 8)), ShapeFunction.cardinalRotations(new RawVoxelShape(-7, 8.5, 8, 23, 12, 4)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(-7, 10, 4, 23, 13.5, 0)), ShapeFunction.cardinalRotations(new RawVoxelShape(-7, 11.5, 0, 23, 15, -4)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(-7, 13, -4, 23, 16.5, -8)), ShapeFunction.cardinalRotations(new RawVoxelShape(-7, 14.5, -8, 23, 18, -12)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(-5, 14.5, -14, 21, 32, -6)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(19, 4, 20, 21, 21.5, 16)), ShapeFunction.cardinalRotations(new RawVoxelShape(19, 5.5, 16, 21, 23, 12)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(19, 7, 12, 21, 24.5, 8)), ShapeFunction.cardinalRotations(new RawVoxelShape(19, 8.5, 8, 21, 26, 4)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(19, 10, 4, 21, 27.5, 0)), ShapeFunction.cardinalRotations(new RawVoxelShape(19, 11.5, 0, 21, 29, -4)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(19, 13, -4, 21, 30.5, -8)), ShapeFunction.cardinalRotations(new RawVoxelShape(19, 14.5, -8, 21, 32, -12)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(-5, 4, 20, -3, 21.5, 16)), ShapeFunction.cardinalRotations(new RawVoxelShape(-5, 5.5, 16, -3, 23, 12)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(-5, 7, 12, -3, 24.5, 8)), ShapeFunction.cardinalRotations(new RawVoxelShape(-5, 8.5, 8, -3, 26, 4)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(-5, 10, 4, -3, 27.5, 0)), ShapeFunction.cardinalRotations(new RawVoxelShape(-5, 11.5, 0, -3, 29, -4)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(-5, 13, -4, -3, 30.5, -8)), ShapeFunction.cardinalRotations(new RawVoxelShape(-5, 14.5, -8, -3, 32, -12)),
                            ShapeFunction.cardinalRotations(new RawVoxelShape(-9, 0, -9, -6, 19.5, 12)), ShapeFunction.cardinalRotations(new RawVoxelShape(22, 0, -9, 25, 19.5, 12)))
            ).directional().noOcclusion().build());
    public static final Registered<Block> WOODEN_POLES = RegistrySupport.register(BuiltInRegistries.BLOCK, "wooden_poles",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 0, 16, 32, 16)), ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 16, 16, 0, 32)))).directional().noOcclusion().build());
    public static final Registered<Block> TEAHOUSE_FLAG = RegistrySupport.register(BuiltInRegistries.BLOCK, "teahouse_flag",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(7, -16, 7, 9, 32, 9)), ShapeFunction.cardinalRotations(new RawVoxelShape(-1.5, 23.5, 6, 17.5, 25, 8)))).placeOffset(Direction.UP).directional().noOcclusion().build());
    public static final Registered<Block> KNIFE_REST = RegistrySupport.register(BuiltInRegistries.BLOCK, "knife_rest",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(-16, 0, 0, 32, 16, 16))).directional().noOcclusion().build());

    // WALL HANGING
    public static final Registered<Block> LONG_HANGING_PAINTING = RegistrySupport.register(BuiltInRegistries.BLOCK, "long_hanging_painting",
            () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 15, 16, 28, 16))));
    public static final Registered<Block> WHITE_LANDSCAPE_PAINTING = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_landscape_painting",
            () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(-3, -8, 15, 19, 32, 16))));
    public static final Registered<Block> HORIZONTAL_OLD_LANDSCAPE_PAINTING = RegistrySupport.register(BuiltInRegistries.BLOCK, "horizontal_old_landscape_painting",
            () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(-12, 0, 15, 28, 16, 16))));
    public static final Registered<Block> HORIZONTAL_CALLIGRAPHY = RegistrySupport.register(BuiltInRegistries.BLOCK, "horizontal_calligraphy",
            () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(-9, 0, 15, 25, 14, 16))));
    public static final Registered<Block> HORIZONTAL_LANDSCAPE_PAINTING = RegistrySupport.register(BuiltInRegistries.BLOCK, "horizontal_landscape_painting",
            () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(-16, 0, 14, 32, 32, 16))));
    public static final Registered<Block> LONG_YELLOW_HANGING_PAINTING = RegistrySupport.register(BuiltInRegistries.BLOCK, "long_yellow_hanging_painting",
            () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 14, 16, 32, 16))));
    public static final Registered<Block> DAMAGED_LANDSCAPE_PAINTING = RegistrySupport.register(BuiltInRegistries.BLOCK, "damaged_landscape_painting",
            () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(-16, 0, 15, 32, 32, 16))));
    public static final Registered<Block> PORTRAIT = RegistrySupport.register(BuiltInRegistries.BLOCK, "portrait",
            () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 15, 16, 32, 16))));
    public static final Registered<Block> HANGING_PAINTING_FAN = RegistrySupport.register(BuiltInRegistries.BLOCK, "hanging_painting_fan",
            () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(-3, 6, 15, 19, 17, 16))));
    public static final Registered<Block> SINCERE_CALLIGRAPHY = RegistrySupport.register(BuiltInRegistries.BLOCK, "sincere_calligraphy",
            () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 14, 16, 32, 16))));

    // FOOD
    public static final Registered<Block> FOOD_HAMPER = RegistrySupport.register(BuiltInRegistries.BLOCK, "food_hamper",
            () -> ContainerDecorativeBlock.with(BaseBlockProperty.wood()).content(ContainerType.FOOD_LARGE).shaped(ShapeFunction.diagonalSquare(7, 15)).directional().diagonallyPlaceable().build());
    public static final Registered<Block> PLATED_MOONCAKES = RegistrySupport.register(BuiltInRegistries.BLOCK, "plated_mooncakes",
            () -> ConsumableDecorativeBlock.with(BaseBlockProperty.porcelain()).bites(4).platedWith(() -> ItemRegistry.BLUE_AND_WHITE_PORCELAIN_PLATE.get()).food(ModFoods.MOONCAKE).shaped(BlockShapes.S16_H1).directional().build());
    public static final Registered<Block> PLATED_MUNG_BEAN_CAKES = RegistrySupport.register(BuiltInRegistries.BLOCK, "plated_mung_bean_cakes",
            () -> ConsumableDecorativeBlock.with(BaseBlockProperty.glazed()).bites(7).platedWith(() -> ItemRegistry.BLACK_PORCELAIN_PLATE.get()).food(ModFoods.MUNG_BEAN_CAKE)
                    .shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 2, 16, 1, 14))).directional().noOcclusion().build());
    public static final Registered<Block> PLATED_HAM = RegistrySupport.register(BuiltInRegistries.BLOCK, "plated_ham",
            () -> ConsumableDecorativeBlock.with(BaseBlockProperty.wood()).bites(4).platedWith(() -> ItemRegistry.POLISHED_OAK_PLANK.get()).food(ModFoods.COOKED_MEAT).shaped(BlockShapes.S16_H1).directional().noOcclusion().build());
    public static final Registered<Block> PLATED_FISH = RegistrySupport.register(BuiltInRegistries.BLOCK, "plated_fish",
            () -> ConsumableDecorativeBlock.with(BaseBlockProperty.wood()).bites(3).platedWith(() -> ItemRegistry.POLISHED_OAK_PLANK.get()).food(ModFoods.FISH).shaped(BlockShapes.S16_H1).directional().noOcclusion().build());
    public static final Registered<Block> SCATTERED_CARROTS = RegistrySupport.register(BuiltInRegistries.BLOCK, "scattered_carrots",
            () -> ConsumableDecorativeBlock.with(BaseBlockProperty.crop()).bites(2).platedWith(() -> ItemRegistry.POLISHED_OAK_PLANK.get()).food(Foods.CARROT)
                    .whenFinished((pState, pLevel, pPos, pPlayer) -> {
                        pLevel.setBlock(pPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                        pLevel.gameEvent(pPlayer, GameEvent.BLOCK_DESTROY, pPos);
                    })
                    .shaped(BlockShapes.S16_H4).directional().noOcclusion().build());
    public static final Registered<Block> WINE_POT = RegistrySupport.register(BuiltInRegistries.BLOCK, "wine_pot",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.centeredSquare(6, 17)).directional().build());
    public static final Registered<Block> XIAOLONGBAO = RegistrySupport.register(BuiltInRegistries.BLOCK, "xiaolongbao",
            () -> ConsumableDecorativeBlock.with(BaseBlockProperty.bamboo()).bites(8).platedWith(() -> ItemRegistry.BAMBOO_MAT_SLAB.get()).food(ModFoods.BAOZI)

                    .shaped(ShapeFunction.of(state -> state.getValue(ModBlockStateProperties.BITES) <= 4 ? Block.box(0, 0, 0, 16, 8, 16) : BlockShapes.S16_H16.apply(state))).noOcclusion().directional().build());

    // ICE
    public static final Registered<Block> ICICLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "icicle", () -> new Icicle(3));
    public static final Registered<Block> LARGE_ICICLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_icicle", () -> new Icicle(2, ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 15, 16, 32, 16))));

    // CELEBRATION
    public static final Registered<Block> COUPLET = RegistrySupport.register(BuiltInRegistries.BLOCK, "couplet", () -> new OrientableWallSideBlock(BaseBlockProperty.paper(), ShapeFunction.sideOrientedShape(new RawVoxelShape(2, 0, 15, 8, 32, 16))));
    public static final Registered<Block> COUPLET_TOP = RegistrySupport.register(BuiltInRegistries.BLOCK, "couplet_top", () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(6, 2, 15, 26, 8, 16))));
    public static final Registered<Block> FU_MARK = RegistrySupport.register(BuiltInRegistries.BLOCK, "fu_mark", () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(9, 7, 15, 23, 21, 16))));

    // CABINET
    public static final Registered<Block> OAK_CABINET = RegistrySupport.register(BuiltInRegistries.BLOCK, "oak_cabinet",
            () -> ContainerDecorativeBlock.with(BaseBlockProperty.wood()).content(ContainerType.COMMON_REGULAR).shaped(
                            ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(-1.5, 0, 2, 17.5, 14, 14)), ShapeFunction.cardinalRotations(new RawVoxelShape(-2.5, 14, 1, 18.5, 16, 15))))
                    .directional().noFenceConnect().build());
    public static final Registered<Block> WARPED_CABINET = RegistrySupport.register(BuiltInRegistries.BLOCK, "warped_cabinet",
            () -> ContainerDecorativeBlock.with(BaseBlockProperty.wood()).content(ContainerType.COMMON_REGULAR).shaped(
                            ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(-4.5, 0, 3, 20.5, 14, 13)), ShapeFunction.cardinalRotations(new RawVoxelShape(-8, 14, 1, 24, 16, 15))))
                    .directional().noFenceConnect().build());
    public static final Registered<Block> EBONY_CABINET = RegistrySupport.register(BuiltInRegistries.BLOCK, "ebony_cabinet",
            () -> ContainerDecorativeBlock.with(BaseBlockProperty.wood()).content(ContainerType.COMMON_LARGE).shaped(
                            ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(-6, 0, 0, 22, 30, 16)), ShapeFunction.cardinalRotations(new RawVoxelShape(-7, 30, -1, 23, 32, 17))))
                    .directional().noOcclusion().noFenceConnect().build());

    // TABLE
    public static final Registered<Block> LARGE_TEA_TABLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_tea_table",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(-12, 0, -3, 28, 8, 19))).directional().noOcclusion().build());
    public static final Registered<Block> CHESS_TABLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "chess_table",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.centeredSquare(32, 4)).directional().diagonallyPlaceable().build());
    public static final Registered<Block> HIGH_TABLE_WITH_WHITE_TOP = RegistrySupport.register(BuiltInRegistries.BLOCK, "high_table_with_white_top",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.centeredSquare(12, 32)).directional().build());
    public static final Registered<Block> CENSER_TABLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "censer_table",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.or(
                            ShapeFunction.diagonal(new RawVoxelShape(4, 0, 4, 12, 2, 12)), ShapeFunction.diagonal(new RawVoxelShape(2, 2, 2, 14, 28, 14)), ShapeFunction.diagonal(new RawVoxelShape(3, 28, 3, 13, 32, 13))))
                    .directional().diagonallyPlaceable().build());
    public static final Registered<Block> PORCELAIN_INLAID_TABLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "porcelain_inlaid_table",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(BlockShapes.S16_H16).directional().noOcclusion().noFenceConnect().build());
    public static final Registered<Block> SMALL_TABLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_table",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.diagonalSquare(11, 16)).directional().diagonallyPlaceable().build());
    public static final Registered<Block> SMALL_EBONY_TABLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_ebony_table",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.centeredSquare(13, 16)).directional().build());
    public static final Registered<Block> LARGE_TABLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_table",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.centeredSquare(48, 16)).directional().noOcclusion().build());
    public static final Registered<Block> LONG_TABLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "long_table",
            () -> new LongTableBlock(BaseBlockProperty.wood()));

    // CHAIR
    public static final Registered<Block> EBONY_CHAIR = RegistrySupport.register(BuiltInRegistries.BLOCK, "ebony_chair",
            () -> SeatDecorativeBlock.with(BaseBlockProperty.wood()).seatOffset(new Vec3(0.0f, -0.1f, 0.0f)).shaped(ShapeFunction.diagonalSquare(12, 9)).directional().noOcclusion().diagonallyPlaceable().build());
    public static final Registered<Block> CHAIR_WITH_YELLOW_CUSHION = RegistrySupport.register(BuiltInRegistries.BLOCK, "chair_with_yellow_cushion",
            () -> SeatDecorativeBlock.with(BaseBlockProperty.wood()).seatOffset(new Vec3(0.0f, -0.1f, 0.0f)).shaped(ShapeFunction.centeredSquare(13, 8)).directional().build());
    public static final Registered<Block> PAINTED_CHAIR = RegistrySupport.register(BuiltInRegistries.BLOCK, "painted_chair",
            () -> SeatDecorativeBlock.with(BaseBlockProperty.wood()).seatOffset(new Vec3(0.0f, -0.1f, 0.0f)).shaped(ShapeFunction.centeredSquare(18, 10)).directional().build());
    public static final Registered<Block> WOODEN_STOOL = RegistrySupport.register(BuiltInRegistries.BLOCK, "wooden_stool",
            () -> SeatDecorativeBlock.with(BaseBlockProperty.wood()).seatOffset(new Vec3(0.0f, -0.1f, 0.0f)).shaped(ShapeFunction.centeredSquare(16, 12)).directional().noOcclusion().build());
    public static final Registered<Block> PORCELAIN_INLAID_GRAND_CHAIR = RegistrySupport.register(BuiltInRegistries.BLOCK, "porcelain_inlaid_grand_chair",
            () -> SeatDecorativeBlock.with(BaseBlockProperty.wood()).seatOffset(new Vec3(0.0f, -0.1f, 0.0f)).shaped(ShapeFunction.centeredSquare(16, 12)).directional().noOcclusion().build());
    public static final Registered<Block> YELLOW_CUSHION = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_cushion",
            () -> SeatDecorativeBlock.with(BaseBlockProperty.silk()).seatOffset(new Vec3(0.0f, -0.5f, 0.0f)).shaped(ShapeFunction.eightRotations(new RawVoxelShape(2, 0, 1.5, 14, 4, 13.5))).directional().diagonallyPlaceable().noOcclusion().build());
    public static final Registered<Block> OAK_BED = RegistrySupport.register(BuiltInRegistries.BLOCK, "oak_bed",
            () -> SeatDecorativeBlock.with(BaseBlockProperty.wood()).seatOffset(new Vec3(0.0f, -0.1f, 0.0f)).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(-8, 0, 0, 24, 8, 16))).directional().noOcclusion().build());
    public static final Registered<Block> EBONY_BED = RegistrySupport.register(BuiltInRegistries.BLOCK, "ebony_bed",
            () -> SeatDecorativeBlock.with(BaseBlockProperty.wood()).seatOffset(new Vec3(0.0f, 0.1f, 0.0f)).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(-15, 0, -1, 31, 13, 17))).directional().noOcclusion().build());

    // SCREEN
    public static final Registered<Block> LARGE_LANDSCAPE_PAINTING_SCREEN = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_landscape_painting_screen",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(
                            ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(-16, -16, 6, 32, -9, 10)), ShapeFunction.cardinalRotations(new RawVoxelShape(-13, -16, 3, -9, -9, 13)), ShapeFunction.cardinalRotations(new RawVoxelShape(25, -16, 3, 29, -9, 13)),
                                    ShapeFunction.cardinalRotations(new RawVoxelShape(-12, -9, 7, 28, 13, 9)), ShapeFunction.cardinalRotations(new RawVoxelShape(-15, 13, 7, 31, 19, 9)), ShapeFunction.cardinalRotations(new RawVoxelShape(-10, 19, 7, 26, 26, 9))))
                    .placeOffset(Direction.UP).directional().build());
    public static final Registered<Block> PAINTED_SCREEN = RegistrySupport.register(BuiltInRegistries.BLOCK, "painted_screen",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(
                            ShapeFunction.or(ShapeFunction.cardinalRotations(new RawVoxelShape(-5.5, -16, 0, -2.5, -12, 16)), ShapeFunction.cardinalRotations(new RawVoxelShape(18.5, -16, 0, 21.5, -12, 16)),
                                    ShapeFunction.cardinalRotations(new RawVoxelShape(-6, -12, 7, 22, 5, 9)), ShapeFunction.cardinalRotations(new RawVoxelShape(-3, 5, 7, 19, 32, 9))))
                    .placeOffset(Direction.UP).directional().build());

    // DOOR
    public static final Registered<Block> CARVED_WOODEN_DOOR = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_wooden_door",
            () -> new OpeningBlock(DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 7, 16, 32, 9))).directional().noOcclusion()));
    public static final Registered<Block> SONG_WOODEN_DOOR = RegistrySupport.register(BuiltInRegistries.BLOCK, "song_wooden_door",
            () -> new OpeningBlock(DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 7, 16, 32, 9))).directional().noOcclusion()));

    // WINDOW
    public static final Registered<Block> SONG_WOODEN_WINDOW = RegistrySupport.register(BuiltInRegistries.BLOCK, "song_wooden_window",
            () -> new OpeningBlock(DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 7, 16, 32, 9))).directional().noOcclusion()));
    public static final Registered<Block> ROYAL_ROSEWOOD_WINDOW = RegistrySupport.register(BuiltInRegistries.BLOCK, "royal_rosewood_window",
            () -> new OpeningBlock(DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 7, 16, 16, 9))).directional().noOcclusion()));
    public static final Registered<Block> TALL_ROYAL_ROSEWOOD_WINDOW = RegistrySupport.register(BuiltInRegistries.BLOCK, "tall_royal_rosewood_window",
            () -> new OpeningBlock(DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 7, 16, 32, 9))).directional().noOcclusion()));
    public static final Registered<Block> GLAZED_TILE_GRID_WINDOW = RegistrySupport.register(BuiltInRegistries.BLOCK, "glazed_tile_grid_window",
            () -> new DecorativeBlock(DecorativeBlock.with(BaseBlockProperty.glazed()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(-16, -16, -2, 32, 32, 18))).directional().noOcclusion()));
    public static final Registered<Block> STONE_FLOWER_WINDOW = RegistrySupport.register(BuiltInRegistries.BLOCK, "stone_flower_window", () -> new BaseBlock(BaseBlockProperty.iron()));

    // DOOR DECO
    public static final Registered<Block> KNOCKER = RegistrySupport.register(BuiltInRegistries.BLOCK, "knocker",
            () -> new WallSideBlock(BaseBlockProperty.copper(), ShapeFunction.cardinalRotations(new RawVoxelShape(4, 4, 14, 12, 13, 16))));
    public static final Registered<Block> ROSEWOOD_PANEL = RegistrySupport.register(BuiltInRegistries.BLOCK, "rosewood_panel",
            () -> new SixSideBlock(BaseBlockProperty.wood(), 3));
    public static final Registered<Block> ROSEWOOD_DOOR_PANEL = RegistrySupport.register(BuiltInRegistries.BLOCK, "rosewood_door_panel",
            () -> new SixSideBlock(BaseBlockProperty.wood(), 3));
    public static final Registered<Block> LARGE_ROSEWOOD_PANEL = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_rosewood_panel",
            () -> new OrientableSixSideBlock(BaseBlockProperty.wood(), 3));
    public static final Registered<Block> LARGE_ROSEWOOD_PANEL_EDGE = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_rosewood_panel_edge",
            () -> new OrientableSixSideBlock(BaseBlockProperty.wood(), 3));
    public static final Registered<Block> CARVED_WOODEN_DOOR_PANEL = RegistrySupport.register(BuiltInRegistries.BLOCK, "carved_wooden_door_panel",
            () -> new OpeningBlock(DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 7, 16, 16, 9))).directional().noOcclusion()));
    public static final Registered<Block> PLAQUE = RegistrySupport.register(BuiltInRegistries.BLOCK, "plaque",
            () -> new DecorativeBlock(DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(-16, 0, 7, 32, 15, 15))).directional().noOcclusion()));
    public static final Registered<Block> PAPER_STRIP_SEAL = RegistrySupport.register(BuiltInRegistries.BLOCK, "paper_strip_seal",
            () -> new WallSideBlock(BaseBlockProperty.paper(), ShapeFunction.cardinalRotations(new RawVoxelShape(7.5, 1.5, 15, 24.5, 18.5, 16))));

    // WINDOW DECO
    public static final Registered<Block> LARGE_BLUE_CURTAIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_blue_curtain",
            () -> new WallSideBlock(BaseBlockProperty.silk(), ShapeFunction.cardinalRotations(new RawVoxelShape(-16, 0, 15, 32, 16, 16))));
    public static final Registered<Block> MEDIUM_BLUE_CURTAIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_blue_curtain",
            () -> new WallSideBlock(BaseBlockProperty.silk(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 15, 32, 16, 16))));
    public static final Registered<Block> SMALL_BLUE_CURTAIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_blue_curtain",
            () -> new WallSideBlock(BaseBlockProperty.silk(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, 0, 15, 16, 16, 16))));
    public static final Registered<Block> RED_CURTAIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_curtain",
            () -> new OrientableWallSideBlock(BaseBlockProperty.silk(), ShapeFunction.sideOrientedShape(new RawVoxelShape(0, -16, 14, 32, 16, 15))));
    public static final Registered<Block> RED_CURTAIN_CORNER = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_curtain_corner",
            () -> new OrientableWallSideBlock(BaseBlockProperty.silk(), ShapeFunction.sideOrientedShape(new RawVoxelShape(0, -16, 14, 32, 16, 15))));
    public static final Registered<Block> BAMBOO_CURTAIN = RegistrySupport.register(BuiltInRegistries.BLOCK, "bamboo_curtain",
            () -> new DecorativeBlock(DecorativeBlock.with(BaseBlockProperty.bamboo_wood()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(0, 2, 7, 16, 16, 9))).directional().noOcclusion()));

    // LOTUS
    public static final Registered<Block> SMALL_LOTUS_LEAF = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_lotus_leaf",
            () -> new AquaticPlantBlock(DecorativeBlock.with(BaseBlockProperty.lily()).shaped(BlockShapes.S16_H1).directional().diagonallyPlaceable().noCollision().noOcclusion()));
    public static final Registered<Block> SMALL_DARK_GREEN_LOTUS_LEAF = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_dark_green_lotus_leaf",
            () -> new AquaticPlantBlock(DecorativeBlock.with(BaseBlockProperty.lily()).shaped(BlockShapes.S16_H1).directional().diagonallyPlaceable().noCollision().noOcclusion()));
    public static final Registered<Block> MEDIUM_LOTUS_LEAF = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_lotus_leaf",
            () -> new AquaticPlantBlock(DecorativeBlock.with(BaseBlockProperty.lily()).shaped(ShapeFunction.centeredSquare(24, 1)).directional().diagonallyPlaceable().noCollision().noOcclusion()));
    public static final Registered<Block> LARGE_LOTUS_LEAF = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_lotus_leaf",
            () -> new AquaticPlantBlock(DecorativeBlock.with(BaseBlockProperty.lily()).shaped(ShapeFunction.centeredSquare(32, 1)).directional().diagonallyPlaceable().noCollision().noOcclusion()));
    public static final Registered<Block> TILTED_LOTUS_LEAF = RegistrySupport.register(BuiltInRegistries.BLOCK, "tilted_lotus_leaf",
            () -> new AquaticPlantBlock(DecorativeBlock.with(BaseBlockProperty.lily()).shaped(ShapeFunction.centeredSquare(32, 16)).directional().noCollision().noOcclusion()));
    public static final Registered<Block> SMALL_LOTUS_LEAF_CLUSTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_lotus_leaf_cluster",
            () -> new AquaticPlantBlock(DecorativeBlock.with(BaseBlockProperty.lily()).shaped(BlockShapes.S16_H1).directional().diagonallyPlaceable().noCollision().noOcclusion()));
    public static final Registered<Block> MEDIUM_LOTUS_LEAF_CLUSTER = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_lotus_leaf_cluster",
            () -> new AquaticPlantBlock(DecorativeBlock.with(BaseBlockProperty.lily()).shaped(ShapeFunction.centeredSquare(32, 1)).directional().diagonallyPlaceable().noCollision().noOcclusion()));
    public static final Registered<Block> LOTUS_BUD = RegistrySupport.register(BuiltInRegistries.BLOCK, "lotus_bud",
            () -> new AquaticPlantBlock(DecorativeBlock.with(BaseBlockProperty.lily()).shaped(ShapeFunction.centeredSquare(8, 30)).directional().noCollision().noOcclusion()));
    public static final Registered<Block> MEDIUM_LOTUS = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_lotus",
            () -> new AquaticPlantBlock(DecorativeBlock.with(BaseBlockProperty.lily()).shaped(ShapeFunction.centeredSquare(42, 30)).directional().noCollision().noOcclusion()));

    // IVY
    public static final Registered<Block> SMALL_RED_IVY = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_red_ivy",
            () -> new WallSideBlock(BaseBlockProperty.plant(), ShapeFunction.sideShape(1)));
    public static final Registered<Block> MEDIUM_RED_IVY = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_red_ivy",
            () -> new WallSideBlock(BaseBlockProperty.plant(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 15, 16, 16, 16))));
    public static final Registered<Block> LARGE_RED_IVY = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_red_ivy",
            () -> new WallSideBlock(BaseBlockProperty.plant(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 15, 16, 32, 16))));
    public static final Registered<Block> SMALL_YELLOW_IVY = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_yellow_ivy",
            () -> new WallSideBlock(BaseBlockProperty.plant(), ShapeFunction.sideShape(1)));
    public static final Registered<Block> MEDIUM_YELLOW_IVY = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_yellow_ivy",
            () -> new WallSideBlock(BaseBlockProperty.plant(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 15, 16, 16, 16))));
    public static final Registered<Block> LARGE_YELLOW_IVY = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_yellow_ivy",
            () -> new WallSideBlock(BaseBlockProperty.plant(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 15, 16, 32, 16))));
    public static final Registered<Block> SMALL_GREEN_IVY = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_green_ivy",
            () -> new WallSideBlock(BaseBlockProperty.plant(), ShapeFunction.sideShape(1)));
    public static final Registered<Block> MEDIUM_GREEN_IVY = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_green_ivy",
            () -> new WallSideBlock(BaseBlockProperty.plant(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 15, 16, 16, 16))));
    public static final Registered<Block> LARGE_GREEN_IVY = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_green_ivy",
            () -> new WallSideBlock(BaseBlockProperty.plant(), ShapeFunction.cardinalRotations(new RawVoxelShape(0, -16, 15, 16, 32, 16))));

    // LEAVES
    public static final Registered<Block> SMALL_LEAF_PILE = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_leaf_pile",
            () -> DecorativeBlock.with(BaseBlockProperty.plant()).shaped(BlockShapes.S16_H1).directional().noCollision().noOcclusion().build());
    public static final Registered<Block> MEDIUM_LEAF_PILE = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_leaf_pile",
            () -> DecorativeBlock.with(BaseBlockProperty.plant()).shaped(BlockShapes.S16_H1).directional().noCollision().noOcclusion().build());
    public static final Registered<Block> LARGE_LEAF_PILE = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_leaf_pile",
            () -> DecorativeBlock.with(BaseBlockProperty.plant()).shaped(BlockShapes.S16_H1).directional().noCollision().noOcclusion().build());

    // BONSAI
    public static final Registered<Block> SMALL_GREETING_PINE_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_greeting_pine_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(3, 0, 4, 13, 3, 12))).directional().build());
    public static final Registered<Block> MEDIUM_GREETING_PINE_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_greeting_pine_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.centeredSquare(10, 4)).directional().noOcclusion().build());
    public static final Registered<Block> LARGE_GREETING_PINE_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_greeting_pine_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(4, -16, 5, 12, 11, 13))).directional().placeOffset(Direction.UP).noOcclusion().build());
    public static final Registered<Block> SMALL_WHITE_PORCELAIN_VASE_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_white_porcelain_vase_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.diagonalSquare(6, 5)).directional().diagonallyPlaceable().build());
    public static final Registered<Block> MEDIUM_WHITE_PORCELAIN_VASE_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_white_porcelain_vase_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.diagonalSquare(9f, 6.5f)).directional().diagonallyPlaceable().build());
    public static final Registered<Block> LARGE_WHITE_PORCELAIN_VASE_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_white_porcelain_vase_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.or(ShapeFunction.diagonalSquare(9f, 6.5f), ShapeFunction.diagonalSquare(5, 14.5f))).directional().diagonallyPlaceable().noOcclusion().build());
    public static final Registered<Block> SMALL_GREEN_PORCELAIN_VASE_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_green_porcelain_vase_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.centeredSquare(10, 9)).directional().build());
    public static final Registered<Block> GREEN_PORCELAIN_VASE_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "green_porcelain_vase_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.or(ShapeFunction.diagonalSquare(7, 6), ShapeFunction.diagonalSquare(5, 8), ShapeFunction.diagonalSquare(3.5f, 12.5f))).directional().diagonallyPlaceable().build());
    public static final Registered<Block> RED_CORAL_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_coral_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.centeredSquare(10, 4)).directional().build());
    public static final Registered<Block> RED_PLUM_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_plum_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(3, 0, 4, 13, 2, 12))).directional().build());
    public static final Registered<Block> BAMBOO_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "bamboo_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.cardinalRotations(new RawVoxelShape(2, 0, 4, 14, 3, 12))).directional().noOcclusion().build());
    public static final Registered<Block> TALL_BLUE_VASE_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "tall_blue_vase_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(
                            ShapeFunction.or(ShapeFunction.diagonal(new RawVoxelShape(4, -16, 4, 12, -13, 12)), ShapeFunction.diagonal(new RawVoxelShape(5.5, -16, 5.5, 10.5, 5, 10.5)),
                                    ShapeFunction.diagonal(new RawVoxelShape(4.5, -16, 4.5, 11.5, 3, 11.5))))
                    .directional().diagonallyPlaceable().placeOffset(Direction.UP).build());
    public static final Registered<Block> TALL_BLUE_AND_WHITE_PORCELAIN_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "tall_blue_and_white_porcelain_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.porcelain()).shaped(ShapeFunction.or(ShapeFunction.diagonalSquare(6, 6), ShapeFunction.diagonalSquare(4, 7.5f), ShapeFunction.diagonalSquare(3, 12))).directional().diagonallyPlaceable().noOcclusion().build());
    public static final Registered<Block> MEDIUM_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "medium_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.or(ShapeFunction.diagonal(new RawVoxelShape(5, 0, 5, 11, 6, 11)), ShapeFunction.diagonal(new RawVoxelShape(4, 6, 4, 12, 12, 12)))).directional().diagonallyPlaceable().noOcclusion().build());
    public static final Registered<Block> LARGE_BONSAI = RegistrySupport.register(BuiltInRegistries.BLOCK, "large_bonsai",
            () -> DecorativeBlock.with(BaseBlockProperty.terracotta()).shaped(ShapeFunction.or(ShapeFunction.diagonal(new RawVoxelShape(4, 0, 4, 12, 8, 12)), ShapeFunction.diagonal(new RawVoxelShape(3, 8, 3, 13, 15, 13)))).directional().diagonallyPlaceable().noOcclusion().build());
    public static final Registered<Block> LOTUS_LEAVES_BOWL = RegistrySupport.register(BuiltInRegistries.BLOCK, "lotus_leaves_bowl",
            () -> new WaterContainerDecorativeBlock(DecorativeBlock.with(BaseBlockProperty.stone()).directional().noOcclusion()
                    .shaped(ShapeFunction.or(ShapeFunction.centeredSquare(10, 3), ShapeFunction.raisedCenteredSquare(8, 1, 3), ShapeFunction.raisedCenteredSquare(12, 1, 4), ShapeFunction.raisedCenteredSquare(16, 6, 5)))));

    // LANTERN
    public static final Registered<Block> OCTAGONAL_PALACE_LANTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "octagonal_palace_lantern",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(
                            ShapeFunction.or(ShapeFunction.simpleShape(new RawVoxelShape(2.5, 4.5, 2.5, 13.5, 18, 13.5)), ShapeFunction.simpleShape(new RawVoxelShape(0, 18, 0, 16, 25, 16))))
                    .luminous().noOcclusion().build());
    public static final Registered<Block> SQUARE_PALACE_LANTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "square_palace_lantern",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(
                    ShapeFunction.or(ShapeFunction.diagonal(new RawVoxelShape(2, -8.5, 2, 14, 6, 14)), ShapeFunction.diagonal(new RawVoxelShape(0, 6, 0, 16, 11.5, 16)))).diagonallyPlaceable().luminous().noOcclusion().placeOffset(Direction.UP).build());
    public static final Registered<Block> SMALL_RED_LANTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_red_lantern",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.diagonalSquare(10, 10)).diagonallyPlaceable().luminous().build());
    public static final Registered<Block> WHITE_SKY_LANTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "white_sky_lantern",
            () -> DecorativeBlock.with(BaseBlockProperty.bamboo()).shaped(ShapeFunction.centeredSquare(16, 24)).luminous().noOcclusion().build());
    public static final Registered<Block> RED_SKY_LANTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_sky_lantern",
            () -> DecorativeBlock.with(BaseBlockProperty.bamboo()).shaped(ShapeFunction.centeredSquare(16, 24)).luminous().noOcclusion().build());
    public static final Registered<Block> YELLOW_SKY_LANTERN = RegistrySupport.register(BuiltInRegistries.BLOCK, "yellow_sky_lantern",
            () -> DecorativeBlock.with(BaseBlockProperty.bamboo()).shaped(ShapeFunction.centeredSquare(16, 24)).luminous().noOcclusion().build());

    // LAMP
    public static final Registered<Block> STANDING_LAMP = RegistrySupport.register(BuiltInRegistries.BLOCK, "standing_lamp",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(
                            ShapeFunction.or(ShapeFunction.diagonal(new RawVoxelShape(5, 0, 5, 11, 2, 11)), ShapeFunction.diagonal(new RawVoxelShape(7, 2, 7, 9, 21, 9)), ShapeFunction.diagonal(new RawVoxelShape(4, 21, 4, 12, 32, 12))))
                    .diagonallyPlaceable().luminous().noOcclusion().build());
    public static final Registered<Block> SMALL_STANDING_LAMP = RegistrySupport.register(BuiltInRegistries.BLOCK, "small_standing_lamp",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.or(ShapeFunction.diagonal(new RawVoxelShape(7, 0, 7, 9, 5, 9)), ShapeFunction.diagonal(new RawVoxelShape(6, 5, 6, 10, 12, 10)))).diagonallyPlaceable().luminous().build());
    public static final Registered<Block> STONE_LAMP = RegistrySupport.register(BuiltInRegistries.BLOCK, "stone_lamp",
            () -> DecorativeBlock.with(BaseBlockProperty.stone()).shaped(
                            ShapeFunction.or(ShapeFunction.simpleShape(new RawVoxelShape(4, 0, 4, 12, 7, 12)), ShapeFunction.simpleShape(new RawVoxelShape(2, 7, 2, 14, 9, 14)),
                                    ShapeFunction.simpleShape(new RawVoxelShape(4, 9, 4, 12, 16, 12)), ShapeFunction.simpleShape(new RawVoxelShape(0, 16, 0, 16, 21.5, 16))))
                    .luminous().build());

    // STREETLIGHT
    public static final Registered<Block> RED_LANTERN_STREETLIGHT = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_lantern_streetlight",
            () -> new HangingLantern(HangingLantern.HangingLanternType.POLE));
    public static final Registered<Block> HANGING_RED_LANTERN_STREETLIGHT = RegistrySupport.register(BuiltInRegistries.BLOCK, "hanging_red_lantern_streetlight",
            () -> new HangingLantern(HangingLantern.HangingLanternType.HANGING));
    public static final Registered<Block> STREETLIGHT_POLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "streetlight_pole",
            () -> DecorativeBlock.with(BaseBlockProperty.wood()).shaped(HangingLantern.POLE_ONLY)
                    .interactionShaped(ShapeFunction.cardinalRotations(new RawVoxelShape(4, 0, 0, 12, 32, 8)))
                    .directional().noOcclusion().build());

    // CANDLESTICK
    public static final Registered<Block> RED_CANDLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "red_candle",
            () -> new CandleStick(DecorativeBlock.with(BaseBlockProperty.wood()).shaped(ShapeFunction.or(ShapeFunction.diagonalSquare(3.5f, 4), ShapeFunction.diagonalSquare(1.5f, 16)))
                    .directional().diagonallyPlaceable().luminous(), new Vec3(0.5, 1.1, 0.5)));
    public static final Registered<Block> TRICOLOR_CANDLESTICK = RegistrySupport.register(BuiltInRegistries.BLOCK, "tricolor_candlestick",
            () -> new CandleStick(DecorativeBlock.with(BaseBlockProperty.iron()).shaped(
                            ShapeFunction.or(ShapeFunction.diagonal(new RawVoxelShape(5, 0, 5, 11, 2, 11)), ShapeFunction.diagonal(new RawVoxelShape(4, 2, 4, 12, 4, 12)), ShapeFunction.diagonal(new RawVoxelShape(7, 0, 7, 9, 18, 9)),
                                    ShapeFunction.diagonal(new RawVoxelShape(5.5, 9, 5.5, 10.5, 10, 10.5)), ShapeFunction.diagonal(new RawVoxelShape(6.7, 9, 6.7, 9.3, 13, 9.3))))
                    .directional().diagonallyPlaceable().luminous(), new Vec3(0.5, 1.25, 0.5)));
    public static final Registered<Block> JADE_CANDLESTICK = RegistrySupport.register(BuiltInRegistries.BLOCK, "jade_candlestick",
            () -> new CandleStick(DecorativeBlock.with(BaseBlockProperty.jade()).shaped(
                            ShapeFunction.or(ShapeFunction.diagonal(new RawVoxelShape(6, 0, 6, 10, 2, 10)), ShapeFunction.diagonal(new RawVoxelShape(6.5, 2, 6.5, 9.5, 4, 9.5)), ShapeFunction.diagonal(new RawVoxelShape(7.5, 0, 7.5, 8.5, 20, 8.5)),
                                    ShapeFunction.diagonal(new RawVoxelShape(7, 5.5, 7, 9, 7.5, 9)), ShapeFunction.diagonal(new RawVoxelShape(5.5, 9, 5.5, 10.5, 10.5, 10.5)), ShapeFunction.diagonal(new RawVoxelShape(7, 15, 7, 9, 16, 9))))
                    .directional().diagonallyPlaceable().luminous(), new Vec3(0.5, 1.3, 0.5)));

    public static final Registered<Block> JADE_ORE = RegistrySupport.register(BuiltInRegistries.BLOCK, "jade_ore", () -> new BaseOreBlock(2, 5));
    public static final Registered<Block> DEEPSLATE_JADE_ORE = RegistrySupport.register(BuiltInRegistries.BLOCK, "deepslate_jade_ore", () -> new BaseOreBlock(2, 5));
    public static final Registered<Block> MAGNESITE_ORE = RegistrySupport.register(BuiltInRegistries.BLOCK, "magnesite_ore", () -> new BaseOreBlock(2, 5));
    public static final Registered<Block> DEEPSLATE_MAGNESITE_ORE = RegistrySupport.register(BuiltInRegistries.BLOCK, "deepslate_magnesite_ore", () -> new BaseOreBlock(2, 5));
    public static final Registered<Block> HEMATITE_ORE = RegistrySupport.register(BuiltInRegistries.BLOCK, "hematite_ore", () -> new BaseOreBlock(1, 3));
    public static final Registered<Block> DEEPSLATE_HEMATITE_ORE = RegistrySupport.register(BuiltInRegistries.BLOCK, "deepslate_hematite_ore", () -> new BaseOreBlock(1, 3));
    public static final Registered<Block> NETHER_COBALT_ORE = RegistrySupport.register(BuiltInRegistries.BLOCK, "nether_cobalt_ore", () -> new BaseOreBlock(2, 5));
    public static final Registered<Block> JADE_BLOCK = RegistrySupport.register(BuiltInRegistries.BLOCK, "jade_block", () -> new BaseBlock());
    public static final Registered<Block> BRONZE_BLOCK = RegistrySupport.register(BuiltInRegistries.BLOCK, "bronze_block", () -> new BaseBlock());

    public static final Registered<Block> WOODWORKING_WORKBENCH = RegistrySupport.register(BuiltInRegistries.BLOCK, "woodworking_workbench", WoodworkingWorkBench::new);
    public static final Registered<Block> BRICK_KILN = RegistrySupport.register(BuiltInRegistries.BLOCK, "brick_kiln", BrickKiln::new);
    public static final Registered<Block> CHISEL_TABLE = RegistrySupport.register(BuiltInRegistries.BLOCK, "chisel_table", ChiselTableMedium::new);

    private static Registered<Block> simpleBlock(String name) {
        return RegistrySupport.register(BuiltInRegistries.BLOCK, name, () -> new Block(BlockBehaviour.Properties.of()));
    }
}
