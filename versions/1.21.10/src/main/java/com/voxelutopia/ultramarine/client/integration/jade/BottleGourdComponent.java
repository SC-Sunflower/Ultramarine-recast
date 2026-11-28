package com.voxelutopia.ultramarine.client.integration.jade;

import com.voxelutopia.ultramarine.world.block.entity.BottleGourdBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.JadeUI;

public enum BottleGourdComponent implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
   INSTANCE;

   public static final ResourceLocation BOTTLE_GOURD = ResourceLocation.fromNamespaceAndPath("ultramarine", "bottle_gourd");

   @Override
   public void appendTooltip(ITooltip tooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
      CompoundTag data = blockAccessor.getServerData();
      if (data.contains("Potion")) {
         int charges = data.getIntOr("Charges", 0);
         ResourceLocation potionId = ResourceLocation.tryParse(data.getStringOr("Potion", ""));
         Potion potion = potionId == null ? null : BuiltInRegistries.POTION.getValue(potionId);
         if (potion != null) {
            tooltip.add(JadeUI.item(PotionContents.createItemStack(Items.POTION, BuiltInRegistries.POTION.wrapAsHolder(potion)), 0.6F)
                  .offset(-2, -2));
         }
         tooltip.append(Component.translatable("gui.jade.plugin_ultramarine.bottle_gourd", charges));
      }
   }

   @Override
   public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
      BottleGourdBlockEntity gourd = (BottleGourdBlockEntity) blockAccessor.getBlockEntity();
      if (gourd.hasCharges()) {
         compoundTag.putInt("Charges", gourd.getCharges());
         compoundTag.putString("Potion", BuiltInRegistries.POTION.getKey(gourd.getPotion()).toString());
      }
   }

   @Override
   public ResourceLocation getUid() {
      return BOTTLE_GOURD;
   }
}
