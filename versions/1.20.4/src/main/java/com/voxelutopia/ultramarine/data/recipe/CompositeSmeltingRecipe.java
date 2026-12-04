package com.voxelutopia.ultramarine.data.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voxelutopia.ultramarine.data.registry.RecipeSerializerRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class CompositeSmeltingRecipe implements Recipe<Container> {
    protected final String group;
    protected final Ingredient primaryIngredient;
    protected final Ingredient secondaryIngredient;
    protected final ItemStack result;
    protected final float experience;
    protected final int cookingTime;

    public CompositeSmeltingRecipe(String group, Ingredient primaryIngredient, Ingredient secondaryIngredient,
                                   ItemStack result, float experience, int cookingTime) {
        this.group = group;
        this.primaryIngredient = primaryIngredient;
        this.secondaryIngredient = secondaryIngredient;
        this.result = result;
        this.experience = experience;
        this.cookingTime = cookingTime;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return (this.primaryIngredient.test(container.getItem(0)) && this.secondaryIngredient.test(container.getItem(1)))
                || (this.primaryIngredient.test(container.getItem(1)) && this.secondaryIngredient.test(container.getItem(0)));
    }

    public boolean partialMatch(Container container, Level level) {
        return this.primaryIngredient.or(this.secondaryIngredient).test(container.getItem(0));
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public Ingredient getPrimaryIngredient() { return this.primaryIngredient; }
    public Ingredient getSecondaryIngredient() { return this.secondaryIngredient; }
    public ItemStack getResultStack() { return this.result.copy(); }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) { return this.result.copy(); }

    @Override
    public String getGroup() { return this.group; }
    public int getCookingTime() { return this.cookingTime; }
    public float getExp() { return this.experience; }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializerRegistry.COMPOSITE_SMELTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeTypeRegistry.COMPOSITE_SMELTING.get();
    }

    public static final class Serializer implements RecipeSerializer<CompositeSmeltingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        private static final MapCodec<CompositeSmeltingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(CompositeSmeltingRecipe::getGroup),
                Ingredient.CODEC.fieldOf("primary_ingredient").forGetter(CompositeSmeltingRecipe::getPrimaryIngredient),
                Ingredient.CODEC.fieldOf("secondary_ingredient").forGetter(CompositeSmeltingRecipe::getSecondaryIngredient),
                RecipeStackCodecs.RESULT.fieldOf("result").forGetter(CompositeSmeltingRecipe::getResultStack),
                Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(CompositeSmeltingRecipe::getExp),
                Codec.INT.optionalFieldOf("cookingtime", 200).forGetter(CompositeSmeltingRecipe::getCookingTime)
        ).apply(instance, CompositeSmeltingRecipe::new));

        @Override
        public Codec<CompositeSmeltingRecipe> codec() { return CODEC.codec(); }

        @Override
        public CompositeSmeltingRecipe fromNetwork(FriendlyByteBuf buffer) {
            return new CompositeSmeltingRecipe(buffer.readUtf(), Ingredient.fromNetwork(buffer),
                    Ingredient.fromNetwork(buffer), buffer.readItem(), buffer.readFloat(), buffer.readVarInt());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, CompositeSmeltingRecipe recipe) {
            buffer.writeUtf(recipe.group);
            recipe.primaryIngredient.toNetwork(buffer);
            recipe.secondaryIngredient.toNetwork(buffer);
            buffer.writeItem(recipe.result);
            buffer.writeFloat(recipe.experience);
            buffer.writeVarInt(recipe.cookingTime);
        }
    }
}
