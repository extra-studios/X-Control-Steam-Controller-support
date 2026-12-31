package dev.steampad;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.glfw.GLFW.*;

/** Button hints that change with what you are looking at or which screen is open. */
public final class Prompts {
    private record Hint(int button, String text) {}

    private static boolean off() {
        return !Config.setupDone || !Config.contextPrompts || !Pad.connected;
    }

    public static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (off() || mc.currentScreen != null || mc.player == null || mc.world == null
                || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        List<Hint> hints = new ArrayList<>();
        ItemStack held = mc.player.getMainHandStack();
        HitResult target = mc.crosshairTarget;
        String use = null;
        if (target != null && target.getType() == HitResult.Type.ENTITY) {
            add(hints, Action.ATTACK, "Attack");
            use = "Interact";
        } else if (target instanceof BlockHitResult hit && target.getType() == HitResult.Type.BLOCK) {
            add(hints, Action.ATTACK, "Mine");
            BlockState state = mc.world.getBlockState(hit.getBlockPos());
            if (state.createScreenHandlerFactory(mc.world, hit.getBlockPos()) != null) use = "Open";
            else if (held.getItem() instanceof BlockItem) use = "Place";
        }
        if (use == null && held.contains(DataComponentTypes.FOOD)) use = "Eat";
        if (use != null) add(hints, Action.USE, use);
        add(hints, Action.INVENTORY, "Inventory");
        draw(ctx, hints);
    }

    public static void screen(DrawContext ctx, Screen screen) {
        if (off() || !(screen instanceof HandledScreen<?>)) return;
        draw(ctx, List.of(new Hint(GLFW_GAMEPAD_BUTTON_A, "Pick up"), new Hint(GLFW_GAMEPAD_BUTTON_X, "Split"),
                new Hint(GLFW_GAMEPAD_BUTTON_Y, "Quick move"), new Hint(GLFW_GAMEPAD_BUTTON_B, "Back")));
    }

    private static void add(List<Hint> hints, Action action, String text) {
        if (action.button >= 0) hints.add(new Hint(action.button, text));
    }

    /** Stacked in the bottom right corner. */
    private static void draw(DrawContext ctx, List<Hint> hints) {
        var font = MinecraftClient.getInstance().textRenderer;
        int y = ctx.getScaledWindowHeight() - 4 - hints.size() * 14;
        for (Hint h : hints) {
            int x = ctx.getScaledWindowWidth() - 4 - font.getWidth(h.text);
            ctx.drawText(font, h.text, x, y + 3, 0xFFFFFF, true);
            ButtonIcons.button(ctx, h.button, x - 15, y, 13);
            y += 14;
        }
    }
}
