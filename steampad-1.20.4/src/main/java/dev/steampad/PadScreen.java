package dev.steampad;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Shared parts of the SteamPad X screens: logo, title and buttons. */
public abstract class PadScreen extends Screen {
    public static final Identifier ICON = new Identifier("steampad", "icon.png");
    protected final Screen parent;

    protected PadScreen(Screen parent, String title) {
        super(Text.literal(title));
        this.parent = parent;
    }

    protected ButtonWidget button(String text, int x, int y, int w, Runnable action) {
        return addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> action.run()).dimensions(x, y, w, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int textWidth = textRenderer.getWidth(title);
        int x = (width - textWidth - 28) / 2;
        RenderSystem.enableBlend();
        ctx.drawTexture(ICON, x, 4, 24, 24, 0, 0, 128, 128, 128, 128);
        ctx.drawText(textRenderer, title, x + 28, 12, 0xFFFFFF, true);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
