package dev.steampad;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.toast.ToastManager;

/** "Battery low" popup. */
public class BatteryToast implements Toast {
    private final int percent;

    public BatteryToast(int percent) {
        this.percent = percent;
    }

    @Override
    public Toast.Visibility draw(DrawContext ctx, ToastManager manager, long time) {
        ctx.fill(0, 0, getWidth(), getHeight(), 0xF0202020);
        ButtonIcons.draw(ctx, "low_battery", 5, 4, 24);
        var font = manager.getClient().textRenderer;
        ctx.drawText(font, "Controller battery low", 34, 7, 0xFFFF55, false);
        ctx.drawText(font, percent + "% left", 34, 18, 0xFFFFFF, false);
        return time < 5000 ? Toast.Visibility.SHOW : Toast.Visibility.HIDE;
    }
}
