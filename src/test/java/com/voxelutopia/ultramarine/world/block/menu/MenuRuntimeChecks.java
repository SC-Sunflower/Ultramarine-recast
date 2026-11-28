package com.voxelutopia.ultramarine.world.block.menu;

import com.mojang.authlib.GameProfile;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import java.util.OptionalInt;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Exercises actual menu slots on an isolated server with a transient player. */
public final class MenuRuntimeChecks {
   private static int checks;

   public static int run(ServerLevel level) {
      checks = 0;
      int[] dropped = new int[2];
      Player player = new Player(level, BlockPos.ZERO, 0, new GameProfile(UUID.fromString("273ba160-0372-4b3d-8206-a1765821feda"), "RuntimeFixture")) {
         @Override public boolean isSpectator() { return false; }
         @Override public boolean isCreative() { return false; }
         @Override public OptionalInt openMenu(MenuProvider menu) { return OptionalInt.empty(); }
         @Override public ItemEntity drop(ItemStack stack, boolean randomThrow) {
            if (stack.is(ItemRegistry.BAMBOO_MAT)) dropped[0] += stack.getCount();
            if (stack.is(ItemRegistry.BAMBOO_MAT_SLAB)) dropped[1] += stack.getCount();
            return super.drop(stack, randomThrow);
         }
      };
      BlockPos pos = new BlockPos(5, 100, 0);
      level.setBlockAndUpdate(pos, BlockRegistry.WOODWORKING_WORKBENCH.defaultBlockState());
      WoodworkingWorkbenchMenu menu = new WoodworkingWorkbenchMenu(1, player.getInventory(), ContainerLevelAccess.create(level, pos));
      menu.getSlot(0).set(new ItemStack(ItemRegistry.BAMBOO_MAT, 3));
      require(menu.getNumRecipes() > 0, "woodworking matches actual input");
      int chosen = -1;
      for (int i = 0; i < menu.getNumRecipes(); i++) {
         if (menu.getRecipes().get(i).getResultItem(level.registryAccess()).is(ItemRegistry.BAMBOO_MAT_SLAB)) chosen = i;
      }
      require(chosen >= 0, "multi-output woodworking recipe exists");
      menu.clickMenuButton(player, chosen);
      require(menu.getSlot(1).getItem().getCount() == 2, "preview is two slabs");
      for (int i = 0; i < 36; i++) player.getInventory().setItem(i, new ItemStack(Items.STONE, 64));
      player.getInventory().setItem(0, new ItemStack(ItemRegistry.BAMBOO_MAT_SLAB, 63));
      require(menu.quickMoveStack(player, 1).isEmpty(), "one free capacity rejects two-output shift");
      require(menu.getSlot(0).getItem().getCount() == 3 && player.getInventory().getItem(0).getCount() == 63, "rejected shift consumes nothing");
      player.getInventory().setItem(1, ItemStack.EMPTY);
      require(menu.quickMoveStack(player, 1).getCount() == 2, "shift returns complete recipe result");
      require(menu.getSlot(0).getItem().getCount() == 2 && count(player, ItemRegistry.BAMBOO_MAT_SLAB) == 65, "shift consumes exactly one and delivers two");
      player.getInventory().clearContent();
      // Use the real click path. ResultContainer.removeItem returns the entire
      // crafting result, even when a right click requests half of its count.
      menu.clicked(1, 1, ClickType.PICKUP, player);
      require(menu.getCarried().getCount() == 2 && count(player, ItemRegistry.BAMBOO_MAT_SLAB) == 0, "right click delivers one complete recipe");
      require(menu.getSlot(0).getItem().getCount() == 1, "right click consumes one input");
      menu.setCarried(new ItemStack(ItemRegistry.BAMBOO_MAT_SLAB, 63));
      menu.clicked(1, 0, ClickType.PICKUP, player);
      int delivered = menu.getCarried().getCount() + count(player, ItemRegistry.BAMBOO_MAT_SLAB);
      int inputLeft = menu.getSlot(0).getItem().getCount();
      require(menu.getCarried().getCount() <= 64 && delivered == 63 + (1 - inputLeft) * 2,
         "near-full cursor preserves quantity and max stack: delivered=" + delivered + ", input=" + inputLeft);
      menu.setCarried(ItemStack.EMPTY);
      player.getInventory().clearContent();
      menu.getSlot(0).set(new ItemStack(ItemRegistry.BAMBOO_MAT));
      // Vanilla clearContainer returns inventory only for ServerPlayer; this
      // transient Player exercises its real death/drop branch instead.
      player.setHealth(0.0F);
      menu.removed(player);
      require(dropped[0] == 1 && dropped[1] == 0 && menu.getSlot(0).getItem().isEmpty(), "death close drops only actual input, no preview");
      return checks;
   }

   private static int count(Player player, net.minecraft.world.item.Item item) {
      int total = 0;
      for (int i = 0; i < 36; i++) if (player.getInventory().getItem(i).is(item)) total += player.getInventory().getItem(i).getCount();
      return total;
   }

   private static void require(boolean ok, String message) {
      checks++;
      if (!ok) throw new AssertionError(message);
   }
}
