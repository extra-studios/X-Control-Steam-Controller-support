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
        if (button >= 0 && button < NAMES.length) draw(ctx, NAMES[button], x, y, size);
    }

    public static void draw(DrawContext ctx, String name, int x, int y, int size) {
        RenderSystem.enableBlend();
        ctx.drawTexture(new Identifier("steampad", "textures/gui/icon/" + name + ".png"),
                x, y, size, size, 0, 0, 48, 48, 48, 48);
    }
}
