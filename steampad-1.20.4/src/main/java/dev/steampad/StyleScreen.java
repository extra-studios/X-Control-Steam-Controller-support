package dev.steampad;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

/** Pick the controller icon from previews. */
public class StyleScreen extends PadScreen {
    public StyleScreen(Screen parent) {
        super(parent, "Controller style");
    }

    @Override
    protected void init() {
        for (int i = 0; i < Icons.STYLES.length; i++) {
            addDrawableChild(new Tile(i, width / 2 - 147 + (i % 3) * 99, 63 + (i / 3) * 62));
        }
        button("Done", width / 2 - 75, height - 24, 150, this::close);
    }

    private class Tile extends PressableWidget {
        private final int style;

        Tile(int style, int x, int y) {
            super(x, y, 96, 58, Text.literal(Icons.STYLES[style]));
            this.style = style;
        }

        @Override
        public void onPress() {
            Config.iconStyle = style;
            Config.save();
        }

        @Override
        protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean chosen = Config.iconStyle == style;
            int border = chosen ? 0xFF7ED957 : isSelected() ? 0xFFFFFFFF : 0xFF606060;
            ctx.fill(getX(), getY(), getX() + width, getY() + height, border);
            ctx.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, 0xFF303840);
            Icons.style(ctx, style, getX() + 24, getY() + 6, 48);
            ctx.drawCenteredTextWithShadow(textRenderer, getMessage(), getX() + width / 2, getY() + 45, 0xFFFFFF);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            appendDefaultNarrations(builder);
        }
    }
}
