package de.walli.essentials;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class SettingsScreen extends UiScreen {
    private static final String[] TITLES = {"Drop-Schutz", "Items in der Hand", "Gedroppte Items",
            "Totem-Animation", "Item-Physik", "Sell-Macro", "Wegpunkte",
            "Farbsättigung", "InvSee"};
    private static final int MID = 164;
    private final ItemGrid grid = new ItemGrid();
    private boolean allItems;
    private boolean listening; // wartet auf die neue InvSee-Taste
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
        button(16, 18, 50, "< Zurück", this::onClose);
        header(TITLES[module]);
        confirmButton(w - 96, 18, 80, "Zurücksetzen", "reset", () -> Config.INSTANCE.resetModule(module));
        Config c = Config.INSTANCE;
        showLocks = module == 0;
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
        } else if (module == 3) {
            totem(c);
        } else if (module == 4) {
            physics(c);
        } else if (module == 7) {
            saturation(c);
        } else if (module == 8) {
            invsee(c);
        } else {
            waypoints(c);
        }
    }

    private void physics(Config c) {
        int x = w / 2 - 100;
        toggle(x, 40, 200, "Item-Physik", c.itemPhysics, () -> c.itemPhysics = !c.itemPhysics);
        toggle(x, 58, 200, "Zufällige Richtung", c.physicsRandom, () -> c.physicsRandom = !c.physicsRandom);
        toggle(x, 76, 200, "Im Flug drehen", c.physicsSpin, () -> c.physicsSpin = !c.physicsSpin);
        slider(x, 100, 200, "Dreh-Tempo", c.physicsSpinSpeed, 0.2f, 4.0f, v -> c.physicsSpinSpeed = v);
        slider(x, 124, 200, "Liege-Winkel (90 = flach)", c.physicsTilt, 0.0f, 90.0f, v -> c.physicsTilt = v);
        slider(x, 148, 200, "Höhe über dem Boden", c.physicsHeight, 0.0f, 0.5f, v -> c.physicsHeight = v);
        center("Winkel gilt für flache Items, Blöcke bleiben aufrecht.", w / 2, 174, muted());
    }

    private void waypoints(Config c) {
        int left = w / 2 - 154, right = w / 2 + 4;
        toggle(left, 40, 150, "Wegpunkte", c.waypointModule, () -> c.waypointModule = !c.waypointModule);
        toggle(left, 58, 150, "Lichtstrahl", c.wpBeam, () -> c.wpBeam = !c.wpBeam);
        toggle(left, 76, 150, "Namen anzeigen", c.wpNames, () -> c.wpNames = !c.wpNames);
        toggle(left, 94, 150, "Pfeile am Rand", c.wpArrows, () -> c.wpArrows = !c.wpArrows);
        toggle(right, 40, 150, "Kompass-Leiste", c.wpCompass, () -> c.wpCompass = !c.wpCompass);
        toggle(right, 58, 150, "Todespunkt setzen", c.wpDeath, () -> c.wpDeath = !c.wpDeath);
        toggle(right, 76, 150, "Nether umrechnen", c.wpNether, () -> c.wpNether = !c.wpNether);
        slider(left, 122, 308, "Größe", c.wpScale, 0.5f, 2.0f, v -> c.wpScale = v);
        slider(left, 146, 308, "Deckkraft", c.wpAlpha, 0.2f, 1.0f, v -> c.wpAlpha = v);
        slider(left, 170, 308, "Maximale Entfernung (0 = unbegrenzt)", c.wpMaxDistance, 0, 10000,
                v -> c.wpMaxDistance = Math.round(v / 100.0f) * 100);
        center("Taste B: Wegpunkt setzen   Taste N: Liste", w / 2, 198, muted());
    }

    private void invsee(Config c) {
        int x = w / 2 - 100;
        toggle(x, 40, 200, "InvSee", c.invseeModule, () -> c.invseeModule = !c.invseeModule);
        slider(x, 64, 200, "Reichweite in Blöcken", c.invseeRange, 1, InvSee.MAX_RANGE,
                v -> c.invseeRange = Math.round(v));
        button(x, 88, 200, listening ? "Jetzt Taste drücken ..." : "Taste: " + InvSee.keyName(),
                () -> listening = true);
        center("Spieler ansehen und die Taste drücken.", w / 2, 112, ink());
        center("Entf: keine Taste   Esc: abbrechen", w / 2, 123, muted());
        center("Achtung: Laut HugoSMP-Regelwerk sind nur", w / 2, 146, accent());
        center("Sell- und Spawner-Makros erlaubt.", w / 2, 157, accent());
    }

    private void saturation(Config c) {
        int x = w / 2 - 100;
        toggle(x, 40, 200, "Farbsättigung", c.saturationModule, () -> c.saturationModule = !c.saturationModule);
        slider(x, 64, 200, "Sättigung (1,0 = normal)", c.saturation, 0.0f, 3.0f, v -> {
            c.saturation = Math.round(v * 10) / 10.0f;
            c.saturationModule = true;
        });
        String[] names = {"Grau", "Normal", "Kräftig", "Knallig"};
        float[] values = {0.0f, 1.0f, 1.5f, 2.2f};
        for (int i = 0; i < 4; i++) {
            float value = values[i];
            button(x + i * 51, 90, 47, names[i], () -> {
                c.saturation = value;
                c.saturationModule = true;
            });
        }
        center("Die Änderung siehst du sofort hinter dem Menü.", w / 2, 114, muted());
    }

    private void totem(Config c) {
        int x = w / 2 - 100;
        slider(x, 40, 200, "Größe", c.totemScale, 0.2f, 3.0f, v -> c.totemScale = v);
        String[] names = {"Klein", "Normal", "Groß", "Riesig"};
        float[] values = {0.5f, 1.0f, 1.6f, 2.5f};
        for (int i = 0; i < 4; i++) {
            float value = values[i];
            button(x + i * 51, 66, 47, names[i], () -> c.totemScale = value);
        }
        button(x, 88, 200, "Im Spiel testen", this::testTotem);
        center(c.enabled && c.totemModule ? "Vorschau" : "Modul ist AUS, Größe wirkt nicht", w / 2, 110, muted());

        float size = c.totemScale * 3.0f;
        g.pose().pushMatrix();
        g.pose().translate(w / 2.0f - 8.0f * size, 190.0f - 8.0f * size);
        g.pose().scale(size, size);
        item(new ItemStack(Items.TOTEM_OF_UNDYING), 0, 0);
        g.pose().popMatrix();
    }

    private void testTotem() {
        Config.INSTANCE.save();
        minecraft.gui.setScreen(null);
        minecraft.gameRenderer.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING));
    }

    private void protection(Config c) {
        int x = 16;
        toggle(x, 36, 140, "Drop-Schutz", c.dropProtection, () -> c.dropProtection = !c.dropProtection);
        toggle(x, 53, 140, "Hotbar sperren", c.lockHotbar, () -> c.lockHotbar = !c.lockHotbar);
        toggle(x, 70, 140, "Inventar sperren", c.lockInventory, () -> c.lockInventory = !c.lockInventory);
        toggle(x, 87, 140, "Offhand sperren", c.lockOffhand, () -> c.lockOffhand = !c.lockOffhand);
        toggle(x, 104, 140, "Werkzeuge/Waffen", c.protectTools, () -> c.protectTools = !c.protectTools);
        toggle(x, 121, 140, "Rüstung/Elytra", c.protectArmor, () -> c.protectArmor = !c.protectArmor);
        toggle(x, 138, 140, "Warnton", c.warnSound, () -> c.warnSound = !c.warnSound);
        toggle(x, 155, 140, "Schleichen droppt", c.sneakDrops, () -> c.sneakDrops = !c.sneakDrops);
        slider(x, 177, 140, "Schloss-Größe", c.lockSize, 0.5f, 2.0f, v -> c.lockSize = v);
        slider(x, 199, 140, "Schloss-Deckkraft", c.lockAlpha, 0.1f, 1.0f, v -> c.lockAlpha = v);

        picker("Klick: schützen/frei", c.protectedItems::contains, this::flip);
        if (!allItems) {
            text(fit("Blockiert: Q, Strg+Q,", midWidth()), MID, 168, muted());
            text(fit("Q im Inventar, Rauswerfen", midWidth()), MID, 179, muted());
            button(MID, 194, midWidth(), "Hand-Item schützen", () -> {
                ItemStack held = minecraft.player.getMainHandItem();
                if (!held.isEmpty() && !c.protectedItems.contains(Protect.id(held))) flip(Protect.id(held));
            });
        }

        list(c.protectedItems, listX(), null);
    }

    private int listX() {
        return w - 16 - Math.max(130, Math.min(220, w / 4));
    }

    private int midWidth() {
        return listX() - 8 - MID;
    }

    /** Mittlere Spalte: eigenes Inventar oder die Liste aller Items. */
    private void picker(String hint, Predicate<String> marked, Consumer<String> pick) {
        int width = midWidth();
        int tab = (width - 4) / 2;
        button(MID, 36, tab, "Inventar", () -> allItems = false);
        button(MID + tab + 4, 36, width - tab - 4, "Alle Items", () -> {
            allItems = true;
            grid.toTop();
        });
        int active = allItems ? MID + tab + 4 : MID;
        g.fill(active + 2, 50, active + tab - 2, 52, accent());
        if (allItems) {
            grid.draw(this, MID, 56, width, h - 14, marked, pick);
        } else {
            text(fit(hint, width), MID, 56, muted());
            inventory(MID + (width - 162) / 2, 68, marked, pick);
        }
    }

    private void sizes(Map<String, Float> map) {
        picker("Klick: Größe an/aus", map::containsKey, id -> {
            if (map.remove(id) == null) {
                map.put(id, 1.5f);
                scroll = Integer.MAX_VALUE / 2; // neuen Eintrag anzeigen
            }
        });
        list(new ArrayList<>(map.keySet()), listX(), map);
    }

    /** Rechte Spalte: geschützte Items oder Items mit eigener Größe. */
    private void list(List<String> ids, int x, Map<String, Float> sizes) {
        int width = w - x - 16;
        int row = sizes == null ? 20 : 30;
        int fits = Math.max(1, (h - 92) / row);
        scroll = Math.max(0, Math.min(scroll, ids.size() - fits));
        text(fit((sizes == null ? "Geschützt: " : "Eigene Größen: ") + ids.size(), width), x, 38, muted());
        for (int n = 0; n < fits && scroll + n < ids.size(); n++) {
            String id = ids.get(scroll + n);
            ItemStack stack = Protect.stack(id);
            int y = 50 + n * row;
            box(x, y, width, row - 2, tile(false), soft());
            item(stack, x + 2, y + (row - 18) / 2);
            if (sizes == null) {
                text(font.plainSubstrByWidth(stack.getHoverName().getString(), width - 36), x + 21, y + 5, ink());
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
        if (ids.size() > fits) text("Mausrad: scrollen", x, h - 28, muted());
    }

    private void flip(String id) {
        List<String> items = Config.INSTANCE.protectedItems;
        if (!items.remove(id)) {
            items.add(id);
            scroll = Integer.MAX_VALUE / 2;
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (module <= 2 && allItems && mx < listX()) grid.scroll(vertical);
        else scroll -= (int) Math.signum(vertical);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listening) {
            listening = false;
            int key = event.key();
            if (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) InvSee.bind(InputConstants.UNKNOWN);
            else if (key != GLFW.GLFW_KEY_ESCAPE) InvSee.bind(InputConstants.getKey(event));
            return true;
        }
        if (module <= 2 && allItems && grid.key(event)) return true;
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (listening) {
            listening = false;
            if (event.button() >= 2) { // mittlere Taste und Seitentasten
                InvSee.bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        Config.INSTANCE.save();
        minecraft.gui.setScreen(parent);
    }
}
