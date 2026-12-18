package com.voxelutopia.ultramarine.compat.rei;

import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import net.minecraft.network.chat.Component;

public final class UltramarineReiCategories {
    public static final CategoryIdentifier<UltramarineReiDisplays.Woodworking> WOODWORKING =
            CategoryIdentifier.of("ultramarine", "woodworking");
    public static final CategoryIdentifier<UltramarineReiDisplays.ChiselTable> CHISEL_TABLE =
            CategoryIdentifier.of("ultramarine", "chisel_table");
    public static final CategoryIdentifier<UltramarineReiDisplays.CompositeSmelting> COMPOSITE_SMELTING =
            CategoryIdentifier.of("ultramarine", "composite_smelting");
    public static final CategoryIdentifier<UltramarineReiDisplays.TravellingMerchant> TRAVELLING_MERCHANT =
            CategoryIdentifier.of("ultramarine", "travelling_merchant");

    public static final Component WOODWORKING_TITLE = Component.translatable("gui.jei.category.woodworking");
    public static final Component CHISEL_TABLE_TITLE = Component.translatable("gui.jei.category.chisel_table");
    public static final Component COMPOSITE_SMELTING_TITLE = Component.translatable("gui.jei.category.composite_smelting");
    public static final Component TRAVELLING_MERCHANT_TITLE = Component.translatable("gui.jei.category.travelling_merchant");

    private UltramarineReiCategories() {
    }
}
