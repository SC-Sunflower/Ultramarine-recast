package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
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
        require(fullWaterGourd.getCharges() == BottleGourdBlockEntity.MAX_CHARGE, "water charges respect the gourd capacity");
        require(!fullWaterGourd.canAddCharge(Potions.WATER.value()), "a full water gourd rejects another water potion");
        require(!fullWaterGourd.canAddCharge(Potions.LEAPING.value()), "a full water gourd rejects switching to another potion");
        fullWaterGourd.addCharge();
        require(fullWaterGourd.getCharges() == BottleGourdBlockEntity.MAX_CHARGE, "adding beyond capacity does not increase water charges");

        require(fullWaterGourd.hasCharges(), "a full water gourd can be drunk");
        fullWaterGourd.shrinkCharge();
        require(fullWaterGourd.getCharges() == BottleGourdBlockEntity.MAX_CHARGE - 1
                && fullWaterGourd.canAddCharge(Potions.LEAPING.value()), "drinking water opens space for a potion");
        require(!gourd.canAddCharge(Potions.WATER.value()), "water cannot replace a stored potion");

        BottleGourdBlockEntity fullPotionGourd = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        fullPotionGourd.setPotion(Potions.LEAPING.value());
        for (int i = 0; i < BottleGourdBlockEntity.MAX_CHARGE; i++) fullPotionGourd.addCharge();
        require(!fullPotionGourd.canAddCharge(Potions.LEAPING.value()), "a full potion gourd rejects another matching potion");
        fullPotionGourd.addCharge();
        require(fullPotionGourd.getCharges() == BottleGourdBlockEntity.MAX_CHARGE, "adding beyond capacity does not increase potion charges");

        BottleGourdBlockEntity syncedGourd = new BottleGourdBlockEntity(BlockPos.ZERO, state);
        syncedGourd.setPotion(Potions.LEAPING.value());
        syncedGourd.addCharge();
        syncedGourd.addCharge();
        var updateTag = syncedGourd.getUpdateTag(RegistryAccess.EMPTY);
        require(updateTag.getStringOr("Potion", "").equals("minecraft:leaping") && updateTag.getIntOr("Charges", 0) == 2,
                "client update tag includes the gourd potion and dose count");
        syncedGourd.shrinkCharge();
        updateTag = syncedGourd.getUpdateTag(RegistryAccess.EMPTY);
        require(updateTag.getStringOr("Potion", "").equals("minecraft:leaping") && updateTag.getIntOr("Charges", 0) == 1,
                "client update tag reflects doses consumed from the gourd");
        return 14 + pathChecks;
    }

}
