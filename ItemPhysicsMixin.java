package de.walli.essentials.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.walli.essentials.Config;
import de.walli.essentials.Protect;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Item-Physik: gedroppte Items liegen still und flach auf dem Boden.
@Mixin(ItemEntityRenderer.class)
public class ItemPhysicsMixin {
    @Inject(method = "submit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/ItemEntityRenderer;submitMultipleFromCount"), require = 0)
    private void tkow$lieFlat(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose,
            @Local(argsOnly = true) ItemEntityRenderState state) {
        Config c = Config.INSTANCE;
        if (!c.enabled || !c.itemPhysics) return;

        AABB box = state.item.getModelBoundingBox();
        // Schweben und Drehen von Minecraft verwerfen.
        pose.popPose();
        pose.pushPose();
        // Jedes Item bekommt seine eigene, feste Richtung.
        if (c.physicsRandom) pose.mulPose(Axis.YP.rotation(state.bobOffset));

        if (c.physicsSpin && Protect.AIRBORNE.getOrDefault(state, false)) {
            // Im Flug um die eigene Mitte überschlagen.
            float centerY = (float) (box.minY + box.maxY) / 2.0f;
            pose.translate(0.0f, (float) -box.minY + c.physicsHeight + centerY, 0.0f);
            pose.mulPose(Axis.XP.rotation(state.ageInTicks * 0.3f * c.physicsSpinSpeed + state.bobOffset));
            pose.translate(0.0f, -centerY, 0.0f);
            return;
        }

        float depth = (float) box.getZsize();
        if (depth <= 0.0625f) {
            // Flache Items hinlegen; mehrere Kopien stapeln sich nach oben.
            float angle = (float) Math.toRadians(c.physicsTilt);
            float sin = (float) Math.sin(angle), cos = (float) Math.cos(angle);
            float back = (float) box.minZ - depth * 1.5f * (state.count - 1) / 2.0f;
            float lift = -((float) box.minY * cos + back * sin);
            float offset = 0.002f + state.bobOffset * 0.001f; // gegen Flackern bei Überlappung
            pose.translate(0.0f, lift + offset + c.physicsHeight, (float) (box.minY + box.maxY) / 2.0f * sin);
            pose.mulPose(Axis.XP.rotationDegrees(-c.physicsTilt));
        } else {
            // Blöcke bleiben aufrecht.
            pose.translate(0.0f, (float) -box.minY + c.physicsHeight, 0.0f);
        }
    }
}
