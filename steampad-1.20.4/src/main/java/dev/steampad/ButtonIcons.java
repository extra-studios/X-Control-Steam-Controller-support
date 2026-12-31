package dev.steampad;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Keycap-style pictures for each button and feature. */
public final class ButtonIcons {
    // Same order as the button numbers.
    private static final String[] NAMES = {"a", "b", "x", "y", "lb", "rb", "view", "menu", "steam",
            "ls", "rs", "dup", "dright", "ddown", "dleft", "lt", "rt"};

    public static void button(DrawContext ctx, int button, int x, int y, int size) {
        if (button < 0 || button >= NAMES.length) return;
        String name = NAMES[button];
        if (Pad.sony) {
            name = switch (name) {
                case "a" -> "cross";
                case "b" -> "circle";
                case "x" -> "square";
                case "y" -> "triangle";
                case "lb" -> "l1";
                case "rb" -> "r1";
                case "lt" -> "l2";
                case "rt" -> "r2";
                default -> name;
            };
        }
        draw(ctx, name, x, y, size);
    }

    public static void draw(DrawContext ctx, String name, int x, int y, int size) {
        RenderSystem.enableBlend();
        ctx.drawTexture(new Identifier("steampad", "textures/gui/icon/" + name + ".png"),
                x, y, size, size, 0, 0, 48, 48, 48, 48);
    }
}
