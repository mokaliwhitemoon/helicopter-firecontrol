package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;






































@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID, value = Dist.CLIENT)
public final class ChaseCameraAdjustHandler {

    


    public static final boolean ENABLE_CHASE_ARROW_ADJUST = true;

    
    public static final double STEP_SMALL = 0.25;

    
    public static final double STEP_LARGE = 1.0;

    
    public static final double PITCH_STEP_DEG = 1.0;

    
    public static final double DISTANCE_STEP = 0.05;

    
    public static final long HINT_HOLD_MS = 1500L;

    
    public static final long HINT_FADE_MS = 300L;

    
    private static volatile long lastAdjustMs = 0L;

    private ChaseCameraAdjustHandler() {
    }

    

    






    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onKey(InputEvent.Key event) {
        if (!ENABLE_CHASE_ARROW_ADJUST) {
            return;
        }
        try {
            int action = event.getAction();
            if (action == GLFW.GLFW_RELEASE) {
                
                if (isArrowKey(event.getKey()) && ChaseCameraConfig.hasUnsaved()) {
                    ChaseCameraConfig.saveNow();
                }
                return;
            }
            if (action != GLFW.GLFW_PRESS) {
                return;   
            }
            int key = event.getKey();
            if (!isArrowKey(key)) {
                return;
            }
            if (!isAdjustContext()) {
                return;   
            }
            boolean ctrl = Screen.hasControlDown();
            boolean shift = Screen.hasShiftDown();
            double small = shift ? STEP_LARGE : STEP_SMALL;
            double dh = 0.0;
            double ds = 0.0;
            double dp = 0.0;
            double dd = 0.0;
            switch (key) {
                case GLFW.GLFW_KEY_UP -> {
                    if (ctrl) {
                        dp = +PITCH_STEP_DEG;       
                    } else {
                        dh = +small;                
                    }
                }
                case GLFW.GLFW_KEY_DOWN -> {
                    if (ctrl) {
                        dp = -PITCH_STEP_DEG;       
                    } else {
                        dh = -small;                
                    }
                }
                case GLFW.GLFW_KEY_LEFT -> {
                    if (ctrl) {
                        dd = -DISTANCE_STEP;        
                    } else {
                        ds = -small;                
                    }
                }
                case GLFW.GLFW_KEY_RIGHT -> {
                    if (ctrl) {
                        dd = +DISTANCE_STEP;        
                    } else {
                        ds = +small;                
                    }
                }
                default -> {
                    return;
                }
            }
            ChaseCameraConfig.adjust(dh, ds, dp, dd);
            lastAdjustMs = System.currentTimeMillis();
            
            ChaseCameraConfig.saveIfDue(lastAdjustMs);
        } catch (Throwable t) {
            
            HelicopterFireControl.LOGGER.debug("[镜头] 方向键调整失败（忽略本次按键）", t);
        }
    }

    
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!ENABLE_CHASE_ARROW_ADJUST) {
            return;
        }
        try {
            ChaseCameraConfig.ensureLoaded();
            ChaseCameraConfig.saveIfDue(System.currentTimeMillis());
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.debug("[镜头] 镜头偏好载入/保存失败（本 tick 跳过）", t);
        }
    }

    

    





    public static String currentHintText() {
        if (!ENABLE_CHASE_ARROW_ADJUST) {
            return null;
        }
        long start = lastAdjustMs;
        if (start == 0L) {
            return null;
        }
        long elapsed = System.currentTimeMillis() - start;
        if (elapsed < 0L || elapsed >= HINT_HOLD_MS + HINT_FADE_MS) {
            return null;
        }
        return ChaseCamera.formatPlayerAdjustHint(
                ChaseCameraConfig.heightOffset(),
                ChaseCameraConfig.sideOffset(),
                ChaseCameraConfig.pitchOffsetDeg(),
                ChaseCameraConfig.distanceScale());
    }

    
    public static int currentHintAlpha() {
        long start = lastAdjustMs;
        if (start == 0L) {
            return 0;
        }
        long elapsed = Math.max(0L, System.currentTimeMillis() - start);
        if (elapsed <= HINT_HOLD_MS) {
            return 255;
        }
        long fade = elapsed - HINT_HOLD_MS;
        if (fade >= HINT_FADE_MS) {
            return 0;
        }
        return (int) (255L * (HINT_FADE_MS - fade) / HINT_FADE_MS);
    }

    
    public static long lastAdjustMs() {
        return lastAdjustMs;
    }

    

    private static boolean isArrowKey(int key) {
        return key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN
                || key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT;
    }

    






    private static boolean isAdjustContext() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.level == null || mc.options == null) {
            return false;
        }
        if (mc.screen != null) {
            return false;   
        }
        if (!ClientPilotState.amDriving()) {
            return false;
        }
        var type = mc.options.getCameraType();
        if (type == null || type.isFirstPerson()) {
            return false;
        }
        
        return CameraLevelHandler.isChaseView(CameraLevelHandler.chaseCameraMode(type));
    }
}
