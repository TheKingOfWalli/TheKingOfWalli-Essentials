package de.walli.essentials;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MenuScreen extends UiScreen {
    private static final String[] NAMES = {"Drop-Schutz", "Items in der Hand", "Gedroppte Items",
            "Totem-Animation", "Item-Physik", "Sell-Macro", "Wegpunkte",
            "Farbsättigung", "InvSee"};
    private static final Item[] ICONS = {Items.SHIELD, Items.DIAMOND_SWORD, Items.CHEST, Items.TOTEM_OF_UNDYING,
            Items.FEATHER, Items.EMERALD, Items.COMPASS, Items.PAINTING,
            Items.ENDER_EYE};
    private static int scroll; // bleibt beim Zurückkehren erhalten

    public MenuScreen() {
        super(Component.literal("HugoSMP Essentials"));
    }

    @Override
    protected void draw() {
        Config c = Config.INSTANCE;
        header("HugoSMP Essentials");
        center("Linksklick: an/aus   Rechtsklick: Einstellungen   Mausrad: scrollen", w / 2, 32, muted());

        boolean[] on = {c.dropProtection, c.handModule, c.droppedModule, c.totemModule, c.itemPhysics,
                c.sellModule, c.waypointModule, c.saturationModule,
                c.invseeModule};
        int area = h - 86;
        int rows = Math.max(2, area / 84);
        int total = (NAMES.length + 1) / 2;
        scroll = Math.max(0, Math.min(scroll, total - rows));
        int tw = (w - 56) / 2;
        int th = (area - (rows - 1) * 6) / rows;
        for (int i = scroll * 2; i < NAMES.length && i < (scroll + rows) * 2; i++) {
            int index = i;
            int x = 20 + (i % 2) * (tw + 8);
            int y = 44 + (i / 2 - scroll) * (th + 6);
            box(x, y, tw, th, tile(over(x, y, tw, th)), on[i] ? accent() : soft());
            int top = y + Math.max(3, (th - 62) / 2);
            g.pose().pushMatrix();
            g.pose().translate(x + tw / 2 - 16.0f, top);
            g.pose().scale(2.0f, 2.0f);
            item(new ItemStack(ICONS[i]), 0, 0);
            g.pose().popMatrix();
            center(NAMES[i], x + tw / 2, top + 37, ink());
            center(on[i] ? "AN" : "AUS", x + tw / 2, top + 50, on[i] ? accent() : muted());
            spot(x, y, tw, th, button -> click(index, button));
            confirmButton(x + tw - 80, y + 4, 76, "Zurücksetzen", "module" + i, () -> c.resetModule(index));
        }
        if (total > rows) {
            int bar = area * rows / total;
            g.fill(w - 17, 44, w - 14, 44 + area, theme.off());
            g.fill(w - 17, 44 + (area - bar) * scroll / (total - rows), w - 14,
                    44 + (area - bar) * scroll / (total - rows) + bar, accent());
        }

        int y = h - 36;
        button(20, y, 90, "Mod: " + (c.enabled ? "AN" : "AUS"), () -> c.enabled = !c.enabled);
        button(118, y, 90, "Design", () -> minecraft.gui.setScreen(new DesignScreen(this)));
        confirmButton(216, y, 130, "Alles zurücksetzen", "all", c::resetAll);
        button(354, y, w - 374, "Fertig", this::onClose);
    }

    private void click(int i, int button) {
        Config c = Config.INSTANCE;
        if (button == 1) {
            if (i == 5) minecraft.gui.setScreen(new SellScreen(this));
            else if (i == 6) minecraft.gui.setScreen(new WaypointScreen(this));
            else minecraft.gui.setScreen(new SettingsScreen(this, i));
        } else if (button == 0) {
            if (i == 0) c.dropProtection = !c.dropProtection;
            if (i == 1) c.handModule = !c.handModule;
            if (i == 2) c.droppedModule = !c.droppedModule;
            if (i == 3) c.totemModule = !c.totemModule;
            if (i == 4) c.itemPhysics = !c.itemPhysics;
            if (i == 5) c.sellModule = !c.sellModule;
            if (i == 6) c.waypointModule = !c.waypointModule;
            if (i == 7) c.saturationModule = !c.saturationModule;
            if (i == 8) c.invseeModule = !c.invseeModule;
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        return true;
    }

    @Override
    public void onClose() {
        Config.INSTANCE.save();
        minecraft.gui.setScreen(null);
    }
}
