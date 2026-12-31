package dev.steampad;

import net.minecraft.client.gui.screen.Screen;

/** Chooses which action goes on one controller button. */
public class PickScreen extends PadScreen {
    private final int target;

    public PickScreen(Screen parent, int target) {
        super(parent, "Choose action");
        this.target = target;
    }

    @Override
    protected void init() {
        Action[] actions = Action.values();
        for (int i = 0; i < actions.length; i++) {
            Action a = actions[i];
            button(a.label, width / 2 - 155 + (i % 2) * 160, 63 + (i / 2) * 18 - 30, 150, () -> {
                a.bind(target);
                Config.save();
                close();
            });
        }
        button("Cancel", width / 2 - 75, height - 24, 150, this::close);
    }

    @Override
    protected void drawHeader(net.minecraft.client.gui.DrawContext ctx) {
        drawLogo(ctx, width / 2 - 21, 1, 42);
    }
}
