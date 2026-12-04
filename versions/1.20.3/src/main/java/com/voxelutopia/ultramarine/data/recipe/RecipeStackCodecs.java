package com.voxelutopia.ultramarine.data.recipe;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

final class RecipeStackCodecs {
    private static final Codec<ItemStack> OBJECT = RecordCodecBuilder.<ItemStack>create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("item").forGetter(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem())),
            Codec.INT.optionalFieldOf("count", 1).forGetter(ItemStack::getCount)
    ).apply(instance, RecipeStackCodecs::createStack));

    static final Codec<ItemStack> RESULT = Codec.either(ResourceLocation.CODEC, OBJECT)
            .xmap(RecipeStackCodecs::toStack, RecipeStackCodecs::toEncoded);

    private RecipeStackCodecs() {
    }

    private static ItemStack toStack(Either<ResourceLocation, ItemStack> encoded) {
        return encoded.map(id -> createStack(id, 1), ItemStack::copy);
    }

    private static Either<ResourceLocation, ItemStack> toEncoded(ItemStack stack) {
        return stack.getCount() == 1
                ? Either.left(BuiltInRegistries.ITEM.getKey(stack.getItem()))
                : Either.right(stack);
    }

    private static ItemStack createStack(ResourceLocation itemId, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(itemId), count);
    }
}
