package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.BlockEntityRegistry;
import com.voxelutopia.ultramarine.world.block.entity.BottleGourdBlockEntity;
import com.voxelutopia.ultramarine.data.storage.ItemHandlerHelper;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BottleGourd extends DecorativeBlock implements EntityBlock {
   public static final VoxelShape GOURD = Block.box(5.0, 0.0, 5.0, 11.0, 14.0, 11.0);

   public BottleGourd(DecorativeBlock.Builder builder) {
      super(builder);
   }

   @Override
   public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      Optional<BottleGourdBlockEntity> optional = level.getBlockEntity(pos, BlockEntityRegistry.BOTTLE_GOURD);
      if (optional.isEmpty()) return InteractionResult.PASS;
      BottleGourdBlockEntity gourd = optional.get();
      if (stack.is(Items.POTION)) {
         Optional<Holder<Potion>> potion = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion();
         if (potion.isEmpty() || !gourd.canAddPotionCharge(potion.get().value())) return InteractionResult.PASS;
         if (level.isClientSide()) return InteractionResult.SUCCESS;
         if (!gourd.addPotionCharge(potion.get().value())) return InteractionResult.CONSUME;
         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(Items.GLASS_BOTTLE));
         }
         level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 1.0F, 1.0F);
         return InteractionResult.CONSUME;
      }
      return hand == InteractionHand.MAIN_HAND ? this.drink(level, pos, player, gourd) : InteractionResult.PASS;
   }

   @Override
   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      Optional<BottleGourdBlockEntity> gourd = level.getBlockEntity(pos, BlockEntityRegistry.BOTTLE_GOURD);
      return gourd.isPresent() ? this.drink(level, pos, player, gourd.get()) : InteractionResult.PASS;
   }

   private InteractionResult drink(Level level, BlockPos pos, Player player, BottleGourdBlockEntity gourd) {
      if (!gourd.hasCharges()) return InteractionResult.PASS;
      if (level.isClientSide()) return InteractionResult.SUCCESS;
      Optional<Potion> charge = gourd.takePotionCharge();
      if (charge.isPresent()) {
         for (MobEffectInstance effect : charge.get().getEffects()) {
            if (effect.getEffect().value().isInstantaneous()) {
               effect.getEffect().value().applyInstantaneousEffect((ServerLevel)level, player, player, player, effect.getAmplifier(), 1.0);
            } else {
               player.addEffect(new MobEffectInstance(effect));
            }
         }
         level.playSound(null, pos, SoundEvents.GENERIC_DRINK.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
      }
      return InteractionResult.CONSUME;
   }

   public BlockState playerWillDestroy(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer) {
      super.playerWillDestroy(pLevel, pPos, pState, pPlayer);
      pLevel.getBlockEntity(pPos, BlockEntityRegistry.BOTTLE_GOURD).ifPresent(entity -> {
         if (entity.hasCharges() && !pLevel.isClientSide()) {
            int charges = entity.getCharges();
            List<MobEffectInstance> effects = entity.getPotion().getEffects();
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
      return pState;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
      return new BottleGourdBlockEntity(pPos, pState);
   }
}
