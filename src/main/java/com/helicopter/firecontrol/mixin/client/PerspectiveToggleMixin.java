package com.helicopter.firecontrol.mixin.client;

import com.helicopter.firecontrol.client.CameraLevelHandler;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;





@Mixin(KeyMapping.class)
public abstract class PerspectiveToggleMixin {

    @Shadow
    private int clickCount;

    @Inject(method = "consumeClick", at = @At("HEAD"), cancellable = true, require = 0)
    private void hfc$handlePerspectiveToggle(CallbackInfoReturnable<Boolean> cir) {
        try {
            
            
            if (this.clickCount <= 0) {
                return;
            }
            if (!CameraLevelHandler.handlePerspectiveToggle((KeyMapping) (Object) this)) {
                return;
            }
            this.clickCount--;
            cir.setReturnValue(false);
        } catch (Throwable ignored) {
        }
    }
}
