package dev.leonetic.util.input;

/** Converts Minecraft's one-based mouse buttons to the internal GLFW-style order. */
public final class MouseButtonUtil {
    private MouseButtonUtil() {
    }

    public static int toInternal(int minecraftButton) {
        return switch (minecraftButton) {
            case 1 -> 0; // Left
            case 2 -> 2; // Middle
            case 3 -> 1; // Right
            default -> minecraftButton >= 4 && minecraftButton <= 8 ? minecraftButton - 1 : -1;
        };
    }

    public static int toMinecraft(int internalButton) {
        return switch (internalButton) {
            case 0 -> 1; // Left
            case 1 -> 3; // Right
            case 2 -> 2; // Middle
            default -> internalButton >= 3 && internalButton <= 7 ? internalButton + 1 : -1;
        };
    }
}
