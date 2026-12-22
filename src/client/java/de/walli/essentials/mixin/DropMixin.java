package de.walli.essentials.mixin;

import de.walli.essentials.Protect;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Q und Strg+Q aus der Hand.
@Mixin(LocalPlayer.class)
public class DropMixin {
    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    private void tkow$protect(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (Protect.blocked(player, player.getMainHandItem(), player.getInventory().getSelectedSlot())) {
            Protect.warn();
            cir.setReturnValue(false);
        }
    }
}
