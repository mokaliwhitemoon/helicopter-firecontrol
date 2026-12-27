package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import dev.ryanhcode.sable.Sable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;














public final class SableStructureShield {

    







    public static final boolean ENABLED = false;

    private static final long LOG_INTERVAL_MS = 1000L;
    private static volatile long lastLogMs = 0L;
    private static volatile int suppressedSinceLog = 0;

    private SableStructureShield() {
    }

    


    public static boolean isDestructiveState(BlockState state) {
        if (state == null) {
            return false;
        }
        return state.isAir() || state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE);
    }

    public static boolean shouldCancelSetBlock(Level level, BlockPos pos, BlockState newState) {
        if (!isDestructiveState(newState) || !isProtectedSubLevelBlock(level, pos)) {
            return false;
        }
        logBlocked("改空气/火", pos);
        return true;
    }

    public static boolean shouldCancelRemoval(Level level, BlockPos pos) {
        if (!isProtectedSubLevelBlock(level, pos)) {
            return false;
        }
        logBlocked("拆方块", pos);
        return true;
    }

    private static boolean isProtectedSubLevelBlock(Level level, BlockPos pos) {
        if (!ENABLED) {
            return false;
        }
        if (level == null || pos == null || level.isClientSide()) {
            return false;
        }
        try {
            if (!PilotingBlockLock.isAnyPiloting()) {
                return false;
            }
            return Sable.HELPER.getContaining(level, pos) != null;
        } catch (Throwable ignored) {
            
            return false;
        }
    }

    private static void logBlocked(String action, BlockPos pos) {
        try {
            suppressedSinceLog++;
            long now = System.currentTimeMillis();
            if (now - lastLogMs >= LOG_INTERVAL_MS) {
                HelicopterFireControl.LOGGER.info(
                        "[结构保护] 驾驶中阻止 {} @ {}（最近 {} 次）", action, pos, suppressedSinceLog);
                lastLogMs = now;
                suppressedSinceLog = 0;
            }
        } catch (Throwable ignored) {
        }
    }
}
