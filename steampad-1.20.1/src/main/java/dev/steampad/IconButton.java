package dev.steampad;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

/** Logo button that opens the SteamPad X menu. */
public class IconButton extends PressableWidget {
    private final Screen parent;

    public IconButton(Screen parent) {
        super(4, 4, 80, 51, Text.literal("SteamPad X"));
        this.parent = parent;
    }

    @Override
    public void onPress() {
        MinecraftClient.getInstance().setScreen(new MainScreen(parent));
    }

    @Override
    protected void renderButton(DrawContext ctx, int mouseX, int mouseY, float delta) {
        PadScreen.drawLogo(ctx, getX(), getY(), getWidth());
        // No button box: just an underline to show it is selected.
        if (isSelected()) ctx.fill(getX() + 4, getY() + getHeight(), getX() + getWidth() - 4, getY() + getHeight() + 1, 0xFFFFFFFF);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
