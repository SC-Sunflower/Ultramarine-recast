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
import net.minecraft.world.item.ItemStackTemplate;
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
    // Resolve result stacks after the registry has bound default item components.
    private final ItemStackTemplate result;

    public ChiselTableRecipe(String pGroup, Ingredient material, Ingredient template, List<Ingredient> colors, ItemStack pResult) {
        this(pGroup, material, template, colors, ItemStackTemplate.fromNonEmptyStack(pResult));
    }

    private ChiselTableRecipe(String pGroup, Ingredient material, Ingredient template, List<Ingredient> colors, ItemStackTemplate pResult) {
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
    public @NotNull ItemStack assemble(@NotNull RecipeInput pContainer) {
        return getResult();
    }

    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    public String getGroup() { return group; }

    @Override
    public String group() { return group; }

    @Override
    public boolean showNotification() { return true; }

    @Override
    public PlacementInfo placementInfo() {
        List<Ingredient> inputs = new ArrayList<>(List.of(material, template));
        inputs.addAll(colors);
        return PlacementInfo.create(inputs);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.CRAFTING_MISC; }

    public ItemStack getResultStack() { return getResult(); }

    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registryAccess) {
        return getResult();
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
        return result.create();
    }

    @Override
    public @NotNull RecipeSerializer<ChiselTableRecipe> getSerializer() {
        return RecipeSerializerRegistry.CHISEL_TABLE_SERIALIZER.get();
    }

    @Override
    public @NotNull RecipeType<ChiselTableRecipe> getType() {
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

    public static final class Serializer {

        public static final MapCodec<ChiselTableRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(ChiselTableRecipe::getGroup),
                Ingredient.CODEC.fieldOf("material").forGetter(ChiselTableRecipe::getMaterial),
                Ingredient.CODEC.fieldOf("template").forGetter(ChiselTableRecipe::getTemplate),
                Ingredient.CODEC.listOf().fieldOf("colors").forGetter(ChiselTableRecipe::getColors),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result)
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

        public static final RecipeSerializer<ChiselTableRecipe> INSTANCE = new RecipeSerializer<>(CODEC, STREAM_CODEC);
    }

}
