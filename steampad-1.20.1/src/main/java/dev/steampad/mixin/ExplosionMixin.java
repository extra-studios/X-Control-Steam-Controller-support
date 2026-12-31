package dev.steampad.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import dev.steampad.Feedback;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ExplosionMixin {
    @Inject(method = "onExplosion", at = @At("TAIL"))
    private void steampad$boom(ExplosionS2CPacket packet, CallbackInfo ci) {
        Feedback.explosion(packet.getX(), packet.getY(), packet.getZ());
    }
}
