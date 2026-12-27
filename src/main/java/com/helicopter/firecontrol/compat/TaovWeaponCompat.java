package com.helicopter.firecontrol.compat;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.control.WeaponLink;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3dc;






































public final class TaovWeaponCompat {

    private TaovWeaponCompat() {
    }

    
    public static final boolean ENABLE = WeaponLink.ENABLE_TAOV_WEAPON_LINK;

    
    private static boolean warnedReflectFailure;
    private static boolean warnedNoFireMethod;

    
    public record FireOutcome(boolean ok, String detail) {
        public static FireOutcome success(String detail) {
            return new FireOutcome(true, detail);
        }

        public static FireOutcome failure(String detail) {
            return new FireOutcome(false, detail);
        }
    }

    
    
    

    
    public static boolean available() {
        if (!ENABLE) {
            return false;
        }
        return WeaponLink.classPresent(WeaponLink.TAOV_HANDLE_INTERFACE)
                || WeaponLink.classPresent(WeaponLink.TAOV_LAUNCHER_BE);
    }

    











    public static boolean isWeapon(@Nullable BlockEntity be) {
        if (be == null) {
            return false;
        }
        
        if (MianbaoWeaponCompat.isWeapon(be)) {
            return true;
        }
        if (!ENABLE) {
            return false;
        }
        try {
            
            
            if (isDirector(be)) {
                return false;
            }
            Class<?> type = be.getClass();
            if (WeaponLink.implementsInterfaceNamed(type, WeaponLink.TAOV_HANDLE_INTERFACE)) {
                return true;
            }
            return WeaponLink.hierarchyContainsClassNamed(type, WeaponLink.TAOV_LAUNCHER_BE);
        } catch (Throwable t) {
            return false;
        }
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    

    











    public static boolean isDirector(@Nullable BlockEntity be) {
        if (!ENABLE || be == null) {
            return false;
        }
        try {
            Class<?> type = be.getClass();
            if (WeaponLink.hierarchyContainsClassNamed(type, WeaponLink.TAOV_DIRECTOR_BE)) {
                return true;
            }
            String name = type.getName();
            if (name.contains("HellFireDirector")) {
                return true;
            }
            return name.contains("Director")
                    && WeaponLink.implementsInterfaceNamed(
                            type, WeaponLink.TAOV_WEAPON_HUD_BINDABLE);
        } catch (Throwable t) {
            return false;
        }
    }

    









    public record DirectorState(boolean known, boolean locked, double quality,
                                double targetX, double targetY, double targetZ) {

        
        public static DirectorState unknown() {
            return new DirectorState(false, false, Double.NaN, Double.NaN, Double.NaN, Double.NaN);
        }

        
        public boolean hasTarget() {
            return known && locked
                    && Double.isFinite(targetX) && Double.isFinite(targetY)
                    && Double.isFinite(targetZ);
        }
    }

    












    public static DirectorState readDirector(@Nullable BlockEntity be) {
        if (!ENABLE || be == null) {
            return DirectorState.unknown();
        }
        try {
            Class<?> type = be.getClass();

            
            Boolean stateLocked = asBoolean(stateValue(be, "HUD_LOCKED"));
            Double stateQuality = asDouble(stateValue(be, "HUD_LOCK_QUALITY"));
            Double stateTx = asDouble(stateValue(be, "HUD_TARGET_X"));
            Double stateTy = asDouble(stateValue(be, "HUD_TARGET_Y"));
            Double stateTz = asDouble(stateValue(be, "HUD_TARGET_Z"));
            Boolean targetValid = asBoolean(stateValue(be, "HUD_TARGET_VALID"));
            if (Boolean.FALSE.equals(targetValid)) {
                
                stateTx = null;
                stateTy = null;
                stateTz = null;
            }

            
            Boolean accLocked = null;
            if (WeaponLink.findMethod(type, "hudLocked") != null) {
                WeaponLink.InvokeResult r =
                        WeaponLink.invokeDetailed(be, WeaponLink.findMethod(type, "hudLocked"));
                if (r.ok() && r.value() instanceof Boolean b) {
                    accLocked = b;
                }
            }
            Double accQuality = null;
            if (WeaponLink.findMethod(type, "lockQuality") != null) {
                WeaponLink.InvokeResult r = WeaponLink.invokeDetailed(
                        be, WeaponLink.findMethod(type, "lockQuality"));
                if (r.ok() && r.value() instanceof Number n) {
                    double d = n.doubleValue();
                    if (Double.isFinite(d)) {
                        accQuality = d;
                    }
                }
            }
            double[] accTarget = null;
            if (WeaponLink.findMethod(type, "trackedPosition") != null) {
                Object pos = WeaponLink.invokeGetter(be, "trackedPosition");
                accTarget = vec3Of(pos);
            }

            Boolean locked = stateLocked != null ? stateLocked : accLocked;
            Double quality = stateQuality != null ? stateQuality : accQuality;
            double tx = stateTx != null ? stateTx : NaN;
            double ty = stateTy != null ? stateTy : NaN;
            double tz = stateTz != null ? stateTz : NaN;
            if (!Double.isFinite(tx) && accTarget != null) {
                tx = accTarget[0];
                ty = accTarget[1];
                tz = accTarget[2];
            }

            boolean known = locked != null || quality != null || Double.isFinite(tx);
            return new DirectorState(known,
                    locked != null && locked,
                    quality == null ? Double.NaN : quality,
                    tx, ty, tz);
        } catch (Throwable t) {
            return DirectorState.unknown();
        }
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    private static final String DIRECTOR_CONSTANT_CLASS = WeaponLink.TAOV_DIRECTOR_BE;

    
    private static final java.util.Map<String, DirectorConstant> DIRECTOR_CONSTANTS =
            new java.util.concurrent.ConcurrentHashMap<>();

    
    private record DirectorConstant(boolean reflected, double value) {
        static final DirectorConstant MISSING = new DirectorConstant(false, Double.NaN);
    }

    









    public static double readDirectorConstant(String name, double fallback) {
        DirectorConstant c = directorConstantRaw(name);
        return c.reflected() ? c.value() : fallback;
    }

    



    public static boolean directorConstantFromReflection(String name) {
        return directorConstantRaw(name).reflected();
    }

    
    private static DirectorConstant directorConstantRaw(@Nullable String name) {
        if (name == null || name.isBlank() || !ENABLE) {
            return DirectorConstant.MISSING;
        }
        DirectorConstant cached = DIRECTOR_CONSTANTS.get(name);
        if (cached != null) {
            return cached;
        }
        DirectorConstant read = reflectDirectorConstant(name);
        DIRECTOR_CONSTANTS.put(name, read);
        return read;
    }

    
    private static DirectorConstant reflectDirectorConstant(String name) {
        try {
            Class<?> c = Class.forName(DIRECTOR_CONSTANT_CLASS, false,
                    TaovWeaponCompat.class.getClassLoader());
            int guard = 0;
            while (c != null && guard++ < 64) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField(name);
                    f.setAccessible(true);   
                    Object v = f.get(null);
                    if (v instanceof Number n && Double.isFinite(n.doubleValue())) {
                        return new DirectorConstant(true, n.doubleValue());
                    }
                    return DirectorConstant.MISSING;
                } catch (NoSuchFieldException ignored) {
                    c = c.getSuperclass();
                }
            }
        } catch (Throwable ignored) {
            
        }
        return DirectorConstant.MISSING;
    }

    
    private static Object staticField(@Nullable Class<?> type, String name) {
        if (type == null || name == null) {
            return null;
        }
        try {
            Class<?> c = type;
            int guard = 0;
            while (c != null && guard++ < 64) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField(name);
                    f.setAccessible(true);
                    return f.get(null);
                } catch (NoSuchFieldException ignored) {
                    c = c.getSuperclass();
                }
            }
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    






    private static Object stateValue(@Nullable BlockEntity be, String keyFieldName) {
        try {
            Object key = staticField(be.getClass(), keyFieldName);
            if (key == null) {
                return null;
            }
            
            
            
            
            java.lang.reflect.Method stateGetter = be.getClass().getMethod("state");
            Object store = stateGetter.invoke(be);
            if (store == null) {
                return null;
            }
            java.lang.reflect.Method get = oneArgMethodNamed(store.getClass(), "get");
            if (get == null) {
                return null;
            }
            WeaponLink.InvokeResult r = WeaponLink.invokeDetailed(store, get, key);
            return r.ok() ? r.value() : null;
        } catch (Throwable t) {
            return null;
        }
    }

    
    private static java.lang.reflect.Method oneArgMethodNamed(@Nullable Class<?> type, String name) {
        if (type == null || name == null) {
            return null;
        }
        try {
            Class<?> c = type;
            int guard = 0;
            while (c != null && guard++ < 64) {
                for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                    if (!m.getName().equals(name) || m.getParameterCount() != 1
                            || java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                        continue;
                    }
                    m.setAccessible(true);
                    return m;
                }
                c = c.getSuperclass();
            }
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    
    private static double[] vec3Of(@Nullable Object vec) {
        if (vec == null) {
            return null;
        }
        try {
            Object x = WeaponLink.invokeGetter(vec, "x");
            Object y = WeaponLink.invokeGetter(vec, "y");
            Object z = WeaponLink.invokeGetter(vec, "z");
            if (x instanceof Number nx && y instanceof Number ny && z instanceof Number nz) {
                double[] out = {nx.doubleValue(), ny.doubleValue(), nz.doubleValue()};
                return Double.isFinite(out[0]) && Double.isFinite(out[1]) && Double.isFinite(out[2])
                        ? out : null;
            }
        } catch (Throwable ignored) {
            
        }
        return null;
    }

    private static Boolean asBoolean(@Nullable Object v) {
        return v instanceof Boolean b ? b : null;
    }

    private static Double asDouble(@Nullable Object v) {
        if (v instanceof Number n) {
            double d = n.doubleValue();
            return Double.isFinite(d) ? d : null;
        }
        return null;
    }

    
    private static final double NaN = Double.NaN;

    





    public static String describe(@Nullable BlockEntity be) {
        if (be == null) {
            return "<null>";
        }
        if (MianbaoWeaponCompat.isWeapon(be)) {
            return MianbaoWeaponCompat.describe(be);
        }
        try {
            Object name = WeaponLink.invokeGetter(be, "displayName");
            if (name != null) {
                String s = String.valueOf(name);
                if (!s.isBlank()) {
                    return s;
                }
            }
            Object id = WeaponLink.invokeGetter(be, "id");
            if (id != null) {
                String s = String.valueOf(id);
                if (!s.isBlank()) {
                    return s;
                }
            }
        } catch (Throwable ignored) {
            
        }
        return be.getClass().getSimpleName();
    }

    
    
    

    
    public static final int KIND_UNKNOWN = 0;
    public static final int KIND_MACHINE_GUN = 1;
    public static final int KIND_ROCKET = 2;

    






    public record WeaponReadiness(int state, long cooldownMs, String name) {
    }

    
    private static final double MS_PER_TICK = 50.0;

    
    private static final long COOLDOWN_MS_UNKNOWN = Long.MIN_VALUE;

    










    public static int kindOf(@Nullable BlockEntity be) {
        if (be == null) {
            return KIND_UNKNOWN;
        }
        if (MianbaoWeaponCompat.isWeapon(be)) {
            return MianbaoWeaponCompat.kindOf(be);
        }
        if (!ENABLE) {
            return KIND_UNKNOWN;
        }
        try {
            String s = weaponIdentityLower(be);
            if (s.contains("rocket") || s.contains("missile")
                    || s.contains("launch") || s.contains("pod")) {
                return KIND_ROCKET;
            }
            if (s.contains("machinegun") || s.contains("machine_gun")
                    || s.contains("autocannon") || s.contains("auto_cannon")
                    || s.contains("cannon") || s.contains("gun")) {
                return KIND_MACHINE_GUN;
            }
            if (WeaponLink.findMethod(be.getClass(), "setPlantBurstInput", boolean.class) != null
                    || WeaponLink.findMethod(be.getClass(), "tryFireOnce", String.class) != null) {
                return KIND_MACHINE_GUN;
            }
            return KIND_UNKNOWN;
        } catch (Throwable t) {
            return KIND_UNKNOWN;
        }
    }

    




    private static String weaponIdentityLower(@Nullable BlockEntity be) {
        if (be == null) {
            return "";
        }
        String id = "";
        try {
            BlockState state = be.getBlockState();
            if (state != null) {
                id = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                        .getKey(state.getBlock()).toString();
            }
        } catch (Throwable ignored) {
            
        }
        return (id + " " + be.getClass().getName()).toLowerCase(java.util.Locale.ROOT);
    }

    










    public static boolean isMissileLike(@Nullable BlockEntity be) {
        if (be == null || !ENABLE) {
            return false;
        }
        try {
            String s = weaponIdentityLower(be);
            return s.contains("rack") || s.contains("missile")
                    || s.contains("hellfire") || s.contains("tau");
        } catch (Throwable t) {
            return false;
        }
    }

    








    public static WeaponReadiness readiness(@Nullable BlockEntity be, long ownCooldownMs) {
        String name = displayNameOf(be);
        if (MianbaoWeaponCompat.isWeapon(be)) {
            return MianbaoWeaponCompat.readiness(be, ownCooldownMs);
        }
        if (be == null || !ENABLE) {
            return new WeaponReadiness(
                    com.helicopter.firecontrol.control.WeaponHudStatus.STATE_UNKNOWN, 0L, name);
        }
        try {
            Class<?> type = be.getClass();

            
            Integer ammo = null;
            if (WeaponLink.findMethod(type, "remainingAmmo") != null) {
                int v = WeaponLink.invokeInt(be, "remainingAmmo", Integer.MIN_VALUE);
                if (v != Integer.MIN_VALUE) {
                    ammo = v;
                }
            }
            if (ammo == null && WeaponLink.findMethod(type, "cachedRemainingAmmo") != null) {
                int v = WeaponLink.invokeInt(be, "cachedRemainingAmmo", Integer.MIN_VALUE);
                if (v != Integer.MIN_VALUE) {
                    ammo = v;
                }
            }
            
            
            
            Boolean hasPayload = null;
            java.lang.reflect.Method payloadGetter = WeaponLink.findMethod(type, "hasPayload");
            if (payloadGetter != null) {
                WeaponLink.InvokeResult payloadResult = WeaponLink.invokeDetailed(be, payloadGetter);
                if (payloadResult.ok() && payloadResult.value() instanceof Boolean b) {
                    hasPayload = b;
                }
            }
            
            long taovCd = taovCooldownMs(be, type);
            boolean unknownCooling = taovCd == COOLDOWN_MS_UNKNOWN;
            long cdForState = unknownCooling ? 1L : Math.max(0L, taovCd);
            int state = com.helicopter.firecontrol.control.WeaponHudStatus.decideState(
                    ammo, hasPayload, cdForState, ownCooldownMs);
            long cd = com.helicopter.firecontrol.control.WeaponHudStatus.effectiveCooldownMs(
                    unknownCooling ? 0L : taovCd, ownCooldownMs);
            return new WeaponReadiness(state, cd, name);
        } catch (Throwable t) {
            return new WeaponReadiness(
                    com.helicopter.firecontrol.control.WeaponHudStatus.STATE_UNKNOWN, 0L, name);
        }
    }

    









    private static long taovCooldownMs(BlockEntity be, Class<?> type) {
        try {
            if (WeaponLink.findMethod(type, "fireCooldownProgress") == null) {
                return 0L;
            }
            float progress = WeaponLink.invokeFloat(be, "fireCooldownProgress", -1.0f);
            if (!(progress > 1.0e-4f)) {
                return 0L;   
            }
            int maxTicks = readIntField(be, type, "fireCooldownMaxTicks", -1);
            if (maxTicks <= 0) {
                return COOLDOWN_MS_UNKNOWN;
            }
            return Math.max(1L, Math.round(progress * maxTicks * MS_PER_TICK));
        } catch (Throwable t) {
            return 0L;
        }
    }

    
    private static String displayNameOf(@Nullable BlockEntity be) {
        if (be == null) {
            return "武器";
        }
        try {
            Object name = WeaponLink.invokeGetter(be, "displayName");
            if (name != null) {
                String s = String.valueOf(name);
                if (!s.isBlank()) {
                    return s;
                }
            }
        } catch (Throwable ignored) {
            
        }
        return "武器";
    }

    
    private static int readIntField(Object target, Class<?> type, String fieldName, int def) {
        if (target == null || type == null || fieldName == null) {
            return def;
        }
        try {
            Class<?> c = type;
            int guard = 0;
            while (c != null && guard++ < 64) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    Object v = f.get(target);
                    return v instanceof Number n ? n.intValue() : def;
                } catch (NoSuchFieldException ignored) {
                    c = c.getSuperclass();
                }
            }
            return def;
        } catch (Throwable t) {
            return def;
        }
    }

    
    
    

    










    public static Object tryFireAt(@Nullable BlockEntity be, @Nullable Vector3dc target,
                                   String reason) {
        if (be == null) {
            return FireOutcome.failure("方块实体不存在");
        }
        if (target == null) {
            return FireOutcome.failure("目标点为空");
        }
        
        if (MianbaoWeaponCompat.isWeapon(be)) {
            return MianbaoWeaponCompat.tryFireAt(be, target, reason);
        }
        if (!ENABLE) {
            return FireOutcome.failure("武器接入已关闭(ENABLE_TAOV_WEAPON_LINK=false)");
        }
        String why = reason == null ? "hfc" : reason;
        try {
            if (WeaponLink.implementsInterfaceNamed(be.getClass(),
                    WeaponLink.TAOV_HANDLE_INTERFACE)) {
                return fireByHandle(be, target, why);
            }
            if (WeaponLink.hierarchyContainsClassNamed(be.getClass(),
                    WeaponLink.TAOV_LAUNCHER_BE)) {
                return fireByLauncher(be, why);
            }
            return FireOutcome.failure("不是 TAOV 武器方块");
        } catch (Throwable t) {
            warnReflectOnce("开火反射失败 @ " + be.getClass().getName(), t);
            return FireOutcome.failure("反射异常:" + WeaponLink.describeThrowable(t));
        }
    }

    
    public static FireOutcome resultOf(@Nullable Object raw) {
        return raw instanceof FireOutcome o ? o : FireOutcome.failure("无结果");
    }

    
    private static FireOutcome fireByHandle(BlockEntity be, Vector3dc target, String reason) {
        java.lang.reflect.Method m = WeaponLink.findMethod(be.getClass(), "tryFireAt",
                Vector3dc.class, String.class);
        if (m == null) {
            warnNoFireMethodOnce("AirWeaponHandle 上找不到 tryFireAt(Vector3dc,String)");
            return FireOutcome.failure("找不到 tryFireAt");
        }
        WeaponLink.InvokeResult r = WeaponLink.invokeDetailed(be, m, target, reason);
        if (!r.ok()) {
            warnReflectOnce("AirWeaponHandle.tryFireAt 抛异常", null);
            return FireOutcome.failure("反射异常:" + r.error());
        }
        Object res = r.value();
        if (res == null) {
            
            return FireOutcome.success("已调用 tryFireAt(无返回值)");
        }
        boolean ok = WeaponLink.invokeBoolean(res, "success", false);
        Object text = WeaponLink.invokeGetter(res, "statusText");
        if (text == null) {
            text = WeaponLink.invokeGetter(res, "message");
        }
        String detail = text == null ? "无状态文本" : String.valueOf(text);
        return new FireOutcome(ok, detail);
    }

    





    private static FireOutcome fireByLauncher(BlockEntity be, String reason) {
        
        
        int ammoBefore = WeaponLink.invokeInt(be, "remainingAmmo", -1);
        float cdBefore = WeaponLink.invokeFloat(be, "fireCooldownProgress", 0.0f);

        java.lang.reflect.Method once = WeaponLink.findMethod(be.getClass(),
                "tryFireOnce", String.class);
        if (once != null) {
            WeaponLink.InvokeResult r = WeaponLink.invokeDetailed(be, once, reason);
            if (!r.ok()) {
                warnReflectOnce("TAOV 发射器 tryFireOnce 不可调用", null);
            } else {
                int ammoAfter = WeaponLink.invokeInt(be, "remainingAmmo", -1);
                float cdAfter = WeaponLink.invokeFloat(be, "fireCooldownProgress", 0.0f);
                
                
                boolean ammoDropped = ammoBefore >= 0 && ammoAfter >= 0 && ammoAfter < ammoBefore;
                boolean cdRaised = cdAfter > cdBefore + 1.0e-4f;
                if (ammoDropped || cdRaised) {
                    return FireOutcome.success("已发射(弹药 " + ammoBefore + "→" + ammoAfter + ")");
                }
                return FireOutcome.failure("未发射(冷却中/无弹药/过热)");
            }
        }

        java.lang.reflect.Method burst = WeaponLink.findMethod(be.getClass(),
                "setPlantBurstInput", boolean.class);
        if (burst != null) {
            
            WeaponLink.invokeDetailed(be, burst, Boolean.FALSE);
            WeaponLink.InvokeResult r = WeaponLink.invokeDetailed(be, burst, Boolean.TRUE);
            if (r.ok()) {
                return FireOutcome.success("已提交突发队列(下一tick开火)");
            }
            warnReflectOnce("TAOV setPlantBurstInput 不可调用", null);
        }

        warnNoFireMethodOnce("TAOV 发射器找不到 tryFireOnce / setPlantBurstInput");
        return FireOutcome.failure("找不到开火方法");
    }

    
    
    

    














    public static double aimErrorDeg(@Nullable BlockEntity be, @Nullable Vector3dc dir) {
        if (be == null || dir == null) {
            return Double.NaN;
        }
        if (MianbaoWeaponCompat.isWeapon(be)) {
            return MianbaoWeaponCompat.aimErrorDeg(be, dir);
        }
        if (!ENABLE) {
            return Double.NaN;
        }
        try {
            if (WeaponLink.implementsInterfaceNamed(be.getClass(),
                    WeaponLink.TAOV_HANDLE_INTERFACE)) {
                return Double.NaN;
            }
            double len = Math.sqrt(dir.x() * dir.x() + dir.y() * dir.y() + dir.z() * dir.z());
            if (!(len > 1.0e-9)) {
                return Double.NaN;
            }
            double dx = dir.x() / len;
            double dy = dir.y() / len;
            double dz = dir.z() / len;

            
            Object front = WeaponLink.invokeGetter(be, "front");
            if (front instanceof Vector3dc f) {
                double fl = Math.sqrt(f.x() * f.x() + f.y() * f.y() + f.z() * f.z());
                if (fl > 1.0e-9) {
                    return angleDeg(dx, dy, dz, f.x() / fl, f.y() / fl, f.z() / fl);
                }
            }

            
            BlockState state = be.getBlockState();
            Direction facing = state.hasProperty(BlockStateProperties.FACING)
                    ? state.getValue(BlockStateProperties.FACING)
                    : null;
            if (facing == null) {
                return Double.NaN;
            }
            return angleDeg(dx, dy, dz,
                    facing.getStepX(), facing.getStepY(), facing.getStepZ());
        } catch (Throwable t) {
            return Double.NaN;
        }
    }

    
    private static double angleDeg(double ax, double ay, double az,
                                   double bx, double by, double bz) {
        double dot = ax * bx + ay * by + az * bz;
        dot = Math.max(-1.0, Math.min(1.0, dot));
        return Math.toDegrees(Math.acos(dot));
    }

    
    
    

    private static synchronized void warnReflectOnce(String what, @Nullable Throwable t) {
        if (warnedReflectFailure) {
            return;
        }
        warnedReflectFailure = true;
        HelicopterFireControl.LOGGER.warn("[武器] {}（本条只报一次；后续同类失败静默）", what, t);
    }

    private static synchronized void warnNoFireMethodOnce(String what) {
        if (warnedNoFireMethod) {
            return;
        }
        warnedNoFireMethod = true;
        HelicopterFireControl.LOGGER.warn("[武器] {}（本条只报一次）", what);
    }

    
    public static synchronized void resetWarnFlags() {
        warnedReflectFailure = false;
        warnedNoFireMethod = false;
    }
}
