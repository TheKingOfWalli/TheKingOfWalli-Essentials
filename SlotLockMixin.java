package de.walli.essentials.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import de.walli.essentials.Protect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Rotes Schloss auf geschützten Items.
@Mixin(AbstractContainerScreen.class)
public class SlotLockMixin {
    @Inject(method = "extractSlot", at = @At("TAIL"), require = 0)
    private void tkow$lock(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor g,
            @Local(argsOnly = true) Slot slot) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        int index = slot.container == player.getInventory() ? slot.getContainerSlot() : -1;
        if (Protect.locked(slot.getItem(), index)) {
            Protect.drawLock(g, slot.x, slot.y);
        }
    }
}
