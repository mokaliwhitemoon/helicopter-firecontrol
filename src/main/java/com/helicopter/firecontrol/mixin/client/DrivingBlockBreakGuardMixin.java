package com.helicopter.firecontrol.mixin.client;

import com.helicopter.firecontrol.client.ClientPilotState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;









@Mixin(MultiPlayerGameMode.class)
public class DrivingBlockBreakGuardMixin {

    private static boolean hfc$drivingNoScreen() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.screen == null && ClientPilotState.amDriving();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void hfc$abortDestroyWhileDriving(CallbackInfo ci) {
        try {
            if (!hfc$drivingNoScreen()) {
                return;
            }
            MultiPlayerGameMode self = (MultiPlayerGameMode) (Object) this;
            if (self.isDestroying()) {
                self.stopDestroyBlock();
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void hfc$noStartDestroy(BlockPos pos, Direction dir,
                                    CallbackInfoReturnable<Boolean> cir) {
        if (hfc$drivingNoScreen()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "continueDestroyBlock", at = @At("HEAD"), cancellable = true)
    private void hfc$noContinueDestroy(BlockPos pos, Direction dir,
                                       CallbackInfoReturnable<Boolean> cir) {
        if (hfc$drivingNoScreen()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
    private void hfc$noInstantDestroy(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (hfc$drivingNoScreen()) {
            cir.setReturnValue(false);
        }
    }
}
