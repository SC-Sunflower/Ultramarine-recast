package com.voxelutopia.ultramarine.data;

import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import java.util.List;

public final class RecipeManagerAccess {
    private RecipeManagerAccess() {
    }

    @Nullable
    public static RecipeManager get(Level level) {
        return asRecipeManager(level.recipeAccess());
    }

    @Nullable
    static RecipeManager asRecipeManager(@Nullable RecipeAccess access) {
        return access instanceof RecipeManager manager ? manager : null;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Recipe<?>> List<RecipeHolder<T>> getAllRecipesFor(@Nullable RecipeManager manager, RecipeType<T> type) {
        if (manager == null) {
            return List.of();
        }
        return manager.getRecipes().stream()
                .filter(holder -> holder.value().getType() == type)
                .map(holder -> (RecipeHolder<T>) holder)
                .toList();
    }

    public static <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> getRecipesFor(
            @Nullable RecipeManager manager,
            RecipeType<T> type,
            I input,
            Level level
    ) {
        if (manager == null) {
            return List.of();
        }
        return getAllRecipesFor(manager, type).stream()
                .filter(holder -> holder.value().matches(input, level))
                .toList();
    }
}
