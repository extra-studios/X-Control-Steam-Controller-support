package dev.steampad.mixin;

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

    /** Holds back the vanilla fade-out for a moment so our screen has time to show. */
    @Inject(method = "render", at = @At("HEAD"))
    private void steampad$hold(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (reloading || reloadCompleteTime < 0L) return; // only once loaded, and only at startup
        long now = Util.getMeasuringTimeMs();
        if (steampad$doneAt < 0L) steampad$doneAt = reloadCompleteTime;
        reloadCompleteTime = now - steampad$doneAt < 1100L ? now : steampad$doneAt + 1100L;
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void steampad$transition(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (steampad$doneAt < 0L) return;
        long now = Util.getMeasuringTimeMs();
        long since = now - steampad$doneAt;
        float alpha = since < 600L ? since / 600f
                : 1f - MathHelper.clamp((now - reloadCompleteTime) / 1000f - 1f, 0f, 1f);
        LoadingScreen.render(context, MathHelper.clamp(alpha, 0f, 1f));
    }
}
