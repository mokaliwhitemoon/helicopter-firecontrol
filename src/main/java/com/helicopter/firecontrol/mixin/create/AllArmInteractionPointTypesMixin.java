package com.helicopter.firecontrol.mixin.create;

import com.helicopter.firecontrol.compat.MianbaoArmCompat;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
























@Mixin(AllArmInteractionPointTypes.class)
public abstract class AllArmInteractionPointTypesMixin {
    @Inject(method = "init", at = @At("HEAD"), remap = false)
    private static void hfc$registerMianbaoRackType(CallbackInfo ci) {
        MianbaoArmCompat.register();
    }
}
