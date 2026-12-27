package com.helicopter.firecontrol.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;






@Mixin(LocalPlayer.class)
public abstract class CameraTypeToastSuppressMixin {

    @Inject(
            method = "displayClientMessage(Lnet/minecraft/network/chat/Component;Z)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private void hfc$suppressSableCameraToast(Component message, boolean actionBar, CallbackInfo ci) {
        try {
            if (message != null && message.getContents() instanceof TranslatableContents tc) {
                String key = tc.getKey();
                if ("camera_type.sub_level_view".equals(key)
                        || "camera_type.sub_level_view_unlocked".equals(key)) {
                    ci.cancel();
                }
            }
        } catch (Throwable ignored) {
            
        }
    }
}
