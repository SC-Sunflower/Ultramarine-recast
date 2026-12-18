package com.voxelutopia.ultramarine.data.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import com.voxelutopia.ultramarine.data.registry.RecipeSerializerRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.level.Level;

public class WoodworkingRecipe extends SingleItemRecipe {
    static ItemStack parseResult(JsonObject json) {
        String itemId = GsonHelper.getAsString(json, "result");
        int count = GsonHelper.getAsInt(json, "count", 1);
        ResourceLocation resultId = ResourceLocation.tryParse(itemId);
        if (resultId == null) throw new JsonSyntaxException("Invalid result item id: " + itemId);
        ItemStack result = new ItemStack(BuiltInRegistries.ITEM.get(resultId), count);
        if (result.isEmpty()) throw new JsonSyntaxException("Unknown result item: " + itemId);
        return result;
    }
    protected final Ingredient ingredient;
    protected final ItemStack result;

    public WoodworkingRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(RecipeTypeRegistry.WOODWORKING.get(), RecipeSerializerRegistry.WOODWORKING_SERIALIZER.get(),
                group, ingredient, result);
        this.ingredient = ingredient;
        this.result = result;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return this.ingredient.test(container.getItem(0));
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public Ingredient getIngredient() {
        return this.ingredient;
    }

    public ItemStack getResultStack() {
        return this.result.copy();
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return this.result.copy();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeTypeRegistry.WOODWORKING.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializerRegistry.WOODWORKING_SERIALIZER.get();
    }

    public static final class Serializer implements RecipeSerializer<WoodworkingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        private static final MapCodec<WoodworkingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(WoodworkingRecipe::getGroup),
                Ingredient.CODEC.fieldOf("ingredient").forGetter(WoodworkingRecipe::getIngredient),
                RecipeStackCodecs.RESULT.fieldOf("result").forGetter(WoodworkingRecipe::getResultStack)
        ).apply(instance, WoodworkingRecipe::new));

        @Override
        public Codec<WoodworkingRecipe> codec() {
            return CODEC.codec();
        }

        @Override
        public WoodworkingRecipe fromNetwork(FriendlyByteBuf buffer) {
            String group = buffer.readUtf();
            Ingredient ingredient = Ingredient.fromNetwork(buffer);
            ItemStack result = buffer.readItem();
            return new WoodworkingRecipe(group, ingredient, result);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, WoodworkingRecipe recipe) {
            buffer.writeUtf(recipe.getGroup());
            recipe.ingredient.toNetwork(buffer);
            buffer.writeItem(recipe.result);
        }
    }
}
