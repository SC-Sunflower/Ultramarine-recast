package com.voxelutopia.ultramarine.data.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voxelutopia.ultramarine.data.registry.RecipeSerializerRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import net.minecraft.core.HolderLookup;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class ChiselTableRecipe implements Recipe<Container> {
    protected final String group;
    protected final Ingredient material;
    protected final Ingredient template;
    protected final List<Ingredient> colors;
    protected final ItemStack result;

    public ChiselTableRecipe(String pGroup, Ingredient material, Ingredient template, List<Ingredient> colors, ItemStack pResult) {
        this.group = pGroup;
        this.material = material;
        this.template = template;
        this.colors = new ArrayList<>(colors);
        this.result = pResult;
    }

    @Override
    public boolean matches(Container pContainer, Level pLevel) {
        ItemStack usedMaterial = pContainer.getItem(0);
        ItemStack usedTemplate = pContainer.getItem(1);
        List<ItemStack> usedColors = Arrays.asList(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);
        int i = 0;

        for (int j = 2; j < pContainer.getContainerSize(); j++) {
            usedColors.set(i, pContainer.getItem(j));
            i++;
        }

        usedColors = usedColors.stream().filter(item -> !item.isEmpty()).collect(Collectors.toList());
        return this.material.test(usedMaterial) && this.template.test(usedTemplate) && compareColors(this.colors, usedColors);
    }

    @Override
    public ItemStack assemble(Container pContainer, HolderLookup.Provider registryAccess) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    public ItemStack getResultStack() {
        return this.result.copy();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registryAccess) {
        return this.result.copy();
    }

    public Ingredient getMaterial() {
        return this.material;
    }

    public Ingredient getTemplate() {
        return this.template;
    }

    public List<Ingredient> getColors() {
        return this.colors;
    }

    @Override
    public String getGroup() { return this.group; }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializerRegistry.CHISEL_TABLE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeTypeRegistry.CHISEL_TABLE.get();
    }

    private static boolean compareColors(List<Ingredient> recipeColors, List<ItemStack> usedColors) {
        if (recipeColors.size() != usedColors.size()) {
            return false;
        }

        List<ItemStack> usedColorsReverse = new ArrayList<>(usedColors);
        Collections.reverse(usedColorsReverse);
        boolean fwd = true;
        boolean rvs = true;

        for (int i = 0; i < recipeColors.size(); i++) {
            fwd = recipeColors.get(i).test(usedColors.get(i)) && fwd;
            rvs = recipeColors.get(i).test(usedColorsReverse.get(i)) && rvs;
        }

        return fwd || rvs;
    }

    public static class Serializer implements RecipeSerializer<ChiselTableRecipe> {
        public static final ChiselTableRecipe.Serializer INSTANCE = new ChiselTableRecipe.Serializer();
        public static final MapCodec<ChiselTableRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(ChiselTableRecipe::getGroup),
                Ingredient.CODEC.fieldOf("material").forGetter(ChiselTableRecipe::getMaterial),
                Ingredient.CODEC.fieldOf("template").forGetter(ChiselTableRecipe::getTemplate),
                Ingredient.CODEC.listOf().fieldOf("colors").forGetter(ChiselTableRecipe::getColors),
                ItemStack.CODEC.fieldOf("result").forGetter(ChiselTableRecipe::getResultStack)
            ).apply(i, ChiselTableRecipe::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, ChiselTableRecipe> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, ChiselTableRecipe::getGroup,
                Ingredient.CONTENTS_STREAM_CODEC, ChiselTableRecipe::getMaterial,
                Ingredient.CONTENTS_STREAM_CODEC, ChiselTableRecipe::getTemplate,
                ByteBufCodecs.<RegistryFriendlyByteBuf, Ingredient>list().apply(Ingredient.CONTENTS_STREAM_CODEC), ChiselTableRecipe::getColors,
                ItemStack.STREAM_CODEC, ChiselTableRecipe::getResultStack,
                ChiselTableRecipe::new);

        protected Serializer() {
        }

        @Override
        public MapCodec<ChiselTableRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ChiselTableRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }

}
