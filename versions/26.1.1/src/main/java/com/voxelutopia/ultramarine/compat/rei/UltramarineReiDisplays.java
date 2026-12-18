package com.voxelutopia.ultramarine.compat.rei;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public final class UltramarineReiDisplays {
    private UltramarineReiDisplays() {
    }

    public static final class RecipeDisplay extends BasicDisplay {
        private final String categoryPath;

        public RecipeDisplay(String categoryPath, List<EntryIngredient> inputs,
                             List<EntryIngredient> outputs, Optional<Identifier> location) {
            super(inputs, outputs, location);
            this.categoryPath = categoryPath;
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return CategoryIdentifier.of("ultramarine", categoryPath);
        }

        @Override
        public DisplaySerializer<RecipeDisplay> getSerializer() {
            return SERIALIZER;
        }

        public static final MapCodec<RecipeDisplay> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.fieldOf("category").forGetter(display -> display.categoryPath),
                EntryIngredient.codec().listOf().fieldOf("inputs").forGetter(RecipeDisplay::getInputEntries),
                EntryIngredient.codec().listOf().fieldOf("outputs").forGetter(RecipeDisplay::getOutputEntries),
                Identifier.CODEC.optionalFieldOf("location").forGetter(RecipeDisplay::getDisplayLocation)
        ).apply(instance, RecipeDisplay::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, RecipeDisplay> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, display -> display.categoryPath,
                EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), RecipeDisplay::getInputEntries,
                EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), RecipeDisplay::getOutputEntries,
                Identifier.STREAM_CODEC.apply(ByteBufCodecs::optional), RecipeDisplay::getDisplayLocation,
                RecipeDisplay::new
        );

        public static final DisplaySerializer<RecipeDisplay> SERIALIZER = DisplaySerializer.of(CODEC, STREAM_CODEC, false);
    }
}
