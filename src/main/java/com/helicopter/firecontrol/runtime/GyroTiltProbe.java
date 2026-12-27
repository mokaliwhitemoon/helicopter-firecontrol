package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.control.TiltGeometry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.joml.Vector3d;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;



























public final class GyroTiltProbe {

    private GyroTiltProbe() {
    }

    
    private static final Map<Class<?>, Field[]> FIELD_CACHE = new ConcurrentHashMap<>();

    
    private static long lastLogTick = Long.MIN_VALUE;

    
    private static final int LOG_INTERVAL = 20;

    
    public static volatile boolean enabled = false;

    
    public static volatile String lastVerdict = "";

    







    public static void probe(Level level, BlockPos pos, org.joml.Quaterniondc pose, long gameTime) {
        if (!enabled || level == null || pos == null) {
            return;
        }
        if (lastLogTick != Long.MIN_VALUE && gameTime - lastLogTick < LOG_INTERVAL) {
            return;
        }
        try {
            BlockEntity be = level.getBlockEntity(pos);
            if (be == null) {
                return;
            }
            Field[] f = fieldsOf(be.getClass());
            if (f == null) {
                return;
            }
            Vector3d tilt = readVec(be, f[0]);
            Vector3d normal = readVec(be, f[1]);
            if (tilt == null || normal == null) {
                return;
            }

            
            Vector3d bodyUpInBody = TiltGeometry.worldUpInBody(pose, new Vector3d(0, 1, 0));

            
            double bodyTiltDeg = TiltGeometry.angleDeg(
                    pose == null ? new Vector3d(0, 1, 0) : pose.transform(new Vector3d(0, 1, 0)),
                    new Vector3d(0, 1, 0));

            double tiltVsNormal = TiltGeometry.angleDeg(tilt, normal);

            
            
            
            
            lastLogTick = gameTime;
            if (bodyTiltDeg <= 3.0 && tiltVsNormal <= 3.0) {
                lastVerdict = "平坦（机身≈0°，桨≈0°）—— 无法判定，请把飞机弄歪";
                return;
            }

            TiltGeometry.Verdict v = TiltGeometry.classify(tilt, normal, bodyUpInBody, 8.0);
            lastVerdict = v.describe();

            HelicopterFireControl.LOGGER.info(
                    "[倾斜探针] {} tilt=({},{},{}) normal=({},{},{})\n"
                            + "           与「机体系的世界竖直」差 {}°　与「机身原本朝向」差 {}°\n"
                            + "           机身当前相对世界倾斜 {}°　→ {}",
                    shortPos(pos),
                    f2(tilt.x), f2(tilt.y), f2(tilt.z),
                    f2(normal.x), f2(normal.y), f2(normal.z),
                    f1(v.angleToWorldUpDeg()), f1(v.angleToBodyDeg()),
                    f1(bodyTiltDeg),
                    v.describe());
        } catch (Throwable t) {
            
            if (enabled) {
                HelicopterFireControl.LOGGER.debug("[倾斜探针] 读取失败 @ {}", pos, t);
            }
        }
    }

    
    private static Field[] fieldsOf(Class<?> cls) {
        return FIELD_CACHE.computeIfAbsent(cls, c -> {
            try {
                Field tilt = findField(c, "tiltVector");
                Field normal = findField(c, "blockNormal");
                if (tilt == null || normal == null) {
                    return new Field[0];
                }
                tilt.setAccessible(true);
                normal.setAccessible(true);
                return new Field[]{tilt, normal};
            } catch (Throwable t) {
                return new Field[0];
            }
        });
    }

    
    private static Field findField(Class<?> c, String name) {
        for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
            try {
                return k.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                
            }
        }
        return null;
    }

    private static Vector3d readVec(Object target, Field f) {
        if (f == null) {
            return null;
        }
        try {
            Object v = f.get(target);
            if (v instanceof Vector3d vec) {
                return new Vector3d(vec);
            }
        } catch (Throwable ignored) {
            
        }
        return null;
    }

    private static String f1(double v) {
        return Double.isFinite(v) ? String.format(java.util.Locale.ROOT, "%.1f", v) : "NaN";
    }

    private static String f2(double v) {
        return Double.isFinite(v) ? String.format(java.util.Locale.ROOT, "%.2f", v) : "NaN";
    }

    private static String shortPos(BlockPos p) {
        return (p.getX() & 0xFFF) + "," + p.getY() + "," + (p.getZ() & 0xFFF);
    }
}
