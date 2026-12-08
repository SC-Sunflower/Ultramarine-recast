package com.voxelutopia.ultramarine.world.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import static com.voxelutopia.ultramarine.Assertions.require;

public final class ContainerRemovalCallbackRegressionChecks {
    private ContainerRemovalCallbackRegressionChecks() {
    }

    public static int run() {
        try {
            Method callback = ContainerDecorativeBlock.class.getDeclaredMethod(
                    "affectNeighborsAfterRemoval", BlockState.class, ServerLevel.class, BlockPos.class, boolean.class);
            require(Modifier.isProtected(callback.getModifiers()),
                    "container removal preserves the protected server-side callback contract");
        } catch (NoSuchMethodException missingCallback) {
            throw new AssertionError("container removal declares the Minecraft 1.21.10 callback", missingCallback);
        }
        return 1;
    }

}
