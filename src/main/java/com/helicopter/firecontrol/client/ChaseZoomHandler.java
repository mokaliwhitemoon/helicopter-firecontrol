package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;





























































@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID, value = Dist.CLIENT)
public final class ChaseZoomHandler {

    private ChaseZoomHandler() {
    }

    






    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.player == null || mc.options == null) {
                return;
            }
            
            if (mc.screen != null) {
                return;
            }
            if (!ClientPilotState.amDriving()) {
                return;
            }
            
            if (mc.options.getCameraType() != null && mc.options.getCameraType().isFirstPerson()) {
                return;
            }
            double delta = event.getScrollDeltaY();
            if (delta == 0.0) {
                return;
            }
            
            
            
            
            
            ChaseCamera.zoomBy(-delta);
            
            event.setCanceled(true);
        } catch (Throwable t) {
            
            HelicopterFireControl.LOGGER.debug("[镜头] 滚轮缩放失败（忽略本格）", t);
        }
    }
}
