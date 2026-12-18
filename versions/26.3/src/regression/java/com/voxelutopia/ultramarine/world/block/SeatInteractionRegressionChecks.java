package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.Assertions;
import com.voxelutopia.ultramarine.world.entity.SeatEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class SeatInteractionRegressionChecks {
    private static int checks;

    private SeatInteractionRegressionChecks() {
    }

    public static int run() {
        ClientTestLevel level = allocate(ClientTestLevel.class);
        level.seats = List.of();
        BlockPos pos = new BlockPos(0, 64, 0);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        int seats = 0;
        for (var block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof SeatDecorativeBlock seat)) continue;
            var result = seat.useWithoutItem(seat.defaultBlockState(), level, pos, null, hit);
            require(result instanceof InteractionResult.Success,
                    "an available seat succeeds on the client before the second-hand interaction is sent");
            require(result.consumesAction(), "an available seat consumes the predicted interaction");

            level.seats = List.of(allocate(SeatEntity.class));
            require(seat.useWithoutItem(seat.defaultBlockState(), level, pos, null, hit) == InteractionResult.PASS,
                    "an occupied seat retains its existing pass-through behavior");
            level.seats = List.of();
            require(seat.useWithoutItem(Blocks.STONE.defaultBlockState(), level, pos, null, hit) == InteractionResult.PASS,
                    "a different block state retains its existing pass-through behavior");
            seats++;
        }
        require(seats > 0, "registered seat blocks were exercised");
        return checks;
    }

    private static <T> T allocate(Class<T> type) {
        try {
            var field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return type.cast(((sun.misc.Unsafe) field.get(null)).allocateInstance(type));
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
    }

    private static final class ClientTestLevel extends ServerLevel {
        List<SeatEntity> seats;

        private ClientTestLevel() {
            super(null, null, null, null, null, null, false, 0L, List.of(), false);
            throw new AssertionError("Use the isolated client interaction fixture");
        }

        @Override public boolean isClientSide() { return true; }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends Entity> List<T> getEntitiesOfClass(Class<T> type, AABB area) {
            if (type != SeatEntity.class) throw new AssertionError("Unexpected entity query");
            return (List<T>) seats;
        }

        @Override public boolean addFreshEntity(Entity entity) {
            throw new AssertionError("Client interaction must not create a seat entity");
        }
    }

    private static void require(boolean condition, String message) {
        checks++;
        Assertions.require(condition, message);
    }
}
