package dev.steampad;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

import static org.lwjgl.glfw.GLFW.*;

/** The controller drawing with held buttons and stick movement lit up. */
public final class Overlay {
    private static final Identifier ART = new Identifier("steampad", "textures/gui/controller.png");
    // {button, x, y, radius} on the 1470 x 1070 drawing.
    private static final int[][] SPOTS = {
            {Pad.LT, 305, 30, 45}, {Pad.RT, 1165, 30, 45},
            {GLFW_GAMEPAD_BUTTON_LEFT_BUMPER, 255, 72, 40}, {GLFW_GAMEPAD_BUTTON_RIGHT_BUMPER, 1215, 72, 40},
            {GLFW_GAMEPAD_BUTTON_BACK, 483, 115, 32}, {GLFW_GAMEPAD_BUTTON_START, 985, 115, 32},
            {GLFW_GAMEPAD_BUTTON_GUIDE, 735, 207, 50},
            {GLFW_GAMEPAD_BUTTON_DPAD_UP, 295, 155, 32}, {GLFW_GAMEPAD_BUTTON_DPAD_DOWN, 295, 285, 32},
            {GLFW_GAMEPAD_BUTTON_DPAD_LEFT, 225, 220, 32}, {GLFW_GAMEPAD_BUTTON_DPAD_RIGHT, 365, 220, 32},
            {GLFW_GAMEPAD_BUTTON_Y, 1173, 138, 40}, {GLFW_GAMEPAD_BUTTON_X, 1092, 217, 40},
            {GLFW_GAMEPAD_BUTTON_B, 1256, 217, 40}, {GLFW_GAMEPAD_BUTTON_A, 1173, 298, 40}};

    public static int width() {
        return Config.overlaySize;
    }

    public static int height() {
        return Config.overlaySize * 1070 / 1470;
    }

    /** Position is stored as a share of the free space, so it stays on screen at any resolution. */
    public static int left(int screenWidth) {
        return Math.round(Config.overlayX * (screenWidth - width()));
    }

    public static int top(int screenHeight) {
        return Math.round(Config.overlayY * (screenHeight - height()));
    }

    public static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.overlay || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        draw(ctx, left(ctx.getScaledWindowWidth()), top(ctx.getScaledWindowHeight()));
    }

    public static void draw(DrawContext ctx, int x, int y) {
        int w = width(), color = 0xE0000000 | Config.overlayColor;
        for (int[] s : SPOTS) {
            if (Pad.down(s[0])) circle(ctx, x + s[1] * w / 1470, y + s[2] * w / 1470, Math.max(1, s[3] * w / 1470), color);
        }
        RenderSystem.enableBlend();
        ctx.drawTexture(ART, x, y, w, height(), 0, 0, 735, 536, 735, 536);
        stick(ctx, x, y, 525, Pad.leftX, Pad.leftY, GLFW_GAMEPAD_BUTTON_LEFT_THUMB);
        stick(ctx, x, y, 942, Pad.rightX, Pad.rightY, GLFW_GAMEPAD_BUTTON_RIGHT_THUMB);
    }

    private static void stick(DrawContext ctx, int x, int y, int artX, float moveX, float moveY, int click) {
        boolean pressed = Pad.down(click);
        if (!pressed && moveX == 0f && moveY == 0f) return;
        int w = width();
        circle(ctx, x + Math.round((artX + moveX * 55) * w / 1470), y + Math.round((290 + moveY * 55) * w / 1470),
                Math.max(1, (pressed ? 75 : 45) * w / 1470), 0xE0000000 | Config.overlayColor);
    }

    private static void circle(DrawContext ctx, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.sqrt(r * r + r - dy * dy);
            ctx.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }
}
