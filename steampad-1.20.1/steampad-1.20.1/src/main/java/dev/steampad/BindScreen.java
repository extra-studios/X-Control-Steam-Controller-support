package dev.steampad;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.glfw.GLFW;

/** Click an action, then press the controller button you want for it. */
public class BindScreen extends PadScreen implements Capturing {
    private Action waiting;

    public BindScreen(Screen parent) {
        super(parent, "Rebind");
    }

    @Override
    protected void init() {
        Action[] actions = Action.values();
        for (int i = 0; i < actions.length; i++) {
            Action a = actions[i];
            String value = a == waiting ? "> press <" : a.buttonName();
            button(a.label + ": " + value, width / 2 - 155 + (i % 2) * 160, 30 + (i / 2) * 20, 150, () -> {
                waiting = a;
                Pad.blockHeld();
                clearAndInit();
            });
        }
        button("Reset defaults", width / 2 - 155, height - 24, 150, () -> {
            for (Action a : Action.values()) a.button = a.fallback;
            finish();
        });
        button("Done", width / 2 + 5, height - 24, 150, this::close);
    }

    /** Called every frame. Returns true while the controller is being read for a new binding. */
    public boolean capture() {
        if (waiting == null) return false;
        int pressed = Pad.anyPressed();
        if (pressed >= 0) {
            waiting.bind(pressed);
            finish();
        }
        return true;
    }

    private void finish() {
        waiting = null;
        Pad.blockHeld();
        Config.save();
        clearAndInit();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waiting == null) return super.keyPressed(keyCode, scanCode, modifiers);
        if (keyCode == GLFW.GLFW_KEY_DELETE) waiting.button = -1;
        finish(); // Escape or any other key cancels
        return true;
    }

    @Override
    protected void drawHeader(DrawContext ctx) {
        drawLogo(ctx, width / 2 - 21, 1, 42); // smaller so every binding fits
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        if (waiting != null) {
            ctx.drawCenteredTextWithShadow(textRenderer, "Press a button (keyboard: Esc cancels, Delete unbinds)",
                    width / 2, height - 36, 0xFFFF55);
        }
    }
}
