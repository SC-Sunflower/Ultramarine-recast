package com.voxelutopia.ultramarine.data.registry;

import net.minecraft.core.registries.BuiltInRegistries;

import com.voxelutopia.ultramarine.world.block.entity.BottleGourdBlockEntity;
import com.voxelutopia.ultramarine.world.block.entity.BrickKilnBlockEntity;
import com.voxelutopia.ultramarine.world.block.entity.CenserBlockEntity;
import com.voxelutopia.ultramarine.world.block.entity.ContainerDecorativeBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.Set;
import java.util.stream.Collectors;

@SuppressWarnings("DataFlowIssue")
public class BlockEntityRegistry {

    static Set<Registered<Block>> CONTAINER_BLOCKS = Set.of(
            BlockRegistry.SACK, BlockRegistry.GUNNY_SACK, BlockRegistry.FRUIT_BOX, BlockRegistry.WOODEN_CRATE, BlockRegistry.FOOD_HAMPER,
            BlockRegistry.OAK_CABINET, BlockRegistry.WARPED_CABINET, BlockRegistry.EBONY_CABINET,
            BlockRegistry.BAMBOO_TEA_BASKET, BlockRegistry.EMPTY_BAMBOO_TEA_BASKET);
    static Set<Registered<Block>> CENSERS = Set.of(BlockRegistry.BRONZE_CENSER, BlockRegistry.ROYAL_CENSER);
public static final Registered<BlockEntityType<ContainerDecorativeBlockEntity>>
            CONTAINER_DECORATIVE_BLOCK = RegistrySupport.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            "container_decorative_block_entity", () -> BlockEntityType.Builder
                    .of(ContainerDecorativeBlockEntity::new, CONTAINER_BLOCKS.stream().map(Registered::get).collect(Collectors.toSet()).toArray(new Block[0])).build(null));
    public static final Registered<BlockEntityType<CenserBlockEntity>>
            CENSER = RegistrySupport.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            "censer_block_entity", () -> BlockEntityType.Builder
                    .of(CenserBlockEntity::new, CENSERS.stream().map(Registered::get).collect(Collectors.toSet()).toArray(new Block[0])).build(null));
    public static final Registered<BlockEntityType<BottleGourdBlockEntity>>
            BOTTLE_GOURD = RegistrySupport.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            "bottle_gourd_entity", () -> BlockEntityType.Builder
                    .of(BottleGourdBlockEntity::new, BlockRegistry.BOTTLE_GOURD.get()).build(null));
    public static final Registered<BlockEntityType<BrickKilnBlockEntity>>
            BRICK_KILN = RegistrySupport.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            "brick_kiln_block_entity", () -> BlockEntityType.Builder
                    .of(BrickKilnBlockEntity::new, BlockRegistry.BRICK_KILN.get()).build(null));

}
