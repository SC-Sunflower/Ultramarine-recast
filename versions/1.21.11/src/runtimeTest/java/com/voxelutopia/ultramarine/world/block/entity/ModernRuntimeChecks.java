package com.voxelutopia.ultramarine.world.block.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.LootTable;
import com.voxelutopia.ultramarine.Ultramarine;
import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.VillagerTradingsRegister;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import com.voxelutopia.ultramarine.data.storage.ItemStackHandler;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

/** Runs actual production classes with Fabric's item-variant mixins applied. */
public final class ModernRuntimeChecks implements DedicatedServerModInitializer {
    private static final Codec<Map<String, Integer>> RECIPE_COUNTS = Codec.unboundedMap(Codec.STRING, Codec.INT);
    private int assertions;
    private HolderLookup.Provider registries;
    private ServerLevel world;

    @Override
    public void onInitializeServer() {
        if (!Boolean.getBoolean("ultramarine.runtimeChecks")) { return; }
        // 26.x binds default item components during datapack/world loading.
        // A mod initializer is too early for real ItemStacks.
        ServerLifecycleEvents.SERVER_STARTED.register(this::runChecks);
    }

    private void runChecks(MinecraftServer server) {
        try {
            check(BlockEntityRegistry.BRICK_KILN != null, "Production initialization must precede runtime checks");
            this.registries = server.registryAccess();
            this.world = server.overworld();
            check(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getKey(com.voxelutopia.ultramarine.data.registry.SoundRegistry.WOODWORK).equals(Identifier.fromNamespaceAndPath("ultramarine", "woodwork")), "Sound event registry uses declared mod namespace");
            check(new ItemStack(com.voxelutopia.ultramarine.data.registry.ItemRegistry.CARVED_WOOL_TEMPLATE).is(com.voxelutopia.ultramarine.data.ModItemTags.CHISEL_TEMPLATES), "Carved wool template is accepted by chisel template tag");
            loadedCarpetRecipe();
            archaeology(server);
            tradeLifecycle(server);
            transactions();
            componentsAndLimits();
            storagePersistence();
            kilnPersistence();
            kilnBurn();
            verifyPriorWorldSave();
            kilnTick();
            saveWorldFixture();
            String marker = "ULTRAMARINE_RUNTIME_CHECKS_PASSED: " + this.assertions + " production assertions";
            Files.writeString(Path.of("runtime-checks-passed.txt"), marker);
            Ultramarine.LOGGER.info(marker);
        } catch (Throwable exception) {
            Ultramarine.LOGGER.error("ULTRAMARINE_RUNTIME_CHECKS_FAILED", exception);
        } finally {
            server.halt(false);
        }
    }

    private void loadedCarpetRecipe() {
        var manager = com.voxelutopia.ultramarine.data.RecipeManagerAccess.get(this.world);
        var key = ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath("ultramarine", "blue_carved_carpet"));
        var holder = manager.byKey(key).orElseThrow();
        check(holder.value() instanceof com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe, "Actual carpet chisel recipe loads");
        var recipe = (com.voxelutopia.ultramarine.data.recipe.ChiselTableRecipe) holder.value();
        var input = net.minecraft.world.item.crafting.CraftingInput.of(2, 3, java.util.List.of(
                new ItemStack(Items.BLUE_WOOL), new ItemStack(com.voxelutopia.ultramarine.data.registry.ItemRegistry.CARVED_WOOL_TEMPLATE),
                new ItemStack(Items.WHITE_DYE), new ItemStack(com.voxelutopia.ultramarine.data.registry.ItemRegistry.LIGHT_BLUE_DYE_POWDER),
                ItemStack.EMPTY, ItemStack.EMPTY));
        check(recipe.matches(input, this.world), "Actual carpet recipe accepts wool, tagged template and colors");
        check(recipe.assemble(input, this.world.registryAccess()).is(com.voxelutopia.ultramarine.data.registry.ItemRegistry.BLUE_CARVED_CARPET), "Actual carpet recipe assembles expected output");
    }

    private void archaeology(MinecraftServer server) {
        var ops = RegistryOps.create(JsonOps.INSTANCE, server.reloadableRegistries().lookup());
        for (String rarity : new String[] {"rare", "common"}) {
            String path = "archaeology/trail_ruins_" + rarity;
            var key = ResourceKey.create(Registries.LOOT_TABLE, Identifier.tryBuild("minecraft", path));
            LootTable table = server.reloadableRegistries().getLootTable(key);
            check(table != LootTable.EMPTY, "Loaded vanilla archaeology table " + rarity);
            JsonObject encoded = LootTable.DIRECT_CODEC.encodeStart(ops, table).getOrThrow().getAsJsonObject();
            var pools = encoded.getAsJsonArray("pools");
            check(pools.size() == 1, "Archaeology retains one pool " + rarity);
            int total = 0;
            int modWeight = 0;
            int modEntries = 0;
            for (JsonElement element : pools.get(0).getAsJsonObject().getAsJsonArray("entries")) {
                var entry = element.getAsJsonObject();
                int weight = entry.has("weight") ? entry.get("weight").getAsInt() : 1;
                total += weight;
                if (entry.get("type").getAsString().equals("minecraft:loot_table")) {
                    check(entry.get("value").getAsString().equals("ultramarine:" + path), "Archaeology references actual mod table " + rarity);
                    modWeight += weight;
                    modEntries++;
                }
            }
            check(modEntries == 1, "Exactly one mod archaeology entry " + rarity);
            check(modWeight * (rarity.equals("rare") ? 10 : 5) == total, "Exact 10/20 percent archaeology weights " + rarity);
            var modKey = ResourceKey.create(Registries.LOOT_TABLE, Identifier.tryBuild("ultramarine", path));
            check(server.reloadableRegistries().getLootTable(modKey) != LootTable.EMPTY, "Referenced mod archaeology table loads " + rarity);
        }
    }

    private void tradeLifecycle(MinecraftServer server) throws Exception {
        var wanderingBefore = new java.util.ArrayList<>(VillagerTrades.WANDERING_TRADER_TRADES);
        var villagersBefore = snapshotTrades(VillagerTrades.TRADES);
        var experimentalBefore = snapshotTrades(VillagerTrades.EXPERIMENTAL_TRADES);
        var rareField = VillagerTradingsRegister.class.getDeclaredField("WANDERER_RARE_TRADES");
        rareField.setAccessible(true);
        var rare = (java.util.List<?>) rareField.get(null);
        check(rare.size() == 5, "Exactly five own wandering listings registered");
        for (Object listing : rare) {
            long count = VillagerTrades.WANDERING_TRADER_TRADES.stream()
                    .flatMap(pair -> java.util.Arrays.stream(pair.getLeft()))
                    .filter(current -> current == listing).count();
            check(count == 1, "Each own wandering listing occurs exactly once");
            check(java.util.Arrays.stream(VillagerTrades.WANDERING_TRADER_TRADES.get(1).getLeft()).anyMatch(current -> current == listing), "Own rare listing belongs to the special-items pool");
        }
        var trader = net.minecraft.world.entity.EntityType.VILLAGER.create(this.world, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        check(trader != null, "Villager trade fixture creates");
        Object[][] expected = {
            {VillagerProfession.MASON, 4, com.voxelutopia.ultramarine.data.registry.ItemRegistry.RAW_HEMATITE},
            {VillagerProfession.TOOLSMITH, 5, com.voxelutopia.ultramarine.data.registry.ItemRegistry.CARRIAGE},
            {VillagerProfession.FARMER, 3, com.voxelutopia.ultramarine.data.registry.ItemRegistry.SILK},
            {VillagerProfession.LIBRARIAN, 5, com.voxelutopia.ultramarine.data.registry.ItemRegistry.PORCELAIN_TEAPOT},
            {VillagerProfession.CLERIC, 5, com.voxelutopia.ultramarine.data.registry.ItemRegistry.SUNDIAL},
            {net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.getResourceKey(com.voxelutopia.ultramarine.data.registry.VillagerProfessionRegistry.COOK).orElseThrow(), 1, com.voxelutopia.ultramarine.data.registry.ItemRegistry.COOKED_MEAT}
        };
        for (Object[] entry : expected) {
            for (var table : java.util.List.of(VillagerTrades.TRADES, VillagerTrades.EXPERIMENTAL_TRADES)) {
                var tiers = table.get(entry[0]);
                var listings = tiers == null ? null : tiers.get((Integer) entry[1]);
                boolean found = false;
                if (listings != null) {
                    for (var listing : listings) {
                        var offer = listing.getOffer(this.world, trader, this.world.random);
                        if (offer != null && offer.getResult().is((net.minecraft.world.item.Item) entry[2])) { found = true; }
                    }
                }
                check(found, "Actual profession-key trade produces expected mod result in both trade tables " + entry[0]);
            }
        }
        // Exercise the actual registered callback again, as entering a second or
        // third integrated world does without creating a new JVM/class loader.
        for (int restart = 0; restart < 2; restart++) {
            ServerLifecycleEvents.SERVER_STARTING.invoker().onServerStarting(server);
            check(VillagerTrades.WANDERING_TRADER_TRADES.equals(wanderingBefore), "Repeated server start preserves wandering listings and weights");
            check(snapshotTrades(VillagerTrades.TRADES).equals(villagersBefore), "Repeated server start preserves all vanilla profession/tier listings");
            check(snapshotTrades(VillagerTrades.EXPERIMENTAL_TRADES).equals(experimentalBefore), "Repeated server start preserves all experimental profession/tier listings");
        }
    }

    private java.util.Map<net.minecraft.resources.ResourceKey<VillagerProfession>, java.util.Map<Integer, java.util.List<VillagerTrades.ItemListing>>> snapshotTrades(java.util.Map<net.minecraft.resources.ResourceKey<VillagerProfession>, it.unimi.dsi.fastutil.ints.Int2ObjectMap<VillagerTrades.ItemListing[]>> source) {
        var snapshot = new java.util.HashMap<net.minecraft.resources.ResourceKey<VillagerProfession>, java.util.Map<Integer, java.util.List<VillagerTrades.ItemListing>>>();
        for (var profession : source.entrySet()) {
            var tiers = new java.util.HashMap<Integer, java.util.List<VillagerTrades.ItemListing>>();
            for (var tier : profession.getValue().int2ObjectEntrySet()) {
                tiers.put(tier.getIntKey(), java.util.Arrays.asList(tier.getValue().clone()));
            }
            snapshot.put(profession.getKey(), tiers);
        }
        return snapshot;
    }

    private void transactions() {
        CountingHandler handler = new CountingHandler(1);
        ItemVariant stone = ItemVariant.of(Items.STONE);
        try (Transaction transaction = Transaction.openOuter()) {
            check(handler.insert(stone, 12, transaction) == 12, "Transactional insertion amount");
            check(handler.extract(stone, 3, transaction) == 3, "Transactional extraction amount");
            check(handler.dirty == 0, "A pending transaction must not notify");
        }
        check(handler.empty() && handler.dirty == 0, "Abort restores stack and emits no dirty notification");
        try (Transaction outer = Transaction.openOuter()) {
            handler.insert(stone, 5, outer);
            try (Transaction nested = outer.openNested()) {
                handler.insert(stone, 7, nested);
                nested.commit();
            }
            check(handler.getStackInSlot(0).getCount() == 12, "Nested committed contents visible to outer transaction");
            check(handler.dirty == 0, "Nested commit must defer dirty notification");
        }
        check(handler.empty() && handler.dirty == 0, "Outer abort rolls back a nested commit");
        try (Transaction outer = Transaction.openOuter()) {
            handler.insert(stone, 9, outer);
            try (Transaction nested = outer.openNested()) {
                handler.extract(stone, 4, nested);
            }
            check(handler.getStackInSlot(0).getCount() == 9, "Nested abort restores only nested changes");
            handler.insert(stone, 1, outer);
            outer.commit();
        }
        check(handler.getStackInSlot(0).getCount() == 10, "Outer commit preserves changes");
        check(handler.dirty == 1, "One final commit notification for repeated changes to a slot");
        handler.getStackInSlot(0).shrink(1);
        handler.setStackInSlot(0, handler.getStackInSlot(0));
        check(handler.dirty == 2, "Live menu stack write-back notifies");
    }

    private void componentsAndLimits() {
        ItemStackHandler bounded = new ItemStackHandler(1);
        bounded.setStackInSlot(0, new ItemStack(Items.ENDER_PEARL, 100));
        check(bounded.getStackInSlot(0).getCount() == 16, "Direct set honors item capacity");
        check(new ItemStackHandler(new ItemStack[] {new ItemStack(Items.ENDER_PEARL, 100)}).getStackInSlot(0).getCount() == 16, "Array initialization honors item capacity");
        try { new ItemStackHandler(new ItemStack[257]); throw new AssertionError("Oversized array rejected"); }
        catch (IllegalArgumentException expected) { this.assertions++; }
        try { new ItemStackHandler(Integer.MAX_VALUE); throw new AssertionError("Oversized size rejected before allocation"); }
        catch (IllegalArgumentException expected) { this.assertions++; }
        CountingHandler handler = new CountingHandler(1);
        ItemStack named = new ItemStack(Items.STONE, 2);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("runtime component A"));
        ItemStack other = named.copy();
        other.set(DataComponents.CUSTOM_NAME, Component.literal("runtime component B"));
        handler.setStackInSlot(0, named);
        check(handler.insert(ItemVariant.of(other), 1, null) == 0, "Different components cannot merge");
        check(handler.extract(ItemVariant.of(other), 1, null) == 0, "Different components cannot extract");
        check(handler.insert(ItemVariant.of(named), 3, null) == 3, "Matching components merge");
        check(ItemStack.isSameItemSameComponents(handler.getStackInSlot(0), named), "Insertion preserves components");
        CountingHandler toolHandler = new CountingHandler(1);
        check(toolHandler.insert(ItemVariant.of(Items.DIAMOND_PICKAXE), 64, null) == 1, "Unstackable item respects item capacity");
        ItemStackHandler output = new ItemStackHandler(1) {
            @Override public boolean isItemValid(int slot, ItemVariant variant, int count) { return false; }
        };
        check(output.insert(ItemVariant.of(Items.STONE), 1, null) == 0, "Rejected slot forbids automated insertion");
        try {
            handler.getSlots().clear();
            throw new AssertionError("Exposed slot views must be immutable");
        } catch (UnsupportedOperationException expected) { this.assertions++; }
    }

    private void storagePersistence() {
        ItemStackHandler original = new ItemStackHandler(4);
        ItemStack named = new ItemStack(Items.BRICK, 17);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("saved component"));
        original.setStackInSlot(2, new ItemStack(Items.LAVA_BUCKET));
        original.setStackInSlot(3, named);
        TagValueOutput output = output();
        original.save(output, this.registries);
        CompoundTag encoded = output.buildResult();
        check(encoded.getListOrEmpty("Items").size() == 4, "Storage serializes all empty slot positions");
        ItemStackHandler restored = new ItemStackHandler(4);
        restored.load(input(encoded), this.registries);
        for (int slot = 0; slot < 4; slot++) {
            check(ItemStack.matches(original.getStackInSlot(slot), restored.getStackInSlot(slot)), "Storage slot round-trip " + slot);
        }
        CompoundTag oversized = encoded.copy();
        oversized.getListOrEmpty("Items").getCompoundOrEmpty(2).putInt("count", 3);
        oversized.getListOrEmpty("Items").getCompoundOrEmpty(3).putInt("count", 99);
        restored.load(input(oversized), this.registries);
        check(restored.getStackInSlot(2).getCount() == 1, "Loaded unstackable item is bounded to one");
        check(restored.getStackInSlot(3).getCount() == 64, "Loaded ordinary stack is bounded to inventory limit");
        CompoundTag shortTag = encoded.copy();
        ListTag shortItems = shortTag.getListOrEmpty("Items");
        while (shortItems.size() > 1) { shortItems.removeLast(); }
        restored.load(input(shortTag), this.registries);
        check(restored.empty(), "Short save clears stale trailing slots");
        CompoundTag badType = new CompoundTag();
        badType.putString("Items", "corrupt-list-type");
        restored.setStackInSlot(0, new ItemStack(Items.STONE));
        restored.load(input(badType), this.registries);
        check(restored.empty(), "Wrong list type clears old stacks without throwing");
        CompoundTag corruptMiddle = encoded.copy();
        CompoundTag invalidStack = new CompoundTag();
        invalidStack.putString("id", "INVALID ITEM ID");
        corruptMiddle.getListOrEmpty("Items").set(1, invalidStack);
        restored.load(input(corruptMiddle), this.registries);
        check(restored.getStackInSlot(0).isEmpty() && restored.getStackInSlot(1).isEmpty(), "Invalid middle stack remains an empty position");
        check(ItemStack.matches(original.getStackInSlot(2), restored.getStackInSlot(2)), "Invalid middle stack cannot shift later fuel");
        check(ItemStack.matches(original.getStackInSlot(3), restored.getStackInSlot(3)), "Invalid middle stack cannot shift output");
    }

    private void kilnPersistence() {
        BrickKilnBlockEntity kiln = kiln();
        kiln.setStackInSlot(0, new ItemStack(Items.CLAY_BALL, 8));
        kiln.setStackInSlot(2, new ItemStack(Items.LAVA_BUCKET));
        ItemStack named = new ItemStack(Items.BRICK, 19);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("kiln result"));
        kiln.setStackInSlot(3, named);
        kiln.litTime = 17777;
        kiln.litDuration = 20000;
        kiln.cookingProgress = 23;
        kiln.cookingTotalTime = 200;
        CompoundTag saved = saveKiln(kiln);
        check(saved.getListOrEmpty("Items").size() == 4, "Kiln serializes all four slot positions");
        BrickKilnBlockEntity restored = kiln();
        restored.loadAdditional(input(saved));
        for (int slot = 0; slot < 4; slot++) {
            check(ItemStack.matches(kiln.getStackInSlot(slot), restored.getStackInSlot(slot)), "Kiln slot round-trip " + slot);
        }
        check(restored.litTime == 17777 && restored.litDuration == 20000, "Burn time and duration survive reload");
        check(restored.cookingProgress == 23 && restored.cookingTotalTime == 200, "Cooking progress survives reload");
        CompoundTag oversized = saved.copy();
        oversized.getListOrEmpty("Items").getCompoundOrEmpty(2).putInt("count", 3);
        oversized.getListOrEmpty("Items").getCompoundOrEmpty(3).putInt("count", 99);
        restored.loadAdditional(input(oversized));
        check(restored.getStackInSlot(2).getCount() == 1, "Kiln loaded unstackable fuel is bounded to one");
        check(restored.getStackInSlot(3).getCount() == 64, "Kiln loaded output is bounded to capacity");
        TagValueOutput corrupted = output();
        corrupted.store("RecipesUsed", RECIPE_COUNTS, Map.of("ultramarine:valid", 4, "INVALID RECIPE KEY", 7, "ultramarine:zero", 0, "ultramarine:negative", -3));
        restored.loadAdditional(input(corrupted.buildResult()));
        check(restored.getStackInSlot(0).isEmpty() && restored.getStackInSlot(2).isEmpty() && restored.getStackInSlot(3).isEmpty(), "Missing item list clears kiln slots");
        Map<String, Integer> cleaned = input(saveKiln(restored)).read("RecipesUsed", RECIPE_COUNTS).orElseThrow();
        check(cleaned.equals(Map.of("ultramarine:valid", 4)), "Corrupt and nonpositive recipe counts are discarded");
        restored.loadAdditional(input(new CompoundTag()));
        check(input(saveKiln(restored)).read("RecipesUsed", RECIPE_COUNTS).orElseThrow().isEmpty(), "Repeated reload clears old recipe ledger");
        CompoundTag corruptMiddle = saved.copy();
        CompoundTag invalidStack = new CompoundTag();
        invalidStack.putString("id", "INVALID ITEM ID");
        corruptMiddle.getListOrEmpty("Items").set(1, invalidStack);
        restored.loadAdditional(input(corruptMiddle));
        check(restored.getStackInSlot(1).isEmpty(), "Kiln invalid middle entry remains empty");
        check(ItemStack.matches(kiln.getStackInSlot(2), restored.getStackInSlot(2)), "Kiln corrupted input cannot shift fuel");
        check(ItemStack.matches(kiln.getStackInSlot(3), restored.getStackInSlot(3)), "Kiln corrupted input cannot shift output");
    }

    private void kilnBurn() throws ReflectiveOperationException {
        BrickKilnBlockEntity kiln = kiln();
        kiln.setStackInSlot(0, new ItemStack(Items.CLAY_BALL, 5));
        kiln.setStackInSlot(1, new ItemStack(Items.SAND, 5));
        kiln.setStackInSlot(3, new ItemStack(Items.BRICK, 63));
        Method burn = BrickKilnBlockEntity.class.getDeclaredMethod("burn", ItemStack.class, BrickKilnBlockEntity.class, ItemStack.class, ItemStack.class, ItemStack.class, int.class);
        burn.setAccessible(true);
        check(!burn(burn, kiln, new ItemStack(Items.BRICK, 2)), "Insufficient result capacity refuses whole burn");
        check(kiln.getStackInSlot(0).getCount() == 5 && kiln.getStackInSlot(1).getCount() == 5, "Refused burn consumes no input");
        kiln.setStackInSlot(3, new ItemStack(Items.BRICK, 62));
        check(burn(burn, kiln, new ItemStack(Items.BRICK, 2)), "Exact-fit result burns once");
        check(kiln.getStackInSlot(3).getCount() == 64, "Whole recipe result count is produced");
        check(kiln.getStackInSlot(0).getCount() == 4 && kiln.getStackInSlot(1).getCount() == 4, "Successful burn consumes each input once");
        ItemStack named = new ItemStack(Items.BRICK, 2);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("different product"));
        kiln.setStackInSlot(3, new ItemStack(Items.BRICK, 1));
        check(!burn(burn, kiln, named), "Different result components forbid burn merging");
        check(Items.LAVA_BUCKET.getCraftingRemainder().is(Items.BUCKET), "Vanilla lava bucket declares empty-bucket remainder");
        Method fuel = BrickKilnBlockEntity.class.getDeclaredMethod("getBurnTime", ItemStack.class);
        fuel.setAccessible(true);
        check(((int) fuel.invoke(kiln, new ItemStack(Items.LAVA_BUCKET))) == 0, "Unattached kiln fuel lookup is safe");
    }

    private void kilnTick() throws ReflectiveOperationException {
        BrickKilnBlockEntity kiln = kiln();
        BlockPos position = new BlockPos(0, this.world.getSeaLevel() + 2, 0);
        this.world.setBlock(position, BlockRegistry.BRICK_KILN.defaultBlockState(), 3);
        kiln = (BrickKilnBlockEntity) this.world.getBlockEntity(position);
        check(kiln != null, "World creates registered kiln block entity");
        kiln.loadAdditional(input(new CompoundTag()));
        kiln.setStackInSlot(0, new ItemStack(Items.POISONOUS_POTATO, 3));
        kiln.setStackInSlot(1, new ItemStack(Items.SNOWBALL, 3));
        kiln.setStackInSlot(2, new ItemStack(Items.LAVA_BUCKET));
        Method fuel = BrickKilnBlockEntity.class.getDeclaredMethod("getBurnTime", ItemStack.class);
        fuel.setAccessible(true);
        int burnDuration = (int) fuel.invoke(kiln, kiln.getStackInSlot(2));
        check(burnDuration == 20000, "World fuel service resolves actual lava-bucket duration");
        BrickKilnBlockEntity.serverTick(this.world, position, this.world.getBlockState(position), kiln);
        check(kiln.getStackInSlot(2).is(Items.BUCKET), "Production tick preserves lava-bucket crafting remainder");
        check(kiln.litTime == burnDuration && kiln.litDuration == burnDuration, "Production tick starts full fuel duration once");
        BrickKilnBlockEntity.serverTick(this.world, position, this.world.getBlockState(position), kiln);
        check(kiln.getStackInSlot(3).is(Items.BRICK) && kiln.getStackInSlot(3).getCount() == 2, "Production tick outputs the complete two-item recipe");
        check(kiln.getStackInSlot(0).getCount() == 2 && kiln.getStackInSlot(1).getCount() == 2, "Production tick consumes each input once");
        check(kiln.litTime == burnDuration - 1, "Second tick decrements fuel once");
        check(kiln.getStackInSlot(2).is(Items.BUCKET), "Second tick does not consume remainder bucket");
    }

    private BlockPos fixturePosition() { return new BlockPos(0, this.world.getSeaLevel() + 2, 0); }

    private ItemStack fixtureResult() {
        ItemStack result = new ItemStack(Items.BRICK, 19);
        result.set(DataComponents.CUSTOM_NAME, Component.literal("runtime persisted output"));
        return result;
    }

    private void verifyPriorWorldSave() {
        if (!Files.isRegularFile(Path.of("world-fixture-written.txt"))) { return; }
        BrickKilnBlockEntity restored = (BrickKilnBlockEntity) this.world.getBlockEntity(fixturePosition());
        check(restored != null, "Server restart restores registered kiln entity from chunk");
        check(restored.getStackInSlot(0).is(Items.CLAY_BALL) && restored.getStackInSlot(0).getCount() == 8, "Server restart restores primary input");
        check(restored.getStackInSlot(1).isEmpty(), "Server restart preserves empty middle input position");
        check(restored.getStackInSlot(2).is(Items.LAVA_BUCKET), "Server restart preserves fuel slot position");
        check(ItemStack.matches(restored.getStackInSlot(3), fixtureResult()), "Server restart preserves output count and components");
        check(restored.litTime == 17777 && restored.litDuration == 20000, "Server restart restores burn time and duration");
        check(restored.cookingProgress == 23 && restored.cookingTotalTime == 200, "Server restart restores cooking progress");
    }

    private void saveWorldFixture() throws java.io.IOException {
        BrickKilnBlockEntity fixture = (BrickKilnBlockEntity) this.world.getBlockEntity(fixturePosition());
        fixture.setStackInSlot(0, new ItemStack(Items.CLAY_BALL, 8));
        fixture.setStackInSlot(1, ItemStack.EMPTY);
        fixture.setStackInSlot(2, new ItemStack(Items.LAVA_BUCKET));
        fixture.setStackInSlot(3, fixtureResult());
        fixture.litTime = 17777;
        fixture.litDuration = 20000;
        fixture.cookingProgress = 23;
        fixture.cookingTotalTime = 200;
        fixture.setChanged();
        Files.writeString(Path.of("world-fixture-written.txt"), "Verify this fixture on the next isolated server launch");
    }

    private boolean burn(Method method, BrickKilnBlockEntity kiln, ItemStack result) throws ReflectiveOperationException {
        return (boolean) method.invoke(kiln, result, kiln, kiln.getStackInSlot(0), kiln.getStackInSlot(1), kiln.getStackInSlot(3), 64);
    }

    private BrickKilnBlockEntity kiln() { return new BrickKilnBlockEntity(BlockPos.ZERO, BlockRegistry.BRICK_KILN.defaultBlockState()); }
    private TagValueOutput output() { return TagValueOutput.createWithContext(ProblemReporter.DISCARDING, this.registries); }
    private net.minecraft.world.level.storage.ValueInput input(CompoundTag tag) { return TagValueInput.create(ProblemReporter.DISCARDING, this.registries, tag); }
    private CompoundTag saveKiln(BrickKilnBlockEntity kiln) {
        TagValueOutput output = output();
        kiln.saveAdditional(output);
        return output.buildResult();
    }
    private void check(boolean condition, String message) {
        if (!condition) { throw new AssertionError(message); }
        this.assertions++;
    }
    private static final class CountingHandler extends ItemStackHandler {
        private int dirty;
        private CountingHandler(int size) { super(size); }
        @Override protected void onContentsChanged(int slot) { this.dirty++; }
    }
}
