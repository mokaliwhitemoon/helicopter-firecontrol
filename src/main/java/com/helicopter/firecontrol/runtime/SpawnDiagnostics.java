package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

































@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID)
public final class SpawnDiagnostics {

    
    private static final int TICKS_PER_SECOND = 20;

    
    private static final int[] FOLLOW_UP_SECONDS = {2, 4, 6};

    
    private static final int TRACE_INTERVAL_TICKS = 5;
    private static final int TRACE_TOTAL_TICKS = 40;

    
    private record Pending(long loginElapsedTicks, int[] nextFollowUpIdx, int nextTraceTick) {
    }

    private static final class Tracked {
        final UUID playerId;
        final long startGameTime;
        int nextFollowUpIndex;
        int nextTraceTick;
        int traceInterval;

        Tracked(UUID playerId, long startGameTime) {
            this.playerId = playerId;
            this.startGameTime = startGameTime;
            this.nextFollowUpIndex = 0;
            this.nextTraceTick = 0;
            this.traceInterval = TRACE_INTERVAL_TICKS;
        }
    }

    
    private static final Map<UUID, Tracked> TRACKED = new ConcurrentHashMap<>();

    
    private static volatile long lastFailureLogMs = 0L;

    private SpawnDiagnostics() {
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        try {
            
            
            PilotSeatGuard.restoreOnLogin(player);

            ServerLevel level = player.serverLevel();
            BlockPos spawn = level.getSharedSpawnPos();
            double px = player.getX();
            double py = player.getY();
            double pz = player.getZ();

            HelicopterFireControl.LOGGER.info(
                    "[出生诊断] 世界={} 世界出生点=({}, {}, {}) 玩家=({}, {}, {}) "
                            + "\u2192 判定={}",
                    level.dimension().location(),
                    spawn.getX(), spawn.getY(), spawn.getZ(),
                    fmt(px), fmt(py), fmt(pz),
                    verdict(spawn, py));

            
            TRACKED.put(player.getUUID(), new Tracked(player.getUUID(), level.getGameTime()));
        } catch (Throwable t) {
            logFailure("onPlayerLoggedIn", t);
        }
    }

    









    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (TRACKED.isEmpty()) {
            return;
        }
        try {
            for (Tracked t : TRACKED.values()) {
                ServerPlayer player = event.getServer().getPlayerList().getPlayer(t.playerId);
                if (player == null) {
                    continue;   
                }
                long now = player.serverLevel().getGameTime();
                long elapsed = now - t.startGameTime;
                if (elapsed < 0) {
                    t = new Tracked(t.playerId, now);   
                    TRACKED.put(t.playerId, t);
                    continue;
                }
                while (t.nextFollowUpIndex < FOLLOW_UP_SECONDS.length
                        && elapsed >= (long) FOLLOW_UP_SECONDS[t.nextFollowUpIndex] * TICKS_PER_SECOND) {
                    int secs = FOLLOW_UP_SECONDS[t.nextFollowUpIndex++];
                    logFollowUp(player, secs);
                }
                if (elapsed <= TRACE_TOTAL_TICKS && elapsed >= t.nextTraceTick) {
                    logTrace(player, elapsed);
                    t.nextTraceTick += TRACE_INTERVAL_TICKS;
                }
                if (t.nextFollowUpIndex >= FOLLOW_UP_SECONDS.length
                        && elapsed > TRACE_TOTAL_TICKS) {
                    TRACKED.remove(t.playerId);   
                }
            }
        } catch (Throwable t) {
            logFailure("onServerTick", t);
        }
    }

    private static void logFollowUp(ServerPlayer player, int seconds) {
        HelicopterFireControl.LOGGER.info(
                "[出生诊断] +{}s 玩家=({}, {}, {}) 下落速度={} m/s 在载具上={}",
                seconds, fmt(player.getX()), fmt(player.getY()), fmt(player.getZ()),
                fmt(player.getDeltaMovement().y), player.isPassenger());
    }

    private static void logTrace(ServerPlayer player, long elapsedTicks) {
        boolean onSub = false;
        try {
            onSub = dev.ryanhcode.sable.Sable.HELPER
                    .getContaining(player.serverLevel(), player.blockPosition()) != null;
        } catch (Throwable ignored) {
            
        }
        HelicopterFireControl.LOGGER.info(
                "[出生追踪] +{}t 玩家=({}, {}, {}) 在载具上={} 在子层级上={} 骑乘={}",
                elapsedTicks, fmt(player.getX()), fmt(player.getY()), fmt(player.getZ()),
                player.isPassenger(), onSub,
                player.getVehicle() != null
                        ? player.getVehicle().getClass().getSimpleName() : "-");
    }

    private static void logFailure(String where, Throwable t) {
        long now = System.currentTimeMillis();
        if (now - lastFailureLogMs < 5000L) {
            return;
        }
        lastFailureLogMs = now;
        HelicopterFireControl.LOGGER.warn("[出生诊断] {} 异常（诊断本身不影响游戏）", where, t);
    }

    private static String verdict(BlockPos spawn, double playerY) {
        double dy = playerY - spawn.getY();
        if (Math.abs(dy) <= 2.0) {
            return "正常（与世界出生点一致）";
        }
        if (dy > 2.0) {
            return "玩家比出生点高 " + fmt(dy) + " 格（玩家被抬高/骑乘残留）";
        }
        return "玩家比出生点低 " + fmt(-dy) + " 格";
    }

    private static String fmt(double v) {
        return Double.isFinite(v)
                ? String.format(java.util.Locale.ROOT, "%.2f", v)
                : String.valueOf(v);
    }
}
