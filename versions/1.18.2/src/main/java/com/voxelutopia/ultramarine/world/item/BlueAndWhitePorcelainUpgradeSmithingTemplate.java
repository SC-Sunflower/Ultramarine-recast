package com.voxelutopia.ultramarine.world.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class BlueAndWhitePorcelainUpgradeSmithingTemplate extends Item {
    public BlueAndWhitePorcelainUpgradeSmithingTemplate() {
        super(new Properties());
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(new TranslatableComponent("item.ultramarine.smithing_template.blue_and_white_porcelain_upgrade.applies_to")
                .withStyle(ChatFormatting.BLUE));
    }
}
