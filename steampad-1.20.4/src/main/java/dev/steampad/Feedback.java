package dev.steampad;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.util.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

/** Low battery warning and haptics, checked once per frame. */
public final class Feedback {
    private static boolean hadPad, warned, wasGrounded, bitten, flashed;
    private static ClientPlayerEntity lastPlayer;
    private static float lastHealth;
    private static int lastLevel;
    private static double fallSpeed;
    private static BlockPos mining;
    private static long nextPulse;
    private static UseAction using;
    private static int useTime;

    /** Called when the server reports an explosion. Stronger the closer it is. */
    public static void explosion(double x, double y, double z) {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) return;
        double near = 1 - Math.sqrt(player.squaredDistanceTo(x, y, z)) / 24;
        if (near > 0) Haptics.BLAST.play((int) (20000 + 45000 * near), 350);
    }

    static void update(MinecraftClient mc) {
        if (hadPad != Pad.connected) {
            if (!Pad.connected) {
                mc.getToastManager().add(new PadToast("haptics", "Controller disconnected", "Reconnect to play"));
            }
            hadPad = Pad.connected;
        }

        int level = Battery.percent;
        if (Battery.charging || level > 20) warned = false;
        else if (Config.batteryWarning && !warned && level >= 0 && level <= 15) {
            mc.getToastManager().add(new PadToast("low_battery", "Controller battery low", Battery.xbox ? "Charge or swap batteries" : level + "% left"));
            warned = true;
        }

        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null) {
            lastPlayer = null;
            mining = null;
            using = null;
            return;
        }
        if (player != lastPlayer) {
            lastPlayer = player;
            lastHealth = player.getHealth();
            lastLevel = player.experienceLevel;
            wasGrounded = true;
        }
        float health = player.getHealth();
        if (health < lastHealth) {
            if (health <= 0) Haptics.HURT.play(65535, 600);
            else Haptics.HURT.play((int) Math.min(65000, 30000 + (lastHealth - health) * 4000), 220);
        }
        lastHealth = health;
        if (player.experienceLevel > lastLevel) Haptics.ACTIONS.play(22000, 200);
        lastLevel = player.experienceLevel;

        // Thud on a hard landing, even one that does no damage.
        boolean grounded = player.isOnGround();
        if (grounded && !wasGrounded && fallSpeed < -0.6) Haptics.HURT.play(26000, 100);
        wasGrounded = grounded;
        fallSpeed = player.getVelocity().y;

        boolean flash = mc.world.getLightningTicksLeft() > 0;
        if (flash && !flashed) Haptics.BLAST.play(40000, 300);
        flashed = flash;

        FishingBobberEntity hook = player.fishHook;
        boolean bite = hook != null && hook.age > 40 && hook.isTouchingWater() && hook.getVelocity().y < -0.2;
        if (bite && !bitten) Haptics.ACTIONS.play(48000, 250);
        bitten = bite;

        using(player);
        if (mc.currentScreen == null) controls(mc, player);
        else mining = null;
    }

    /** Bows, crossbows, tridents, food, drink and shields. */
    private static void using(ClientPlayerEntity player) {
        long now = System.currentTimeMillis();
        if (player.isUsingItem()) {
            using = player.getActiveItem().getUseAction();
            useTime = player.getItemUseTime();
            if (now < nextPulse) return;
            nextPulse = now + 200;
            if (using == UseAction.BOW || using == UseAction.CROSSBOW || using == UseAction.SPEAR) {
                Haptics.BOW.play(6000 + Math.min(20, useTime) * 800, 60); // builds as you draw
            } else if (using == UseAction.EAT || using == UseAction.DRINK) {
                Haptics.ACTIONS.play(12000, 70);
            }
        } else if (using != null) {
            if ((using == UseAction.BOW || using == UseAction.SPEAR) && useTime > 5) Haptics.BOW.play(38000, 130);
            using = null;
        }
    }

    private static void controls(MinecraftClient mc, ClientPlayerEntity player) {
        HitResult target = mc.crosshairTarget;
        boolean onBlock = target != null && target.getType() == HitResult.Type.BLOCK;
        if (Pad.pressed(Action.ATTACK.button) && target != null && target.getType() == HitResult.Type.ENTITY) {
            Haptics.COMBAT.play(30000, 90);
        }
        if (Pad.pressed(Action.USE.button) && onBlock && player.getMainHandStack().getItem() instanceof BlockItem) {
            Haptics.MINING.play(16000, 60);
        }
        if (!Pad.held(Action.ATTACK.button)) {
            mining = null;
            return;
        }
        if (mining != null && mc.world.getBlockState(mining).isAir()) {
            Haptics.MINING.play(28000, 80);
            mining = null;
        }
        if (onBlock && target instanceof BlockHitResult hit) {
            mining = hit.getBlockPos().toImmutable();
            long now = System.currentTimeMillis();
            if (now >= nextPulse) {
                nextPulse = now + 250;
                Haptics.MINING.play(8000, 40); // light tapping while you dig
            }
        }
    }
}
