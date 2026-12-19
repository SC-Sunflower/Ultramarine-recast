package com.voxelutopia.ultramarine.world.block;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.OreBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class BaseOreBlock extends OreBlock {
    public static final Properties PROPERTIES = Properties.of(net.minecraft.world.level.material.Material.STONE).requiresCorrectToolForDrops().strength(3.0F, 3.0F);

    public BaseOreBlock(UniformInt xpRange) {
        super(PROPERTIES, xpRange);
    }

    public BaseOreBlock() {
        this(UniformInt.of(0, 0));
    }

    public BaseOreBlock(int minXp, int maxXp) {
        this(UniformInt.of(minXp, maxXp));
    }
}
