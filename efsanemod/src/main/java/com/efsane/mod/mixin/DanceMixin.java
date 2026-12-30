package com.efsane.mod.mixin;

import com.efsane.mod.EfsaneClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public class DanceMixin {
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart hat;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void efsane$dance(LivingEntity entity, float a, float b, float time, float c, float d, CallbackInfo ci) {
        if (!EfsaneClient.DANCING.contains(entity.getUuid())) return;
        float s = (float) Math.sin(time * 0.4f);
        rightArm.pitch = -2.5f + s * 0.5f;
        leftArm.pitch = -2.5f - s * 0.5f;
        rightArm.roll = s * 0.6f;
        leftArm.roll = s * 0.6f;
        rightLeg.pitch = s * 0.6f;
        leftLeg.pitch = -s * 0.6f;
        head.roll = s * 0.3f;
        hat.roll = head.roll;
    }
}
