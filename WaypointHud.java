package de.walli.essentials;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.phys.Vec3;

/** Zeichnet Lichtstrahl, Markierung, Randpfeile und Kompass über das Spielbild. */
public final class WaypointHud {
    private static final int BEAM_HEIGHT = 48;

    private record Target(Waypoint point, Vec3 pos, double distance) {}

    public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft client = Minecraft.getInstance();
        Config c = Config.INSTANCE;
        if (!c.enabled || !c.waypointModule || client.player == null || client.level == null
                || client.gui.hud.isHidden()) return;

        Camera camera = client.gameRenderer.mainCamera();
        String dimension = Waypoints.dimension(client);
        List<Target> targets = new ArrayList<>();
        for (Waypoint point : Waypoints.here(client)) {
            double factor = Waypoints.factor(point, dimension);
            if (!point.visible || factor == 0.0) continue;
            Vec3 pos = new Vec3(Math.floor(point.x * factor) + 0.5, point.y, Math.floor(point.z * factor) + 0.5);
            double dx = pos.x - client.player.getX();
            double dy = pos.y - client.player.getY();
            double dz = pos.z - client.player.getZ();
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (c.wpMaxDistance > 0 && distance > c.wpMaxDistance) continue;
            targets.add(new Target(point, pos, distance));
        }
        targets.sort(Comparator.comparingDouble((Target t) -> t.distance()).reversed()); // nahe liegen oben

        for (Target t : targets) {
            if (c.wpBeam && t.distance() > 3.0) beam(g, client, camera, t);
        }
        for (Target t : targets) marker(g, client, camera, t);
        if (c.wpCompass && !targets.isEmpty()) compass(g, client, camera, targets);
    }

    private static int alpha(int color, double amount) {
        int a = (int) Math.max(0, Math.min(255, amount * 255 * Config.INSTANCE.wpAlpha));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    /** Bildschirmposition, oder null wenn der Punkt hinter der Kamera liegt. */
    private static float[] project(GuiGraphicsExtractor g, Minecraft client, Camera camera, Vec3 world) {
        Vec3 from = camera.position();
        Vec3 forward = new Vec3(camera.forwardVector());
        double depth = (world.x - from.x) * forward.x + (world.y - from.y) * forward.y
                + (world.z - from.z) * forward.z;
        if (depth <= 0.1) return null;
        Vec3 ndc = client.gameRenderer.projectPointToScreen(world);
        return new float[] {(float) ((ndc.x + 1.0) * 0.5 * g.guiWidth()), (float) ((1.0 - ndc.y) * 0.5 * g.guiHeight())};
    }

    private static void beam(GuiGraphicsExtractor g, Minecraft client, Camera camera, Target t) {
        float[] last = project(g, client, camera, t.pos());
        for (int k = 1; k <= 16; k++) {
            float[] next = project(g, client, camera, t.pos().add(0.0, BEAM_HEIGHT * k / 16.0, 0.0));
            if (last != null && next != null) {
                int color = alpha(t.point().color, 0.6 * (1.0 - (k - 1) / 16.0));
                line(g, last[0], last[1], next[0], next[1], color);
            }
            last = next;
        }
    }

    private static void line(GuiGraphicsExtractor g, float x1, float y1, float x2, float y2, int color) {
        float length = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        int steps = Math.max(1, (int) Math.ceil(length / 2.0f));
        if (steps > 600) return; // Punkt fast auf Kamerahöhe, sonst endlos lang
        for (int i = 0; i < steps; i++) {
            int x = Math.round(x1 + (x2 - x1) * i / steps);
            int y = Math.round(y1 + (y2 - y1) * i / steps);
            if (x < -2 || y < -2 || x > g.guiWidth() || y > g.guiHeight()) continue;
            g.fill(x, y, x + 2, y + 2, color);
        }
    }

    private static void diamond(GuiGraphicsExtractor g, int radius, int color) {
        for (int row = -radius; row <= radius; row++) {
            int half = radius - Math.abs(row);
            g.fill(-half - 1, row, half + 2, row + 1, alpha(0x000000, 0.7));
        }
        for (int row = -radius + 1; row < radius; row++) {
            int half = radius - Math.abs(row);
            g.fill(-half, row, half + 1, row + 1, alpha(color, 1.0));
        }
    }

    private static String meters(double distance) {
        return distance < 1000 ? Math.round(distance) + " m" : String.format("%.1f km", distance / 1000.0);
    }

    private static void label(GuiGraphicsExtractor g, Minecraft client, String text, int y, int color) {
        int half = client.font.width(text) / 2;
        g.fill(-half - 3, y - 2, half + 4, y + 9, alpha(0x000000, 0.45));
        g.text(client.font, text, -half, y, color, true);
    }

    private static void marker(GuiGraphicsExtractor g, Minecraft client, Camera camera, Target t) {
        Config c = Config.INSTANCE;
        int width = g.guiWidth(), height = g.guiHeight();
        float[] at = project(g, client, camera, t.pos().add(0.0, 1.5, 0.0));
        boolean visible = at != null && at[0] >= 8 && at[0] <= width - 8 && at[1] >= 8 && at[1] <= height - 8;
        float x, y;
        if (visible) {
            x = at[0];
            y = at[1];
        } else {
            if (!c.wpArrows) return;
            // Richtung aus dem Winkel zur Blickrichtung, dann auf eine Ellipse am Rand legen.
            Vec3 from = camera.position();
            double dx = t.pos().x - from.x, dy = t.pos().y + 1.5 - from.y, dz = t.pos().z - from.z;
            double yaw = wrap(Math.toDegrees(Math.atan2(-dx, dz)) - camera.yRot());
            double pitch = -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))) - camera.xRot();
            double angle = Math.atan2(pitch, yaw);
            x = (float) (width / 2.0 + Math.cos(angle) * (width / 2.0 - 24));
            y = (float) (height / 2.0 + Math.sin(angle) * (height / 2.0 - 40));
        }

        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(c.wpScale, c.wpScale);
        diamond(g, visible ? 5 : 4, t.point().color);
        if (visible && c.wpNames) label(g, client, t.point().name, -17, alpha(t.point().color, 1.0));
        label(g, client, meters(t.distance()), 9, alpha(0xFFFFFF, 1.0));
        g.pose().popMatrix();
    }

    private static double wrap(double degrees) {
        double result = ((degrees % 360.0) + 360.0) % 360.0;
        return result > 180.0 ? result - 360.0 : result;
    }

    private static void compass(GuiGraphicsExtractor g, Minecraft client, Camera camera, List<Target> targets) {
        int half = 90, center = g.guiWidth() / 2, y = 4;
        g.fill(center - half - 4, y, center + half + 5, y + 13, alpha(0x000000, 0.45));
        String[] names = {"S", "SW", "W", "NW", "N", "NO", "O", "SO"};
        for (int i = 0; i < 8; i++) {
            double off = wrap(i * 45.0 - camera.yRot());
            if (Math.abs(off) > 90) continue;
            int x = center + (int) off;
            g.text(client.font, names[i], x - client.font.width(names[i]) / 2, y + 3,
                    alpha(i % 2 == 0 ? 0xFFFFFF : 0xA0A0A0, 1.0), true);
        }
        g.fill(center, y + 13, center + 1, y + 16, alpha(0xFFFFFF, 1.0));
        Vec3 from = camera.position();
        for (Target t : targets) {
            double off = wrap(Math.toDegrees(Math.atan2(-(t.pos().x - from.x), t.pos().z - from.z)) - camera.yRot());
            int x = center + (int) Math.max(-half, Math.min(half, off));
            g.pose().pushMatrix();
            g.pose().translate(x, y + 13.0f);
            diamond(g, 3, t.point().color);
            g.pose().popMatrix();
        }
    }
}
