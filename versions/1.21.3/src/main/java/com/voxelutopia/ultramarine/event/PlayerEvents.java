package com.voxelutopia.ultramarine.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.tag.convention.v1.ConventionalItemTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class PlayerEvents {
    public static boolean isShearsTool(ItemStack stack) {
        return stack.is(Items.SHEARS) || stack.is(ConventionalItemTags.SHEARS);
    }
    public static final Event<PlayerEvents.BreakSpeed> BREAK_SPEED = EventFactory.createArrayBacked(
        PlayerEvents.BreakSpeed.class, callbacks -> (player, state, pos, speed) -> {
            for (PlayerEvents.BreakSpeed callback : callbacks) {
                speed = callback.modifyBreakSpeed(player, state, pos, speed);
            }

            return speed;
        }
    );

    @FunctionalInterface
    public interface BreakSpeed {
        float modifyBreakSpeed(Player player, BlockState state, BlockPos pos, float speed);
    }
}
