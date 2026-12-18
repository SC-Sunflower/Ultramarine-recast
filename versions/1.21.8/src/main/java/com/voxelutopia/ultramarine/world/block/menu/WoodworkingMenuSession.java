package com.voxelutopia.ultramarine.world.block.menu;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public final class WoodworkingMenuSession {
    private long revision;

    public long nextRevision() {
        return ++this.revision;
    }

    public static boolean accepts(int expectedMenuId, int receivedMenuId, long receivedRevision, long currentRevision) {
        return expectedMenuId == receivedMenuId && receivedRevision > currentRevision;
    }

    public static <T> List<T> retainClientCandidatesOnInputSync(boolean clientSide, List<T> currentCandidates) {
        return clientSide ? currentCandidates : List.of();
    }

    public static boolean matchesInput(ItemStack expected, ItemStack actual) {
        return ItemStack.isSameItemSameComponents(expected, actual);
    }

    public static boolean shouldQuickMoveInput(List<Ingredient> inputs, ItemStack stack) {
        return inputs.stream().anyMatch(ingredient -> ingredient.test(stack));
    }

    public static boolean matchesPreview(ItemStack expected, ItemStack preview) {
        return expected.getCount() == preview.getCount() && ItemStack.isSameItemSameComponents(expected, preview);
    }
}
