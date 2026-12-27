package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.block.HfcRotors;
import com.helicopter.firecontrol.block.RotorSpeedControl;
import com.helicopter.firecontrol.block.RotorTopology;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;



























@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID)
public final class FireControlLifecycleHandler {

    private FireControlLifecycleHandler() {
    }

    










    @SubscribeEvent
    public static void onServerTickPre(ServerTickEvent.Pre event) {
        try {
            RotorTopology.buildSnapshots(event.getServer());
        } catch (Throwable t) {
            
            HelicopterFireControl.LOGGER.warn("[拓扑] ServerTickEvent.Pre 全局收集异常（本 tick fail-closed）", t);
        }
    }

    


    


    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        try {
            if (event.getLevel() instanceof ServerLevel level) {
                RotorTopology.onLevelUnloaded(level);
            }
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.warn("[拓扑] LevelEvent.Unload 清理异常（忽略）", t);
        }
    }

    
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        try {
            RotorTopology.onServerStopped();
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.warn("[拓扑] ServerStoppedEvent 清理异常（忽略）", t);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockEntity be = level.getBlockEntity(event.getPos());
        if (!(be instanceof FireControlBlockEntity fc)) {
            return;
        }
        releaseAllRotors(fc, level);
    }

    


    private static void releaseAllRotors(FireControlBlockEntity fc, ServerLevel level) {
        int released = 0;
        for (var target : fc.getBindings()) {
            try {
                BlockEntity rotorBe = level.getBlockEntity(target.pos());
                if (HfcRotors.isOurRotor(rotorBe)) {
                    HfcRotors.unbind(rotorBe);
                    released++;
                }
            } catch (Throwable ignored) {
                
            }
        }
        
        try {
            RotorTopology.unregisterController(fc);
            fc.clearShapedCollectiveMemoryOnRemove();
        } catch (Throwable ignored) {
        }
        if (released > 0) {
            HelicopterFireControl.LOGGER.info(
                    "[火控] 火控方块被拆 @ {} —— 已解绑 {} 个螺旋桨（恢复原生）",
                    event_pos_fmt(fc), released);
        }
    }

    private static String event_pos_fmt(FireControlBlockEntity fc) {
        try {
            return String.valueOf(fc.getBlockPos());
        } catch (Throwable t) {
            return "(?)";
        }
    }
}
