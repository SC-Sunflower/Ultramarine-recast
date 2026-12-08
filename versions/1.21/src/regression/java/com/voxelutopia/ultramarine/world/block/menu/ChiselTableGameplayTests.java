package com.voxelutopia.ultramarine.world.block.menu;

import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

public final class ChiselTableGameplayTests implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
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
        firstDye.set(new ItemStack(Items.BLUE_DYE));
        lastDye.set(new ItemStack(Items.RED_DYE));
        helper.assertTrue(output.getItem().is(ItemRegistry.BLUE_AND_RED_CARVED_WOOD.get()),
                "The loaded two-dye recipe matches across empty slots");
        var product = output.remove(1);
        output.onTake(player, product);
        helper.assertTrue(template.getItem().is(ItemRegistry.CARVED_WOOD_TEMPLATE.get()), "The template remains");
        helper.assertFalse(material.hasItem() || firstDye.hasItem() || lastDye.hasItem() || output.hasItem(),
                "The log, both dyes and the result are consumed exactly once");
        helper.succeed();
    }
}
