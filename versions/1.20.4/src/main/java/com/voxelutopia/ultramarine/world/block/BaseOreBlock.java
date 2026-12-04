package com.voxelutopia.ultramarine.world.block;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class BaseOreBlock extends DropExperienceBlock {
    public static final Properties PROPERTIES = Properties.of().requiresCorrectToolForDrops().strength(3.0F, 3.0F);

    @Override
    public MapCodec<? extends DropExperienceBlock> codec() {
        return MapCodec.unit(this);
    }

    public BaseOreBlock(UniformInt xpRange) {
        super(xpRange, PROPERTIES);
    }

    public BaseOreBlock() {
        this(UniformInt.of(0, 0));
    }

    public BaseOreBlock(int minXp, int maxXp) {
        this(UniformInt.of(minXp, maxXp));
    }
}
