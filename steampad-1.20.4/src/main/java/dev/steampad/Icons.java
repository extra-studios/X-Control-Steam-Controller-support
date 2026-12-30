package dev.steampad;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Small pixel icons for the controller and its battery. */
public final class Icons {
    /** 22 x 14 controller. */
    public static void controller(DrawContext ctx, int x, int y) {
        int white = 0xFFFFFFFF, dark = 0xFF303030;
        ctx.fill(x + 2, y, x + 20, y + 10, white);
        ctx.fill(x, y + 3, x + 6, y + 14, white);
        ctx.fill(x + 16, y + 3, x + 22, y + 14, white);
        ctx.fill(x + 3, y + 3, x + 7, y + 4, dark);   // d-pad
        ctx.fill(x + 4, y + 2, x + 6, y + 5, dark);
        ctx.fill(x + 16, y + 2, x + 18, y + 4, dark); // buttons
        ctx.fill(x + 5, y + 6, x + 10, y + 10, dark); // trackpads
        ctx.fill(x + 12, y + 6, x + 17, y + 10, dark);
    }

    /** 22 x 7 battery bar. */
    public static void battery(DrawContext ctx, int x, int y) {
        int level = Battery.percent;
        ctx.fill(x, y, x + 20, y + 7, 0xFFFFFFFF);
        ctx.fill(x + 20, y + 2, x + 22, y + 5, 0xFFFFFFFF);
        ctx.fill(x + 1, y + 1, x + 19, y + 6, 0xFF202020);
        if (level >= 0) {
            int color = level <= 20 ? 0xFFE04040 : level <= 50 ? 0xFFE0C040 : 0xFF60D050;
            ctx.fill(x + 1, y + 1, x + 1 + 18 * level / 100, y + 6, color);
        }
    }

    public static String text() {
        if (Battery.percent < 0) return "--%";
        return Battery.percent + "%" + (Battery.charging ? " +" : "");
    }

    /** In-game corner display: controller, bar, percentage. */
    public static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.batteryHud || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        controller(ctx, 4, 4);
        battery(ctx, 4, 20);
        ctx.drawText(mc.textRenderer, text(), 4, 30, 0xFFFFFF, true);
    }
}
