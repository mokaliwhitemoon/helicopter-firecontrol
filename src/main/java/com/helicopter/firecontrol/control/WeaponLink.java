package com.helicopter.firecontrol.control;






























public final class WeaponLink {

    private WeaponLink() {
    }

    



    public static final boolean ENABLE_TAOV_WEAPON_LINK = true;

    
    
    
    
    
    
    
    
    
    
    
    

    
    
    
    
    
    
    
    
    

    
    public static final boolean ENFORCE_MISSILE_LOCK = false;

    
    public static final String MISSILE_LOCK_REQUIRED_REASON = "未锁定";

    








    public static boolean missileFireBlocked(boolean missileLike, boolean directorBound,
                                             boolean directorLocked, boolean requireLock) {
        if (!ENFORCE_MISSILE_LOCK) {
            return false;          
        }
        if (!requireLock) {
            return false;
        }
        if (!missileLike) {
            return false;          
        }
        if (!directorBound) {
            return false;          
        }
        return !directorLocked;
    }

    
    public static final double DEFAULT_AIM_DISTANCE = 400.0;

    
    public static final int DEFAULT_FIRE_COOLDOWN_MS = 200;

    
    public static final String TAOV_HANDLE_INTERFACE =
            "com.verr1.taov.core.airweapon.api.AirWeaponHandle";
    






    public static final String TAOV_LAUNCHER_BE =
            "com.verr1.taov.weapons.content.launcher.AbstractSingleSlotLauncher" + "Block" + "Entity";

    














    public static final String TAOV_DIRECTOR_BE =
            "com.verr1.taov.weapons.content.hellfire.HellFireDirector" + "Block" + "Entity";

    
    public static final String TAOV_WEAPON_HUD_BINDABLE =
            "com.verr1.taov.weapons.weaponhud.WeaponHudBindable";

    
    
    

    
    public static final String DIRECTOR_SYMBOL = "◎";

    
    public static final String DIRECTOR_UNKNOWN_TEXT = "--";

    






    public static String directorDistanceText(double meters) {
        if (!Double.isFinite(meters) || meters < 0.0) {
            return DIRECTOR_UNKNOWN_TEXT;
        }
        if (meters < 1000.0) {
            return Math.round(meters) + " m";
        }
        return String.format(java.util.Locale.ROOT, "%.1f km", meters / 1000.0);
    }

    
    public static String directorQualityText(double quality) {
        if (!Double.isFinite(quality)) {
            return DIRECTOR_UNKNOWN_TEXT;
        }
        double q = Math.max(0.0, Math.min(1.0, quality));
        return String.format(java.util.Locale.ROOT, "%.2f", q);
    }

    








    public static double directorDistance(double eyeX, double eyeY, double eyeZ,
                                          double tx, double ty, double tz) {
        if (!Double.isFinite(eyeX) || !Double.isFinite(eyeY) || !Double.isFinite(eyeZ)
                || !Double.isFinite(tx) || !Double.isFinite(ty) || !Double.isFinite(tz)) {
            return Double.NaN;
        }
        double dx = tx - eyeX;
        double dy = ty - eyeY;
        double dz = tz - eyeZ;
        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return Double.isFinite(d) ? d : Double.NaN;
    }

    
















    public static String directorLockLine(boolean known, boolean locked,
                                          double quality, double distanceM) {
        if (!known) {
            return DIRECTOR_SYMBOL + " 未知";
        }
        if (!locked) {
            return DIRECTOR_SYMBOL + " 未锁定";
        }
        return DIRECTOR_SYMBOL + " 已锁定  "
                + directorQualityText(quality) + "  " + directorDistanceText(distanceM);
    }

    
    
    

    





    public static double[] normalizeLook(double lx, double ly, double lz) {
        if (!Double.isFinite(lx) || !Double.isFinite(ly) || !Double.isFinite(lz)) {
            return null;
        }
        double len = Math.sqrt(lx * lx + ly * ly + lz * lz);
        if (!(len > 1.0e-9) || !Double.isFinite(len)) {
            return null;
        }
        return new double[]{lx / len, ly / len, lz / len};
    }

    






    public static double[] targetPoint(double ex, double ey, double ez,
                                       double[] dir, double distance) {
        if (dir == null || dir.length < 3) {
            return null;
        }
        if (!Double.isFinite(ex) || !Double.isFinite(ey) || !Double.isFinite(ez)) {
            return null;
        }
        double d = Double.isFinite(distance) && distance > 0.0 ? distance : DEFAULT_AIM_DISTANCE;
        return new double[]{
                ex + dir[0] * d,
                ey + dir[1] * d,
                ez + dir[2] * d
        };
    }

    
    public static double distance(double[] a, double[] b) {
        if (a == null || b == null || a.length < 3 || b.length < 3) {
            return 0.0;
        }
        double dx = a[0] - b[0];
        double dy = a[1] - b[1];
        double dz = a[2] - b[2];
        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return Double.isFinite(d) ? d : 0.0;
    }

    
    
    

    






    public static boolean cooldownReady(long nowMs, long lastMs, int cooldownMs) {
        if (cooldownMs <= 0) {
            return true;
        }
        if (lastMs == Long.MIN_VALUE) {
            return true;
        }
        long elapsed = nowMs - lastMs;
        
        
        return elapsed < 0 || elapsed >= cooldownMs;
    }

    
    
    

    



    public static boolean classPresent(String className) {
        if (className == null || className.isBlank()) {
            return false;
        }
        try {
            Class.forName(className, false, WeaponLink.class.getClassLoader());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    
    public static boolean implementsInterfaceNamed(Class<?> type, String interfaceName) {
        if (type == null || interfaceName == null) {
            return false;
        }
        try {
            return implementsInterfaceNamed(type, interfaceName, 0);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean implementsInterfaceNamed(Class<?> type, String name, int depth) {
        if (type == null || depth > 32) {
            return false;
        }
        for (Class<?> itf : type.getInterfaces()) {
            if (name.equals(itf.getName()) || implementsInterfaceNamed(itf, name, depth + 1)) {
                return true;
            }
        }
        return implementsInterfaceNamed(type.getSuperclass(), name, depth + 1);
    }

    
    public static boolean hierarchyContainsClassNamed(Class<?> type, String className) {
        if (type == null || className == null) {
            return false;
        }
        try {
            Class<?> c = type;
            int guard = 0;
            while (c != null && guard++ < 64) {
                if (className.equals(c.getName())) {
                    return true;
                }
                c = c.getSuperclass();
            }
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    
    public static java.lang.reflect.Method findMethod(Class<?> type, String name,
                                                      Class<?>... params) {
        if (type == null || name == null) {
            return null;
        }
        try {
            Class<?> c = type;
            int guard = 0;
            while (c != null && guard++ < 64) {
                try {
                    java.lang.reflect.Method m = c.getDeclaredMethod(name, params);
                    m.setAccessible(true);   
                    return m;
                } catch (NoSuchMethodException ignored) {
                    c = c.getSuperclass();
                }
            }
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    
    public static Object invokeQuiet(Object target, java.lang.reflect.Method m, Object... args) {
        if (target == null || m == null) {
            return null;
        }
        try {
            return m.invoke(target, args);
        } catch (Throwable t) {
            return null;
        }
    }

    





    public record InvokeResult(boolean ok, Object value, String error) {
    }

    
    public static InvokeResult invokeDetailed(Object target,
                                              java.lang.reflect.Method m,
                                              Object... args) {
        if (target == null || m == null) {
            return new InvokeResult(false, null, "方法不存在");
        }
        try {
            return new InvokeResult(true, m.invoke(target, args), null);
        } catch (java.lang.reflect.InvocationTargetException e) {
            return new InvokeResult(false, null, describeThrowable(e.getCause() == null ? e : e.getCause()));
        } catch (Throwable t) {
            return new InvokeResult(false, null, describeThrowable(t));
        }
    }

    
    public static int invokeInt(Object target, String name, int def) {
        Object v = invokeQuiet(target, findMethod(target == null ? null : target.getClass(), name));
        return v instanceof Number ? ((Number) v).intValue() : def;
    }

    public static float invokeFloat(Object target, String name, float def) {
        Object v = invokeQuiet(target, findMethod(target == null ? null : target.getClass(), name));
        return v instanceof Number ? ((Number) v).floatValue() : def;
    }

    public static boolean invokeBoolean(Object target, String name, boolean def) {
        Object v = invokeQuiet(target, findMethod(target == null ? null : target.getClass(), name));
        return v instanceof Boolean ? (Boolean) v : def;
    }

    
    public static Object invokeGetter(Object target, String name) {
        return invokeQuiet(target, findMethod(target == null ? null : target.getClass(), name));
    }

    
    public static String describeThrowable(Throwable t) {
        if (t == null) {
            return "null";
        }
        String msg = t.getMessage();
        return msg == null || msg.isBlank()
                ? t.getClass().getName()
                : t.getClass().getName() + ": " + msg;
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final double NOSE_MARKER_DEFAULT_MIN_RADIUS_PX = 40.0;

    
    public static final double NOSE_MARKER_DEFAULT_EDGE_DEG = 85.0;

    












    public static double noseMarkerRadiusPx(double angleDeg, double focalPx,
                                            double minRadiusPx, double edgeDeg) {
        if (!Double.isFinite(focalPx) || focalPx <= 0.0) {
            return Double.NaN;
        }
        double rMin = (Double.isFinite(minRadiusPx) && minRadiusPx >= 0.0)
                ? minRadiusPx : NOSE_MARKER_DEFAULT_MIN_RADIUS_PX;
        double edge = (Double.isFinite(edgeDeg) && edgeDeg > 0.0 && edgeDeg < 90.0)
                ? edgeDeg : NOSE_MARKER_DEFAULT_EDGE_DEG;
        double a = Double.isFinite(angleDeg) ? Math.max(0.0, Math.min(edge, angleDeg)) : 0.0;
        double raw = focalPx * Math.tan(Math.toRadians(a));
        if (!Double.isFinite(raw)) {
            raw = 0.0;
        }
        return Math.max(rMin, raw);
    }

    
    public static boolean noseMarkerAtEdge(double angleDeg, double edgeDeg) {
        double edge = (Double.isFinite(edgeDeg) && edgeDeg > 0.0 && edgeDeg < 90.0)
                ? edgeDeg : NOSE_MARKER_DEFAULT_EDGE_DEG;
        return Double.isFinite(angleDeg) && angleDeg >= edge;
    }

    




















    public static double[] noseMarkerOffsetPx(double angleDeg, double rawSx, double rawSy,
                                              double focalPx, double minRadiusPx,
                                              double edgeDeg, double halfWidthPx,
                                              double halfHeightPx) {
        if (!Double.isFinite(focalPx) || focalPx <= 0.0
                || !Double.isFinite(halfWidthPx) || !Double.isFinite(halfHeightPx)
                || halfWidthPx <= 0.0 || halfHeightPx <= 0.0) {
            return null;
        }
        double[] dir = normalizeScreenOffset(rawSx, rawSy);
        if (dir == null) {
            
            return new double[]{0.0, 0.0, 0.0};
        }
        double rMin = (Double.isFinite(minRadiusPx) && minRadiusPx >= 0.0)
                ? minRadiusPx : NOSE_MARKER_DEFAULT_MIN_RADIUS_PX;
        double edge = (Double.isFinite(edgeDeg) && edgeDeg > 0.0 && edgeDeg < 90.0)
                ? edgeDeg : NOSE_MARKER_DEFAULT_EDGE_DEG;
        boolean atEdge = noseMarkerAtEdge(angleDeg, edge);
        double radius = noseMarkerRadiusPx(angleDeg, focalPx, rMin, edge);
        if (!Double.isFinite(radius)) {
            radius = rMin;
        }
        double dx = dir[0] * radius;
        double dy = dir[1] * radius;
        boolean clamped = atEdge;
        if (!atEdge) {
            double ax = Math.abs(dx);
            double ay = Math.abs(dy);
            if (ax > halfWidthPx || ay > halfHeightPx) {
                double t = Math.min(ax > 1.0e-9 ? halfWidthPx / ax : Double.MAX_VALUE,
                        ay > 1.0e-9 ? halfHeightPx / ay : Double.MAX_VALUE);
                dx *= t;
                dy *= t;
                clamped = true;
            }
        } else {
            
            double ax = Math.abs(dir[0]);
            double ay = Math.abs(dir[1]);
            double t = Math.min(ax > 1.0e-9 ? halfWidthPx / ax : Double.MAX_VALUE,
                    ay > 1.0e-9 ? halfHeightPx / ay : Double.MAX_VALUE);
            if (!Double.isFinite(t) || t <= 0.0) {
                t = Math.min(halfWidthPx, halfHeightPx);
            }
            dx = dir[0] * t;
            dy = dir[1] * t;
        }
        return new double[]{dx, dy, clamped ? 1.0 : 0.0};
    }

    







    public static double[] normalizeScreenOffset(double dx, double dy) {
        if (!Double.isFinite(dx) || !Double.isFinite(dy)) {
            return null;
        }
        double len = Math.hypot(dx, dy);
        if (!(len > 1.0e-9) || !Double.isFinite(len)) {
            return null;
        }
        return new double[]{dx / len, dy / len};
    }

    







    public static double noseMarkerAngleDeg(double noseX, double noseY, double noseZ,
                                            double viewX, double viewY, double viewZ) {
        double[] n = normalizeLook(noseX, noseY, noseZ);
        double[] v = normalizeLook(viewX, viewY, viewZ);
        if (n == null || v == null) {
            return Double.NaN;
        }
        double dot = n[0] * v[0] + n[1] * v[1] + n[2] * v[2];
        dot = Math.max(-1.0, Math.min(1.0, dot));
        return Math.toDegrees(Math.acos(dot));
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    











    public static double[] noseMarkerScreenRaw(double nx, double ny, double nz,
                                               double fwdX, double fwdY, double fwdZ,
                                               double upX, double upY, double upZ,
                                               double leftX, double leftY, double leftZ) {
        double[] n = normalizeLook(nx, ny, nz);
        if (n == null) {
            return null;
        }
        if (!Double.isFinite(fwdX) || !Double.isFinite(fwdY) || !Double.isFinite(fwdZ)
                || !Double.isFinite(upX) || !Double.isFinite(upY) || !Double.isFinite(upZ)
                || !Double.isFinite(leftX) || !Double.isFinite(leftY) || !Double.isFinite(leftZ)) {
            return null;
        }
        
        double rightX = -leftX;
        double rightY = -leftY;
        double rightZ = -leftZ;
        double sx = n[0] * rightX + n[1] * rightY + n[2] * rightZ;
        double sy = -(n[0] * upX + n[1] * upY + n[2] * upZ);   
        if (!Double.isFinite(sx) || !Double.isFinite(sy)) {
            return null;
        }
        return new double[]{sx, sy};
    }

    




    public static double[] noseMarkerScreenDir(double nx, double ny, double nz,
                                               double fwdX, double fwdY, double fwdZ,
                                               double upX, double upY, double upZ,
                                               double leftX, double leftY, double leftZ) {
        double[] raw = noseMarkerScreenRaw(nx, ny, nz, fwdX, fwdY, fwdZ,
                upX, upY, upZ, leftX, leftY, leftZ);
        return raw == null ? null : normalizeScreenOffset(raw[0], raw[1]);
    }

    









    public static double angleFromScreenOffset(double sx, double sy) {
        if (!Double.isFinite(sx) || !Double.isFinite(sy)) {
            return Double.NaN;
        }
        double len = Math.hypot(sx, sy);
        len = Math.max(0.0, Math.min(1.0, len));
        return Math.toDegrees(Math.asin(len));
    }

    
    
    
    
    
    
    
    
    

    
    public static final int DIRECTOR_BOX_NONE = 0;
    
    public static final int DIRECTOR_BOX_UNLOCKED = 1;
    
    public static final int DIRECTOR_BOX_LOCKED = 2;

    






    public static int directorBoxState(boolean targetValid, boolean locked) {
        if (!targetValid) {
            return DIRECTOR_BOX_NONE;   
        }
        return locked ? DIRECTOR_BOX_LOCKED : DIRECTOR_BOX_UNLOCKED;
    }
}
