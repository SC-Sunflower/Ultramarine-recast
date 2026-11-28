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
         require(!level.getRecipeManager().getAllRecipesFor(RecipeTypeRegistry.COMPOSITE_SMELTING).isEmpty(), "kiln recipes loaded");
         require(!level.getRecipeManager().getAllRecipesFor(RecipeTypeRegistry.WOODWORKING).isEmpty(), "woodworking recipes loaded");
         require(!level.getRecipeManager().getAllRecipesFor(RecipeTypeRegistry.CHISEL_TABLE).isEmpty(), "chisel recipes loaded");
         require(new ItemStack(ItemRegistry.CARVED_WOOL_TEMPLATE).is(com.voxelutopia.ultramarine.data.ModItemTags.CHISEL_TEMPLATES), "carved wool template accepted by loaded chisel tag");
         require(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getKey(com.voxelutopia.ultramarine.data.registry.SoundRegistry.WOODWORK).getNamespace().equals("ultramarine"), "registered woodworking sound uses mod namespace");
         require(net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getKey(com.voxelutopia.ultramarine.data.registry.CreativeTabRegistry.TOOLS).getPath().equals("tools_tab"), "book creative tab matches real registered key");
         var carpet = level.getServer().getRecipeManager().getRecipes().stream()
               .map(holder -> holder.value())
               .filter(recipe -> recipe instanceof com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe chisel && chisel.getResultStack().is(ItemRegistry.BLUE_CARVED_CARPET))
               .map(recipe -> (com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe)recipe).findFirst().orElseThrow();
         var carpetInput = new net.minecraft.world.SimpleContainer(new ItemStack(Items.BLUE_WOOL), new ItemStack(ItemRegistry.CARVED_WOOL_TEMPLATE), new ItemStack(Items.WHITE_DYE), new ItemStack(ItemRegistry.LIGHT_BLUE_DYE_POWDER), ItemStack.EMPTY, ItemStack.EMPTY);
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

   private static void tradeLifetime() {
      int wandererBefore = wandererTradeCount();
      int villagerBefore = villagerTradeCount();
      try {
         var type = com.voxelutopia.ultramarine.data.registry.VillagerTradingsRegister.class;
         for (String methodName : new String[]{"postWandererEvent", "postVillagerEvents"}) {
            var method = type.getDeclaredMethod(methodName);
            method.setAccessible(true);
            method.invoke(null);
         }
      } catch (ReflectiveOperationException exception) {
         throw new IllegalStateException("Unable to repeat production trade application", exception);
      }
      require(wandererBefore > 0 && wandererTradeCount() == wandererBefore, "second server start does not duplicate wandering trades");
      require(villagerBefore > 0 && villagerTradeCount() == villagerBefore, "second server start does not duplicate villager trades");
   }

   private static int wandererTradeCount() {
      return net.minecraft.world.entity.npc.VillagerTrades.WANDERING_TRADER_TRADES.values().stream().mapToInt(entries -> entries.length).sum();
   }

   private static int villagerTradeCount() {
      return net.minecraft.world.entity.npc.VillagerTrades.TRADES.values().stream()
         .mapToInt(table -> table.values().stream().mapToInt(entries -> entries.length).sum()).sum();
   }

   private static void require(boolean condition, String message) {
      checks++;
      if (!condition) throw new AssertionError(message);
   }
}
