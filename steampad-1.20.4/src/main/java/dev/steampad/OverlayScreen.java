package dev.steampad;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Overlay settings: on/off, size, colour wheel, and drag the preview to move it. */
public class OverlayScreen extends PadScreen {
    private static final Identifier WHEEL = new Identifier("steampad", "textures/gui/wheel.png");
    private static final int RADIUS = 45;
    private static final float[][] CORNERS = {{1, 0}, {1, 1}, {0.5f, 1}, {0, 1}, {0, 0}};
    private static final String[] NAMES = {"Top right", "Bottom right", "Bottom middle", "Bottom left", "Top left"};

    private boolean dragging, picking;
    private double grabX, grabY;
    private float brightness;

    public OverlayScreen(Screen parent) {
        super(parent, "Input overlay");
        brightness = Math.max(0.25f, Math.max(Config.overlayColor >> 16 & 255,
                Math.max(Config.overlayColor >> 8 & 255, Config.overlayColor & 255)) / 255f);
    }

    @Override
    protected void init() {
        int x = width / 2 - 140;
        button("Overlay: " + (Config.overlay ? "On" : "Off"), x, 65, 140, () -> {
            Config.overlay = !Config.overlay;
            refresh();
        });
        button("Smaller", x, 87, 68, () -> resize(-20));
        button("Bigger", x + 72, 87, 68, () -> resize(20));
        int corner = corner();
        button("Position: " + (corner < 0 ? "Custom" : NAMES[corner]), x, 109, 140, () -> {
            float[] next = CORNERS[(corner() + 1) % CORNERS.length];
            Config.overlayX = next[0];
            Config.overlayY = next[1];
            refresh();
        });
        button("Brightness: " + Math.round(brightness * 100) + "%", x, 131, 140, () -> {
            float old = brightness;
            brightness = brightness >= 1f ? 0.25f : Math.min(1f, brightness + 0.25f);
            int c = Config.overlayColor;
            float k = brightness / old;
            Config.overlayColor = scale(c >> 16 & 255, k) << 16 | scale(c >> 8 & 255, k) << 8 | scale(c & 255, k);
            refresh();
        });
        button("Done", x, 175, 140, this::close);
    }

    private static int scale(int channel, float k) {
        return Math.min(255, Math.round(channel * k));
    }

    private static int corner() {
        for (int i = 0; i < CORNERS.length; i++) {
            if (CORNERS[i][0] == Config.overlayX && CORNERS[i][1] == Config.overlayY) return i;
        }
        return -1;
    }

    private void resize(int step) {
        Config.overlaySize = MathHelper.clamp(Config.overlaySize + step, 60, 200);
        refresh();
    }

    private void refresh() {
        Config.save();
        clearAndInit();
    }

    private int wheelX() {
        return width / 2 + 70;
    }

    private boolean pick(double mouseX, double mouseY, boolean clamp) {
        double dx = (mouseX - wheelX()) / RADIUS, dy = (mouseY - 115) / RADIUS;
        double d = Math.hypot(dx, dy);
        if (d > 1 && !clamp) return false;
        float hue = (float) (Math.atan2(dy, dx) / (Math.PI * 2));
        Config.overlayColor = MathHelper.hsvToRgb(hue < 0 ? hue + 1 : hue,
                (float) Math.min(1, d), brightness) & 0xFFFFFF;
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (super.mouseClicked(mouseX, mouseY, mouseButton)) return true;
        if (mouseButton != 0) return false;
        int x = Overlay.left(width), y = Overlay.top(height);
        if (mouseX >= x && mouseX < x + Overlay.width() && mouseY >= y && mouseY < y + Overlay.height()) {
            dragging = true;
            grabX = mouseX - x;
            grabY = mouseY - y;
            return true;
        }
        picking = pick(mouseX, mouseY, false);
        return picking;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int mouseButton, double dx, double dy) {
        if (dragging) {
            Config.overlayX = MathHelper.clamp((float) ((mouseX - grabX) / (width - Overlay.width())), 0f, 1f);
            Config.overlayY = MathHelper.clamp((float) ((mouseY - grabY) / (height - Overlay.height())), 0f, 1f);
            return true;
        }
        if (picking) return pick(mouseX, mouseY, true);
        return super.mouseDragged(mouseX, mouseY, mouseButton, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int mouseButton) {
        if (dragging || picking) {
            dragging = picking = false;
            refresh();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, mouseButton);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        RenderSystem.enableBlend();
        ctx.drawTexture(WHEEL, wheelX() - RADIUS, 115 - RADIUS, RADIUS * 2, RADIUS * 2, 0, 0, 180, 180, 180, 180);
        ctx.fill(wheelX() - 20, 165, wheelX() + 20, 175, 0xFF000000 | Config.overlayColor);
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag the controller to move it", width / 2, 200, 0xAAAAAA);
        Overlay.draw(ctx, Overlay.left(width), Overlay.top(height));
    }
}
