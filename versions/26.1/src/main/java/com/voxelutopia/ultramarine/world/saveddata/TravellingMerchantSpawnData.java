package com.voxelutopia.ultramarine.world.saveddata;

import com.mojang.serialization.Codec;
import com.voxelutopia.ultramarine.Ultramarine;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class TravellingMerchantSpawnData extends SavedData {
    private static final String SPAWN_CHANCE_TAG = "TravellingMerchantSpawnChance";
    public static final String FILE_NAME = "travelling_merchant_spawn_data";
    private static final int BASE_SPAWN_CHANCE = 25;
    public static final Codec<TravellingMerchantSpawnData> CODEC = Codec.INT.optionalFieldOf(SPAWN_CHANCE_TAG, BASE_SPAWN_CHANCE)
            .xmap(TravellingMerchantSpawnData::new, TravellingMerchantSpawnData::getSpawnChance).codec();
    public static final SavedDataType<TravellingMerchantSpawnData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Ultramarine.MOD_ID, FILE_NAME), TravellingMerchantSpawnData::create, CODEC, null);
    private int spawnChance;

    private TravellingMerchantSpawnData(int spawnChance) {
        this.spawnChance = Math.clamp(spawnChance, BASE_SPAWN_CHANCE, 100);
    }

    public static TravellingMerchantSpawnData create() {
        return new TravellingMerchantSpawnData(BASE_SPAWN_CHANCE);
    }

    public int getSpawnChance() { return this.spawnChance; }
    public void setSpawnChance(int spawnChance) {
        this.spawnChance = Math.clamp(spawnChance, BASE_SPAWN_CHANCE, 100);
        this.setDirty();
    }
    public void increaseSpawnChance() { this.setSpawnChance(this.spawnChance + 25); }
    public void resetSpawnChance() { this.setSpawnChance(BASE_SPAWN_CHANCE); }
}
