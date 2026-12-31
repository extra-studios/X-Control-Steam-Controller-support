package dev.steampad;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Controller styles, the battery, and the in-game battery display. */
public final class Icons {
    public static final String[] STYLES = {"Default", "Paddle", "Joystick", "Retro pad", "Arcade stick", "Rounded pad"};
    private static final String[] FILES = {"controller_icon", "style_paddle", "style_joystick",
            "style_retro", "style_arcade", "style_rounded"};
    /** Size of the whole display at 100%. */
    public static final int WIDTH = 56, HEIGHT = 34;

    public static void style(DrawContext ctx, int style, int x, int y, int w) {
        RenderSystem.enableBlend();
        ctx.drawTexture(new Identifier("steampad", "textures/gui/" + FILES[style] + ".png"),
                x, y, w, w * 93 / 128, 0, 0, 128, 93, 128, 93);
    }

    /** 32 x 23 controller in the chosen style. */
    public static void controller(DrawContext ctx, int x, int y) {
        style(ctx, Config.iconStyle, x, y, 32);
    }

    /** 17 x 9 battery with four charge bars. */
    public static void battery(DrawContext ctx, int x, int y) {
        int white = 0xFFFFFFFF;
        ctx.fill(x, y, x + 15, y + 9, white);
        ctx.fill(x + 15, y + 2, x + 17, y + 7, white);
        ctx.fill(x + 1, y + 1, x + 14, y + 8, 0xFF202020);
        int level = Battery.percent;
        int bars = level <= 0 ? 0 : (level + 24) / 25;
        int color = level <= 20 ? 0xFFE04040 : white;
        for (int i = 0; i < bars; i++) ctx.fill(x + 2 + i * 3, y + 2, x + 4 + i * 3, y + 7, color);
        if (Battery.xbox) ButtonIcons.draw(ctx, "xbox", x - 3, y - 9, 12); // badge on the battery's corner
        if (Battery.playStation) ButtonIcons.draw(ctx, "ps", x - 3, y - 9, 12);
    }

    public static String text() {
        if (Battery.xbox) {
            if (Battery.wired) return "USB";
            int level = Battery.percent;
            return level < 0 ? "--" : level > 60 ? "Full" : level > 15 ? "Med" : level > 5 ? "Low" : "Empty";
        }
        if (Battery.percent < 0) return "--%";
        return Battery.percent + "%" + (Battery.charging ? " +" : "");
    }

    public static int width() {
        return Math.round(WIDTH * Config.hudScale);
    }

    public static int height() {
        return Math.round(HEIGHT * Config.hudScale);
    }

    /** Position is a share of the free space, with a 4 pixel margin. */
    public static int left(int screenWidth) {
        return 4 + Math.round(Config.hudX * (screenWidth - width() - 8));
    }

    public static int top(int screenHeight) {
        return 4 + Math.round(Config.hudY * (screenHeight - height() - 8));
    }

    /** Controller, battery and percentage, moved and scaled together. */
    public static void display(DrawContext ctx, int x, int y) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(Config.hudScale, Config.hudScale, 1);
        controller(ctx, 0, 0);
        battery(ctx, 0, 25);
        ctx.drawText(MinecraftClient.getInstance().textRenderer, text(), 20, 26, 0xFFFFFF, true);
        ctx.getMatrices().pop();
    }

    public static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.batteryHud || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        display(ctx, left(ctx.getScaledWindowWidth()), top(ctx.getScaledWindowHeight()));
    }
}
