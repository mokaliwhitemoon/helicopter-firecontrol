package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;







































@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID)
public final class LoadIntegrityCheck {

    
    private static long lastLogMillis = 0L;

    
    private static int reportedCount = 0;

    
    private static final java.util.Set<String> SEEN =
            java.util.concurrent.ConcurrentHashMap.newKeySet();

    
    private static int tickCounter = 0;

    
    private static final int SCAN_RADIUS_CHUNKS = 6;

    private LoadIntegrityCheck() {
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }
        scanChunk(level, chunk, "加载");
    }

    







    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (++tickCounter < 100) {
            return;
        }
        tickCounter = 0;
        try {
            var server = event.getServer();
            for (ServerLevel level : server.getAllLevels()) {
                for (ServerPlayer player : level.players()) {
                    int cx = player.blockPosition().getX() >> 4;
                    int cz = player.blockPosition().getZ() >> 4;
                    for (int dx = -SCAN_RADIUS_CHUNKS; dx <= SCAN_RADIUS_CHUNKS; dx++) {
                        for (int dz = -SCAN_RADIUS_CHUNKS; dz <= SCAN_RADIUS_CHUNKS; dz++) {
                            LevelChunk chunk = level.getChunkSource().getChunkNow(cx + dx, cz + dz);
                            if (chunk != null) {
                                scanChunk(level, chunk, "扫描");
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            
        }
    }

    private static void scanChunk(ServerLevel level, LevelChunk chunk, String phase) {
        try {
            for (BlockPos pos : chunk.getBlockEntitiesPos()) {
                BlockEntity be = chunk.getBlockEntity(pos);
                if (be == null) {
                    continue;
                }
                BlockState state = chunk.getBlockState(pos);
                boolean blockMissing = state.isAir();
                boolean typeMismatch = !blockMissing && !be.getType().isValid(state);
                if (!blockMissing && !typeMismatch) {
                    continue;
                }
                logMismatch(level, pos, be, state, blockMissing, phase);
            }
        } catch (Throwable ignored) {
            
        }
    }

    private static void logMismatch(ServerLevel level, BlockPos pos, BlockEntity be,
                                    BlockState state, boolean blockMissing, String phase) {
        String key = level.dimension().location() + "@" + pos.asLong();
        if (!SEEN.add(key)) {
            return;   
        }
        reportedCount++;
        long now = System.currentTimeMillis();
        if (now - lastLogMillis < 2000L) {
            return;
        }
        lastLogMillis = now;
        HelicopterFireControl.LOGGER.warn(
                "[加载体检·{}] 方块实体悬空（累计 {} 处）：维度={} 坐标={} 实体={} 方块={} 原因={}",
                phase,
                reportedCount,
                level.dimension().location(),
                pos,
                be.getType(),
                state,
                blockMissing ? "方块是空气（存档里只剩 BE）" : "BE 类型与方块不匹配");
    }
}
