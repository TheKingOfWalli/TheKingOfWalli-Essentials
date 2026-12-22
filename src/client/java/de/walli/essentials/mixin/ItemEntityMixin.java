package de.walli.essentials.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import de.walli.essentials.Config;
import de.walli.essentials.Protect;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.entity.ItemEntityRenderer.class)
public class ItemEntityMixin {
    // require = 0: passt der Methodenname nicht, fehlt nur diese Funktion (kein Absturz).
    @Inject(method = {"submit"}, at = @At("HEAD"), require = 0)
    private void tkow$push(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose,
            @Local(argsOnly = true) ItemEntityRenderState state) {
        pose.pushPose();
        Config c = Config.INSTANCE;
        if (c.enabled && c.droppedModule) {
            float scale = c.droppedScale * c.droppedSizes.getOrDefault(Protect.DROPPED_IDS.getOrDefault(state, ""), 1.0f);
            pose.scale(scale, scale, scale);
        }
    }

    @Inject(method = {"submit"}, at = @At("RETURN"), require = 0)
    private void tkow$pop(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }
}
