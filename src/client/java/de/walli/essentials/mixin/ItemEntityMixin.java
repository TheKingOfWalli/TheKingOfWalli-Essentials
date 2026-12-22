package de.walli.essentials.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import de.walli.essentials.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.renderer.entity.ItemEntityRenderer.class)
public class ItemEntityMixin {
    // require = 0: passt der Methodenname nicht, fehlt nur diese Funktion (kein Absturz).
    @Inject(method = {"submit"}, at = @At("HEAD"), require = 0)
    private void tkow$push(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.pushPose();
        Config c = Config.INSTANCE;
        if (c.enabled && c.droppedModule) {
            pose.scale(c.droppedScale, c.droppedScale, c.droppedScale);
        }
    }

    @Inject(method = {"submit"}, at = @At("RETURN"), require = 0)
    private void tkow$pop(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }
}
