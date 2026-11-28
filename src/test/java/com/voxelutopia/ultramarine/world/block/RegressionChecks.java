package com.voxelutopia.ultramarine.world.block;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.voxelutopia.ultramarine.data.loot.ReplaceToSingleItemLootModifier;
import com.voxelutopia.ultramarine.world.block.state.StackableBlockType;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableSource;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.Deserializers;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Runs real block state/loot methods without starting a client or a server. */
public final class RegressionChecks {
    private static int checks;

    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        allowTestBlocks();
        checkLongTableTransforms();
        checkDecorativeTransforms();
        checkHalfBlockCollision();
        checkArchaeologyWeights();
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
        LongTableBlock table = new LongTableBlock(BaseBlockProperty.WOOD.copy());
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
        DecorativeBlock block = new DecorativeBlock.Builder(BaseBlockProperty.WOOD).directional().diagonallyPlaceable().build();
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
        StackableHalfBlock block = new StackableHalfBlock(BaseBlockProperty.WOOD.copy());
        for (StackableBlockType type : StackableBlockType.values()) {
            BlockState state = block.defaultBlockState().setValue(StackableHalfBlock.TYPE, type);
            double height = block.getCollisionShape(state, null, BlockPos.ZERO, CollisionContext.empty()).max(Direction.Axis.Y);
            require(height == (type == StackableBlockType.SINGLE ? 0.5 : 1.0), "half block collision height");
        }
    }

    private static void checkArchaeologyWeights() {
        ReplaceToSingleItemLootModifier.register();
        LootTable original = LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(Items.EMERALD).setWeight(2))
                .add(LootItem.lootTableItem(Items.BRICK).setWeight(1))).build();
        Gson gson = Deserializers.createLootTableSerializer().create();
        for (String rarity : new String[]{"rare", "common"}) {
            ResourceLocation id = new ResourceLocation("minecraft", "archaeology/trail_ruins_" + rarity);
            LootTable replacement = LootTableEvents.REPLACE.invoker().replaceLootTable(null, null, id, original, LootTableSource.VANILLA);
            require(replacement != null, "archaeology replacement exists");
            JsonObject json = gson.toJsonTree(replacement).getAsJsonObject();
            var pools = json.getAsJsonArray("pools");
            require(pools.size() == 1, "single archaeology result pool");
            var entries = pools.get(0).getAsJsonObject().getAsJsonArray("entries");
            int vanillaWeight = entries.get(0).getAsJsonObject().get("weight").getAsInt()
                    + entries.get(1).getAsJsonObject().get("weight").getAsInt();
            int modWeight = entries.get(2).getAsJsonObject().get("weight").getAsInt();
            double chance = (double) modWeight / (vanillaWeight + modWeight);
            require(Math.abs(chance - (rarity.equals("rare") ? 0.1 : 0.2)) < 1e-12, "archaeology probability");
            require(LootTableEvents.REPLACE.invoker().replaceLootTable(null, null, id, original, LootTableSource.DATA_PACK) == null, "data pack override preserved");
        }
    }

    private static void require(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
}
