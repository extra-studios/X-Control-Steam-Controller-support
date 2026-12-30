package dev.steampad;

import com.mojang.blaze3d.systems.RenderSystem;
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
        super(4, 4, 100, 20, Text.literal("SteamPad X"));
        this.parent = parent;
    }

    @Override
    public void onPress() {
        MinecraftClient.getInstance().setScreen(new MainScreen(parent));
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderWidget(ctx, mouseX, mouseY, delta);
        RenderSystem.enableBlend();
        ctx.drawTexture(PadScreen.ICON, getX() + 2, getY() + 2, 16, 16, 0, 0, 128, 128, 128, 128);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
