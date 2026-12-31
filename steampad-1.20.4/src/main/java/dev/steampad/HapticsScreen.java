package dev.steampad;

import net.minecraft.client.gui.screen.Screen;

/** Strength and which things buzz. */
public class HapticsScreen extends PadScreen {
    public HapticsScreen(Screen parent) {
        super(parent, "Haptics");
    }

    @Override
    protected void init() {
        int x = width / 2 - 135;
        button("Less", x, 66, 50, () -> change(-25));
        button("More", x + 220, 66, 50, () -> change(25));
        button("Strength: " + Config.hapticStrength + "%", x + 56, 66, 158, () -> {}).active = false;
        Haptics[] all = Haptics.values();
        for (int i = 0; i < all.length; i++) {
            Haptics h = all[i];
            button(h.label + ": " + (h.on ? "On" : "Off"), x + i % 2 * 138, 96 + i / 2 * 24, 132, () -> {
                h.on = !h.on;
                h.play(35000, 150);
                refresh();
            });
        }
        button("All haptics: " + (Config.haptics ? "On" : "Off"), x, 172, 132, () -> {
            Config.haptics = !Config.haptics;
            refresh();
        });
        button("Done", x + 138, 172, 132, this::close);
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
}
