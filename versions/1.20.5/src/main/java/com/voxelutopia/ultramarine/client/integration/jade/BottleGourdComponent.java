package com.voxelutopia.ultramarine.client.integration.jade;

import com.voxelutopia.ultramarine.world.block.entity.BottleGourdBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.Vec2;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

public enum BottleGourdComponent implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation BOTTLE_GOURD = new ResourceLocation("ultramarine", "bottle_gourd");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        CompoundTag data = blockAccessor.getServerData();
        if (data.contains("Potion")) {
            int charges = data.getInt("Charges");
            ResourceLocation id = ResourceLocation.tryParse(data.getString("Potion"));
            Holder<Potion> potion = id == null ? Potions.WATER : BuiltInRegistries.POTION
                    .getHolder(ResourceKey.create(Registries.POTION, id)).<Holder<Potion>>map(holder -> holder).orElse(Potions.WATER);
            IElementHelper helper = IElementHelper.get();
            tooltip.add(helper.item(PotionContents.createItemStack(Items.POTION, potion), 0.6F).translate(new Vec2(-2.0F, -2.5F)));
            tooltip.append(Component.literal("脳 " + charges));
        }
    }

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        BottleGourdBlockEntity gourd = (BottleGourdBlockEntity)blockAccessor.getBlockEntity();
        if (gourd.hasCharges()) {
            int charges = gourd.getCharges();
            Holder<Potion> potion = gourd.getPotion();
            compoundTag.putInt("Charges", charges);
            compoundTag.putString("Potion", BuiltInRegistries.POTION.getKey(potion.value()).toString());
        }
    }

    @Override
    public ResourceLocation getUid() {
        return BOTTLE_GOURD;
    }
}
