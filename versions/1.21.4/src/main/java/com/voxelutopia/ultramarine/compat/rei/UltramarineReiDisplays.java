package com.voxelutopia.ultramarine.compat.rei;

import java.util.List;
import java.util.function.BiFunction;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;

public final class UltramarineReiDisplays {
    private UltramarineReiDisplays() {
    }

    private static <D extends BasicDisplay> MapCodec<D> codec(BiFunction<List<EntryIngredient>, List<EntryIngredient>, D> constructor) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                EntryIngredient.codec().listOf().fieldOf("inputs").forGetter(Display::getInputEntries),
                EntryIngredient.codec().listOf().fieldOf("outputs").forGetter(Display::getOutputEntries)
        ).apply(instance, constructor));
    }

    private static <D extends BasicDisplay> StreamCodec<RegistryFriendlyByteBuf, D> streamCodec(BiFunction<List<EntryIngredient>, List<EntryIngredient>, D> constructor) {
        StreamCodec<RegistryFriendlyByteBuf, List<EntryIngredient>> ingredients = EntryIngredient.streamCodec().apply(ByteBufCodecs.list());
        return StreamCodec.composite(ingredients, Display::getInputEntries, ingredients, Display::getOutputEntries, constructor);
    }

    public static class Woodworking extends BasicDisplay {
        private static final DisplaySerializer<Woodworking> SERIALIZER = DisplaySerializer.of(codec(Woodworking::new), streamCodec(Woodworking::new));
        public Woodworking(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
            super(inputs, outputs);
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return UltramarineReiCategories.WOODWORKING;
        }

        @Override
        public DisplaySerializer<Woodworking> getSerializer() {
            return SERIALIZER;
        }

        static DisplaySerializer<Woodworking> serializer() {
            return SERIALIZER;
        }
    }

    public static class ChiselTable extends BasicDisplay {
        private static final DisplaySerializer<ChiselTable> SERIALIZER = DisplaySerializer.of(codec(ChiselTable::new), streamCodec(ChiselTable::new));
        public ChiselTable(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
            super(inputs, outputs);
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return UltramarineReiCategories.CHISEL_TABLE;
        }

        @Override
        public DisplaySerializer<ChiselTable> getSerializer() {
            return SERIALIZER;
        }

        static DisplaySerializer<ChiselTable> serializer() {
            return SERIALIZER;
        }
    }

    public static class CompositeSmelting extends BasicDisplay {
        private static final DisplaySerializer<CompositeSmelting> SERIALIZER = DisplaySerializer.of(codec(CompositeSmelting::new), streamCodec(CompositeSmelting::new));
        public CompositeSmelting(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
            super(inputs, outputs);
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return UltramarineReiCategories.COMPOSITE_SMELTING;
        }

        @Override
        public DisplaySerializer<CompositeSmelting> getSerializer() {
            return SERIALIZER;
        }

        static DisplaySerializer<CompositeSmelting> serializer() {
            return SERIALIZER;
        }
    }

    public static class TravellingMerchant extends BasicDisplay {
        private static final DisplaySerializer<TravellingMerchant> SERIALIZER = DisplaySerializer.of(codec(TravellingMerchant::new), streamCodec(TravellingMerchant::new));
        public TravellingMerchant(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
            super(inputs, outputs);
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return UltramarineReiCategories.TRAVELLING_MERCHANT;
        }

        @Override
        public DisplaySerializer<TravellingMerchant> getSerializer() {
            return SERIALIZER;
        }

        static DisplaySerializer<TravellingMerchant> serializer() {
            return SERIALIZER;
        }
    }
}
