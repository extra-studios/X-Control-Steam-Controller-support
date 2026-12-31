package dev.steampad;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;

/** Reads the first connected gamepad (Steam Input's virtual Xbox pad). */
public final class Pad {
    public static final int LT = 15, RT = 16, COUNT = 17; // triggers treated as buttons

    private static final GLFWGamepadState STATE = GLFWGamepadState.create();
    private static final boolean[] now = new boolean[COUNT];
    private static final boolean[] before = new boolean[COUNT];
    private static final boolean[] blocked = new boolean[COUNT];
    public static boolean connected;
    /** The controller in use identifies itself as made by Sony. */
    public static boolean sony;
    public static float leftX, leftY, rightX, rightY;

    /** First button that went down this frame, or -1. Used by the rebind screen. */
    public static int anyPressed() {
        for (int i = 0; i < COUNT; i++) if (pressed(i)) return i;
        return -1;
    }

    public static void poll() {
        System.arraycopy(now, 0, before, 0, COUNT);
        boolean found = choose();
        connected = found;
        String guid = found ? GLFW.glfwGetJoystickGUID(current) : null;
        sony = guid != null && guid.length() > 12 && guid.startsWith("4c05", 8);
        for (int i = 0; i <= GLFW.GLFW_GAMEPAD_BUTTON_LAST; i++) {
            now[i] = found && STATE.buttons(i) == GLFW.GLFW_PRESS;
        }
        now[LT] = found && STATE.axes(GLFW.GLFW_GAMEPAD_AXIS_LEFT_TRIGGER) > 0f;
        now[RT] = found && STATE.axes(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER) > 0f;
        for (int i = 0; i < COUNT; i++) {
            if (!now[i] && !before[i]) blocked[i] = false;
        }
        leftX = found ? axis(GLFW.GLFW_GAMEPAD_AXIS_LEFT_X) : 0f;
        leftY = found ? axis(GLFW.GLFW_GAMEPAD_AXIS_LEFT_Y) : 0f;
        rightX = found ? axis(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_X) : 0f;
        rightY = found ? axis(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_Y) : 0f;
    }

    private static int current = -1;

    /** Follows whichever connected controller was used last, and reads it into STATE. */
    private static boolean choose() {
        if (current < 0 || !read(current) || !inUse()) {
            for (int id = GLFW.GLFW_JOYSTICK_1; id <= GLFW.GLFW_JOYSTICK_LAST; id++) {
                if (id != current && read(id) && inUse()) {
                    current = id;
                    return true;
                }
            }
        }
        if (current >= 0 && read(current)) return true;
        // The one in use has gone: fall back to any other.
        for (int id = GLFW.GLFW_JOYSTICK_1; id <= GLFW.GLFW_JOYSTICK_LAST; id++) {
            if (read(id)) {
                current = id;
                return true;
            }
        }
        current = -1;
        return false;
    }

    private static boolean read(int id) {
        return GLFW.glfwJoystickIsGamepad(id) && GLFW.glfwGetGamepadState(id, STATE);
    }

    /** A button, trigger or firm stick push. Small stick drift does not count. */
    private static boolean inUse() {
        for (int i = 0; i <= GLFW.GLFW_GAMEPAD_BUTTON_LAST; i++) {
            if (STATE.buttons(i) == GLFW.GLFW_PRESS) return true;
        }
        for (int i = GLFW.GLFW_GAMEPAD_AXIS_LEFT_X; i <= GLFW.GLFW_GAMEPAD_AXIS_RIGHT_Y; i++) {
            if (Math.abs(STATE.axes(i)) > 0.5f) return true;
        }
        return STATE.axes(GLFW.GLFW_GAMEPAD_AXIS_LEFT_TRIGGER) > 0f
                || STATE.axes(GLFW.GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER) > 0f;
    }

    private static float axis(int index) {
        float v = STATE.axes(index);
        float size = Math.abs(v);
        if (size < Config.deadzone) return 0f;
        return Math.signum(v) * Math.min(1f, (size - Config.deadzone) / (1f - Config.deadzone));
    }

    /** Ignore anything currently held until it is let go (used when a menu opens or closes). */
    public static void blockHeld() {
        for (int i = 0; i < COUNT; i++) blocked[i] = now[i];
    }

    /** Physically down right now, for the overlay (ignores menu blocking). */
    public static boolean down(int b) { return b >= 0 && now[b]; }

    public static boolean held(int b) { return b >= 0 && now[b] && !blocked[b]; }
    public static boolean pressed(int b) { return b >= 0 && now[b] && !before[b] && !blocked[b]; }
    public static boolean released(int b) { return b >= 0 && !now[b] && before[b] && !blocked[b]; }
}
