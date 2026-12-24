package de.walli.essentials;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** Einstellungen des Sell-Macros mit der Liste aller Items. */
public class SellScreen extends UiScreen {
    private final Screen parent;
    private final ItemGrid grid = new ItemGrid();

    public SellScreen(Screen parent) {
        super(Component.literal("Sell-Macro"));
        this.parent = parent;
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
        toggle(16, 110, 140, "Nur ausgewählte", grid.onlyMarked, () -> {
            grid.onlyMarked = !grid.onlyMarked;
            grid.toTop();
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

        grid.draw(this, 164, 38, w - 180, h - 14, c.sellItems::contains, id -> {
            if (!c.sellItems.remove(id)) c.sellItems.add(id);
        });
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return grid.key(event) || super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        grid.scroll(vertical);
        return true;
    }

    @Override
    public void onClose() {
        Config.INSTANCE.save();
        minecraft.gui.setScreen(parent);
    }
}
