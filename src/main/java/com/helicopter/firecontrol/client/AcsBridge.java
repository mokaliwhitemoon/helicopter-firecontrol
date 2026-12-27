package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.control.CameraMode;
import com.playsi.aero_cam_sync.api.AcsHandle;
import com.playsi.aero_cam_sync.api.AeroCamSyncApi;
import com.playsi.aero_cam_sync.api.TiltContext;
import com.playsi.aero_cam_sync.api.TiltSource;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

























public final class AcsBridge {

    
    private static final String MOD_ID = HelicopterFireControl.MOD_ID;

    





    private static final int PRIORITY = 1000;

    private static AcsHandle handle;
    private static boolean tried = false;

    private AcsBridge() {
    }

    




    public static void init() {
        if (tried) {
            return;
        }
        tried = true;
        try {
            handle = AeroCamSyncApi.forMod(MOD_ID);
            handle.addTiltSource(PRIORITY, new HeliTiltSource());
            HelicopterFireControl.LOGGER.info(
                    "[火控] 已接入 ACS 镜头源（priority={}），第三人称镜头可随机头/自由切换",
                    PRIORITY);
        } catch (Throwable t) {
            handle = null;
            HelicopterFireControl.LOGGER.warn(
                    "[火控] ACS 接入失败，镜头将退回原版行为", t);
        }
    }

    
    public static boolean active() {
        return handle != null;
    }

    












    private static final class HeliTiltSource implements TiltSource {

        @Override
        public boolean appliesTo(TiltContext ctx) {
            try {
                Player player = ctx.player();
                if (player == null) {
                    return false;
                }
                
                if (!ClientPilotState.amDriving()) {
                    return false;
                }
                if (!player.isPassenger()) {
                    return false;
                }
                BlockPos pos = ClientPilotState.myController();
                if (pos == null) {
                    return false;
                }
                Minecraft mc = Minecraft.getInstance();
                if (mc.level == null) {
                    return false;
                }
                return mc.level.getBlockEntity(pos)
                        instanceof com.helicopter.firecontrol.block.FireControlBlockEntity;
            } catch (Throwable t) {
                
                return false;
            }
        }

        @Override
        public Quaternionf tilt(TiltContext ctx) {            try {
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                if (CameraLevelHandler.headAimWorldLockActive()) {
                    return new Quaternionf();
                }

                CameraMode mode = CameraModeState.mode();
                Player player = ctx.player();

                
                float mouseYaw = player.getYRot();
                float mousePitch = player.getXRot();

                
                double noseYaw = HelicopterNose.noseYawDeg(player);

                
                
                
                
                double yaw;
                if (mode == CameraMode.FOLLOW_NOSE) {
                    synchronized (OFFSET_LOCK) {
                        if (!offsetCalibrated || !Double.isFinite(lastMouseYaw)) {
                            
                            followOffsetDeg = CameraMode.calibrateOffset(noseYaw, mouseYaw);
                            offsetCalibrated = true;
                            modeJustSwitched = false;
                        } else {
                            
                            followOffsetDeg = CameraMode.updateOffset(
                                    followOffsetDeg, mouseYaw, lastMouseYaw);
                        }
                        lastMouseYaw = mouseYaw;
                    }
                    yaw = mode.cameraYawDeg(noseYaw, mouseYaw, followOffsetDeg);
                } else {
                    
                    
                    synchronized (OFFSET_LOCK) {
                        offsetCalibrated = false;
                        lastMouseYaw = Double.NaN;
                    }
                    yaw = mode.cameraYawDeg(noseYaw, mouseYaw, 0.0);
                }

                double pitch = mode.cameraPitchDeg(mousePitch);
                double roll = mode.cameraRollDeg(0.0);

                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                Quaternionf targetRot = new Quaternionf()
                        .rotationYXZ(
                                (float) Math.toRadians(-yaw),
                                (float) Math.toRadians(pitch),
                                (float) Math.toRadians(roll));

                Quaternionf delta = targetRot;
                try {
                    var mc = Minecraft.getInstance();
                    if (mc != null && mc.gameRenderer != null) {
                        var cam = mc.gameRenderer.getMainCamera();
                        if (cam != null) {
                            Quaternionf currentRot = cam.rotation();
                            if (currentRot != null) {
                                
                                Quaternionf inv = new Quaternionf(currentRot).invert();
                                delta = new Quaternionf(targetRot).mul(inv);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                    
                    delta = targetRot;
                }
                return delta;
            } catch (Throwable t) {
                
                return null;
            }
        }

        



























        @Override
        public Vec3 eyeOffset(TiltContext ctx) {
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            if (!PIVOT_ENABLED) {
                pivotOffset = null;
                return Vec3.ZERO;
            }
            try {
                CameraMode mode = CameraModeState.mode();
                
                
                if (mode != CameraMode.FOLLOW_NOSE) {
                    pivotOffset = null;
                    return Vec3.ZERO;
                }

                double[] center = currentSubLevelCenter(ctx);
                if (center == null) {
                    pivotOffset = null;
                    return Vec3.ZERO;
                }

                
                
                Vec3 acsPos = null;
                try {
                    Quaternionf t = tiltQuatForOffset(ctx);
                    if (t != null) {
                        acsPos = ctx.cameraPosFor(t);
                    }
                } catch (Throwable ignored) {
                    acsPos = null;
                }
                if (acsPos == null) {
                    acsPos = ctx.vanillaCameraPos();
                }
                if (acsPos == null) {
                    pivotOffset = null;
                    return Vec3.ZERO;
                }

                double[] target = com.helicopter.firecontrol.control.CameraPivot.offset(
                        center[0], center[1], center[2],
                        acsPos.x, acsPos.y, acsPos.z);
                if (target == null) {
                    pivotOffset = null;
                    return Vec3.ZERO;
                }

                
                pivotOffset = com.helicopter.firecontrol.control.CameraPivot.smooth(
                        pivotOffset, target,
                        com.helicopter.firecontrol.control.CameraPivot.SMOOTHING);

                if (com.helicopter.firecontrol.control.CameraPivot.isNegligible(pivotOffset)) {
                    return Vec3.ZERO;
                }
                return new Vec3(pivotOffset[0], pivotOffset[1], pivotOffset[2]);
            } catch (Throwable t) {
                pivotOffset = null;
                return Vec3.ZERO;
            }
        }
    }

    


    private static double[] pivotOffset = null;

    





    private static final boolean PIVOT_ENABLED = false;

    







    private static Quaternionf tiltQuatForOffset(TiltContext ctx) {
        try {
            Player p = ctx.player();
            if (p == null) {
                return null;
            }
            CameraMode mode = CameraModeState.mode();
            double noseYaw = HelicopterNose.noseYawDeg(p);
            double yaw;
            synchronized (OFFSET_LOCK) {
                yaw = mode.cameraYawDeg(noseYaw, p.getYRot(), followOffsetDeg);
            }
            double pitch = mode.cameraPitchDeg(p.getXRot());
            double roll = mode.cameraRollDeg(0.0);

            
            
            
            Quaternionf target = new Quaternionf().rotationYXZ(
                    (float) Math.toRadians(-yaw),
                    (float) Math.toRadians(pitch),
                    (float) Math.toRadians(roll));
            try {
                var mc = Minecraft.getInstance();
                if (mc != null && mc.gameRenderer != null) {
                    var cam = mc.gameRenderer.getMainCamera();
                    if (cam != null && cam.rotation() != null) {
                        return new Quaternionf(target)
                                .mul(new Quaternionf(cam.rotation()).invert());
                    }
                }
            } catch (Throwable ignored) {
                
            }
            return target;
        } catch (Throwable t) {
            return null;
        }
    }

    




























    private static double[] currentSubLevelCenter(TiltContext ctx) {
        try {
            Player p = ctx.player();
            if (p == null) {
                return null;
            }
            var sub = dev.ryanhcode.sable.Sable.HELPER
                    .getContainingClient(p.position());
            if (sub == null) {
                return null;
            }
            var box = sub.boundingBox();
            if (box == null) {
                return null;
            }
            
            return com.helicopter.firecontrol.control.CameraPivot.centerOf(
                    box.minX(), box.minY(), box.minZ(),
                    box.maxX(), box.maxY(), box.maxZ());
        } catch (Throwable t) {
            return null;
        }
    }

    
    
    
    

    private static final Object OFFSET_LOCK = new Object();
    
    private static double followOffsetDeg = 0.0;
    
    private static boolean offsetCalibrated = false;
    
    private static double lastMouseYaw = Double.NaN;
    
    static boolean modeJustSwitched = true;

    
    public static void onModeChanged() {
        synchronized (OFFSET_LOCK) {
            modeJustSwitched = true;
            offsetCalibrated = false;
        }
    }
}
