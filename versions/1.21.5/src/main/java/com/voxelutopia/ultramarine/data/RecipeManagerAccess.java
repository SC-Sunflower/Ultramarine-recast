package com.voxelutopia.ultramarine.data;

import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class RecipeManagerAccess {
    private RecipeManagerAccess() {
    }

    @Nullable
    public static RecipeManager get(Level level) {
        return level.recipeAccess() instanceof RecipeManager manager ? manager : null;
    }

    public static RecipeAccess access(Level level) {
        return level.recipeAccess();
    }
}
