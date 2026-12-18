package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.TagValueInput;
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

        BottleGourdBlockEntity fullWater = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        fullWater.setPotion(Potions.WATER.value());
        for (int i = 0; i < BottleGourdBlockEntity.MAX_CHARGE; i++) fullWater.addCharge();
        require(fullWater.getCharges() == BottleGourdBlockEntity.MAX_CHARGE, "water fills the gourd to its capacity");
        require(!fullWater.canAddCharge(Potions.WATER.value()), "a full water gourd rejects another water potion");
        require(!fullWater.canAddCharge(Potions.LEAPING.value()), "a full water gourd rejects another potion");

        require(fullWater.hasCharges(), "a full water gourd can be drunk");
        fullWater.shrinkCharge();
        require(fullWater.getCharges() == BottleGourdBlockEntity.MAX_CHARGE - 1
                && fullWater.canAddCharge(Potions.LEAPING.value()), "drinking water opens space for a potion");
        require(!gourd.canAddCharge(Potions.WATER.value()), "water cannot replace a stored potion");

        BottleGourdBlockEntity fullPotion = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        fullPotion.setPotion(Potions.LEAPING.value());
        for (int i = 0; i < BottleGourdBlockEntity.MAX_CHARGE; i++) fullPotion.addCharge();
        require(!fullPotion.canAddCharge(Potions.LEAPING.value()), "a full potion gourd rejects another dose");
        fullPotion.addCharge();
        require(fullPotion.getCharges() == BottleGourdBlockEntity.MAX_CHARGE, "adding at capacity does not exceed the limit");

        BottleGourdBlockEntity serverGourd = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        serverGourd.setPotion(Potions.LEAPING.value());
        for (int i = 0; i < 3; i++) serverGourd.addCharge();
        BottleGourdBlockEntity clientGourd = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        clientGourd.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY,
                serverGourd.getUpdateTag(RegistryAccess.EMPTY)));
        require(clientGourd.getCharges() == 3 && clientGourd.getPotion().equals(Potions.LEAPING.value()),
                "client update data contains the active potion and remaining charges");
        serverGourd.shrinkCharge();
        clientGourd.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY,
                serverGourd.getUpdateTag(RegistryAccess.EMPTY)));
        require(clientGourd.getCharges() == 2 && clientGourd.hasCharges(),
                "client update data reflects doses removed from the gourd");
        return 13 + pathChecks;
    }

}
