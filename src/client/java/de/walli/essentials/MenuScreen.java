package de.walli.essentials;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int[] COLORS = {0xFFFFC83D, 0xFF4DD0E1, 0xFF81C784, 0xFFE57373};
    private static final String[] NAMES = {"Gold", "Türkis", "Grün", "Rot"};

    public MenuScreen() {
        super(Component.literal("TheKingOfWalli Essentials"));
    }

    @Override
    protected void init() {
        Config c = Config.INSTANCE;
        int x = width / 2 - 100;
        int y = 40;

        toggle(x, y, "Mod", c.enabled, () -> c.enabled = !c.enabled);
        toggle(x, y + 24, "Drop-Schutz", c.dropProtection, () -> c.dropProtection = !c.dropProtection);
        slider(x, y + 48, "Item-Größe (Hand)", c.handScale, 0.3f, 2.0f, v -> c.handScale = v);
        slider(x, y + 72, "Item-Höhe (Hand)", c.handHeight, -0.5f, 0.5f, v -> c.handHeight = v);
        slider(x, y + 96, "Gedroppte Items", c.droppedScale, 0.3f, 3.0f, v -> c.droppedScale = v);
        slider(x, y + 120, "Totem-Animation", c.totemScale, 0.2f, 1.5f, v -> c.totemScale = v);

        addRenderableWidget(Button.builder(Component.literal("Akzentfarbe: " + NAMES[accent()]), b -> {
            c.accent = (accent() + 1) % COLORS.length;
            rebuildWidgets();
        }).bounds(x, y + 144, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(x, y + 172, 200, 20).build());
    }

    private static int accent() {
        return Math.floorMod(Config.INSTANCE.accent, COLORS.length);
    }

    private void toggle(int x, int y, String label, boolean on, Runnable flip) {
        addRenderableWidget(Button.builder(Component.literal(label + ": " + (on ? "AN" : "AUS")), b -> {
            flip.run();
            rebuildWidgets();
        }).bounds(x, y, 200, 20).build());
    }

    private void slider(int x, int y, String label, float current, float min, float max, Consumer<Float> set) {
        addRenderableWidget(new AbstractSliderButton(x, y, 200, 20, Component.empty(), (current - min) / (max - min)) {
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
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, 18, COLORS[accent()]);
    }

    @Override
    public void onClose() {
        Config.INSTANCE.save();
        minecraft.gui.setScreen(null);
    }
}
