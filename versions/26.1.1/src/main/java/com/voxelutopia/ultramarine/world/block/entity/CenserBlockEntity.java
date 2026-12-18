package com.voxelutopia.ultramarine.world.block.entity;

import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import static com.voxelutopia.ultramarine.world.block.DecorativeBlock.LIT;

public class CenserBlockEntity extends BlockEntity {

    private static final int BURN_TIME = 1200;
    private int remainingTime = 0;

    public CenserBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.CENSER.get(), pos, state);
    }

    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, CenserBlockEntity pBlockEntity) {
        boolean lit = pState.getValue(LIT);
        if (pBlockEntity.remainingTime > 0) {
            pBlockEntity.remainingTime = lit ? pBlockEntity.remainingTime - 1 : 0;
            // Persist the countdown without notifying comparators on every tick.
            pLevel.blockEntityChanged(pPos);
            if (lit && pLevel.getGameTime() % 80L == 0L) {
                pLevel.getEntitiesOfClass(LivingEntity.class, new AABB(pPos).inflate(10))
                        .forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0)));
            }
        }
        if (shouldFinishIncense(lit, pBlockEntity.remainingTime)) {
            pBlockEntity.finishIncense(pLevel, pPos, pState);
        }
    }

    static boolean shouldFinishIncense(boolean lit, int remainingTime) {
        return lit && remainingTime <= 0;
    }

    static boolean canModifyIncense(boolean isClientSide) {
        return !isClientSide;
    }

    static int clampBurnTime(int burnTime, boolean lit) {
        return lit ? Math.max(0, Math.min(BURN_TIME, burnTime)) : 0;
    }

    public void lightIncense(Level pLevel, BlockPos pPos, BlockState pState) {
        if (!canModifyIncense(pLevel.isClientSide())) return;
        this.remainingTime = BURN_TIME;
        pLevel.setBlock(pPos, pState.setValue(LIT, true), Block.UPDATE_ALL);
        this.setChanged();
    }

    public void finishIncense(Level pLevel, BlockPos pPos, BlockState pState) {
        if (!canModifyIncense(pLevel.isClientSide())) return;
        this.remainingTime = 0;
        pLevel.setBlock(pPos, pState.setValue(LIT, false), Block.UPDATE_ALL);
        this.setChanged();
    }

    public int getRemainingTime() {
        return this.remainingTime;
    }

    @Override
    protected void loadAdditional(ValueInput pTag) {
        super.loadAdditional(pTag);
        this.remainingTime = clampBurnTime(pTag.getIntOr("BurnTime", 0), this.getBlockState().getValue(LIT));
    }

    @Override
    protected void saveAdditional(ValueOutput pTag) {
        super.saveAdditional(pTag);
        pTag.putInt("BurnTime", this.remainingTime);
    }
}
