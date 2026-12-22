package de.walli.essentials;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class SettingsScreen extends UiScreen {
    private static final String[] TITLES = {"Drop-Schutz", "Items in der Hand", "Gedroppte Items", "Totem-Animation"};
    private final Screen parent;
    private final int module;
    private int scroll;

    public SettingsScreen(Screen parent, int module) {
        super(Component.literal(TITLES[module]));
        this.parent = parent;
        this.module = module;
    }

    @Override
    protected void draw() {
        button(16, 14, 50, "< Zurück", this::onClose);
        center(TITLES[module], w / 2, 18, accent());
        button(w - 96, 14, 80, "Standard", this::reset);
        Config c = Config.INSTANCE;
        if (module == 0) {
            protection(c);
        } else if (module == 1) {
            slider(16, 40, 140, "Größe (alle)", c.handScale, 0.3f, 2.5f, v -> c.handScale = v);
            slider(16, 64, 140, "Höhe", c.handHeight, -0.5f, 0.5f, v -> c.handHeight = v);
            slider(16, 88, 140, "Seite", c.handSide, -0.5f, 0.5f, v -> c.handSide = v);
            slider(16, 112, 140, "Neigung", c.handTilt, -45.0f, 45.0f, v -> c.handTilt = v);
            sizes(c.handSizes);
        } else if (module == 2) {
            slider(16, 40, 140, "Größe (alle)", c.droppedScale, 0.3f, 4.0f, v -> c.droppedScale = v);
            sizes(c.droppedSizes);
        } else {
            slider(w / 2 - 100, 60, 200, "Größe", c.totemScale, 0.2f, 1.5f, v -> c.totemScale = v);
        }
    }

    private void protection(Config c) {
        int x = 16;
        toggle(x, 36, 140, "Drop-Schutz", c.dropProtection, () -> c.dropProtection = !c.dropProtection);
        toggle(x, 53, 140, "Hotbar sperren", c.lockHotbar, () -> c.lockHotbar = !c.lockHotbar);
        toggle(x, 70, 140, "Inventar sperren", c.lockInventory, () -> c.lockInventory = !c.lockInventory);
        toggle(x, 87, 140, "Rüstung sperren", c.lockArmor, () -> c.lockArmor = !c.lockArmor);
        toggle(x, 104, 140, "Offhand sperren", c.lockOffhand, () -> c.lockOffhand = !c.lockOffhand);
        toggle(x, 121, 140, "Werkzeuge schützen", c.protectTools, () -> c.protectTools = !c.protectTools);
        toggle(x, 138, 140, "Warnton", c.warnSound, () -> c.warnSound = !c.warnSound);
        toggle(x, 155, 140, "Schleichen droppt", c.sneakDrops, () -> c.sneakDrops = !c.sneakDrops);
        slider(x, 177, 140, "Schloss-Größe", c.lockSize, 0.5f, 2.0f, v -> c.lockSize = v);
        slider(x, 199, 140, "Schloss-Deckkraft", c.lockAlpha, 0.1f, 1.0f, v -> c.lockAlpha = v);

        int mid = 164;
        text("Klick: schützen / freigeben", mid, 38, GREY);
        inventory(mid, 50, c.protectedItems::contains, this::flip);
        text("Blockiert: Q, Strg+Q,", mid, 150, GREY);
        text("Q im Inventar, Rauswerfen", mid, 161, GREY);
        button(mid, 176, 161, "Item in der Hand schützen", () -> {
            ItemStack held = minecraft.player.getMainHandItem();
            if (!held.isEmpty() && !c.protectedItems.contains(Protect.id(held))) flip(Protect.id(held));
        });

        list(c.protectedItems, 334, null);
    }

    private void sizes(Map<String, Float> map) {
        text("Item anklicken, um eine eigene Größe zu setzen", 164, 38, GREY);
        inventory(164, 50, map::containsKey, id -> map.putIfAbsent(id, 1.5f));
        list(new ArrayList<>(map.keySet()), 334, map);
    }

    /** Rechte Spalte: geschützte Items oder Items mit eigener Größe. */
    private void list(List<String> ids, int x, Map<String, Float> sizes) {
        int width = w - x - 16;
        int row = sizes == null ? 20 : 30;
        int fits = Math.max(1, (h - 92) / row);
        scroll = Math.max(0, Math.min(scroll, ids.size() - fits));
        text((sizes == null ? "Geschützt: " : "Eigene Größen: ") + ids.size(), x, 38, GREY);
        for (int n = 0; n < fits && scroll + n < ids.size(); n++) {
            String id = ids.get(scroll + n);
            ItemStack stack = Protect.stack(id);
            int y = 50 + n * row;
            box(x, y, width, row - 2, 0x18FFFFFF, 0x20FFFFFF);
            item(stack, x + 2, y + (row - 18) / 2);
            if (sizes == null) {
                text(font.plainSubstrByWidth(stack.getHoverName().getString(), width - 36), x + 21, y + 5, WHITE);
            } else {
                slider(x + 22, y + 5, width - 40, font.plainSubstrByWidth(stack.getHoverName().getString(), width - 72),
                        sizes.getOrDefault(id, 1.0f), 0.3f, 4.0f, v -> sizes.put(id, v));
            }
            text("x", x + width - 10, y + 5, accent());
            spot(x + width - 14, y, 14, 16, b -> {
                if (sizes == null) Config.INSTANCE.protectedItems.remove(id);
                else sizes.remove(id);
            });
        }
        if (ids.size() > fits) text("Mausrad: scrollen", x, h - 28, GREY);
    }

    private void flip(String id) {
        List<String> items = Config.INSTANCE.protectedItems;
        if (!items.remove(id)) items.add(id);
    }

    private void reset() {
        Config c = Config.INSTANCE;
        if (module == 0) {
            c.lockHotbar = c.lockInventory = c.lockArmor = c.lockOffhand = false;
            c.dropProtection = c.protectTools = c.warnSound = true;
            c.sneakDrops = false;
            c.lockSize = c.lockAlpha = 1.0f;
        } else if (module == 1) {
            c.handScale = 1.0f;
            c.handHeight = c.handSide = c.handTilt = 0.0f;
            c.handSizes.clear();
        } else if (module == 2) {
            c.droppedScale = 1.0f;
            c.droppedSizes.clear();
        } else {
            c.totemScale = 1.0f;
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
        minecraft.gui.setScreen(parent);
    }
}
