package de.walli.essentials.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.walli.essentials.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.ItemInHandRenderer.class)
public class HandMixin {
    // require = 0: passt der Methodenname nicht, fehlt nur diese Funktion (kein Absturz).
    @Inject(method = {"submitArmWithItem"}, at = @At("HEAD"), require = 0)
    private void tkow$push(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.pushPose();
        Config c = Config.INSTANCE;
        if (c.enabled && c.handModule) {
            pose.translate(c.handSide, c.handHeight, 0.0f);
            pose.mulPose(Axis.ZP.rotationDegrees(c.handTilt));
            pose.scale(c.handScale, c.handScale, c.handScale);
        }
    }

    @Inject(method = {"submitArmWithItem"}, at = @At("RETURN"), require = 0)
    private void tkow$pop(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }
}
