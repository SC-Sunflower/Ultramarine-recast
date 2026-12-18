package com.voxelutopia.ultramarine.data.registry;

import com.voxelutopia.ultramarine.world.block.DiagonallyPlaceable;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class VillagerProfessionGameplayTests implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
    public void allFoodHamperStatesAreCookingWorkstations(GameTestHelper helper) {
        for (var state : BlockRegistry.FOOD_HAMPER.get().getStateDefinition().getPossibleStates()) {
            var poi = PoiTypes.forState(state);
            helper.assertTrue(poi.isPresent(), "Missing POI lookup for " + state);
            var workstation = poi.orElseThrow();
            helper.assertTrue(VillagerProfession.ALL_ACQUIRABLE_JOBS.test(workstation),
                    "Unemployed villagers can acquire " + state);
            helper.assertTrue(VillagerProfessionRegistry.COOK.get().heldJobSite().test(workstation),
                    "Cooks can keep " + state);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 500)
    public void villagerClaimsFoodHamper(GameTestHelper helper) {
        claimFoodHamper(helper, false);
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 500)
    public void villagerClaimsDiagonalFoodHamper(GameTestHelper helper) {
        claimFoodHamper(helper, true);
    }

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 500)
    public void previouslyPlacedFoodHamperRecoversMissingPoiOnChunkLoad(GameTestHelper helper) {
        helper.setDayTime(6000);
        var level = helper.getLevel();
        var target = helper.absolutePos(new BlockPos(3, 1, 3));
        var chunk = level.getChunkAt(target);
        var pois = level.getPoiManager();
        helper.setBlock(2, 0, 3, Blocks.STONE);
        helper.setBlock(3, 0, 3, Blocks.STONE);
        helper.setBlock(3, 1, 3, BlockRegistry.FOOD_HAMPER.get());
        var hamper = (Container) level.getBlockEntity(target);
        hamper.setItem(0, new ItemStack(Items.APPLE, 7));
        var villager = helper.spawn(EntityType.VILLAGER, new BlockPos(2, 1, 3));
        villager.setAge(0);
        villager.setNoAi(true);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                pois.getType(target).isPresent(), "A newly placed food hamper has a POI"))
            .thenExecute(() -> {
                // Older saves can have a valid POI section that predates the food hamper mapping.
                pois.remove(target);
                pois.checkConsistencyWithBlocks(SectionPos.of(target), chunk.getSection(level.getSectionIndex(target.getY())));
                helper.assertTrue(pois.getType(target).isEmpty(), "Vanilla skips the already valid section");
                ServerChunkEvents.CHUNK_LOAD.invoker().onChunkLoad(level, chunk);
                helper.assertTrue(pois.exists(target, poi -> poi.is(PoiTypeRegistry.COOKING_POI)),
                        "Chunk load restores the missing food hamper POI");
                villager.setNoAi(false);
            }).thenWaitUntil(() -> {
                helper.assertTrue(villager.getVillagerData().getProfession() == VillagerProfessionRegistry.COOK.get()
                        && villager.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                        .filter(GlobalPos.of(level.dimension(), target)::equals).isPresent(),
                        "A villager claims the recovered food hamper without replacing the block");
            }).thenExecute(() -> {
                ServerChunkEvents.CHUNK_LOAD.invoker().onChunkLoad(level, chunk);
                helper.assertTrue(pois.getFreeTickets(target) == 0, "A second load preserves the claim");
                helper.assertTrue(level.getBlockEntity(target) == hamper && hamper.getItem(0).is(Items.APPLE)
                        && hamper.getItem(0).getCount() == 7, "The original food hamper and contents are unchanged");
            }).thenSucceed();
    }

    private static void claimFoodHamper(GameTestHelper helper, boolean diagonal) {
        helper.setDayTime(6000);
        for (int x = 0; x < 7; x++) {
            for (int z = 0; z < 7; z++) {
                helper.setBlock(x, 0, z, Blocks.STONE);
                if (x == 0 || x == 6 || z == 0 || z == 6) {
                    helper.setBlock(x, 1, z, Blocks.STONE);
                    helper.setBlock(x, 2, z, Blocks.STONE);
                }
            }
        }
        var target = helper.absolutePos(new BlockPos(3, 1, 3));
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(target.west()));
        player.setYRot(diagonal ? 45.0F : 0.0F);
        var stack = new ItemStack(BlockRegistry.FOOD_HAMPER.get());
        var hit = new BlockHitResult(Vec3.atBottomCenterOf(target), Direction.UP, target.below(), false);
        var result = ((BlockItem) stack.getItem()).place(new BlockPlaceContext(
                helper.getLevel(), player, InteractionHand.MAIN_HAND, stack, hit));
        helper.assertTrue(result.consumesAction(), "Player placement succeeds");
        var state = helper.getLevel().getBlockState(target);
        helper.assertTrue(state.is(BlockRegistry.FOOD_HAMPER.get())
                && state.getValue(DiagonallyPlaceable.DIAGONAL) == diagonal, "Expected food hamper orientation");

        var villager = helper.spawn(EntityType.VILLAGER, new BlockPos(2, 1, 3));
        villager.setAge(0);
        helper.assertTrue(villager.getVillagerData().getProfession() == VillagerProfession.NONE,
                "The adult villager starts unemployed");
        var expectedSite = GlobalPos.of(helper.getLevel().dimension(), target);
        helper.startSequence().thenWaitUntil(() -> {
            helper.assertTrue(villager.getVillagerData().getProfession() == VillagerProfessionRegistry.COOK.get(),
                    "The villager becomes a cook");
            helper.assertTrue(villager.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                    .filter(expectedSite::equals).isPresent(), "The cook claims the placed food hamper");
        }).thenIdle(200).thenExecute(() -> {
            helper.assertTrue(villager.getVillagerData().getProfession() == VillagerProfessionRegistry.COOK.get()
                    && villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).filter(expectedSite::equals).isPresent(),
                    "The cook keeps the food hamper as its workstation");
            helper.assertFalse(villager.getOffers().isEmpty(), "The cook has trade offers");
        }).thenSucceed();
    }
}
