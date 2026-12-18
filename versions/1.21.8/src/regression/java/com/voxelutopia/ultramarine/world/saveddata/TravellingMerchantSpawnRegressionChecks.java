package com.voxelutopia.ultramarine.world.saveddata;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class TravellingMerchantSpawnRegressionChecks {
    private static final String SPAWN_CHANCE_TAG = "TravellingMerchantSpawnChance";

    private TravellingMerchantSpawnRegressionChecks() {
    }

    public static int run() {
        CompoundTag legacyTag = new CompoundTag();
        legacyTag.putInt(SPAWN_CHANCE_TAG, 75);
        TravellingMerchantSpawnData loaded = TravellingMerchantSpawnData.CODEC.parse(NbtOps.INSTANCE, legacyTag)
                .result().orElseThrow();
        require(loaded.getSpawnChance() == 75, "saved spawn chance loads from the previous NBT shape");

        CompoundTag savedTag = (CompoundTag) TravellingMerchantSpawnData.CODEC.encodeStart(NbtOps.INSTANCE, loaded)
                .result().orElseThrow();
        require(savedTag.getIntOr(SPAWN_CHANCE_TAG, 0) == 75,
                "saved spawn chance writes the previous NBT field");

        TravellingMerchantSpawnData missingField = TravellingMerchantSpawnData.CODEC.parse(
                NbtOps.INSTANCE, new CompoundTag()).result().orElseThrow();
        require(missingField.getSpawnChance() == 25, "missing spawn chance defaults to the base value");
        return 3;
    }

}
