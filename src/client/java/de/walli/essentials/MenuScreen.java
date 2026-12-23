package de.walli.essentials;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MenuScreen extends UiScreen {
    private static final String[] NAMES = {"Drop-Schutz", "Items in der Hand", "Gedroppte Items", "Totem-Animation"};
    private static final Item[] ICONS = {Items.SHIELD, Items.DIAMOND_SWORD, Items.CHEST, Items.TOTEM_OF_UNDYING};

    public MenuScreen() {
        super(Component.literal("HugoSMP Essentials"));
    }

    @Override
    protected void draw() {
        Config c = Config.INSTANCE;
        header("HugoSMP Essentials");
        center("Linksklick: an/aus   Rechtsklick: Einstellungen", w / 2, 32, muted());

        boolean[] on = {c.dropProtection, c.handModule, c.droppedModule, c.totemModule};
        int tw = (w - 48) / 2;
        int th = (h - 96) / 2;
        for (int i = 0; i < 4; i++) {
            int index = i;
            int x = 20 + (i % 2) * (tw + 8);
            int y = 44 + (i / 2) * (th + 8);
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

        int y = h - 36;
        button(20, y, 74, "Mod: " + (c.enabled ? "AN" : "AUS"), () -> c.enabled = !c.enabled);
        button(100, y, 68, "Design", () -> minecraft.gui.setScreen(new DesignScreen(this)));
        button(174, y, 90, "Sell-Macro", () -> minecraft.gui.setScreen(new SellScreen(this)));
        confirmButton(270, y, 116, "Alles zurücksetzen", "all", c::resetAll);
        button(392, y, w - 412, "Fertig", this::onClose);
    }

    private void click(int i, int button) {
        Config c = Config.INSTANCE;
        if (button == 1) {
            minecraft.gui.setScreen(new SettingsScreen(this, i));
        } else if (button == 0) {
            if (i == 0) c.dropProtection = !c.dropProtection;
            if (i == 1) c.handModule = !c.handModule;
            if (i == 2) c.droppedModule = !c.droppedModule;
            if (i == 3) c.totemModule = !c.totemModule;
        }
    }

    @Override
    public void onClose() {
        Config.INSTANCE.save();
        minecraft.gui.setScreen(null);
    }
}
