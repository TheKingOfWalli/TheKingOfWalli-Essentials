package de.walli.essentials.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import de.walli.essentials.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.ScreenEffectRenderer.class)
public class TotemMixin {
    // require = 0: passt der Methodenname nicht, fehlt nur diese Funktion (kein Absturz).
    @Inject(method = {"submitItemActivationAnimation", "renderItemActivationAnimation"}, at = @At("HEAD"), require = 0)
    private void tkow$push(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.pushPose();
        Config c = Config.INSTANCE;
        if (c.enabled && c.totemModule) {
            pose.scale(c.totemScale, c.totemScale, 1.0f);
        }
    }

    @Inject(method = {"submitItemActivationAnimation", "renderItemActivationAnimation"}, at = @At("RETURN"), require = 0)
    private void tkow$pop(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }
}
