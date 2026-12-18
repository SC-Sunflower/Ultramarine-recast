package com.voxelutopia.ultramarine.compat.rei;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public final class UltramarineReiDisplays {
    private static final MapCodec<Payload> PAYLOAD_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
           EntryIngredient.codec().listOf().fieldOf("inputs").forGetter(Payload::inputs),
           EntryIngredient.codec().listOf().fieldOf("outputs").forGetter(Payload::outputs)
    ).apply(instance, Payload::new));
    private static final StreamCodec<RegistryFriendlyByteBuf, Payload> PAYLOAD_STREAM_CODEC = StreamCodec.composite(
           ByteBufCodecs.<RegistryFriendlyByteBuf, EntryIngredient>list().apply(EntryIngredient.streamCodec()), Payload::inputs,
           ByteBufCodecs.<RegistryFriendlyByteBuf, EntryIngredient>list().apply(EntryIngredient.streamCodec()), Payload::outputs,
           Payload::new);

    private UltramarineReiDisplays() {
    }

    private record Payload(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
    }

    public static class Woodworking extends BasicDisplay {
        public static final DisplaySerializer<Woodworking> SERIALIZER = DisplaySerializer.of(
              PAYLOAD_CODEC.xmap(payload -> new Woodworking(payload.inputs(), payload.outputs()), display -> new Payload(display.getInputEntries(), display.getOutputEntries())),
              PAYLOAD_STREAM_CODEC.map(payload -> new Woodworking(payload.inputs(), payload.outputs()), display -> new Payload(display.getInputEntries(), display.getOutputEntries())));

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
    }

    public static class ChiselTable extends BasicDisplay {
        public static final DisplaySerializer<ChiselTable> SERIALIZER = DisplaySerializer.of(
              PAYLOAD_CODEC.xmap(payload -> new ChiselTable(payload.inputs(), payload.outputs()), display -> new Payload(display.getInputEntries(), display.getOutputEntries())),
              PAYLOAD_STREAM_CODEC.map(payload -> new ChiselTable(payload.inputs(), payload.outputs()), display -> new Payload(display.getInputEntries(), display.getOutputEntries())));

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
    }

    public static class CompositeSmelting extends BasicDisplay {
        public static final DisplaySerializer<CompositeSmelting> SERIALIZER = DisplaySerializer.of(
              PAYLOAD_CODEC.xmap(payload -> new CompositeSmelting(payload.inputs(), payload.outputs()), display -> new Payload(display.getInputEntries(), display.getOutputEntries())),
              PAYLOAD_STREAM_CODEC.map(payload -> new CompositeSmelting(payload.inputs(), payload.outputs()), display -> new Payload(display.getInputEntries(), display.getOutputEntries())));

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
    }

    public static class TravellingMerchant extends BasicDisplay {
        public static final DisplaySerializer<TravellingMerchant> SERIALIZER = DisplaySerializer.of(
              PAYLOAD_CODEC.xmap(payload -> new TravellingMerchant(payload.inputs(), payload.outputs()), display -> new Payload(display.getInputEntries(), display.getOutputEntries())),
              PAYLOAD_STREAM_CODEC.map(payload -> new TravellingMerchant(payload.inputs(), payload.outputs()), display -> new Payload(display.getInputEntries(), display.getOutputEntries())));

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
    }
}
