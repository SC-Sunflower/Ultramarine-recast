package com.voxelutopia.ultramarine.world.saveddata;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class TravellingMerchantSpawnData extends SavedData {

    private static final String SPAWN_CHANCE_TAG = "TravellingMerchantSpawnChance";
    public static final String FILE_NAME = "travelling_merchant_spawn_data";
    private static final int BASE_SPAWN_CHANCE = 25;
    static final Codec<TravellingMerchantSpawnData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf(SPAWN_CHANCE_TAG, BASE_SPAWN_CHANCE).forGetter(data -> data.spawnChance)
    ).apply(instance, TravellingMerchantSpawnData::new));
    public static final SavedDataType<TravellingMerchantSpawnData> TYPE = new SavedDataType<>(
            FILE_NAME, TravellingMerchantSpawnData::create, CODEC, null);

    private int spawnChance;

    protected TravellingMerchantSpawnData(){
        this.spawnChance = BASE_SPAWN_CHANCE;
    }

    private TravellingMerchantSpawnData(int spawnChance) {
        this.spawnChance = Math.max(BASE_SPAWN_CHANCE, Math.min(100, spawnChance));
    }

    public static TravellingMerchantSpawnData create(){
        return new TravellingMerchantSpawnData();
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
