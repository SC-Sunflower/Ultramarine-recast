package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.Ultramarine;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/** Supplies the real registry key before this mod constructs each block. */
public final class BlockConstruction {
   private static final ThreadLocal<ResourceKey<Block>> CURRENT_KEY = new ThreadLocal<>();

   private BlockConstruction() {
   }

   public static Block create(String name, Supplier<? extends Block> factory) {
      ResourceKey<Block> previous = CURRENT_KEY.get();
      CURRENT_KEY.set(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(Ultramarine.MOD_ID, name)));
      try {
         return factory.get();
      } finally {
         if (previous == null) {
            CURRENT_KEY.remove();
         } else {
            CURRENT_KEY.set(previous);
         }
      }
   }

   static Properties identify(Properties properties) {
      ResourceKey<Block> key = CURRENT_KEY.get();
      if (key == null) {
         throw new IllegalStateException("Ultramarine blocks must be constructed by their registration factory");
      }
      return properties.setId(key);
   }
}
