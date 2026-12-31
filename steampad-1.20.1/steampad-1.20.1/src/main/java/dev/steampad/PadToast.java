package dev.steampad;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.toast.ToastManager;

/** Small popup for controller news. */
public class PadToast implements Toast {
    private final String icon, title, line;

    public PadToast(String icon, String title, String line) {
        this.icon = icon;
        this.title = title;
        this.line = line;
    }

    @Override
    public Toast.Visibility draw(DrawContext ctx, ToastManager manager, long time) {
        ctx.fill(0, 0, getWidth(), getHeight(), 0xF0202020);
        ButtonIcons.draw(ctx, icon, 5, 4, 24);
        var font = manager.getClient().textRenderer;
        ctx.drawText(font, title, 34, 7, 0xFFFF55, false);
        ctx.drawText(font, line, 34, 18, 0xFFFFFF, false);
        return time < 5000 ? Toast.Visibility.SHOW : Toast.Visibility.HIDE;
    }
}
