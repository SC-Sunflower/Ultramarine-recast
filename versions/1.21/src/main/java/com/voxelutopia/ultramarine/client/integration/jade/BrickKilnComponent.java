package com.voxelutopia.ultramarine.client.integration.jade;

import com.voxelutopia.ultramarine.Ultramarine;
import com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

public enum BrickKilnComponent implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final String INVENTORY_KEY = "Inventory";
    private static final String PROGRESS_KEY = "Progress";
    private static final String TOTAL_KEY = "Total";

    public static final ResourceLocation BRICK_KILN = ResourceLocation.fromNamespaceAndPath(Ultramarine.MOD_ID, "brick_kiln");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        ListTag inventory = data.getList(INVENTORY_KEY, Tag.TAG_COMPOUND);
        if (inventory.size() != 3) {
            return;
        }

        ItemStack primary = ItemStack.parseOptional(accessor.getLevel().registryAccess(), inventory.getCompound(0));
        ItemStack secondary = ItemStack.parseOptional(accessor.getLevel().registryAccess(), inventory.getCompound(1));
        ItemStack result = ItemStack.parseOptional(accessor.getLevel().registryAccess(), inventory.getCompound(2));
        int progress = data.getInt(PROGRESS_KEY);
        int total = data.getInt(TOTAL_KEY);

        IElementHelper helper = IElementHelper.get();
        tooltip.add(helper.item(primary));
        tooltip.append(helper.item(secondary));
        tooltip.append(helper.spacer(4, 0));
        tooltip.append(helper.progress(total > 0 ? (float) progress / total : 0.0F).translate(new Vec2(-2.0F, 0.0F)));
        tooltip.append(helper.item(result));
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        BrickKilnBlockEntity kiln = (BrickKilnBlockEntity) accessor.getBlockEntity();
        var registryAccess = accessor.getLevel().registryAccess();
        ListTag inventory = new ListTag();
        inventory.add(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_PRIMARY).save(registryAccess));
        inventory.add(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_INPUT_SECONDARY).save(registryAccess));
        inventory.add(kiln.getStackInSlot(BrickKilnBlockEntity.SLOT_RESULT).save(registryAccess));

        data.put(INVENTORY_KEY, inventory);
        data.putInt(PROGRESS_KEY, kiln.getCookingProgress());
        data.putInt(TOTAL_KEY, kiln.getCookingTotalTime());
    }

    @Override
    public ResourceLocation getUid() {
        return BRICK_KILN;
    }
}
