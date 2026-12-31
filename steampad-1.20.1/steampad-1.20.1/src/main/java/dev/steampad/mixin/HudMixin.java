package dev.steampad.mixin;

import dev.steampad.Icons;
import dev.steampad.Overlay;
import dev.steampad.Prompts;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class HudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void steampad$battery(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        Icons.hud(context);
        Overlay.hud(context);
        Prompts.hud(context);
    }
}
