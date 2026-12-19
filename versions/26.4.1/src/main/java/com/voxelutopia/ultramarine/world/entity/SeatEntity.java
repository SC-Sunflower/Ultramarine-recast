package com.voxelutopia.ultramarine.world.entity;

import com.voxelutopia.ultramarine.data.registry.EntityTypeRegistry;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class SeatEntity extends Entity {

    private final int MAX_LIFE = 20;
    private int life;
    private BlockPos chairBlockPos = BlockPos.ZERO;

    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(SeatEntity.class, EntityDataSerializers.INT);

    public SeatEntity(EntityType<? extends SeatEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.life = 0;
    }

    public SeatEntity(Level level, Vec3 pos) {
        this(EntityTypeRegistry.SEAT.get(), level);
        this.setPos(pos);
        this.chairBlockPos = this.blockPosition();
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            if (this.getPassengers().isEmpty() || this.level().isEmptyBlock(this.chairBlockPos)) {
                this.life++;
            } else {
                this.life = 0;
            }
            if (this.life > MAX_LIFE) this.discard();
        }
    }

    @Override
    protected boolean canRide(@NotNull Entity entity) {
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(LIFE, 0);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput pCompound) {
        this.life = pCompound.getIntOr("Life", 0);
        this.chairBlockPos = new BlockPos(pCompound.getIntOr("ChairX", this.blockPosition().getX()), pCompound.getIntOr("ChairY", this.blockPosition().getY()), pCompound.getIntOr("ChairZ", this.blockPosition().getZ()));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput pCompound) {
        pCompound.putInt("Life", life);
        pCompound.putInt("ChairX", this.chairBlockPos.getX());
        pCompound.putInt("ChairY", this.chairBlockPos.getY());
        pCompound.putInt("ChairZ", this.chairBlockPos.getZ());
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
}
