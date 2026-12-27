package com.helicopter.firecontrol.mixin.client;

import com.helicopter.firecontrol.client.ClientVisualTiltDirector;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.contraption.PropellerBearingContraptionEntity;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;







@Mixin(PropellerBearingContraptionEntity.class)
public abstract class PropellerBearingContraptionEntityVisualTiltMixin {

    @Redirect(
            method = "applyLocalTransforms(Lcom/mojang/blaze3d/vertex/PoseStack;F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/eriksonn/aeronautics/content/blocks/propeller/bearing/"
                            + "contraption/PropellerBearingContraptionEntity;"
                            + "getInterpolatedQuat(F)Lorg/joml/Quaternionf;"
            ),
            require = 0,
            remap = false
    )
    private Quaternionf hfc$visualTiltQuat(PropellerBearingContraptionEntity self, float partialTicks) {
        Quaternionf base = new Quaternionf(self.previousTiltQuat)
                .slerp(self.tiltQuat, partialTicks);
        try {
            var be = self.getBearingEntity();
            if (be != null && be.getLevel() != null) {
                return ClientVisualTiltDirector.compose(be.getLevel(), be.getBlockPos(), base);
            }
        } catch (Throwable ignored) {
            
        }
        return base;
    }
}
