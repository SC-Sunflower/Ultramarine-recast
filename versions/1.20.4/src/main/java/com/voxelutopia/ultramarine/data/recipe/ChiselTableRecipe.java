package com.voxelutopia.ultramarine.data.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voxelutopia.ultramarine.data.registry.RecipeSerializerRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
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

    public ChiselTableRecipe(String group, Ingredient material, Ingredient template,
                             List<Ingredient> colors, ItemStack result) {
        this.group = group;
        this.material = material;
        this.template = template;
        this.colors = new ArrayList<>(colors);
        this.result = result;
    }

    @Override
    public boolean matches(Container container, Level level) {
        ItemStack usedMaterial = container.getItem(0);
        ItemStack usedTemplate = container.getItem(1);
        List<ItemStack> usedColors = new ArrayList<>();
        for (int slot = 2; slot < container.getContainerSize(); slot++) {
            ItemStack color = container.getItem(slot);
            if (!color.isEmpty()) usedColors.add(color);
        }
        return this.material.test(usedMaterial) && this.template.test(usedTemplate)
                && compareColors(this.colors, usedColors);
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) { return true; }

    public ItemStack getResultStack() { return this.result.copy(); }
    @Override public ItemStack getResultItem(RegistryAccess registryAccess) { return this.result.copy(); }
    public Ingredient getMaterial() { return this.material; }
    public Ingredient getTemplate() { return this.template; }
    public List<Ingredient> getColors() { return this.colors; }
    public String getGroup() { return this.group; }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializerRegistry.CHISEL_TABLE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() { return RecipeTypeRegistry.CHISEL_TABLE.get(); }

    private static boolean compareColors(List<Ingredient> recipeColors, List<ItemStack> usedColors) {
        if (recipeColors.size() != usedColors.size()) return false;
        List<ItemStack> reversed = new ArrayList<>(usedColors);
        Collections.reverse(reversed);
        boolean forwardMatch = true;
        boolean reverseMatch = true;
        for (int i = 0; i < recipeColors.size(); i++) {
            forwardMatch &= recipeColors.get(i).test(usedColors.get(i));
            reverseMatch &= recipeColors.get(i).test(reversed.get(i));
        }
        return forwardMatch || reverseMatch;
    }

    public static final class Serializer implements RecipeSerializer<ChiselTableRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        private static final Codec<List<Ingredient>> COLORS = Ingredient.CODEC.listOf()
                .xmap(ArrayList::new, List::copyOf);
        private static final MapCodec<ChiselTableRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(ChiselTableRecipe::getGroup),
                Ingredient.CODEC.fieldOf("material").forGetter(ChiselTableRecipe::getMaterial),
                Ingredient.CODEC.fieldOf("template").forGetter(ChiselTableRecipe::getTemplate),
                COLORS.fieldOf("colors").forGetter(ChiselTableRecipe::getColors),
                RecipeStackCodecs.RESULT.fieldOf("result").forGetter(ChiselTableRecipe::getResultStack)
        ).apply(instance, ChiselTableRecipe::new));

        @Override public Codec<ChiselTableRecipe> codec() { return CODEC.codec(); }

        @Override
        public ChiselTableRecipe fromNetwork(FriendlyByteBuf buffer) {
            String group = buffer.readUtf();
            Ingredient material = Ingredient.fromNetwork(buffer);
            Ingredient template = Ingredient.fromNetwork(buffer);
            int colorCount = buffer.readVarInt();
            List<Ingredient> colors = new ArrayList<>(colorCount);
            for (int i = 0; i < colorCount; i++) colors.add(Ingredient.fromNetwork(buffer));
            return new ChiselTableRecipe(group, material, template, colors, buffer.readItem());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ChiselTableRecipe recipe) {
            buffer.writeUtf(recipe.group);
            recipe.material.toNetwork(buffer);
            recipe.template.toNetwork(buffer);
            buffer.writeVarInt(recipe.colors.size());
            for (Ingredient color : recipe.colors) color.toNetwork(buffer);
            buffer.writeItem(recipe.result);
        }
    }
}
