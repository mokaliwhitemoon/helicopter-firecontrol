package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.control.PhysicsGuard;
import dev.ryanhcode.sable.api.physics.force.QueuedForceGroup;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.neoforge.event.ForgeSablePrePhysicsTickEvent;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;































@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID)
public final class PhysicsTickProbe {

    private PhysicsTickProbe() {
    }

    
    private static final int CHECK_EVERY = 40;

    
    private static long eventCount = 0L;

    
    private static final Map<UUID, Boolean> LAST_FINITE = new HashMap<>();

    
    private static final Map<UUID, Boolean> NAN_REPORTED = new HashMap<>();

    private static Boolean enabledCache;

    @SubscribeEvent
    public static void onPrePhysics(ForgeSablePrePhysicsTickEvent event) {
        eventCount++;

        if (enabledCache == null) {
            enabledCache = PhysicsGuard.flag("physicsprobe", false);
            if (enabledCache) {
                HelicopterFireControl.LOGGER.info(
                        "[物理探针] 已启用（只读）。每 {} 次事件检查一次。", CHECK_EVERY);
            }
        }
        if (!enabledCache) {
            return;
        }
        
        

        try {
            check(event);
        } catch (Throwable t) {
            
            HelicopterFireControl.LOGGER.debug("[物理探针] 检查异常", t);
        }
    }

    
    private static void check(ForgeSablePrePhysicsTickEvent event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }

        double dt = event.getTimeStep();
        if (!Double.isFinite(dt)) {
            HelicopterFireControl.LOGGER.warn("[物理探针] ★ timeStep 非有限: {}", dt);
        }

        int total = 0;
        int badPose = 0;
        int badForce = 0;

        StringBuilder detail = new StringBuilder();
        java.util.Set<UUID> seen = new java.util.HashSet<>();   
        for (ServerLevel level : server.getAllLevels()) {
            SubLevelContainer container;
            try {
                container = SubLevelContainer.getContainer(level);
            } catch (Throwable t) {
                continue;
            }
            if (container == null) {
                continue;
            }
            for (SubLevel sl : container.getAllSubLevels()) {
                total++;
                if (sl.isRemoved()) {
                    continue;
                }
                UUID id = sl.getUniqueId();
                seen.add(id);

                
                boolean poseFinite = isPoseFinite(sl);
                if (!poseFinite) {
                    badPose++;
                    noteTransition(id, detail);
                }
                LAST_FINITE.put(id, poseFinite);

                
                if (sl instanceof ServerSubLevel ssl) {
                    ForceStats fs = forceStats(ssl);
                    if (!fs.allFinite) {
                        badForce++;
                        detail.append(" [力非有限 ").append(shortId(id)).append("]");
                    }
                    if (fs.count > 0) {
                        detail.append(" ").append(shortId(id))
                                .append(":pose=").append(poseFinite ? "OK" : "NaN")
                                .append(",力=").append(fs.count)
                                .append(",max|F|=").append(fmt(fs.maxMagnitude));
                    }
                }
            }
        }

        
        
        LAST_FINITE.keySet().retainAll(seen);
        NAN_REPORTED.keySet().retainAll(seen);

        boolean problem = badPose > 0 || badForce > 0;
        if (problem || eventCount % (CHECK_EVERY * 10L) == 0) {
            HelicopterFireControl.LOGGER.info(
                    "[物理探针] 事件#{} dt={} 结构={} 坏姿态={} 坏力={}{}",
                    eventCount, fmt(dt), total, badPose, badForce,
                    detail.length() == 0 ? "" : "\n   " + detail);
        }
    }

    
    private static boolean isPoseFinite(SubLevel sl) {
        try {
            var pose = sl.logicalPose();
            if (pose == null) {
                return false;
            }
            Vector3dc p = pose.position();
            Quaterniondc q = pose.orientation();
            return p != null && q != null
                    && Double.isFinite(p.x()) && Double.isFinite(p.y()) && Double.isFinite(p.z())
                    && Double.isFinite(q.x()) && Double.isFinite(q.y())
                    && Double.isFinite(q.z()) && Double.isFinite(q.w());
        } catch (Throwable t) {
            return false;
        }
    }

    
    private record ForceStats(int count, double maxMagnitude, boolean allFinite) {
    }

    private static ForceStats forceStats(ServerSubLevel ssl) {
        int count = 0;
        double max = 0.0;
        boolean finite = true;
        try {
            var groups = ssl.getQueuedForceGroups();
            if (groups == null) {
                return new ForceStats(0, 0, true);
            }
            for (QueuedForceGroup g : groups.values()) {
                var list = g.getRecordedPointForces();
                if (list == null) {
                    continue;
                }
                for (var pf : list) {
                    count++;
                    Vector3dc f = pf.force();
                    Vector3dc pt = pf.point();
                    if (f == null || pt == null) {
                        finite = false;
                        continue;
                    }
                    if (!Double.isFinite(f.x()) || !Double.isFinite(f.y()) || !Double.isFinite(f.z())
                            || !Double.isFinite(pt.x()) || !Double.isFinite(pt.y())
                            || !Double.isFinite(pt.z())) {
                        finite = false;
                        continue;
                    }
                    double m = Math.sqrt(f.x() * f.x() + f.y() * f.y() + f.z() * f.z());
                    if (m > max) {
                        max = m;
                    }
                }
            }
        } catch (Throwable t) {
            return new ForceStats(count, max, finite);
        }
        return new ForceStats(count, max, finite);
    }

    










    private static void noteTransition(UUID id, StringBuilder detail) {
        Boolean prev = LAST_FINITE.get(id);
        boolean alreadyReported = Boolean.TRUE.equals(NAN_REPORTED.get(id));
        if (!alreadyReported) {
            NAN_REPORTED.put(id, true);
            if (prev == null) {
                HelicopterFireControl.LOGGER.warn(
                        "[物理探针] ★★ 结构 {} 首次观察时【已经】是非有限值（无法判断何时转坏）",
                        shortId(id));
            } else {
                HelicopterFireControl.LOGGER.warn(
                        "[物理探针] ★★ 结构 {} 由有限【转为】非有限（本物理子步）", shortId(id));
            }
            detail.append(" [★非有限 ").append(shortId(id)).append("]");
        }
    }

    private static String shortId(UUID id) {
        return id == null ? "?" : id.toString().substring(0, 8);
    }

    private static String fmt(double v) {
        if (!Double.isFinite(v)) {
            return String.valueOf(v);
        }
        return String.format(Locale.ROOT, "%.3f", v);
    }
}
