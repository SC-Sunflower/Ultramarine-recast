package com.voxelutopia.ultramarine.world.block.menu;

/** Identifies recipe-list updates belonging to one open woodworking menu. */
public final class WoodworkingMenuSession {
   private long revision;

   public long nextRevision() {
      return ++this.revision;
   }

   public static boolean accepts(int expectedMenuId, int receivedMenuId, long receivedRevision, long currentRevision) {
      return expectedMenuId == receivedMenuId && receivedRevision > currentRevision;
   }

   public static boolean matchesPreview(net.minecraft.world.item.ItemStack expected, net.minecraft.world.item.ItemStack preview) {
      return expected.getCount() == preview.getCount()
            && net.minecraft.world.item.ItemStack.isSameItemSameComponents(expected, preview);
   }
}
