package dev.steampad;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** Prompts, haptics and battery warning. Also shown once on first start. */
public class FeedbackScreen extends PadScreen {
    private final boolean firstStart;

    public FeedbackScreen(Screen parent, boolean firstStart) {
        super(parent, firstStart ? "Choose your extras" : "Prompts and haptics");
        this.firstStart = firstStart;
    }

    @Override
    protected void init() {
        int x = width / 2 - 88;
        button("Button prompts: " + onOff(Config.contextPrompts), x, 70, 200, () -> {
            Config.contextPrompts = !Config.contextPrompts;
            refresh();
        });
        button("Haptics: " + onOff(Config.haptics), x, 98, 200, () -> {
            Config.haptics = !Config.haptics;
            if (Config.haptics) Battery.rumble(30000, 150);
            refresh();
        });
        button("Low battery warning: " + onOff(Config.batteryWarning), x, 126, 200, () -> {
            Config.batteryWarning = !Config.batteryWarning;
            refresh();
        });
        button(firstStart ? "Continue" : "Done", width / 2 - 100, 158, 200, this::close);
    }

    private static String onOff(boolean on) {
        return on ? "On" : "Off";
    }

    private void refresh() {
        Config.save();
        clearAndInit();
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
        int x = width / 2 - 114;
        ButtonIcons.draw(ctx, "prompts", x, 69, 22);
        ButtonIcons.draw(ctx, "haptics", x, 97, 22);
        ButtonIcons.draw(ctx, "low_battery", x, 125, 22);
        if (firstStart) ctx.drawCenteredTextWithShadow(textRenderer,
                "You can change these later in SteamPad X", width / 2, 186, 0xAAAAAA);
    }
}
