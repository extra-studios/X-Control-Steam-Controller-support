package dev.steampad;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** Strength and which things buzz. */
public class HapticsScreen extends PadScreen {
    public HapticsScreen(Screen parent) {
        super(parent, "Haptics");
    }

    @Override
    protected void init() {
        int x = width / 2 - 135;
        keycap("Less", x, 66, 50, () -> change(-25));
        keycap("More", x + 220, 66, 50, () -> change(25));
        Haptics[] all = Haptics.values();
        for (int i = 0; i < all.length; i++) {
            Haptics h = all[i];
            keycap(h.label + ": " + (h.on ? "On" : "Off"), x + i % 2 * 138, 96 + i / 2 * 24, 132, () -> {
                h.on = !h.on;
                h.play(35000, 150);
                refresh();
            });
        }
        keycap("All haptics: " + (Config.haptics ? "On" : "Off"), x, 172, 132, () -> {
            Config.haptics = !Config.haptics;
            refresh();
        });
        keycap("Done", x + 138, 172, 132, this::close);
    }

    private void change(int step) {
        Config.hapticStrength = Math.max(25, Math.min(150, Config.hapticStrength + step));
        Haptics.HURT.play(35000, 200);
        refresh();
    }

    private void refresh() {
        Config.save();
        clearAndInit();
    }

    private void keycap(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(new PadButton(text, x, y, w, 20, action));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int x = width / 2 - 80;
        PadButton.cap(ctx, x, 66, 160, 20, 0xFFE8E8E8, 0xE01C1C22);
        ctx.fill(x + 3, 68, x + 3 + 154 * Config.hapticStrength / 150, 82, 0xFF4E9A35);
        ctx.drawCenteredTextWithShadow(textRenderer, "Strength " + Config.hapticStrength + "%", width / 2, 71, 0xFFFFFF);
    }
}
