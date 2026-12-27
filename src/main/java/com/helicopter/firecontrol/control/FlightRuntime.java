package com.helicopter.firecontrol.control;

import com.helicopter.firecontrol.binding.BindTarget;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.ArrayList;
import java.util.List;


















public final class FlightRuntime {

    
    public interface ThrustSink {
        






        void apply(BlockPos worldPos, double[] force, dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel);

        
        void cutAll();

        









        default double[] readThrusterParams(BlockPos worldPos) {
            return null;
        }

        








        default boolean canDrive(BlockPos worldPos) {
            return true;
        }

        












        default String debugState(BlockPos pos) {
            return null;
        }
        
        record TargetStatus(Object pos, boolean cutAttempted, boolean cutOk,
                            boolean readOk, String state) { }

        
        record ClearReport(java.util.List<TargetStatus> targets) {
            
            public boolean allCutOk() {
                if (targets == null || targets.isEmpty()) return false;
                for (TargetStatus t : targets) {
                    if (!t.cutAttempted() || !t.cutOk()) return false;
                }
                return true;
            }
            
            public boolean anyFailure() {
                if (targets == null || targets.isEmpty()) return true;
                for (TargetStatus t : targets) {
                    if (!t.cutAttempted() || !t.cutOk()) return true;
                }
                return false;
            }
            public String describe() {
                if (targets == null || targets.isEmpty()) return "(无绑定推力器)";
                StringBuilder sb = new StringBuilder();
                for (TargetStatus t : targets) {
                    sb.append("\n      @").append(t.pos())
                      .append(" cut=").append(!t.cutAttempted() ? "未执行"
                              : (t.cutOk() ? "OK" : "FAIL"))
                      .append(" read=").append(t.readOk() ? t.state() : "未知:" + t.state());
                }
                return sb.toString();
            }
        }

        
        default ClearReport clearBoundTargets() {
            return null;
        }

        
        default java.util.List<TargetStatus> readBackAllocated() {
            return java.util.List.of();
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        

        




        enum ZeroState {
            VERIFIED_ZERO,
            FAIL,
            UNKNOWN;

            public static ZeroState of(com.helicopter.firecontrol.control.ZeroVerify.ZeroState s) {
                if (s == null) {
                    return UNKNOWN;
                }
                return switch (s) {
                    case VERIFIED_ZERO -> VERIFIED_ZERO;
                    case FAIL -> FAIL;
                    case UNKNOWN -> UNKNOWN;
                };
            }
        }

        
        record TargetVerify(String id, boolean attempted, boolean cutOk, boolean readOk,
                            double fx, double fy, double fz, ZeroState state, String detail) {
            public boolean verifiedZero() {
                return state == ZeroState.VERIFIED_ZERO;
            }

            
            public double magnitudeForLog() {
                return com.helicopter.firecontrol.control.ZeroVerify
                        .magnitudeForLog(fx, fy, fz);
            }
        }

        





        record ClearVerify(java.util.List<TargetVerify> targets, String error) {

            
            public boolean allZeroed() {
                for (TargetVerify t : targets == null
                        ? java.util.List.<TargetVerify>of() : targets) {
                    if (t == null || !t.verifiedZero()) {
                        return false;
                    }
                }
                return error == null && targets != null && !targets.isEmpty();
            }

            
            public boolean anyProblem() {
                return !allZeroed();
            }

            
            public int problemCount() {
                int n = error != null ? 1 : 0;
                if (targets != null) {
                    for (TargetVerify t : targets) {
                        if (t == null || !t.verifiedZero()) {
                            n++;
                        }
                    }
                }
                return n;
            }

            
            public String summary() {
                if (error != null) {
                    return "EXCEPTION:" + error;
                }
                if (targets == null || targets.isEmpty()) {
                    return "NO_TARGETS";
                }
                return allZeroed() ? "VERIFIED_ZERO(" + targets.size() + ")"
                        : "PROBLEM(" + problemCount() + "/" + targets.size() + ")";
            }

            
            public String describe() {
                StringBuilder sb = new StringBuilder(summary());
                if (error != null) {
                    sb.append(" 异常=").append(error);
                }
                if (targets != null) {
                    for (TargetVerify t : targets) {
                        if (t == null) {
                            sb.append("\n      <空结果>");
                            continue;
                        }
                        sb.append("\n      @").append(t.id())
                          .append(" ").append(t.state())
                          .append(" vec=(").append(com.helicopter.firecontrol.control.ZeroVerify
                                  .fmtNum(t.fx())).append(",")
                          .append(com.helicopter.firecontrol.control.ZeroVerify
                                  .fmtNum(t.fy())).append(",")
                          .append(com.helicopter.firecontrol.control.ZeroVerify
                                  .fmtNum(t.fz())).append(")")
                          .append(" |v|=").append(com.helicopter.firecontrol.control.ZeroVerify
                                  .fmtNum(t.magnitudeForLog()))
                          .append(t.detail() == null || t.detail().isEmpty()
                                  ? "" : " (" + t.detail() + ")");
                    }
                }
                return sb.toString();
            }
        }

        









        default ClearVerify clearAndVerifyZeroed() {
            try {
                ClearReport cr = clearBoundTargets();
                if (cr == null) {
                    return new ClearVerify(java.util.List.of(), "sink 未实现 clearBoundTargets");
                }
                java.util.List<TargetVerify> out = new ArrayList<>();
                for (TargetStatus t : cr.targets() == null
                        ? java.util.List.<TargetStatus>of() : cr.targets()) {
                    
                    out.add(new TargetVerify(String.valueOf(t.pos()), t.cutAttempted(), t.cutOk(),
                            false, Double.NaN, Double.NaN, Double.NaN, ZeroState.UNKNOWN,
                            (t.cutAttempted() && t.cutOk()) ? "默认实现无结构化读回" : "清零未完成"));
                }
                return new ClearVerify(out, null);
            } catch (RuntimeException e) {
                return new ClearVerify(java.util.List.of(), e.toString());
            }
        }
    }

    
    private static String fmtNum(double v) {
        return com.helicopter.firecontrol.control.ZeroVerify.fmtNum(v);
    }

    









    public record Thruster(BlockPos pos, double[] offset, double[] normal,
                           double maxThrust, double halfAngleDeg,
                           BindTarget.ThrustAxis axis) {
    }

    
    private static final double ATTITUDE_KP = 2.0;

    








    private static final double VERTICAL_GAIN = 0.6;

    





    private static final double ALT_KP = 0.35;

    
    private static final double ATTITUDE_KD = 0.8;

    






















    public static final double RETURN_DAMPING = 0.6;

    





    public static final double RETURN_ENTRY_ERR_DEG = 8.0;

    






    public static final double RETURN_DAMPING_FULL_SCALE = 4.0;

    
    private static final double RETURN_LOG_MIN_ANGVEL_DEG = 0.5;

    
    private static final int RETURN_LOG_EVERY_TICKS = 10;

    
    private static final double MAX_ATTITUDE_TORQUE = 400.0;

    private final FireControlBlockEntity controller;
    




    private final FlightController flight;

    
    private final List<Thruster> thrusters = new ArrayList<>();

    
    private BalanceDiagnostics.Diagnosis balance = new BalanceDiagnostics.Diagnosis(
            BalanceDiagnostics.Status.NO_THRUSTERS, 0.0, new Vector3d(), "");

    
    private boolean hasThrusters = false;

    
    private final org.joml.Quaterniond currentTarget = new org.joml.Quaterniond();

    
    
    
    private boolean lastDispatchLoop = false;
    
    private boolean lastAttTorqueWritten = false;

    
    public boolean lastDispatchLoop() {
        return lastDispatchLoop;
    }

    
    public boolean lastAttTorqueWritten() {
        return lastAttTorqueWritten;
    }
    private boolean targetInitialized = false;

    
    private long returnBrakeLogTicks = 0L;

    
    private final List<BlockPos> lastActive = new ArrayList<>();

    public FlightRuntime(FireControlBlockEntity controller) {
        this.controller = controller;
        this.flight = controller.flight();
    }

    








    private void verifyZeroAfterCut(ThrustSink sink, String path) {
        
        
        
        
        
        
        
        
        
        
        
        
        if (allTargetsUseSpeedControl()) {
            return;
        }
        boolean verified = false;
        ThrustSink.ClearVerify cv = null;
        try {
            cv = sink.clearAndVerifyZeroed();
            verified = cv != null && cv.allZeroed();
        } catch (RuntimeException e) {
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER
                    .error("[火控] ★★ {}路径清零验证抛异常：{}", path, e.toString());
        }
        if (earlyReturnLogCounter++ % 40 == 0) {
            if (verified) {
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                        "[火控] {}路径·已清零并验证为 0 {}", path,
                        cv == null ? "(无结果)" : cv.summary());
            } else {
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.warn(
                        "[火控] ★{}路径清零未通过验证，仍在继续尝试 {}", path,
                        cv == null ? "(无结果)" : cv.describe());
            }
        }
    }

    




    private boolean allTargetsUseSpeedControl() {
        for (Thruster t : thrusters) {
            var be = controller.getLevel() == null ? null
                    : controller.getLevel().getBlockEntity(t.pos());
            if (!com.helicopter.firecontrol.block.HfcRotors.isOurRotor(be)) {
                return false;   
            }
        }
        return true;   
    }

    
    private static long earlyReturnLogCounter = 0L;

    








    private void cutLast(ThrustSink sink, dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel) {
        double[] zero = {0.0, 0.0, 0.0};
        for (BlockPos p : lastActive) {
            sink.apply(p, zero, subLevel);
        }
        lastActive.clear();
    }

    public FlightController flight() {
        return flight;
    }

    public List<Thruster> thrusters() {
        return thrusters;
    }

    public boolean hasThrusters() {
        return hasThrusters;
    }

    










    public void tick(Level level, Player player, Vector3dc lookDir, ThrustSink sink,
                     dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel,
                     double requiredLift, boolean isPilot) {
        tick(level, player, lookDir, sink, subLevel, requiredLift, isPilot, isPilot);
    }

    








    public void tick(Level level, Player player, Vector3dc lookDir, ThrustSink sink,
                     dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel,
                     double requiredLift, boolean pilotActive, boolean fireControlOwnsAttitude) {
        
        lastDispatchLoop = false;
        lastAttTorqueWritten = false;
        
        
        
        
        
        
        
        
        
        
        
        
        
        if (needRebuild(level, subLevel)) {
            rebuildThrusters(level, sink, subLevel);
        }

        
        
        
        
        
        
        
        if (!pilotActive || player == null) {
            cutLast(sink, subLevel);
            verifyZeroAfterCut(sink, "无驾驶员");
            flight.resetTransient();
            targetInitialized = false;
            return;
        }

        
        
        
        if (!flight.isFreeLookActive()) {
            double pitchRad = Math.toRadians(flight.getTargetPitch());
            double yawRad = Math.toRadians(flight.getTargetYaw());

            Vector3d lookFromState = new Vector3d(
                    Math.sin(yawRad) * Math.cos(pitchRad),
                    Math.sin(pitchRad),
                    -Math.cos(yawRad) * Math.cos(pitchRad)
            );

            
            
            var target = AttitudeSolver.solveTarget(
                    lookFromState, flight.isLimitOverride(), flight.getTargetRoll(), yawRad);

            if (!targetInitialized) {
                currentTarget.set(target);
                targetInitialized = true;
            } else {
                currentTarget.set(AttitudeSolver.slerp(currentTarget, target, 0.35));
            }
        }

        
        
        
        
        
        if (!hasThrusters) {
            cutLast(sink, subLevel);
            verifyZeroAfterCut(sink, "无推力器");
            return;
        }

        
        
        
        
        
        
        
        
        
        
        
        
        if (fireControlOwnsAttitude) {
            maneuverTick(level, sink, subLevel, requiredLift);
            return;
        }

        
        holdTick(level, sink, subLevel, requiredLift);
        return;
    }

    
    private final ManeuverMixer.Mixer mixer = new ManeuverMixer.Mixer();

    
    private java.util.List<ManeuverMixer.Profile> profiles = new java.util.ArrayList<>();

    










    




    private long profilesSignature = com.helicopter.firecontrol.control.MixerProfileSigner.NO_SIGNATURE;
    private int profilesSignatureSize = -1;

    







    private boolean refreshProfilesIfChanged(java.util.List<ManeuverMixer.Geometry> geo) {
        java.util.List<String> axes = thrusterAxes();
        if (!com.helicopter.firecontrol.control.MixerProfileSigner
                .needsRefresh(profilesSignature, profilesSignatureSize, geo, axes)) {
            return false;
        }
        profiles = ManeuverMixer.analyze(geo, axes);
        profilesSignature = com.helicopter.firecontrol.control.MixerProfileSigner
                .signature(geo, axes);
        profilesSignatureSize = geo.size();
        mixer.forget();   
        return true;
    }


    
    private String mixerWarning;

    public String mixerWarning() {
        return mixerWarning;
    }

    public java.util.List<ManeuverMixer.Profile> profiles() {
        return profiles;
    }

    
    private java.util.List<ManeuverMixer.Geometry> geometries() {
        java.util.List<ManeuverMixer.Geometry> list = new java.util.ArrayList<>(thrusters.size());
        for (Thruster t : thrusters) {
            list.add(new ManeuverMixer.Geometry(t.offset(), t.normal(), t.maxThrust(),
                    t.halfAngleDeg()));
        }
        return list;
    }

    






    private java.util.List<String> thrusterAxes() {
        java.util.List<String> list = new java.util.ArrayList<>(thrusters.size());
        for (Thruster t : thrusters) {
            list.add(t.axis() == null ? null : t.axis().name());
        }
        return list;
    }

    















    private void maneuverTick(Level level, ThrustSink sink,
                              dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel,
                              double requiredLift) {
        java.util.List<ManeuverMixer.Geometry> geo = geometries();
        
        refreshProfilesIfChanged(geo);

        
        
        
        
        
        LiftInput li = readLiftInput(subLevel, level);
        if (li == null) {
            failClosed(sink, subLevel, "重力或质量无效（质量≤0 / 质心为空 / 重力读取失败）");
            return;
        }
        double mass = li.mass();
        double g = li.gravityMagnitude();
        double authoritativeLift = mass * g;
        if (!Double.isFinite(authoritativeLift) || authoritativeLift <= 0.0) {
            failClosed(sink, subLevel, "mass×g 非有限或非正（乘积溢出/数据异常）");
            return;
        }
        if (Math.abs(requiredLift - authoritativeLift) > 0.05 * Math.max(1.0, authoritativeLift)) {
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.warn("[火控] 上游 requiredLift={} 与权威 mass×g={} 偏差 >5%，以权威值为准记录",
                    String.format(java.util.Locale.ROOT, "%.1f", requiredLift),
                    String.format(java.util.Locale.ROOT, "%.1f", authoritativeLift));
        }

        ManeuverMixer.Inputs inputs = new ManeuverMixer.Inputs(
                flight.getVerticalInput(),
                flight.getLateralInput(),
                flight.getForwardInput(),
                flight.getYawInput(),
                
                0.0);

        ManeuverMixer.Output out = ManeuverMixer.resolve(geo, profiles, inputs, mass, g, mixer);
        mixerWarning = out.warning();

        double[][] forces = out.forces();

        
        applyAttitudeTorque(geo, subLevel, forces);

        
        dispatch(sink, subLevel, forces, "机动");
    }

    
    
    private record LiftInput(double mass, double gravityMagnitude) { }

    












    private static LiftInput readLiftInput(dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel, Level level) {
        try {
            var md = subLevel.getMassTracker();
            if (md == null) {
                return null;
            }
            double mass = md.getMass();
            if (!Double.isFinite(mass) || mass <= 1.0e-9) {
                return null;
            }
            if (md.getCenterOfMass() == null) {
                return null;
            }
            var g = dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData
                    .getGravity(level);
            if (g == null) {
                return null;
            }
            double gx = g.x(), gy = g.y(), gz = g.z();
            if (!Double.isFinite(gx) || !Double.isFinite(gy) || !Double.isFinite(gz)) {
                return null;
            }
            double mag = Math.sqrt(gx * gx + gy * gy + gz * gz);
            if (!Double.isFinite(mag) || !(mag > 1.0e-6)) {
                return null;   
            }
            return new LiftInput(mass, mag);
        } catch (NullPointerException | IllegalStateException e) {
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.error("[火控] 读取质量/重力失败：{}", e.toString());
            return null;
        }
    }

    






    private static void failClosed(ThrustSink sink, dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel, String reason) {
        
        
        
        
        ThrustSink.ClearVerify cv = null;
        boolean ok = false;
        String rb = "(未执行)";
        try {
            cv = sink.clearAndVerifyZeroed();
            ok = cv != null && cv.allZeroed();      
            rb = cv == null ? "(无结果)" : cv.describe();
        } catch (RuntimeException e) {
            rb = "清零验证抛异常:" + e;
        }
        if (failedClosedLogged) {
            return;   
        }
        failedClosedLogged = true;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.error(
                "[火控] ★拒绝出力：{} | 清零验证={} | {}", reason, ok ? "VERIFIED_ZERO" : "FAIL", rb);
        if (!ok) {
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.error(
                    "[火控] ★★ 清零未通过验证：该推力器可能仍在施力，请立即释放驾驶（{}）",
                    cv == null ? "无结果" : cv.summary());
        }
    }

    
    private static boolean failedClosedLogged = false;

    
    private static long zeroLiftLogCounter = 0L;
    private static double worldGravity(Level level) {
        try {
            var gravity = dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData
                    .getGravity(level, new org.joml.Vector3d(0, 0, 0));
            double g = Math.sqrt(gravity.x() * gravity.x() + gravity.y() * gravity.y()
                    + gravity.z() * gravity.z());
            if (g > 1.0e-6 && Double.isFinite(g)) {
                return g;
            }
        } catch (Throwable ignored) {
            
        }
        return 9.81;
    }

    












    private void applyAttitudeTorque(java.util.List<ManeuverMixer.Geometry> geo,
                                     dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel,
                                     double[][] forces) {
        org.joml.Vector3d torque = computeAttitudeTorque(subLevel);
        if (torque.lengthSquared() < 1.0e-12) {
            return;
        }

        
        int n = geo.size();
        double[] lift = new double[n];
        int liftCount = 0;
        for (int i = 0; i < n; i++) {
            double[] nrm = geo.get(i).normal();
            double len = Math.sqrt(nrm[0] * nrm[0] + nrm[1] * nrm[1] + nrm[2] * nrm[2]);
            if (len > 1.0e-9 && Math.abs(nrm[1] / len) > 0.7) {
                lift[i] = 1.0;
                liftCount++;
            }
        }
        if (liftCount < 2) {
            return;   
        }

        
        
        
        double[] delta = new double[n];
        for (int i = 0; i < n; i++) {
            if (lift[i] < 0.5) {
                continue;
            }
            double[] off = geo.get(i).offset();
            
            double roll = torque.z * (off[0]);
            
            double pitch = -torque.x * (off[2]);
            delta[i] = (roll + pitch);
        }

        
        double sum = 0;
        for (int i = 0; i < n; i++) {
            sum += delta[i];
        }
        double mean = sum / Math.max(1, liftCount);
        boolean wroteDiff = false;   
        for (int i = 0; i < n; i++) {
            if (lift[i] < 0.5) {
                continue;
            }
            double d = delta[i] - mean;
            
            double max = geo.get(i).maxThrust() * 0.5;
            d = Math.max(-max, Math.min(max, d));
            if (!Double.isFinite(d)) {
                continue;
            }
            double[] f = forces[i];
            double[] nrm = geo.get(i).normal();
            double len = Math.sqrt(nrm[0] * nrm[0] + nrm[1] * nrm[1] + nrm[2] * nrm[2]);
            if (len < 1.0e-9) {
                continue;
            }
            if (Double.isFinite(d) && d != 0.0) {
                wroteDiff = true;   
                                    
            }
            f[0] += nrm[0] / len * d;
            f[1] += nrm[1] / len * d;
            f[2] += nrm[2] / len * d;
        }
        if (wroteDiff) {
            lastAttTorqueWritten = true;   
        }
    }

    






    private void holdTick(Level level, ThrustSink sink,
                          dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel,
                          double requiredLift) {
        if (requiredLift <= 1.0e-9) {
            
            
            
            String rb = "(未执行)";
            boolean zeroVerified = false;
            try {
                ThrustSink.ClearVerify cv = sink.clearAndVerifyZeroed();
                zeroVerified = cv != null && cv.allZeroed();
                rb = cv == null ? "(无结果)" : cv.describe();
            } catch (RuntimeException e) {
                rb = "清零验证抛异常:" + e.getClass().getSimpleName();
            }
            lastActive.clear();
            lastForces.clear();
            
            if (zeroLiftLogCounter++ % 40 == 0) {
                if (!zeroVerified) {
                    com.helicopter.firecontrol.HelicopterFireControl.LOGGER.warn(
                            "[火控] ★零升力路径清零未通过验证，仍在继续尝试 {}", rb);
                } else {
                    com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                            "[火控] 零升力·已清零并验证为 0 {}", rb);
                }
            }
            return;
        }
        
        java.util.List<ManeuverMixer.Geometry> geo = geometries();
        
        refreshProfilesIfChanged(geo);
        
        
        LiftInput li = readLiftInput(subLevel, level);
        if (li == null) {
            failClosed(sink, subLevel, "悬停补重力时质量/重力无效");
            return;
        }
        ManeuverMixer.Output out = ManeuverMixer.resolve(
                geo, profiles, ManeuverMixer.Inputs.idle(),
                li.mass(), li.gravityMagnitude(), mixer);
        mixerWarning = out.warning();

        dispatch(sink, subLevel, out.forces(), "悬停");
    }

    














    private void dispatch(ThrustSink sink,
                          dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel,
                          double[][] forces, String phase) {
        
        
        
        
        
        
        
        
        
        
        
        
        
        if (allTargetsUseSpeedControl()) {
            return;
        }

        
        
        
        
        
        
        if (!PhysicsGuard.allowsForce()) {
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            try {
                sink.cutAll();
            } catch (RuntimeException e) {
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER
                        .error("[火控] ★★ off cutAll 失败：{}", e.toString());
            }
            
            boolean zeroVerified = false;
            ThrustSink.ClearVerify cv = null;
            try {
                cv = sink.clearAndVerifyZeroed();
                zeroVerified = cv != null && cv.allZeroed();
            } catch (RuntimeException e) {
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER
                        .error("[火控] ★★ off 清零验证抛异常：{}", e.toString());
            }
            lastActive.clear();
            lastForces.clear();

            offCutTicks++;
            if (offCutTicks <= 3 || offCutTicks % 40 == 0) {
                String rb;
                if (cv != null) {
                    rb = cv.describe();
                } else {
                    rb = "(无结果)";
                }
                logDispatch(sink, phase + "·切断" + (zeroVerified ? "[VERIFIED_ZERO]" : "[未验证]")
                        + " 读回=" + rb, new double[0][3]);
            }
            return;
        }
        offCutTicks = 0;
        failedClosedLogged = false;   

        
        
        if (forces == null) {
            return;
        }

        
        PhysicsGuard.applyMode(forces);

        
        for (double[] f : forces) {
            if (f == null || f.length < 3) {
                continue;
            }
            if (!Double.isFinite(f[0]) || !Double.isFinite(f[1]) || !Double.isFinite(f[2])) {
                f[0] = 0.0;
                f[1] = 0.0;
                f[2] = 0.0;
            }
        }

        
        lastDispatchLoop = true;   
        lastActive.clear();
        lastForces.clear();
        for (int i = 0; i < forces.length; i++) {
            BlockPos pos = thrusters.get(i).pos();
            double[] f = forces[i];
            sink.apply(pos, f, subLevel);
            lastActive.add(pos);
            lastForces.add(f);
        }

        logDispatch(sink, phase, forces);
    }

    
    private long lastForceLogTick = Long.MIN_VALUE;
    private int dispatchLogCount = 0;

    





    private void logDispatch(ThrustSink sink, String phase, double[][] forces) {
        Level lvl = controller.getLevel();
        long now = lvl == null ? 0L : lvl.getGameTime();
        if (lastForceLogTick != Long.MIN_VALUE && now - lastForceLogTick < 20) {
            return;
        }
        lastForceLogTick = now;
        dispatchLogCount++;

        StringBuilder sb = new StringBuilder();
        sb.append("[施力] ").append(phase)
                .append(" 模式=").append(PhysicsGuard.describe())
                .append(" 桨数=").append(forces.length);
        for (int i = 0; i < forces.length; i++) {
            Thruster t = i < thrusters.size() ? thrusters.get(i) : null;
            double mag = forces[i] == null ? 0.0 : Math.sqrt(
                    forces[i][0] * forces[i][0]
                            + forces[i][1] * forces[i][1]
                            + forces[i][2] * forces[i][2]);
            sb.append("\n    #").append(i).append(" mag=").append(fmt(mag));
            if (forces[i] != null && forces[i].length >= 3) {
                sb.append(" vec=(").append(fmt(forces[i][0])).append(",")
                        .append(fmt(forces[i][1])).append(",")
                        .append(fmt(forces[i][2])).append(")");
            }
            if (t != null) {
                sb.append(" maxThrust=").append(fmt(t.maxThrust()));
            }
            
            
            
            try {
                if (i < thrusters.size()) {
                    String dbg = sink.debugState(thrusters.get(i).pos());
                    if (dbg != null && !dbg.isEmpty()) {
                        sb.append(" ").append(dbg);
                    }
                }
            } catch (Throwable ignored) {
                
            }
        }
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(sb.toString());
    }

    
    
    private int offCutTicks = 0;

    private static String fmt(double v) {
        if (!Double.isFinite(v)) {
            return String.valueOf(v);
        }
        return String.format(java.util.Locale.ROOT, "%.2f", v);
    }

    
    
    
    
    

    
    private final List<double[]> lastForces = new ArrayList<>();

    




    public List<double[]> thrusterForces() {
        return new ArrayList<>(lastForces);
    }

    






















    private Vector3d computeAttitudeTorque(dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel) {
        if (subLevel == null) {
            return new Vector3d();
        }

        try {
            
            org.joml.Quaterniond current = new org.joml.Quaterniond(
                    subLevel.logicalPose().orientation());
            Vector3d angularVelocity = new Vector3d(subLevel.latestAngularVelocity);

            
            
            if (!Double.isFinite(angularVelocity.x)
                    || !Double.isFinite(angularVelocity.y)
                    || !Double.isFinite(angularVelocity.z)) {
                return new Vector3d();
            }

            
            org.joml.Quaterniond error = new org.joml.Quaterniond(currentTarget)
                    .mul(current.conjugate());

            
            if (error.w < 0.0) {
                error.x = -error.x;
                error.y = -error.y;
                error.z = -error.z;
                error.w = -error.w;
            }

            
            double w = Math.max(-1.0, Math.min(1.0, error.w));
            double angle = 2.0 * Math.acos(w);
            Vector3d rotErrorWorld;
            double sinHalf = Math.sqrt(Math.max(0.0, 1.0 - w * w));
            if (sinHalf < 1.0e-6 || angle < 1.0e-6) {
                
                rotErrorWorld = new Vector3d();
            } else {
                rotErrorWorld = new Vector3d(
                        error.x / sinHalf,
                        error.y / sinHalf,
                        error.z / sinHalf
                ).mul(angle);
            }

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            double tiltErrDeg = 0.0;
            double returnExtraKd = 0.0;
            if (RETURN_DAMPING > 0.0) {
                tiltErrDeg = Math.toDegrees(Math.sqrt(
                        rotErrorWorld.x * rotErrorWorld.x + rotErrorWorld.z * rotErrorWorld.z));
                if (tiltErrDeg < RETURN_ENTRY_ERR_DEG) {
                    
                    double closeness = 1.0 - tiltErrDeg / RETURN_ENTRY_ERR_DEG;
                    returnExtraKd = RETURN_DAMPING * RETURN_DAMPING_FULL_SCALE
                            * ATTITUDE_KD * closeness;
                }
            }

            
            Vector3d torque = new Vector3d(
                    ATTITUDE_KP * rotErrorWorld.x - ATTITUDE_KD * angularVelocity.x,
                    ATTITUDE_KP * rotErrorWorld.y - ATTITUDE_KD * angularVelocity.y,
                    ATTITUDE_KP * rotErrorWorld.z - ATTITUDE_KD * angularVelocity.z
            );

            
            if (returnExtraKd > 0.0) {
                double brakeX = -returnExtraKd * angularVelocity.x;
                double brakeZ = -returnExtraKd * angularVelocity.z;
                torque.x += brakeX;
                torque.z += brakeZ;

                double angVelDeg = Math.toDegrees(Math.sqrt(
                        angularVelocity.x * angularVelocity.x
                                + angularVelocity.z * angularVelocity.z));
                if (angVelDeg > RETURN_LOG_MIN_ANGVEL_DEG
                        && returnBrakeLogTicks++ % RETURN_LOG_EVERY_TICKS == 0L) {
                    com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                            "[姿态] 惯性反刹 误差={}° 角速度={}°/s 修正={}",
                            String.format(java.util.Locale.ROOT, "%.1f", tiltErrDeg),
                            String.format(java.util.Locale.ROOT, "%.1f", angVelDeg),
                            String.format(java.util.Locale.ROOT, "%.2f",
                                    Math.sqrt(brakeX * brakeX + brakeZ * brakeZ)));
                }
            }

            
            double limit = attitudeTorqueLimit(subLevel);
            double mag = torque.length();
            if (!Double.isFinite(mag)) {
                return new Vector3d();
            }
            if (mag > limit) {
                torque.mul(limit / mag);
            }
            return torque;

        } catch (Throwable t) {
            
            
            com.helicopter.firecontrol.ControlFailureLog.warn(
                    "姿态力矩 FlightRuntime.computeAttitudeTorque（本 tick 退化为无力矩，推力不受影响）", t);
            return new Vector3d();
        }
    }

    





    private static final double MAX_ANGULAR_ACCEL = 1.5;

    










    private static double attitudeTorqueLimit(dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel) {
        try {
            var massData = subLevel.getMassTracker();
            if (massData != null) {
                var inertia = massData.getInertiaTensor();
                if (inertia != null) {
                    
                    double ixx = inertia.m00();
                    double iyy = inertia.m11();
                    double izz = inertia.m22();
                    double maxInertia = Math.max(ixx, Math.max(iyy, izz));
                    if (Double.isFinite(maxInertia) && maxInertia > 1.0e-6) {
                        double limit = maxInertia * MAX_ANGULAR_ACCEL;
                        
                        return Math.max(1.0, Math.min(limit, MAX_ATTITUDE_TORQUE));
                    }
                }
            }
        } catch (Throwable ignored) {
            
        }
        return MAX_ATTITUDE_TORQUE;
    }

    





    















    private boolean needRebuild(Level level, dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel) {
        long sig = 17L;
        for (BindTarget t : controller.getBindings()) {
            sig = sig * 31 + t.pos().asLong();
            sig = sig * 31 + (t.thrustAxis() == null ? 0 : t.thrustAxis().ordinal() + 1);
            if (level.isLoaded(t.pos())) {
                
                sig = sig * 31 + level.getBlockState(t.pos()).hashCode();
            } else {
                sig = sig * 31 - 1;   
            }
        }
        
        long slId = -1L;
        try {
            if (subLevel != null && subLevel.getUniqueId() != null) {
                slId = subLevel.getUniqueId().getMostSignificantBits();
            }
        } catch (Throwable ignored) {
            
        }
        sig = sig * 31 + slId;

        if (sig == lastThrusterSignature) {
            return false;
        }
        lastThrusterSignature = sig;
        return true;
    }

    
    private long lastThrusterSignature = Long.MIN_VALUE;

    private void rebuildThrusters(Level level, ThrustSink sink, dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel) {
        thrusters.clear();

        BlockPos self = controller.getBlockPos();
        for (BindTarget target : controller.getBindings()) {
            BindTarget.Kind kind = target.kind();
            
            if (!BindTarget.isThrusterKind(kind)) {
                continue;
            }

            
            if (!level.isLoaded(target.pos())) {
                continue;
            }
            BlockState state = level.getBlockState(target.pos());
            if (state.isAir()) {
                continue;
            }

            
            
            
            
            
            
            if (!sink.canDrive(target.pos())) {
                continue;
            }

            
            double[] params = sink.readThrusterParams(target.pos());

            
            
            
            
            
            
            double ox;
            double oy;
            double oz;
            double[] bc = com.helicopter.firecontrol.control.BalanceCenter.get(subLevel);
            if (bc != null && bc.length >= 3) {
                ox = target.pos().getX() + 0.5 - bc[0];
                oy = target.pos().getY() + 0.5 - bc[1];
                oz = target.pos().getZ() + 0.5 - bc[2];
            } else if (params != null && params.length >= 5
                    && (params[2] != 0.0 || params[3] != 0.0 || params[4] != 0.0)) {
                ox = params[2];
                oy = params[3];
                oz = params[4];
            } else {
                double comX = 0.0, comY = 0.0, comZ = 0.0;
                try {
                    var massData = subLevel != null ? subLevel.getMassTracker() : null;
                    var com = massData != null ? massData.getCenterOfMass() : null;
                    if (com != null) {
                        comX = com.x();
                        comY = com.y();
                        comZ = com.z();
                    }
                } catch (Throwable ignored) {
                    
                    com.helicopter.firecontrol.ControlFailureLog.warn(
                            "力臂计算 FlightRuntime.rebuildThrusters 读质心失败（offset 退化为方块坐标）", ignored);
                }
                
                ox = target.pos().getX() + 0.5 - comX;
                oy = target.pos().getY() + 0.5 - comY;
                oz = target.pos().getZ() + 0.5 - comZ;
            }

            
            
            
            
            
            
            double maxThrust;
            double halfAngle;
            if (params != null && params.length >= 2) {
                maxThrust = params[0];
                halfAngle = params[1];
            } else {
                maxThrust = defaultMaxThrust(kind);
                halfAngle = defaultHalfAngle(kind);
            }

            
            
            
            
            
            
            
            
            
            
            double[] normal;
            if (params != null && params.length >= 8
                    && (params[5] != 0 || params[6] != 0 || params[7] != 0)) {
                normal = new double[]{params[5], params[6], params[7]};
            } else {
                var dir = BindTarget.readDirection(state);
                normal = new double[]{dir.getStepX(), dir.getStepY(), dir.getStepZ()};
            }

            
            
            BindTarget.ThrustAxis axis = target.resolvedThrustAxis();

            thrusters.add(new Thruster(
                    target.pos(),
                    new double[]{ox, oy, oz},
                    normal,
                    maxThrust,
                    halfAngle,
                    axis
            ));
        }

        hasThrusters = !thrusters.isEmpty();

        
        
        
        updateBalanceDiagnosis(subLevel);
    }

    








    private static double defaultMaxThrust(BindTarget.Kind kind) {
        return switch (kind) {
            case PROPELLER_UP, PROPELLER_TILTED -> 60.0;   
            case GYROSCOPE -> 120.0;                        
            case HOT_AIR -> 150.0;                          
            case STEAM_VENT -> 120.0;                       
            case RCS_THRUSTER -> 40.0;                      
            case SWIVEL_BEARING -> 100.0;                   
            case THRUSTER -> 100.0;                         
            default -> 0.0;
        };
    }

    




    private static double defaultHalfAngle(BindTarget.Kind kind) {
        return switch (kind) {
            case HOT_AIR, STEAM_VENT -> 35.0;   
            case RCS_THRUSTER -> 25.0;          
            default -> 15.0;                    
        };
    }

    







    private void updateBalanceDiagnosis(dev.ryanhcode.sable.sublevel.ServerSubLevel subLevel) {
        if (thrusters.isEmpty()) {
            balance = new BalanceDiagnostics.Diagnosis(
                    BalanceDiagnostics.Status.NO_THRUSTERS, 0.0, new Vector3d(), "");
            return;
        }

        
        java.util.List<Vector3d> positions = new ArrayList<>(thrusters.size());
        for (Thruster t : thrusters) {
            positions.add(new Vector3d(
                    t.pos().getX() + 0.5,
                    t.pos().getY() + 0.5,
                    t.pos().getZ() + 0.5));
        }

        
        Vector3d com = null;
        try {
            var massData = subLevel != null ? subLevel.getMassTracker() : null;
            var c = massData != null ? massData.getCenterOfMass() : null;
            if (c != null) {
                com = new Vector3d(c.x(), c.y(), c.z());
            }
        } catch (Throwable ignored) {
            
        }
        if (com == null) {
            com = new Vector3d();
            for (Vector3d p : positions) {
                com.add(p);
            }
            com.div(positions.size());
        }

        balance = BalanceDiagnostics.evaluate(positions, com);
    }

    
    public BalanceDiagnostics.Diagnosis balanceDiagnosis() {
        return balance;
    }
}
