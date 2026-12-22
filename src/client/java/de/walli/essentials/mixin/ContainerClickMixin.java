package de.walli.essentials.mixin;

import de.walli.essentials.Protect;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Q über einem Slot und Rauswerfen aus dem Inventarfenster.
@Mixin(MultiPlayerGameMode.class)
public class ContainerClickMixin {
    @Unique
    private int tkow$lastSlot = -1;

    @Inject(method = "handleContainerInput", at = @At("HEAD"), cancellable = true)
    private void tkow$protect(int containerId, int slotNum, int button, ContainerInput input, Player player,
            CallbackInfo ci) {
        if (slotNum >= 0 && slotNum < player.containerMenu.slots.size()) {
            Slot slot = player.containerMenu.getSlot(slotNum);
            int index = slot.container == player.getInventory() ? slot.getContainerSlot() : -1;
            if (input == ContainerInput.THROW && Protect.blocked(player, slot.getItem(), index)) {
                Protect.warn();
                ci.cancel();
            } else if (input == ContainerInput.PICKUP && slot.hasItem()) {
                tkow$lastSlot = index;
            }
        } else if (slotNum == -999 && input == ContainerInput.PICKUP
                && Protect.blocked(player, player.containerMenu.getCarried(), tkow$lastSlot)) {
            Protect.warn();
            ci.cancel();
        }
    }
}
