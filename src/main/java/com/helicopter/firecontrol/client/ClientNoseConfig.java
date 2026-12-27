package com.helicopter.firecontrol.client;

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;





























public final class ClientNoseConfig {

    
    private static volatile boolean configuring = false;

    
    @Nullable
    private static volatile BlockPos controllerPos = null;

    
    @Nullable
    private static volatile BlockPos headPos = null;

    
    @Nullable
    private static volatile BlockPos tailPos = null;

    





    public static UUID sessionId(BlockPos pos) {
        return UUID.nameUUIDFromBytes((
                pos.getX() + ":" + pos.getY() + ":" + pos.getZ()).getBytes());
    }

    private ClientNoseConfig() {
    }

    
    public static void begin(BlockPos controller) {
        configuring = true;
        controllerPos = controller == null ? null : controller.immutable();
        headPos = null;
        tailPos = null;
    }

    
    public static void end() {
        configuring = false;
        controllerPos = null;
        
    }

    
    public static boolean isConfiguring() {
        return configuring;
    }

    
    @Nullable
    public static BlockPos controllerPos() {
        return controllerPos;
    }

    
    public static void setHead(@Nullable BlockPos pos) {
        headPos = pos == null ? null : pos.immutable();
    }

    
    public static void setTail(@Nullable BlockPos pos) {
        tailPos = pos == null ? null : pos.immutable();
        sendToServer();
    }

    






    private static void sendToServer() {
        if (controllerPos == null || headPos == null || tailPos == null) {
            return;
        }
        try {
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                    new com.helicopter.firecontrol.network.NoseConfigPayload(
                            controllerPos,
                            headPos.getX(), headPos.getY(), headPos.getZ(),
                            tailPos.getX(), tailPos.getY(), tailPos.getZ()));
        } catch (Throwable ignored) {
            
        }
    }

    
    @Nullable
    public static BlockPos headPos() {
        return headPos;
    }

    
    @Nullable
    public static BlockPos tailPos() {
        return tailPos;
    }

    
    public static String hint() {
        if (!configuring) {
            return "§7未进入机头配置";
        }
        if (headPos == null) {
            return "§e点击方块：机头位置";
        }
        if (tailPos == null) {
            return "§e点击方块：机尾位置";
        }
        return "§a头尾已记录 §7| 点「完成配置」退出（当前无红框点击微调）";
    }

    
    public static void reset() {
        configuring = false;
        controllerPos = null;
        headPos = null;
        tailPos = null;
    }
}
