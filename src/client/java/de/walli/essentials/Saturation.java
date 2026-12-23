package de.walli.essentials;

import de.walli.essentials.mixin.GameRendererAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** Farbsättigung über Minecrafts eigene Bildschirm-Effekte (assets/tkowessentials/post_effect). */
public final class Saturation {
    private static boolean applied;

    public static void tick(Minecraft client) {
        Config c = Config.INSTANCE;
        int step = Math.max(0, Math.min(30, Math.round(c.saturation * 10))); // 10 = normal
        GameRendererAccessor renderer = (GameRendererAccessor) client.gameRenderer;
        if (c.enabled && c.saturationModule && client.level != null && step != 10) {
            // Jeden Tick setzen, weil Minecraft den Effekt z. B. beim Wechsel der Kamera entfernt.
            renderer.tkow$setPostEffect(Identifier.fromNamespaceAndPath("tkowessentials", "saturation_" + step));
            applied = true;
        } else if (applied) {
            renderer.tkow$clearPostEffect();
            applied = false;
        }
    }
}
