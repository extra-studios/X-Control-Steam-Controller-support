package dev.steampad;

import dev.steampad.mixin.CreativeScreenAccessor;
import dev.steampad.mixin.HandledScreenAccessor;
import dev.steampad.mixin.MouseAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.Window;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.lwjgl.glfw.GLFW.*;

/** Controller cursor for menus and inventories. */
final class MenuControls {
    private static float scrollWait;

    private static float navWait;
    private static boolean navHeld;

    static void update(MinecraftClient mc, Screen screen, float seconds) {
        if (Pad.pressed(GLFW_GAMEPAD_BUTTON_B) || Pad.pressed(Action.MENU.button)) {
            screen.keyPressed(GLFW_KEY_ESCAPE, 0, 0);
            return;
        }

        Window w = mc.getWindow();
        double oldX = mc.mouse.getX(), oldY = mc.mouse.getY();
        double px = oldX, py = oldY;
        // Left stick or D-pad jumps between buttons and slots. The mouse or trackpad still moves freely.
        int dx = Pad.held(GLFW_GAMEPAD_BUTTON_DPAD_RIGHT) || Pad.leftX > 0.5f ? 1
                : Pad.held(GLFW_GAMEPAD_BUTTON_DPAD_LEFT) || Pad.leftX < -0.5f ? -1 : 0;
        int dy = dx != 0 ? 0 : Pad.held(GLFW_GAMEPAD_BUTTON_DPAD_DOWN) || Pad.leftY > 0.5f ? 1
                : Pad.held(GLFW_GAMEPAD_BUTTON_DPAD_UP) || Pad.leftY < -0.5f ? -1 : 0;
        boolean moved = false;
        navWait -= seconds;
        if (dx == 0 && dy == 0) {
            navWait = 0f;
            navHeld = false;
        } else if (navWait <= 0f) {
            navWait = navHeld ? 0.15f : 0.3f;
            navHeld = true;
            double[] to = Navigator.next(screen, px * w.getScaledWidth() / w.getWidth(),
                    py * w.getScaledHeight() / w.getHeight(), dx, dy);
            if (to != null) {
                px = to[0] * w.getWidth() / w.getScaledWidth();
                py = to[1] * w.getHeight() / w.getScaledHeight();
                GLFW.glfwSetCursorPos(w.getHandle(), px, py);
                ((MouseAccessor) mc.mouse).steampad$setX(px);
                ((MouseAccessor) mc.mouse).steampad$setY(py);
                moved = true;
            }
        }

        // Shoulder buttons flip through creative tabs.
        if (screen instanceof CreativeInventoryScreen) {
            int step = (Pad.pressed(GLFW_GAMEPAD_BUTTON_RIGHT_BUMPER) ? 1 : 0)
                    - (Pad.pressed(GLFW_GAMEPAD_BUTTON_LEFT_BUMPER) ? 1 : 0);
            if (step != 0) {
                List<ItemGroup> tabs = new ArrayList<>(ItemGroups.getGroupsToDisplay());
                tabs.sort(Comparator.<ItemGroup>comparingInt(t -> t.getRow().ordinal()).thenComparingInt(ItemGroup::getColumn));
                int now = tabs.indexOf(CreativeScreenAccessor.steampad$getSelectedTab());
                ((CreativeScreenAccessor) screen).steampad$setSelectedTab(tabs.get(Math.floorMod(now + step, tabs.size())));
            }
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

        // A or right trigger = left click (and drag), X = right click (split stack / place one).
        click(screen, GLFW_GAMEPAD_BUTTON_A, GLFW_MOUSE_BUTTON_LEFT, x, y, moved, (px - oldX) * sx, (py - oldY) * sy);
        if (mc.currentScreen == screen) {
            click(screen, Pad.RT, GLFW_MOUSE_BUTTON_LEFT, x, y, moved, (px - oldX) * sx, (py - oldY) * sy);
        }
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
