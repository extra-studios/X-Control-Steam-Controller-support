package dev.steampad;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.glfw.GLFW.*;

/** Picture of the controller. Click a binding to show only that one and change it. */
public class GuideScreen extends PadScreen implements Capturing {
    private static final Identifier ART = new Identifier("steampad", "textures/gui/controller.png");
    private static final int GREEN = 0xFF7ED957, YELLOW = 0xFFFFFF55;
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

    private final List<Label> labels = new ArrayList<>();
    private int selected = -1; // controller button, or -1 for "show everything"
    private ButtonWidget choose;
    private int artX, artW, artH;

    public GuideScreen(Screen parent) {
        super(parent, "Controls");
    }

    @Override
    protected void init() {
        artW = Math.max(100, Math.min(width - 210, (height - 101) * 1470 / 1070));
        artH = artW * 1070 / 1470;
        artX = (width - artW) / 2;
        labels.clear();
        add(LEFT, true);
        add(RIGHT, false);
        choose = button("Choose action", width / 2 - 155, height - 24, 150, () -> {
            int target = selected;
            selected = -1;
            client.setScreen(new PickScreen(this, target));
        });
        button("Done", width / 2 + 5, height - 24, 150, this::close);
        select(selected);
    }

    private void add(int[][] points, boolean left) {
        int gap = Math.max(10, (height - 95) / points.length);
        for (int i = 0; i < points.length; i++) {
            int b = points[i][0];
            String text = b == GLFW_GAMEPAD_BUTTON_LEFT_THUMB ? "Move/"
                    : b == GLFW_GAMEPAD_BUTTON_RIGHT_THUMB ? "Look/" : "";
            Action action = actionOn(b);
            text += action == null ? "-" : action.label;
            int w = textRenderer.getWidth(text) + 4;
            int edge = left ? artX - 6 : artX + artW + 6;
            Label label = new Label(b, left ? edge - w : edge, 63 + i * gap, w, text);
            label.edge = edge;
            label.dotX = artX + points[i][1] * artW / 1470;
            label.dotY = 63 + points[i][2] * artH / 1070;
            labels.add(addDrawableChild(label));
        }
    }

    private static Action actionOn(int button) {
        for (Action a : Action.values()) if (a.button == button) return a;
        return null;
    }

    private void select(int button) {
        selected = button;
        for (Label l : labels) l.visible = button < 0 || l.button == button;
        choose.visible = button >= 0;
        Pad.blockHeld();
    }

    @Override
    public boolean capture() {
        if (selected < 0) return false;
        int pressed = Pad.anyPressed();
        if (pressed >= 0) {
            Action action = actionOn(selected);
            if (action != null) action.bind(pressed);
            Config.save();
            selected = -1;
            Pad.blockHeld();
            clearAndInit();
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (super.mouseClicked(mouseX, mouseY, mouseButton)) return true;
        for (Label l : labels) {
            if (l.visible && Math.abs(mouseX - l.dotX) <= 5 && Math.abs(mouseY - l.dotY) <= 5) {
                l.onPress();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (selected >= 0 && keyCode == GLFW.GLFW_KEY_ESCAPE) {
            select(-1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        RenderSystem.enableBlend();
        ctx.drawTexture(ART, artX, 63, artW, artH, 0, 0, 735, 536, 735, 536);
        for (Label l : labels) {
            if (!l.visible) continue;
            boolean lit = l.button == selected || l.isSelected();
            int color = lit ? YELLOW : GREEN;
            ctx.drawText(textRenderer, l.getMessage(), l.getX() + 2, l.getY(), lit ? YELLOW : 0xFFFFFF, true);
            line(ctx, l.edge, l.getY() + 4, l.dotX, l.dotY, color);
            ctx.fill(l.dotX - 2, l.dotY - 2, l.dotX + 2, l.dotY + 2, color);
        }
        if (selected >= 0) {
            ctx.drawCenteredTextWithShadow(textRenderer, "Press the new button (Esc cancels)",
                    width / 2, height - 36, YELLOW);
        }
    }

    private static void line(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        int steps = Math.max(1, Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)));
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / steps, y = y1 + (y2 - y1) * i / steps;
            ctx.fill(x, y, x + 1, y + 1, color);
        }
    }

    /** Clickable area over one label; the screen does the drawing. */
    private class Label extends PressableWidget {
        final int button;
        int edge, dotX, dotY;

        Label(int button, int x, int y, int w, String text) {
            super(x, y, w, 10, Text.literal(text));
            this.button = button;
        }

        @Override
        public void onPress() {
            if (actionOn(button) == null) client.setScreen(new PickScreen(GuideScreen.this, button));
            else select(selected == button ? -1 : button);
        }

        @Override
        protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            appendDefaultNarrations(builder);
        }
    }
}
