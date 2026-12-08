package com.voxelutopia.ultramarine.world.saveddata;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class TravellingMerchantSpawnData extends SavedData {

    private static final String SPAWN_CHANCE_TAG = "TravellingMerchantSpawnChance";
    public static final String FILE_NAME = "travelling_merchant_spawn_data";
    private static final int BASE_SPAWN_CHANCE = 25;
    public static final SavedDataType<TravellingMerchantSpawnData> TYPE = new SavedDataType<>(
            FILE_NAME,
            TravellingMerchantSpawnData::new,
            Codec.INT.fieldOf(SPAWN_CHANCE_TAG).xmap(TravellingMerchantSpawnData::new,
                    TravellingMerchantSpawnData::getSpawnChance).codec(),
            null);

    private int spawnChance;

    protected TravellingMerchantSpawnData(){
        this.spawnChance = BASE_SPAWN_CHANCE;
    }

    private TravellingMerchantSpawnData(int spawnChance) {
        this.spawnChance = Math.max(BASE_SPAWN_CHANCE, Math.min(100, spawnChance));
    }

    public int getSpawnChance() {
        return spawnChance;
    }

    private void setSpawnChanceInternal(int spawnChance){
        this.spawnChance = spawnChance;
        setDirty();
    }

    public void setSpawnChance(int spawnChance){
        setSpawnChanceInternal(spawnChance);
    }

    public void increaseSpawnChance(){
        setSpawnChanceInternal(Math.min(getSpawnChance() + 25, 100));
    }

    public void resetSpawnChance(){
        setSpawnChanceInternal(BASE_SPAWN_CHANCE);
    }

}
