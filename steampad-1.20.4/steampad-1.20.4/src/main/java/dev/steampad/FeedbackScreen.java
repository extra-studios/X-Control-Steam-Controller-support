package dev.steampad;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** Three columns to switch the extras on or off. Also shown once on first start. */
public class FeedbackScreen extends PadScreen {
    private final boolean firstStart;

    public FeedbackScreen(Screen parent, boolean firstStart) {
        super(parent, firstStart ? "Your adventure, your feel" : "Prompts and haptics");
        this.firstStart = firstStart;
    }

    @Override
    protected void init() {
        int x = width / 2 - 154;
        toggle(x, Config.contextPrompts, () -> Config.contextPrompts = !Config.contextPrompts);
        toggle(x + 106, Config.haptics, () -> {
            Config.haptics = !Config.haptics;
            if (Config.haptics) Battery.rumble(30000, 150);
        });
        toggle(x + 212, Config.batteryWarning, () -> Config.batteryWarning = !Config.batteryWarning);
        if (firstStart) {
            button("Let\u2019s play!", width / 2 - 100, 175, 200, this::close);
        } else {
            button("Tune haptics", width / 2 - 155, 175, 150, () -> client.setScreen(new HapticsScreen(this)));
            button("Done", width / 2 + 5, 175, 150, this::close);
            button("Startup screen: " + (Config.startupScreen ? "On" : "Off"), width / 2 - 100, 199, 200, () -> {
                Config.startupScreen = !Config.startupScreen;
                Config.save();
                clearAndInit();
            });
        }
    }

    private void toggle(int x, boolean on, Runnable flip) {
        button(on ? "On" : "Off", x, 145, 96, () -> {
            flip.run();
            Config.save();
            clearAndInit();
        });
    }

    @Override
    public void close() {
        Config.setupDone = true;
        Config.save();
        super.close();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        column(ctx, width / 2 - 106, "prompts", "Button prompts", "Know what each", "button does");
        column(ctx, width / 2, "haptics", "Haptics", "Feel every hit", "and blast");
        column(ctx, width / 2 + 106, "low_battery", "Battery alert", "A warning", "at 15%");
        if (firstStart) ctx.drawCenteredTextWithShadow(textRenderer,
                "Change these any time in SteamPad X", width / 2, 202, 0xAAAAAA);
    }

    private void column(DrawContext ctx, int mid, String icon, String name, String line1, String line2) {
        ButtonIcons.draw(ctx, icon, mid - 16, 68, 32);
        ctx.drawCenteredTextWithShadow(textRenderer, name, mid, 105, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, line1, mid, 119, 0xAAAAAA);
        ctx.drawCenteredTextWithShadow(textRenderer, line2, mid, 130, 0xAAAAAA);
    }
}
