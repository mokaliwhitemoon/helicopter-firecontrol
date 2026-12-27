package com.helicopter.firecontrol.client;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;








public final class ClientVisualTiltDirector {

    private static final double TAU_SEC = 0.15;
    private static final double MAX_RATE_DEG_PER_SEC = 45.0;
    private static final double SNAP_EPS_DEG = 0.05;

    private static final class Entry {
        final Quaternionf current = new Quaternionf();
        final Quaternionf target = new Quaternionf();
        boolean targetActive = false;
        long lastNanos = System.nanoTime();
    }

    private record Key(ResourceKey<Level> dimension, long posLong) {
        static Key of(Level level, BlockPos pos) {
            return new Key(level.dimension(), pos.asLong());
        }
    }

    private static final Map<Key, Entry> ENTRIES = new ConcurrentHashMap<>();

    private ClientVisualTiltDirector() {
    }

    
    public static void setTarget(Level level, BlockPos pos, double[] dir) {
        if (level == null || pos == null || dir == null || dir.length < 3) {
            return;
        }
        Quaternionf target = quatFromUp(dir);
        if (target == null) {
            return;
        }
        Entry e = ENTRIES.computeIfAbsent(Key.of(level, pos), k -> new Entry());
        synchronized (e) {
            e.target.set(target);
            e.targetActive = true;
        }
    }

    
    public static void clearTarget(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return;
        }
        Entry e = ENTRIES.get(Key.of(level, pos));
        if (e == null) {
            return;
        }
        synchronized (e) {
            e.targetActive = false;
            e.target.identity();
        }
    }

    
    public static Quaternionf get(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return null;
        }
        Entry e = ENTRIES.get(Key.of(level, pos));
        if (e == null) {
            return null;
        }
        synchronized (e) {
            step(e);
            if (!e.targetActive && angleDeg(e.current, e.target) <= SNAP_EPS_DEG) {
                e.current.identity();
                return null;
            }
            if (angleDeg(e.current, e.target) <= SNAP_EPS_DEG) {
                e.current.set(e.target);
            }
            return new Quaternionf(e.current);
        }
    }

    
    public static Quaternionf compose(Level level, BlockPos pos, Quaternionf physical) {
        Quaternionf visual = get(level, pos);
        if (physical == null) {
            return visual == null ? new Quaternionf() : visual;
        }
        if (visual == null) {
            return new Quaternionf(physical);
        }
        return new Quaternionf(physical).mul(visual);
    }

    private static void step(Entry e) {
        long now = System.nanoTime();
        double dt = Math.max(0.0, Math.min(0.10, (now - e.lastNanos) * 1.0e-9));
        e.lastNanos = now;
        if (dt <= 0.0) {
            return;
        }
        Quaternionf tgt = e.targetActive ? e.target : IDENTITY;
        double deltaDeg = angleDeg(e.current, tgt);
        if (deltaDeg <= SNAP_EPS_DEG) {
            e.current.set(tgt);
            return;
        }
        double alpha = 1.0 - Math.exp(-dt / TAU_SEC);
        double maxStepRad = Math.toRadians(MAX_RATE_DEG_PER_SEC * dt);
        double maxFrac = Math.min(1.0, maxStepRad / Math.max(1.0e-9, Math.toRadians(deltaDeg)));
        double frac = Math.min(alpha, maxFrac);
        e.current.slerp(tgt, (float) Math.max(0.0, Math.min(1.0, frac)));
        e.current.normalize();
    }

    private static Quaternionf quatFromUp(double[] dir) {
        double x = dir[0], y = dir[1], z = dir[2];
        double len = Math.sqrt(x * x + y * y + z * z);
        if (!(len > 1.0e-9) || !Double.isFinite(len)) {
            return null;
        }
        x /= len;
        y /= len;
        z /= len;
        y = Math.max(-1.0, Math.min(1.0, y));
        Quaternionf q = new Quaternionf();
        if (y > 0.999999) {
            q.identity();
            return q;
        }
        
        double ax = z, ay = 0.0, az = -x;
        double alen = Math.sqrt(ax * ax + ay * ay + az * az);
        if (!(alen > 1.0e-9)) {
            q.identity();
            return q;
        }
        double angle = Math.acos(y);
        q.rotationAxis((float) angle, (float) (ax / alen), (float) (ay / alen), (float) (az / alen));
        return q;
    }

    private static double angleDeg(Quaternionf a, Quaternionf b) {
        double dot = a.x * b.x + a.y * b.y + a.z * b.z + a.w * b.w;
        dot = Math.max(-1.0, Math.min(1.0, Math.abs(dot)));
        return Math.toDegrees(2.0 * Math.acos(dot));
    }

    private static final Quaternionf IDENTITY = new Quaternionf();
}
