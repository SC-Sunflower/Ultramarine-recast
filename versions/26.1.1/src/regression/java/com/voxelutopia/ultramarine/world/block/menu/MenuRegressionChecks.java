package com.voxelutopia.ultramarine.world.block.menu;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.data.registry.MenuTypeRegistry;
import com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import java.util.List;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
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
        checks += checkClientRecipeCandidatesSurviveInputSync();
        checkKilnOpeningPosition();
        return checks + 2;
    }

    private static int checkClientRecipeCandidatesSurviveInputSync() {
        List<String> candidates = List.of("ultramarine:oak_bracket");
        require(WoodworkingMenuSession.retainClientCandidatesOnInputSync(true, candidates).equals(candidates),
                "client input synchronization preserves recipe candidates already sent by the server");
        require(WoodworkingMenuSession.retainClientCandidatesOnInputSync(false, candidates).isEmpty(),
                "server input changes discard candidates before recomputing them");
        return 2;
    }

    @SuppressWarnings("unchecked")
    private static void checkKilnOpeningPosition() {
        BlockPos pos = new BlockPos(-37, 94, 153);
        var kiln = new BrickKilnBlockEntity(pos, BlockRegistry.BRICK_KILN.get().defaultBlockState());
        var type = MenuTypeRegistry.BRICK_KILN.get();
        require(type instanceof ExtendedMenuType<?, ?>,
                "the kiln menu accepts opening data");
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        try {
            var codec = ((ExtendedMenuType<BrickKilnMenu, BlockPos>) type).getStreamCodec();
            codec.encode(buffer, ((ExtendedMenuProvider<BlockPos>) kiln).getScreenOpeningData(null));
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
