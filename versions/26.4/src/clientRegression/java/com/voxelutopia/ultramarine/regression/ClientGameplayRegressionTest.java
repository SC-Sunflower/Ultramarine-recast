package com.voxelutopia.ultramarine.regression;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingWorkbenchMenu;

public final class ClientGameplayRegressionTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (var world = context.worldBuilder().create()) {
            var server = world.getServer();
            server.runCommand("gamemode survival @a");
            var workstation = server.computeOnServer(instance -> {
                var level = instance.overworld();
                var player = instance.getPlayerList().getPlayers().getFirst();
                var pos = player.blockPosition().offset(1, 0, 0);
                level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(pos, BlockRegistry.WOODWORKING_WORKBENCH.get().defaultBlockState());
                player.getInventory().setItem(9, new ItemStack(Items.OAK_LOG, 8));
                player.inventoryMenu.broadcastChanges();
                return pos;
            });
            context.waitFor(client -> client.level.getBlockState(workstation).is(BlockRegistry.WOODWORKING_WORKBENCH.get()));
            context.runOnClient(client -> useBlock(client, workstation));
            context.waitFor(client -> client.player.containerMenu instanceof WoodworkingWorkbenchMenu);
            context.runOnClient(client -> {
                var menu = (WoodworkingWorkbenchMenu) client.player.containerMenu;
                check(menu.slots.get(2).getItem().is(Items.OAK_LOG), "inventory synchronization before Shift input");
                client.gameMode.handleContainerInput(menu.containerId, 2, 0, ContainerInput.QUICK_MOVE, client.player);
                check(menu.container.getItem(0).getCount() == 8, "client predicts Shift input using synchronized recipes");
            });
            context.waitFor(client -> {
                var menu = (WoodworkingWorkbenchMenu) client.player.containerMenu;
                return menu.getNumRecipes() > 0 && menu.container.getItem(0).getCount() == 8;
            });
            server.runOnServer(instance -> {
                var menu = (WoodworkingWorkbenchMenu) instance.getPlayerList().getPlayers().getFirst().containerMenu;
                check(menu.container.getItem(0).getCount() == 8, "server received Shift input");
                check(menu.getNumRecipes() > 0, "server has loaded recipes");
            });
            context.runOnClient(client -> {
                var menu = (WoodworkingWorkbenchMenu) client.player.containerMenu;
                check(menu.clickMenuButton(client.player, 0), "client recipe selection");
                client.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            });
            context.waitFor(client -> !client.player.containerMenu.slots.get(1).getItem().isEmpty());
            context.takeScreenshot("woodworking-recipes-and-output");
            context.runOnClient(client -> {
                var menu = client.player.containerMenu;
                client.gameMode.handleContainerInput(menu.containerId, 1, 0, ContainerInput.QUICK_MOVE, client.player);
            });
            context.waitTicks(20);
            server.runOnServer(instance -> {
                var player = instance.getPlayerList().getPlayers().getFirst();
                var menu = (WoodworkingWorkbenchMenu) player.containerMenu;
                check(menu.container.getItem(0).getCount() < 8, "Shift crafting consumes input on server");
                check(java.util.stream.IntStream.range(0, 36).mapToObj(player.getInventory()::getItem)
                        .anyMatch(stack -> !stack.isEmpty() && !stack.is(Items.OAK_LOG)), "Shift output enters player inventory");
            });
            context.runOnClient(client -> client.player.closeContainer());
            context.waitTicks(10);
            testChair(context, world);
        }
        try {
            Files.writeString(Path.of("client-gameplay-regression-success.txt"), "Client Shift, recipe payload, output and chair interaction checks passed\n");
        } catch (java.io.IOException failure) {
            throw new AssertionError(failure);
        }
    }

    private static void testChair(ClientGameTestContext context, TestSingleplayerContext world) {
        var server = world.getServer();
        var pos = server.computeOnServer(instance -> {
            var player = instance.getPlayerList().getPlayers().getFirst();
            var chairPos = player.blockPosition().offset(1, 0, 1);
            instance.overworld().setBlockAndUpdate(chairPos.below(), Blocks.STONE.defaultBlockState());
            instance.overworld().setBlockAndUpdate(chairPos, BlockRegistry.EBONY_CHAIR.get().defaultBlockState());
            player.getInventory().setSelectedSlot(0);
            player.getInventory().setItem(0, ItemStack.EMPTY);
            player.getInventory().setItem(40, ItemStack.EMPTY);
            player.inventoryMenu.broadcastChanges();
            return chairPos;
        });
        context.waitFor(client -> client.level.getBlockState(pos).is(BlockRegistry.EBONY_CHAIR.get())
                && client.player.getMainHandItem().isEmpty() && client.player.getOffhandItem().isEmpty());
        context.runOnClient(client -> {
            client.gui.hud.getChat().clearMessages(false);
            useBlock(client, pos);
        });
        context.waitFor(client -> client.player.isPassenger());
        context.waitTicks(20);
        context.runOnClient(client -> {
            try {
                var field = ChatComponent.class.getDeclaredField("allMessages");
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                var messages = (List<GuiMessage>) field.get(client.gui.hud.getChat());
                for (var message : messages) {
                    var text = message.content().getString().toLowerCase(java.util.Locale.ROOT);
                    check(!text.contains("build") && !text.contains("height"), "no building height chat message after sitting");
                }
                var overlayField = net.minecraft.client.gui.Hud.class.getDeclaredField("overlayMessageString");
                overlayField.setAccessible(true);
                var overlay = (net.minecraft.network.chat.Component) overlayField.get(client.gui.hud);
                check(overlay == null || !overlay.getString().toLowerCase(java.util.Locale.ROOT).contains("build"),
                        "no building height overlay message after sitting");
            } catch (ReflectiveOperationException failure) {
                throw new AssertionError(failure);
            }
        });
        context.takeScreenshot("chair-without-height-warning");
    }

    private static void useBlock(Minecraft client, BlockPos pos) {
        client.hitResult = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        try {
            var use = Minecraft.class.getDeclaredMethod("startUseItem");
            use.setAccessible(true);
            use.invoke(client);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
