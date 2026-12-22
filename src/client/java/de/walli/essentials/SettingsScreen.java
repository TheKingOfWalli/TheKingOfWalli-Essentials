package de.walli.essentials;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class SettingsScreen extends Screen {
    private static final String[] TITLES = {"Drop-Schutz", "Items in der Hand", "Gedroppte Items", "Totem-Animation"};
    private final Screen parent;
    private final int module;

    public SettingsScreen(Screen parent, int module) {
        super(Component.literal(TITLES[module]));
        this.parent = parent;
        this.module = module;
    }

    @Override
    protected void init() {
        Config c = Config.INSTANCE;
        int x = 40;

        if (module == 0) {
            toggle(x, 40, "Werkzeuge und Rüstung", c.protectTools, () -> c.protectTools = !c.protectTools);
            toggle(x, 64, "Ganze Hotbar sperren", c.lockHotbar, () -> c.lockHotbar = !c.lockHotbar);
            toggle(x, 88, "Warnton", c.warnSound, () -> c.warnSound = !c.warnSound);
            button(x, 112, "Item in der Hand schützen / freigeben", () -> {
                ItemStack held = minecraft.player.getMainHandItem();
                if (held.isEmpty()) return;
                String id = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
                if (!c.protectedItems.remove(id)) c.protectedItems.add(id);
            });
            button(x, 136, "Liste leeren (" + c.protectedItems.size() + " Items)", c.protectedItems::clear);
        } else if (module == 1) {
            slider(x, 40, "Größe", c.handScale, 0.3f, 2.0f, v -> c.handScale = v);
            slider(x, 64, "Höhe", c.handHeight, -0.5f, 0.5f, v -> c.handHeight = v);
            slider(x, 88, "Seite", c.handSide, -0.5f, 0.5f, v -> c.handSide = v);
            slider(x, 112, "Neigung", c.handTilt, -45.0f, 45.0f, v -> c.handTilt = v);
            button(x, 136, "Zurücksetzen", () -> {
                c.handScale = 1.0f;
                c.handHeight = c.handSide = c.handTilt = 0.0f;
            });
        } else if (module == 2) {
            slider(x, 40, "Größe", c.droppedScale, 0.3f, 3.0f, v -> c.droppedScale = v);
            button(x, 64, "Zurücksetzen", () -> c.droppedScale = 1.0f);
        } else {
            slider(x, 40, "Größe", c.totemScale, 0.2f, 1.5f, v -> c.totemScale = v);
            button(x, 64, "Zurücksetzen", () -> c.totemScale = 1.0f);
        }

        addRenderableWidget(Button.builder(Component.literal("Zurück"), b -> onClose())
                .bounds(x, height - 40, width - 80, 20).build());
    }

    private void button(int x, int y, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            action.run();
            rebuildWidgets();
        }).bounds(x, y, width - 80, 20).build());
    }

    private void toggle(int x, int y, String label, boolean on, Runnable flip) {
        button(x, y, label + ": " + (on ? "AN" : "AUS"), flip);
    }

    private void slider(int x, int y, String label, float current, float min, float max, Consumer<Float> set) {
        addRenderableWidget(new AbstractSliderButton(x, y, width - 80, 20, Component.empty(), (current - min) / (max - min)) {
            {
                updateMessage();
            }

            private float real() {
                return min + (float) value * (max - min);
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.literal(label + ": " + String.format("%.2f", real())));
            }

            @Override
            protected void applyValue() {
                set.accept(real());
            }
        });
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        MenuScreen.panel(graphics, 12, 8, width - 24, height - 16, 0xE0101830, MenuScreen.COLORS[MenuScreen.accent()]);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, 18, MenuScreen.COLORS[MenuScreen.accent()]);
    }

    @Override
    public void onClose() {
        Config.INSTANCE.save();
        minecraft.gui.setScreen(parent);
    }
}
