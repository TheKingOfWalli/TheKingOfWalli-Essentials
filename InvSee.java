package de.walli.essentials;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Optional;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/** Ein Tastendruck öffnet /invsee für den Spieler, den man gerade ansieht. */
public final class InvSee {
    public static final int MAX_RANGE = 15;
    private static KeyMapping key;
    private static int cooldown;

    public static void register() {
        key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.tkowessentials.invsee", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_G, KeyMapping.Category.MISC));
    }

    static String keyName() {
        return key.getTranslatedKeyMessage().getString();
    }

    /** Neue Taste setzen und wie in den Steuerungs-Optionen speichern. */
    static void bind(InputConstants.Key value) {
        key.setKey(value);
        KeyMapping.resetMapping();
        Minecraft.getInstance().options.save();
    }

    public static void tick(Minecraft client) {
        if (cooldown > 0) cooldown--;
        while (key.consumeClick()) {
            open(client);
        }
    }

    private static void open(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null || cooldown > 0) return;
        Config c = Config.INSTANCE;
        if (!c.enabled || !c.invseeModule) {
            say(player, "InvSee ist AUS (im Menü einschalten).");
            return;
        }

        int range = Math.max(1, Math.min(MAX_RANGE, c.invseeRange));
        Vec3 eye = player.getEyePosition(1.0f);
        Vec3 end = eye.add(player.getViewVector(1.0f).scale(range));
        // Durch Wände wird niemand ausgewählt.
        HitResult wall = client.level.clip(new ClipContext(eye, end,
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        if (wall.getType() != HitResult.Type.MISS) end = wall.getLocation();

        AbstractClientPlayer target = null;
        double nearest = Double.MAX_VALUE;
        for (AbstractClientPlayer other : client.level.players()) {
            if (other == player || other.isSpectator() || other.isInvisible()) continue;
            Optional<Vec3> hit = other.getBoundingBox().inflate(0.3).clip(eye, end);
            if (hit.isPresent() && eye.distanceToSqr(hit.get()) < nearest) {
                nearest = eye.distanceToSqr(hit.get());
                target = other;
            }
        }
        if (target == null) {
            say(player, "Kein Spieler im Blick (max. " + range + " Blöcke).");
            return;
        }

        String name = target.getScoreboardName();
        // NPCs mit Fantasienamen aussortieren; der Punkt vorne steht für Bedrock-Spieler.
        if (!name.matches("\\.?[A-Za-z0-9_]{1,16}")) {
            say(player, "Das ist kein Spielername.");
            return;
        }
        player.connection.sendCommand("invsee " + name);
        say(player, "/invsee " + name);
        cooldown = 20;
    }

    private static void say(LocalPlayer player, String message) {
        player.sendOverlayMessage(Component.literal(message));
    }
}
