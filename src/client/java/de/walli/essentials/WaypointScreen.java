package de.walli.essentials;

import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Liste der Wegpunkte dieses Servers: umbenennen, färben, ausblenden, löschen. */
public class WaypointScreen extends UiScreen {
    private final Screen parent;
    private Waypoint editing;
    private String input = "";
    private int scroll;

    public WaypointScreen(Screen parent) {
        super(Component.literal("Wegpunkte"));
        this.parent = parent;
    }

    @Override
    protected void draw() {
        Config c = Config.INSTANCE;
        button(16, 18, 50, "< Zurück", this::onClose);
        header("Wegpunkte");
        button(w - 96, 18, 80, "Einstellungen", () -> minecraft.gui.setScreen(new SettingsScreen(this, 6)));
        if (minecraft.player == null || minecraft.level == null) return;

        button(16, 38, 120, "+ Hier setzen", () -> Waypoints.addHere(minecraft));
        boolean active = c.enabled && c.waypointModule;
        text(active ? "Klick auf Name: ändern   Klick auf Farbe: wechseln" : "Modul ist AUS", 146, 42, muted());

        List<Waypoint> points = Waypoints.here(minecraft);
        String dimension = Waypoints.dimension(minecraft);
        int fits = Math.max(1, (h - 90) / 24);
        scroll = Math.max(0, Math.min(scroll, points.size() - fits));
        for (int n = 0; n < fits && scroll + n < points.size(); n++) {
            Waypoint p = points.get(scroll + n);
            int y = 58 + n * 24;
            int width = w - 32;
            box(16, y, width, 22, tile(over(16, y, width, 22)), p == editing ? accent() : soft());

            g.fill(22, y + 6, 32, y + 16, p.color);
            spot(16, y, 22, 22, b -> {
                int next = 0;
                for (int i = 0; i < Waypoints.COLORS.length; i++) {
                    if (Waypoints.COLORS[i] == p.color) next = (i + 1) % Waypoints.COLORS.length;
                }
                p.color = Waypoints.COLORS[next];
            });

            int nameWidth = width - 330;
            String name = p == editing ? input + "_" : p.name;
            text(font.plainSubstrByWidth(name, nameWidth), 42, y + 7, p.visible ? ink() : muted());
            spot(38, y, nameWidth + 4, 22, b -> {
                editing = p;
                input = "";
            });

            String where = p.x + " " + p.y + " " + p.z;
            text(where, w - 270, y + 7, muted());
            String dim = p.dimension.equals(dimension)
                    ? Math.round(Math.sqrt(Math.pow(p.x - minecraft.player.getX(), 2)
                            + Math.pow(p.z - minecraft.player.getZ(), 2))) + " m"
                    : p.dimension.endsWith("nether") ? "Nether" : p.dimension.endsWith("end") ? "End" : "Oberwelt";
            text(dim, w - 170, y + 7, muted());

            button(w - 116, y + 3, 44, p.visible ? "An" : "Aus", () -> p.visible = !p.visible);
            confirmButton(w - 68, y + 3, 48, "Löschen", "wp" + (scroll + n), () -> {
                c.waypoints.remove(p);
                if (editing == p) editing = null;
            });
        }
        if (points.isEmpty()) center("Noch keine Wegpunkte. Taste B setzt einen.", w / 2, 90, muted());
        String hint = editing != null ? "Neuen Namen oder Koordinaten (x y z) tippen, dann Enter"
                : points.size() > fits ? "Mausrad: scrollen" : "";
        text(hint, 16, h - 26, muted());
    }

    private void apply() {
        String value = input.trim();
        if (value.matches("-?\\d{1,8} -?\\d{1,4} -?\\d{1,8}")) {
            String[] parts = value.split(" ");
            editing.x = Integer.parseInt(parts[0]);
            editing.y = Integer.parseInt(parts[1]);
            editing.z = Integer.parseInt(parts[2]);
        } else if (!value.isEmpty()) {
            editing.name = Character.toUpperCase(value.charAt(0)) + value.substring(1);
        }
        editing = null;
        Config.INSTANCE.save();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (editing == null || key == GLFW.GLFW_KEY_ESCAPE) return super.keyPressed(event);
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            apply();
        } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!input.isEmpty()) input = input.substring(0, input.length() - 1);
        } else if (key == GLFW.GLFW_KEY_SPACE) {
            input += " ";
        } else {
            String name = GLFW.glfwGetKeyName(key, event.scancode());
            if (name != null && name.length() == 1 && input.length() < 30) input += name;
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        return true;
    }

    @Override
    public void onClose() {
        if (editing != null) apply();
        Config.INSTANCE.save();
        minecraft.gui.setScreen(parent);
    }
}
