package com.voxelutopia.ultramarine.world.block.menu;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.MenuTypeRegistry;
import com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.MenuType;

import java.util.ArrayList;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class MenuRegressionChecks {
    private MenuRegressionChecks() {
    }

    public static int run() {
        Inventory inventory = new Inventory(null, new EntityEquipment());
        int checks = 0;
        checks += checkContainer(MenuTypeRegistry.CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X1.get(), inventory, 1);
        checks += checkContainer(MenuTypeRegistry.CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X3.get(), inventory, 3);
        checks += checkContainer(MenuTypeRegistry.CONTAINER_DECORATIVE_BLOCK_MENU_GENERIC_9X6.get(), inventory, 6);
        checks += checkContainer(MenuTypeRegistry.CONTAINER_DECORATIVE_BLOCK_MENU_FOOD_9X3.get(), inventory, 3);
        checks += checkContainer(MenuTypeRegistry.CONTAINER_DECORATIVE_BLOCK_MENU_FOOD_9X6.get(), inventory, 6);
        checks += checkWoodworkingOutputCapacity();
        checkKilnOpeningPosition();
        return checks + 2;
    }

    private static int checkWoodworkingOutputCapacity() {
        SimpleContainer container = new SimpleContainer(36);
        container.setItem(0, new ItemStack(Items.OAK_SLAB, 63));
        for (int i = 1; i < 36; i++) container.setItem(i, new ItemStack(Items.DIRT, 64));
        ArrayList<Slot> slots = new ArrayList<>();
        for (int i = 0; i < container.getContainerSize(); i++) slots.add(new Slot(container, i, 0, 0));
        require(!WoodworkingWorkbenchMenu.canFitResultInInventory(new ItemStack(Items.OAK_SLAB, 2), slots, 0, 36),
                "shift-click does not consume a recipe when its full result will not fit");
        require(WoodworkingWorkbenchMenu.canFitResultInInventory(new ItemStack(Items.OAK_SLAB, 1), slots, 0, 36),
                "a result that fits the remaining inventory capacity can be moved");
        return 2;
    }

    @SuppressWarnings("unchecked")
    private static void checkKilnOpeningPosition() {
        BlockPos pos = new BlockPos(-37, 94, 153);
        var kiln = new BrickKilnBlockEntity(pos, BlockRegistry.BRICK_KILN.get().defaultBlockState());
        var type = MenuTypeRegistry.BRICK_KILN.get();
        require(type instanceof ExtendedScreenHandlerType<?, ?>,
                "the kiln menu accepts opening data");
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        try {
            var codec = ((ExtendedScreenHandlerType<BrickKilnMenu, BlockPos>) type).getPacketCodec();
            codec.encode(buffer, ((ExtendedScreenHandlerFactory<BlockPos>) kiln).getScreenOpeningData(null));
            require(pos.equals(codec.decode(buffer)), "the kiln position survives the registered codec");
        } finally {
            buffer.release();
        }
    }

    private static int checkContainer(MenuType<ContainerDecorativeBlockMenu> type, Inventory inventory, int rows) {
        ContainerDecorativeBlockMenu menu = type.create(1, inventory);
        require(menu.getRowCount() == rows, "decorative client menu retains its configured row count");
        require(menu.getContainer().getContainerSize() == rows * 9,
                "decorative client menu creates storage for every displayed slot");
        require(menu.slots.size() == rows * 9 + 36,
                "decorative client menu includes storage and all player inventory slots");
        return 3;
    }

}
