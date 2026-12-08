package com.voxelutopia.ultramarine.client.screen;

import java.io.IOException;
import java.io.InputStream;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public final class ScreenCallbackRegressionChecks {
    private ScreenCallbackRegressionChecks() {
    }

    public static int run() {
        String resource = "com/voxelutopia/ultramarine/client/screen/WoodworkingWorkbenchScreen.class";
        boolean[] overridesScroll = {false};
        boolean[] overridesMouseClick = {false};
        boolean[] overridesMouseDrag = {false};
        try (InputStream stream = ScreenCallbackRegressionChecks.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) {
                throw new AssertionError("woodworking screen class is available for callback checks");
            }
            new ClassReader(stream).accept(new ClassVisitor(Opcodes.ASM9) {
                @Override
                public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                    if (name.equals("mouseScrolled") && descriptor.equals("(DDDD)Z")) {
                        overridesScroll[0] = true;
                    }
                    if (name.equals("mouseClicked")
                            && descriptor.equals("(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z")) {
                        overridesMouseClick[0] = true;
                    }
                    if (name.equals("mouseDragged")
                            && descriptor.equals("(Lnet/minecraft/client/input/MouseButtonEvent;DD)Z")) {
                        overridesMouseDrag[0] = true;
                    }
                    return null;
                }
            }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        } catch (IOException failure) {
            throw new AssertionError("woodworking screen callback descriptor can be read", failure);
        }
        if (!overridesScroll[0]) {
            throw new AssertionError("woodworking screen must override the Minecraft 1.21.10 scroll callback");
        }
        if (!overridesMouseClick[0]) {
            throw new AssertionError("woodworking screen must override the Minecraft 1.21.10 mouse-click callback");
        }
        if (!overridesMouseDrag[0]) {
            throw new AssertionError("woodworking screen must override the Minecraft 1.21.10 mouse-drag callback");
        }
        return 3;
    }

    public static void main(String[] args) {
        System.out.println("Passed " + run() + " screen callback check.");
    }
}
