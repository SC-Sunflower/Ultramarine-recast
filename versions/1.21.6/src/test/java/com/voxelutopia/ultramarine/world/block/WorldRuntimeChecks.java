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
         tradeLifetime();
         require(level.getServer().getRecipeManager().getRecipes().stream().anyMatch(holder -> holder.value().getType() == RecipeTypeRegistry.COMPOSITE_SMELTING), "kiln recipes loaded");
         kilnRemovalDropsContentsAndExperience(level);
         require(level.getServer().getRecipeManager().getRecipes().stream().anyMatch(holder -> holder.value().getType() == RecipeTypeRegistry.WOODWORKING), "woodworking recipes loaded");
         require(level.getServer().getRecipeManager().getRecipes().stream().anyMatch(holder -> holder.value().getType() == RecipeTypeRegistry.CHISEL_TABLE), "chisel recipes loaded");
         require(new ItemStack(ItemRegistry.CARVED_WOOL_TEMPLATE).is(com.voxelutopia.ultramarine.data.ModItemTags.CHISEL_TEMPLATES), "carved wool template accepted by loaded chisel tag");
         require(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getKey(com.voxelutopia.ultramarine.data.registry.SoundRegistry.WOODWORK).getNamespace().equals("ultramarine"), "registered woodworking sound uses mod namespace");
         require(net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getKey(com.voxelutopia.ultramarine.data.registry.CreativeTabRegistry.TOOLS).getPath().equals("tools_tab"), "book creative tab matches real registered key");
         var carpet = level.getServer().getRecipeManager().getRecipes().stream()
               .map(holder -> holder.value())
               .filter(recipe -> recipe instanceof com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe chisel && chisel.getResultStack().is(ItemRegistry.BLUE_CARVED_CARPET))
               .map(recipe -> (com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe)recipe).findFirst().orElseThrow();
         var carpetInput = net.minecraft.world.item.crafting.CraftingInput.of(2, 3, java.util.List.of(new ItemStack(Items.BLUE_WOOL), new ItemStack(ItemRegistry.CARVED_WOOL_TEMPLATE), new ItemStack(Items.WHITE_DYE), new ItemStack(ItemRegistry.LIGHT_BLUE_DYE_POWDER), ItemStack.EMPTY, ItemStack.EMPTY));
         require(carpet.matches(carpetInput, level), "actual loaded blue carpet recipe matches wool template and colors");
         ItemStack carpetResult = carpet.assemble(carpetInput, level.registryAccess());
         require(carpetResult.is(ItemRegistry.BLUE_CARVED_CARPET) && carpetResult.getCount() == 1, "actual loaded carpet recipe assembles complete result");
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

   private static void kilnRemovalDropsContentsAndExperience(ServerLevel level) {
      BlockPos pos = new BlockPos(8, 100, 0);
      level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
      level.setBlockAndUpdate(pos, BlockRegistry.BRICK_KILN.defaultBlockState());
      BrickKilnBlockEntity kiln = (BrickKilnBlockEntity)level.getBlockEntity(pos);
      require(kiln != null, "removal fixture kiln created");
      kiln.setStackInSlot(0, new ItemStack(Items.CLAY_BALL, 2));
      kiln.setStackInSlot(1, new ItemStack(Items.SAND, 3));
      kiln.setStackInSlot(2, new ItemStack(Items.STICK, 4));
      kiln.setStackInSlot(3, new ItemStack(Items.BRICK, 5));
      var recipe = level.getServer().getRecipeManager().getRecipes().stream()
            .filter(holder -> holder.value().getType() == RecipeTypeRegistry.COMPOSITE_SMELTING)
            .findFirst().orElseThrow();
      for (int i = 0; i < 100; i++) kiln.setRecipeUsed(recipe);
      float experience = ((com.voxelutopia.ultramarine.data.recipe.CompositeSmeltingRecipe)recipe.value()).getExp() * 100.0F;

      level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
      var bounds = new net.minecraft.world.phys.AABB(pos).inflate(2.0);
      int droppedItems = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, bounds).stream()
            .mapToInt(entity -> entity.getItem().getCount()).sum();
      int droppedExperience = level.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, bounds).stream()
            .mapToInt(net.minecraft.world.entity.ExperienceOrb::getValue).sum();
      require(droppedItems == 14, "kiln removal drops each inventory item exactly once");
      require(droppedExperience >= Math.floor(experience) && droppedExperience <= Math.ceil(experience),
            "kiln removal drops accumulated recipe experience exactly once");
   }

   private static void tradeLifetime() {
      var normalTrades = net.minecraft.world.entity.npc.VillagerTrades.TRADES;
      var experimentalTrades = net.minecraft.world.entity.npc.VillagerTrades.EXPERIMENTAL_TRADES;
      assertModWanderingOffers();
      assertModProfessionTrades(normalTrades, "normal");
      assertModProfessionTrades(experimentalTrades, "experimental");

      var normalBefore = snapshotTrades(normalTrades);
      var experimentalBefore = snapshotTrades(experimentalTrades);
      var wanderingBefore = snapshotWanderingTrades();
      try {
         var type = com.voxelutopia.ultramarine.data.registry.VillagerTradingsRegister.class;
         for (int repeat = 0; repeat < 2; repeat++) {
            for (String methodName : new String[]{"postWandererEvent", "postVillagerEvents"}) {
               var method = type.getDeclaredMethod(methodName);
               method.setAccessible(true);
               method.invoke(null);
            }
         }
      } catch (ReflectiveOperationException exception) {
         throw new IllegalStateException("Unable to repeat production trade application", exception);
      }
      require(normalBefore.equals(snapshotTrades(normalTrades)), "repeated registration preserves every normal profession tier and offer");
      require(experimentalBefore.equals(snapshotTrades(experimentalTrades)), "repeated registration preserves every experimental profession tier and offer");
      require(wanderingBefore.equals(snapshotWanderingTrades()), "repeated registration preserves every wandering pool and offer");
   }

   private static void assertModWanderingOffers() {
      try {
         var type = com.voxelutopia.ultramarine.data.registry.VillagerTradingsRegister.class;
         var field = type.getDeclaredField("WANDERER_RARE_TRADES");
         field.setAccessible(true);
         @SuppressWarnings("unchecked")
         var modOffers = (java.util.List<net.minecraft.world.entity.npc.VillagerTrades.ItemListing>)field.get(null);
         net.minecraft.world.item.Item[] expected = {
            com.voxelutopia.ultramarine.data.registry.ItemRegistry.INCENSE,
            com.voxelutopia.ultramarine.data.registry.ItemRegistry.SILK,
            com.voxelutopia.ultramarine.data.registry.ItemRegistry.JADE,
            com.voxelutopia.ultramarine.data.registry.ItemRegistry.PAINTING_SCROLL,
            com.voxelutopia.ultramarine.data.registry.ItemRegistry.BLUE_AND_WHITE_PORCELAIN_VASE
         };
         var pools = net.minecraft.world.entity.npc.VillagerTrades.WANDERING_TRADER_TRADES;
         require(modOffers.size() == expected.length && pools.size() > 1, "rare wandering pool initialized");
         var specialPool = pools.get(1).getLeft();
         for (int i = 0; i < expected.length; i++) {
            var listing = modOffers.get(i);
            long appearances = pools.stream().flatMap(pool -> java.util.Arrays.stream(pool.getLeft())).filter(candidate -> candidate == listing).count();
            require(appearances == 1 && java.util.Arrays.asList(specialPool).contains(listing), "mod wandering listing appears once in special pool " + i);
            var offer = listing.getOffer(null, net.minecraft.util.RandomSource.create(0L));
            require(offer != null && offer.getResult().is(expected[i]), "wandering trade produces expected item " + expected[i]);
         }
      } catch (ReflectiveOperationException exception) {
         throw new IllegalStateException("Unable to inspect production wandering trade listings", exception);
      }
   }

   private static java.util.List<org.apache.commons.lang3.tuple.Pair<java.util.List<net.minecraft.world.entity.npc.VillagerTrades.ItemListing>, Integer>> snapshotWanderingTrades() {
      var snapshot = new java.util.ArrayList<org.apache.commons.lang3.tuple.Pair<java.util.List<net.minecraft.world.entity.npc.VillagerTrades.ItemListing>, Integer>>();
      for (var pool : net.minecraft.world.entity.npc.VillagerTrades.WANDERING_TRADER_TRADES) {
         snapshot.add(org.apache.commons.lang3.tuple.Pair.of(new java.util.ArrayList<>(java.util.Arrays.asList(pool.getLeft().clone())), pool.getRight()));
      }
      return snapshot;
   }

   private static void assertModProfessionTrades(
      java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.entity.npc.VillagerProfession>, it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.minecraft.world.entity.npc.VillagerTrades.ItemListing[]>> table,
      String kind
   ) {
      assertProfessionTrades(table, kind, net.minecraft.world.entity.npc.VillagerProfession.MASON,
         java.util.Map.of(4, new net.minecraft.world.item.Item[]{com.voxelutopia.ultramarine.data.registry.ItemRegistry.RAW_HEMATITE, com.voxelutopia.ultramarine.data.registry.ItemRegistry.MAGNESITE},
            5, new net.minecraft.world.item.Item[]{com.voxelutopia.ultramarine.data.registry.ItemRegistry.JADE}));
      assertProfessionTrades(table, kind, net.minecraft.world.entity.npc.VillagerProfession.TOOLSMITH,
         java.util.Map.of(4, new net.minecraft.world.item.Item[]{com.voxelutopia.ultramarine.data.registry.ItemRegistry.BRONZE_INGOT},
            5, new net.minecraft.world.item.Item[]{com.voxelutopia.ultramarine.data.registry.ItemRegistry.CARRIAGE}));
      assertProfessionTrades(table, kind, net.minecraft.world.entity.npc.VillagerProfession.FARMER,
         java.util.Map.of(3, new net.minecraft.world.item.Item[]{com.voxelutopia.ultramarine.data.registry.ItemRegistry.POLISHED_ROSEWOOD_PLANK, com.voxelutopia.ultramarine.data.registry.ItemRegistry.POLISHED_EBONY_PLANK, com.voxelutopia.ultramarine.data.registry.ItemRegistry.SILK},
            4, new net.minecraft.world.item.Item[]{com.voxelutopia.ultramarine.data.registry.ItemRegistry.BAMBOO_TEA_BASKET}));
      assertProfessionTrades(table, kind, net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN,
         java.util.Map.of(4, new net.minecraft.world.item.Item[]{com.voxelutopia.ultramarine.data.registry.ItemRegistry.XUAN_PAPER},
            5, new net.minecraft.world.item.Item[]{com.voxelutopia.ultramarine.data.registry.ItemRegistry.PORCELAIN_TEAPOT}));
      assertProfessionTrades(table, kind, net.minecraft.world.entity.npc.VillagerProfession.CLERIC,
         java.util.Map.of(5, new net.minecraft.world.item.Item[]{com.voxelutopia.ultramarine.data.registry.ItemRegistry.SUNDIAL}));
      assertProfessionTrades(table, kind, net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.getResourceKey(com.voxelutopia.ultramarine.data.registry.VillagerProfessionRegistry.COOK).orElseThrow(),
         java.util.Map.of(1, new net.minecraft.world.item.Item[]{net.minecraft.world.item.Items.EMERALD, net.minecraft.world.item.Items.EMERALD, net.minecraft.world.item.Items.EMERALD, net.minecraft.world.item.Items.EMERALD, com.voxelutopia.ultramarine.data.registry.ItemRegistry.COOKED_MEAT},
            2, new net.minecraft.world.item.Item[]{net.minecraft.world.item.Items.EMERALD, net.minecraft.world.item.Items.EMERALD, com.voxelutopia.ultramarine.data.registry.ItemRegistry.GREASE, com.voxelutopia.ultramarine.data.registry.ItemRegistry.FUR},
            3, new net.minecraft.world.item.Item[]{net.minecraft.world.item.Items.EMERALD, net.minecraft.world.item.Items.EMERALD, net.minecraft.world.item.Items.EMERALD, com.voxelutopia.ultramarine.data.registry.ItemRegistry.MUNG_BEAN_CAKE, com.voxelutopia.ultramarine.data.registry.ItemRegistry.MOONCAKE},
            4, new net.minecraft.world.item.Item[]{com.voxelutopia.ultramarine.data.registry.ItemRegistry.CABBAGE_BASKET, com.voxelutopia.ultramarine.data.registry.ItemRegistry.CELERY_BASKET, com.voxelutopia.ultramarine.data.registry.ItemRegistry.ORANGE_BASKET, com.voxelutopia.ultramarine.data.registry.ItemRegistry.APPLE_BASKET, com.voxelutopia.ultramarine.data.registry.ItemRegistry.EGGPLANT_BASKET, com.voxelutopia.ultramarine.data.registry.ItemRegistry.PEAR_BASKET, com.voxelutopia.ultramarine.data.registry.ItemRegistry.BAOZI},
            5, new net.minecraft.world.item.Item[]{com.voxelutopia.ultramarine.data.registry.ItemRegistry.XIAOLONGBAO, com.voxelutopia.ultramarine.data.registry.ItemRegistry.WINE_POT, com.voxelutopia.ultramarine.data.registry.ItemRegistry.BOTTLE_GOURD}));
   }

   private static void assertProfessionTrades(
      java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.entity.npc.VillagerProfession>, it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.minecraft.world.entity.npc.VillagerTrades.ItemListing[]>> table,
      String kind,
      net.minecraft.resources.ResourceKey<net.minecraft.world.entity.npc.VillagerProfession> key,
      java.util.Map<Integer, net.minecraft.world.item.Item[]> expectedByLevel
   ) {
      var tiers = table.get(key);
      require(tiers != null, kind + " table contains profession " + key.location());
      for (var expectedAtLevel : expectedByLevel.entrySet()) {
         var listings = tiers.get(expectedAtLevel.getKey());
         var expected = expectedAtLevel.getValue();
         require(listings != null && listings.length >= expected.length, kind + " tier " + key.location() + "/" + expectedAtLevel.getKey() + " contains all mod listings");
         for (int i = 0; i < expected.length; i++) {
            var listing = listings[listings.length - expected.length + i];
            var offer = listing.getOffer(null, net.minecraft.util.RandomSource.create(0L));
            require(offer != null && offer.getResult().is(expected[i]), kind + " offer outcome " + key.location() + "/" + expectedAtLevel.getKey() + "/" + expected[i]);
         }
      }
   }

   private static java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.entity.npc.VillagerProfession>, java.util.Map<Integer, java.util.List<net.minecraft.world.entity.npc.VillagerTrades.ItemListing>>> snapshotTrades(
      java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.entity.npc.VillagerProfession>, it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.minecraft.world.entity.npc.VillagerTrades.ItemListing[]>> source
   ) {
      var snapshot = new java.util.HashMap<net.minecraft.resources.ResourceKey<net.minecraft.world.entity.npc.VillagerProfession>, java.util.Map<Integer, java.util.List<net.minecraft.world.entity.npc.VillagerTrades.ItemListing>>>();
      for (var profession : source.entrySet()) {
         var tiers = new java.util.HashMap<Integer, java.util.List<net.minecraft.world.entity.npc.VillagerTrades.ItemListing>>();
         for (var tier : profession.getValue().int2ObjectEntrySet()) {
            tiers.put(tier.getIntKey(), new java.util.ArrayList<>(java.util.Arrays.asList(tier.getValue().clone())));
         }
         snapshot.put(profession.getKey(), tiers);
      }
      return snapshot;
   }

   private static void require(boolean condition, String message) {
      checks++;
      if (!condition) throw new AssertionError(message);
   }
}
