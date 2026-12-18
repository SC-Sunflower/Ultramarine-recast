package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.pathfinder.PathComputationType;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class BottleGourdRegressionChecks {
    private BottleGourdRegressionChecks() {
    }

    public static int run() {
        int pathChecks = 0;
        for (var gourdState : BlockRegistry.BOTTLE_GOURD.get().getStateDefinition().getPossibleStates()) {
            for (var pathType : PathComputationType.values()) {
                require(!gourdState.isPathfindable(pathType), "gourd collision must be avoided by pathfinding");
                pathChecks++;
            }
        }
        var state = BlockRegistry.BOTTLE_GOURD.get().defaultBlockState();
        BottleGourdBlockEntity missingPotion = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        missingPotion.addCharge();
        missingPotion.setPotion(null);
        require(!missingPotion.hasCharges(), "missing potion data is treated as an empty gourd");

        BottleGourdBlockEntity gourd = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        gourd.setPotion(Potions.WATER.value());
        for (int i = 0; i < 5; i++) gourd.addCharge();
        require(gourd.canAddCharge(Potions.LEAPING.value()), "water does not prevent adding a potion");
        gourd.setPotion(Potions.LEAPING.value());
        gourd.addCharge();
        require(gourd.getCharges() == 1, "water charges do not become extra potion doses");

        BottleGourdBlockEntity fullWaterGourd = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        fullWaterGourd.setPotion(Potions.WATER.value());
        for (int i = 0; i < BottleGourdBlockEntity.MAX_CHARGE; i++) fullWaterGourd.addCharge();
        require(fullWaterGourd.getCharges() == BottleGourdBlockEntity.MAX_CHARGE,
                "a water-filled gourd reaches its maximum charge");
        require(!fullWaterGourd.canAddCharge(Potions.WATER.value()),
                "a full water-filled gourd rejects another water potion");
        require(!fullWaterGourd.canAddCharge(Potions.LEAPING.value()),
                "a full water-filled gourd rejects switching to another potion");

        require(fullWaterGourd.hasCharges(), "a full water gourd can be drunk");
        fullWaterGourd.shrinkCharge();
        require(fullWaterGourd.getCharges() == BottleGourdBlockEntity.MAX_CHARGE - 1
                && fullWaterGourd.canAddCharge(Potions.LEAPING.value()), "drinking water opens space for a potion");
        require(!gourd.canAddCharge(Potions.WATER.value()), "water cannot replace a stored potion");

        BottleGourdBlockEntity fullPotionGourd = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        fullPotionGourd.setPotion(Potions.LEAPING.value());
        for (int i = 0; i < BottleGourdBlockEntity.MAX_CHARGE; i++) fullPotionGourd.addCharge();
        require(!fullPotionGourd.canAddCharge(Potions.LEAPING.value()),
                "a full gourd rejects another dose of the same potion");
        fullPotionGourd.addCharge();
        require(fullPotionGourd.getCharges() == BottleGourdBlockEntity.MAX_CHARGE,
                "adding beyond the maximum does not increase stored charges");
        RegistryAccess provider = RegistryAccess.EMPTY;
        BottleGourdBlockEntity serverGourd = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        serverGourd.setPotion(Potions.LEAPING.value());
        for (int i = 0; i < BottleGourdBlockEntity.MAX_CHARGE; i++) serverGourd.addCharge();
        BottleGourdBlockEntity clientGourd = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        clientGourd.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, provider,
                serverGourd.getUpdateTag(provider)));
        require(clientGourd.getCharges() == BottleGourdBlockEntity.MAX_CHARGE
                        && clientGourd.getPotion().equals(Potions.LEAPING.value()),
                "client update data includes a full gourd's potion and charges");
        require(!clientGourd.canAddCharge(Potions.LEAPING.value()),
                "a synchronized full client gourd rejects another potion click");
        serverGourd.shrinkCharge();
        clientGourd.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, provider,
                serverGourd.getUpdateTag(provider)));
        require(clientGourd.getCharges() == BottleGourdBlockEntity.MAX_CHARGE - 1 && clientGourd.hasCharges(),
                "client update data reflects doses removed by drinking");
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
        gourd.saveAdditional(output);
        CompoundTag saved = output.buildResult();
        BottleGourdBlockEntity restored = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        restored.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, provider, saved));
        require(restored.getCharges() == 1 && restored.getPotion().equals(Potions.LEAPING.value()),
                "potion and charges round-trip through the 1.21.8 value I/O APIs");

        CompoundTag legacyTag = new CompoundTag();
        legacyTag.putString("Potion", "minecraft:leaping");
        legacyTag.putInt("Charges", 5);
        BottleGourdBlockEntity legacy = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        legacy.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, provider, legacyTag));
        require(legacy.getCharges() == 5 && legacy.getPotion().equals(Potions.LEAPING.value()),
                "legacy bottle-gourd NBT fields remain readable");
        return 16 + pathChecks;
    }

}
