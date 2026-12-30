package dev.steampad;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.math.MathHelper;

/** Battery display settings. Drag the preview to move it. */
public class HudScreen extends PadScreen {
    private static final float[][] CORNERS = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
    private static final String[] NAMES = {"Top left", "Top right", "Bottom right", "Bottom left"};
    private boolean dragging;
    private double grabX, grabY;

    public HudScreen(Screen parent) {
        super(parent, "Battery display");
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        button("Display: " + (Config.batteryHud ? "On" : "Off"), x, 65, 200, () -> {
            Config.batteryHud = !Config.batteryHud;
            refresh();
        });
        button("Smaller", x, 87, 98, () -> resize(-0.25f));
        button("Bigger", x + 102, 87, 98, () -> resize(0.25f));
        int corner = corner();
        button("Position: " + (corner < 0 ? "Custom" : NAMES[corner]), x, 109, 200, () -> {
            float[] next = CORNERS[(corner() + 1) % CORNERS.length];
            Config.hudX = next[0];
            Config.hudY = next[1];
            refresh();
        });
        button("Controller style: " + Icons.STYLES[Config.iconStyle], x, 131, 200,
                () -> client.setScreen(new StyleScreen(this)));
        button("Done", x, 165, 200, this::close);
    }

    private static int corner() {
        for (int i = 0; i < CORNERS.length; i++) {
            if (CORNERS[i][0] == Config.hudX && CORNERS[i][1] == Config.hudY) return i;
        }
        return -1;
    }

    private void resize(float step) {
        Config.hudScale = MathHelper.clamp(Config.hudScale + step, 0.5f, 2.5f);
        refresh();
    }

    private void refresh() {
        Config.save();
        clearAndInit();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (super.mouseClicked(mouseX, mouseY, mouseButton)) return true;
        int x = Icons.left(width), y = Icons.top(height);
        if (mouseButton != 0 || mouseX < x || mouseX >= x + Icons.width()
                || mouseY < y || mouseY >= y + Icons.height()) return false;
        dragging = true;
        grabX = mouseX - x;
        grabY = mouseY - y;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int mouseButton, double dx, double dy) {
        if (!dragging) return super.mouseDragged(mouseX, mouseY, mouseButton, dx, dy);
        Config.hudX = MathHelper.clamp((float) ((mouseX - grabX - 4) / (width - Icons.width() - 8)), 0f, 1f);
        Config.hudY = MathHelper.clamp((float) ((mouseY - grabY - 4) / (height - Icons.height() - 8)), 0f, 1f);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int mouseButton) {
        if (!dragging) return super.mouseReleased(mouseX, mouseY, mouseButton);
        dragging = false;
        refresh();
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag the battery display to move it", width / 2, 192, 0xAAAAAA);
        Icons.display(ctx, Icons.left(width), Icons.top(height));
    }
}
