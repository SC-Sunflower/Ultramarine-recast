package com.voxelutopia.ultramarine.world.block.menu;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.Identifier;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class WoodworkingMenuSessionRegressionChecks {
    private WoodworkingMenuSessionRegressionChecks() {
    }

    public static int run() {
        List<ItemStack> serverRecipes = List.of(new ItemStack(Items.STRIPPED_OAK_LOG));
        require(WoodworkingMenuSession.retainClientCandidatesOnInputSync(true, serverRecipes).size() == 1,
                "client slot synchronization preserves the recipe list already sent by the server");
        List<Identifier> recipeIds = List.of(Identifier.fromNamespaceAndPath("ultramarine", "oak_rafter"));
        require(WoodworkingMenuSession.retainClientCandidatesOnInputSync(true, recipeIds).equals(recipeIds),
                "client slot synchronization preserves recipe identifiers paired with results");
        require(WoodworkingMenuSession.retainClientCandidatesOnInputSync(false, serverRecipes).isEmpty(),
                "server input changes discard candidates before recomputing them");
        return 2;
    }

}
