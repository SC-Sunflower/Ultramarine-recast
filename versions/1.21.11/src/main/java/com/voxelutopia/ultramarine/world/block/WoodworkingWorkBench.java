package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.recipe.WoodworkingRecipe;
import com.voxelutopia.ultramarine.world.block.menu.WoodworkingWorkbenchMenu;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

public class WoodworkingWorkBench extends Block {

    private static final Component CONTAINER_TITLE = Component.translatable("container.woodworking_workbench");
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    public WoodworkingWorkBench() {
        super(BaseBlockProperty.wood().properties().noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return this.defaultBlockState().setValue(FACING, pContext.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState pState, Rotation pRot) {
        return pState.setValue(FACING, pRot.rotate(pState.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState pState, Mirror pMirror) {
        return pState.rotate(pMirror.getRotation(pState.getValue(FACING)));
    }

    @Override
    public InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHit) {
        if (pLevel.isClientSide()) {
            return InteractionResult.SUCCESS;
        } else {
            pPlayer.openMenu(pState.getMenuProvider(pLevel, pPos));
            return InteractionResult.CONSUME;
        }
    }

    @Nullable
    @Override
    public MenuProvider getMenuProvider(BlockState pState, Level pLevel, BlockPos pPos) {
        return new ExtendedScreenHandlerFactory<List<Ingredient>>() {
            @Override
            public Component getDisplayName() {
                return CONTAINER_TITLE;
            }

            @Override
            public WoodworkingWorkbenchMenu createMenu(int id, Inventory inventory, Player player) {
                return new WoodworkingWorkbenchMenu(id, inventory, ContainerLevelAccess.create(pLevel, pPos));
            }

            @Override
            public List<Ingredient> getScreenOpeningData(ServerPlayer player) {
                // Shift-click prediction needs the server's accepted inputs before the first slot update.
                List<Ingredient> inputs = new ArrayList<>();
                for (var holder : player.level().getServer().getRecipeManager().getRecipes()) {
                    if (holder.value() instanceof WoodworkingRecipe recipe && !inputs.contains(recipe.getIngredient())) {
                        inputs.add(recipe.getIngredient());
                    }
                }
                return inputs;
            }
        };
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState pState) {
        return true;
    }

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING);
    }
}
