package dev.steampad;

import dev.steampad.mixin.KeyBindingAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;

import java.util.HashSet;
import java.util.Set;

import static org.lwjgl.glfw.GLFW.*;

/** Console-style layout used while playing. */
final class GameControls {
    private static boolean sneakToggle, sneakDown, sprintDown;
    /** Keys the controller itself is holding, so we never release a keyboard or mouse press. */
    private static final Set<KeyBinding> padHeld = new HashSet<>();

    static void update(MinecraftClient mc, float seconds) {
        ClientPlayerEntity player = mc.player;
        GameOptions o = mc.options;

        hold(o.jumpKey, GLFW_GAMEPAD_BUTTON_A);
        hold(o.attackKey, Pad.RT);
        hold(o.useKey, Pad.LT);
        hold(o.playerListKey, GLFW_GAMEPAD_BUTTON_BACK);
        tap(o.dropKey, GLFW_GAMEPAD_BUTTON_DPAD_DOWN);
        tap(o.togglePerspectiveKey, GLFW_GAMEPAD_BUTTON_DPAD_UP);
        tap(o.chatKey, GLFW_GAMEPAD_BUTTON_DPAD_RIGHT);
        emote(o, GLFW_GAMEPAD_BUTTON_DPAD_LEFT);
        tap(o.inventoryKey, GLFW_GAMEPAD_BUTTON_Y);
        tap(o.inventoryKey, GLFW_GAMEPAD_BUTTON_X); // craft: Java crafts from the inventory screen

        // B toggles sneak on the ground, and is hold-to-descend when flying, swimming or riding.
        boolean holdToSneak = player.getAbilities().flying || player.isTouchingWater() || player.hasVehicle();
        if (holdToSneak) sneakToggle = false;
        else if (Pad.pressed(GLFW_GAMEPAD_BUTTON_B)) sneakToggle = !sneakToggle;
        boolean sneak = sneakToggle
                || (holdToSneak && Pad.held(GLFW_GAMEPAD_BUTTON_B))
                || Pad.held(GLFW_GAMEPAD_BUTTON_RIGHT_THUMB);
        if (sneak != sneakDown) set(o.sneakKey, sneakDown = sneak, o.getSneakToggled().getValue());

        // Click the left stick to sprint; it lasts until you stop pushing forward.
        boolean sprint = Pad.pressed(GLFW_GAMEPAD_BUTTON_LEFT_THUMB) || (sprintDown && Pad.leftY < -0.5f);
        if (sprint != sprintDown) set(o.sprintKey, sprintDown = sprint, o.getSprintToggled().getValue());

        int step = (Pad.pressed(GLFW_GAMEPAD_BUTTON_RIGHT_BUMPER) ? 1 : 0)
                - (Pad.pressed(GLFW_GAMEPAD_BUTTON_LEFT_BUMPER) ? 1 : 0);
        if (step != 0) player.getInventory().selectedSlot = Math.floorMod(player.getInventory().selectedSlot + step, 9);

        if (Pad.rightX != 0f || Pad.rightY != 0f) {
            // changeLookDirection turns 0.15 degrees per unit; squaring gives finer aim near the centre.
            double scale = Config.lookSpeed * seconds / 0.15;
            double x = Pad.rightX * Math.abs(Pad.rightX) * scale;
            double y = Pad.rightY * Math.abs(Pad.rightY) * scale * (Config.invertY ? -1 : 1);
            player.changeLookDirection(x, y);
        }

        if (Pad.pressed(GLFW_GAMEPAD_BUTTON_START)) mc.openGameMenu(false);
    }

    /** Let go of anything we were holding, so nothing sticks when a menu opens. */
    static void release(MinecraftClient mc) {
        GameOptions o = mc.options;
        padHeld.forEach(key -> key.setPressed(false));
        padHeld.clear();
        // In "toggle" mode the game keeps the state itself, so leave our record of it alone.
        if (sneakDown && !o.getSneakToggled().getValue()) o.sneakKey.setPressed(sneakDown = false);
        if (sprintDown && !o.getSprintToggled().getValue()) o.sprintKey.setPressed(sprintDown = false);
    }

    /** In "toggle" mode each press flips the key, so press on both edges. */
    private static void set(KeyBinding key, boolean down, boolean toggleMode) {
        key.setPressed(toggleMode || down);
    }

    private static void hold(KeyBinding key, int button) {
        if (Pad.pressed(button)) count(key);
        if (Pad.held(button)) {
            key.setPressed(true);
            padHeld.add(key);
        } else if (padHeld.remove(key)) {
            key.setPressed(false);
        }
    }

    /** Java has no emotes, so this presses the key binding named by emoteKey (e.g. from an emote mod). */
    private static void emote(GameOptions o, int button) {
        if (!Pad.pressed(button) || Config.emoteKey.isEmpty()) return;
        for (KeyBinding key : o.allKeys) {
            if (key.getTranslationKey().equals(Config.emoteKey)) count(key);
        }
    }

    private static void tap(KeyBinding key, int button) {
        if (Pad.pressed(button)) count(key);
    }

    /** Registers one press, as wasPressed() sees it. */
    private static void count(KeyBinding key) {
        KeyBindingAccessor a = (KeyBindingAccessor) key;
        a.steampad$setTimesPressed(a.steampad$getTimesPressed() + 1);
    }
}
