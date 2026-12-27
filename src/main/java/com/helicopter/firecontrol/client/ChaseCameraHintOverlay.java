package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;



















@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID, value = Dist.CLIENT)
public final class ChaseCameraHintOverlay {

    
    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "chase_camera_hint");

    
    private static final int BOTTOM_MARGIN = 52;

    private ChaseCameraHintOverlay() {
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, LAYER_ID,
                (guiGraphics, deltaTracker) -> render(guiGraphics));
    }

    private static void render(GuiGraphics g) {
        if (!ChaseCameraAdjustHandler.ENABLE_CHASE_ARROW_ADJUST) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.level == null) {
            return;
        }
        String text = ChaseCameraAdjustHandler.currentHintText();
        if (text == null) {
            return;
        }
        int alpha = ChaseCameraAdjustHandler.currentHintAlpha();
        if (alpha <= 0) {
            return;
        }
        
        int color = (alpha << 24) | 0x00FFFFFF;
        int x = (g.guiWidth() - mc.font.width(text)) / 2;
        int y = g.guiHeight() - BOTTOM_MARGIN;
        g.drawString(mc.font, text, x, y, color, true);
    }
}
