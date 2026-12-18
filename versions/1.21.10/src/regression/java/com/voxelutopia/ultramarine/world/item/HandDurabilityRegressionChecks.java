package com.voxelutopia.ultramarine.world.item;

import com.voxelutopia.ultramarine.world.block.CandleStick;
import com.voxelutopia.ultramarine.world.block.RoofTiles;
import com.voxelutopia.ultramarine.world.block.SnowRoofRidge;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.io.InputStream;

public final class HandDurabilityRegressionChecks {
    private static final String EXPECTED_DESCRIPTOR =
            "(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;)V";

    private HandDurabilityRegressionChecks() {
    }

    public static int run() {
        int checks = 0;
        checks += requireHandAwareDurability(CandleStick.class);
        checks += requireHandAwareDurability(RoofTiles.class);
        checks += requireHandAwareDurability(SnowRoofRidge.class);
        checks += requireHandAwareDurability(WoodenMallet.class);
        return checks;
    }

    private static int requireHandAwareDurability(Class<?> productionClass) {
        String resource = productionClass.getName().replace('.', '/') + ".class";
        int[] calls = {0};
        try (InputStream stream = productionClass.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) throw new AssertionError("Missing production class bytes for " + productionClass.getName());
            new ClassReader(stream).accept(new ClassVisitor(Opcodes.ASM9) {
                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor, String signature,
                                                 String[] exceptions) {
                    return new MethodVisitor(Opcodes.ASM9) {
                        @Override
                        public void visitMethodInsn(int opcode, String owner, String methodName,
                                                    String methodDescriptor, boolean isInterface) {
                            if (owner.equals("net/minecraft/world/item/ItemStack")
                                    && methodName.equals("hurtAndBreak")
                                    && methodDescriptor.equals(EXPECTED_DESCRIPTOR)) {
                                calls[0]++;
                            }
                        }
                    };
                }
            }, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        } catch (IOException failure) {
            throw new AssertionError("Cannot inspect hand durability call in " + productionClass.getName(), failure);
        }
        if (calls[0] != 1) {
            throw new AssertionError(productionClass.getSimpleName()
                    + " must call ItemStack.hurtAndBreak with its InteractionHand exactly once");
        }
        return 1;
    }
}
