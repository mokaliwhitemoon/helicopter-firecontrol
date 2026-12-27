package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.control.FlightRuntime;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;













public final class NeoForgeThrustSink implements FlightRuntime.ThrustSink {

    
    private static final String IFCC_THRUSTER = "ace.flight.api.IFCCThruster";

    














    public record ApplyResult(boolean attempted, boolean forceSet, boolean throttleSet,
                              String reason) {

        
        public boolean forceApplied() {
            return attempted && forceSet;
        }

        
        public boolean fullyApplied() {
            return attempted && forceSet && throttleSet;
        }

        static ApplyResult notAttempted(String why) {
            return new ApplyResult(false, false, false, why);
        }

        static ApplyResult failed(String why) {
            return new ApplyResult(true, false, false, why);
        }
    }

    
    private static final Map<Class<?>, Method> FORCE_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> THROTTLE_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> ZERO_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> LINK_METHOD_CACHE = new ConcurrentHashMap<>();
    
    private static final Map<Class<?>, Method> LINK_POS_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> UNLINK_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> MAX_THRUST_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> HALF_ANGLE_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> OFFSET_METHOD_CACHE = new ConcurrentHashMap<>();
    
    private static final Map<Class<?>, Method> ALLOC_ARRAY_METHOD_CACHE = new ConcurrentHashMap<>();

    
    private static Boolean interfacePresent = null;

    private final Level level;

    public NeoForgeThrustSink(Level level) {
        this.level = level;
    }

    
    public static boolean isFlightControlPresent() {
        if (interfacePresent == null) {
            try {
                Class.forName(IFCC_THRUSTER);
                interfacePresent = true;
                HelicopterFireControl.LOGGER.info("[直升机火控] 检测到 Create: Flight Control，推力直连生效");
            } catch (ClassNotFoundException e) {
                interfacePresent = false;
                HelicopterFireControl.LOGGER.warn("[直升机火控] 未安装 Create: Flight Control，推力下发已禁用");
            }
        }
        return interfacePresent;
    }

    @Override
    public void apply(BlockPos thrusterPos, double[] force, ServerSubLevel subLevel) {
        
        
        applyReporting(thrusterPos, force, subLevel);
    }

    










    public ApplyResult applyReporting(BlockPos thrusterPos, double[] force, ServerSubLevel subLevel) {
        if (!isFlightControlPresent()) {
            return ApplyResult.notAttempted("FCC未安装");
        }
        if (thrusterPos == null) {
            return ApplyResult.notAttempted("pos为空");
        }
        if (!level.isLoaded(thrusterPos)) {
            return ApplyResult.notAttempted("区块未加载");
        }

        BlockEntity be = level.getBlockEntity(thrusterPos);
        if (be == null) {
            return ApplyResult.notAttempted("方块实体不存在");
        }
        if (!isThruster(be)) {
            return ApplyResult.notAttempted("不是IFCCThruster");
        }

        
        
        
        org.joml.Vector3d safeForce = com.helicopter.firecontrol.control.ForceSanitizer
                .toSafeVector(force);
        if (safeForce == null) {
            
            
            
            return ApplyResult.notAttempted("力被安全阀拒绝");
        }

        double magnitude = safeForce.length();

        
        Method forceMethod = FORCE_METHOD_CACHE.computeIfAbsent(be.getClass(), cls -> {
            try {
                return cls.getMethod("setFCCAllocatedForce", double[].class);
            } catch (NoSuchMethodException e) {
                HelicopterFireControl.LOGGER.warn("[直升机火控] {} 未实现 setFCCAllocatedForce",
                        cls.getName());
                return null;
            }
        });
        if (forceMethod == null) {
            return ApplyResult.failed("无setFCCAllocatedForce方法");
        }

        try {
            
            forceMethod.invoke(be, (Object) new double[]{
                    safeForce.x, safeForce.y, safeForce.z});
        } catch (Exception e) {
            HelicopterFireControl.LOGGER.error("[直升机火控] 力下发失败 @ {}", thrusterPos, e);
            return ApplyResult.failed("setFCCAllocatedForce抛异常:" + e.getClass().getSimpleName());
        }

        
        
        boolean throttleSet = false;
        String throttleWhy = "";
        Method throttleMethod = THROTTLE_METHOD_CACHE.computeIfAbsent(be.getClass(), cls -> {
            try {
                return cls.getMethod("setFCCThrottle", float.class);
            } catch (NoSuchMethodException e) {
                return null;   
            }
        });
        if (throttleMethod == null) {
            throttleSet = true;   
        } else {
            try {
                float throttle = computeThrottle(be, magnitude);
                throttleMethod.invoke(be, throttle);
                throttleSet = true;
            } catch (Exception e) {
                HelicopterFireControl.LOGGER.error("[直升机火控] 油门下发失败 @ {}", thrusterPos, e);
                throttleWhy = "setFCCThrottle抛异常:" + e.getClass().getSimpleName();
            }
        }

        
        return new ApplyResult(true, true, throttleSet, throttleWhy);
    }

    




















    public static boolean setThrottle(Level level, BlockPos pos, float throttle) {
        if (!isFlightControlPresent() || level == null || pos == null || !level.isLoaded(pos)) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || !isThruster(be)) {
            return false;
        }
        Method m = THROTTLE_METHOD_CACHE.computeIfAbsent(be.getClass(), cls -> {
            try {
                return cls.getMethod("setFCCThrottle", float.class);
            } catch (NoSuchMethodException e) {
                return null;
            }
        });
        if (m == null) {
            return false;
        }
        try {
            m.invoke(be, throttle);
            return true;
        } catch (Exception e) {
            HelicopterFireControl.LOGGER.error(
                    "[直升机火控] 直接下发油门失败 @ {}", pos, e);
            return false;
        }
    }

    





    private static float computeThrottle(BlockEntity be, double magnitude) {
        if (magnitude <= 1.0e-9) {
            return 0.0f;
        }
        try {
            Method maxMethod = MAX_THRUST_METHOD_CACHE.computeIfAbsent(be.getClass(), cls -> {
                try {
                    return cls.getMethod("getFCCMaxThrust");
                } catch (NoSuchMethodException e) {
                    return null;
                }
            });
            if (maxMethod != null) {
                Object raw = maxMethod.invoke(be);
                if (raw instanceof Number num) {
                    double maxThrust = num.doubleValue();
                    if (maxThrust > 1.0e-9) {
                        double ratio = magnitude / maxThrust;
                        return (float) Math.max(0.0, Math.min(1.0, ratio));
                    }
                }
            }
        } catch (Throwable ignored) {
            
        }
        return 1.0f;
    }

    @Override
    public void cutAll() {
        
        
    }

    











    @Override
    public double[] readThrusterParams(BlockPos worldPos) {
        if (!isFlightControlPresent() || !level.isLoaded(worldPos)) {
            return null;
        }
        BlockEntity be = level.getBlockEntity(worldPos);
        if (be == null || !isThruster(be)) {
            return null;
        }

        try {
            float maxThrust = invokeFloat(be, "getFCCMaxThrust", MAX_THRUST_METHOD_CACHE, 100.0f);
            float halfAngle = invokeFloat(be, "getFCCHalfAngleDeg", HALF_ANGLE_METHOD_CACHE, 15.0f);

            double[] offset = {0, 0, 0};
            Method m = OFFSET_METHOD_CACHE.computeIfAbsent(be.getClass(), cls -> {
                try {
                    return cls.getMethod("getFCCThrustCenterOffset");
                } catch (NoSuchMethodException e) {
                    return null;
                }
            });
            if (m != null) {
                Object result = m.invoke(be);
                if (result instanceof float[] arr && arr.length >= 3) {
                    offset[0] = arr[0];
                    offset[1] = arr[1];
                    offset[2] = arr[2];
                }
            }

            
            
            
            double[] forceDir = readForceDirection(be);
            if (forceDir == null) {
                forceDir = new double[]{0, 0, 0};
            }

            return new double[]{maxThrust, halfAngle, offset[0], offset[1], offset[2],
                    forceDir[0], forceDir[1], forceDir[2]};
        } catch (Exception e) {
            return null;
        }
    }

    

















    private static double[] readForceDirection(BlockEntity be) {
        try {
            Method m = FORCE_DIR_METHOD_CACHE.computeIfAbsent(be.getClass(), cls -> {
                try {
                    return cls.getMethod("getFCCForceDirection");
                } catch (NoSuchMethodException e) {
                    return null;
                }
            });
            if (m == null) {
                return null;
            }
            Object result = m.invoke(be);
            if (result instanceof double[] arr && arr.length >= 3) {
                double len = Math.sqrt(arr[0] * arr[0] + arr[1] * arr[1] + arr[2] * arr[2]);
                if (len < 1e-6) {
                    return null;   
                }
                return new double[]{arr[0] / len, arr[1] / len, arr[2] / len};
            }
        } catch (Throwable ignored) {
            
        }
        return null;
    }

    
    private static final Map<Class<?>, Method> FORCE_DIR_METHOD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    
    private static float invokeFloat(BlockEntity be, String methodName,
                                     Map<Class<?>, Method> cache, float fallback) {
        Method m = cache.computeIfAbsent(be.getClass(), cls -> {
            try {
                return cls.getMethod(methodName);
            } catch (NoSuchMethodException e) {
                return null;
            }
        });
        if (m == null) {
            return fallback;
        }
        try {
            Object r = m.invoke(be);
            return r instanceof Number n ? n.floatValue() : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }

    

    











    public static boolean linkThruster(Level level, BlockPos thrusterPos, BlockPos controllerPos) {
        if (!isFlightControlPresent()) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(thrusterPos);
        if (be == null || !isThruster(be)) {
            return false;
        }
        Method m = LINK_METHOD_CACHE.computeIfAbsent(be.getClass(), cls -> {
            try {
                return cls.getMethod("setFCCLinked", BlockPos.class, BlockPos.class);
            } catch (NoSuchMethodException e) {
                HelicopterFireControl.LOGGER.warn("[直升机火控] {} 未实现 setFCCLinked", cls.getName());
                return null;
            }
        });
        if (m == null) {
            return false;
        }
        try {
            m.invoke(be, thrusterPos, controllerPos);
            HelicopterFireControl.LOGGER.debug("[直升机火控] 已链接推力器 {} -> 火控 {}",
                    thrusterPos, controllerPos);
            return true;
        } catch (Exception e) {
            HelicopterFireControl.LOGGER.error("[直升机火控] 链接推力器失败 @ {}", thrusterPos, e);
            return false;
        }
    }

    








    public enum LinkState {
        
        LINKED,
        
        UNLINKED,
        
        UNKNOWN
    }

    





    public record LinkCheck(LinkState state, String detail) {
        public boolean linked() {
            return state == LinkState.LINKED;
        }
    }

    
























    public static LinkCheck linkState(Level level, BlockPos thrusterPos, BlockPos controllerPos) {
        if (!isFlightControlPresent()) {
            return new LinkCheck(LinkState.UNKNOWN, "FCC未安装");
        }
        if (level == null || thrusterPos == null || controllerPos == null) {
            return new LinkCheck(LinkState.UNKNOWN, "level/thruster/controller为空");
        }
        if (!level.isLoaded(thrusterPos)) {
            return new LinkCheck(LinkState.UNKNOWN, "区块未加载");
        }
        BlockEntity be = level.getBlockEntity(thrusterPos);
        if (be == null) {
            return new LinkCheck(LinkState.UNKNOWN, "方块实体不存在");
        }
        if (!isThruster(be)) {
            return new LinkCheck(LinkState.UNKNOWN, "不是IFCCThruster");
        }

        Method posMethod = LINK_POS_METHOD_CACHE.computeIfAbsent(be.getClass(), cls -> {
            try {
                return cls.getMethod("getFCCLinkedComputerPos");
            } catch (NoSuchMethodException e) {
                return null;
            }
        });

        if (posMethod != null) {
            try {
                Object v = posMethod.invoke(be);
                if (v == null) {
                    return new LinkCheck(LinkState.UNLINKED, "getFCCLinkedComputerPos=null");
                }
                if (v instanceof BlockPos actual) {
                    if (actual.equals(controllerPos)) {
                        return new LinkCheck(LinkState.LINKED, "controllerPos一致");
                    }
                    return new LinkCheck(LinkState.UNLINKED,
                            "链接到别的控制器 actual=" + actual + " expected=" + controllerPos);
                }
                return new LinkCheck(LinkState.UNKNOWN,
                        "getFCCLinkedComputerPos返回类型异常:" + v.getClass().getName());
            } catch (Throwable t) {
                return new LinkCheck(LinkState.UNKNOWN,
                        "getFCCLinkedComputerPos反射异常:" + t.getClass().getSimpleName());
            }
        }

        
        
        
        
        boolean linkedFlag = invokeBoolean(be, "isFCCLinked");
        if (!linkedFlag) {
            return new LinkCheck(LinkState.UNLINKED, "isFCCLinked=false（无getFCCLinkedComputerPos）");
        }
        boolean relink = linkThruster(level, thrusterPos, controllerPos);
        return new LinkCheck(LinkState.UNKNOWN,
                "只有isFCCLinked=true(无法确认归属)，已重调setFCCLinked=" + (relink ? "成功" : "失败"));
    }

    














    public static String debugState(Level level, BlockPos pos) {
        if (!isFlightControlPresent() || level == null || pos == null || !level.isLoaded(pos)) {
            return null;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) {
            return null;
        }
        try {
            double applied = invokeDouble(be, "getFCCDebugAppliedForceMagnitude", Double.NaN);
            double alloc = invokeDouble(be, "getFCCDebugAllocatedForceMagnitude", Double.NaN);
            float throttle = (float) invokeDouble(be, "getFCCDebugThrottle", Double.NaN);
            boolean linked = invokeBoolean(be, "isFCCLinked");
            boolean ctrl = invokeBoolean(be, "isFCCDebugControlActive");

            StringBuilder sb = new StringBuilder();
            sb.append("alloc=").append(Double.isFinite(alloc)
                    ? String.format(java.util.Locale.ROOT, "%.2f", alloc) : "?");
            sb.append(" applied=").append(Double.isFinite(applied)
                    ? String.format(java.util.Locale.ROOT, "%.1f", applied) : "?");
            sb.append(" throttle=").append(Float.isFinite(throttle)
                    ? String.format(java.util.Locale.ROOT, "%.2f", throttle) : "?");
            sb.append(" linked=").append(linked);
            sb.append(" ctrl=").append(ctrl);
            return sb.toString();
        } catch (Throwable t) {
            return null;
        }
    }

    














    public static com.helicopter.firecontrol.control.ZeroVerify.ReadResult allocatedRead(
            Level level, BlockPos pos) {
        if (!isFlightControlPresent()) {
            return readFail("FCC未安装");
        }
        if (level == null || pos == null) {
            return readFail("level/pos为空");
        }
        if (!level.isLoaded(pos)) {
            return readFail("区块未加载");
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) {
            return readFail("方块实体不存在");
        }
        if (!isThruster(be)) {
            return readFail("不是IFCCThruster");
        }
        
        
        
        
        
        try {
            Method m = ALLOC_ARRAY_METHOD_CACHE.computeIfAbsent(be.getClass(), cls -> {
                try {
                    return cls.getMethod("getFCCDebugAllocatedForce");
                } catch (NoSuchMethodException e) {
                    return null;
                }
            });
            if (m == null) {
                return readFail("无getFCCDebugAllocatedForce");
            }
            Object v = m.invoke(be);
            if (v == null) {
                return readFail("分配力数组为null");
            }
            if (!(v instanceof double[] arr)) {
                return readFail("分配力不是double[]");
            }
            if (arr.length < 3) {
                return readFail("分配力数组长度" + arr.length + "<3");
            }
            
            return new com.helicopter.firecontrol.control.ZeroVerify.ReadResult(
                    true, arr[0], arr[1], arr[2], "");
        } catch (Throwable t) {
            return readFail("反射异常:" + t.getClass().getSimpleName());
        }
    }

    private static com.helicopter.firecontrol.control.ZeroVerify.ReadResult readFail(String reason) {
        return com.helicopter.firecontrol.control.ZeroVerify.ReadResult.failed(reason);
    }
    
    private static double invokeDouble(BlockEntity be, String name, double fallback) {
        try {
            Method m = be.getClass().getMethod(name);
            Object v = m.invoke(be);
            if (v instanceof Number n) {
                return n.doubleValue();
            }
        } catch (Throwable ignored) {
            
        }
        return fallback;
    }

    
    private static boolean invokeBoolean(BlockEntity be, String name) {
        try {
            Method m = be.getClass().getMethod(name);
            Object v = m.invoke(be);
            return v instanceof Boolean b && b;
        } catch (Throwable ignored) {
            return false;
        }
    }

    


    public static boolean unlinkThruster(Level level, BlockPos thrusterPos) {
        if (!isFlightControlPresent()) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(thrusterPos);
        if (be == null || !isThruster(be)) {
            return false;
        }
        Method m = UNLINK_METHOD_CACHE.computeIfAbsent(be.getClass(), cls -> {
            try {
                return cls.getMethod("clearFCCLinked");
            } catch (NoSuchMethodException e) {
                return null;
            }
        });
        if (m == null) {
            return false;
        }
        try {
            m.invoke(be);
            return true;
        } catch (Exception e) {
            HelicopterFireControl.LOGGER.error("[直升机火控] 解除链接失败 @ {}", thrusterPos, e);
            return false;
        }
    }

    
    







    public static boolean isThruster(BlockEntity be) {
        if (be == null) {
            return false;
        }
        try {
            return Class.forName(IFCC_THRUSTER).isAssignableFrom(be.getClass());
        } catch (Throwable t) {
            return false;
        }
    }

    
    @Override
    public boolean canDrive(BlockPos worldPos) {
        if (!isFlightControlPresent() || level == null || !level.isLoaded(worldPos)) {
            return false;
        }
        return isThruster(level.getBlockEntity(worldPos));
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    private static final java.util.Map<Class<?>, Method> GYRO_PERCENT_METHOD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    






    private static final java.util.Map<BlockEntity, Integer> lastGyroPercentByBE =
            new java.util.IdentityHashMap<>();

    






    public static boolean setStabilizedPercent(BlockEntity be, int percent) {
        if (be == null) {
            return false;
        }
        int clamped = Math.max(0, Math.min(100, percent));
        Method m = GYRO_PERCENT_METHOD_CACHE.computeIfAbsent(be.getClass(), cls -> {
            try {
                return cls.getMethod("setStabilizedPercent", int.class);
            } catch (NoSuchMethodException e) {
                return null;   
            }
        });
        if (m == null) {
            return false;
        }
        try {
            m.invoke(be, clamped);
            return true;
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.debug("[直升机火控] 设置陀螺仪稳定强度失败", t);
            return false;
        }
    }

    












    public static void applyGyroMode(boolean isKeyboardMode, java.util.List<BlockEntity> stabilizers) {
        if (stabilizers == null || stabilizers.isEmpty()) {
            return;
        }
        int percent = isKeyboardMode ? 100 : 0;

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        int ok = 0;
        for (BlockEntity be : stabilizers) {
            Integer last = lastGyroPercentByBE.get(be);
            if (last != null && last == percent) {
                continue;   
            }
            if (setStabilizedPercent(be, percent)) {
                lastGyroPercentByBE.put(be, percent);
                ok++;
            }
        }
        if (ok > 0) {
            HelicopterFireControl.LOGGER.info(
                    "[直升机火控] 陀螺仪稳定强度 -> {}%（{} 个）", percent, ok);
        }
    }

    
    public static void resetGyroCache() {
        lastGyroPercentByBE.clear();
    }

    














    public static int applyGyroMode(int percent, java.util.List<BlockEntity> stabilizers) {
        if (stabilizers == null || stabilizers.isEmpty()) {
            return 0;
        }
        int clamped = Math.max(0, Math.min(100, percent));
        int ok = 0;
        for (BlockEntity be : stabilizers) {
            Integer last = lastGyroPercentByBE.get(be);
            if (last != null && last == clamped) {
                continue;
            }
            if (setStabilizedPercent(be, clamped)) {
                lastGyroPercentByBE.put(be, clamped);
                ok++;
            }
        }
        return ok;
    }
}
