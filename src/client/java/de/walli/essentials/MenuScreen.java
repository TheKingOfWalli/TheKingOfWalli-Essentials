package de.walli.essentials;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MenuScreen extends Screen {
    static final int[] COLORS = {0xFFFFC83D, 0xFF4DD0E1, 0xFF81C784, 0xFFE57373};
    private static final String[] COLOR_NAMES = {"Gold", "Türkis", "Grün", "Rot"};
    private static final String[] NAMES = {"Drop-Schutz", "Items in der Hand", "Gedroppte Items", "Totem-Animation"};
    private static final String[] INFO = {"Items sichern", "Größe und Position", "Größe am Boden", "Größe auf dem Bildschirm"};
    private static final Item[] ICONS = {Items.SHIELD, Items.DIAMOND_SWORD, Items.CHEST, Items.TOTEM_OF_UNDYING};

    public MenuScreen() {
        super(Component.literal("HugoSMP Essentials"));
    }

    @Override
    protected void init() {
        Config c = Config.INSTANCE;
        int w = (width - 64) / 3;
        int y = height - 40;

        addRenderableWidget(Button.builder(Component.literal("Mod: " + (c.enabled ? "AN" : "AUS")), b -> {
            c.enabled = !c.enabled;
            rebuildWidgets();
        }).bounds(24, y, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Farbe: " + COLOR_NAMES[accent()]), b -> {
            c.accent = (accent() + 1) % COLORS.length;
            rebuildWidgets();
        }).bounds(32 + w, y, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(40 + 2 * w, y, w, 20).build());
    }

    static int accent() {
        return Math.floorMod(Config.INSTANCE.accent, COLORS.length);
    }

    static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int fill, int border) {
        g.fill(x, y, x + w, y + h, fill);
        g.fill(x, y, x + w, y + 1, border);
        g.fill(x, y + h - 1, x + w, y + h, border);
        g.fill(x, y, x + 1, y + h, border);
        g.fill(x + w - 1, y, x + w, y + h, border);
    }

    // Kacheln: 2 Spalten, 2 Reihen, füllen den Platz zwischen Titel und unteren Knöpfen.
    private int[] tile(int i) {
        int w = (width - 56) / 2;
        int h = (height - 104) / 2;
        return new int[] {24 + (i % 2) * (w + 8), 50 + (i / 2) * (h + 8), w, h};
    }

    private boolean isOn(int i) {
        Config c = Config.INSTANCE;
        return switch (i) {
            case 0 -> c.dropProtection;
            case 1 -> c.handModule;
            case 2 -> c.droppedModule;
            default -> c.totemModule;
        };
    }

    private void flip(int i) {
        Config c = Config.INSTANCE;
        switch (i) {
            case 0 -> c.dropProtection = !c.dropProtection;
            case 1 -> c.handModule = !c.handModule;
            case 2 -> c.droppedModule = !c.droppedModule;
            default -> c.totemModule = !c.totemModule;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < NAMES.length; i++) {
            int[] t = tile(i);
            if (event.x() >= t[0] && event.x() < t[0] + t[2] && event.y() >= t[1] && event.y() < t[1] + t[3]) {
                if (event.button() == 0) {
                    flip(i);
                } else if (event.button() == 1) {
                    minecraft.gui.setScreen(new SettingsScreen(this, i));
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int color = COLORS[accent()];
        panel(g, 12, 8, width - 24, height - 16, 0xE0101830, color);

        g.pose().pushMatrix();
        g.pose().translate(width / 2.0f, 16.0f);
        g.pose().scale(1.5f, 1.5f);
        g.centeredText(font, title, 0, 0, color);
        g.pose().popMatrix();
        g.centeredText(font, Component.literal("Linksklick: an/aus   Rechtsklick: Einstellungen"),
                width / 2, 35, 0xFFAAAAAA);

        for (int i = 0; i < NAMES.length; i++) {
            int[] t = tile(i);
            boolean hover = mouseX >= t[0] && mouseX < t[0] + t[2] && mouseY >= t[1] && mouseY < t[1] + t[3];
            panel(g, t[0], t[1], t[2], t[3], hover ? 0xFF2A3A66 : 0xFF1B2644, isOn(i) ? color : 0xFF555566);
            int cx = t[0] + t[2] / 2;
            int top = t[1] + Math.max(3, (t[3] - 68) / 2);

            g.pose().pushMatrix();
            g.pose().translate(cx - 16.0f, top);
            g.pose().scale(2.0f, 2.0f);
            g.item(new ItemStack(ICONS[i]), 0, 0);
            g.pose().popMatrix();

            g.centeredText(font, Component.literal(NAMES[i]), cx, top + 35, 0xFFFFFFFF);
            g.centeredText(font, Component.literal(INFO[i]), cx, top + 46, 0xFFAAAAAA);
            g.centeredText(font, Component.literal(isOn(i) ? "AN" : "AUS"), cx, top + 57,
                    isOn(i) ? color : 0xFF888888);
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        Config.INSTANCE.save();
        minecraft.gui.setScreen(null);
    }
}
