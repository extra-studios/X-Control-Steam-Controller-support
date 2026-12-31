package dev.steampad;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

/** Three big cards to switch the extras on or off. Also shown once on first start. */
public class FeedbackScreen extends PadScreen {
    private final boolean firstStart;

    public FeedbackScreen(Screen parent, boolean firstStart) {
        super(parent, firstStart ? "Your adventure, your feel" : "Prompts and haptics");
        this.firstStart = firstStart;
    }

    @Override
    protected void init() {
        int x = width / 2 - 154;
        addDrawableChild(new Card(x, "prompts", "Prompts", "Know what each", "button does",
                () -> Config.contextPrompts, () -> Config.contextPrompts = !Config.contextPrompts));
        addDrawableChild(new Card(x + 106, "haptics", "Haptics", "Feel every hit", "and blast", () -> Config.haptics, () -> {
            Config.haptics = !Config.haptics;
            if (Config.haptics) Battery.rumble(30000, 150);
        }));
        addDrawableChild(new Card(x + 212, "low_battery", "Battery alert", "A heads-up", "at 15%",
                () -> Config.batteryWarning, () -> Config.batteryWarning = !Config.batteryWarning));
        if (firstStart) {
            keycap("Let\u2019s play!", width / 2 - 80, 172, 160, this::close);
        } else {
            keycap("Tune haptics", width / 2 - 154, 172, 150, () -> client.setScreen(new HapticsScreen(this)));
            keycap("Done", width / 2 + 4, 172, 150, this::close);
        }
    }

    @Override
    public void close() {
        Config.setupDone = true;
        Config.save();
        super.close();
    }

    private void keycap(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(new PadButton(text, x, y, w, 20, action));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        if (firstStart) ctx.drawCenteredTextWithShadow(textRenderer,
                "Change these any time in SteamPad X", width / 2, 200, 0xAAAAAA);
    }

    private class Card extends PressableWidget {
        private final String icon, line1, line2;
        private final java.util.function.BooleanSupplier state;
        private final Runnable flip;

        Card(int x, String icon, String name, String line1, String line2,
             java.util.function.BooleanSupplier state, Runnable flip) {
            super(x, 66, 96, 100, Text.literal(name));
            this.icon = icon;
            this.line1 = line1;
            this.line2 = line2;
            this.state = state;
            this.flip = flip;
        }

        @Override
        public void onPress() {
            flip.run();
            Config.save();
        }

        @Override
        protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean on = state.getAsBoolean(), hover = isSelected();
            int y = getY() - (hover ? 2 : 0), mid = getX() + width / 2;
            PadButton.cap(ctx, getX(), y, width, height, hover ? 0xFFFFFF55 : on ? 0xFF7ED957 : 0xFF808080, 0xE81C1C22);
            ButtonIcons.draw(ctx, icon, mid - 16, y + 6, 32);
            ctx.drawCenteredTextWithShadow(textRenderer, getMessage(), mid, y + 41, 0xFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, line1, mid, y + 54, 0xAAAAAA);
            ctx.drawCenteredTextWithShadow(textRenderer, line2, mid, y + 64, 0xAAAAAA);
            PadButton.cap(ctx, getX() + 24, y + 78, 48, 16, 0xFFE8E8E8, on ? 0xFF4E9A35 : 0xFF44444C);
            ctx.drawCenteredTextWithShadow(textRenderer, on ? "On" : "Off", mid, y + 81, 0xFFFFFF);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            appendDefaultNarrations(builder);
        }
    }
}
