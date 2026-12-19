package com.voxelutopia.ultramarine.world.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class BlueAndWhitePorcelainUpgradeSmithingTemplate extends Item {
    public BlueAndWhitePorcelainUpgradeSmithingTemplate() {
        super(new Item.Properties());
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("upgrade.ultramarine.blue_and_white_porcelain_upgrade").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.ultramarine.smithing_template.blue_and_white_porcelain_upgrade.applies_to")
                .withStyle(ChatFormatting.BLUE));
    }
}
