package com.helicopter.firecontrol.mixin;

import com.helicopter.firecontrol.client.DrivingKeyGuard;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


































@Mixin(KeyMapping.class)
public class DrivingKeyGuardMixin {

    
    @Shadow
    private int clickCount;

    


    @Inject(method = "consumeClick", at = @At("HEAD"), cancellable = true, require = 0)
    private void hfc$blockRiskyClick(CallbackInfoReturnable<Boolean> cir) {
        try {
            if (!DrivingKeyGuard.shouldBlock((KeyMapping) (Object) this)) {
                return;
            }
            if (this.clickCount > 0) {
                this.clickCount--;
            }
            cir.setReturnValue(false);
        } catch (Throwable t) {
            DrivingKeyGuard.reportFailure(t);
        }
    }

    


    @Inject(method = "click", at = @At("HEAD"), cancellable = true, require = 0)
    private static void hfc$blockRiskyPress(
            com.mojang.blaze3d.platform.InputConstants.Key key, CallbackInfo ci) {
        try {
            if (DrivingKeyGuard.shouldBlockKeyValue(key)) {
                ci.cancel();
            }
        } catch (Throwable t) {
            DrivingKeyGuard.reportFailure(t);
        }
    }

    


    @Inject(method = "isDown", at = @At("HEAD"), cancellable = true, require = 0)
    private void hfc$blockRiskyDown(CallbackInfoReturnable<Boolean> cir) {
        try {
            if (DrivingKeyGuard.shouldBlock((KeyMapping) (Object) this)) {
                cir.setReturnValue(false);
            }
        } catch (Throwable t) {
            DrivingKeyGuard.reportFailure(t);
        }
    }
}
