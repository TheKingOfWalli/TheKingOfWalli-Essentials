package de.walli.essentials;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/** Durchsuchbares Raster mit allen Items des Spiels. */
final class ItemGrid {
    private record Entry(String id, String name, ItemStack stack) {}

    private List<Entry> all;
    private String search = "";
    private int scroll;
    boolean onlyMarked;

    private List<Entry> entries() {
        if (all == null) {
            all = new ArrayList<>();
            for (Item item : BuiltInRegistries.ITEM) {
                if (item == Items.AIR) continue;
                ItemStack stack = new ItemStack(item);
                all.add(new Entry(Protect.id(stack), stack.getHoverName().getString(), stack));
            }
        }
        return all;
    }

    void draw(UiScreen ui, int x, int y, int width, int bottom, Predicate<String> marked, Consumer<String> pick) {
        ui.box(x, y, width, 16, ui.tile(false), ui.soft());
        ui.text(ui.fit(search.isEmpty() ? "Suche: tippen" : "Suche: " + search + "_", width - 10), x + 5, y + 4,
                search.isEmpty() ? ui.muted() : ui.ink());

        String query = search.toLowerCase(Locale.ROOT);
        List<Entry> shown = new ArrayList<>();
        for (Entry e : entries()) {
            if (onlyMarked && !marked.test(e.id())) continue;
            if (e.name().toLowerCase(Locale.ROOT).contains(query) || e.id().contains(query)) shown.add(e);
        }

        int cols = Math.max(1, width / 18);
        int top = y + 20;
        int rows = Math.max(1, (bottom - 12 - top) / 18);
        int maxScroll = Math.max(0, (shown.size() + cols - 1) / cols - rows);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        String hovered = null;
        for (int n = 0; n < rows * cols && scroll * cols + n < shown.size(); n++) {
            Entry e = shown.get(scroll * cols + n);
            int cx = x + (n % cols) * 18;
            int cy = top + (n / cols) * 18;
            boolean on = marked.test(e.id());
            boolean hover = ui.over(cx, cy, 17, 17);
            ui.box(cx, cy, 17, 17, on ? (UiScreen.accent() & 0x00FFFFFF) | 0x70000000 : ui.tile(hover),
                    on ? UiScreen.accent() : ui.soft());
            ui.item(e.stack(), cx, cy);
            ui.spot(cx, cy, 17, 17, b -> pick.accept(e.id()));
            if (hover) hovered = e.name();
        }
        if (hovered != null) ui.text(ui.fit(hovered, width), x, bottom - 9, ui.ink());
        else if (shown.isEmpty()) ui.text("Nichts gefunden", x, top + 4, ui.muted());
    }

    /** Tippen für die Suche. Gibt false zurück, wenn die Taste nichts mit der Suche zu tun hat. */
    boolean key(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
        } else if (key == GLFW.GLFW_KEY_SPACE) {
            search += " ";
        } else {
            String name = GLFW.glfwGetKeyName(key, event.scancode());
            if (name == null || name.length() != 1) return false;
            search += name;
        }
        scroll = 0;
        return true;
    }

    void scroll(double vertical) {
        scroll -= (int) Math.signum(vertical) * 2;
    }

    void toTop() {
        scroll = 0;
    }
}
