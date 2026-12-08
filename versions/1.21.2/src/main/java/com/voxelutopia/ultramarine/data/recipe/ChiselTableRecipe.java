package com.voxelutopia.ultramarine.data.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voxelutopia.ultramarine.data.registry.RecipeSerializerRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import com.voxelutopia.ultramarine.world.block.menu.ChiselTableMenu;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChiselTableRecipe implements Recipe<RecipeInput> {
    protected final String group;
    protected final Ingredient material;
    protected final Ingredient template;
    protected final List<Ingredient> colors;
    protected final ItemStack result;

    public ChiselTableRecipe(String pGroup, Ingredient material, Ingredient template, List<Ingredient> colors, ItemStack pResult) {
        this.group = pGroup;
        this.material = material;
        this.template = template;
        this.colors = colors;
        this.result = pResult;
    }

    @Override
    public boolean matches(RecipeInput pContainer, @NotNull Level pLevel) {
        if (pContainer.size() != ChiselTableMenu.SLOT_COLOR_END
                || !material.test(pContainer.getItem(ChiselTableMenu.SLOT_MATERIAL))
                || !template.test(pContainer.getItem(ChiselTableMenu.SLOT_TEMPLATE))) {
            return false;
        }
        List<ItemStack> usedColors = new ArrayList<>(this.colors.size());
        for (int slot = ChiselTableMenu.SLOT_COLOR_START; slot < ChiselTableMenu.SLOT_COLOR_END; slot++) {
            ItemStack color = pContainer.getItem(slot);
            if (!color.isEmpty()) {
                usedColors.add(color);
            }
        }
        return compareColors(this.colors, usedColors);
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull RecipeInput pContainer, HolderLookup.@NotNull Provider registryAccess) {
        return this.result.copy();
    }

    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registryAccess) {
        return result.copy();
    }

    public Ingredient getMaterial() {
        return material;
    }

    public Ingredient getTemplate() {
        return template;
    }

    public List<Ingredient> getColors() {
        return colors;
    }

    public ItemStack getResult() {
        return result;
    }

    public String getGroup() {
        return this.group;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public PlacementInfo placementInfo() {
        List<Ingredient> inputs = new ArrayList<>(List.of(material, template));
        inputs.addAll(colors);
        return PlacementInfo.create(inputs);
    }

    @Override
    public @NotNull RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
        return RecipeSerializerRegistry.CHISEL_TABLE_SERIALIZER.get();
    }

    @Override
    public @NotNull RecipeType<? extends Recipe<RecipeInput>> getType() {
        return RecipeTypeRegistry.CHISEL_TABLE.get();
    }

    private static boolean compareColors(List<Ingredient> recipeColors, List<ItemStack> usedColors) {
        if (recipeColors.size() != usedColors.size()) return false;
        List<ItemStack> usedColorsReverse = new ArrayList<>(usedColors);
        Collections.reverse(usedColorsReverse);
        boolean fwd = true, rvs = true;
        for (int i = 0; i < recipeColors.size(); i++) {
            fwd = recipeColors.get(i).test(usedColors.get(i)) && fwd;
            rvs = recipeColors.get(i).test(usedColorsReverse.get(i)) && rvs;
        }
        return fwd || rvs;
    }

    public enum Serializer implements RecipeSerializer<ChiselTableRecipe> {
        INSTANCE;

        public static final MapCodec<ChiselTableRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(ChiselTableRecipe::getGroup),
                Ingredient.CODEC.fieldOf("material").forGetter(ChiselTableRecipe::getMaterial),
                Ingredient.CODEC.fieldOf("template").forGetter(ChiselTableRecipe::getTemplate),
                Ingredient.CODEC.listOf().fieldOf("colors").forGetter(ChiselTableRecipe::getColors),
                ItemStack.CODEC.fieldOf("result").forGetter(ChiselTableRecipe::getResult)
        ).apply(i, ChiselTableRecipe::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, ChiselTableRecipe> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8, ChiselTableRecipe::getGroup,
                        Ingredient.CONTENTS_STREAM_CODEC, ChiselTableRecipe::getMaterial,
                        Ingredient.CONTENTS_STREAM_CODEC, ChiselTableRecipe::getTemplate,
                        ByteBufCodecs.<RegistryFriendlyByteBuf, Ingredient>list().apply(Ingredient.CONTENTS_STREAM_CODEC), ChiselTableRecipe::getColors,
                        ItemStack.STREAM_CODEC, ChiselTableRecipe::getResult,
                        ChiselTableRecipe::new
                );

        @Override
        public @NotNull MapCodec<ChiselTableRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, ChiselTableRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }

}
