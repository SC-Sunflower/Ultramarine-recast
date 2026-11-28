package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import com.voxelutopia.ultramarine.data.registry.RecipeTypeRegistry;
import com.voxelutopia.ultramarine.world.block.entity.BottleGourdBlockEntity;
import com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;

/** Opt-in integration checks for a newly created, disposable test world only. */
public final class WorldRuntimeChecks {
   private static final BlockPos KILN = new BlockPos(0, 100, 0);
   private static final BlockPos GOURD = new BlockPos(2, 100, 0);
   private static boolean restart;
   private static int ticks;
   private static int checks;

   public static void register() {
      ServerLifecycleEvents.SERVER_STARTED.register(server -> {
         ServerLevel level = server.overworld();
         tradeLifetime(level);
         require(!level.getRecipeManager().getAllRecipesFor(RecipeTypeRegistry.COMPOSITE_SMELTING).isEmpty(), "kiln recipes loaded");
         require(!level.getRecipeManager().getAllRecipesFor(RecipeTypeRegistry.WOODWORKING).isEmpty(), "woodworking recipes loaded");
         require(!level.getRecipeManager().getAllRecipesFor(RecipeTypeRegistry.CHISEL_TABLE).isEmpty(), "chisel recipes loaded");
         require(new ItemStack(ItemRegistry.CARVED_WOOL_TEMPLATE).is(com.voxelutopia.ultramarine.data.ModItemTags.CHISEL_TEMPLATES), "loaded tag accepts carved wool template");
         var carpetInput = net.minecraft.world.item.crafting.CraftingInput.of(2, 3, java.util.List.of(
            new ItemStack(Items.RED_WOOL), new ItemStack(ItemRegistry.CARVED_WOOL_TEMPLATE),
            new ItemStack(Items.YELLOW_DYE), new ItemStack(ItemRegistry.GOLD_DYE_POWDER), ItemStack.EMPTY, ItemStack.EMPTY));
         require(level.getRecipeManager().getRecipeFor(RecipeTypeRegistry.CHISEL_TABLE, carpetInput, level)
            .map(holder -> holder.value().assemble(carpetInput, level.registryAccess()).is(ItemRegistry.RED_CARVED_CARPET)).orElse(false),
            "loaded red carpet recipe accepts real wool, template and two colors");
         require(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getKey(com.voxelutopia.ultramarine.data.registry.SoundRegistry.WOODWORK).getNamespace().equals("ultramarine"), "registered woodworking sound uses mod namespace");
         require(net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getKey(com.voxelutopia.ultramarine.data.registry.CreativeTabRegistry.TOOLS).getPath().equals("tools_tab"), "book creative tab matches real registered key");
         restart = level.getBlockState(KILN).is(BlockRegistry.BRICK_KILN);
         if (restart) {
            BrickKilnBlockEntity kiln = (BrickKilnBlockEntity)level.getBlockEntity(KILN);
            require(kiln != null && kiln.getStackInSlot(3).is(ItemRegistry.BLACK_ROOF_TILE), "kiln result survives full server restart");
            BottleGourdBlockEntity gourd = (BottleGourdBlockEntity)level.getBlockEntity(GOURD);
            require(gourd != null && gourd.getCharges() == 2 && gourd.getPotion() == Potions.HEALING.value(), "gourd survives full server restart");
         } else {
            level.setBlockAndUpdate(KILN.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(GOURD.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(KILN, BlockRegistry.BRICK_KILN.defaultBlockState());
            level.setBlockAndUpdate(GOURD, BlockRegistry.BOTTLE_GOURD.defaultBlockState());
            BrickKilnBlockEntity kiln = (BrickKilnBlockEntity)level.getBlockEntity(KILN);
            require(kiln != null, "kiln block entity created in world");
            kiln.setStackInSlot(0, new ItemStack(ItemRegistry.UNFIRED_ROOF_TILE));
            kiln.setStackInSlot(1, new ItemStack(ItemRegistry.BLACK_DYE_POWDER));
            kiln.setStackInSlot(2, new ItemStack(Items.LAVA_BUCKET));
            BottleGourdBlockEntity gourd = (BottleGourdBlockEntity)level.getBlockEntity(GOURD);
            require(gourd != null && gourd.addPotionCharge(Potions.HEALING.value()) && gourd.addPotionCharge(Potions.HEALING.value()), "world gourd fill and update");
            for (int i = 0; i < 25; i++) BrickKilnBlockEntity.serverTick(level, KILN, level.getBlockState(KILN), kiln);
            require(kiln.getStackInSlot(3).is(ItemRegistry.BLACK_ROOF_TILE) && kiln.getStackInSlot(3).getCount() == 1, "live recipe kiln produces exact result");
            require(kiln.getStackInSlot(0).isEmpty() && kiln.getStackInSlot(1).isEmpty(), "live recipe consumes one each");
            require(kiln.getStackInSlot(2).is(Items.BUCKET), "lava fuel retains empty bucket");
         }
      });
      ServerTickEvents.END_SERVER_TICK.register(server -> {
         if (++ticks == 40) {
            server.saveEverything(false, true, true);
            System.out.println("ULTRAMARINE_WORLD_PASS: " + (restart ? "RESTART" : "CREATE") + " " + checks + " production assertions; saved isolated world");
            server.halt(false);
         }
      });
   }

   private static void tradeLifetime(ServerLevel level) {
      int wandering = wanderingTradeCount(net.minecraft.world.entity.npc.VillagerTrades.WANDERING_TRADER_TRADES.values());
      int rebalancedWandering = rebalancedWanderingTradeCount();
      int villagers = villagerTradeCount(net.minecraft.world.entity.npc.VillagerTrades.TRADES);
      int rebalancedVillagers = villagerTradeCount(net.minecraft.world.entity.npc.VillagerTrades.EXPERIMENTAL_TRADES);
      var registry = com.voxelutopia.ultramarine.data.registry.VillagerTradingsRegister.class;
      try {
         registry.getMethod("registerWandererTrades").invoke(null);
         registry.getMethod("loadTrades").invoke(null);
      } catch (ReflectiveOperationException exception) {
         throw new IllegalStateException("Unable to repeat production trade registration", exception);
      }
      require(wandering == wanderingTradeCount(net.minecraft.world.entity.npc.VillagerTrades.WANDERING_TRADER_TRADES.values())
            && rebalancedWandering == rebalancedWanderingTradeCount(), "repeated registration preserves both wandering tables");
      require(villagers == villagerTradeCount(net.minecraft.world.entity.npc.VillagerTrades.TRADES)
            && rebalancedVillagers == villagerTradeCount(net.minecraft.world.entity.npc.VillagerTrades.EXPERIMENTAL_TRADES),
            "repeated registration preserves both profession tables");

      var villager = net.minecraft.world.entity.EntityType.VILLAGER.create(level);
      require(villager != null, "villager trade fixture created");
      Object[][] expected = {
         {net.minecraft.world.entity.npc.VillagerProfession.MASON, 5, ItemRegistry.JADE},
         {net.minecraft.world.entity.npc.VillagerProfession.TOOLSMITH, 5, ItemRegistry.CARRIAGE},
         {net.minecraft.world.entity.npc.VillagerProfession.FARMER, 3, ItemRegistry.SILK},
         {net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN, 5, ItemRegistry.PORCELAIN_TEAPOT},
         {net.minecraft.world.entity.npc.VillagerProfession.CLERIC, 5, ItemRegistry.SUNDIAL},
         {com.voxelutopia.ultramarine.data.registry.VillagerProfessionRegistry.COOK, 1, ItemRegistry.COOKED_MEAT}
      };
      for (Object[] row : expected) {
         var profession = (net.minecraft.world.entity.npc.VillagerProfession)row[0];
         int tier = (int)row[1];
         var item = (net.minecraft.world.item.Item)row[2];
         require(hasOffer(net.minecraft.world.entity.npc.VillagerTrades.TRADES, profession, tier, item, villager, level), "normal profession table produces " + item);
         require(hasOffer(net.minecraft.world.entity.npc.VillagerTrades.EXPERIMENTAL_TRADES, profession, tier, item, villager, level), "experimental profession table produces " + item);
      }
      net.minecraft.world.item.Item[] expectedWandering = {ItemRegistry.INCENSE, ItemRegistry.SILK, ItemRegistry.JADE, ItemRegistry.PAINTING_SCROLL, ItemRegistry.BLUE_AND_WHITE_PORCELAIN_VASE};
      var trader = net.minecraft.world.entity.EntityType.WANDERING_TRADER.create(level);
      require(trader != null, "wandering trader fixture created");
      for (var item : expectedWandering) {
         require(hasOffer(net.minecraft.world.entity.npc.VillagerTrades.WANDERING_TRADER_TRADES.get(2), item, trader, level), "normal wandering table produces " + item);
         require(hasOffer(rebalancedWanderingOffers(), item, trader, level), "experimental wandering table produces " + item);
      }
   }

   private static int villagerTradeCount(java.util.Map<net.minecraft.world.entity.npc.VillagerProfession, it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.minecraft.world.entity.npc.VillagerTrades.ItemListing[]>> table) {
      return table.values().stream().mapToInt(tiers -> tiers.values().stream().mapToInt(listings -> listings.length).sum()).sum();
   }

   private static int wanderingTradeCount(java.util.Collection<net.minecraft.world.entity.npc.VillagerTrades.ItemListing[]> pools) {
      return pools.stream().mapToInt(listings -> listings.length).sum();
   }

   private static int rebalancedWanderingTradeCount() {
      return net.minecraft.world.entity.npc.VillagerTrades.EXPERIMENTAL_WANDERING_TRADER_TRADES.stream().mapToInt(pair -> pair.getLeft().length).sum();
   }

   private static java.util.List<net.minecraft.world.entity.npc.VillagerTrades.ItemListing[]> rebalancedWanderingOffers() {
      // The right-hand value is the number of offers drawn from the pool, not its index.
      var pools = net.minecraft.world.entity.npc.VillagerTrades.EXPERIMENTAL_WANDERING_TRADER_TRADES;
      return pools.size() > 1 ? java.util.Collections.singletonList(pools.get(1).getLeft()) : java.util.List.of();
   }

   private static boolean hasOffer(java.util.List<net.minecraft.world.entity.npc.VillagerTrades.ItemListing[]> pools, net.minecraft.world.item.Item item,
         net.minecraft.world.entity.Entity trader, ServerLevel level) {
      return pools.stream().anyMatch(pool -> hasOffer(pool, item, trader, level));
   }

   private static boolean hasOffer(net.minecraft.world.entity.npc.VillagerTrades.ItemListing[] listings, net.minecraft.world.item.Item item,
         net.minecraft.world.entity.Entity trader, ServerLevel level) {
      if (listings == null) return false;
      for (var listing : listings) {
         var offer = listing.getOffer(trader, level.random);
         if (offer != null && offer.getResult().is(item)) return true;
      }
      return false;
   }

   private static boolean hasOffer(java.util.Map<net.minecraft.world.entity.npc.VillagerProfession,
         it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.minecraft.world.entity.npc.VillagerTrades.ItemListing[]>> table,
         net.minecraft.world.entity.npc.VillagerProfession profession, int tier, net.minecraft.world.item.Item item,
         net.minecraft.world.entity.Entity trader, ServerLevel level) {
      var professionTrades = table.get(profession);
      return professionTrades != null && hasOffer(professionTrades.get(tier), item, trader, level);
   }

   private static void require(boolean condition, String message) {
      checks++;
      if (!condition) throw new AssertionError(message);
   }
}
