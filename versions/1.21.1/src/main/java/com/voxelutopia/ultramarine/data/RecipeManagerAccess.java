package com.voxelutopia.ultramarine.data;

import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class RecipeManagerAccess {
    private RecipeManagerAccess() {
    }

    @Nullable
    public static RecipeManager get(Level level) {
        if (level.isClientSide()) {
            return null;
        }
        return level.getServer() != null ? level.getServer().getRecipeManager() : null;
    }
}
