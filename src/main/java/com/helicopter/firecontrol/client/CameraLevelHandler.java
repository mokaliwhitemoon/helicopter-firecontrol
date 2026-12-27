package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.config.HandlingTuning;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.lang.reflect.Field;




































@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID, value = Dist.CLIENT)
public final class CameraLevelHandler {

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    








    public static final boolean HEAD_AIM_CAMERA_WORLD_LOCK = true;

    
    private static boolean cameraWorldLockLogged = false;

    










    public static boolean cameraWorldLock() {
        HandlingTuning.Snapshot tune = HandlingTuning.get();
        boolean locked = tune == null ? HEAD_AIM_CAMERA_WORLD_LOCK : tune.cameraWorldLock;
        if (!cameraWorldLockLogged) {
            cameraWorldLockLogged = true;
            HelicopterFireControl.LOGGER.debug(
                    "[手感配置] 相机世界锁 生效 cameraWorldLock={}（来源 handling.json，"
                            + "未加载时回退 {}）", locked, HEAD_AIM_CAMERA_WORLD_LOCK);
        }
        return locked;
    }

    



    public static final int HEAD_AIM_MODE_POINTER = 0;

    




    private static volatile boolean headAimCameraAligned = false;

    public static void setHeadAimCameraAligned(boolean aligned) {
        headAimCameraAligned = aligned;
    }

    public static boolean isHeadAimCameraAligned() {
        return headAimCameraAligned;
    }

    















    public static boolean headAimWorldLockActive() {
        final boolean cfg = cameraWorldLock();
        final boolean driving = ClientPilotState.amDriving();
        final boolean received = ClientFlightStatus.hasReceived();
        final int mode = received ? ClientFlightStatus.getMode() : -1;
        final boolean on = cfg && driving && received && mode == HEAD_AIM_MODE_POINTER;
        logWorldLockConditions(cfg, driving, received, mode, on);
        return on;
    }

    
    private static long lastLockDiagMs = 0L;

    
    private static String lastLockDiagKey = "";

    









    private static void logWorldLockConditions(boolean cfg, boolean driving, boolean received,
                                               int mode, boolean on) {
        if (!driving) {
            return;
        }
        final String key = cfg + "/" + received + "/" + mode + "/" + on;
        final long now = System.currentTimeMillis();
        if (key.equals(lastLockDiagKey) && now - lastLockDiagMs < 1000L) {
            return;
        }
        lastLockDiagKey = key;
        lastLockDiagMs = now;
        HelicopterFireControl.LOGGER.info(
                "[视角] 锁定条件 配置={} 驾驶={} 状态包={} 模式={} → 生效={}",
                cfg, driving, received, mode, on);
    }

    
    public static final int VIEW_NONE = 0;

    






    public static final int VIEW_WORLD_YAW = 1;

    




    public static final int VIEW_BODY_RELATIVE = 2;

    
    private static CameraType lockedType;

    
    private static CameraType unlockedType;

    private static boolean lookupTried = false;

    
    private static boolean wasDriving = false;

    
    private static boolean forcedThisDrive = false;

    
    private static int lastChaseMode = VIEW_NONE;

    
    private static boolean failureLogged = false;

    private CameraLevelHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        try {
            tick();
        } catch (Throwable t) {
            reportCameraFailure(t);
        }
    }

    






    public static boolean handlePerspectiveToggle(KeyMapping keyMapping) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options == null || keyMapping == null
                    || mc.options.keyTogglePerspective != keyMapping) {
                return false;
            }
            LocalPlayer player = mc.player;
            if (player == null || mc.level == null || !player.isPassenger()
                    || !ClientPilotState.amDriving()) {
                return false;
            }
            CameraType current = mc.options.getCameraType();
            if (current == CameraType.FIRST_PERSON) {
                CameraType third = unlockedType();
                if (third == null) {
                    third = CameraType.THIRD_PERSON_BACK;
                }
                mc.options.setCameraType(third);
                HelicopterFireControl.LOGGER.info(
                        "[镜头] F5 (HFC驾驶)：第一人称 → 稳定第三人称 {}", third);
            } else {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                HelicopterFireControl.LOGGER.info(
                        "[镜头] F5 (HFC驾驶)：{} → 第一人称", current);
            }
            forcedThisDrive = true;
            ChaseCamera.resetSmoothing();
            return true;
        } catch (Throwable t) {
            reportCameraFailure(t);
            return false;
        }
    }

    





    private static void tick() {
        
        
        
        
        ChaseCameraConfig.ensureLoaded();
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        boolean driving = player != null && mc.level != null
                && player.isPassenger()
                && ClientPilotState.amDriving();
        CameraType current = mc.options.getCameraType();

        
        
        
        
        
        
        
        
        int chaseMode = chaseCameraMode(current);
        boolean chaseEdge = isChaseView(chaseMode) != isChaseView(lastChaseMode);
        boolean yawConventionChanged = isChaseView(chaseMode) && isChaseView(lastChaseMode)
                && chaseMode != lastChaseMode;
        if (chaseEdge || yawConventionChanged) {
            ChaseCamera.resetSmoothing();
        }
        lastChaseMode = chaseMode;

        if (!driving) {
            if (wasDriving) {
                onDismount(mc, current);
            }
            wasDriving = false;
            forcedThisDrive = false;
            return;
        }
        wasDriving = true;

        if (forcedThisDrive) {
            return;
        }
        
        CameraType unlocked = unlockedType();
        if (unlocked != null && current == CameraType.THIRD_PERSON_BACK) {
            mc.options.setCameraType(unlocked);
            forcedThisDrive = true;
            
            ChaseCamera.resetSmoothing();
            HelicopterFireControl.LOGGER.info(
                    "[镜头] 驾驶开始：视角 {} → {}（自写追尾镜头接管）",
                    CameraType.THIRD_PERSON_BACK, unlocked);
        }
    }

    







    private static void onDismount(Minecraft mc, CameraType current) {
        if (!isSableType(current)) {
            return;
        }
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        HelicopterFireControl.LOGGER.info(
                "[镜头] 结束驾驶：视角 {} → {}（还原原版第三人称背后）",
                current, CameraType.THIRD_PERSON_BACK);
    }

    



















    public static int chaseCameraMode(CameraType type) {
        if (type == null) {
            return VIEW_NONE;
        }
        CameraType unlocked = unlockedType();
        if (unlocked != null && type == unlocked) {
            return VIEW_WORLD_YAW;
        }
        
        if (lockedType != null && type == lockedType) {
            return VIEW_BODY_RELATIVE;
        }
        if (type == CameraType.THIRD_PERSON_BACK) {
            return VIEW_BODY_RELATIVE;
        }
        
        return VIEW_NONE;
    }

    
    public static boolean isChaseView(int mode) {
        return mode == VIEW_WORLD_YAW || mode == VIEW_BODY_RELATIVE;
    }

    
    public static boolean isSableType(CameraType type) {
        if (type == null) {
            return false;
        }
        lookupSableTypes();
        return (unlockedType != null && type == unlockedType)
                || (lockedType != null && type == lockedType);
    }

    





    public static void reportCameraFailure(Throwable t) {
        if (failureLogged) {
            return;
        }
        failureLogged = true;
        HelicopterFireControl.LOGGER.warn(
                "[镜头] 自写追尾镜头本帧失败，已退回原版相机（后续同类错误不再刷屏）", t);
    }

    




    private static CameraType unlockedType() {
        lookupSableTypes();
        return unlockedType;
    }

    





    private static void lookupSableTypes() {
        if (lookupTried) {
            return;
        }
        lookupTried = true;
        Class<?> cls;
        try {
            cls = Class.forName(
                    "dev.ryanhcode.sable.mixinhelpers.camera.new_camera_types.SableCameraTypes");
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.info(
                    "[镜头] 未找到 Sable 的相机类型，自写追尾镜头不启用（不影响飞行）");
            return;
        }
        unlockedType = readCameraType(cls, "SUB_LEVEL_VIEW_UNLOCKED");
        lockedType = readCameraType(cls, "SUB_LEVEL_VIEW");
        if (unlockedType != null) {
            HelicopterFireControl.LOGGER.info(
                    "[镜头] 已找到 Sable 相机类型：UNLOCKED={} / LOCKED={}", unlockedType, lockedType);
        }
    }

    
    private static CameraType readCameraType(Class<?> owner, String fieldName) {
        try {
            Field f = owner.getField(fieldName);
            Object v = f.get(null);
            return v instanceof CameraType ct ? ct : null;
        } catch (Throwable t) {
            return null;
        }
    }
}
