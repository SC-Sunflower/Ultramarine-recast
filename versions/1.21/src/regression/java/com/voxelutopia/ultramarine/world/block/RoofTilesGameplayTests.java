package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class RoofTilesGameplayTests implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
    public void snowFollowsLowerTileWithoutReplacingFrontBlock(GameTestHelper helper) {
        var level = helper.getLevel();
        var source = helper.absolutePos(new BlockPos(3, 2, 3));
        var front = source.south();
        var tile = BlockRegistry.GRAY_ROOF_TILES.get().defaultBlockState();
        var full = tile.setValue(RoofTiles.SNOW_LAYERS, 15);
        level.setBlockAndUpdate(front.below(), full);
        for (var block : List.of(BlockRegistry.GRAY_ROOF_TILES.get(), BlockRegistry.GRAY_ROOF_TILE_STAIRS.get())) {
            level.setBlockAndUpdate(source, block.defaultBlockState().setValue(RoofTiles.SHIFTED, true)
                    .setValue(RoofTiles.FACING, Direction.NORTH));
            // Select the downhill branch and the push onto a full tile.
            level.getRandom().setSeed(4L);
            block.handlePrecipitation(level.getBlockState(source), level, source, Biome.Precipitation.SNOW);
            helper.assertTrue(level.getBlockState(source).getValue(RoofTiles.SNOW_LAYERS) == 0,
                    "A lower tile receives the push from " + block);
            helper.assertTrue(level.getBlockState(front).isAir(), "Snow must not create a tile in midair");
        }
        level.setBlockAndUpdate(front, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(front.above(), full);
        level.setBlockAndUpdate(source, tile.setValue(RoofTiles.SHIFTED, true));
        level.getRandom().setSeed(4L);
        tile.getBlock().handlePrecipitation(level.getBlockState(source), level, source, Biome.Precipitation.SNOW);
        helper.assertTrue(level.getBlockState(front).is(Blocks.STONE), "Snow must not replace a solid block");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void noSnowOrDurabilityIsSpentAtLayerLimits(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(3, 2, 3));
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        var tile = BlockRegistry.GRAY_ROOF_TILES.get().defaultBlockState();
        var snow = new ItemStack(Items.SNOWBALL, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, snow);
        level.setBlockAndUpdate(pos, tile.setValue(RoofTiles.SNOW_LAYERS, 14));
        for (int i = 0; i < 2; i++) {
            level.getBlockState(pos).useItemOn(snow, level, player, InteractionHand.MAIN_HAND, hit);
        }
        helper.assertTrue(snow.getCount() == 1 && level.getBlockState(pos).getValue(RoofTiles.SNOW_LAYERS) == 15,
                "Only the last available layer consumes a snowball");
        var shovel = new ItemStack(Items.IRON_SHOVEL);
        player.setItemInHand(InteractionHand.MAIN_HAND, shovel);
        level.setBlockAndUpdate(pos, tile.setValue(RoofTiles.SNOW_LAYERS, 1));
        for (int i = 0; i < 2; i++) {
            level.getBlockState(pos).useItemOn(shovel, level, player, InteractionHand.MAIN_HAND, hit);
        }
        helper.assertTrue(shovel.getDamageValue() == 1 && level.getBlockState(pos).getValue(RoofTiles.SNOW_LAYERS) == 0,
                "Only removing the last layer wears the shovel");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void ridgeItemsUseVanillaBlockDispatch(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(3, 2, 3));
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        for (var ridge : List.of(BlockRegistry.YELLOW_ROOF_RIDGE_UPPER.get(),
                BlockRegistry.BLACK_ROOF_RIDGE_CONNECTION.get(), BlockRegistry.YELLOW_MAIN_ROOF_RIDGE_CONNECTION.get())) {
            level.setBlockAndUpdate(pos, ridge.defaultBlockState());
            var snow = new ItemStack(Items.SNOWBALL, 2);
            player.setItemInHand(InteractionHand.OFF_HAND, snow);
            var result = level.getBlockState(pos).useItemOn(snow, level, player, InteractionHand.OFF_HAND, hit);
            helper.assertTrue(result.consumesAction() && snow.getCount() == 1
                    && level.getBlockState(pos).getValue(SnowRoofRidge.SNOW_LAYERS) == 1,
                    "Offhand snowball adds one layer without being thrown on " + ridge);
            var shovel = new ItemStack(Items.IRON_SHOVEL);
            player.setItemInHand(InteractionHand.MAIN_HAND, shovel);
            for (int i = 0; i < 2; i++) {
                level.getBlockState(pos).useItemOn(shovel, level, player, InteractionHand.MAIN_HAND, hit);
            }
            helper.assertTrue(shovel.getDamageValue() == 1 && level.getBlockState(pos).getValue(SnowRoofRidge.SNOW_LAYERS) == 0,
                    "Only one layer can be removed from " + ridge);
            var stick = new ItemStack(Items.STICK);
            player.setItemInHand(InteractionHand.MAIN_HAND, stick);
            helper.assertTrue(level.getBlockState(pos).useItemOn(stick, level, player, InteractionHand.MAIN_HAND, hit)
                    == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION, "Keep default interaction on " + ridge);
        }
        helper.succeed();
    }
}
