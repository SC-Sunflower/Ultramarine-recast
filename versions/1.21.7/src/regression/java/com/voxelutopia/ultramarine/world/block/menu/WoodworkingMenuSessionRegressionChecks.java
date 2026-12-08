package com.voxelutopia.ultramarine.world.block.menu;

import com.voxelutopia.ultramarine.network.WoodworkingRecipesS2CPayload;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class WoodworkingMenuSessionRegressionChecks {
    private WoodworkingMenuSessionRegressionChecks() {
    }

    public static int run() {
        List<ItemStack> candidates = List.of(new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.OAK_SLAB));
        require(WoodworkingMenuSession.matchesInput(new ItemStack(Items.OAK_LOG, 8), new ItemStack(Items.OAK_LOG, 1)),
                "a recipe payload waits for the input slot item, independent of its stack count");
        require(!WoodworkingMenuSession.matchesInput(new ItemStack(Items.OAK_LOG), new ItemStack(Items.OAK_PLANKS)),
                "a recipe payload for an earlier input is not applied to a different input");
        require(WoodworkingMenuSession.accepts(17, 17, 2L, 1L), "a newer recipe update for the open menu is accepted");
        require(!WoodworkingMenuSession.accepts(17, 18, 2L, 1L), "recipe updates for another menu are ignored");
        require(!WoodworkingMenuSession.accepts(17, 17, 1L, 1L), "stale recipe updates are ignored");
        require(WoodworkingMenuSession.retainClientCandidatesOnInputSync(true, candidates) == candidates,
                "slot synchronization keeps the recipe candidates received from the server");
        require(WoodworkingMenuSession.retainClientCandidatesOnInputSync(false, candidates).isEmpty(),
                "server slot synchronization discards candidates before recomputing them");
        var inputs = List.of(Ingredient.of(Items.OAK_LOG, Items.BIRCH_LOG));
        require(WoodworkingMenuSession.shouldQuickMoveInput(inputs, new ItemStack(Items.BIRCH_LOG, 8)),
                "client Shift-click accepts an alternative from the server ingredient");
        require(!WoodworkingMenuSession.shouldQuickMoveInput(inputs, new ItemStack(Items.DIAMOND)),
                "non-materials stay in the player inventory");
        require(!WoodworkingMenuSession.shouldQuickMoveInput(List.of(), new ItemStack(Items.OAK_LOG)),
                "a server without woodworking recipes accepts no inputs");
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        try {
            var cleared = new WoodworkingRecipesS2CPayload(17, 3L, ItemStack.EMPTY, List.of(), List.of());
            WoodworkingRecipesS2CPayload.STREAM_CODEC.encode(buffer, cleared);
            var update = WoodworkingRecipesS2CPayload.STREAM_CODEC.decode(buffer);
            require(update.input().isEmpty() && update.results().isEmpty() && update.recipeIds().isEmpty(),
                    "removing the final input synchronizes an empty workbench");
        } finally {
            buffer.release();
        }
        return 11;
    }

}
