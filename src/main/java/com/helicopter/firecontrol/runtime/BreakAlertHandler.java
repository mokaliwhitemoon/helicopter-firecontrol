package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.binding.BindTarget;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;















































@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID)
public final class BreakAlertHandler {

    
    private static final long COOLDOWN_TICKS = 60L;

    
    private static final int SCAN_CHUNK_RADIUS = 2;

    
    private static final long PURGE_AFTER_TICKS = 20L * 60L;

    
    private static final Map<String, Long> LAST_ALERT = new HashMap<>();

    private static final String MSG_FIRE_CONTROL =
            "§e⚠ 火控方块被拆除，控制已解绑";
    private static final String MSG_NOSE =
            "§e⚠ 机头方块被拆除，机头基准可能丢失，请重新校准";
    private static final String MSG_TAIL =
            "§e⚠ 机尾基准方块被拆除，机头基准可能偏移，请重新校准";

    private BreakAlertHandler() {
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = event.getPos();
        
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return;
        }

        String type;
        String message;
        FireControlBlockEntity controller;

        if (state.getBlock() == BlockRegistry.FIRE_CONTROL.get()) {
            
            type = "fire_control";
            message = MSG_FIRE_CONTROL;
            controller = level.getBlockEntity(pos) instanceof FireControlBlockEntity fc ? fc : null;
        } else if (state.getBlock() == BlockRegistry.NOSE_CONTROL.get()) {
            
            type = "nose_control";
            message = MSG_NOSE;
            controller = findNoseRelatedController(level, pos);
            if (controller == null) {
                
                controller = scanControllers(level, pos, fc -> fc.pilotSession().hasUser());
            }
        } else {
            
            controller = findNoseRelatedController(level, pos);
            if (controller == null) {
                return;     
            }
            boolean isHead = pos.equals(controller.noseHeadPos());
            boolean isTail = pos.equals(controller.noseTailPos());
            if (isHead) {
                type = "nose_basis_head";
                message = MSG_NOSE;
            } else if (isTail) {
                type = "nose_basis_tail";
                message = MSG_TAIL;
            } else {
                
                type = "nose_marker_binding";
                message = MSG_NOSE;
            }
        }

        long now = level.getGameTime();
        if (!cooldownAllows(level, pos, now)) {
            return;
        }

        
        ServerPlayer pilot = resolvePilot(level, controller);
        if (pilot != null) {
            pilot.displayClientMessage(Component.literal(message), true);   
        }

        
        HelicopterFireControl.LOGGER.warn(
                "[提醒] 关键方块被拆除 type={} pos={} player={}",
                type,
                pos,
                event.getPlayer() == null ? "?" : event.getPlayer().getName().getString());
    }

    

    








    private static FireControlBlockEntity findNoseRelatedController(ServerLevel level, BlockPos pos) {
        return scanControllers(level, pos, fc -> {
            if (pos.equals(fc.noseHeadPos()) || pos.equals(fc.noseTailPos())) {
                return true;
            }
            for (BindTarget t : fc.getBindings()) {
                if (t.kind() == BindTarget.Kind.NOSE_MARKER && t.pos().equals(pos)) {
                    return true;
                }
            }
            return false;
        });
    }

    





    private static FireControlBlockEntity scanControllers(ServerLevel level, BlockPos pos,
                                                         Predicate<FireControlBlockEntity> filter) {
        int cx = pos.getX() >> 4;
        int cz = pos.getZ() >> 4;
        for (int dx = -SCAN_CHUNK_RADIUS; dx <= SCAN_CHUNK_RADIUS; dx++) {
            for (int dz = -SCAN_CHUNK_RADIUS; dz <= SCAN_CHUNK_RADIUS; dz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx + dx, cz + dz);
                if (chunk == null) {
                    continue;
                }
                for (BlockPos bePos : chunk.getBlockEntitiesPos()) {
                    if (chunk.getBlockEntity(bePos) instanceof FireControlBlockEntity fc
                            && filter.test(fc)) {
                        return fc;
                    }
                }
            }
        }
        return null;
    }

    
    private static ServerPlayer resolvePilot(ServerLevel level, FireControlBlockEntity controller) {
        if (controller == null) {
            return null;
        }
        var session = controller.pilotSession();
        if (!session.hasUser()) {
            return null;
        }
        return level.getServer().getPlayerList().getPlayer(session.user());
    }

    

    
    private static boolean cooldownAllows(ServerLevel level, BlockPos pos, long now) {
        String key = level.dimension().location() + "@" + pos.asLong();
        Long prev = LAST_ALERT.get(key);
        if (prev != null && now - prev >= 0 && now - prev < COOLDOWN_TICKS) {
            return false;
        }
        LAST_ALERT.put(key, now);
        if (LAST_ALERT.size() > 64) {
            LAST_ALERT.entrySet().removeIf(e -> now - e.getValue() > PURGE_AFTER_TICKS);
        }
        return true;
    }
}
