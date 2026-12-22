package de.walli.essentials.mixin;

import de.walli.essentials.Config;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Blockiert Q bei Werkzeugen, Waffen und Rüstung (alles mit Haltbarkeit), außer beim Schleichen.
@Mixin(LocalPlayer.class)
public class DropMixin {
    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void tkow$protect(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        ItemStack held = player.getMainHandItem();
        Config c = Config.INSTANCE;
        if (c.enabled && c.dropProtection && held.isDamageableItem() && !player.isShiftKeyDown()) {
            player.sendOverlayMessage(Component.literal("Geschützt! Zum Droppen schleichen."));
            cir.setReturnValue(false);
        }
    }
}
