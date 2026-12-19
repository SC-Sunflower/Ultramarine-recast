package com.voxelutopia.ultramarine.client.integration.jade;

import net.minecraft.network.chat.TranslatableComponent;
import com.voxelutopia.ultramarine.world.block.entity.CenserBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum CenserComponent implements IBlockComponentProvider, IServerDataProvider<BlockEntity> {
    INSTANCE;

    public static final ResourceLocation CENSER_BURN_TIME = new ResourceLocation("ultramarine", "censer_burn_time");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        if (blockAccessor.getServerData().contains("BurnTime")) {
            int burnTime = blockAccessor.getServerData().getInt("BurnTime");
            if (burnTime > 0) {
                tooltip.add(new TranslatableComponent("gui.jade.plugin_ultramarine.censer_burn_time", new Object[]{burnTime / 20}));
            }
        }
    }

    @Override
    public ResourceLocation getUid() {
        return CENSER_BURN_TIME;
    }

    @Override
    public void appendServerData(CompoundTag compoundTag, ServerPlayer player, Level level, BlockEntity blockEntity, boolean showDetails) {
        CenserBlockEntity censer = (CenserBlockEntity) blockEntity;
        compoundTag.putInt("BurnTime", censer.getRemainingTime());
    }
}
