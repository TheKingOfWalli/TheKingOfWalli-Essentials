package de.walli.essentials.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import de.walli.essentials.Protect;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemExtractMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL"), require = 0)
    private void tkow$remember(CallbackInfo ci, @Local(argsOnly = true) ItemEntity entity,
            @Local(argsOnly = true) ItemEntityRenderState state) {
        Protect.DROPPED_IDS.put(state, Protect.id(entity.getItem()));
        Protect.AIRBORNE.put(state, !entity.onGround() && !entity.isInWater());
    }
}
