package dev.steampad;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** The SteamPad X menu. */
public class MainScreen extends PadScreen {
    public MainScreen(Screen parent) {
        super(parent, "Settings");
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        button("Controller guide", x, 65, 200, () -> client.setScreen(new GuideScreen(this)));
        button("Rebind buttons", x, 87, 200, () -> client.setScreen(new BindScreen(this)));
        button("Look speed: " + (int) Config.lookSpeed, x, 109, 200, () -> {
            Config.lookSpeed = Config.lookSpeed >= 400 ? 100 : Config.lookSpeed + 30;
            refresh();
        });
        button("Cursor speed: " + (int) Config.cursorSpeed, x, 131, 200, () -> {
            Config.cursorSpeed = Config.cursorSpeed >= 1000 ? 300 : Config.cursorSpeed + 100;
            refresh();
        });
        button("Invert look: " + (Config.invertY ? "On" : "Off"), x, 153, 98, () -> {
            Config.invertY = !Config.invertY;
            refresh();
        });
        button("Battery: " + (Config.batteryHud ? "On" : "Off"), x + 102, 153, 98, () -> {
            Config.batteryHud = !Config.batteryHud;
            refresh();
        });
        button("Input overlay", x, 175, 200, () -> client.setScreen(new OverlayScreen(this)));
        button("Done", x, 197, 200, this::close);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        // Top right: controller, then its battery.
        Icons.controller(ctx, width - 80, 6);
        Icons.battery(ctx, width - 52, 10);
        ctx.drawText(textRenderer, Icons.text(), width - 52, 22, 0xFFFFFF, true);
    }

    private void refresh() {
        Config.save();
        clearAndInit();
    }
}
