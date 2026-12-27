package com.helicopter.firecontrol.mixin.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.client.CameraLevelHandler;
import com.helicopter.firecontrol.client.ChaseCamera;
import com.helicopter.firecontrol.client.ChaseCameraConfig;
import com.helicopter.firecontrol.client.ClientPilotState;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;







































@Mixin(Camera.class)
public class CameraMixin {

    
    @Shadow
    private Quaternionf rotation;

    
    @Shadow
    private Vector3f forwards;

    
    @Shadow
    private Vector3f up;

    
    @Shadow
    private Vector3f left;

    
    @Shadow
    private float yRot;

    
    @Shadow
    private float xRot;

    







    @Shadow
    private float roll;

    
    @Shadow
    private Vec3 position;

    
    @Shadow
    private BlockPos.MutableBlockPos blockPosition;

    






    @Inject(
            method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
            at = @At("TAIL"),
            require = 0)
    private void hfc$applyChaseCamera(BlockGetter level, Entity entity, boolean detached,
                                      boolean thirdPersonReverse, float partialTick,
                                      CallbackInfo ci) {
        
        
        
        
        
        
        
        ChaseCamera.beginFrame();
        try {
            hackChaseCamera(entity, partialTick);
        } catch (Throwable t) {
            
            CameraLevelHandler.reportCameraFailure(t);
        }
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    

























    
    private static boolean worldLockWasActive = false;

    
    private static long lastWorldLockLogMs = 0L;

    
    private static String lastWorldLockPerson = "";

    






    private static double lockSmoothYaw = Double.NaN;
    private static double lockSmoothPitch = Double.NaN;

    
    
    
    
    
    
    
    
    
    
    private static boolean viewYawShiftValid = false;
    private static double viewYawShiftDeg = 0.0;
    
    private static boolean viewPitchShiftValid = false;
    private static double viewPitchShiftDeg = 0.0;
    








    private static final double MAX_VIEW_PITCH_SHIFT_DEG = 5.0;
    
    private static boolean viewAlignedToBody = false;
    private static double lastRawViewYawDeg = Double.NaN;
    private static double lastRawViewPitchDeg = Double.NaN;
    
    private static double lastWorldLockPitchUpOffsetDeg = Double.NaN;
    private static int lastCameraTypeOrdinal = -1;
    
    private static boolean lastF5Transition = false;

    
    private static void resetWorldLockYawComp() {
        viewYawShiftValid = false;
        viewYawShiftDeg = 0.0;
        viewPitchShiftValid = false;
        viewPitchShiftDeg = 0.0;
        viewAlignedToBody = false;
        lastRawViewYawDeg = Double.NaN;
        lastRawViewPitchDeg = Double.NaN;
        lastWorldLockPitchUpOffsetDeg = Double.NaN;
        lastCameraTypeOrdinal = -1;
        lastF5Transition = false;
        CameraLevelHandler.setHeadAimCameraAligned(false);
    }

    
    private static double worldLockYawFor(double rawViewYawDeg) {
        if (!Double.isFinite(rawViewYawDeg)) {
            return rawViewYawDeg;
        }
        if (!viewYawShiftValid) {
            return wrapDeg(rawViewYawDeg);
        }
        return wrapDeg(rawViewYawDeg - viewYawShiftDeg);
    }

    
    private static double clampViewPitchShift(double shiftDeg) {
        if (!Double.isFinite(shiftDeg)) {
            return 0.0;
        }
        return Math.max(-MAX_VIEW_PITCH_SHIFT_DEG,
                Math.min(MAX_VIEW_PITCH_SHIFT_DEG, shiftDeg));
    }

    private static double worldLockPitchFor(double rawViewPitchDeg) {
        if (!Double.isFinite(rawViewPitchDeg)) {
            return rawViewPitchDeg;
        }
        if (!viewPitchShiftValid) {
            return rawViewPitchDeg;
        }
        return rawViewPitchDeg - viewPitchShiftDeg;
    }

    
    private static float worldLockPitchUpOffset(Minecraft mc) {
        if (mc.options.getCameraType().isFirstPerson()) {
            return ChaseCameraConfig.firstPersonPitchOffset()
                    ? (float) ChaseCameraConfig.pitchOffsetDeg() : 0.0f;
        }
        return (float) ChaseCameraConfig.pitchOffsetDeg();
    }

    












    private static void updateWorldLockShifts(Entity entity, float partialTick,
                                              float pitchUpOffsetDeg) {
        if (entity == null) {
            resetWorldLockYawComp();
            return;
        }
        double raw = entity.getViewYRot(partialTick);
        double rawPitch = entity.getViewXRot(partialTick);
        if (!Double.isFinite(raw)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        int camType = mc.options.getCameraType().ordinal();
        if (!viewYawShiftValid) {
            double body = bodyWorldYawDeg(partialTick);
            double bodyPitch = bodyWorldPitchDeg(partialTick);
            boolean yawBodyKnown = Double.isFinite(body);
            if (yawBodyKnown) {
                viewYawShiftDeg = wrapDeg(raw - body);
                viewYawShiftValid = true;
                lockSmoothYaw = body;
            } else {
                viewYawShiftValid = true;
                viewYawShiftDeg = 0.0;
                lockSmoothYaw = Double.NaN;
                HelicopterFireControl.LOGGER.warn(
                        "[镜头] 进入世界锁定：机身航向不可用，偏航补偿=0（保留旧行为 raw={}°）", fmt1(raw));
            }
            boolean pitchBodyKnown = Double.isFinite(rawPitch) && Double.isFinite(bodyPitch);
            if (pitchBodyKnown) {
                double desiredCameraPitch = -bodyPitch;
                double effectiveBasePitch = desiredCameraPitch + pitchUpOffsetDeg;
                viewPitchShiftDeg = clampViewPitchShift(rawPitch - effectiveBasePitch);
                viewPitchShiftValid = true;
                viewAlignedToBody = yawBodyKnown;
                lockSmoothPitch = clampWorldLockPitch((float) (
                        rawPitch - viewPitchShiftDeg - pitchUpOffsetDeg));
            } else {
                viewPitchShiftDeg = 0.0;
                viewPitchShiftValid = false;
                viewAlignedToBody = false;
                lockSmoothPitch = Double.NaN;
                HelicopterFireControl.LOGGER.warn(
                        "[镜头] 进入世界锁定：机身俯仰不可用，俯仰补偿=0（rawPitch={}°）",
                        Double.isFinite(rawPitch) ? fmt1(rawPitch) : "?");
            }
            HelicopterFireControl.LOGGER.info(
                    "[镜头] 进入世界锁定：对正机头 偏航 raw={}° body={}° 补偿={}° 有效={}° | 俯仰 raw={}° body={}° 偏移={}° 补偿={}° 有效={}°",
                    fmt1(raw), yawBodyKnown ? fmt1(body) : "?",
                    fmt1(viewYawShiftDeg), fmt1(worldLockYawFor(raw)),
                    Double.isFinite(rawPitch) ? fmt1(rawPitch) : "?",
                    Double.isFinite(bodyPitch) ? fmt1(bodyPitch) : "?",
                    fmt1(pitchUpOffsetDeg), fmt1(viewPitchShiftDeg),
                    Double.isFinite(rawPitch) && viewPitchShiftValid ? fmt1(worldLockPitchFor(rawPitch)) : "?");
            lastRawViewYawDeg = raw;
            lastRawViewPitchDeg = rawPitch;
            lastWorldLockPitchUpOffsetDeg = pitchUpOffsetDeg;
            lastCameraTypeOrdinal = camType;
            lastF5Transition = false;
            return;
        }
        
        if (!viewAlignedToBody) {
            double body = bodyWorldYawDeg(partialTick);
            double bodyPitch = bodyWorldPitchDeg(partialTick);
            if (Double.isFinite(body) && Double.isFinite(rawPitch) && Double.isFinite(bodyPitch)) {
                double desiredCameraPitch = -bodyPitch;
                viewYawShiftDeg = wrapDeg(raw - body);
                viewPitchShiftDeg = clampViewPitchShift(
                        rawPitch - (desiredCameraPitch + pitchUpOffsetDeg));
                viewPitchShiftValid = true;
                viewAlignedToBody = true;
                lockSmoothYaw = body;
                lockSmoothPitch = clampWorldLockPitch((float) (
                        rawPitch - viewPitchShiftDeg - pitchUpOffsetDeg));
                HelicopterFireControl.LOGGER.info(
                        "[镜头] 进入世界锁定（补对正）：偏航补偿={}° 俯仰补偿={}°（有效 yaw={}° pitch={}°）",
                        fmt1(viewYawShiftDeg), fmt1(viewPitchShiftDeg),
                        fmt1(worldLockYawFor(raw)),
                        fmt1(worldLockPitchFor(rawPitch)));
                lastRawViewYawDeg = raw;
                lastRawViewPitchDeg = rawPitch;
                lastWorldLockPitchUpOffsetDeg = pitchUpOffsetDeg;
                lastCameraTypeOrdinal = camType;
                lastF5Transition = false;
                return;
            }
        }
        if (camType != lastCameraTypeOrdinal && Double.isFinite(lastRawViewYawDeg)) {
            double jump = wrapDeg(raw - lastRawViewYawDeg);
            viewYawShiftDeg = wrapDeg(viewYawShiftDeg + jump);
            lastF5Transition = true;
            boolean pitchKnown = Double.isFinite(rawPitch)
                    && Double.isFinite(lastRawViewPitchDeg);
            double offsetDelta = (Double.isFinite(lastWorldLockPitchUpOffsetDeg))
                    ? pitchUpOffsetDeg - lastWorldLockPitchUpOffsetDeg : 0.0;
            if (pitchKnown && viewPitchShiftValid) {
                viewPitchShiftDeg = clampViewPitchShift(
                        viewPitchShiftDeg + (rawPitch - lastRawViewPitchDeg) - offsetDelta);
            }
            HelicopterFireControl.LOGGER.info(
                    "[镜头] F5 切人称：有效偏航保持 补偿+={}° → 补偿={}°（raw={}° 有效={}°） | rawPitch={}° bodyPitch={}° 俯仰补偿={}°（有效={}°） 偏移Δ={}°",
                    fmt1(jump), fmt1(viewYawShiftDeg), fmt1(raw), fmt1(worldLockYawFor(raw)),
                    pitchKnown ? fmt1(rawPitch) : "?",
                    Double.isFinite(bodyWorldPitchDeg(partialTick))
                            ? fmt1(bodyWorldPitchDeg(partialTick)) : "?",
                    viewPitchShiftValid ? fmt1(viewPitchShiftDeg) : "?",
                    pitchKnown && viewPitchShiftValid ? fmt1(worldLockPitchFor(rawPitch)) : "?",
                    fmt1(offsetDelta));
        } else {
            lastF5Transition = false;
        }
        lastRawViewYawDeg = raw;
        lastRawViewPitchDeg = rawPitch;
        lastWorldLockPitchUpOffsetDeg = pitchUpOffsetDeg;
        lastCameraTypeOrdinal = camType;
    }

    private static String fmt1(double v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }

    






    private boolean headAimWorldLockActive() {
        boolean on = CameraLevelHandler.headAimWorldLockActive();
        if (on != worldLockWasActive) {
            
            
            
            
            
            
            
            
            worldLockWasActive = on;
            
        }
        return on;
    }

    

































    private void applyHeadAimWorldLock(Entity entity, float partialTick, String personDesc,
                                       float pitchUpOffsetDeg) {
        float yaw = (float) worldLockYawFor(entity.getViewYRot(partialTick));
        
        float pitch = (float) worldLockPitchFor(entity.getViewXRot(partialTick));
        if (!Float.isFinite(yaw)) {
            yaw = 0.0f;
        }
        if (!Float.isFinite(pitch)) {
            pitch = 0.0f;
        }
        
        
        
        pitch = (float) ChaseCamera.pitchDegWithPlayerOffset(pitch, pitchUpOffsetDeg);
        
        
        
        
        float rawPitchDeg = pitch;
        pitch = clampWorldLockPitch(pitch);
        boolean verticalClamped = Math.abs(rawPitchDeg) > ChaseCamera.WORLD_LOCK_PITCH_LIMIT_DEG;
        
        
        
        
        
        
        
        
        
        
        
        
        final double lockTau = ChaseCameraConfig.cameraLockTauSec();
        final double lockRate = ChaseCameraConfig.cameraLockYawRateMaxDegPerSec();
        lockSmoothYaw = ChaseCamera.smoothLimitedAngle(lockSmoothYaw, yaw, lockTau,
                ChaseCamera.frameDt(), lockRate, true);
        lockSmoothPitch = ChaseCamera.smoothLimitedAngle(lockSmoothPitch, pitch, lockTau,
                ChaseCamera.frameDt(), lockRate, false);
        yaw = (float) lockSmoothYaw;
        pitch = (float) lockSmoothPitch;
        
        
        writeRotation(yaw, pitch);
        logWorldLock(personDesc, yaw, pitch, partialTick);
        
        
        
        logVertical(personDesc, rawPitchDeg, pitch, yaw, verticalClamped, partialTick);
    }

    



















    private void logVertical(String personDesc, float rawPitchDeg, float appliedPitchDeg,
                             float yawDeg, boolean clamped, float partialTick) {
        
        double fwdJump = lastVerticalValid ? vectorAngleDeg(this.forwards, lastVertForward) : 0.0;
        double upJump = lastVerticalValid ? vectorAngleDeg(this.up, lastVertUp) : 0.0;
        double yawJump = lastVerticalValid ? Math.abs(wrapDeg(yawDeg - lastVertYaw)) : 0.0;
        lastVertForward.set(this.forwards);
        lastVertUp.set(this.up);
        lastVertYaw = yawDeg;
        lastVerticalValid = true;
        
        
        if (Double.isFinite(fwdJump)) {
            maxVertFwdJump = Math.max(maxVertFwdJump, fwdJump);
        }
        if (Double.isFinite(upJump)) {
            maxVertUpJump = Math.max(maxVertUpJump, upJump);
        }
        if (Double.isFinite(yawJump)) {
            maxVertYawJump = Math.max(maxVertYawJump, yawJump);
        }

        long now = System.currentTimeMillis();
        if (now - lastVerticalLogMs < 1000L) {
            return;
        }
        
        if (Math.abs(appliedPitchDeg) < 78.0f && Math.abs(rawPitchDeg) < 78.0f) {
            return;
        }
        lastVerticalLogMs = now;
        double winFwd = maxVertFwdJump;
        double winUp = maxVertUpJump;
        double winYaw = maxVertYawJump;
        maxVertFwdJump = 0.0;
        maxVertUpJump = 0.0;
        maxVertYawJump = 0.0;
        double bodyYaw = bodyWorldYawDeg(partialTick);
        String diffText = Double.isFinite(bodyYaw)
                ? String.format(Locale.ROOT, "%.1f°(机身偏航-相机偏航)", wrapDeg(bodyYaw - yawDeg))
                : "?";
        HelicopterFireControl.LOGGER.info(
                "[垂直] pitch={}°(原始={}° 钳位={}) 冻结=否 相机basis跳变={}°/{}°(fwd/up,1s内最大) "
                        + "yaw跳变={}° 头瞄指令={}",
                String.format(Locale.ROOT, "%.1f", appliedPitchDeg),
                String.format(Locale.ROOT, "%.1f", rawPitchDeg),
                clamped ? "是" : "否",
                String.format(Locale.ROOT, "%.2f", winFwd),
                String.format(Locale.ROOT, "%.2f", winUp),
                String.format(Locale.ROOT, "%.2f", winYaw),
                diffText);
    }

    
    private static final Vector3f lastVertForward = new Vector3f();
    private static final Vector3f lastVertUp = new Vector3f();
    private static boolean lastVerticalValid = false;
    private static float lastVertYaw = 0.0f;
    private static long lastVerticalLogMs = 0L;
    
    private static double maxVertFwdJump = 0.0;
    private static double maxVertUpJump = 0.0;
    private static double maxVertYawJump = 0.0;

    
    private static double vectorAngleDeg(Vector3f a, Vector3f b) {
        if (a == null || b == null) {
            return Double.NaN;
        }
        double la = Math.sqrt(a.x * a.x + a.y * a.y + a.z * a.z);
        double lb = Math.sqrt(b.x * b.x + b.y * b.y + b.z * b.z);
        if (!(la > 1.0e-9) || !(lb > 1.0e-9)) {
            return Double.NaN;
        }
        double dot = (a.x * b.x + a.y * b.y + a.z * b.z) / (la * lb);
        dot = Math.max(-1.0, Math.min(1.0, dot));
        return Math.toDegrees(Math.acos(dot));
    }

    






    private void logWorldLock(String personDesc, float yaw, float pitch,
                              float partialTick) {
        long now = System.currentTimeMillis();
        boolean personChanged = !personDesc.equals(lastWorldLockPerson);
        if (!personChanged && now - lastWorldLockLogMs < 1000L) {
            return;
        }
        lastWorldLockLogMs = now;
        lastWorldLockPerson = personDesc;
        double bodyYaw = bodyWorldYawDeg(partialTick);
        double bodyPitch = bodyWorldPitchDeg(partialTick);
        String bodyText = Double.isFinite(bodyYaw)
                ? String.format(Locale.ROOT, "%.1f°", bodyYaw) : "?";
        String diffText = Double.isFinite(bodyYaw)
                ? String.format(Locale.ROOT, "%.1f°", wrapDeg(bodyYaw - yaw)) : "?";
        
        
        
        
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer pl = mc.player;
        double rawYaw = pl != null ? pl.getViewYRot(partialTick) : Double.NaN;
        double rawPitch = pl != null ? pl.getViewXRot(partialTick) : Double.NaN;
        double compYaw = Double.isFinite(rawYaw) ? worldLockYawFor(rawYaw) : Double.NaN;
        double compPitch = Double.isFinite(rawPitch) ? worldLockPitchFor(rawPitch) : Double.NaN;
        String rawYawText = Double.isFinite(rawYaw) ? String.format(Locale.ROOT, "%.1f°", rawYaw) : "?";
        String rawPitchText = Double.isFinite(rawPitch) ? String.format(Locale.ROOT, "%.1f°", rawPitch) : "?";
        String compYawText = Double.isFinite(compYaw) ? String.format(Locale.ROOT, "%.1f°", compYaw) : "?";
        String compPitchText = Double.isFinite(compPitch) ? String.format(Locale.ROOT, "%.1f°", compPitch) : "?";
        String bodyPitchText = Double.isFinite(bodyPitch) ? String.format(Locale.ROOT, "%.1f°", bodyPitch) : "?";
        String yawShiftText = viewYawShiftValid && Double.isFinite(viewYawShiftDeg)
                ? String.format(Locale.ROOT, "%.1f", viewYawShiftDeg) : "?";
        String pitchShiftText = viewPitchShiftValid && Double.isFinite(viewPitchShiftDeg)
                ? String.format(Locale.ROOT, "%.1f", viewPitchShiftDeg) : "?";
        HelicopterFireControl.LOGGER.info(
                "[镜头] 世界锁定=开 人称={} yaw={}° pitch={}° 机身偏航={} 差值={} | lookSource=主相机 rawLookYaw={} rawLookPitch={} cameraYaw={}° cameraPitch={}° bodyYaw={} bodyPitch={} viewYawShift={}° viewPitchShift={}° compensatedLookYaw={} compensatedLookPitch={} F5Transition={}",
                personDesc,
                String.format(Locale.ROOT, "%.1f", yaw),
                String.format(Locale.ROOT, "%.1f", pitch),
                bodyText,
                diffText,
                rawYawText,
                rawPitchText,
                String.format(Locale.ROOT, "%.1f", yaw),
                String.format(Locale.ROOT, "%.1f", pitch),
                bodyText,
                bodyPitchText,
                yawShiftText,
                pitchShiftText,
                compYawText,
                compPitchText,
                lastF5Transition ? "是" : "否");
    }

    


    private static double bodyWorldPitchDeg(float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return Double.NaN;
        }
        ClientSubLevel sub = resolveSubLevel(mc, player);
        if (sub == null) {
            return Double.NaN;
        }
        Pose3dc pose = sub.renderPose(partialTick);
        if (pose == null || pose.orientation() == null) {
            return Double.NaN;
        }
        Vector3d nose = pose.orientation().transform(new Vector3d(0.0, 0.0, -1.0));
        if (!isFinite(nose)) {
            return Double.NaN;
        }
        double y = Math.max(-1.0, Math.min(1.0, nose.y));
        return Math.toDegrees(Math.asin(y));
    }

    





    private static double bodyWorldYawDeg(float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return Double.NaN;
        }
        ClientSubLevel sub = resolveSubLevel(mc, player);
        if (sub == null) {
            return Double.NaN;
        }
        Pose3dc pose = sub.renderPose(partialTick);
        if (pose == null || pose.orientation() == null) {
            return Double.NaN;
        }
        Vector3d nose = pose.orientation().transform(new Vector3d(0.0, 0.0, -1.0));
        if (!isFinite(nose)) {
            return Double.NaN;
        }
        return ChaseCamera.yawFromWorldForward(nose.x, nose.z);
    }

    
    private static double wrapDeg(double deg) {
        double d = deg % 360.0;
        if (d <= -180.0) {
            d += 360.0;
        } else if (d > 180.0) {
            d -= 360.0;
        }
        return d;
    }

    













    private static float clampWorldLockPitch(float pitchDeg) {
        return (float) ChaseCamera.clampWorldLockPitch(pitchDeg);
    }

    


    private void hackChaseCamera(Entity entity, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.gameRenderer == null) {
            return;
        }
        
        if (entity != player) {
            return;
        }
        
        
        if (!ClientPilotState.amDriving() || !player.isPassenger()) {
            resetWorldLockYawComp();
            return;
        }
        
        int mode = CameraLevelHandler.chaseCameraMode(mc.options.getCameraType());

        
        
        
        
        
        
        
        boolean worldLock = headAimWorldLockActive();
        float worldLockPitchOffset = worldLockPitchUpOffset(mc);
        if (worldLock) {
            updateWorldLockShifts(entity, partialTick, worldLockPitchOffset);
            
            CameraLevelHandler.setHeadAimCameraAligned(
                    viewYawShiftValid && viewPitchShiftValid && viewAlignedToBody);
        } else {
            resetWorldLockYawComp();
        }
        if (worldLock && mc.options.getCameraType().isFirstPerson()) {
            
            
            
            
            applyHeadAimWorldLock(entity, partialTick, "第一", worldLockPitchOffset);
            return;
        }
        if (mode == CameraLevelHandler.VIEW_NONE) {
            return;
        }

        
        ClientSubLevel sub = resolveSubLevel(mc, player);
        if (sub == null) {
            return;
        }
        var plot = sub.getPlot();
        if (plot == null) {
            return;
        }
        
        
        
        
        
        
        double centerX;
        double centerY;
        double centerZ;
        BoundingBox3ic box = plot.getBoundingBox();
        if (box != null) {
            centerX = (box.minX() + box.maxX()) * 0.5;
            centerY = (box.minY() + box.maxY()) * 0.5;
            centerZ = (box.minZ() + box.maxZ()) * 0.5;
        } else {
            
            BlockPos fallback = plot.getCenterBlock();
            if (fallback == null) {
                return;
            }
            centerX = fallback.getX() + 0.5;
            centerY = fallback.getY() + 0.5;
            centerZ = fallback.getZ() + 0.5;
        }

        
        
        
        
        
        
        double baseDist = ChaseCamera.DEFAULT_DISTANCE;
        double height = ChaseCamera.DEFAULT_HEIGHT;
        double boxW = Double.NaN;
        double boxH = Double.NaN;
        double boxL = Double.NaN;
        if (box != null) {
            boxW = Math.abs((double) box.maxX() - box.minX()) + 1.0;
            boxL = Math.abs((double) box.maxZ() - box.minZ()) + 1.0;
            boxH = Math.abs((double) box.maxY() - box.minY()) + 1.0;
            baseDist = ChaseCamera.autoDistance(boxW, boxL);
            height = ChaseCamera.autoHeight(boxH);
        }

        
        
        
        
        
        
        
        
        
        double dist = ChaseCamera.distanceWithPlayerScale(
                baseDist * ChaseCamera.zoomFactor(), ChaseCameraConfig.distanceScale());
        if (box != null) {
            ChaseCamera.logGeometry(boxW, boxH, boxL, dist, height);
        }

        
        Pose3dc pose = sub.renderPose(partialTick);
        if (pose == null) {
            return;
        }
        Vector3d pivot = pose.transformPosition(
                new Vector3d(centerX, centerY, centerZ), new Vector3d());
        if (!isFinite(pivot)) {
            return;
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        double bodyTopWorldY = bodyTopWorldY(pose, box);
        if (!Double.isFinite(bodyTopWorldY)) {
            
            var fallbackBounds = sub.boundingBox();
            bodyTopWorldY = fallbackBounds != null ? fallbackBounds.maxY() : Double.NaN;
        }

        
        
        
        
        
        
        
        
        
        
        
        
        double bodyYaw = Double.NaN;
        if (mode == CameraLevelHandler.VIEW_BODY_RELATIVE && !worldLock) {
            var orientation = pose.orientation();
            if (orientation == null) {
                return;
            }
            Vector3d nose = orientation.transform(new Vector3d(0.0, 0.0, -1.0));
            if (isFinite(nose)) {
                bodyYaw = ChaseCamera.yawFromWorldForward(nose.x, nose.z);
            }
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        double aimYaw = ChaseCamera.aimYawDeg(
                worldLock ? worldLockYawFor(entity.getViewYRot(partialTick)) : entity.getViewYRot(partialTick),
                bodyYaw,
                mode == CameraLevelHandler.VIEW_BODY_RELATIVE && !worldLock);
        if (!Double.isFinite(aimYaw)) {
            return;
        }
        double aimPitch = ChaseCamera.pitchDeg(entity.getViewXRot(partialTick));
        double smYaw = ChaseCamera.smoothAngleDeg(aimYaw, true);
        double smPitch = ChaseCamera.smoothAngleDeg(aimPitch, false);

        
        
        
        
        
        
        
        
        double pitchLift = ChaseCamera.pitchHeightOffset(smPitch, dist);
        
        
        
        
        double baseHeight = Math.max(0.5, height + pitchLift);
        
        
        
        
        Vec3 pivotVec = new Vec3(pivot.x, pivot.y, pivot.z);
        double[] occlusion = resolveOcclusion(mc, player, pivotVec, smYaw, dist, baseHeight);
        double finalDist = ChaseCamera.smoothDistance(occlusion[0]);
        double finalLift = ChaseCamera.smoothLift(occlusion[1]);

        
        
        ChaseCamera.reportAppliedDistance(finalDist);

        
        
        
        
        
        
        
        
        
        
        double[] cam = ChaseCamera.cameraPosition(
                pivot.x, pivot.y, pivot.z, smYaw, finalDist, baseHeight + finalLift,
                bodyTopWorldY);
        if (cam == null) {
            return;
        }
        
        
        
        
        
        
        
        
        cam = ChaseCamera.applyPlayerOffset(cam, smYaw,
                ChaseCameraConfig.heightOffset(), ChaseCameraConfig.sideOffset());
        
        
        
        
        
        
        
        
        
        
        
        
        if (ChaseCameraConfig.antiClip() && box != null
                && bodyWorldBounds(pose, box, BODY_WORLD_BOUNDS)) {
            double[] pushed = ChaseCamera.antiClipPosition(cam,
                    BODY_WORLD_BOUNDS[0], BODY_WORLD_BOUNDS[1], BODY_WORLD_BOUNDS[2],
                    BODY_WORLD_BOUNDS[3], BODY_WORLD_BOUNDS[4], BODY_WORLD_BOUNDS[5],
                    ChaseCameraConfig.antiClipMarginBlocks());
            if (pushed != null && pushed != cam) {
                logAntiClip(cam, pushed);
                cam = pushed;
            }
        }
        Vec3 camVec = new Vec3(cam[0], cam[1], cam[2]);
        if (!isFinite(camVec)) {
            return;
        }
        ChaseCamera.markSmoothInitialized();

        
        
        
        
        
        
        
        if (worldLock && mode == CameraLevelHandler.VIEW_BODY_RELATIVE) {
            applyHeadAimWorldLock(entity, partialTick,
                    "第三(F5=" + mc.options.getCameraType() + ")",
                    (float) ChaseCameraConfig.pitchOffsetDeg());
        } else {
            
        
        
        
        
        
        
        
        
        if (worldLock) {
            
            applyHeadAimWorldLock(entity, partialTick, "第三", worldLockPitchOffset);
        } else {
            
            
            writeRotation((float) smYaw,
                    (float) ChaseCamera.pitchDegWithPlayerOffset(
                            smPitch, ChaseCameraConfig.pitchOffsetDeg()));
        }
        }
        
        this.position = camVec;
        this.blockPosition.set(camVec.x, camVec.y, camVec.z);
    }

    
    private static final Vector3d BODY_TOP_SRC = new Vector3d();
    private static final Vector3d BODY_TOP_DST = new Vector3d();

    













    private static double bodyTopWorldY(Pose3dc pose, BoundingBox3ic box) {
        if (pose == null || box == null) {
            return Double.NaN;
        }
        double minX = box.minX();
        double minY = box.minY();
        double minZ = box.minZ();
        
        double maxX = box.maxX() + 1.0;
        double maxY = box.maxY() + 1.0;
        double maxZ = box.maxZ() + 1.0;
        double top = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < 8; i++) {
            BODY_TOP_SRC.set(
                    (i & 1) != 0 ? maxX : minX,
                    (i & 2) != 0 ? maxY : minY,
                    (i & 4) != 0 ? maxZ : minZ);
            pose.transformPosition(BODY_TOP_SRC, BODY_TOP_DST);
            if (BODY_TOP_DST.y > top) {
                top = BODY_TOP_DST.y;
            }
        }
        return top;
    }

    
    private static final double[] OCCLUSION_POINTS = new double[8 * 6];

    
    private static final double[] BODY_WORLD_BOUNDS = new double[6];

    
    private static long lastAntiClipLogMs = 0L;

    








    private static boolean bodyWorldBounds(Pose3dc pose, BoundingBox3ic box, double[] out) {
        if (pose == null || box == null || out == null || out.length < 6) {
            return false;
        }
        double minX = box.minX();
        double minY = box.minY();
        double minZ = box.minZ();
        double maxX = box.maxX() + 1.0;
        double maxY = box.maxY() + 1.0;
        double maxZ = box.maxZ() + 1.0;
        double bx0 = Double.POSITIVE_INFINITY, by0 = Double.POSITIVE_INFINITY;
        double bz0 = Double.POSITIVE_INFINITY;
        double bx1 = Double.NEGATIVE_INFINITY, by1 = Double.NEGATIVE_INFINITY;
        double bz1 = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < 8; i++) {
            BODY_TOP_SRC.set(
                    (i & 1) != 0 ? maxX : minX,
                    (i & 2) != 0 ? maxY : minY,
                    (i & 4) != 0 ? maxZ : minZ);
            pose.transformPosition(BODY_TOP_SRC, BODY_TOP_DST);
            double x = BODY_TOP_DST.x, y = BODY_TOP_DST.y, z = BODY_TOP_DST.z;
            if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
                return false;
            }
            bx0 = Math.min(bx0, x);
            by0 = Math.min(by0, y);
            bz0 = Math.min(bz0, z);
            bx1 = Math.max(bx1, x);
            by1 = Math.max(by1, y);
            bz1 = Math.max(bz1, z);
        }
        out[0] = bx0;
        out[1] = by0;
        out[2] = bz0;
        out[3] = bx1;
        out[4] = by1;
        out[5] = bz1;
        return true;
    }

    
    private static void logAntiClip(double[] before, double[] after) {
        long now = System.currentTimeMillis();
        if (now - lastAntiClipLogMs < 1000L) {
            return;
        }
        lastAntiClipLogMs = now;
        double dist = Math.sqrt(
                (after[0] - before[0]) * (after[0] - before[0])
                        + (after[1] - before[1]) * (after[1] - before[1])
                        + (after[2] - before[2]) * (after[2] - before[2]));
        HelicopterFireControl.LOGGER.info(
                "[镜头] 防穿模 推离={}格 从({},{},{}) 到({},{},{})",
                String.format(Locale.ROOT, "%.2f", dist),
                String.format(Locale.ROOT, "%.2f", before[0]),
                String.format(Locale.ROOT, "%.2f", before[1]),
                String.format(Locale.ROOT, "%.2f", before[2]),
                String.format(Locale.ROOT, "%.2f", after[0]),
                String.format(Locale.ROOT, "%.2f", after[1]),
                String.format(Locale.ROOT, "%.2f", after[2]));
    }

    
    private static final double[] OCCLUSION_HITS = new double[9];

    
    private static final int[] PRIMARY_SAMPLES = {-1, 0, 3, 5, 6};

    
    private static final int[] SECONDARY_SAMPLES = {1, 2, 4, 7};

    




























    private static double[] resolveOcclusion(Minecraft mc, LocalPlayer player, Vec3 pivot,
                                             double yawDeg, double dist, double height) {
        
        if (dist > ChaseCamera.OCCLUSION_MAX_DISTANCE) {
            return new double[]{dist, 0.0};
        }
        double bestDist = ChaseCamera.MIN_DISTANCE;
        double bestLift = 0.0;
        for (int level = 0; level <= ChaseCamera.LIFT_LEVELS; level++) {
            double lift = level * ChaseCamera.LIFT_STEP;
            double[] probe = ChaseCamera.cameraPosition(
                    pivot.x, pivot.y, pivot.z, yawDeg, dist, height + lift);
            if (probe == null) {
                break;
            }
            if (!ChaseCamera.fillOcclusionSamplePoints(
                    pivot.x, pivot.y, pivot.z, probe[0], probe[1], probe[2],
                    ChaseCamera.OCCLUSION_RADIUS, OCCLUSION_POINTS)) {
                break;
            }
            
            boolean anyHit = false;
            for (int k = 0; k < PRIMARY_SAMPLES.length; k++) {
                int idx = PRIMARY_SAMPLES[k];
                boolean hit = idx < 0
                        ? clipRay(mc, player, pivot, pivot.x, pivot.y, pivot.z,
                                  probe[0], probe[1], probe[2], OCCLUSION_HITS, k)
                        : clipCornerRay(mc, player, pivot, idx, OCCLUSION_HITS, k);
                anyHit |= hit;
            }
            if (!anyHit) {
                
                return new double[]{dist, lift};
            }
            
            for (int k = 0; k < SECONDARY_SAMPLES.length; k++) {
                clipCornerRay(mc, player, pivot, SECONDARY_SAMPLES[k], OCCLUSION_HITS,
                        PRIMARY_SAMPLES.length + k);
            }
            double allowed = ChaseCamera.allowedDistance(dist, OCCLUSION_HITS);
            if (allowed > bestDist) {
                bestDist = allowed;
                bestLift = lift;
            }
        }
        return new double[]{bestDist, bestLift};
    }

    







    private static boolean clipCornerRay(Minecraft mc, LocalPlayer player, Vec3 pivot, int idx,
                                         double[] hits, int slot) {
        int b = idx * 6;
        return clipRay(mc, player, pivot,
                OCCLUSION_POINTS[b], OCCLUSION_POINTS[b + 1], OCCLUSION_POINTS[b + 2],
                OCCLUSION_POINTS[b + 3], OCCLUSION_POINTS[b + 4], OCCLUSION_POINTS[b + 5],
                hits, slot);
    }

    
    private static boolean clipRay(Minecraft mc, LocalPlayer player, Vec3 pivot,
                                   double fromX, double fromY, double fromZ,
                                   double toX, double toY, double toZ,
                                   double[] hits, int slot) {
        BlockHitResult hit = mc.level.clip(new ClipContext(
                new Vec3(fromX, fromY, fromZ), new Vec3(toX, toY, toZ),
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        if (hit != null && hit.getType() != HitResult.Type.MISS) {
            hits[slot] = hit.getLocation().distanceTo(pivot);
            return true;
        }
        hits[slot] = -1.0;
        return false;
    }

    










    private void writeRotation(float yawDeg, float pitchDeg) {
        this.yRot = yawDeg;
        this.xRot = pitchDeg;
        this.roll = 0.0f;
        
        ChaseCamera.fillCameraBasis(yawDeg, pitchDeg, this.rotation,
                this.forwards, this.up, this.left);
    }

    









    










    private static ClientSubLevel resolveSubLevel(Minecraft mc, LocalPlayer player) {
        BlockPos controller = ClientPilotState.myController();
        if (controller != null) {
            var be = mc.level.getBlockEntity(controller);
            if (be instanceof FireControlBlockEntity) {
                ClientSubLevel sub = Sable.HELPER.getContainingClient(be);
                if (sub != null) {
                    return sub;
                }
            }
        }
        Entity vehicle = player.getVehicle();
        if (vehicle != null) {
            return Sable.HELPER.getContainingClient(vehicle);
        }
        return null;
    }

    private static boolean isFinite(Vector3d v) {
        return Double.isFinite(v.x) && Double.isFinite(v.y) && Double.isFinite(v.z);
    }

    private static boolean isFinite(Vec3 v) {
        return Double.isFinite(v.x) && Double.isFinite(v.y) && Double.isFinite(v.z);
    }
}

