package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.client.ClientNoseConfig;
import com.helicopter.firecontrol.binding.BindTarget;
import com.helicopter.firecontrol.binding.BindingSession;
import com.helicopter.firecontrol.binding.BindingSessions;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.network.BindingSessionPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;























@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID)
public final class BindingInteractionHandler {

    private BindingInteractionHandler() {
    }

    

    








    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        boolean simServer = !level.isClientSide;
        boolean binderSessionActive;
        if (simServer) {
            binderSessionActive = player instanceof ServerPlayer sp0
                    && BindingSessions.get(sp0, level.getGameTime()) != null;
        } else {
            binderSessionActive = com.helicopter.firecontrol.client.ClientBindingState.isActive();
        }
        boolean noseConfiguring = !simServer && ClientNoseConfig.isConfiguring();
        if (!RemoteItemHelper.isBinder(stack) && !noseConfiguring && !binderSessionActive) {
            
            PilotingBlockLock.diagRightClick("BindingInteractionHandler/无会话无工具", "放行", event);
            return;
        }

        
        
        boolean usingRemote = RemoteItemHelper.isRemoteController(stack);

        BlockPos clicked = event.getPos();

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        if (level.isClientSide && ClientNoseConfig.isConfiguring()) {
            boolean clickedFireControl =
                    level.getBlockEntity(clicked) instanceof FireControlBlockEntity;

            
            
            
            
            
            if (isTaovWeaponOrDirector(level, clicked)) {
                PilotingBlockLock.diagRightClick(
                        "BindingInteractionHandler/机头配置-TAOV方块", "放行", event);
            } else if (!clickedFireControl) {
                
                PilotingBlockLock.diagRightClick("BindingInteractionHandler/机头配置", "取消", event);
                BlockState st = level.getBlockState(clicked);

                
                if (st.isAir() || st.getCollisionShape(level, clicked).isEmpty()) {
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.FAIL);
                    player.displayClientMessage(
                            Component.literal("§c[机头配置] 这个方块太薄/是空气，不能当参照点"),
                            true);
                    return;
                }

                
                BlockPos ctrl = ClientNoseConfig.controllerPos();
                if (ctrl != null && !sameSubLevel(level, ctrl, clicked)) {
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.FAIL);
                    player.displayClientMessage(
                            Component.literal("§c[机头配置] 这个方块不在飞机上，换个机身上的方块"),
                            true);
                    return;
                }

                var head = ClientNoseConfig.headPos();
                if (head == null) {
                    ClientNoseConfig.setHead(clicked);
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.SUCCESS);
                    player.displayClientMessage(
                            Component.literal("§a[机头配置] 机头已记录 " + shortCoord(clicked)
                                    + "，再点一个机尾方块"), true);
                    return;
                }
                var tail = ClientNoseConfig.tailPos();
                if (tail == null && !clicked.equals(head)) {
                    ClientNoseConfig.setTail(clicked);
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.SUCCESS);
                    player.displayClientMessage(
                            Component.literal("§a[机头配置] 机尾已记录，方向已更新"), true);
                    return;
                }
                
                if (tail != null) {
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.FAIL);
                    player.displayClientMessage(
                            Component.literal("§e[机头配置] 两点已记录。右键火控方块可结束/重新配置"),
                            true);
                    return;
                }
            }
            
        }

        
        if (level.getBlockEntity(clicked) instanceof FireControlBlockEntity fc) {
            PilotingBlockLock.diagRightClick("BindingInteractionHandler/火控方块", "取消", event);
            
            
            
            
            
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);

            if (level.isClientSide) {
                return;
            }
            if (player instanceof ServerPlayer sp) {
                toggleSession(sp, fc, clicked, usingRemote);
            }
            return;
        }

        
        if (level.isClientSide) {
            
            if (com.helicopter.firecontrol.client.ClientBindingState.isActive()) {
                PilotingBlockLock.diagRightClick(
                        "BindingInteractionHandler/会话中客户端", "取消", event);
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            } else {
                
                PilotingBlockLock.diagRightClick(
                        "BindingInteractionHandler/无会话客户端", "放行", event);
            }
            return;
        }

        if (!(player instanceof ServerPlayer sp)) {
            return;
        }

        BindingSession session = BindingSessions.get(sp, level.getGameTime());
        if (session == null) {
            
            PilotingBlockLock.diagRightClick(
                    "BindingInteractionHandler/无会话服务端", "放行", event);
            return;   
        }

        
        BlockEntity controllerBe = level.getBlockEntity(session.controllerPos());
        if (!(controllerBe instanceof FireControlBlockEntity fc)) {
            BindingSessions.end(sp, "火控方块不见了");
            syncToClient(sp, null);
            return;
        }

        BindTarget.Result result = fc.bindAt(level, clicked);
        HelicopterFireControl.LOGGER.info("[绑定诊断] bindAt({}) -> ok={} msg={}",
                clicked, result.ok(), result.message());
        sp.displayClientMessage(Component.literal(result.message()), true);

        
        
        
        
        
        
        
        
        
        
        
        
        if (result.ok()) {
            PilotingBlockLock.diagRightClick("BindingInteractionHandler/绑定成功", "取消", event);
            BindingSessions.refreshCandidates(sp, level.getGameTime());
            BindingSession fresh = BindingSessions.get(sp, level.getGameTime());
            syncToClient(sp, fresh);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        } else {
            
            PilotingBlockLock.diagRightClick("BindingInteractionHandler/绑定失败", "放行", event);
            
        }
    }

    
    private static boolean isTaovWeaponOrDirector(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return false;
        }
        try {
            BlockEntity be = level.getBlockEntity(pos);
            return be != null && (com.helicopter.firecontrol.compat.TaovWeaponCompat.isWeapon(be)
                    || com.helicopter.firecontrol.compat.TaovWeaponCompat.isDirector(be));
        } catch (Throwable t) {
            return false;
        }
    }

    
    private static void toggleSession(ServerPlayer player, FireControlBlockEntity fc, BlockPos pos,
                                      boolean usingRemote) {
        Level level = player.level();
        long now = level.getGameTime();
        String tool = usingRemote ? "遥控器" : "扳手";

        BindingSession existing = BindingSessions.get(player, now);
        if (existing != null) {
            
            BindingSessions.end(player, tool + "再次右键");
            syncToClient(player, null);
            player.displayClientMessage(
                    Component.literal("§7[火控] 已退出绑定模式"), true);
            return;
        }

        
        BindingSession session = BindingSessions.begin(
                player, pos, findSubLevelId(level, pos), now);
        syncToClient(player, session);

        player.displayClientMessage(
                Component.literal("§a[火控] 绑定模式已开启 —— " + tool + "右键要绑定的方块"
                        + "（候选 " + session.candidates().size() + " 个）"), true);

        HelicopterFireControl.LOGGER.info("[绑定] 开启会话 pos={} 候选={} 手持={}",
                pos, session.candidates().size(), tool);
    }

    
    private static java.util.UUID findSubLevelId(Level level, BlockPos pos) {
        try {
            var sl = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, pos);
            return sl == null ? null : sl.getUniqueId();
        } catch (Throwable t) {
            return null;
        }
    }

    






    private static boolean sameSubLevel(Level level, BlockPos a, BlockPos b) {
        try {
            var sa = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, a);
            var sb = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, b);
            
            if (sa == null && sb == null) {
                return true;
            }
            if (sa == null || sb == null) {
                return false;   
            }
            return sa.getUniqueId().equals(sb.getUniqueId());
        } catch (Throwable t) {
            return true;        
        }
    }

    
    private static String shortCoord(BlockPos pos) {
        return pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    
    private static void syncToClient(ServerPlayer player, BindingSession session) {
        BindingSessionPayload payload = session == null
                ? BindingSessionPayload.inactive()
                : new BindingSessionPayload(true, session.candidates());
        PacketDistributor.sendToPlayer(player, payload);
    }

    

    
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        long now = sp.level().getGameTime();

        
        
        BindingSession session = BindingSessions.peek(sp);
        if (session == null) {
            return;
        }
        if (!session.isExpired(now)) {
            return;
        }

        
        BindingSessions.end(sp, "超时");
        syncToClient(sp, null);
        sp.displayClientMessage(
                Component.literal("§7[火控] 绑定模式已超时退出"), true);
    }

    
    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            BindingSessions.end(sp, "玩家下线");
        }
    }

    
    @SubscribeEvent
    public static void onBlockBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer sp)) {
            return;
        }
        
        Level level = sp.level();
        long now = level.getGameTime();

        BindingSession session = BindingSessions.peek(sp);
        if (session == null) {
            return;
        }

        if (!event.getPos().equals(session.controllerPos())) {
            
            BindingSessions.refreshCandidates(sp, now);
            BindingSession fresh = BindingSessions.peek(sp);
            syncToClient(sp, fresh);
            return;
        }

        
        BindingSessions.end(sp, "火控方块被拆");
        syncToClient(sp, null);
    }

    
    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        
        if (event.getSlot() != net.minecraft.world.entity.EquipmentSlot.MAINHAND) {
            return;
        }
        Level level = sp.level();
        
        if (RemoteItemHelper.isBinder(event.getTo())) {
            return;
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        boolean emptyHand = event.getTo().isEmpty();
        if (emptyHand) {
            return;   
        }

        BindingSession session = BindingSessions.get(sp, level.getGameTime());
        if (session != null) {
            BindingSessions.end(sp, "手上拿了别的物品");
            syncToClient(sp, null);
            sp.displayClientMessage(
                    Component.literal("§7[火控] 已退出绑定模式（手上拿了别的物品）"), true);
        }
    }
}
