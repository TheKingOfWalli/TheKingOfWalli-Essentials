package de.walli.essentials;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/** Einstellungen des Sell-Macros mit der Liste aller Items. */
public class SellScreen extends UiScreen {
    private record Entry(String id, String name, ItemStack stack) {}

    private final Screen parent;
    private final List<Entry> all = new ArrayList<>();
    private String search = "";
    private boolean onlySelected;
    private int scroll;

    public SellScreen(Screen parent) {
        super(Component.literal("Sell-Macro"));
        this.parent = parent;
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            ItemStack stack = new ItemStack(item);
            all.add(new Entry(Protect.id(stack), stack.getHoverName().getString(), stack));
        }
    }

    @Override
    protected void draw() {
        Config c = Config.INSTANCE;
        button(16, 18, 50, "< Zurück", this::onClose);
        header("Sell-Macro");
        confirmButton(w - 96, 18, 80, "Alle abwählen", "none", c.sellItems::clear);

        button(16, 40, 140, SellMacro.running() ? "Macro stoppen" : "Macro starten", () -> {
            c.save();
            minecraft.gui.setScreen(null);
            SellMacro.toggle();
        });
        slider(16, 62, 140, "Klick-Pause (Ticks)", c.sellDelay, 1, 10, v -> c.sellDelay = Math.round(v));
        slider(16, 86, 140, "Start ab Stacks", c.sellMinStacks, 1, 36, v -> c.sellMinStacks = Math.round(v));
        toggle(16, 110, 140, "Nur ausgewählte", onlySelected, () -> {
            onlySelected = !onlySelected;
            scroll = 0;
        });
        toggle(16, 127, 140, "Erst wenn voll", c.sellOnlyFull, () -> c.sellOnlyFull = !c.sellOnlyFull);
        text("Ausgewählt: " + c.sellItems.size(), 16, 148, ink());
        text("Klick: an-/abwählen", 16, 161, muted());
        text("Tippen: suchen", 16, 172, muted());
        text("Mausrad: scrollen", 16, 183, muted());
        text("Geschützte Items", 16, 197, muted());
        text("werden nie verkauft.", 16, 208, muted());
        text("Start/Stopp: Taste K", 16, 222, muted());
        text("Menü offen: Esc", 16, 233, muted());

        int left = 164;
        box(left, 38, w - left - 16, 16, tile(false), soft());
        text(search.isEmpty() ? "Suche: einfach tippen" : "Suche: " + search + "_", left + 5, 42,
                search.isEmpty() ? muted() : ink());

        String query = search.toLowerCase(Locale.ROOT);
        List<Entry> shown = new ArrayList<>();
        for (Entry e : all) {
            if (onlySelected && !c.sellItems.contains(e.id())) continue;
            if (e.name().toLowerCase(Locale.ROOT).contains(query) || e.id().contains(query)) shown.add(e);
        }

        int cols = Math.max(1, (w - left - 16) / 18);
        int rows = Math.max(1, (h - 58 - 30) / 18);
        int maxScroll = Math.max(0, (shown.size() + cols - 1) / cols - rows);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        String hovered = null;
        for (int n = 0; n < rows * cols && scroll * cols + n < shown.size(); n++) {
            Entry e = shown.get(scroll * cols + n);
            int x = left + (n % cols) * 18;
            int y = 58 + (n / cols) * 18;
            boolean marked = c.sellItems.contains(e.id());
            box(x, y, 17, 17, marked ? (accent() & 0x00FFFFFF) | 0x70000000 : tile(over(x, y, 17, 17)),
                    marked ? accent() : soft());
            item(e.stack(), x, y);
            spot(x, y, 17, 17, b -> {
                if (!c.sellItems.remove(e.id())) c.sellItems.add(e.id());
            });
            if (over(x, y, 17, 17)) hovered = e.name();
        }
        if (hovered != null) text(hovered, left, h - 24, ink());
        else if (shown.isEmpty()) text("Nichts gefunden", left, 62, muted());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
        } else if (key == GLFW.GLFW_KEY_SPACE) {
            search += " ";
        } else {
            String name = GLFW.glfwGetKeyName(key, event.scancode());
            if (name == null || name.length() != 1) return super.keyPressed(event);
            search += name;
        }
        scroll = 0;
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical) * 2;
        return true;
    }

    @Override
    public void onClose() {
        Config.INSTANCE.save();
        minecraft.gui.setScreen(parent);
    }
}
