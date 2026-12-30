package dev.steampad;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;

import static org.lwjgl.glfw.GLFW.*;

/** Picture of the controller with lines to what each button does. */
public class GuideScreen extends PadScreen {
    private static final Identifier ART = new Identifier("steampad", "textures/gui/controller.png");
    private static final int GREEN = 0xFF7ED957;
    // {button, x, y} on the 1470 x 1070 drawing, each side listed from top to bottom.
    private static final int[][] LEFT = {
            {Pad.LT, 310, 22}, {GLFW_GAMEPAD_BUTTON_LEFT_BUMPER, 250, 70}, {GLFW_GAMEPAD_BUTTON_BACK, 483, 115},
            {GLFW_GAMEPAD_BUTTON_DPAD_UP, 295, 145}, {GLFW_GAMEPAD_BUTTON_DPAD_LEFT, 215, 220},
            {GLFW_GAMEPAD_BUTTON_DPAD_RIGHT, 375, 220}, {GLFW_GAMEPAD_BUTTON_DPAD_DOWN, 295, 295},
            {GLFW_GAMEPAD_BUTTON_LEFT_THUMB, 525, 290}};
    private static final int[][] RIGHT = {
            {Pad.RT, 1160, 22}, {GLFW_GAMEPAD_BUTTON_RIGHT_BUMPER, 1220, 70}, {GLFW_GAMEPAD_BUTTON_START, 985, 115},
            {GLFW_GAMEPAD_BUTTON_Y, 1173, 138}, {GLFW_GAMEPAD_BUTTON_X, 1092, 217}, {GLFW_GAMEPAD_BUTTON_B, 1256, 217},
            {GLFW_GAMEPAD_BUTTON_RIGHT_THUMB, 942, 290}, {GLFW_GAMEPAD_BUTTON_A, 1173, 298}};

    public GuideScreen(Screen parent) {
        super(parent, "SteamPad X: Controls");
    }

    @Override
    protected void init() {
        button("Done", width / 2 - 75, height - 24, 150, this::close);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int w = Math.max(100, Math.min(width - 210, (height - 62) * 1470 / 1070));
        int h = w * 1070 / 1470;
        int x = (width - w) / 2, y = 32;
        RenderSystem.enableBlend();
        ctx.drawTexture(ART, x, y, w, h, 0, 0, 735, 536, 735, 536);
        side(ctx, LEFT, x, y, w, h, true);
        side(ctx, RIGHT, x, y, w, h, false);
    }

    private void side(DrawContext ctx, int[][] points, int x, int y, int w, int h, boolean left) {
        int gap = Math.max(10, (height - 62) / points.length);
        for (int i = 0; i < points.length; i++) {
            int button = points[i][0];
            int px = x + points[i][1] * w / 1470, py = y + points[i][2] * h / 1070;
            String text = "";
            if (button == GLFW_GAMEPAD_BUTTON_LEFT_THUMB) text = "Move/";
            if (button == GLFW_GAMEPAD_BUTTON_RIGHT_THUMB) text = "Look/";
            String action = "-";
            for (Action a : Action.values()) if (a.button == button) action = a.label;
            text += action;
            int ly = y + i * gap;
            int edge = left ? x - 6 : x + w + 6;
            ctx.drawText(textRenderer, text, left ? edge - textRenderer.getWidth(text) - 2 : edge + 2, ly, 0xFFFFFF, true);
            line(ctx, edge, ly + 4, px, py);
            ctx.fill(px - 2, py - 2, px + 2, py + 2, GREEN);
        }
    }

    private static void line(DrawContext ctx, int x1, int y1, int x2, int y2) {
        int steps = Math.max(1, Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)));
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / steps, y = y1 + (y2 - y1) * i / steps;
            ctx.fill(x, y, x + 1, y + 1, GREEN);
        }
    }
}
