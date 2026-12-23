package de.walli.essentials;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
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

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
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
