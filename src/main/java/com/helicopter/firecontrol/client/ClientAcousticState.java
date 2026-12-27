package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.network.HelicopterAcousticPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;








public final class ClientAcousticState {

    public record Snapshot(BlockPos controllerPos, double x, double y, double z,
                           int rpmPercent, int collectivePercent, long receivedAtMs) {
    }

    private static final Map<BlockPos, Snapshot> STATES = new ConcurrentHashMap<>();
    private static final long STALE_MS = 1500L;

    private ClientAcousticState() {
    }

    public static void accept(HelicopterAcousticPayload payload) {
        BlockPos pos = payload.controllerPos().immutable();
        double x = payload.x();
        double y = payload.y();
        double z = payload.z();
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            return;
        }
        int rpm = Math.max(0, Math.min(100, payload.rpmPercent()));
        int collective = Math.max(0, Math.min(100, payload.collectivePercent()));
        STATES.put(pos, new Snapshot(pos, x, y, z, rpm, collective,
                System.currentTimeMillis()));
    }

    


    public static Snapshot nearest(Vec3 playerPos, double maxDistance) {
        if (playerPos == null) {
            return null;
        }
        long now = System.currentTimeMillis();
        double maxSq = maxDistance * maxDistance;
        Snapshot best = null;
        double bestSq = Double.MAX_VALUE;
        for (Map.Entry<BlockPos, Snapshot> e : STATES.entrySet()) {
            Snapshot s = e.getValue();
            if (now - s.receivedAtMs() > STALE_MS) {
                STATES.remove(e.getKey(), s);
                continue;
            }
            double dx = playerPos.x - s.x();
            double dy = playerPos.y - s.y();
            double dz = playerPos.z - s.z();
            double dSq = dx * dx + dy * dy + dz * dz;
            if (dSq <= maxSq && dSq < bestSq) {
                bestSq = dSq;
                best = s;
            }
        }
        return best;
    }

    
    public static void clear() {
        STATES.clear();
    }
}
