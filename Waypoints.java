package de.walli.essentials;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelResource;

/** Verwaltung der Wegpunkte, getrennt nach Server bzw. Welt. */
public final class Waypoints {
    public static final int[] COLORS = {0xFFFFC83D, 0xFF4DD0E1, 0xFF81C784, 0xFFB57BFF, 0xFFFF8AC8,
            0xFFFF9A3A, 0xFFFFFFFF, 0xFFE53935};

    private static boolean wasDead;

    public static String world(Minecraft client) {
        ServerData server = client.getCurrentServer();
        if (server != null) return "mp:" + server.ip;
        var local = client.getSingleplayerServer();
        if (local != null) {
            return "sp:" + local.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();
        }
        return "unbekannt";
    }

    public static String dimension(Minecraft client) {
        return client.level.dimension().identifier().toString();
    }

    /** Alle Wegpunkte dieses Servers bzw. dieser Welt. */
    public static List<Waypoint> here(Minecraft client) {
        String world = world(client);
        List<Waypoint> result = new ArrayList<>();
        for (Waypoint point : Config.INSTANCE.waypoints) {
            if (point.world.equals(world)) result.add(point);
        }
        return result;
    }

    /** Faktor für X und Z, oder 0 wenn der Punkt in dieser Dimension nicht gezeigt wird. */
    public static double factor(Waypoint point, String dimension) {
        if (point.dimension.equals(dimension)) return 1.0;
        if (!Config.INSTANCE.wpNether) return 0.0;
        if (point.dimension.equals("minecraft:overworld") && dimension.equals("minecraft:the_nether")) return 0.125;
        if (point.dimension.equals("minecraft:the_nether") && dimension.equals("minecraft:overworld")) return 8.0;
        return 0.0;
    }

    private static Waypoint create(Minecraft client, LocalPlayer player) {
        Waypoint point = new Waypoint();
        point.world = world(client);
        point.dimension = dimension(client);
        point.x = (int) Math.floor(player.getX());
        point.y = (int) Math.floor(player.getY());
        point.z = (int) Math.floor(player.getZ());
        return point;
    }

    public static void addHere(Minecraft client) {
        LocalPlayer player = client.player;
        Config c = Config.INSTANCE;
        if (player == null || client.level == null || !c.enabled || !c.waypointModule) return;
        Waypoint point = create(client, player);
        int number = here(client).size() + 1;
        point.name = "Wegpunkt " + number;
        point.color = COLORS[(number - 1) % (COLORS.length - 1)]; // Rot bleibt für den Todespunkt
        c.waypoints.add(point);
        c.save();
        player.sendOverlayMessage(Component.literal(point.name + " gesetzt: " + point.x + " " + point.y + " " + point.z));
    }

    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null) {
            wasDead = false;
            return;
        }
        boolean dead = player.isDeadOrDying();
        Config c = Config.INSTANCE;
        if (dead && !wasDead && c.enabled && c.waypointModule && c.wpDeath) {
            Waypoint point = create(client, player);
            point.name = "Todespunkt";
            point.color = COLORS[COLORS.length - 1];
            point.death = true;
            c.waypoints.removeIf(old -> old.death && old.world.equals(point.world));
            c.waypoints.add(point);
            c.save();
        }
        wasDead = dead;
    }
}
