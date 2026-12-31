package dev.steampad;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

/** Keycap button in the mod's style: dark face, white outline, thick bottom edge. Green when selected. */
public class PadButton extends PressableWidget {
    private final Runnable action;

    public PadButton(String text, int x, int y, int w, int h, Runnable action) {
        super(x, y, w, h, Text.literal(text));
        this.action = action;
    }

    @Override
    public void onPress() {
        action.run();
    }

    /** A rectangle with its corners clipped, outlined, with a thicker bottom lip. */
    static void cap(DrawContext ctx, int x, int y, int w, int h, int edge, int face) {
        ctx.fill(x + 2, y, x + w - 2, y + h, edge);
        ctx.fill(x, y + 2, x + w, y + h - 2, edge);
        ctx.fill(x + 1, y + 1, x + w - 1, y + h - 1, edge);
        ctx.fill(x + 2, y + 1, x + w - 2, y + h - 3, face);
        ctx.fill(x + 1, y + 2, x + w - 1, y + h - 4, face);
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        boolean on = isSelected();
        cap(ctx, getX(), getY(), width, height, on ? 0xFF7ED957 : 0xFFE8E8E8, on ? 0xF0263326 : 0xE01C1C22);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(),
                getX() + width / 2, getY() + (height - 10) / 2, on ? 0x7ED957 : 0xFFFFFF);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
