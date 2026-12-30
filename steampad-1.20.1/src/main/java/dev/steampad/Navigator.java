package dev.steampad;

import dev.steampad.mixin.EntryListAccessor;
import dev.steampad.mixin.HandledScreenAccessor;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.screen.slot.Slot;

import java.util.ArrayList;
import java.util.List;

/** Finds the nearest button, list row or slot in a direction. */
final class Navigator {
    static double[] next(Screen screen, double x, double y, int dx, int dy) {
        List<double[]> targets = new ArrayList<>();
        collect(screen.children(), targets, 0, Double.MAX_VALUE);
        if (screen instanceof HandledScreen<?> handled) {
            HandledScreenAccessor a = (HandledScreenAccessor) screen;
            for (Slot slot : handled.getScreenHandler().slots) {
                if (slot.isEnabled()) targets.add(new double[]{a.steampad$getX() + slot.x + 8, a.steampad$getY() + slot.y + 8});
            }
        }
        double[] best = null;
        double bestScore = Double.MAX_VALUE;
        for (double[] t : targets) {
            double along = (t[0] - x) * dx + (t[1] - y) * dy;
            double across = Math.abs((t[0] - x) * dy) + Math.abs((t[1] - y) * dx);
            double score = along + across * 2;
            if (along > 2 && score < bestScore) {
                best = t;
                bestScore = score;
            }
        }
        return best;
    }

    private static void collect(List<? extends Element> elements, List<double[]> out, double top, double bottom) {
        for (Element e : elements) {
            if (e instanceof EntryListWidget<?> list) {
                EntryListAccessor rows = (EntryListAccessor) list;
                double listTop = rows.steampad$getTop(), listBottom = rows.steampad$getBottom();
                for (int i = 0; i < list.children().size(); i++) {
                    Object entry = list.children().get(i);
                    if (entry instanceof ParentElement parent && !parent.children().isEmpty()) {
                        collect(parent.children(), out, listTop, listBottom);
                    } else {
                        double middle = rows.steampad$getRowTop(i) + rows.steampad$getItemHeight() / 2.0;
                        if (middle > listTop && middle < listBottom) {
                            out.add(new double[]{(rows.steampad$getLeft() + rows.steampad$getRight()) / 2.0, middle});
                        }
                    }
                }
            } else if (e instanceof ClickableWidget w) {
                double cy = w.getY() + w.getHeight() / 2.0;
                if (w.visible && w.active && cy > top && cy < bottom) out.add(new double[]{w.getX() + w.getWidth() / 2.0, cy});
            } else if (e instanceof ParentElement parent) {
                collect(parent.children(), out, top, bottom);
            }
        }
    }
}
