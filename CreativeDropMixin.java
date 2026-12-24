package de.walli.essentials.mixin;

import de.walli.essentials.Protect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Das Kreativ-Inventar droppt auf einem eigenen Weg.
@Mixin(CreativeModeInventoryScreen.class)
public class CreativeDropMixin {
    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true, require = 0)
    private void tkow$protect(Slot slot, int slotId, int button, ContainerInput input, CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        boolean blocked = false;
        if (slot != null && input == ContainerInput.THROW) {
            int index = slot.container == player.getInventory() ? slot.getContainerSlot() : -1;
            blocked = Protect.blocked(player, slot.getItem(), index);
        } else if (slot == null && slotId == -999 && input == ContainerInput.PICKUP) {
            var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
            blocked = Protect.blocked(player, menu.getCarried(), -1);
        }
        if (blocked) {
            Protect.warn();
            ci.cancel();
        }
    }
}
