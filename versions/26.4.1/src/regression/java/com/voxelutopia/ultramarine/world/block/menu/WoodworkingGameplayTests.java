package com.voxelutopia.ultramarine.world.block.menu;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.GameType;

public final class WoodworkingGameplayTests {
    @GameTest
    public void menuSectionsIdentifyInputOutputInventoryAndHotbar(GameTestHelper helper) {
        var inventory = helper.makeMockPlayer(GameType.SURVIVAL).getInventory();
        var menu = new WoodworkingWorkbenchMenu(1, inventory);
        helper.assertTrue(menu.inputSlot.getSection() == Slot.Section.INPUT, "Woodworking input section");
        helper.assertTrue(menu.resultSlot.getSection() == Slot.Section.RESULT, "Woodworking result section");
        for (int i = 2; i < menu.slots.size(); i++) {
            var slot = menu.slots.get(i);
            var expected = slot.getContainerSlot() < 9 ? Slot.Section.HOTBAR : Slot.Section.INVENTORY;
            helper.assertTrue(slot.getSection() == expected, "Player inventory section at slot " + i);
        }
        helper.succeed();
    }

    @GameTest
    public void serverManualInputAndRecipeSelection(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        WoodworkingWorkbenchMenu menu = new WoodworkingWorkbenchMenu(1, player.getInventory());
        menu.container.setItem(0, new ItemStack(Items.OAK_LOG, 3));
        helper.assertTrue(menu.getNumRecipes() > 0, "Oak logs expose woodworking recipes on the server");
        menu.clickMenuButton(player, 0);
        helper.assertFalse(menu.resultSlot.getItem().isEmpty(), "Selecting a recipe prepares its result");
        menu.container.setItem(0, new ItemStack(Items.DIAMOND_SWORD));
        helper.assertValueEqual(0, menu.getNumRecipes(), "Replacing the input clears recipes without a matching ingredient");
        helper.assertTrue(menu.resultSlot.getItem().isEmpty(), "Replacing the input clears the old result");
        helper.succeed();
    }

    @GameTest
    public void serverShiftInputAndFullSlot(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        WoodworkingWorkbenchMenu menu = new WoodworkingWorkbenchMenu(2, player.getInventory());
        player.getInventory().setItem(9, new ItemStack(Items.OAK_LOG, 8));
        helper.assertFalse(menu.quickMoveStack(player, 2).isEmpty(), "Shift moves a matching stack from the inventory");
        helper.assertValueEqual(8, menu.container.getItem(0).getCount(), "Matching logs enter the woodworking input");
        helper.assertTrue(menu.getNumRecipes() > 0, "Shift input exposes matching recipes");
        menu.container.setItem(0, new ItemStack(Items.OAK_LOG, 64));
        player.getInventory().setItem(9, new ItemStack(Items.OAK_LOG, 8));
        helper.assertTrue(menu.quickMoveStack(player, 2).isEmpty(), "A full input rejects another shift transfer");
        helper.assertValueEqual(8, player.getInventory().getItem(9).getCount(), "Rejected transfer preserves the source stack");
        helper.succeed();
    }

    @GameTest
    public void clientShiftRejectsNonIngredients(GameTestHelper helper) {
        Player player = clientPlayer(helper.getLevel());
        WoodworkingWorkbenchMenu menu = new WoodworkingWorkbenchMenu(3, player.getInventory());
        player.getInventory().setItem(9, new ItemStack(Items.DIAMOND_SWORD));
        menu.quickMoveStack(player, 2);
        helper.assertTrue(menu.container.getItem(0).isEmpty(), "Client prediction leaves a noningredient out of the input");
        helper.assertTrue(player.getInventory().getItem(0).is(Items.DIAMOND_SWORD), "A noningredient moves between inventory and hotbar");
        helper.succeed();
    }

    @GameTest
    public void clientShiftAcceptsSynchronizedIngredients(GameTestHelper helper) {
        Player player = clientPlayer(helper.getLevel());
        WoodworkingWorkbenchMenu menu = new WoodworkingWorkbenchMenu(4, player.getInventory());
        player.getInventory().setItem(0, new ItemStack(Items.OAK_LOG, 8));
        helper.assertFalse(menu.quickMoveStack(player, 29).isEmpty(), "Client predicts matching hotbar input");
        helper.assertValueEqual(8, menu.container.getItem(0).getCount(), "Client and server route the same ingredient into the input");
        helper.succeed();
    }

    @GameTest
    public void clientRecipesSurviveLaterInputSynchronization(GameTestHelper helper) {
        Player player = clientPlayer(helper.getLevel());
        WoodworkingWorkbenchMenu menu = new WoodworkingWorkbenchMenu(5, player.getInventory());
        var recipes = helper.getLevel().recipeAccess().getRecipes().stream()
                .filter(holder -> holder.value() instanceof com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe recipe
                        && recipe.matches(new net.minecraft.world.item.crafting.SingleRecipeInput(new ItemStack(Items.OAK_LOG)), helper.getLevel()))
                .toList();
        helper.assertFalse(recipes.isEmpty(), "The fixture has real matching recipes");
        var results = recipes.stream().map(holder -> ((com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe)holder.value()).getResultStack()).toList();
        var ids = recipes.stream().map(holder -> holder.id().identifier()).toList();
        menu.receiveRecipes(5, 1L, results, ids);
        menu.container.setItem(0, new ItemStack(Items.OAK_LOG, 8));
        helper.assertValueEqual(recipes.size(), menu.getNumRecipes(), "Input sync preserves an earlier recipe payload");
        helper.assertTrue(menu.hasInputItem(), "The recipe screen remains available after input sync");
        menu.clickMenuButton(player, 0);
        helper.assertFalse(menu.resultSlot.getItem().isEmpty(), "Preserved recipes remain selectable");
        menu.receiveRecipes(5, 2L, List.of(), List.of());
        menu.container.setItem(0, new ItemStack(Items.DIAMOND_SWORD));
        helper.assertValueEqual(0, menu.getNumRecipes(), "A new empty payload clears candidates when the input changes");
        menu.receiveRecipes(5, 1L, results, ids);
        helper.assertValueEqual(0, menu.getNumRecipes(), "An older payload cannot restore obsolete recipes");
        helper.succeed();
    }

    @GameTest
    public void clientTracksSelectedRecipeAcrossReload(GameTestHelper helper) {
        Player player = clientPlayer(helper.getLevel());
        var menu = new WoodworkingWorkbenchMenu(6, player.getInventory());
        menu.container.setItem(0, new ItemStack(Items.OAK_LOG));
        var planks = Identifier.fromNamespaceAndPath("ultramarine", "test_planks");
        var slabs = Identifier.fromNamespaceAndPath("ultramarine", "test_slabs");
        var results = List.of(new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.OAK_SLAB));
        menu.receiveRecipes(6, 1L, results, List.of(planks, slabs));
        menu.clickMenuButton(player, 0);

        menu.receiveRecipes(6, 2L, results.reversed(), List.of(slabs, planks));
        helper.assertValueEqual(1, menu.getSelectedRecipeIndex(), "Reload preserves selection by recipe ID");
        helper.assertTrue(menu.resultSlot.getItem().is(Items.OAK_PLANKS), "The preview follows the selected recipe");
        menu.receiveRecipes(6, 3L, List.of(results.get(1)), List.of(slabs));
        helper.assertValueEqual(-1, menu.getSelectedRecipeIndex(), "Removed recipes are deselected");
        helper.assertFalse(menu.resultSlot.hasItem(), "Removing the selected recipe clears its result");
        helper.succeed();
    }

    private static Player clientPlayer(ServerLevel serverLevel) {
        return new TestPlayer(serverLevel, ClientMenuLevel.create(serverLevel));
    }

    private static final class TestPlayer extends Player {
        TestPlayer(ServerLevel level, ClientMenuLevel clientLevel) {
            super(level, new GameProfile(UUID.randomUUID(), "WoodworkingTest"));
            this.setLevel(clientLevel);
        }

        @Override public GameType gameMode() { return GameType.SURVIVAL; }
    }

    // Dedicated-server tests use a minimal level view for the client menu branch.
    private static final class ClientMenuLevel extends ServerLevel {
        private RecipeManager recipes;

        private ClientMenuLevel() {
            super(null, null, null, null, null, null, List.of(), false);
            throw new AssertionError("Use the isolated menu level fixture");
        }

        static ClientMenuLevel create(ServerLevel level) {
            try {
                var field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                field.setAccessible(true);
                ClientMenuLevel client = (ClientMenuLevel) ((sun.misc.Unsafe) field.get(null)).allocateInstance(ClientMenuLevel.class);
                client.recipes = level.recipeAccess();
                return client;
            } catch (ReflectiveOperationException failure) {
                throw new AssertionError(failure);
            }
        }

        @Override public boolean isClientSide() { return true; }
        @Override public RecipeManager recipeAccess() { return recipes; }
    }
}