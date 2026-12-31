package dev.steampad.mixin;

import dev.steampad.Prompts;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenMixin {
    @Inject(method = "renderWithTooltip", at = @At("TAIL"))
    private void steampad$prompts(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Prompts.screen(context, (Screen) (Object) this);
    }
}
