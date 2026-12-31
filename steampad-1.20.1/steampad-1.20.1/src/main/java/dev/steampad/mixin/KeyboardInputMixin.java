package dev.steampad.mixin;

import dev.steampad.Pad;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Analogue movement from the left stick. */
@Mixin(KeyboardInput.class)
public class KeyboardInputMixin extends Input {
    @Inject(method = "tick", at = @At("TAIL"))
    private void steampad$move(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        if (Pad.leftX == 0f && Pad.leftY == 0f) return;
        if (net.minecraft.client.MinecraftClient.getInstance().currentScreen != null) return;
        float factor = slowDown ? slowDownFactor : 1f;
        movementForward = -Pad.leftY * factor;
        movementSideways = -Pad.leftX * factor;
        pressingForward = Pad.leftY < -0.5f;
        pressingBack = Pad.leftY > 0.5f;
        pressingLeft = Pad.leftX < -0.5f;
        pressingRight = Pad.leftX > 0.5f;
    }
}
