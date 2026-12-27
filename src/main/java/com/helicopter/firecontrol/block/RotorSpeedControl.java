package com.helicopter.firecontrol.block;

import com.helicopter.firecontrol.control.RotorSourceChain;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.speedController.SpeedControllerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;


















































public final class RotorSpeedControl {

    





































    public static final boolean WRITE_ON_NETWORK_SOURCE = true;

    










    public static final float ROTOR_IDLE_FLOOR = 0.06f;
    





    public static final boolean ENABLE_R18G_VIRTUAL_TAIL = true;
    
    public static final double TAIL_ANIM_COEFF = 0.25;

    
    private static final Map<Long, Float> SOURCE_BASE = new ConcurrentHashMap<>();
    
    private static final Map<Long, Float> SOURCE_DIR = new ConcurrentHashMap<>();
    
    private static final Map<Long, Float> SOURCE_NATURAL_DIR_LIFT = new ConcurrentHashMap<>();
    private static final Map<Long, Float> SOURCE_NATURAL_DIR_YAW = new ConcurrentHashMap<>();
    


    private static final Map<Long, Float> ORIGINAL_DIR = new ConcurrentHashMap<>();
    private static final Map<Long, Float> ORIGINAL_BASE = new ConcurrentHashMap<>();
    private static final Map<Long, Long> ORIGINAL_ROOT_POS = new ConcurrentHashMap<>();
    
    private static long lastSharedThrustLogMs = 0L;
    private static long lastIndependentNetLogMs = 0L;
    private static long lastUnknownNetLogMs = 0L;
    
    private static long lastScaleDbgMs = 0L;
    private static long lastTailDbgMs = 0L;
    private static long lastTailVirtLogMs = 0L;
    private static long lastTailVirtSharedLogMs = 0L;
    private static final Map<Long, java.lang.ref.WeakReference<BlockEntity>> ORIGINAL_ENTITY = new ConcurrentHashMap<>();
    
    private static final Map<Long, Long> SOURCE_LAST_TICK = new ConcurrentHashMap<>();
    
    private static final Map<Long, Float> SOURCE_LAST_TARGET = new ConcurrentHashMap<>();
    
    private static final Map<Object, Long> ROTOR_SOURCE = new ConcurrentHashMap<>();
    




    private static final Map<Long, java.lang.ref.WeakReference<BlockEntity>> SOURCE_ENTITY = new ConcurrentHashMap<>();
    
    private static final Map<Object, Boolean> REVERSE_STATE = new ConcurrentHashMap<>();

    





    private static long lastSourceLogMillis = 0L;
    
    private static float lastSourceLogValue = Float.NaN;

    






    private static final Map<Object, Float> BASELINE = new ConcurrentHashMap<>();
    
    private static final Map<Object, Float> LAST_TARGET = new ConcurrentHashMap<>();

    



    private static final Map<Object, String> BASELINE_SOURCE = new ConcurrentHashMap<>();

    
    private static long lastBaselineRaiseLogMillis = 0L;

    








    private static final Map<Object, Double> LAST_APPLIED_P = new ConcurrentHashMap<>();

    
    private static final Map<Object, Integer> fightCount = new ConcurrentHashMap<>();

    
    private static final java.util.Set<Object> lastWritten =
            java.util.Collections.newSetFromMap(new ConcurrentHashMap<>());

    private RotorSpeedControl() {
    }

    







    public static void captureBaseline(@Nullable BlockEntity be, boolean force) {
        if (!(be instanceof KineticBlockEntity kinetic)) {
            return;
        }
        Object key = keyOf(be);
        if (!force && BASELINE.containsKey(key)) {
            return;
        }
        
        
        float current = Math.abs(kinetic.getTheoreticalSpeed());
        if (!Float.isFinite(current) || current <= 1.0e-4f) {
            return;
        }
        Float old = BASELINE.get(key);
        
        
        if (old != null && current <= old + 1.0e-4f) {
            return;
        }
        BASELINE.put(key, current);
        BASELINE_SOURCE.put(key, "抓取");
        if (old != null) {
            logBaselineRaised(kinetic, old, current, "抓取（强制）");
        }
    }

    




    public static void refreshBaseline(@Nullable BlockEntity be) {
        captureBaseline(be, true);
    }

    





    public static void apply(@Nullable BlockEntity be, double percent) {
        apply(be, percent, null);
    }

    
    public static void apply(@Nullable BlockEntity be, double percent, @Nullable UUID controllerId) {
        if (!(be instanceof KineticBlockEntity kinetic)) {
            return;
        }
        try {
            Object key = keyOf(be);
            double p = RotorState.clamp(percent);
            Level level = kinetic.getLevel();
            if (level == null || level.isClientSide) {
                return;
            }
            
            setThrustScale(be, 0.0, controllerId);
            RotorTopology.RotorPlan plan = RotorTopology.planFor(kinetic);
            if (plan == null) {
                return;   
            }
            switch (plan.verdict) {
                case ISOLATED -> {
                    if (kinetic.source != null || kinetic.network != null) {
                        logTopoSkipThrottled(kinetic, "lift", plan, p);
                        return;
                    }
                    setThrustScale(be, 1.0, controllerId);   
                    applyIsolatedLift(kinetic, key, p);
                }
                case LIFT_OK -> {
                    ApplyResult ar = applyOnNetworkSource(kinetic, key, p, plan.rootKey, true, controllerId);
                    if (ar == ApplyResult.SAFE_DISABLED || ar == ApplyResult.REJECTED) {
                        setThrustScale(be, 0.0, controllerId);
                        logSkipTerminalThrottled(kinetic, p);
                    }
                }
                default -> {
                    setThrustScale(be, 0.0, controllerId);
                    logTopoSkipThrottled(kinetic, "lift", plan, p);
                }
            }
        } catch (Throwable ignored) {
            
        }
    }

    



    private static void applyIsolatedLift(KineticBlockEntity kinetic, Object key, double p) {
        try {
            Float base = BASELINE.get(key);
            if (base == null) {
                base = resolveBaseline(kinetic);
                if (base == null) {
                    return;
                }
                BASELINE.put(key, base);
                BASELINE_SOURCE.put(key, "首次");
            } else {
                base = raiseBaselineIfCleaner(kinetic, key, base, true);
            }
            float b = Math.abs(base);
            if (!(b > 1.0e-4f)) {
                return;
            }
            float idle = Math.min(b, Math.max(Math.min(1.5f, b), b * ROTOR_IDLE_FLOOR));
            float pp = (float) Math.max(0.0, Math.min(1.0, p));
            float target = Math.max(idle, Math.min(b, b * pp));   
            float current = kinetic.getTheoreticalSpeed();
            if (!Float.isFinite(current)) {
                return;
            }
            float deadband = Math.max(0.05f, b * 0.002f);
            if (Math.abs(target - current) <= deadband) {
                return;
            }
            float step = Math.max(2.0f, b * 0.04f);
            float write = target > current ? Math.min(target, current + step) : Math.max(target, current - step);
            if (!Float.isFinite(write) || write <= 0.0f || write > b + 1.0e-3f) {
                return;
            }
            kinetic.setSpeed(write);
            logIsolatedThrottled(true, b, current, write, pp, false);
        } catch (Throwable ignored) {
        }
    }

    



    private static void applyIsolatedSide(KineticBlockEntity kinetic, Object key, double c) {
        try {
            Float base = BASELINE.get(key);
            if (base == null) {
                base = resolveBaseline(kinetic);
                if (base == null) {
                    return;
                }
                BASELINE.put(key, base);
                BASELINE_SOURCE.put(key, "首次");
            } else {
                base = raiseBaselineIfCleaner(kinetic, key, base, true);
            }
            float b = Math.abs(base);
            if (!(b > 1.0e-4f)) {
                return;
            }
            float idle = Math.min(b, Math.max(Math.min(1.5f, b), b * ROTOR_IDLE_FLOOR));
            float targetMag = Math.max(idle, Math.min(b, b * (float) Math.min(1.0, Math.abs(c))));
            float wantSign = c < 0.0 ? -1.0f : 1.0f;
            float current = kinetic.getTheoreticalSpeed();
            if (!Float.isFinite(current)) {
                return;
            }
            boolean prevRev = Boolean.TRUE.equals(REVERSE_STATE.get(key));
            RotorSourceChain.SignedStep st = RotorSourceChain.signedNext(current, b, idle, targetMag, wantSign,
                    Math.max(2.0f, b * 0.04f), Math.max(6.0f, b * 0.15f), prevRev);
            if (!Float.isFinite(st.write) || st.write == 0.0f || Math.abs(st.write) > b + 1.0e-3f) {
                return;
            }
            float deadband = Math.max(0.05f, b * 0.002f);
            if (!st.flip && Math.abs(st.write - current) <= deadband) {
                
                if (!st.reversing) {
                    REVERSE_STATE.remove(key);
                }
                return;
            }
            try {
                kinetic.setSpeed(st.write);
            } catch (Throwable tw) {
                return;   
            }
            REVERSE_STATE.put(key, st.reversing);
            logIsolatedThrottled(false, b, current, st.write, c, st.flip);
        } catch (Throwable ignored) {
        }
    }

    
























    public static void applySigned(@Nullable BlockEntity be, double coefficient) {
        applySigned(be, coefficient, null);
    }

    
    public static void applySigned(@Nullable BlockEntity be, double coefficient, @Nullable UUID controllerId) {
        if (!(be instanceof KineticBlockEntity kinetic)) {
            return;
        }
        try {
            Object key = keyOf(be);
            double c = RotorState.clampSigned(coefficient);
            Level level = kinetic.getLevel();
            if (level == null || level.isClientSide) {
                return;
            }
            
            setThrustScale(be, 0.0, controllerId);
            setVirtualTail(be, 0.0, false, controllerId);   
            RotorTopology.RotorPlan plan = RotorTopology.planFor(kinetic);
            if (plan == null) {
                return;   
            }
            switch (plan.verdict) {
                case ISOLATED -> {
                    if (kinetic.source != null || kinetic.network != null) {
                        logTopoSkipThrottled(kinetic, "side", plan, c);
                        return;
                    }
                    setThrustScale(be, 1.0, controllerId);
                    applyIsolatedSide(kinetic, key, c);
                }
                case SIDE_EXCLUSIVE -> {
                    if (ENABLE_R18G_VIRTUAL_TAIL) {
                        ApplyResult ar = applyOnNetworkSource(kinetic, key, TAIL_ANIM_COEFF, plan.rootKey, false, controllerId);
                        if (ar == ApplyResult.SOURCE_APPLIED || ar == ApplyResult.THRUST_SCALE_APPLIED) {
                            setVirtualTail(be, c, true, controllerId);
                            setThrustScale(be, 1.0, controllerId);
                            logTailVirtualThrottled(kinetic, c, ar);
                        } else {
                            setVirtualTail(be, 0.0, false, controllerId);
                            setThrustScale(be, 0.0, controllerId);
                            logSkipTerminalThrottled(kinetic, c);
                        }
                    } else {
                        ApplyResult ar = applyOnNetworkSource(kinetic, key, c, plan.rootKey, false, controllerId);
                        if (ar == ApplyResult.SAFE_DISABLED || ar == ApplyResult.REJECTED) {
                            setThrustScale(be, 0.0, controllerId);
                            logSkipTerminalThrottled(kinetic, c);
                        }
                    }
                }
                case SIDE_BLOCKED -> {
                    
                    
                    if (ENABLE_R18G_VIRTUAL_TAIL
                            && be instanceof HfcPropellerBearingBlockEntity
                            && RotorTopology.virtualTailWritable(kinetic, plan, controllerId)) {
                        setVirtualTail(be, c, true, controllerId);
                        setThrustScale(be, 0.0, controllerId);
                        logTailVirtualSharedThrottled(kinetic, c, plan, controllerId);
                    } else {
                        setThrustScale(be, 0.0, controllerId);
                        logTopoSkipThrottled(kinetic, "side", plan, c);
                    }
                }
                default -> {
                    setThrustScale(be, 0.0, controllerId);
                    logTopoSkipThrottled(kinetic, "side", plan, c);
                }
            }
        } catch (Throwable ignored) {
            
        }
    }

    private static long lastSignedLogMillis = 0L;

    private static void logSignedThrottled(float base, float current, float target, double c) {
        long now = System.currentTimeMillis();
        if (now - lastSignedLogMillis < 1500L) {
            return;
        }
        lastSignedLogMillis = now;
        float idle = Math.min(Math.abs(base), Math.max(1.5f, Math.abs(base) * ROTOR_IDLE_FLOOR));
        String dir = target > 0.01f
                ? (Math.abs(target) <= idle + 1.0e-3f ? "怠速" : "正转")
                : (target < -0.01f
                        ? (Math.abs(target) <= idle + 1.0e-3f ? "怠速" : "反转")
                        : "怠速");
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[侧推] {} 基准={} 当前={} -> 写入={} (系数={})",
                dir,
                String.format(java.util.Locale.ROOT, "%.1f", base),
                String.format(java.util.Locale.ROOT, "%.1f", current),
                String.format(java.util.Locale.ROOT, "%.1f", target),
                String.format(java.util.Locale.ROOT, "%.2f", c));
    }

    






























    









    
    private enum NetKind { INDEPENDENT, SHARED, UNKNOWN }

    
    private enum ApplyResult { SOURCE_APPLIED, THRUST_SCALE_APPLIED, SAFE_DISABLED, REJECTED }

    



    private static void setThrustScale(BlockEntity be, double scale, @Nullable UUID controllerId) {
        try {
            UUID id = controllerId;
            String bound = "?";
            if (be instanceof HfcPropellerBearingBlockEntity p) {
                if (id == null) {
                    id = p.boundController();
                }
                bound = p.boundController() == null ? "null" : p.boundController().toString().substring(0, 8);
                if (id != null) {
                    p.pushThrustScale(id, scale);
                }
            } else if (be instanceof HfcGyroBearingBlockEntity g) {
                if (id == null) {
                    id = g.boundController();
                }
                bound = g.boundController() == null ? "null" : g.boundController().toString().substring(0, 8);
                if (id != null) {
                    g.pushThrustScale(id, scale);
                }
            }
            long now = System.currentTimeMillis();
            if (now - lastScaleDbgMs >= 1000L && be.getLevel() != null && !be.getLevel().isClientSide) {
                lastScaleDbgMs = now;
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                        "[R18-F] scaleReq 桨={}@{} reqController={} bound={} scale={}",
                        be.getClass().getSimpleName(), be.getBlockPos().toShortString(),
                        controllerId == null ? "null" : controllerId.toString().substring(0, 8),
                        bound, String.format(java.util.Locale.ROOT, "%.3f", scale));
            }
        } catch (Throwable ignored) {
        }
    }

    




    private static NetKind classifyNetwork(BlockEntity rootBe) {
        try {
            if (!(rootBe instanceof KineticBlockEntity rk) || !rk.hasNetwork()) {
                return NetKind.UNKNOWN;
            }
            KineticNetwork net = rk.getOrCreateNetwork();
            if (net == null || net.members == null || net.members.isEmpty()) {
                return NetKind.UNKNOWN;
            }
            int hfc = 0, other = 0;
            for (KineticBlockEntity m : net.members.keySet()) {
                if (m == null || m == rootBe) {
                    continue;
                }
                if (m instanceof HfcPropellerBearingBlockEntity || m instanceof HfcGyroBearingBlockEntity) {
                    hfc++;
                } else {
                    other++;
                }
            }
            if (other > 0) {
                return NetKind.SHARED;
            }
            return hfc > 0 ? NetKind.INDEPENDENT : NetKind.UNKNOWN;
        } catch (Throwable t) {
            return NetKind.UNKNOWN;
        }
    }

    private static void logIndependentNetThrottled(KineticBlockEntity rotor, BlockEntity rootBe,
                                                   long rootKey, boolean liftSide) {
        long now = System.currentTimeMillis();
        if (now - lastIndependentNetLogMs < 5000L) {
            return;
        }
        lastIndependentNetLogMs = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[转速控制] 独立网络→源调速 桨={} 侧={} root={}@{} 源写入=是 推力缩放=1",
                rotor.getClass().getSimpleName(), liftSide ? "lift" : "tail",
                rootBe.getClass().getSimpleName(), BlockPos.of(rootKey).toShortString());
    }

    
    private static void setVirtualTail(BlockEntity be, double coeff, boolean active, @Nullable UUID controllerId) {
        try {
            if (be instanceof HfcPropellerBearingBlockEntity p) {
                UUID id = controllerId;
                if (id == null) {
                    id = p.boundController();
                }
                if (id != null) {
                    p.pushVirtualTail(id, coeff, active);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void logTailVirtualSharedThrottled(KineticBlockEntity rotor, double coeff,
                                                      RotorTopology.RotorPlan plan,
                                                      @Nullable UUID controllerId) {
        long now = System.currentTimeMillis();
        if (now - lastTailVirtSharedLogMs < 1000L) {
            return;
        }
        lastTailVirtSharedLogMs = now;
        String ctrl = controllerId == null ? "-" : controllerId.toString();
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[R18-G] tailVirtual coeff={} nominal={} animCoeff={} result=SHARED_VIRTUAL_NO_SOURCE "
                        + "sourceWrite=否 anim64=否 sourceRPM={} virtual=true root={} controller={}",
                String.format(java.util.Locale.ROOT, "%.3f", coeff),
                String.format(java.util.Locale.ROOT, "%.1f", HfcPropellerBearingBlockEntity.TAIL_VIRTUAL_NOMINAL_THRUST),
                String.format(java.util.Locale.ROOT, "%.3f", TAIL_ANIM_COEFF),
                String.format(java.util.Locale.ROOT, "%.1f", rotor.getTheoreticalSpeed()),
                BlockPos.of(plan.rootKey).toShortString(),
                ctrl.substring(0, Math.min(8, ctrl.length())));
    }

    private static void logTailVirtualThrottled(KineticBlockEntity rotor, double coeff, ApplyResult ar) {
        long now = System.currentTimeMillis();
        if (now - lastTailVirtLogMs < 1000L) {
            return;
        }
        lastTailVirtLogMs = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[R18-G] tailVirtual coeff={} nominal={} animCoeff={} result={} sourceRPM={} virtual=true",
                String.format(java.util.Locale.ROOT, "%.3f", coeff),
                String.format(java.util.Locale.ROOT, "%.1f", HfcPropellerBearingBlockEntity.TAIL_VIRTUAL_NOMINAL_THRUST),
                String.format(java.util.Locale.ROOT, "%.3f", TAIL_ANIM_COEFF),
                ar, String.format(java.util.Locale.ROOT, "%.1f", rotor.getTheoreticalSpeed()));
    }

    private static void logSharedThrustThrottled(KineticBlockEntity rotor, BlockEntity rootBe,
                                                 long rootKey, double coeff, boolean liftSide) {
        long now = System.currentTimeMillis();
        if (now - lastSharedThrustLogMs < 1000L) {
            return;
        }
        lastSharedThrustLogMs = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[转速控制] 共享网络→旋翼推力控制 桨={} 侧={} root={}@{} 系数={} 模式=不写源/传动原速 源写入=否",
                rotor.getClass().getSimpleName(),
                liftSide ? "lift" : "tail",
                rootBe.getClass().getSimpleName(), BlockPos.of(rootKey).toShortString(),
                String.format(java.util.Locale.ROOT, "%.2f", coeff));
    }

    private static void logUnknownNetThrottled(KineticBlockEntity rotor, BlockEntity rootBe,
                                               long rootKey, boolean liftSide) {
        long now = System.currentTimeMillis();
        if (now - lastUnknownNetLogMs < 1000L) {
            return;
        }
        lastUnknownNetLogMs = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[转速控制] 网络不可判定→不写源 桨={} 侧={} root={}@{} 源写入=否 推力缩放=0",
                rotor.getClass().getSimpleName(), liftSide ? "lift" : "tail",
                rootBe.getClass().getSimpleName(), BlockPos.of(rootKey).toShortString());
    }

    private static ApplyResult applyOnNetworkSource(KineticBlockEntity rotor, Object key, double coeff, long expectedRootKey, boolean liftSide, @Nullable UUID controllerId) {
        try {
            Level level = rotor.getLevel();
            if (!(level instanceof net.minecraft.server.level.ServerLevel) || level.isClientSide) {
                return ApplyResult.SAFE_DISABLED;
            }
            if (expectedRootKey == 0L) {
                return ApplyResult.SAFE_DISABLED;
            }
            
            RotorTopology.RootInfo ri = RotorTopology.resolveRoot(rotor);
            if (!ri.isResolved() || ri.rootKey != expectedRootKey || ri.rootBe == null) {
                return ApplyResult.SAFE_DISABLED;
            }
            BlockEntity rootBe = ri.rootBe;
            if (!(rootBe instanceof GeneratingKineticBlockEntity gen)) {
                return ApplyResult.SAFE_DISABLED;
            }
            long rootKey = ri.rootKey;
            
            
            
            NetKind netKind = classifyNetwork(rootBe);
            if (netKind == NetKind.SHARED) {
                setThrustScale(rotor, coeff, controllerId);
                logSharedThrustThrottled(rotor, rootBe, rootKey, coeff, liftSide);
                return ApplyResult.THRUST_SCALE_APPLIED;
            }
            if (netKind == NetKind.UNKNOWN) {
                setThrustScale(rotor, 0.0, controllerId);
                logUnknownNetThrottled(rotor, rootBe, rootKey, liftSide);
                return ApplyResult.SAFE_DISABLED;
            }
            setThrustScale(rotor, 1.0, controllerId);
            logIndependentNetThrottled(rotor, rootBe, rootKey, liftSide);
            float generated = gen.getGeneratedSpeed();
            float dir = Math.signum(generated);
            float observed = Math.abs(generated);
            if (!Float.isFinite(observed) || observed <= 1.0e-4f || dir == 0.0f) {
                return ApplyResult.SAFE_DISABLED;
            }
            
            
            Map<Long, Float> natMap = liftSide ? SOURCE_NATURAL_DIR_LIFT : SOURCE_NATURAL_DIR_YAW;
            Float knownNat = natMap.get(rootKey);
            Float lastTgtNat = SOURCE_LAST_TARGET.get(rootKey);
            float naturalDir = com.helicopter.firecontrol.control.RotorSourceChain.naturalDirectionStep(
                    knownNat == null ? 0.0f : knownNat,
                    lastTgtNat == null ? 0.0f : lastTgtNat,
                    dir, observed);
            if (!Float.isFinite(naturalDir) || naturalDir == 0.0f) {
                return ApplyResult.SAFE_DISABLED;
            }
            natMap.put(rootKey, naturalDir);
            float current = gen.getTheoreticalSpeed();
            if (!Float.isFinite(current) || Math.abs(current) < 1.0e-3f) {
                return ApplyResult.SAFE_DISABLED;   
            }
            
            java.lang.ref.WeakReference<BlockEntity> ref = SOURCE_ENTITY.get(rootKey);
            boolean sameEntity = ref != null && ref.get() == rootBe;
            if (!sameEntity) {
                
                
                if (!hasOtherControlledRotorOnRoot(rotor, rootKey, key)) {
                    SOURCE_BASE.remove(rootKey);
                    SOURCE_DIR.remove(rootKey);
                    SOURCE_LAST_TARGET.remove(rootKey);
                    SOURCE_NATURAL_DIR_LIFT.remove(rootKey);
                    SOURCE_NATURAL_DIR_YAW.remove(rootKey);
                    ORIGINAL_DIR.remove(rootKey);
                    ORIGINAL_BASE.remove(rootKey);
                    ORIGINAL_ROOT_POS.remove(rootKey);
                    ORIGINAL_ENTITY.remove(rootKey);
                }
                REVERSE_STATE.remove(key);   
            }
            
            Long prevRoot = ROTOR_SOURCE.get(key);
            if (prevRoot != null && prevRoot != rootKey) {
                REVERSE_STATE.remove(key);
            }
            float cachedBase = sameEntity ? SOURCE_BASE.getOrDefault(rootKey, 0.0f) : 0.0f;
            float srcBase = RotorSourceChain.raiseSourceBase(cachedBase, observed);
            if (!Float.isFinite(srcBase) || srcBase <= 1.0e-4f) {
                return ApplyResult.SAFE_DISABLED;
            }
            

            double magCoeff = Math.min(1.0, Math.abs(coeff));
            float idleMag = Math.min(srcBase, Math.max(Math.min(1.5f, srcBase), srcBase * ROTOR_IDLE_FLOOR));
            float targetMag = RotorSourceChain.scaleSourceSpeed(srcBase, magCoeff);
            if (!Float.isFinite(targetMag)) {
                return ApplyResult.SAFE_DISABLED;
            }
            targetMag = Math.max(idleMag, Math.min(srcBase, targetMag));
            float wantSign = coeff < 0.0 ? -1.0f : 1.0f;
            
            float wantWorldSign = com.helicopter.firecontrol.control.RotorSourceChain
                    .mappedWriteSign(naturalDir, wantSign);
            if (wantWorldSign == 0.0f) {
                return ApplyResult.SAFE_DISABLED;
            }

            boolean prevRev = Boolean.TRUE.equals(REVERSE_STATE.get(key));
            RotorSourceChain.SignedStep st = RotorSourceChain.signedNext(current, srcBase, idleMag, targetMag,
                    wantWorldSign, Math.max(2.0f, srcBase * 0.04f), Math.max(6.0f, srcBase * 0.15f), prevRev);
            float write = st.write;
            if (!Float.isFinite(write) || write == 0.0f || Math.abs(write) > srcBase + 1.0e-3f) {
                return ApplyResult.SAFE_DISABLED;
            }
            float deadband = Math.max(0.05f, srcBase * 0.002f);
            boolean needWrite = st.flip || Math.abs(write - current) > deadband;
            try {
                long dbgNow = System.currentTimeMillis();
                if (!liftSide && dbgNow - lastTailDbgMs >= 1000L) {
                    lastTailDbgMs = dbgNow;
                    com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                            "[R18-F] tail源 桨={} coeff={} current={} idle={} targetMag={} write={} needWrite={} reversing={}",
                            rotor.getClass().getSimpleName(),
                            String.format(java.util.Locale.ROOT, "%.3f", coeff),
                            String.format(java.util.Locale.ROOT, "%.1f", current),
                            String.format(java.util.Locale.ROOT, "%.1f", idleMag),
                            String.format(java.util.Locale.ROOT, "%.1f", targetMag),
                            String.format(java.util.Locale.ROOT, "%.1f", write),
                            needWrite, st.reversing);
                }
            } catch (Throwable ignored) {
            }
            long tickNow = level.getGameTime();
            if (needWrite) {
                
                if (!RotorSourceChain.claimPerTick(SOURCE_LAST_TICK, rootKey, tickNow)) {
                    
                    Float prevTarget = SOURCE_LAST_TARGET.get(rootKey);
                    boolean sameTarget = prevTarget != null
                            && Math.abs(prevTarget - write) <= Math.max(0.05f, srcBase * 0.002f);
                    if (sameTarget) {
                        ROTOR_SOURCE.put(key, rootKey);
                        if (st.reversing) {
                            REVERSE_STATE.put(key, true);
                        } else {
                            REVERSE_STATE.remove(key);
                        }
                        return ApplyResult.SOURCE_APPLIED;   
                    }
                    
                    logSourceConflict(rotor, rootKey, prevTarget, write);
                    return ApplyResult.SAFE_DISABLED;
                }
                float dirBefore = naturalDir;   
                
                if (!ORIGINAL_DIR.containsKey(rootKey)) {
                    ORIGINAL_DIR.put(rootKey, naturalDir);
                    ORIGINAL_BASE.put(rootKey, observed);   
                    ORIGINAL_ROOT_POS.put(rootKey, rootKey);
                    ORIGINAL_ENTITY.put(rootKey, new java.lang.ref.WeakReference<>(rootBe));
                }
                try {
                    gen.applyNewSpeed(current, write);
                } catch (Throwable tw) {
                    
                    Long grant = SOURCE_LAST_TICK.get(rootKey);
                    if (grant != null && grant == tickNow) {
                        SOURCE_LAST_TICK.remove(rootKey, Long.valueOf(tickNow));
                    }
                    logSourceWriteFail(rotor, rootKey, tw);
                    return ApplyResult.SAFE_DISABLED;
                }
                
                SOURCE_BASE.put(rootKey, srcBase);
                SOURCE_DIR.put(rootKey, dirBefore);
                SOURCE_LAST_TARGET.put(rootKey, write);
                SOURCE_ENTITY.put(rootKey, new java.lang.ref.WeakReference<>(rootBe));
                ROTOR_SOURCE.put(key, rootKey);
                REVERSE_STATE.put(key, st.reversing);
                logSourceThrottled(rotor, BlockPos.of(rootKey), gen, srcBase, current, write, coeff, dirBefore, liftSide);
                return ApplyResult.SOURCE_APPLIED;
            }
            
            ROTOR_SOURCE.put(key, rootKey);
            if (st.reversing) {
                REVERSE_STATE.put(key, true);
            } else {
                REVERSE_STATE.remove(key);
            }
            return ApplyResult.SOURCE_APPLIED;
        } catch (Throwable ignored) {
            return ApplyResult.SAFE_DISABLED;
        }
    }

    













    private static void logSourceThrottled(KineticBlockEntity rotor, BlockPos rootPos,
                                           KineticBlockEntity root, float srcBase,
                                           float current, float target, double p, float sourceDirObs,
                                           boolean liftSide) {
        long now = System.currentTimeMillis();
        if (now - lastSourceLogMillis < 1000L) {
            return;   
        }
        float threshold = Math.max(0.5f, Math.abs(srcBase) * 0.02f);
        if (Float.isFinite(lastSourceLogValue)
                && Math.abs(target - lastSourceLogValue) < threshold) {
            return;   
        }
        lastSourceLogMillis = now;
        lastSourceLogValue = target;
        
        
        
        
        String dirObs = sourceDirObs < 0.0f ? "-" : (sourceDirObs > 0.0f ? "+" : "0");
        String writeSign = target < 0.0f ? "-" : (target > 0.0f ? "+" : "0");
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[转速控制] 源调速：目标桨={}@{} 源头={}@{} 源基准={} 当前={} 写入={} p={} 源自然方向={} 写入符号={} 方向映射={}",
                rotor.getClass().getSimpleName(), rotor.getBlockPos().toShortString(),
                root.getClass().getSimpleName(), rootPos.toShortString(),
                String.format(java.util.Locale.ROOT, "%.1f", srcBase),
                String.format(java.util.Locale.ROOT, "%.1f", current),
                String.format(java.util.Locale.ROOT, "%.1f", target),
                String.format(java.util.Locale.ROOT, "%.2f", p),
                dirObs, writeSign, liftSide ? "lift" : "yaw");
    }

    private static long lastSkipTerminalLogMs = 0L;

    



    private static void logSkipTerminalThrottled(KineticBlockEntity rotor, double p) {
        long now = System.currentTimeMillis();
        if (now - lastSkipTerminalLogMs < 3000L) {
            return;
        }
        lastSkipTerminalLogMs = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.warn(
                "[转速控制] 源头不可用（链断/成环/调速器/跨网络/源头 0）→ 跳过终端写入（防拆方块） 桨={} p={} 当前={}",
                rotor.getClass().getSimpleName(),
                String.format(java.util.Locale.ROOT, "%.2f", p),
                String.format(java.util.Locale.ROOT, "%.1f", rotor.getTheoreticalSpeed()));
    }

    





    




    private static boolean restoreSource(KineticBlockEntity rotor, Object rotorKey) {
        long rootKey = -1L;
        try {
            Long rootKeyObj = ROTOR_SOURCE.get(rotorKey);
            if (rootKeyObj == null) {
                return false;
            }
            rootKey = rootKeyObj;
            Level level = rotor.getLevel();
            if (!(level instanceof net.minecraft.server.level.ServerLevel) || level.isClientSide) {
                return false;
            }
            
            if (hasOtherControlledRotorOnRoot(rotor, rootKey, rotorKey)) {
                ROTOR_SOURCE.remove(rotorKey);
                REVERSE_STATE.remove(rotorKey);
                logRestoreFail(rotor, rootKey, "同 root 仍有其他受控桨 → 延迟还原（保留 root 缓存；等最后一个桨）");
                return false;
            }
            
            java.lang.ref.WeakReference<BlockEntity> ref = ORIGINAL_ENTITY.get(rootKey);
            BlockEntity rootBe = ref == null ? null : ref.get();
            if (rootBe == null) {
                logRestoreFail(rotor, rootKey, "原始源实体已失效（弱引用为空）→ 清理旧快照、跳过还原");
                clearSourceGroup(rootKey, rotorKey);
                return false;
            }
            Long origRootPos = ORIGINAL_ROOT_POS.get(rootKey);
            if (origRootPos == null || origRootPos != rootKey) {
                logRestoreFail(rotor, rootKey, "原始 root 记录缺失/不一致 → 清理旧快照、跳过还原（不猜方向）");
                clearSourceGroup(rootKey, rotorKey);
                return false;
            }
            RotorTopology.RootInfo ri = RotorTopology.resolveRoot(rotor);
            if (ri.kind == RotorTopology.RootKind.UNRESOLVED) {
                logRestoreFail(rotor, rootKey, "当前 root 暂时无法确认（可能网络/区块暂态）→ 保留快照待重试");
                return false;
            }
            if (!ri.isResolved() || ri.rootKey != rootKey || ri.rootBe != rootBe) {
                logRestoreFail(rotor, rootKey, "root 身份/链已变化（实体已换或 rootKey 不一致）→ 清理旧快照、跳过还原");
                clearSourceGroup(rootKey, rotorKey);
                return false;
            }
            Float dir = ORIGINAL_DIR.get(rootKey);
            Float base = ORIGINAL_BASE.get(rootKey);
            if (dir == null || dir == 0.0f || base == null || !Float.isFinite(base) || base <= 0.0f) {
                logRestoreFail(rotor, rootKey, "无有效原始方向/速度 → 跳过还原（不猜方向）");
                return false;
            }
            GeneratingKineticBlockEntity gen = (GeneratingKineticBlockEntity) rootBe;
            float current = gen.getTheoreticalSpeed();
            
            if (!Float.isFinite(current)) {
                logRestoreFail(rotor, rootKey, "当前源头转速读数无效（NaN/Inf）→ 保留缓存待重试");
                return false;
            }
            float restoreSpeed = dir * base;
            if (!Float.isFinite(restoreSpeed)) {
                logRestoreFail(rotor, rootKey, "还原目标转速无效 → 保留缓存待重试");
                return false;
            }
            boolean wrote = false;
            if (Math.abs(current - restoreSpeed) > 1.0e-3f) {
                gen.applyNewSpeed(current, restoreSpeed);
                wrote = true;
            }
            
            clearSourceGroup(rootKey, rotorKey);
            if (wrote) {
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                        "[转速控制] 源还原：源头={} 当前={} -> 还原={}（原始方向={}；原始快照）",
                        rootBe.getBlockPos().toShortString(),
                        String.format(java.util.Locale.ROOT, "%.1f", current),
                        String.format(java.util.Locale.ROOT, "%.1f", restoreSpeed),
                        String.format(java.util.Locale.ROOT, "%.0f", dir));
            }
            return true;
        } catch (Throwable t) {
            logRestoreFail(rotor, rootKey, "还原异常（保留缓存待重试）:" + t.getClass().getSimpleName());
            return false;
        }
    }

    





    private static boolean hasOtherControlledRotorOnRoot(KineticBlockEntity rotor, long rootKey, Object rotorKey) {
        if (hasOtherRotorOnRoot(rootKey, rotorKey)) {
            return true;
        }
        try {
            Level lvl = rotor.getLevel();
            if (lvl instanceof net.minecraft.server.level.ServerLevel sl) {
                return RotorTopology.hasOtherBoundRotorOnRoot(sl, rootKey, rotor.getBlockPos());
            }
            return true;   
        } catch (Throwable ignored) {
            return true;   
        }
    }

    
    private static boolean hasOtherRotorOnRoot(long rootKey, Object exceptRotorKey) {
        try {
            for (Map.Entry<Object, Long> e : ROTOR_SOURCE.entrySet()) {
                Long v = e.getValue();
                if (v != null && v == rootKey && !e.getKey().equals(exceptRotorKey)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void clearSourceGroup(long rootKey, Object rotorKey) {
        SOURCE_BASE.remove(rootKey);
        SOURCE_DIR.remove(rootKey);
        SOURCE_NATURAL_DIR_LIFT.remove(rootKey);
        SOURCE_NATURAL_DIR_YAW.remove(rootKey);
        SOURCE_LAST_TARGET.remove(rootKey);
        SOURCE_LAST_TICK.remove(rootKey);
        SOURCE_ENTITY.remove(rootKey);
        ORIGINAL_DIR.remove(rootKey);
        ORIGINAL_BASE.remove(rootKey);
        ORIGINAL_ROOT_POS.remove(rootKey);
        ORIGINAL_ENTITY.remove(rootKey);
        REVERSE_STATE.remove(rotorKey);
        ROTOR_SOURCE.remove(rotorKey);
    }

    private static long lastRestoreLogMs = 0L;

    private static void logRestoreFail(KineticBlockEntity rotor, long rootKey, String why) {
        long now = System.currentTimeMillis();
        if (now - lastRestoreLogMs < 1000L) {
            return;
        }
        lastRestoreLogMs = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[转速控制] 源还原失败/跳过：桨={} rootKey={} 原因={}",
                rotor.getBlockPos().toShortString(),
                rootKey == -1L ? "?" : String.valueOf(rootKey),
                why);
    }

    public static void restore(@Nullable BlockEntity be) {
        if (!(be instanceof KineticBlockEntity kinetic)) {
            return;
        }
        try {
            Object key = keyOf(be);
            if (ROTOR_SOURCE.containsKey(key)) {
                restoreSource(kinetic, key);   
                return;
            }
            
            if (kinetic.source != null || kinetic.network != null) {
                logRestoreFail(kinetic, -1L, "有网络但无源缓存 → 不写终端（fail-closed）");
                return;
            }
            Float base = BASELINE.remove(key);
            BASELINE_SOURCE.remove(key);
            REVERSE_STATE.remove(key);
            if (base == null || !Float.isFinite(base) || base <= 0.0f) {
                return;
            }
            float current = kinetic.getTheoreticalSpeed();
            float target = Math.abs(base);
            if (Math.abs(current - target) > 1.0e-3f || Math.signum(current) < 0.0f) {
                kinetic.setSpeed(target);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void forget(@Nullable BlockEntity be) {
        if (!(be instanceof KineticBlockEntity kinetic)) {
            return;
        }
        try {
            Object key = keyOf(be);
            if (ROTOR_SOURCE.containsKey(key)) {
                
                if (!restoreSource(kinetic, key)) {
                    return;
                }
            }
            BASELINE.remove(key);
            BASELINE_SOURCE.remove(key);
            REVERSE_STATE.remove(key);
        } catch (Throwable ignored) {
        }
    }

    private static long lastSourceFailLogMs = 0L;

    private static void logSourceConflict(KineticBlockEntity rotor, long rootKey, @Nullable Float prevTarget, float write) {
        long now = System.currentTimeMillis();
        if (now - lastSourceFailLogMs < 1000L) {
            return;
        }
        lastSourceFailLogMs = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.warn(
                "[转速控制] 同源同 tick 目标不一致 → 拒绝写入 @ {} root={} 已写目标={} 本次目标={}（fail-closed）",
                rotor.getBlockPos().toShortString(),
                Long.toHexString(rootKey),
                prevTarget == null ? "?" : String.format(java.util.Locale.ROOT, "%.1f", prevTarget),
                String.format(java.util.Locale.ROOT, "%.1f", write));
    }

    private static void logSourceWriteFail(KineticBlockEntity rotor, long rootKey, Throwable tw) {
        long now = System.currentTimeMillis();
        if (now - lastSourceFailLogMs < 1000L) {
            return;
        }
        lastSourceFailLogMs = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.warn(
                "[转速控制] 源头写入失败（不占权/不推进状态，保留可重试） @ {} root={} 异常={}",
                rotor.getBlockPos().toShortString(),
                Long.toHexString(rootKey),
                tw == null ? "?" : tw.getClass().getSimpleName());
    }

    private static long lastIsolatedLogMs = 0L;

    private static void logIsolatedThrottled(boolean lift, float base, float current, float write, double c, boolean flip) {
        long now = System.currentTimeMillis();
        if (now - lastIsolatedLogMs < 1000L) {
            return;
        }
        lastIsolatedLogMs = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[转速控制] 孤立{} 基准={} 当前={} -> 写入={} 系数/总距={} 翻转={}",
                lift ? "升力桨" : "侧推桨",
                String.format(java.util.Locale.ROOT, "%.1f", base),
                String.format(java.util.Locale.ROOT, "%.1f", current),
                String.format(java.util.Locale.ROOT, "%.1f", write),
                String.format(java.util.Locale.ROOT, "%.2f", c),
                flip ? "是" : "否");
    }

    private static long lastTopoSkipLogMs = 0L;

    private static void logTopoSkipThrottled(KineticBlockEntity rotor, String role, RotorTopology.RotorPlan plan, double coeff) {
        long now = System.currentTimeMillis();
        if (now - lastTopoSkipLogMs < 1000L) {
            return;
        }
        lastTopoSkipLogMs = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.warn(
                "[拓扑] {} 跳过写入 @ {} verdict={} root={} dup={} controllers={} 系数/总距={}（不写源、不写终端）",
                role,
                rotor.getBlockPos().toShortString(),
                plan.verdict,
                plan.rootKey == 0L ? "-" : Long.toHexString(plan.rootKey),
                plan.dup ? "是" : "否",
                plan.controllersNote == null ? "-" : plan.controllersNote,
                String.format(java.util.Locale.ROOT, "%.2f", coeff));
    }

    






























    @Nullable
    private static Float resolveBaseline(KineticBlockEntity kinetic) {
        
        
        
        
        
        float best = -1.0f;

        
        try {
            net.minecraft.core.BlockPos src = kinetic.source;
            if (src != null && kinetic.getLevel() != null) {
                var srcBe = kinetic.getLevel().getBlockEntity(src);
                if (srcBe instanceof KineticBlockEntity srcKinetic && srcBe != kinetic) {
                    float fromSource = Math.abs(srcKinetic.getTheoreticalSpeed());
                    if (Float.isFinite(fromSource) && fromSource > 1.0e-4f) {
                        best = fromSource;
                    }
                }
            }
        } catch (Throwable ignored) {
            
        }

        
        
        
        
        
        
        if (best <= 0.0f && kinetic.source == null) {
            
            
            try {
                float own = Math.abs(kinetic.getTheoreticalSpeed());
                if (Float.isFinite(own) && own > 1.0e-4f) {
                    best = own;
                }
            } catch (Throwable ignored) {
                
            }
        }

        return best > 0.0f ? best : null;
    }

    






























    private static float raiseBaselineIfCleaner(KineticBlockEntity kinetic, Object key,
                                                float base, boolean allowOwnPeak) {
        float best = base;
        String source = null;

        
        try {
            net.minecraft.core.BlockPos src = kinetic.source;
            if (src != null && kinetic.getLevel() != null) {
                var srcBe = kinetic.getLevel().getBlockEntity(src);
                if (srcBe instanceof KineticBlockEntity srcKinetic && srcBe != kinetic) {
                    float s = Math.abs(srcKinetic.getTheoreticalSpeed());
                    if (Float.isFinite(s) && s > best + 1.0e-4f) {
                        best = s;
                        source = "源方块";
                    }
                }
            }
        } catch (Throwable ignored) {
            
        }

        
        
        
        
        
        
        

        if (source == null) {
            return base;
        }
        BASELINE.put(key, best);
        BASELINE_SOURCE.put(key, source);
        logBaselineRaised(kinetic, base, best, source);
        return best;
    }

    
    private static void logBaselineRaised(KineticBlockEntity kinetic,
                                          float oldBase, float newBase, String source) {
        long now = System.currentTimeMillis();
        if (now - lastBaselineRaiseLogMillis < 2000L) {
            return;
        }
        lastBaselineRaiseLogMillis = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[转速控制] ★ 基准向上修正 {} -> {}（来源={}，方块={}）",
                String.format(java.util.Locale.ROOT, "%.1f", oldBase),
                String.format(java.util.Locale.ROOT, "%.1f", newBase),
                source,
                kinetic.getClass().getSimpleName());
    }

    
    public static int baselineCount() {
        return BASELINE.size();
    }

    
    @Nullable
    static Float baselineOf(BlockEntity be) {
        return BASELINE.get(keyOf(be));
    }

    
    private static Object keyOf(BlockEntity be) {
        return System.identityHashCode(be);
    }

    
    private static long lastLogMillis = 0L;

    private static void logThrottled(float base, float current, float target, double p) {
        long now = System.currentTimeMillis();
        if (now - lastLogMillis < 2000L) {
            return;
        }
        lastLogMillis = now;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[转速控制] 基准={} 当前={} -> 写入={} (p={})",
                String.format(java.util.Locale.ROOT, "%.1f", base),
                String.format(java.util.Locale.ROOT, "%.1f", current),
                String.format(java.util.Locale.ROOT, "%.1f", target),
                String.format(java.util.Locale.ROOT, "%.2f", p));
    }
}