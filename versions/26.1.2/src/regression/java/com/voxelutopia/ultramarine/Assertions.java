package com.voxelutopia.ultramarine;

public final class Assertions {

    private Assertions() {
    }

    public static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static <T extends Throwable> void expectThrows(Class<T> type, String message, Runnable action) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (type.isInstance(thrown)) {
                return;
            }
            throw new AssertionError(message + " (expected " + type.getSimpleName()
                    + " but got " + thrown.getClass().getSimpleName() + ")", thrown);
        }
        throw new AssertionError(message + " (expected " + type.getSimpleName() + " but nothing was thrown)");
    }

}
