package com.voxelutopia.ultramarine.regression;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.ItemRegistry;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingWorkbenchMenu;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class WoodworkingClientTest implements ClientModInitializer {
    private enum Step { START, JOIN, PLACE, OPEN, LOGS, RETURN, PLANKS, CRAFT, CHECK, FINISHED }

    private Step step = Step.START;
    private int ticks;
    private CompletableFuture<BlockPos> workstation;
    private CompletableFuture<Boolean> verified;
    private ItemStack product;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (++ticks > 1800) throw new AssertionError("Woodworking test timed out at " + step);
        var server = client.getSingleplayerServer();
        var player = client.player;
        switch (step) {
            case START -> {
                if (!(client.screen instanceof TitleScreen) || client.getOverlay() != null) return;
                var registered = ItemRegistry.ITEMS.getEntries();
                for (var entry : registered) {
                    String name = new ItemStack(entry.get()).getHoverName().getString();
                    check(name.codePoints().anyMatch(c -> Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN),
                            "Missing Chinese item name for " + entry.getId() + ", got " + name);
                }
                System.out.println("Verified Chinese display names for " + registered.size() + " registered items");
                step = Step.JOIN;
                client.options.pauseOnLostFocus = false;
                client.createWorldOpenFlows().createFreshLevel("workbench", MinecraftServer.DEMO_SETTINGS,
                        new WorldOptions(40L, false, false), WorldPresets::createFlatWorldDimensions, client.screen);
            }
            case JOIN -> {
                if (server == null || player == null || client.screen != null) return;
                workstation = server.submit(() -> {
                    var p = server.getPlayerList().getPlayers().getFirst();
                    var pos = p.blockPosition().offset(1, 0, 0);
                    server.overworld().setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
                    server.overworld().setBlockAndUpdate(pos, BlockRegistry.WOODWORKING_WORKBENCH.get().defaultBlockState());
                    p.getInventory().setItem(9, new ItemStack(Items.OAK_LOG, 8));
                    p.getInventory().setItem(10, new ItemStack(Items.DIAMOND, 3));
                    p.getInventory().setItem(3, new ItemStack(Items.OAK_PLANKS, 2));
                    p.inventoryMenu.broadcastChanges();
                    return pos;
                });
                step = Step.PLACE;
            }
            case PLACE -> {
                if (!workstation.isDone()) return;
                var pos = workstation.join();
                if (!client.level.getBlockState(pos).is(BlockRegistry.WOODWORKING_WORKBENCH.get())
                        || count(player, Items.OAK_LOG) != 8 || count(player, Items.DIAMOND) != 3
                        || count(player, Items.OAK_PLANKS) != 2) return;
                client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
                step = Step.OPEN;
            }
            case OPEN -> {
                if (!(player.containerMenu instanceof WoodworkingWorkbenchMenu menu) || !menu.slots.get(2).hasItem()) return;
                shift(client, 3);
                check(menu.container.isEmpty() && count(player, Items.DIAMOND) == 3 && !menu.slots.get(3).hasItem(),
                        "non-material stays in player inventory");
                shift(client, 2);
                check(menu.container.getItem(0).getCount() == 8 && count(player, Items.OAK_LOG) == 0,
                        "Shift from inventory must show all 8 logs in the input slot immediately");
                step = Step.LOGS;
            }
            case LOGS -> {
                var menu = (WoodworkingWorkbenchMenu) player.containerMenu;
                if (menu.getNumRecipes() == 0) return;
                verified = server.submit(() -> {
                    var p = server.getPlayerList().getPlayers().getFirst();
                    var m = (WoodworkingWorkbenchMenu) p.containerMenu;
                    return m.container.getItem(0).getCount() == 8 && m.getNumRecipes() > 0
                            && count(p, Items.OAK_LOG) == 0 && count(p, Items.DIAMOND) == 3;
                });
                step = Step.RETURN;
            }
            case RETURN -> {
                if (!verified.isDone()) return;
                check(verified.join(), "server has all logs in the workbench");
                shift(client, 0);
                var menu = (WoodworkingWorkbenchMenu) player.containerMenu;
                check(menu.container.isEmpty() && count(player, Items.OAK_LOG) == 8 && menu.getNumRecipes() == 0,
                        "Shift returns logs and clears the previous recipes");
                shift(client, 32);
                check(menu.container.getItem(0).is(Items.OAK_PLANKS) && count(player, Items.OAK_PLANKS) == 0,
                        "Shift from hotbar must show the planks immediately");
                step = Step.PLANKS;
            }
            case PLANKS -> {
                var menu = (WoodworkingWorkbenchMenu) player.containerMenu;
                if (menu.getNumRecipes() == 0) return;
                check(menu.clickMenuButton(player, 0), "select plank recipe");
                client.gameMode.handleInventoryButtonClick(menu.containerId, 0);
                product = menu.getRecipeResult(0);
                check(!product.isEmpty(), "recipe has an output");
                step = Step.CRAFT;
            }
            case CRAFT -> {
                if (!player.containerMenu.slots.get(1).hasItem()) return;
                shift(client, 1);
                var menu = (WoodworkingWorkbenchMenu) player.containerMenu;
                check(menu.container.isEmpty() && menu.getNumRecipes() == 0, "Shift consumes both planks");
                shift(client, 2);
                check(menu.container.getItem(0).getCount() == 8 && count(player, Items.OAK_LOG) == 0,
                        "logs are visible in the workbench before closing");
                player.closeContainer();
                step = Step.CHECK;
            }
            case CHECK -> {
                verified = server.submit(() -> {
                    var p = server.getPlayerList().getPlayers().getFirst();
                    if (p.containerMenu != p.inventoryMenu) return false;
                    check(count(p, Items.OAK_LOG) == 8
                            && count(p, Items.DIAMOND) == 3 && count(p, Items.OAK_PLANKS) == 0
                            && count(p, product.getItem()) == 2 * product.getCount(), "server counts after closing");
                    return true;
                });
                step = Step.FINISHED;
            }
            case FINISHED -> {
                if (!verified.isDone()) return;
                if (!verified.join()) {
                    step = Step.CHECK;
                    return;
                }
                if (count(player, Items.OAK_LOG) != 8 || count(player, product.getItem()) != 2 * product.getCount()) return;
                check(count(player, Items.OAK_LOG) == 8 && count(player, Items.DIAMOND) == 3
                        && count(player, Items.OAK_PLANKS) == 0, "inventory conservation after close");
                String passed = "Chinese name, Shift, recipes, input return, hotbar, output and inventory conservation passed";
                System.out.println(passed);
                try {
                    Files.writeString(Path.of("woodworking-passed.txt"), passed);
                } catch (IOException failure) {
                    throw new AssertionError(failure);
                }
                client.stop();
            }
        }
    }

    private static void shift(Minecraft client, int slot) {
        client.gameMode.handleInventoryMouseClick(client.player.containerMenu.containerId,
                slot, 0, ClickType.QUICK_MOVE, client.player);
    }

    private static int count(Player player, Item item) {
        return player.getInventory().countItem(item);
    }

    private static void check(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }
}
