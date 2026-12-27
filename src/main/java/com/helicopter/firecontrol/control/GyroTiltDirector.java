package com.helicopter.firecontrol.control;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;



































public final class GyroTiltDirector {

    
























    public static final double DRIVING_DAMPING_SCALE = 0.7;

    private GyroTiltDirector() {
    }

    










    public static final long TTL_MILLIS = 200L;

    
    private static final class Entry {
        final double x;
        final double y;
        final double z;
        final long expiresAtMillis;

        Entry(double x, double y, double z, long expiresAtMillis) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.expiresAtMillis = expiresAtMillis;
        }
    }

    private static final ConcurrentHashMap<String, Entry> TARGETS = new ConcurrentHashMap<>();

    
    private static final long PURGE_INTERVAL_MILLIS = 5000L;

    private static volatile long lastPurgeMillis = 0L;

    





    public static String keyOf(String dimensionId, long posLong) {
        return (dimensionId == null ? "?" : dimensionId) + "@" + posLong;
    }

    









    public static void set(Object level, Object pos, double[] localDir) {
        String key = keyOf(level, pos);
        if (key == null || localDir == null || localDir.length < 3) {
            return;
        }
        double x = localDir[0];
        double y = localDir[1];
        double z = localDir[2];
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            return;
        }
        double len = Math.sqrt(x * x + y * y + z * z);
        if (!Double.isFinite(len) || len < 1.0e-6) {
            return;
        }
        TARGETS.put(key, new Entry(x / len, y / len, z / len,
                System.currentTimeMillis() + TTL_MILLIS));
        maybePurge();
    }

    





    public static double[] get(Object level, Object pos) {
        String key = keyOf(level, pos);
        if (key == null) {
            return null;
        }
        Entry e = TARGETS.get(key);
        if (e == null) {
            return null;
        }
        if (System.currentTimeMillis() > e.expiresAtMillis) {
            TARGETS.remove(key, e);
            return null;
        }
        return new double[]{e.x, e.y, e.z};
    }

    




    public static void clear(Object level, Object pos) {
        String key = keyOf(level, pos);
        if (key != null) {
            TARGETS.remove(key);
        }
    }

    
    public static int size() {
        purgeExpired();
        return TARGETS.size();
    }

    
    public static void clearAll() {
        TARGETS.clear();
    }

    












    private static String keyOf(Object level, Object pos) {
        if (!(level instanceof net.minecraft.world.level.Level lvl)
                || !(pos instanceof net.minecraft.core.BlockPos bp)) {
            return null;
        }
        String side = lvl.isClientSide ? "C|" : "S|";
        return keyOf(side + lvl.dimension().location(), bp.asLong());
    }

    
    private static void maybePurge() {
        long now = System.currentTimeMillis();
        if (now - lastPurgeMillis < PURGE_INTERVAL_MILLIS) {
            return;
        }
        lastPurgeMillis = now;
        purgeExpired();
    }

    private static void purgeExpired() {
        long now = System.currentTimeMillis();
        for (Map.Entry<String, Entry> e : TARGETS.entrySet()) {
            if (now > e.getValue().expiresAtMillis) {
                TARGETS.remove(e.getKey(), e.getValue());
            }
        }
    }
}
