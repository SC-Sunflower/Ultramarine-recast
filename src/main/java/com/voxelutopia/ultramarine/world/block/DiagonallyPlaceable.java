package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.world.block.state.ModBlockStateProperties;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

public interface DiagonallyPlaceable {
   BooleanProperty DIAGONAL = ModBlockStateProperties.DIAGONAL;

   boolean isDiagonallyPlaceable();

   default boolean getDiagonalState(@NotNull BlockPlaceContext pContext) {
      return (this.getOctaRotationState(pContext) & 1) != 0;
   }

   default int getOctaRotationState(BlockPlaceContext pContext) {
      return octaRotation(pContext.getRotation());
   }

   static int octaRotation(float yaw) {
      // Normalize before rounding so negative and multi-turn yaw share all boundaries.
      return Mth.floor(Mth.positiveModulo(yaw, 360.0F) / 45.0F + 0.5F) & 7;
   }

   default Pair<Direction, Direction> getMainAndShiftedDirections(BlockPlaceContext pContext) {
      int rotation = this.getOctaRotationState(pContext);

      return switch (rotation) {
         case 1 -> Pair.of(Direction.NORTH, Direction.EAST);
         case 2 -> Pair.of(Direction.EAST, Direction.EAST);
         case 3 -> Pair.of(Direction.EAST, Direction.SOUTH);
         case 4 -> Pair.of(Direction.SOUTH, Direction.SOUTH);
         case 5 -> Pair.of(Direction.SOUTH, Direction.WEST);
         case 6 -> Pair.of(Direction.WEST, Direction.WEST);
         case 7 -> Pair.of(Direction.WEST, Direction.NORTH);
         default -> Pair.of(Direction.NORTH, Direction.NORTH);
      };
   }

   default void defineDiagonalProperty(Builder<Block, BlockState> pBuilder) {
      if (this.isDiagonallyPlaceable()) {
         pBuilder.add(new Property[]{DIAGONAL});
      }
   }

   default BlockState setDiagonalStateForPlacement(@NotNull BlockState state, BlockPlaceContext pContext) {
      return this.isDiagonallyPlaceable() ? (BlockState)state.setValue(DIAGONAL, this.getDiagonalState(pContext)) : state;
   }
}
