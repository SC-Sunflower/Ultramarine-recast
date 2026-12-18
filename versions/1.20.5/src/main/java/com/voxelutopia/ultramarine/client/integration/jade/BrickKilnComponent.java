package com.voxelutopia.ultramarine.client.integration.jade;

import com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

public enum BrickKilnComponent implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation BRICK_KILN = new ResourceLocation("ultramarine", "brick_kiln");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        CompoundTag data = blockAccessor.getServerData();
        if (data.contains("CookTime")) {
            int progress = data.getInt("CookTime");
            ListTag items = data.getList("Items", 10);
            NonNullList<ItemStack> inventory = NonNullList.withSize(4, ItemStack.EMPTY);

            for (int i = 0; i < items.size(); i++) {
                inventory.set(i, ItemStack.parseOptional(blockAccessor.getLevel().registryAccess(), items.getCompound(i)));
            }

            IElementHelper helper = IElementHelper.get();
            int total = data.getInt("CookTimeTotal");
            tooltip.add(helper.item((ItemStack)inventory.get(0)));
            tooltip.append(helper.item((ItemStack)inventory.get(1)));
            tooltip.append(helper.item((ItemStack)inventory.get(2)));
            tooltip.append(helper.progress(total > 0 ? (float)progress / total : 0.0F));
            tooltip.append(helper.item((ItemStack)inventory.get(3)));
        }
    }

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        BrickKilnBlockEntity kiln = (BrickKilnBlockEntity)blockAccessor.getBlockEntity();
        ItemStack primary = kiln.getStackInSlot(0);
        ItemStack secondary = kiln.getStackInSlot(1);
        ItemStack fuel = kiln.getStackInSlot(2);
        ItemStack result = kiln.getStackInSlot(3);
        if (!primary.isEmpty() || !secondary.isEmpty() || !fuel.isEmpty() || !result.isEmpty()) {
            ListTag items = new ListTag();
            var provider = blockAccessor.getLevel().registryAccess();
            items.add(primary.save(provider));
            items.add(secondary.save(provider));
            items.add(fuel.save(provider));
            items.add(result.save(provider));
            compoundTag.put("Items", items);
            CompoundTag kilnTag = kiln.saveWithoutMetadata(provider);
            compoundTag.putInt("CookTime", kilnTag.getInt("CookTime"));
            compoundTag.putInt("CookTimeTotal", kilnTag.getInt("CookTimeTotal"));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return BRICK_KILN;
    }
}
