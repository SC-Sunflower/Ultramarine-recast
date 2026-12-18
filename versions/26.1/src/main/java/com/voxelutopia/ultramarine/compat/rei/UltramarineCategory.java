package com.voxelutopia.ultramarine.compat.rei;

import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public class UltramarineCategory<T extends BasicDisplay> implements DisplayCategory<T> {
    private final CategoryIdentifier<T> identifier;
    private final Component title;
    private final Renderer icon;

    public UltramarineCategory(CategoryIdentifier<T> identifier, Component title, ItemStack icon) {
        this.identifier = identifier;
        this.title = title;
        this.icon = EntryStacks.of(icon);
    }

    @Override
    public CategoryIdentifier<? extends T> getCategoryIdentifier() {
        return this.identifier;
    }

    @Override
    public Component getTitle() {
        return this.title;
    }

    @Override
    public Renderer getIcon() {
        return this.icon;
    }

    @Override
    public List<Widget> setupDisplay(T display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));
        List<me.shedaniel.rei.api.common.entry.EntryIngredient> inputs = display.getInputEntries();
        int inputSlots = Math.max(1, inputs.size());
        int rows = (inputSlots + 3) / 4;
        int slotX = bounds.x + 6;
        int slotY = bounds.y + 8;
        for (int i = 0; i < inputs.size(); i++) {
            int x = slotX + (i % 4) * 20;
            int y = slotY + (i / 4) * 20;
            widgets.add(Widgets.createSlot(new Point(x, y)).entries(inputs.get(i)).markInput());
        }
        int outputX = bounds.x + bounds.width - 30;
        int outputY = bounds.y + Math.max(8, (rows - 1) * 20 + 8);
        widgets.add(Widgets.createArrow(new Point(bounds.x + 90, outputY)));
        for (int i = 0; i < display.getOutputEntries().size(); i++) {
            widgets.add(Widgets.createSlot(new Point(outputX, outputY)).entries(display.getOutputEntries().get(i)).markOutput());
            outputY += 20;
        }
        return widgets;
    }

    @Override
    public int getDisplayHeight() {
        return 92;
    }
}
