package com.voxelutopia.ultramarine.world.block;

import com.voxelutopia.ultramarine.data.registry.BlockRegistry;
import com.voxelutopia.ultramarine.event.PlayerEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import com.voxelutopia.ultramarine.Assertions;

public final class DecorationRegressionChecks {
    private static int checks;

    private DecorationRegressionChecks() {
    }

    public static int run() {
        checks = 0;
        checkLanternSelection();
        require(PlayerEvents.isShearsTool(new ItemStack(Items.SHEARS)), "vanilla shears are recognized by the common shears tag");
        require(!PlayerEvents.isShearsTool(new ItemStack(Items.STONE)), "unrelated items are not treated as shears");
        checkStreetlightPoleSelection();
        checkDecorativeStairCorners();
        checkLongTableTransforms();
        checkParticleIntervals();
        checkDiagonalAngleNormalization();
        checkDefaultConsumeActionsAreImmutable();
        checkDecorativeMirrors();
        checkSnowLayerConsumption();
        checkSnowRoofRidgeInteractionBounds();
        checkRoofRidgeStates();
        require(((DecorativeBlock) BlockRegistry.SQUARE_PALACE_LANTERN.get()).getOffsetDirection() == Direction.UP,
                "square palace lantern is raised so its lower body is not buried in its supporting block");
        return checks;
    }

    private static void checkDecorativeMirrors() {
        for (DecorativeBlock block : List.of((DecorativeBlock) BlockRegistry.BRONZE_DING.get(),
                (DecorativeBlock) BlockRegistry.OCTAGONAL_PALACE_LANTERN.get())) {
            if (!(block instanceof DecorativeBlock decorative) || !decorative.isDirectional() || !decorative.isDiagonallyPlaceable()) continue;
            BlockState state = block.defaultBlockState().setValue(DecorativeBlock.FACING, Direction.NORTH)
                    .setValue(DecorativeBlock.HORIZONTAL_FACING_SHIFT, Direction.EAST);
            for (Mirror mirror : Mirror.values()) {
                BlockState mirrored = block.mirror(state, mirror);
                require(mirrored.getValue(DecorativeBlock.FACING)
                                == mirror.getRotation(Direction.NORTH).rotate(Direction.NORTH),
                        "mirror transforms the primary direction once: " + block + "/" + mirror);
                require(mirrored.getValue(DecorativeBlock.HORIZONTAL_FACING_SHIFT)
                                == mirror.getRotation(Direction.EAST).rotate(Direction.EAST),
                        "mirror transforms the shifted direction independently: " + block + "/" + mirror);
            }
        }
    }

    private static void checkDefaultConsumeActionsAreImmutable() {
        try {
            require(Modifier.isFinal(ConsumableDecorativeBlock.class.getField("DEFAULT_EAT_ACTION").getModifiers()),
                    "default eating behavior cannot be replaced globally");
            require(Modifier.isFinal(ConsumableDecorativeBlock.class.getField("DEFAULT_FINISH_ACTION").getModifiers()),
                    "default completion behavior cannot be replaced globally");
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("default consume actions remain available", exception);
        }
    }

    private static void checkDiagonalAngleNormalization() {
        require(DiagonallyPlaceable.isDiagonalRotation(135.0F), "positive diagonal angle is recognized");
        require(DiagonallyPlaceable.isDiagonalRotation(-225.0F), "equivalent negative angle is recognized");
        require(DiagonallyPlaceable.isDiagonalRotation(495.0F), "angle above one turn is normalized");
        require(DiagonallyPlaceable.isDiagonalRotation(-585.0F), "negative angle below one turn is normalized");
        require(!DiagonallyPlaceable.isDiagonalRotation(0.0F), "cardinal angle remains non-diagonal");
        require(!DiagonallyPlaceable.isDiagonalRotation(-360.0F), "negative full turn remains non-diagonal");
    }

    private static void checkParticleIntervals() {
        RandomSource random = RandomSource.create(0L);
        for (int i = 0; i < 100; i++) {
            int candleInterval = CandleStick.particleInterval(random);
            int censerInterval = Censer.particleInterval(random);
            require(candleInterval >= 1 && candleInterval <= 2, "candle particle interval remains in the intended range");
            require(censerInterval >= 2 && censerInterval <= 3, "censer particle interval remains in the intended range");
        }
    }

    private static void checkSnowLayerConsumption() {
        for (int layers = 1; layers <= 8; layers++) {
            BlockState snow = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layers);
            BlockState remaining = SnowRoofRidge.consumeOneSnowLayer(snow);
            require(remaining.isAir() == (layers == 1), "snow consumption removes only the final layer: " + layers);
            if (layers > 1) {
                require(remaining.getValue(SnowLayerBlock.LAYERS) == layers - 1,
                        "snow consumption retains the remaining layers: " + layers);
            }
        }
    }

    private static void checkSnowRoofRidgeInteractionBounds() {
        BlockState ridge = BlockRegistry.BLACK_ROOF_RIDGE_UPPER.get().defaultBlockState();
        for (int layers = 0; layers <= 15; layers++) {
            BlockState state = ridge.setValue(SnowRoofRidge.SNOW_LAYERS, layers);
            require(snowPredicate("canAddSnow", state) == (layers < 15),
                    "snowballs can only be consumed while the roof ridge has room: " + layers);
            require(snowPredicate("canRemoveSnow", state) == (layers > 0),
                    "shovel durability can only be spent while the roof ridge has snow: " + layers);
        }
    }

    private static boolean snowPredicate(String methodName, BlockState state) {
        try {
            Method method = SnowRoofRidge.class.getMethod(methodName, BlockState.class);
            return (boolean) method.invoke(null, state);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("snow-ridge interaction bounds are checked before item use", exception);
        }
    }

    private static void checkLongTableTransforms() {
        LongTableBlock block = (LongTableBlock) BlockRegistry.LONG_TABLE.get();
        for (Direction.Axis axis : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) {
            for (boolean left : new boolean[]{false, true}) {
                for (boolean right : new boolean[]{false, true}) {
                    BlockState state = block.defaultBlockState().setValue(LongTableBlock.AXIS, axis)
                            .setValue(LongTableBlock.LEFT, left).setValue(LongTableBlock.RIGHT, right);
                    require(block.mirror(state, Mirror.NONE).equals(state),
                            "no mirror leaves a long table unchanged: " + state);
                    BlockState rotated = block.rotate(state, Rotation.CLOCKWISE_180);
                    require(rotated.getValue(LongTableBlock.AXIS) == axis
                                    && rotated.getValue(LongTableBlock.LEFT) == right
                                    && rotated.getValue(LongTableBlock.RIGHT) == left,
                            "180-degree rotation reverses the two connected ends: " + state);
                    BlockState leftRightMirror = block.mirror(state, Mirror.LEFT_RIGHT);
                    boolean swapsLeftRight = axis == Direction.Axis.Z;
                    require(leftRightMirror.getValue(LongTableBlock.LEFT) == (swapsLeftRight ? right : left)
                                    && leftRightMirror.getValue(LongTableBlock.RIGHT) == (swapsLeftRight ? left : right),
                            "left-right mirror only reverses a north-south table: " + state);
                    BlockState frontBackMirror = block.mirror(state, Mirror.FRONT_BACK);
                    swapsLeftRight = axis == Direction.Axis.X;
                    require(frontBackMirror.getValue(LongTableBlock.LEFT) == (swapsLeftRight ? right : left)
                                    && frontBackMirror.getValue(LongTableBlock.RIGHT) == (swapsLeftRight ? left : right),
                            "front-back mirror only reverses an east-west table: " + state);
                }
            }
        }
    }

    private static void checkLanternSelection() {
        for (boolean hanging : new boolean[]{false, true}) {
            Block block = hanging ? BlockRegistry.HANGING_RED_LANTERN_STREETLIGHT.get()
                    : BlockRegistry.RED_LANTERN_STREETLIGHT.get();
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                for (int lanterns = 1; lanterns <= 3; lanterns++) {
                    for (boolean lit : new boolean[]{false, true}) {
                        BlockState state = block.defaultBlockState().setValue(HangingLantern.FACING, facing)
                                .setValue(HangingLantern.LANTERNS, lanterns).setValue(DecorativeBlock.LIT, lit);
                        VoxelShape outline = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
                        VoxelShape collision = state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
                        Vec3 body = rotateNorth(new Vec3(0.5, 0.5, hanging ? 0.5 : -0.5), facing);
                        Vec3 side = rotateNorth(new Vec3(-2, 0.5, hanging ? 0.5 : -0.5), facing);
                        require(outline.clip(side, body, BlockPos.ZERO) != null,
                                "lantern body can be selected from its side: " + state);
                        require(outline.clip(body.add(0, -3, 0), body, BlockPos.ZERO) != null,
                                "lantern body can be selected from below: " + state);
                        Vec3 upper = rotateNorth(new Vec3(0.5, 1.5, hanging ? 0.5 : 0.125), facing);
                        require(containsProbe(outline, upper), "lantern outline includes its upper visible part: " + state);
                        require(!containsProbe(collision, body), "lantern selection does not create a solid body collision: " + state);
                        require(!Shapes.joinIsNotEmpty(collision, outline, BooleanOp.ONLY_FIRST),
                                "lantern collision rods remain within the selectable outline: " + state);
                        require(!collision.isEmpty(), "lantern retains its narrow rod collision: " + state);
                    }
                }
            }
        }
    }

    private static void checkStreetlightPoleSelection() {
        Block block = BlockRegistry.STREETLIGHT_POLE.get();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState state = block.defaultBlockState().setValue(DecorativeBlock.FACING, facing);
            VoxelShape outline = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            VoxelShape collision = state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            Vec3 upper = rotateNorth(new Vec3(0.5, 1.75, 0.125), facing);
            require(outline.clip(rotateNorth(new Vec3(-2, 1.75, 0.125), facing), upper, BlockPos.ZERO) != null,
                    "streetlight pole upper part can be selected from the side: " + facing);
            require(containsProbe(outline, rotateNorth(new Vec3(0.3, 1.5, 0.25), facing)),
                    "streetlight pole outline includes its visible ornament width: " + facing);
            require(!containsProbe(collision, rotateNorth(new Vec3(0.3, 1.5, 0.25), facing)),
                    "streetlight pole wide selection retains narrow collision: " + facing);
            require(containsProbe(collision, upper), "streetlight pole retains its tall shaft collision: " + facing);
        }
    }

    private static void checkDecorativeStairCorners() {
        List<Block> stairs = List.of(BlockRegistry.RED_CARVED_WOODEN_STAIRS.get(), BlockRegistry.BLUE_CARVED_WOODEN_STAIRS.get(),
                BlockRegistry.BLUE_CARVED_WOODEN_BRACKET_STAIRS.get(), BlockRegistry.CYAN_CARVED_WOODEN_STAIRS.get(),
                BlockRegistry.GREEN_CARVED_WOODEN_STAIRS.get(), BlockRegistry.GILDED_DARK_OAK_STAIRS.get());
        for (Block block : stairs) {
            require(block instanceof StraightStairBlock, "decorative stair keeps its original straight-only behavior: " + block);
            require(!block.defaultBlockState().hasProperty(StairBlock.SHAPE),
                    "decorative stair does not gain automatic corner-merge states: " + block);
        }
    }

    private static void checkRoofRidgeStates() {
        for (Block ridge : List.of(BlockRegistry.BLACK_MAIN_ROOF_RIDGE_STAIRS.get(), BlockRegistry.YELLOW_MAIN_ROOF_RIDGE_STAIRS.get())) {
            require(ridge instanceof StraightStairBlock, "roof ridge retains its straight-only block behavior: " + ridge);
            require(!ridge.defaultBlockState().hasProperty(StairBlock.SHAPE), "roof ridge does not gain unsupported corner models: " + ridge);
        }
    }

    private static boolean containsProbe(VoxelShape shape, Vec3 point) {
        double radius = 0.001;
        VoxelShape probe = Shapes.box(point.x - radius, point.y - radius, point.z - radius,
                point.x + radius, point.y + radius, point.z + radius);
        return !Shapes.joinIsNotEmpty(probe, shape, BooleanOp.ONLY_FIRST);
    }

    private static Vec3 rotateNorth(Vec3 point, Direction facing) {
        return switch (facing) {
            case NORTH -> point;
            case WEST -> new Vec3(point.z, point.y, 1 - point.x);
            case SOUTH -> new Vec3(1 - point.x, point.y, 1 - point.z);
            case EAST -> new Vec3(1 - point.z, point.y, point.x);
            default -> throw new IllegalArgumentException("Not horizontal: " + facing);
        };
    }

    private static void require(boolean condition, String message) {
        checks++;
        Assertions.require(condition, message);
    }
}
