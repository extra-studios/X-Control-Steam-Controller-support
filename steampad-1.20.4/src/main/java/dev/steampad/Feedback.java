package dev.steampad;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

/** Low battery warning and haptics, checked once per frame. */
final class Feedback {
    private static boolean warned;
    private static ClientPlayerEntity lastPlayer;
    private static float lastHealth;
    private static BlockPos mining;

    static void update(MinecraftClient mc) {
        int level = Battery.percent;
        if (Battery.charging || level > 20) warned = false;
        else if (Config.batteryWarning && !warned && level >= 0 && level <= 15) {
            mc.getToastManager().add(new BatteryToast(level));
            warned = true;
        }

        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null) {
            lastPlayer = null;
            mining = null;
            return;
        }
        boolean on = Config.setupDone && Config.haptics && Pad.connected;
        float health = player.getHealth();
        if (on && player == lastPlayer && health < lastHealth) Battery.rumble(45000, 220);
        lastPlayer = player;
        lastHealth = health;

        // A short tick when a block you are mining breaks.
        if (mc.currentScreen != null || !Pad.held(Action.ATTACK.button)) {
            mining = null;
            return;
        }
        if (mining != null && mc.world.getBlockState(mining).isAir()) {
            if (on) Battery.rumble(18000, 60);
            mining = null;
        }
        if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            mining = hit.getBlockPos().toImmutable();
        }
    }
}
