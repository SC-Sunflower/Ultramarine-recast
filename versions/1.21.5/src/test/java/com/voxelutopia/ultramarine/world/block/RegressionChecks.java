package com.voxelutopia.ultramarine.world.block;

import com.mojang.serialization.JsonOps;
import com.google.gson.JsonObject;
import com.voxelutopia.ultramarine.data.loot.ReplaceToSingleItemLootModifier;
import com.voxelutopia.ultramarine.world.block.state.StackableBlockType;
import com.voxelutopia.ultramarine.world.block.entity.BottleGourdBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableSource;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryOps;
import net.minecraft.core.Direction;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Runs real block state/loot methods without starting a client or a server. */
public final class RegressionChecks {
    private static int checks;
    private static RegistryAccess provider;

    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        provider = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        allowTestBlocks();
        checks += RenderingRegressionChecks.run();
        checkLongTableTransforms();
        checkDecorativeTransforms();
        checkHalfBlockCollision();
        registerLootFixtures();
        checkArchaeologyWeights();
        checkDirectionalSlabTransforms();
        checkPlacementAngles();
        checkRoofShapes();
        checkGourdPersistence();
        checkSnowInteractionBounds();
        checkTravellingMerchantDimensions();
        System.out.println("PASS: " + checks + " production behavior assertions (no game world started)");
    }

    private static void allowTestBlocks() {
        // Bootstrap freezes vanilla registries. This isolated JVM adds transient
        // block fixtures; no game world or persisted registry is modified.
        try {
            var frozen = MappedRegistry.class.getDeclaredField("frozen");
            frozen.setAccessible(true);
            frozen.setBoolean(BuiltInRegistries.BLOCK, false);
            var holders = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
            holders.setAccessible(true);
            holders.set(BuiltInRegistries.BLOCK, new java.util.IdentityHashMap<>());
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to initialize block test fixtures", exception);
        }
    }

    private static void checkLongTableTransforms() {
        LongTableBlock table = (LongTableBlock)BlockConstruction.create("test_long_table", () -> new LongTableBlock(BaseBlockProperty.WOOD.copy()));
        for (BlockState state : table.getStateDefinition().getPossibleStates()) {
            for (Rotation rotation : Rotation.values()) {
                BlockState actual = table.rotate(state, rotation);
                for (Direction end : Direction.Plane.HORIZONTAL) {
                    require(connected(actual, rotation.rotate(end)) == connected(state, end), "table rotation " + state + " / " + rotation);
                }
            }
            for (Mirror mirror : Mirror.values()) {
                BlockState actual = table.mirror(state, mirror);
                require(table.mirror(actual, mirror).equals(state), "table mirror involution");
                for (Direction end : Direction.Plane.HORIZONTAL) {
                    require(connected(actual, mirror.mirror(end)) == connected(state, end), "table mirror " + state + " / " + mirror);
                }
            }
        }
    }

    private static boolean connected(BlockState state, Direction direction) {
        if (state.getValue(LongTableBlock.AXIS) != direction.getAxis()) return false;
        boolean left = direction == Direction.EAST || direction == Direction.NORTH;
        return state.getValue(left ? LongTableBlock.LEFT : LongTableBlock.RIGHT);
    }

    private static void checkDecorativeTransforms() {
        DecorativeBlock block = (DecorativeBlock)BlockConstruction.create("test_decorative", () -> new DecorativeBlock.Builder(BaseBlockProperty.WOOD).directional().diagonallyPlaceable().build());
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            for (Mirror mirror : Mirror.values()) {
                BlockState transformed = block.mirror(state, mirror);
                require(transformed.getValue(DecorativeBlock.FACING) == mirror.mirror(state.getValue(DecorativeBlock.FACING)), "decorative facing");
                require(transformed.getValue(DecorativeBlock.HORIZONTAL_FACING_SHIFT) == mirror.mirror(state.getValue(DecorativeBlock.HORIZONTAL_FACING_SHIFT)), "decorative shift");
                require(block.mirror(transformed, mirror).equals(state), "decorative mirror involution");
            }
        }
    }

    private static void checkHalfBlockCollision() {
        StackableHalfBlock block = (StackableHalfBlock)BlockConstruction.create("test_half", () -> new StackableHalfBlock(BaseBlockProperty.WOOD.copy()));
        for (StackableBlockType type : StackableBlockType.values()) {
            BlockState state = block.defaultBlockState().setValue(StackableHalfBlock.TYPE, type);
            double height = block.getCollisionShape(state, null, BlockPos.ZERO, CollisionContext.empty()).max(Direction.Axis.Y);
            require(height == (type == StackableBlockType.SINGLE ? 0.5 : 1.0), "half block collision height");
        }
    }

    private static void registerLootFixtures() {
        // Isolated loot fixtures supply this mod's item identifiers without starting its initializer.
        try {
            var frozen = MappedRegistry.class.getDeclaredField("frozen");
            frozen.setAccessible(true);
            frozen.setBoolean(BuiltInRegistries.ITEM, false);
            var holders = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
            holders.setAccessible(true);
            holders.set(BuiltInRegistries.ITEM, new java.util.IdentityHashMap<>());
            for (String rarity : new String[]{"rare", "common"}) {
                String resource = "/data/ultramarine/loot_table/archaeology/trail_ruins_" + rarity + ".json";
                try (var stream = RegressionChecks.class.getResourceAsStream(resource)) {
                    var json = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                    for (var entry : json.getAsJsonArray("pools").get(0).getAsJsonObject().getAsJsonArray("entries")) {
                        ResourceLocation id = ResourceLocation.parse(entry.getAsJsonObject().get("name").getAsString());
                        if (!BuiltInRegistries.ITEM.containsKey(id)) net.minecraft.core.Registry.register(BuiltInRegistries.ITEM, id, new net.minecraft.world.item.Item(new net.minecraft.world.item.Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
                    }
                }
            }
        } catch (ReflectiveOperationException | java.io.IOException exception) {
            throw new IllegalStateException("Cannot initialize loot fixtures", exception);
        }
    }

    private static void checkArchaeologyWeights() {
        ReplaceToSingleItemLootModifier.register();
        LootTable original = LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(Items.EMERALD).setWeight(2))
                .add(LootItem.lootTableItem(Items.BRICK).setWeight(1))).build();
        
        for (String rarity : new String[]{"rare", "common"}) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("minecraft", "archaeology/trail_ruins_" + rarity);
            LootTable replacement = LootTableEvents.REPLACE.invoker().replaceLootTable(ResourceKey.create(Registries.LOOT_TABLE, id), original, LootTableSource.VANILLA);
            require(replacement != null, "archaeology replacement exists");
            JsonObject json = LootTable.DIRECT_CODEC.encodeStart(RegistryOps.create(JsonOps.INSTANCE, provider), replacement).getOrThrow(IllegalStateException::new).getAsJsonObject();
            var pools = json.getAsJsonArray("pools");
            require(pools.size() == 1, "single archaeology result pool");
            var entries = pools.get(0).getAsJsonObject().getAsJsonArray("entries");
            int vanillaWeight = entries.get(0).getAsJsonObject().get("weight").getAsInt()
                    + entries.get(1).getAsJsonObject().get("weight").getAsInt();
            int modWeight = entries.get(2).getAsJsonObject().get("weight").getAsInt();
            double chance = (double) modWeight / (vanillaWeight + modWeight);
            require(Math.abs(chance - (rarity.equals("rare") ? 0.1 : 0.2)) < 1e-12, "archaeology probability");
            require(LootTableEvents.REPLACE.invoker().replaceLootTable(ResourceKey.create(Registries.LOOT_TABLE, id), original, LootTableSource.DATA_PACK) == null, "data pack override preserved");
        }
    }

    private static void checkDirectionalSlabTransforms() {
        BaseHorizontalDirectionalSlab slab = (BaseHorizontalDirectionalSlab)BlockConstruction.create("test_slab", () -> new BaseHorizontalDirectionalSlab(BaseBlockProperty.TILE.copy()));
        for (BlockState state : slab.getStateDefinition().getPossibleStates()) {
            for (Rotation rotation : Rotation.values()) {
                BlockState actual = slab.rotate(state, rotation);
                require(actual.getValue(BaseHorizontalDirectionalSlab.FACING) == rotation.rotate(state.getValue(BaseHorizontalDirectionalSlab.FACING)), "ridge slab facing rotation");
                require(actual.getValue(BaseHorizontalDirectionalSlab.TYPE) == state.getValue(BaseHorizontalDirectionalSlab.TYPE), "ridge slab layer preserved");
                require(actual.getValue(BaseHorizontalDirectionalSlab.WATERLOGGED) == state.getValue(BaseHorizontalDirectionalSlab.WATERLOGGED), "ridge slab water preserved");
            }
            for (Mirror mirror : Mirror.values()) {
                BlockState actual = slab.mirror(state, mirror);
                require(actual.getValue(BaseHorizontalDirectionalSlab.FACING) == mirror.mirror(state.getValue(BaseHorizontalDirectionalSlab.FACING)), "ridge slab facing mirror");
                require(slab.mirror(actual, mirror).equals(state), "ridge slab double mirror restores state");
                require(actual.getValue(BaseHorizontalDirectionalSlab.TYPE) == state.getValue(BaseHorizontalDirectionalSlab.TYPE), "ridge slab mirror layer preserved");
                require(actual.getValue(BaseHorizontalDirectionalSlab.WATERLOGGED) == state.getValue(BaseHorizontalDirectionalSlab.WATERLOGGED), "ridge slab mirror water preserved");
            }
        }
    }

    private static void checkPlacementAngles() {
        for (int octant = 0; octant < 8; octant++) {
            float center = octant * 45.0F;
            for (int turn = -4; turn <= 4; turn++) {
                require(DiagonallyPlaceable.octaRotation(center + turn * 360.0F) == octant, "multi-turn placement direction");
                require(DiagonallyPlaceable.octaRotation(center - 22.5F + turn * 360.0F) == octant, "lower octant boundary");
                require(DiagonallyPlaceable.octaRotation(center + 22.5F + turn * 360.0F) == ((octant + 1) & 7), "upper octant boundary");
                require(DiagonallyPlaceable.octaRotation(center + 22.49F + turn * 360.0F) == octant, "inside octant boundary");
            }
        }
    }

    private static void checkRoofShapes() {
        for (RoofTiles.RoofTileType type : RoofTiles.RoofTileType.values()) {
            RoofTiles tile = (RoofTiles)BlockConstruction.create("test_roof_" + type, () -> new RoofTiles(DyeColor.BLACK, type));
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                for (boolean shifted : new boolean[]{false, true}) {
                    BlockState state = tile.defaultBlockState().setValue(RoofTiles.FACING, facing).setValue(RoofTiles.SHIFTED, shifted);
                    var first = tile.getShape(state, null, BlockPos.ZERO, CollisionContext.empty());
                    require(first == tile.getShape(state, null, BlockPos.ZERO, CollisionContext.empty()), "roof shape reused");
                    require(first.min(Direction.Axis.Y) == (shifted ? -0.5 : 0.0), "roof shape base height");
                    require(first.max(Direction.Axis.Y) == (type == RoofTiles.RoofTileType.STAIRS ? 1.0 : 0.5) - (shifted ? 0.5 : 0.0), "roof shape upper height");
                }
            }
        }
    }

    private static final class GourdFixture extends BottleGourdBlockEntity {
        GourdFixture() {
            super(BlockEntityType.CHEST, BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
        }
    }

    private static void checkGourdPersistence() {
        GourdFixture gourd = new GourdFixture();
        require(!gourd.hasCharges() && gourd.takePotionCharge().isEmpty(), "new gourd is empty");
        require(!gourd.addPotionCharge(null), "empty potion rejected");
        for (int charge = 1; charge <= BottleGourdBlockEntity.MAX_CHARGE; charge++) {
            require(gourd.addPotionCharge(Potions.HEALING.value()), "instant potion accepted");
            require(gourd.getCharges() == charge, "one potion adds one charge");
        }
        require(!gourd.addPotionCharge(Potions.HEALING.value()), "full gourd rejected");
        require(!gourd.addPotionCharge(Potions.SWIFTNESS.value()), "mixed potion rejected");
        GourdFixture clientSnapshot = new GourdFixture();
        clientSnapshot.loadWithComponents(gourd.getUpdateTag(provider), provider);
        require(clientSnapshot.getCharges() == 6 && clientSnapshot.getPotion() == Potions.HEALING.value(), "initial chunk update contains potion and charges");
        for (int charge = 5; charge >= 0; charge--) {
            require(gourd.takePotionCharge().orElse(null) == Potions.HEALING.value(), "drink returns stored instant potion");
            require(gourd.getCharges() == charge, "drink consumes one charge");
            clientSnapshot.loadWithComponents(gourd.getUpdateTag(provider), provider);
            require(clientSnapshot.getCharges() == charge, "later update contains remaining charges");
        }
        require(!gourd.hasCharges() && gourd.takePotionCharge().isEmpty(), "empty gourd cannot overdraw");
        require(gourd.addPotionCharge(Potions.SWIFTNESS.value()), "empty gourd can change potion type");
        GourdFixture restored = new GourdFixture();
        restored.loadWithComponents(gourd.saveWithoutMetadata(provider), provider);
        require(restored.getPotion() == Potions.SWIFTNESS.value() && restored.getCharges() == 1, "duration potion survives persistence");
        CompoundTag corrupt = new CompoundTag();
        corrupt.putString("Potion", "INVALID POTION");
        corrupt.putInt("Charges", 1000);
        corrupt.putBoolean("Filled", true);
        restored.loadWithComponents(corrupt, provider);
        require(!restored.hasCharges() && restored.getCharges() == 0, "invalid potion data recovers empty");
        corrupt.putString("Potion", "minecraft:swiftness");
        restored.loadWithComponents(corrupt, provider);
        require(restored.getCharges() == BottleGourdBlockEntity.MAX_CHARGE, "charge count clamped to capacity");
    }

    private static void checkSnowInteractionBounds() {
        RoofRidge ridge = (RoofRidge)BlockConstruction.create("test_snow_ridge", () -> new RoofRidge(DyeColor.BLACK, SnowRoofRidge.RoofRidgeType.UPPER));
        for (int layers = 0; layers <= 15; layers++) {
            BlockState state = ridge.defaultBlockState().setValue(SnowRoofRidge.SNOW_LAYERS, layers);
            require(SnowRoofRidge.canAddSnow(state) == (layers < 15), "snowball accepted only below maximum snow layers");
            require(SnowRoofRidge.canRemoveSnow(state) == (layers > 0), "shovel accepted only above zero snow layers");
        }
    }

    private static void checkTravellingMerchantDimensions() {
        try {
            var frozen = MappedRegistry.class.getDeclaredField("frozen");
            frozen.setAccessible(true);
            frozen.setBoolean(BuiltInRegistries.ENTITY_TYPE, false);
            var holders = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
            holders.setAccessible(true);
            holders.set(BuiltInRegistries.ENTITY_TYPE, new java.util.IdentityHashMap<>());
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to initialize entity test fixtures", exception);
        }
        com.voxelutopia.ultramarine.data.registry.EntityTypeRegistry.registerModEntities();
        var dimensions = com.voxelutopia.ultramarine.data.registry.EntityTypeRegistry.TRAVELLING_MERCHANT.getDimensions();
        require(dimensions.width() == 0.6F && dimensions.height() == 2.0F, "travelling merchant has human-sized dimensions");
    }

    private static void require(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
}
