package de.walli.essentials;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class DesignScreen extends UiScreen {
    private final Screen parent;

    public DesignScreen(Screen parent) {
        super(Component.literal("Design"));
        this.parent = parent;
    }

    @Override
    protected void draw() {
        Config c = Config.INSTANCE;
        button(16, 18, 50, "< Zurück", this::onClose);
        header("Design");
        confirmButton(w - 96, 18, 80, "Zurücksetzen", "design", c::resetDesign);

        int cw = (w - 50) / 4;
        for (int i = 0; i < Theme.ALL.length; i++) {
            int index = i;
            int x = 16 + (i % 4) * (cw + 6);
            int y = 40 + (i / 4) * 54;
            card(Theme.ALL[i], x, y, cw, 48, i == Theme.index());
            spot(x, y, cw, 48, b -> c.theme = index);
        }

        int bw = (w - 48) / 2;
        int left = 16;
        int right = left + bw + 16;
        toggle(left, 150, bw, "Effekte", c.effects, () -> c.effects = !c.effects);
        button(left, 168, bw, "Akzentfarbe: " + ACCENT_NAMES[accentChoice()],
                () -> c.accentChoice = (accentChoice() + 1) % ACCENT_NAMES.length);
        if (Theme.index() == Theme.XMAS) {
            toggle(left, 186, bw, "Lichterkette", c.xmasLights, () -> c.xmasLights = !c.xmasLights);
            toggle(left, 204, bw, "Baum und Geschenk", c.xmasDeco, () -> c.xmasDeco = !c.xmasDeco);
        }

        slider(right, 150, bw, theme.effect() == Theme.Effect.SNOW ? "Schnee-Menge" : "Effekt-Menge",
                c.effectAmount, 0.2f, 2.0f, v -> c.effectAmount = v);
        slider(right, 174, bw, "Effekt-Tempo", c.effectSpeed, 0.2f, 3.0f, v -> c.effectSpeed = v);
        slider(right, 198, bw, "Deckkraft", c.opacity, 0.4f, 1.5f, v -> c.opacity = v);
        if (theme.effect() == Theme.Effect.NONE) {
            text("Dieses Design hat keine Effekte.", right, 224, muted());
        }
    }

    /** Kleine Vorschau eines Designs. */
    private void card(Theme t, int x, int y, int cw, int ch, boolean selected) {
        gradient(x, y, cw, ch, t.top(), t.bottom());
        g.fill(x + 8, y + 22, x + cw - 8, y + 33, t.tile());
        g.fill(x + 8, y + 39, x + 26, y + 43, t.accent());
        g.fill(x + 20, y + 37, x + 26, y + 45, t.knob());
        g.fill(x + cw - 34, y + 37, x + cw - 8, y + 45, t.hover());
        g.text(font, t.name(), x + (cw - font.width(t.name())) / 2, y + 7, t.text(), t.shadow());
        outline(x, y, cw, ch, t.line());
        if (selected) {
            outline(x - 2, y - 2, cw + 4, ch + 4, accent());
            outline(x - 1, y - 1, cw + 2, ch + 2, accent());
        }
    }

    @Override
    public void onClose() {
        Config.INSTANCE.save();
        minecraft.gui.setScreen(parent);
    }
}
