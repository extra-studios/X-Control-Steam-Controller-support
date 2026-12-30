package dev.steampad;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Shared parts of the SteamPad X screens: logo, title and buttons. */
public abstract class PadScreen extends Screen {
    private static final Identifier LOGO = new Identifier("steampad", "textures/gui/logo.png");
    private static final int LOGO_H = 166;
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
        renderBackground(ctx);
        super.render(ctx, mouseX, mouseY, delta);
        drawHeader(ctx);
    }

    /** Big logo with a small word underneath. */
    protected void drawHeader(DrawContext ctx) {
        drawLogo(ctx, width / 2 - 39, 1, 78);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, 55, 0);
        ctx.getMatrices().scale(0.75f, 0.75f, 1);
        ctx.drawCenteredTextWithShadow(textRenderer, title, 0, 0, 0xFFFFFF);
        ctx.getMatrices().pop();
    }

    static void drawLogo(DrawContext ctx, int x, int y, int w) {
        RenderSystem.enableBlend();
        ctx.drawTexture(LOGO, x, y, w, w * LOGO_H / 256, 0, 0, 256, LOGO_H, 256, LOGO_H);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
