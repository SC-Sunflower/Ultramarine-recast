package com.voxelutopia.ultramarine.world.block;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class BaseOreBlock extends DropExperienceBlock {
   private final UniformInt xpRange;
   private static Properties oreProperties() {
      return BlockConstruction.identify(Properties.of().requiresCorrectToolForDrops().strength(3.0F, 3.0F));
   }

   public BaseOreBlock(UniformInt xpRange) {
      super(xpRange, oreProperties());
      this.xpRange = xpRange;
   }

   public BaseOreBlock() {
      this(UniformInt.of(0, 0));
   }

   public BaseOreBlock(int minXp, int maxXp) {
      this(UniformInt.of(minXp, maxXp));
   }
}
