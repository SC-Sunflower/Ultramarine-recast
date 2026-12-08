package com.voxelutopia.ultramarine.compat.rei;

import java.util.List;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;

public final class UltramarineReiDisplays {
    private UltramarineReiDisplays() {
    }

    public static class Woodworking extends BasicDisplay {
        public Woodworking(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
            super(inputs, outputs);
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return UltramarineReiCategories.WOODWORKING;
        }

        @Override
        public DisplaySerializer<? extends Display> getSerializer() {
            return null;
        }
    }

    public static class ChiselTable extends BasicDisplay {
        public ChiselTable(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
            super(inputs, outputs);
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return UltramarineReiCategories.CHISEL_TABLE;
        }

        @Override
        public DisplaySerializer<? extends Display> getSerializer() {
            return null;
        }
    }

    public static class CompositeSmelting extends BasicDisplay {
        public CompositeSmelting(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
            super(inputs, outputs);
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return UltramarineReiCategories.COMPOSITE_SMELTING;
        }

        @Override
        public DisplaySerializer<? extends Display> getSerializer() {
            return null;
        }
    }

    public static class TravellingMerchant extends BasicDisplay {
        public TravellingMerchant(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
            super(inputs, outputs);
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return UltramarineReiCategories.TRAVELLING_MERCHANT;
        }

        @Override
        public DisplaySerializer<? extends Display> getSerializer() {
            return null;
        }
    }
}
