package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.binding.BindingSessions;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.compat.TaovWeaponCompat;
import com.helicopter.firecontrol.config.HandlingTuning;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;


































@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID)
public final class PilotingBlockLock {

    
    public static final boolean BLOCK_INTERACT_WHILE_PILOTING = true;

    



    private static final long STALE_MS = 500L;

    
    private static final Map<UUID, Long> PILOTING = new ConcurrentHashMap<>();

    
    private static volatile long lastFireSendMs = Long.MIN_VALUE;

    private PilotingBlockLock() {
    }

    
    
    

    





    public static void markPiloting(@org.jetbrains.annotations.Nullable Player player) {
        if (!BLOCK_INTERACT_WHILE_PILOTING || player == null) {
            return;
        }
        try {
            PILOTING.put(player.getUUID(), System.currentTimeMillis());
        } catch (Throwable ignored) {
            
        }
    }

    




    public static boolean isPiloting(@org.jetbrains.annotations.Nullable Player player) {
        if (!BLOCK_INTERACT_WHILE_PILOTING || player == null) {
            return false;
        }
        try {
            UUID id = player.getUUID();
            Long at = PILOTING.get(id);
            if (at == null) {
                return false;
            }
            if (System.currentTimeMillis() - at > STALE_MS) {
                PILOTING.remove(id);
                return false;
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    
    public static boolean isAnyPiloting() {
        if (!BLOCK_INTERACT_WHILE_PILOTING) {
            return false;
        }
        try {
            long now = System.currentTimeMillis();
            boolean any = false;
            var it = PILOTING.entrySet().iterator();
            while (it.hasNext()) {
                var e = it.next();
                if (now - e.getValue() > STALE_MS) {
                    it.remove();
                } else {
                    any = true;
                }
            }
            return any;
        } catch (Throwable t) {
            return false;
        }
    }

    
    public static void clearAll() {
        PILOTING.clear();
    }

    
    
    

    
    private static boolean runtimeEnabled() {
        try {
            HandlingTuning.Snapshot cfg = HandlingTuning.get();
            return cfg == null || cfg.lockBlockInteractionWhilePiloting;
        } catch (Throwable t) {
            return true; 
        }
    }

    
    private static boolean shouldLock(Player player) {
        if (!BLOCK_INTERACT_WHILE_PILOTING) {
            return false;
        }
        if (!isPiloting(player)) {
            return false;
        }
        return runtimeEnabled();
    }

    
    private static boolean isFireControlBlock(Level level, net.minecraft.core.BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        try {
            BlockEntity be = level.getBlockEntity(pos);
            return be instanceof FireControlBlockEntity;
        } catch (Throwable t) {
            return false;
        }
    }

    
    
    
    
    
    
    
    
    
    
    

    
    private static long lastTaovAllowLogMs = 0L;

    
    private static final long TAOV_ALLOW_LOG_INTERVAL_MS = 1000L;

    
    private static boolean runtimeAllowTaovInteraction() {
        try {
            HandlingTuning.Snapshot cfg = HandlingTuning.get();
            return cfg == null || cfg.allowTaovInteractionWhilePiloting;
        } catch (Throwable t) {
            return true;   
        }
    }

    
    private static boolean isTaovWeaponOrDirector(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        try {
            BlockEntity be = level.getBlockEntity(pos);
            if (be == null) {
                return false;
            }
            return TaovWeaponCompat.isWeapon(be) || TaovWeaponCompat.isDirector(be);
        } catch (Throwable t) {
            return false;
        }
    }

    
    private static void logTaovInteractionAllowed(BlockPos pos) {
        try {
            long now = System.currentTimeMillis();
            if (lastTaovAllowLogMs != 0L
                    && now - lastTaovAllowLogMs < TAOV_ALLOW_LOG_INTERVAL_MS) {
                return;
            }
            lastTaovAllowLogMs = now;
            HelicopterFireControl.LOGGER.info(
                    "[交互] 驾驶中放行 TAOV 武器交互 pos={}", pos);
        } catch (Throwable ignored) {
            
        }
    }

    
    
    
    
    
    
    
    
    

    
    public static final boolean ENABLE_INTERACTION_DIAG = true;

    
    private static final long DIAG_INTERVAL_MS = 1000L;

    
    private static final Map<String, Long> DIAG_LAST_MS = new ConcurrentHashMap<>();

    





    public static void diagRightClick(String source, String result,
                                      PlayerInteractEvent.RightClickBlock event) {
        if (!ENABLE_INTERACTION_DIAG || event == null) {
            return;
        }
        try {
            final String key = source + '|' + result;
            final long now = System.currentTimeMillis();
            final Long last = DIAG_LAST_MS.get(key);
            if (last != null && now - last < DIAG_INTERVAL_MS) {
                return;
            }
            DIAG_LAST_MS.put(key, now);

            final Level level = event.getLevel();
            final BlockPos pos = event.getPos();
            String block = "?";
            try {
                block = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                        .getKey(level.getBlockState(pos).getBlock()).toString();
            } catch (Throwable ignored) {
                
            }
            final Player player = event.getEntity();
            final String piloting = isPiloting(player) ? "是" : "否";
            String session;
            if (level.isClientSide) {
                session = com.helicopter.firecontrol.client.ClientBindingState.isActive()
                        ? "是" : "否";
            } else {
                session = player instanceof ServerPlayer sp && BindingSessions.peek(sp) != null
                        ? "是" : "否";
            }
            final String hand = event.getItemStack().isEmpty()
                    ? "空手" : String.valueOf(event.getItemStack().getItem());
            HelicopterFireControl.LOGGER.info(
                    "[交互诊断] 右键 pos={} 方块={} 来源={} 结果={} 驾驶={} 绑定会话={} 手持={}",
                    pos, block, source, result, piloting, session, hand);
        } catch (Throwable ignored) {
            
        }
    }

    
    
    

    
























    public static void forwardFireIfDriving(@org.jetbrains.annotations.Nullable Player player) {
        
        if (!BLOCK_INTERACT_WHILE_PILOTING) {
            return;
        }
        if (!com.helicopter.firecontrol.control.WeaponLink.ENABLE_TAOV_WEAPON_LINK) {
            return;
        }
        if (player == null) {
            return;
        }
        try {
            if (!player.level().isClientSide) {
                return;   
            }
            HandlingTuning.Snapshot cfg = HandlingTuning.get();
            if (cfg != null && !cfg.enableTaovWeaponLink) {
                return;
            }
            long now = System.currentTimeMillis();
            int cooldown = cfg == null
                    ? com.helicopter.firecontrol.control.WeaponLink.DEFAULT_FIRE_COOLDOWN_MS
                    : Math.max(0, cfg.weaponFireCooldownMs);
            if (!com.helicopter.firecontrol.control.WeaponLink
                    .cooldownReady(now, lastFireSendMs, cooldown)) {
                return;   
            }
            net.minecraft.core.BlockPos controller =
                    com.helicopter.firecontrol.client.ClientPilotState.myController();
            if (controller == null) {
                return;   
            }
            double[] look = clientWorldLook();
            if (look == null) {
                return;
            }
            lastFireSendMs = now;
            com.helicopter.firecontrol.network.FireWeaponPayload.sendToServer(controller, look);
        } catch (Throwable ignored) {
            
        }
    }

    








    @org.jetbrains.annotations.Nullable
    private static double[] clientWorldLook() {
        try {
            var mc = net.minecraft.client.Minecraft.getInstance();
            var cam = mc.gameRenderer == null ? null : mc.gameRenderer.getMainCamera();
            if (cam != null && cam.isInitialized()) {
                var v = cam.getLookVector();
                double[] d = com.helicopter.firecontrol.control.WeaponLink
                        .normalizeLook(v.x, v.y, v.z);
                if (d != null) {
                    return d;
                }
            }
            if (mc.player == null) {
                return null;
            }
            var l = mc.player.getLookAngle();
            return com.helicopter.firecontrol.control.WeaponLink.normalizeLook(l.x, l.y, l.z);
        } catch (Throwable t) {
            return null;
        }
    }

    
    
    

    
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!BLOCK_INTERACT_WHILE_PILOTING) {
            return;
        }
        try {
            if (!shouldLock(event.getEntity())) {
                return;
            }
            
            
            
            
            forwardFireIfDriving(event.getEntity());
            event.setCanceled(true);
        } catch (Throwable ignored) {
            
        }
    }

    









    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!BLOCK_INTERACT_WHILE_PILOTING) {
            return;
        }
        try {
            if (!shouldLock(event.getEntity())) {
                return;
            }
            if (isFireControlBlock(event.getLevel(), event.getPos())) {
                diagRightClick("PilotingBlockLock/火控方块", "放行", event);
                return;
            }
            
            if (runtimeAllowTaovInteraction()
                    && isTaovWeaponOrDirector(event.getLevel(), event.getPos())) {
                logTaovInteractionAllowed(event.getPos());
                diagRightClick("PilotingBlockLock/TAOV武器", "放行", event);
                return;
            }
            if (RemoteItemHelper.isBinder(event.getItemStack())) {
                diagRightClick("PilotingBlockLock/扳手遥控器", "放行", event);
                return;
            }
            diagRightClick("PilotingBlockLock", "取消", event);
            event.setCanceled(true);
        } catch (Throwable ignored) {
            
        }
    }

    






    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!BLOCK_INTERACT_WHILE_PILOTING) {
            return;
        }
        try {
            if (!shouldLock(event.getPlayer())) {
                return;
            }
            event.setCanceled(true);
        } catch (Throwable ignored) {
            
        }
    }
}
