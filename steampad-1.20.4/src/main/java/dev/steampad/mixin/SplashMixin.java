package dev.steampad.mixin;

import dev.steampad.Config;
import dev.steampad.LoadingScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Normal loading screen with a thin bar, then a fade through the SteamPad X screen at startup. */
@Mixin(SplashOverlay.class)
public class SplashMixin {
    @Shadow @Final private boolean reloading;
    @Shadow private float progress;
    @Shadow private long reloadCompleteTime;
    @Unique private long steampad$doneAt = -1L;

    @Inject(method = "renderProgressBar", at = @At("HEAD"), cancellable = true)
    private void steampad$bar(DrawContext context, int minX, int minY, int maxX, int maxY, float opacity, CallbackInfo ci) {
        LoadingScreen.bar(context, minX, maxX, (minY + maxY) / 2, MathHelper.clamp(progress, 0f, 1f), opacity);
        ci.cancel();
    }

    // Milliseconds after loading finishes.
    @Unique private static final long BLACK = 500L, SHOWN = 1100L, FADE_OUT = 2600L, TITLE = 4100L, END = 5300L;

    /** Keeps the vanilla screen from fading until ours is ready to reveal the title screen. */
    @Inject(method = "render", at = @At("HEAD"))
    private void steampad$hold(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (reloading || reloadCompleteTime < 0L || !Config.startupScreen) return; // only once loaded, at startup
        long now = Util.getMeasuringTimeMs();
        if (steampad$doneAt < 0L) steampad$doneAt = reloadCompleteTime;
        long since = now - steampad$doneAt;
        // 0 keeps the red screen; 1990 draws the title screen underneath; 2000 closes the overlay.
        long pretend = since < TITLE ? 0L : since < END ? 1990L : 2000L;
        reloadCompleteTime = now - pretend;
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void steampad$transition(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (steampad$doneAt < 0L) return;
        long since = Util.getMeasuringTimeMs() - steampad$doneAt;
        float black = since < TITLE ? steampad$ramp(since, 0L, BLACK) : 1f - steampad$ramp(since, TITLE, END);
        float logos = since < FADE_OUT ? steampad$ramp(since, BLACK, SHOWN) : 1f - steampad$ramp(since, FADE_OUT, TITLE);
        LoadingScreen.render(context, black, logos);
    }

    @Unique
    private static float steampad$ramp(long time, long from, long to) {
        return MathHelper.clamp((time - from) / (float) (to - from), 0f, 1f);
    }
}
