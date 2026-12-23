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
    private static final int[] ACCENTS = {0, 0xFFFFC83D, 0xFF4DD0E1, 0xFF81C784, 0xFFE57373, 0xFFB57BFF};
    static final String[] ACCENT_NAMES = {"Design", "Gold", "Türkis", "Grün", "Rot", "Lila"};

    private record Spot(int x, int y, int w, int h, Consumer<Integer> click, Consumer<Float> drag) {}

    private final List<Spot> spots = new ArrayList<>();
    private Spot dragging;
    private String armed, wasArmed;
    protected Theme theme = Theme.current();
    private float scale = 1.0f;
    protected GuiGraphicsExtractor g;
    protected int mx, my, w, h;
    protected boolean showLocks;

    protected UiScreen(Component title) {
        super(title);
    }

    static int accentChoice() {
        return Math.floorMod(Config.INSTANCE.accentChoice, ACCENTS.length);
    }

    static int accent() {
        return accentChoice() == 0 ? Theme.current().accent() : ACCENTS[accentChoice()];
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
        theme = Theme.current();
        spots.clear();
        g.pose().pushMatrix();
        g.pose().scale(scale, scale);
        backdrop();
        draw();
        g.pose().popMatrix();
    }

    private void backdrop() {
        Config c = Config.INSTANCE;
        gradient(8, 8, w - 16, h - 16, faded(theme.top()), faded(theme.bottom()));
        outline(8, 8, w - 16, h - 16, theme.line());
        if (c.effects) particles();
        if (Theme.index() == Theme.XMAS) {
            snowDrift();
            if (c.xmasLights) lights();
        }
    }

    protected static int faded(int color) {
        int alpha = Math.min(255, (int) ((color >>> 24) * Config.INSTANCE.opacity));
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    protected static int mix(int a, int b, float f) {
        int result = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int from = (a >>> shift) & 0xFF;
            int to = (b >>> shift) & 0xFF;
            result |= ((int) (from + (to - from) * f)) << shift;
        }
        return result;
    }

    protected void gradient(int x, int y, int bw, int bh, int top, int bottom) {
        for (int k = 0; k < 32; k++) {
            g.fill(x, y + bh * k / 32, x + bw, y + bh * (k + 1) / 32, mix(top, bottom, k / 31.0f));
        }
    }

    private void particles() {
        Theme.Effect effect = theme.effect();
        if (effect == Theme.Effect.NONE) return;
        Config c = Config.INSTANCE;
        double time = (System.currentTimeMillis() % 1_000_000L) / 1000.0 * c.effectSpeed;
        int areaW = w - 24, areaH = h - 24;
        int count = (int) (60 * c.effectAmount);
        for (int i = 0; i < count; i++) {
            int seed = i * 7919 + 13;
            int baseY = Math.floorMod(seed * 17, areaH);
            int x = 10 + Math.floorMod(seed * 31 + (int) (Math.sin(time + i) * 5), areaW);
            int moved = (int) ((baseY + time * (8 + (i % 7) * 4)) % areaH);
            int down = 10 + moved;
            int up = 10 + areaH - 1 - moved;
            int size = i % 3 == 0 ? 2 : 1;
            switch (effect) {
                case SNOW -> g.fill(x, down, x + size, down + size, 0xD0FFFFFF);
                case EMBERS -> g.fill(x, up, x + size, up + size, i % 2 == 0 ? 0xE0FF8A20 : 0xE0FFD040);
                case BUBBLES -> {
                    int r = 2 + i % 3;
                    g.fill(x, up, x + r, up + 1, 0x90CFF6FF);
                    g.fill(x, up + r, x + r, up + r + 1, 0x90CFF6FF);
                    g.fill(x - 1, up + 1, x, up + r, 0x90CFF6FF);
                    g.fill(x + r, up + 1, x + r + 1, up + r, 0x90CFF6FF);
                }
                case SPARKLE -> {
                    int alpha = (int) (110 + 110 * Math.sin(time * 2 + i));
                    int color = (alpha << 24) | 0x00FFE9A0;
                    int y = 12 + baseY;
                    g.fill(x, y - size, x + 1, y + size + 1, color);
                    g.fill(x - size, y, x, y + 1, color);
                    g.fill(x + 1, y, x + size + 1, y + 1, color);
                }
                default -> {}
            }
        }
    }

    private void snowDrift() {
        for (int x = 10; x < w - 10; x += 4) {
            int height = Math.max(1, 3 + (int) (2 * Math.sin(x * 0.07) + 2 * Math.sin(x * 0.023 + 1)));
            g.fill(x, h - 9 - height, Math.min(x + 4, w - 10), h - 9, 0xD0FFFFFF);
        }
    }

    private void lights() {
        int[] colors = {0xFFFF4040, 0xFF40E060, 0xFF50A0FF, 0xFFFFE050};
        long step = System.currentTimeMillis() / 600;
        g.fill(12, 10, w - 12, 11, 0xFF1F3D24);
        for (int x = 18, i = 0; x < w - 18; x += 14, i++) {
            boolean bright = (i + step) % 2 == 0;
            int color = colors[i % 4];
            if (bright) g.fill(x - 2, 11, x + 4, 17, (color & 0x00FFFFFF) | 0x40000000);
            g.fill(x, 11, x + 2, 12, 0xFFB0B0B0);
            g.fill(x - 1, 12, x + 3, 16, bright ? color : mix(color, 0xFF202020, 0.55f));
        }
    }

    private void tree(int x, int y) {
        g.fill(x + 5, y, x + 6, y + 2, 0xFFFFE050);
        g.fill(x + 4, y + 2, x + 7, y + 4, 0xFF35B865);
        g.fill(x + 3, y + 4, x + 8, y + 6, 0xFF35B865);
        g.fill(x + 2, y + 6, x + 9, y + 8, 0xFF2A9A52);
        g.fill(x + 1, y + 8, x + 10, y + 10, 0xFF1E7A40);
        g.fill(x + 4, y + 10, x + 7, y + 13, 0xFF7A4A22);
        g.fill(x + 4, y + 4, x + 5, y + 5, 0xFFFF4040);
        g.fill(x + 7, y + 7, x + 8, y + 8, 0xFF50A0FF);
    }

    private void gift(int x, int y) {
        g.fill(x, y + 3, x + 11, y + 11, 0xFFD32F2F);
        g.fill(x + 5, y + 3, x + 6, y + 11, 0xFFFFD65A);
        g.fill(x, y + 6, x + 11, y + 7, 0xFFFFD65A);
        g.fill(x + 2, y + 1, x + 5, y + 3, 0xFFFFD65A);
        g.fill(x + 6, y + 1, x + 9, y + 3, 0xFFFFD65A);
    }

    private void crown(int x, int y) {
        g.fill(x, y + 1, x + 1, y + 4, 0xFFFFC83D);
        g.fill(x + 5, y, x + 6, y + 4, 0xFFFFC83D);
        g.fill(x + 10, y + 1, x + 11, y + 4, 0xFFFFC83D);
        g.fill(x, y + 4, x + 11, y + 8, 0xFFFFC83D);
        g.fill(x + 5, y + 5, x + 6, y + 7, 0xFFD32F2F);
    }

    /** Überschrift mit der Deko des Designs. */
    protected void header(String label) {
        center(label, w / 2, 19, accent());
        int half = font.width(label) / 2;
        if (Theme.index() == Theme.XMAS && Config.INSTANCE.xmasDeco) {
            tree(w / 2 - half - 18, 17);
            gift(w / 2 + half + 7, 18);
        } else if (Theme.index() == Theme.ROYAL) {
            crown(w / 2 - half - 17, 19);
            crown(w / 2 + half + 6, 19);
        }
    }

    protected int ink() {
        return theme.text();
    }

    protected int muted() {
        return theme.sub();
    }

    protected int tile(boolean hover) {
        return faded(hover ? theme.hover() : theme.tile());
    }

    protected int soft() {
        return (theme.line() & 0x00FFFFFF) | 0x60000000;
    }

    protected void box(int x, int y, int bw, int bh, int fill, int line) {
        int r = theme.round() ? 2 : 0;
        g.fill(x + r, y, x + bw - r, y + bh, fill);
        if (r > 0) {
            g.fill(x, y + r, x + r, y + bh - r, fill);
            g.fill(x + bw - r, y + r, x + bw, y + bh - r, fill);
        }
        outline(x, y, bw, bh, line);
    }

    protected void outline(int x, int y, int bw, int bh, int line) {
        int r = theme.round() ? 2 : 0;
        int side = Math.max(1, r);
        g.fill(x + r, y, x + bw - r, y + 1, line);
        g.fill(x + r, y + bh - 1, x + bw - r, y + bh, line);
        g.fill(x, y + side, x + 1, y + bh - side, line);
        g.fill(x + bw - 1, y + side, x + bw, y + bh - side, line);
        if (r > 0) {
            g.fill(x + 1, y + 1, x + 2, y + 2, line);
            g.fill(x + bw - 2, y + 1, x + bw - 1, y + 2, line);
            g.fill(x + 1, y + bh - 2, x + 2, y + bh - 1, line);
            g.fill(x + bw - 2, y + bh - 2, x + bw - 1, y + bh - 1, line);
        }
    }

    protected boolean over(int x, int y, int bw, int bh) {
        return mx >= x && mx < x + bw && my >= y && my < y + bh;
    }

    protected void text(String s, int x, int y, int color) {
        g.text(font, s, x, y, color, theme.shadow());
    }

    protected void center(String s, int x, int y, int color) {
        text(s, x - font.width(s) / 2, y, color);
    }

    protected void spot(int x, int y, int bw, int bh, Consumer<Integer> click) {
        spots.add(new Spot(x, y, bw, bh, click, null));
    }

    protected void button(int x, int y, int bw, String label, Runnable action) {
        box(x, y, bw, 16, tile(over(x, y, bw, 16)), soft());
        center(label, x + bw / 2, y + 4, ink());
        spot(x, y, bw, 16, b -> {
            if (b == 0) action.run();
        });
    }

    /** Knopf, der erst beim zweiten Klick auslöst. */
    protected void confirmButton(int x, int y, int bw, String label, String key, Runnable action) {
        button(x, y, bw, key.equals(armed) ? "Sicher?" : label, () -> {
            if (key.equals(wasArmed)) action.run();
            else armed = key;
        });
    }

    protected void toggle(int x, int y, int bw, String label, boolean on, Runnable action) {
        box(x, y, bw, 16, tile(over(x, y, bw, 16)), soft());
        text(label, x + 5, y + 4, ink());
        g.fill(x + bw - 22, y + 4, x + bw - 4, y + 12, on ? accent() : theme.off());
        int knob = on ? x + bw - 12 : x + bw - 22;
        g.fill(knob, y + 3, knob + 8, y + 13, theme.knob());
        spot(x, y, bw, 16, b -> action.run());
    }

    protected void slider(int x, int y, int bw, String label, float value, float min, float max, Consumer<Float> set) {
        float part = Math.max(0.0f, Math.min(1.0f, (value - min) / (max - min)));
        text(label, x, y, muted());
        String number = String.format("%.2f", value);
        text(number, x + bw - font.width(number), y, ink());
        g.fill(x, y + 12, x + bw, y + 14, theme.off());
        g.fill(x, y + 12, x + (int) (part * bw), y + 14, accent());
        int knob = x + (int) (part * (bw - 4));
        g.fill(knob, y + 9, knob + 4, y + 17, theme.knob());
        spots.add(new Spot(x, y + 8, bw, 11, null, f -> set.accept(min + f * (max - min))));
    }

    /** Kürzt Text, damit er nicht in die Nachbarspalte läuft. */
    protected String fit(String s, int width) {
        return font.plainSubstrByWidth(s, width);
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
            box(sx, sy, 17, 17, tile(over(sx, sy, 17, 17)), mark ? accent() : soft());
            if (stack.isEmpty()) continue;
            item(stack, sx, sy);
            g.itemDecorations(font, stack, sx, sy);
            if (showLocks && Protect.locked(stack, i)) Protect.drawLock(g, sx, sy);
            spot(sx, sy, 17, 17, b -> pick.accept(Protect.id(stack)));
        }
    }

    private float fraction(Spot s, double x) {
        return (float) Math.max(0.0, Math.min(1.0, (x / scale - s.x) / s.w));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x() / scale, y = event.y() / scale;
        wasArmed = armed;
        armed = null;
        List<Spot> current = List.copyOf(spots);
        for (int i = current.size() - 1; i >= 0; i--) { // zuletzt Gezeichnetes liegt oben
            Spot s = current.get(i);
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
