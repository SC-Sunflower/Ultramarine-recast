package com.voxelutopia.ultramarine.data.registry;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import com.voxelutopia.ultramarine.world.block.DiagonallyPlaceable;

public final class VillagerProfessionGameplayTests {
    @GameTest
    public void cookingWorkstationIsAcquirableAfterDataPackLoading(GameTestHelper helper) {
        var poiKey = BuiltInRegistries.POINT_OF_INTEREST_TYPE
                .getResourceKey(PoiTypeRegistry.COOKING_POI).orElseThrow();
        var poi = BuiltInRegistries.POINT_OF_INTEREST_TYPE.get(poiKey.identifier()).orElseThrow();
        helper.assertTrue(poi.is(PoiTypeTags.ACQUIRABLE_JOB_SITE),
                "Loaded acquirable_job_site tag includes the cooking workstation");
        helper.assertTrue(VillagerProfession.ALL_ACQUIRABLE_JOBS.test(poi),
                "Unemployed villagers can acquire the cooking workstation");
        helper.succeed();
    }

    @GameTest(maxTicks = 500)
    public void unemployedVillagerClaimsFoodHamper(GameTestHelper helper) {
        claimsFoodHamper(helper, false);
    }

    @GameTest(maxTicks = 500)
    public void unemployedVillagerClaimsPlayerPlacedDiagonalFoodHamper(GameTestHelper helper) {
        claimsFoodHamper(helper, true);
    }

    @GameTest(maxTicks = 800)
    public void reservedFoodHamperCanBeReachedAroundBottleGourd(GameTestHelper helper) {
        for (int x = 0; x < 7; x++) {
            for (int z = 0; z < 7; z++) {
                helper.setBlock(x, 0, z, Blocks.MUD);
                if (x == 0 || x == 6 || z == 0 || z == 6) {
                    helper.setBlock(x, 1, z, Blocks.STONE);
                    helper.setBlock(x, 2, z, Blocks.STONE);
                }
            }
        }
        helper.setTime(6000);
        var target = helper.absolutePos(new BlockPos(4, 1, 3));
        helper.setBlock(4, 1, 3, BlockRegistry.FOOD_HAMPER.get().defaultBlockState()
                .setValue(com.voxelutopia.ultramarine.world.block.DecorativeBlock.FACING, Direction.SOUTH)
                .setValue(DiagonallyPlaceable.DIAGONAL, true)
                .setValue(com.voxelutopia.ultramarine.world.block.DecorativeBlock.HORIZONTAL_FACING_SHIFT, Direction.WEST));
        helper.setBlock(2, 1, 2, BlockRegistry.BOTTLE_GOURD.get());
        var villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(1, 1, 2));
        villager.setAge(0);
        villager.setPos(helper.absoluteVec(new Vec3(1.98125, 0.875, 2.50091)));
        var expectedJobSite = GlobalPos.of(helper.getLevel().dimension(), target);
        // Reproduce a saved, reserved workstation before the villager finishes approaching it.
        helper.runAtTickTime(2, () -> {
            var reserved = helper.getLevel().getPoiManager().take(poi -> true,
                    (poi, pos) -> pos.equals(target), target, 1);
            helper.assertTrue(reserved.filter(target::equals).isPresent(), "The food hamper is reserved");
            villager.getBrain().setMemory(MemoryModuleType.POTENTIAL_JOB_SITE, expectedJobSite);
        });
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                villager.getVillagerData().profession().is(VillagerProfessionRegistry.COOK.getKey()),
                "The villager walks around the gourd and becomes a cook"))
                .thenIdle(200).thenExecute(() -> {
                    helper.assertTrue(villager.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                                    .filter(expectedJobSite::equals).isPresent(),
                            "The cook retains the reserved food hamper as its job site");
                    helper.assertFalse(villager.getOffers().isEmpty(), "The cook has trade offers");
                }).thenSucceed();
    }

    private static void claimsFoodHamper(GameTestHelper helper, boolean playerPlaced) {
        var workstation = new BlockPos(3, 1, 3);
        for (int x = 0; x < 7; x++) {
            for (int z = 0; z < 7; z++) {
                helper.setBlock(x, 0, z, Blocks.STONE);
                if (x == 0 || x == 6 || z == 0 || z == 6) {
                    helper.setBlock(x, 1, z, Blocks.STONE);
                    helper.setBlock(x, 2, z, Blocks.STONE);
                }
            }
        }
        helper.setTime(6000);
        var absoluteWorkstation = helper.absolutePos(workstation);
        var level = helper.getLevel();
        if (playerPlaced) {
            var player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 3))));
            player.setYRot(45.0F);
            var stack = new ItemStack(BlockRegistry.FOOD_HAMPER.get());
            var hit = new BlockHitResult(Vec3.atBottomCenterOf(absoluteWorkstation), Direction.UP,
                    absoluteWorkstation.below(), false);
            var result = ((BlockItem) stack.getItem()).place(new BlockPlaceContext(
                    level, player, InteractionHand.MAIN_HAND, stack, hit));
            helper.assertTrue(result.consumesAction(), "Player placement succeeds through the block item");
            helper.assertTrue(level.getBlockState(absoluteWorkstation).getValue(DiagonallyPlaceable.DIAGONAL),
                    "The player placed a diagonal food hamper");
        } else {
            helper.setBlock(workstation, BlockRegistry.FOOD_HAMPER.get());
        }
        var poiKey = BuiltInRegistries.POINT_OF_INTEREST_TYPE
                .getResourceKey(PoiTypeRegistry.COOKING_POI).orElseThrow();

        var villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(2, 1, 3));
        villager.setAge(0);
        helper.assertTrue(villager.getVillagerData().profession().is(VillagerProfession.NONE),
                "The spawned adult villager starts unemployed");
        var expectedJobSite = GlobalPos.of(level.dimension(), absoluteWorkstation);
        helper.startSequence().thenWaitUntil(() -> {
            helper.assertTrue(level.getPoiManager().getType(absoluteWorkstation)
                            .map(poi -> poi.is(poiKey)).orElse(false),
                    "Placing a food hamper creates a cooking workstation POI without forced POI loading");
            helper.assertTrue(villager.getVillagerData().profession().is(VillagerProfessionRegistry.COOK.getKey()),
                    "An unemployed adult villager acquires the cook profession from the food hamper");
            helper.assertTrue(villager.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                            .filter(expectedJobSite::equals).isPresent(),
                    "The cook remembers the placed food hamper as its job site");
        }).thenIdle(200).thenExecute(() -> {
            helper.assertTrue(villager.getVillagerData().profession().is(VillagerProfessionRegistry.COOK.getKey()),
                    "The villager keeps the cook profession after working at the food hamper");
            helper.assertTrue(villager.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                            .filter(expectedJobSite::equals).isPresent(),
                    "The cook retains the food hamper job site");
            helper.assertFalse(villager.getOffers().isEmpty(), "The cook has loaded trade offers");
        }).thenSucceed();
    }
}
