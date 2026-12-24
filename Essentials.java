package de.walli.essentials;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Essentials implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.tkowessentials.menu", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));

        KeyMapping sell = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.tkowessentials.sell", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));

        KeyMapping mark = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.tkowessentials.waypoint", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_B, KeyMapping.Category.MISC));

        KeyMapping list = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.tkowessentials.waypoints", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_N, KeyMapping.Category.MISC));

        Hotkeys.register();
        InvSee.register();

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("tkowessentials", "waypoints"), WaypointHud::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Waypoints.tick(client);
            Saturation.tick(client);
            Hotkeys.tick(client);
            InvSee.tick(client);
            while (mark.consumeClick()) {
                Waypoints.addHere(client);
            }
            while (list.consumeClick()) {
                client.gui.setScreen(new WaypointScreen(null));
            }
            while (sell.consumeClick()) {
                SellMacro.toggle();
            }
            SellMacro.tick(client);
            while (open.consumeClick()) {
                client.gui.setScreen(new MenuScreen());
            }
        });
    }
}
