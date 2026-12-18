package com.voxelutopia.ultramarine.world.block.menu;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class WoodworkingMenuSession {
    private long revision;
    public long nextRevision() {
        return ++this.revision;
    }

    public static boolean accepts(int expectedMenuId, int receivedMenuId, long receivedRevision, long currentRevision) {
        return expectedMenuId == receivedMenuId && receivedRevision > currentRevision;
    }

    public static boolean matchesPreview(ItemStack expected, ItemStack preview) {
        return expected.getCount() == preview.getCount()
                && ItemStack.isSameItemSameComponents(expected, preview);
    }

    public static <T> List<T> retainClientCandidatesOnInputSync(boolean clientSide, List<T> currentCandidates) {
        return clientSide ? currentCandidates : List.of();
    }
}
