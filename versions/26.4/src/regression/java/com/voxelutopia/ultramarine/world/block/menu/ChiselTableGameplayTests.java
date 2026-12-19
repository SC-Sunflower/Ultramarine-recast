package com.voxelutopia.ultramarine.world.block.menu;

import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe;
import com.voxelutopia.ultramarine.event.CommonEventHandler;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

public final class ChiselTableGameplayTests {
    @GameTest
    public void chiselMenuKeepsTemplateAndConsumesSeparatedDyes(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var menu = new ChiselTableMenu(1, player.getInventory());
        var output = menu.getSlot(ChiselTableMenu.SLOT_RESULT);
        var material = menu.getSlot(ChiselTableMenu.SLOT_MATERIAL);
        var template = menu.getSlot(ChiselTableMenu.SLOT_TEMPLATE);
        var firstDye = menu.getSlot(ChiselTableMenu.SLOT_COLOR_START);
        var lastDye = menu.getSlot(ChiselTableMenu.SLOT_COLOR_END - 1);

        material.set(new ItemStack(Items.OAK_LOG));
        helper.assertFalse(output.hasItem(), "A single log produces no result");
        template.set(new ItemStack(ItemRegistry.CARVED_WOOD_TEMPLATE.get()));
        firstDye.set(new ItemStack(Items.DYE.pick(DyeColor.BLUE)));
        lastDye.set(new ItemStack(Items.DYE.pick(DyeColor.RED)));
        helper.assertTrue(output.getItem().is(ItemRegistry.BLUE_AND_RED_CARVED_WOOD.get()),
                "The loaded two-dye recipe matches across empty slots");
        var product = output.remove(1);
        output.onTake(player, product);
        helper.assertTrue(template.getItem().is(ItemRegistry.CARVED_WOOD_TEMPLATE.get()), "The template remains");
        helper.assertFalse(material.hasItem() || firstDye.hasItem() || lastDye.hasItem() || output.hasItem(),
                "The log, both dyes and the result are consumed exactly once");
        helper.succeed();
    }

    @GameTest
    public void reloadRebuildsChiselPreviewWithoutConsumingInputs(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var menu = new ChiselTableMenu(1, player.getInventory());
        var material = menu.getSlot(ChiselTableMenu.SLOT_MATERIAL);
        var output = menu.getSlot(ChiselTableMenu.SLOT_RESULT);
        material.set(new ItemStack(Items.OAK_LOG, 2));

        // Simulate a preview left over from a recipe that no longer matches.
        output.set(new ItemStack(Items.STICK));
        CommonEventHandler.refreshMenuRecipes(menu);
        helper.assertFalse(output.hasItem(), "Reload clears an obsolete chisel result");

        menu.getSlot(ChiselTableMenu.SLOT_TEMPLATE).set(new ItemStack(ItemRegistry.CARVED_WOOD_TEMPLATE.get()));
        menu.getSlot(ChiselTableMenu.SLOT_COLOR_START).set(new ItemStack(Items.DYE.pick(DyeColor.BLUE)));
        menu.getSlot(ChiselTableMenu.SLOT_COLOR_END - 1).set(new ItemStack(Items.DYE.pick(DyeColor.RED)));
        output.set(new ItemStack(Items.STICK));
        CommonEventHandler.refreshMenuRecipes(menu);
        helper.assertTrue(output.getItem().is(ItemRegistry.BLUE_AND_RED_CARVED_WOOD.get()),
                "Reload replaces the stale preview using the current recipe");
        helper.assertValueEqual(2, material.getItem().getCount(), "Refreshing a preview consumes no logs");
        helper.succeed();
    }

    @GameTest
    public void loadedChiselResultsSurviveNetworkRoundTrip(GameTestHelper helper) {
        var level = helper.getLevel();
        var codec = ChiselTableRecipe.Serializer.STREAM_CODEC;
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
        int tested = 0;
        try {
            for (var holder : level.recipeAccess().getRecipes()) {
                if (!(holder.value() instanceof ChiselTableRecipe recipe)) continue;
                buffer.clear();
                codec.encode(buffer, recipe);
                var decoded = codec.decode(buffer);
                helper.assertTrue(ItemStack.matches(decoded.getResult(), recipe.getResultStack()),
                        "Network result changed for " + holder.id());
                tested++;
            }
        } finally {
            buffer.release();
        }
        helper.assertTrue(tested > 0, "The server loaded chisel table recipes");
        System.out.println("Verified " + tested + " loaded chisel table recipes.");
        helper.succeed();
    }
}
