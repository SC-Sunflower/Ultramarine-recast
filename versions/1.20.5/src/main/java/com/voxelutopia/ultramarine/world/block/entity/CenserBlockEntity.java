package com.voxelutopia.ultramarine.world.block.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import com.voxelutopia.ultramarine.world.block.DecorativeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class CenserBlockEntity extends BlockEntity {
    public static final Codec<CenserBlockEntity> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(entity -> entity.worldPosition),
                BlockState.CODEC.fieldOf("blockState").forGetter(entity -> entity.getBlockState()),
                Codec.INT.fieldOf("remainingTime").forGetter(entity -> entity.remainingTime),
                Codec.BOOL.fieldOf("lit").forGetter(entity -> entity.getBlockState()
                        .getOptionalValue(DecorativeBlock.LIT).orElse(false))
            )
            .apply(instance, (pos, state, remainingTime, lit) -> {
                CenserBlockEntity entity = new CenserBlockEntity(pos, state);
                entity.remainingTime = clampBurnTime(remainingTime,
                        lit && state.getOptionalValue(DecorativeBlock.LIT).orElse(false));
                return entity;
            })
    );
    public static final int BURN_TIME = 1200;
    private int remainingTime = 0;

    public static int clampBurnTime(int remainingTime) {
        return Math.max(0, Math.min(BURN_TIME, remainingTime));
    }

    public static int clampBurnTime(int remainingTime, boolean lit) {
        return lit ? clampBurnTime(remainingTime) : 0;
    }

    public CenserBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.CENSER.get(), pos, state);
    }

    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, CenserBlockEntity pBlockEntity) {
        if (pLevel.isClientSide) {
            return;
        }

        boolean lit = pState.getValue(DecorativeBlock.LIT);
        if (pBlockEntity.remainingTime > 0) {
            pBlockEntity.remainingTime = lit ? pBlockEntity.remainingTime - 1 : 0;
            // Persist the countdown without notifying comparators on every tick.
            pLevel.blockEntityChanged(pPos);
            if (lit && pLevel.getGameTime() % 80L == 0L) {
                pLevel.getEntitiesOfClass(LivingEntity.class, new AABB(pPos).inflate(10))
                        .forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0)));
            }
        }
        if (lit && pBlockEntity.remainingTime <= 0) {
            pBlockEntity.finishIncense(pLevel, pPos, pState);
        }
    }

    public void lightIncense(Level pLevel, BlockPos pPos, BlockState pState) {
        if (pLevel.isClientSide) {
            return;
        }
        this.remainingTime = BURN_TIME;
        pLevel.setBlock(pPos, (BlockState)pState.setValue(DecorativeBlock.LIT, true), 3);
        this.setChanged();
    }

    public void finishIncense(Level pLevel, BlockPos pPos, BlockState pState) {
        if (pLevel.isClientSide) {
            return;
        }
        this.remainingTime = 0;
        pLevel.setBlock(pPos, (BlockState)pState.setValue(DecorativeBlock.LIT, false), 3);
        this.setChanged();
    }

    public int getRemainingTime() {
        return this.remainingTime;
    }

    @Override
    protected void loadAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
        super.loadAdditional(pTag, provider);
        BlockState state = this.getBlockState();
        this.remainingTime = clampBurnTime(pTag.getInt("BurnTime"),
                state.getOptionalValue(DecorativeBlock.LIT).orElse(false));
    }

    @Override
    protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider provider) {
        super.saveAdditional(pTag, provider);
        pTag.putInt("BurnTime", this.remainingTime);
    }
}
