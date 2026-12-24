package de.walli.essentials.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.walli.essentials.Config;
import de.walli.essentials.Protect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class HandMixin {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), require = 0)
    private void tkow$push(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose,
            @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) ItemStack stack) {
        pose.pushPose();
        Config c = Config.INSTANCE;
        var player = Minecraft.getInstance().player;
        if (!c.enabled || !c.handModule || player == null || stack.isEmpty()) return;

        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        float scale = c.handScale * c.handSizes.getOrDefault(Protect.id(stack), 1.0f);

        // Um den Punkt skalieren, an dem das Item sitzt. Um die Kamera skaliert sähe man keinen Unterschied.
        float px = side * 0.56f, py = -0.52f, pz = -0.72f;
        pose.translate(px + side * c.handSide, py + c.handHeight, pz);
        pose.mulPose(Axis.ZP.rotationDegrees(side * c.handTilt));
        pose.scale(scale, scale, scale);
        pose.translate(-px, -py, -pz);
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"), require = 0)
    private void tkow$pop(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }
}
