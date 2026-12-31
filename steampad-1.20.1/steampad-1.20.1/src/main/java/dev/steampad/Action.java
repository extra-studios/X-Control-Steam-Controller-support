package dev.steampad;

import static org.lwjgl.glfw.GLFW.*;

/** Everything that can be rebound, with its default controller button (-1 = unbound). */
public enum Action {
    JUMP("Jump", GLFW_GAMEPAD_BUTTON_A),
    SNEAK("Sneak", GLFW_GAMEPAD_BUTTON_B),
    CRAFT("Craft", GLFW_GAMEPAD_BUTTON_X),
    INVENTORY("Inventory", GLFW_GAMEPAD_BUTTON_Y),
    ATTACK("Attack", Pad.RT),
    USE("Use / place", Pad.LT),
    PREVIOUS("Hotbar left", GLFW_GAMEPAD_BUTTON_LEFT_BUMPER),
    NEXT("Hotbar right", GLFW_GAMEPAD_BUTTON_RIGHT_BUMPER),
    SPRINT("Sprint", GLFW_GAMEPAD_BUTTON_LEFT_THUMB),
    SNEAK_HOLD("Hold sneak", GLFW_GAMEPAD_BUTTON_RIGHT_THUMB),
    PLAYERS("List players", GLFW_GAMEPAD_BUTTON_BACK),
    MENU("Open menu", GLFW_GAMEPAD_BUTTON_START),
    EMOTE("Emote", GLFW_GAMEPAD_BUTTON_DPAD_LEFT),
    DROP("Drop", GLFW_GAMEPAD_BUTTON_DPAD_DOWN),
    CHAT("Chat", GLFW_GAMEPAD_BUTTON_DPAD_RIGHT),
    VIEW("Change view", GLFW_GAMEPAD_BUTTON_DPAD_UP),
    OFFHAND("Swap off-hand", -1);

    private static final String[] BUTTONS = {"A", "B", "X", "Y", "LB", "RB", "View", "Menu", "Steam",
            "L stick", "R stick", "D-up", "D-right", "D-down", "D-left", "LT", "RT"};

    public final String label;
    public final int fallback;
    public int button;

    Action(String label, int fallback) {
        this.label = label;
        this.fallback = this.button = fallback;
    }

    public String buttonName() {
        return button < 0 ? "-" : BUTTONS[button];
    }

    /** Gives this action a button, unbinding whatever had it so two actions never clash. */
    public void bind(int newButton) {
        for (Action a : values()) if (a.button == newButton) a.button = -1;
        button = newButton;
    }
}
