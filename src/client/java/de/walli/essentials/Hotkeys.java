package de.walli.essentials;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** An/Aus-Hotkeys für die Module. Ab Werk ohne Taste, belegbar unter Optionen -> Steuerung. */
public final class Hotkeys {
    private static final String[] IDS = {"mod", "drop", "hand", "dropped", "totem", "physics", "waypoints",
            "saturation", "invsee"};
    private static final String[] NAMES = {"Mod", "Drop-Schutz", "Items in der Hand", "Gedroppte Items",
            "Totem-Animation", "Item-Physik", "Wegpunkte", "Farbsättigung",
            "InvSee"};
    private static final KeyMapping[] KEYS = new KeyMapping[IDS.length];

    public static void register() {
        for (int i = 0; i < IDS.length; i++) {
            KEYS[i] = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                    "key.tkowessentials.toggle." + IDS[i], InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_UNKNOWN, KeyMapping.Category.MISC));
        }
    }

    public static void tick(Minecraft client) {
        for (int i = 0; i < KEYS.length; i++) {
            while (KEYS[i].consumeClick()) {
                boolean on = flip(i);
                Config.INSTANCE.save();
                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.literal(NAMES[i] + ": " + (on ? "AN" : "AUS")));
                }
            }
        }
    }

    private static boolean flip(int i) {
        Config c = Config.INSTANCE;
        return switch (i) {
            case 0 -> c.enabled = !c.enabled;
            case 1 -> c.dropProtection = !c.dropProtection;
            case 2 -> c.handModule = !c.handModule;
            case 3 -> c.droppedModule = !c.droppedModule;
            case 4 -> c.totemModule = !c.totemModule;
            case 5 -> c.itemPhysics = !c.itemPhysics;
            case 6 -> c.waypointModule = !c.waypointModule;
            case 7 -> c.saturationModule = !c.saturationModule;
            default -> c.invseeModule = !c.invseeModule;
        };
    }
}
