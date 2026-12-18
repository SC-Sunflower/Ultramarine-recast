package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.world.block.DecorativeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class CenserRegressionChecks {
    private CenserRegressionChecks() {
    }

    public static int run() {
        require(!CenserBlockEntity.shouldFinishIncense(false, 0), "an idle censer needs no repeated finish operation");
        require(!CenserBlockEntity.shouldFinishIncense(true, 1), "a burning censer continues while time remains");
        require(CenserBlockEntity.shouldFinishIncense(true, 0), "a lit censer finishes when burn time expires");
        RegistryAccess provider = RegistryAccess.EMPTY;
        var state = BlockRegistry.BRONZE_CENSER.get().defaultBlockState().setValue(DecorativeBlock.LIT, true);
        CenserBlockEntity censer = new CenserBlockEntity(BlockPos.ZERO, state);
        CompoundTag legacyTag = new CompoundTag();
        legacyTag.putInt("BurnTime", 460);
        censer.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, provider, legacyTag));
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
        censer.saveAdditional(output);
        require(output.buildResult().getIntOr("BurnTime", 0) == 460,
                "censer burn time reads and writes its previous NBT field through value I/O");
        require(loadBurnTime(-1, true) == 0, "negative saved incense time is clamped to zero");
        require(loadBurnTime(5000, true) == 1200, "saved incense time cannot exceed one stick");
        require(loadBurnTime(460, false) == 0, "an unlit censer ignores stale saved burn time");
        return 7;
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
