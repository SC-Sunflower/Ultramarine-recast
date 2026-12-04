package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import com.voxelutopia.ultramarine.world.block.entity.BottleGourdBlockEntity;
import com.voxelutopia.ultramarine.data.storage.ItemHandlerHelper;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BottleGourd extends DecorativeBlock implements EntityBlock {
    public static final VoxelShape GOURD = Block.box(5.0, 0.0, 5.0, 11.0, 14.0, 11.0);

    public BottleGourd(DecorativeBlock.Builder builder) {
        super(builder);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack item, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        Optional<BottleGourdBlockEntity> optionalBlockEntity = pLevel.getBlockEntity(pPos, BlockEntityRegistry.BOTTLE_GOURD.get());
        if (optionalBlockEntity.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        BottleGourdBlockEntity blockEntity = optionalBlockEntity.get();
        if (item.is(Items.POTION)) {
            Holder<Potion> potion = item.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                    .potion().orElse(Potions.WATER);
            if (!blockEntity.canAddPotionCharge(potion)) {
                return ItemInteractionResult.FAIL;
            }
            if (pLevel.isClientSide) {
                return ItemInteractionResult.SUCCESS;
            }
            if (!blockEntity.addPotionCharge(potion)) {
                return ItemInteractionResult.CONSUME;
            }
            if (!pPlayer.getAbilities().instabuild) {
                item.shrink(1);
                ItemHandlerHelper.giveItemToPlayer(pPlayer, new ItemStack(Items.GLASS_BOTTLE));
            }
            pLevel.playSound(null, pPos, SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 1.0F, 1.0F);
            return ItemInteractionResult.CONSUME;
        }

        return super.useItemOn(item, pState, pLevel, pPos, pPlayer, pHand, pHit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHit) {
        Optional<BottleGourdBlockEntity> optionalBlockEntity = pLevel.getBlockEntity(pPos, BlockEntityRegistry.BOTTLE_GOURD.get());
        if (optionalBlockEntity.isEmpty()) {
            return InteractionResult.PASS;
        }
        BottleGourdBlockEntity blockEntity = optionalBlockEntity.get();

        if (!blockEntity.hasCharges()) {
            return super.useWithoutItem(pState, pLevel, pPos, pPlayer, pHit);
        }
        if (pLevel.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        Optional<Holder<Potion>> charge = blockEntity.takePotionCharge();
        if (charge.isPresent()) {
            for (MobEffectInstance effect : charge.get().value().getEffects()) {
                if (effect.getEffect().value().isInstantenous()) {
                    effect.getEffect().value().applyInstantenousEffect(pPlayer, pPlayer, pPlayer, effect.getAmplifier(), 1.0);
                } else {
                    pPlayer.addEffect(new MobEffectInstance(effect));
                }
            }
            pLevel.playSound(null, pPlayer, SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public BlockState playerWillDestroy(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer) {
        BlockState destroyedState = super.playerWillDestroy(pLevel, pPos, pState, pPlayer);
        pLevel.getBlockEntity(pPos, BlockEntityRegistry.BOTTLE_GOURD.get()).ifPresent(entity -> {
            if (entity.hasCharges() && !pLevel.isClientSide()) {
                int charges = entity.getCharges();
                List<MobEffectInstance> effects = entity.getPotion().value().getEffects();
                if (!effects.isEmpty()) {
                    AreaEffectCloud areaeffectcloud = new AreaEffectCloud(pLevel, pPos.getX(), pPos.getY(), pPos.getZ());
                    areaeffectcloud.setRadius(0.5F * charges);
                    areaeffectcloud.setRadiusOnUse(-0.5F);
                    areaeffectcloud.setWaitTime(10);
                    areaeffectcloud.setDuration(areaeffectcloud.getDuration() * charges / 2);
                    areaeffectcloud.setRadiusPerTick(-areaeffectcloud.getRadius() / areaeffectcloud.getDuration());

                    for (MobEffectInstance mobeffectinstance : effects) {
                        areaeffectcloud.addEffect(new MobEffectInstance(mobeffectinstance));
                    }

                    pLevel.addFreshEntity(areaeffectcloud);
                }
            }
        });
        return destroyedState;
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new BottleGourdBlockEntity(pPos, pState);
    }
}
