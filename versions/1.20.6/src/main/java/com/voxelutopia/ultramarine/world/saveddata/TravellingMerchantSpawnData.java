package com.voxelutopia.ultramarine.world.saveddata;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

public class TravellingMerchantSpawnData extends SavedData {

    private static final String SPAWN_CHANCE_TAG = "TravellingMerchantSpawnChance";
    public static final String FILE_NAME = "travelling_merchant_spawn_data";
    private static final int BASE_SPAWN_CHANCE = 25;

    private int spawnChance;

    protected TravellingMerchantSpawnData(){
        this.spawnChance = BASE_SPAWN_CHANCE;
    }

    protected TravellingMerchantSpawnData(CompoundTag tag){
        this.spawnChance = BASE_SPAWN_CHANCE;
        if (tag.contains(SPAWN_CHANCE_TAG)){
            this.spawnChance = Math.max(BASE_SPAWN_CHANCE, Math.min(100, tag.getInt(SPAWN_CHANCE_TAG)));
        }
    }

    public static TravellingMerchantSpawnData create(){
        return new TravellingMerchantSpawnData();
    }

    public static TravellingMerchantSpawnData load(CompoundTag tag){
        return new TravellingMerchantSpawnData(tag);
    }

    @Override
    public @NotNull CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putInt(SPAWN_CHANCE_TAG, spawnChance);
        return tag;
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
