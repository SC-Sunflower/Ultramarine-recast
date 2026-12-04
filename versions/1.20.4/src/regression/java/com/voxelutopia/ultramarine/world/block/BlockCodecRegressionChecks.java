package com.voxelutopia.ultramarine.world.block;

import com.mojang.serialization.JsonOps;
import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.lang.reflect.Method;
import com.voxelutopia.ultramarine.Assertions;

public final class BlockCodecRegressionChecks {
    private static int checks;

    private BlockCodecRegressionChecks() {
    }

    public static int run() {
        checks = 0;
        checkUnitCodecReturnsRegisteredBlock(BlockRegistry.CARVED_RED_PILLAR_HEAD.get());
        checkUnitCodecReturnsRegisteredBlock(BlockRegistry.LAYERED_CYAN_FLOOR_TILES.get());
        checkUnitCodecReturnsRegisteredBlock(BlockRegistry.SQUARE_PALACE_LANTERN.get());
        checkUnitCodecReturnsRegisteredBlock(BlockRegistry.JADE_ORE.get());
        checkCopiedPropertiesRetainBlockBehavior();
        return checks;
    }

    private static void checkUnitCodecReturnsRegisteredBlock(Block block) {
        try {
            Method codecMethod = Block.class.getDeclaredMethod("codec");
            codecMethod.setAccessible(true);
            var codec = (com.mojang.serialization.MapCodec<?>) codecMethod.invoke(block);
            Block decoded = (Block) codec.codec().parse(JsonOps.INSTANCE, JsonOps.INSTANCE.emptyMap()).result()
                    .orElseThrow(() -> new AssertionError("block codec must decode its fixed block"));
            require(decoded == block, "fixed block codec returns its registered block instance");
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("block codec remains available", exception);
        }
    }

    private static void checkCopiedPropertiesRetainBlockBehavior() {
        BaseBlockProperty property = new BaseBlockProperty(BlockBehaviour.Properties.of()
                .sound(SoundType.WOOD)
                .strength(2.5F, 7.0F)
                .friction(0.7F)
                .noOcclusion(), BaseBlockProperty.BlockMaterial.WOOD);
        BaseBlockProperty copied = property.copy();
        require(copied != property, "property copy returns a separate property wrapper");
        require(copied.properties() != property.properties(), "property copy returns a separate Minecraft properties builder");
    }

    private static void require(boolean condition, String message) {
        checks++;
        Assertions.require(condition, message);
    }
}
