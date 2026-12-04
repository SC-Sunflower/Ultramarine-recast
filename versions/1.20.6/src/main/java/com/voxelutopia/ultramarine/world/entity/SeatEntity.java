package com.voxelutopia.ultramarine.world.entity;

import com.voxelutopia.ultramarine.data.registry.EntityTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SeatEntity extends Entity {
    private final int MAX_LIFE = 20;
    private int life = 0;
    private BlockPos chairBlockPos = BlockPos.ZERO;

    public SeatEntity(EntityType<? extends SeatEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public SeatEntity(Level level, Vec3 pos) {
        this(EntityTypeRegistry.SEAT.get(), level);
        this.moveTo(pos);
        this.chairBlockPos = this.blockPosition();
    }

    public SeatEntity(Level level, Vec3 pos, BlockPos chairBlockPos) {
        this(level, pos);
        this.chairBlockPos = chairBlockPos.immutable();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.getPassengers().isEmpty() || this.level().isEmptyBlock(this.chairBlockPos)) {
                this.life++;
            } else {
                this.life = 0;
            }

            if (this.life > MAX_LIFE) {
                this.discard();
            }
        }
    }

    public double getPassengersRidingOffset() {
        return 0.0;
    }

    @Override
    protected boolean canRide(Entity entity) {
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag pCompound) {
        this.life = pCompound.getInt("Life");
        if (pCompound.contains("ChairX") && pCompound.contains("ChairY") && pCompound.contains("ChairZ")) {
            this.chairBlockPos = new BlockPos(pCompound.getInt("ChairX"), pCompound.getInt("ChairY"), pCompound.getInt("ChairZ"));
        } else {
            this.chairBlockPos = this.blockPosition();
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag pCompound) {
        pCompound.putInt("Life", this.life);
        pCompound.putInt("ChairX", this.chairBlockPos.getX());
        pCompound.putInt("ChairY", this.chairBlockPos.getY());
        pCompound.putInt("ChairZ", this.chairBlockPos.getZ());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }
}
