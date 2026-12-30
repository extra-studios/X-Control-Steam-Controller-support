package dev.steampad;

import dev.steampad.mixin.HandledScreenAccessor;
import dev.steampad.mixin.MouseAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.Window;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

import static org.lwjgl.glfw.GLFW.*;

/** Stick-driven cursor for menus and inventories. */
final class MenuControls {
    private static float scrollWait;

    static void update(MinecraftClient mc, Screen screen, float seconds) {
        if (Pad.pressed(GLFW_GAMEPAD_BUTTON_B) || Pad.pressed(GLFW_GAMEPAD_BUTTON_START)) {
            screen.keyPressed(GLFW_KEY_ESCAPE, 0, 0);
            return;
        }

        Window w = mc.getWindow();
        double oldX = mc.mouse.getX(), oldY = mc.mouse.getY();
        double px = oldX, py = oldY;
        boolean moved = Pad.leftX != 0f || Pad.leftY != 0f;
        if (moved) {
            double speed = Config.cursorSpeed * seconds * w.getWidth() / w.getScaledWidth();
            px = Math.max(0, Math.min(w.getWidth() - 1, px + Pad.leftX * speed));
            py = Math.max(0, Math.min(w.getHeight() - 1, py + Pad.leftY * speed));
            GLFW.glfwSetCursorPos(w.getHandle(), px, py);
            ((MouseAccessor) mc.mouse).steampad$setX(px);
            ((MouseAccessor) mc.mouse).steampad$setY(py);
        }
        double sx = (double) w.getScaledWidth() / w.getWidth();
        double sy = (double) w.getScaledHeight() / w.getHeight();
        double x = px * sx, y = py * sy;

        scrollWait -= seconds;
        if (Math.abs(Pad.rightY) > 0.5f && scrollWait <= 0f) {
            screen.mouseScrolled(x, y, 0, -Math.signum(Pad.rightY));
            scrollWait = 0.12f;
        }

        // Y = quick move (shift-click), as on console.
        if (Pad.pressed(GLFW_GAMEPAD_BUTTON_Y) && screen instanceof HandledScreen<?>) {
            HandledScreenAccessor handled = (HandledScreenAccessor) screen;
            Slot slot = handled.steampad$getFocusedSlot();
            if (slot != null) handled.steampad$onMouseClick(slot, slot.id, 0, SlotActionType.QUICK_MOVE);
        }

        // A = left click (and drag), X = right click (split stack / place one).
        click(screen, GLFW_GAMEPAD_BUTTON_A, GLFW_MOUSE_BUTTON_LEFT, x, y, moved, (px - oldX) * sx, (py - oldY) * sy);
        if (mc.currentScreen == screen) {
            click(screen, GLFW_GAMEPAD_BUTTON_X, GLFW_MOUSE_BUTTON_RIGHT, x, y, moved, (px - oldX) * sx, (py - oldY) * sy);
        }
    }

    private static void click(Screen screen, int button, int mouseButton, double x, double y,
                              boolean moved, double dx, double dy) {
        if (Pad.pressed(button)) screen.mouseClicked(x, y, mouseButton);
        else if (Pad.held(button) && moved) screen.mouseDragged(x, y, mouseButton, dx, dy);
        else if (Pad.released(button)) screen.mouseReleased(x, y, mouseButton);
    }
}
