package de.walli.essentials;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Flache, durchsichtige Oberfläche. Zeichnet auf einer Fläche von mindestens 480x270. */
public abstract class UiScreen extends Screen {
    static final int[] COLORS = {0xFFFFC83D, 0xFF4DD0E1, 0xFF81C784, 0xFFE57373};
    static final int WHITE = 0xFFFFFFFF;
    static final int GREY = 0xFFB8BCC8;

    private record Spot(int x, int y, int w, int h, Consumer<Integer> click, Consumer<Float> drag) {}

    private final List<Spot> spots = new ArrayList<>();
    private Spot dragging;
    private float scale = 1.0f;
    protected GuiGraphicsExtractor g;
    protected int mx, my, w, h;

    protected UiScreen(Component title) {
        super(title);
    }

    static int accent() {
        return COLORS[Math.floorMod(Config.INSTANCE.accent, COLORS.length)];
    }

    protected abstract void draw();

    // Nur leicht abdunkeln, damit man das Spiel sieht.
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x30000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        scale = Math.min(1.0f, Math.min(width / 480.0f, height / 270.0f));
        w = (int) (width / scale);
        h = (int) (height / scale);
        mx = (int) (mouseX / scale);
        my = (int) (mouseY / scale);
        g = graphics;
        spots.clear();
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
        box(8, 8, w - 16, h - 16, 0x660C1020, 0x50FFFFFF);
        draw();
        g.pose().popMatrix();
    }

    protected void box(int x, int y, int bw, int bh, int fill, int line) {
        g.fill(x, y, x + bw, y + bh, fill);
        g.fill(x, y, x + bw, y + 1, line);
        g.fill(x, y + bh - 1, x + bw, y + bh, line);
        g.fill(x, y + 1, x + 1, y + bh - 1, line);
        g.fill(x + bw - 1, y + 1, x + bw, y + bh - 1, line);
    }

    protected boolean over(int x, int y, int bw, int bh) {
        return mx >= x && mx < x + bw && my >= y && my < y + bh;
    }

    protected void text(String s, int x, int y, int color) {
        g.text(font, s, x, y, color);
    }

    protected void center(String s, int x, int y, int color) {
        g.centeredText(font, Component.literal(s), x, y, color);
    }

    protected void spot(int x, int y, int bw, int bh, Consumer<Integer> click) {
        spots.add(new Spot(x, y, bw, bh, click, null));
    }

    protected void button(int x, int y, int bw, String label, Runnable action) {
        box(x, y, bw, 16, over(x, y, bw, 16) ? 0x40FFFFFF : 0x20FFFFFF, 0x30FFFFFF);
        center(label, x + bw / 2, y + 4, WHITE);
        spot(x, y, bw, 16, b -> action.run());
    }

    protected void toggle(int x, int y, int bw, String label, boolean on, Runnable action) {
        box(x, y, bw, 16, over(x, y, bw, 16) ? 0x30FFFFFF : 0x18FFFFFF, 0x20FFFFFF);
        text(label, x + 5, y + 4, WHITE);
        g.fill(x + bw - 22, y + 4, x + bw - 4, y + 12, on ? accent() : 0x80555566);
        int knob = on ? x + bw - 12 : x + bw - 22;
        g.fill(knob, y + 3, knob + 8, y + 13, WHITE);
        spot(x, y, bw, 16, b -> action.run());
    }

    protected void slider(int x, int y, int bw, String label, float value, float min, float max, Consumer<Float> set) {
        float part = Math.max(0.0f, Math.min(1.0f, (value - min) / (max - min)));
        text(label, x, y, GREY);
        String number = String.format("%.2f", value);
        text(number, x + bw - font.width(number), y, WHITE);
        g.fill(x, y + 12, x + bw, y + 14, 0x60FFFFFF);
        g.fill(x, y + 12, x + (int) (part * bw), y + 14, accent());
        int knob = x + (int) (part * (bw - 4));
        g.fill(knob, y + 9, knob + 4, y + 17, WHITE);
        spots.add(new Spot(x, y + 8, bw, 11, null, f -> set.accept(min + f * (max - min))));
    }

    protected void item(ItemStack stack, int x, int y) {
        g.item(stack, x, y);
    }

    /** Eigenes Inventar als Raster (9 Spalten, 18 px je Feld). */
    protected void inventory(int x, int y, java.util.function.Predicate<String> marked, Consumer<String> pick) {
        if (minecraft.player == null) return;
        for (int i = 0; i <= 40; i++) {
            int col = i < 36 ? i % 9 : (i == 40 ? 5 : 39 - i);
            int row = i < 9 ? 4 : (i < 36 ? i / 9 : 0);
            int sx = x + col * 18;
            int sy = y + row * 18 + (row == 4 ? 4 : 0);
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            boolean mark = !stack.isEmpty() && marked.test(Protect.id(stack));
            box(sx, sy, 17, 17, over(sx, sy, 17, 17) ? 0x40FFFFFF : 0x18FFFFFF, mark ? accent() : 0x20FFFFFF);
            if (stack.isEmpty()) continue;
            item(stack, sx, sy);
            g.itemDecorations(font, stack, sx, sy);
            if (Protect.locked(stack, i)) Protect.drawLock(g, sx, sy);
            spot(sx, sy, 17, 17, b -> pick.accept(Protect.id(stack)));
        }
    }

    private float fraction(Spot s, double x) {
        return (float) Math.max(0.0, Math.min(1.0, (x / scale - s.x) / s.w));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x() / scale, y = event.y() / scale;
        for (Spot s : List.copyOf(spots)) {
            if (x >= s.x && x < s.x + s.w && y >= s.y && y < s.y + s.h) {
                if (s.drag != null) {
                    dragging = s;
                    s.drag.accept(fraction(s, event.x()));
                } else {
                    s.click.accept(event.button());
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != null) {
            dragging.drag.accept(fraction(dragging, event.x()));
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }
}
