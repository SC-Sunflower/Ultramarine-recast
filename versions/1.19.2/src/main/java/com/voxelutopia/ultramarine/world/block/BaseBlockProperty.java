package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.ModBlockTags;
import com.voxelutopia.ultramarine.data.registry.SoundRegistry;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Material;

public class BaseBlockProperty {
    public static final BaseBlockProperty STONE = stone();
    public static final BaseBlockProperty WOOD = wood();
    public static final BaseBlockProperty PAPER = paper();
    public static final BaseBlockProperty SILK = silk();

    public BlockBehaviour.Properties properties;
    private final BlockMaterial material;

    public BaseBlockProperty(BlockBehaviour.Properties properties, BlockMaterial material) {
        this.properties = properties;
        this.material = material;
    }

    public BlockBehaviour.Properties properties() {
        return properties;
    }

    public BaseBlockProperty copy() {
        BlockBehaviour.Properties copied = BlockBehaviour.Properties.copy(new BlockBehaviour(properties) {
            @Override
            public Item asItem() {
                return Items.AIR;
            }

            @Override
            protected Block asBlock() {
                return Blocks.AIR;
            }
        });
        return new BaseBlockProperty(copied, material);
    }

    public static BaseBlockProperty stone() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.STONE)
                .sound(SoundType.STONE)
                .strength(1.5F, 6.0F)
                .requiresCorrectToolForDrops(),
                BlockMaterial.STONE);
    }

    public static BaseBlockProperty marble() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.STONE)
                .sound(SoundType.STONE)
                .strength(1.8F, 7.0F)
                .requiresCorrectToolForDrops(),
                BlockMaterial.STONE);
    }

    public static BaseBlockProperty terracotta() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.STONE)
                .sound(SoundType.STONE)
                .strength(1.2F, 4.0F)
                .requiresCorrectToolForDrops(),
                BlockMaterial.STONE);
    }

    public static BaseBlockProperty iron() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.METAL)
                .sound(SoundType.METAL)
                .strength(5.0F, 6.0F)
                .requiresCorrectToolForDrops(),
                BlockMaterial.METAL);
    }

    public static BaseBlockProperty copper() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.METAL)
                .sound(SoundType.METAL)
                .strength(5.0F, 6.0F)
                .requiresCorrectToolForDrops(),
                BlockMaterial.METAL);
    }

    public static BaseBlockProperty bronze() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.METAL)
                .sound(SoundType.METAL)
                .strength(5.5F, 6.5F)
                .requiresCorrectToolForDrops(),
                BlockMaterial.METAL);
    }

    public static BaseBlockProperty tile() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.STONE)
                .sound(SoundType.BONE_BLOCK)
                .strength(1.5F, 6.0F)
                .requiresCorrectToolForDrops(),
                BlockMaterial.STONE);
    }

    public static BaseBlockProperty porcelain() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.GLASS)
                .sound(SoundRegistry.PORCELAIN)
                .strength(1.0F, 1.0F),
                BlockMaterial.PORCELAIN);
    }

    public static BaseBlockProperty wood() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.WOOD)
                .sound(SoundType.WOOD)
                .strength(2.0F, 3.0F),
                BlockMaterial.WOOD);
    }

    public static BaseBlockProperty bamboo_wood() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.WOOD)
                .sound(SoundRegistry.BAMBOO_WOOD)
                .strength(2.0F, 3.0F),
                BlockMaterial.WOOD);
    }

    public static BaseBlockProperty bamboo() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.BAMBOO)
                .sound(SoundType.BAMBOO)
                .strength(1.5F, 2.5F),
                BlockMaterial.BAMBOO);
    }

    public static BaseBlockProperty glazed() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.GLASS)
                .sound(SoundType.GLASS)
                .strength(1.5F, 6.0F)
                .requiresCorrectToolForDrops(),
                BlockMaterial.STONE);
    }

    public static BaseBlockProperty jade() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.STONE)
                .sound(SoundType.GLASS)
                .strength(1.2F, 5.0F)
                .requiresCorrectToolForDrops(),
                BlockMaterial.STONE);
    }

    public static BaseBlockProperty flax() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.WOOL)
                .sound(SoundRegistry.FLAX)
                .strength(1F, 2F),
                BlockMaterial.FLAX);
    }

    public static BaseBlockProperty crop() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.PLANT)
                .sound(SoundType.CROP)
                .strength(1F, 1.5F),
                BlockMaterial.PLANT);
    }

    public static BaseBlockProperty plant() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.PLANT)
                .sound(SoundType.CROP)
                .strength(1F, 1.5F),
                BlockMaterial.PLANT);
    }

    public static BaseBlockProperty lily() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.WATER_PLANT)
                .sound(SoundType.LILY_PAD)
                .strength(1F, 1.5F)
                .instabreak(),
                BlockMaterial.PLANT);
    }

    public static BaseBlockProperty silk() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.WOOL)
                .sound(SoundType.WOOL)
                .strength(1F, 2F),
                BlockMaterial.FABRIC);
    }

    public static BaseBlockProperty wool() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.WOOL)
                .sound(SoundType.WOOL)
                .strength(1F, 2F),
                BlockMaterial.WOOL);
    }

    public static BaseBlockProperty paper() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.WOOL)
                .sound(SoundType.WOOL)
                .strength(1F, 2F),
                BlockMaterial.PAPER);
    }

    public static BaseBlockProperty dye() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.WOOL)
                .sound(SoundType.WOOL)
                .strength(1F, 1F),
                BlockMaterial.PAPER);
    }

    public static BaseBlockProperty ice() {
        return new BaseBlockProperty(BlockBehaviour.Properties.of(Material.ICE)
                .sound(SoundType.CROP)
                .strength(0.5F, 1.0F),
                BlockMaterial.ICE);
    }

    public BlockMaterial getMaterial() {
        return material;
    }

    public enum BlockMaterial {
        STONE(BlockTags.MINEABLE_WITH_PICKAXE),
        METAL(BlockTags.MINEABLE_WITH_PICKAXE),
        ICE(BlockTags.MINEABLE_WITH_PICKAXE),
        WOOD(BlockTags.MINEABLE_WITH_AXE),
        PORCELAIN(BlockTags.MINEABLE_WITH_PICKAXE),
        BAMBOO(BlockTags.MINEABLE_WITH_AXE),
        FABRIC(ModBlockTags.MINEABLE_WITH_SHEARS),
        WOOL(ModBlockTags.MINEABLE_WITH_SHEARS),
        PAPER(ModBlockTags.MINEABLE_WITH_SHEARS),
        PLANT(BlockTags.MINEABLE_WITH_HOE),
        FLAX(BlockTags.MINEABLE_WITH_HOE);

        final TagKey<Block> tool;

        public TagKey<Block> getTool() {
            return tool;
        }

        BlockMaterial(TagKey<Block> tool) {
            this.tool = tool;
        }
    }

}
