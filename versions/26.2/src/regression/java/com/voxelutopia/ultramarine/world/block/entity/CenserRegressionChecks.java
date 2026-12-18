package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.world.block.DecorativeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;

import static com.voxelutopia.ultramarine.Assertions.require;

public final class CenserRegressionChecks {
    private CenserRegressionChecks() {
    }

    public static int run() {
        require(!CenserBlockEntity.shouldFinishIncense(false, 0), "an idle censer needs no repeated finish operation");
        require(!CenserBlockEntity.shouldFinishIncense(true, 1), "a burning censer continues while time remains");
        require(CenserBlockEntity.shouldFinishIncense(true, 0), "a lit censer finishes when burn time expires");
        require(loadBurnTime(-20, true) == 0, "negative saved incense time is clamped to zero");
        require(loadBurnTime(5000, true) == CenserBlockEntity.BURN_TIME, "oversized saved incense time is clamped to its maximum");
        require(CenserBlockEntity.canModifyIncense(false), "incense state can change on the server");
        require(!CenserBlockEntity.canModifyIncense(true), "incense state cannot change on the client");
        require(loadBurnTime(460, false) == 0, "an unlit censer ignores stale saved burn time");
        require(loadBurnTime(460, true) == 460, "a lit censer keeps its remaining burn time");
        return 9;
    }

    private static int loadBurnTime(int value, boolean lit) {
        var state = BlockRegistry.BRONZE_CENSER.get().defaultBlockState().setValue(DecorativeBlock.LIT, lit);
        var censer = new CenserBlockEntity(BlockPos.ZERO, state);
        var tag = new CompoundTag();
        tag.putInt("BurnTime", value);
        censer.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.EMPTY, tag));
        return censer.getRemainingTime();
    }
}
