package dev.steampad;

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
        button("Invert look: " + (Config.invertY ? "On" : "Off"), x, 153, 200, () -> {
            Config.invertY = !Config.invertY;
            refresh();
        });
        button("Done", x, 183, 200, this::close);
    }

    private void refresh() {
        Config.save();
        clearAndInit();
    }
}
