package dev.steampad;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;

/** Called once per frame. */
public final class Controller {
    private static long last = System.nanoTime();
    private static Screen lastScreen;

    public static void frame(MinecraftClient mc) {
        long time = System.nanoTime();
        float seconds = Math.min(0.1f, (time - last) / 1_000_000_000f);
        last = time;

        Battery.start();
        Pad.poll();
        if (!Config.setupDone && mc.getOverlay() == null && mc.currentScreen instanceof TitleScreen title) {
            mc.setScreen(new FeedbackScreen(title, true));
        }
        Feedback.update(mc);
        if (mc.currentScreen != lastScreen) {
            Pad.blockHeld();
            GameControls.release(mc);
            lastScreen = mc.currentScreen;
        }
        if (!mc.isWindowFocused() || mc.getOverlay() != null) return;

        if (mc.currentScreen instanceof Capturing screen && screen.capture()) return;

        if (mc.currentScreen != null) MenuControls.update(mc, mc.currentScreen, seconds);
        else if (mc.player != null) GameControls.update(mc, seconds);
    }
}
