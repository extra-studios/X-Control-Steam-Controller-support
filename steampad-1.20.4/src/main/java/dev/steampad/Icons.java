package dev.steampad;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Small pixel icons for the controller and its battery. */
public final class Icons {
    private static final Identifier CONTROLLER = new Identifier("steampad", "textures/gui/controller_icon.png");

    /** 32 x 23 controller, from the drawing. */
    public static void controller(DrawContext ctx, int x, int y) {
        RenderSystem.enableBlend();
        ctx.drawTexture(CONTROLLER, x, y, 32, 23, 0, 0, 128, 93, 128, 93);
    }

    /** 24 x 12 battery: black outline, white inside, four bars. */
    public static void battery(DrawContext ctx, int x, int y) {
        int black = 0xFF000000;
        ctx.fill(x + 1, y, x + 21, y + 12, black);
        ctx.fill(x, y + 1, x + 22, y + 11, black);
        ctx.fill(x + 22, y + 3, x + 24, y + 9, black);
        ctx.fill(x + 2, y + 2, x + 20, y + 10, 0xFFFFFFFF);
        int level = Battery.percent;
        int bars = level <= 0 ? 0 : (level + 24) / 25;
        int color = level <= 20 ? 0xFFE04040 : 0xFFF8CC46;
        for (int i = 0; i < bars; i++) ctx.fill(x + 4 + i * 4, y + 3, x + 7 + i * 4, y + 9, color);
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
        battery(ctx, 4, 30);
        ctx.drawText(mc.textRenderer, text(), 31, 32, 0xFFFFFF, true);
    }
}
