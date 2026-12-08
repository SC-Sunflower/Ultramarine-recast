package com.voxelutopia.ultramarine.world.block.menu;

import com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

import static com.voxelutopia.ultramarine.Assertions.require;

public final class ChiselTableRegressionChecks {
    private ChiselTableRegressionChecks() {
    }

    public static int run() {
        ChiselTableRecipe recipe = new ChiselTableRecipe("", Ingredient.of(Items.OAK_LOG), Ingredient.of(Items.PAPER),
                List.of(Ingredient.of(Items.REDSTONE), Ingredient.of(Items.LAPIS_LAZULI)), new ItemStack(Items.OAK_PLANKS));
        ItemStack wood = new ItemStack(Items.OAK_LOG);
        ItemStack empty = ItemStack.EMPTY;
        CraftingInput cropped = CraftingInput.of(2, 3, List.of(wood, empty, empty, empty, empty, empty));
        require(!recipe.matches(cropped, null), "a cropped single item cannot match a chisel recipe");

        ChiselTableMenu.ChiselInput input = new ChiselTableMenu.ChiselInput();
        require(input.isEmpty() && !recipe.matches(input, null), "empty chisel slots do not match");
        input.setStackInSlot(1, new ItemStack(Items.PAPER));
        require(input.getItem(0).isEmpty() && input.getItem(1).is(Items.PAPER) && !recipe.matches(input, null),
                "a lone template stays in its own slot");
        input.setStackInSlot(0, wood);
        input.setStackInSlot(5, new ItemStack(Items.LAPIS_LAZULI));
        require(!recipe.matches(input, null), "a missing dye prevents crafting");
        input.setStackInSlot(2, new ItemStack(Items.REDSTONE));
        require(recipe.matches(input, null), "dyes across empty slots match in order");
        input.setStackInSlot(2, new ItemStack(Items.LAPIS_LAZULI));
        input.setStackInSlot(5, new ItemStack(Items.REDSTONE));
        require(recipe.matches(input, null), "reversing the dye order still matches");
        input.setStackInSlot(3, new ItemStack(Items.BONE_MEAL));
        require(!recipe.matches(input, null), "extra dyes prevent crafting");
        return 7;
    }
}
