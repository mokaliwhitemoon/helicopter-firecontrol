package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.network.PilotChangedPayload;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;












public final class ClientPilotState {

    private ClientPilotState() {
    }

    
    private static final Map<BlockPos, UUID> OWNER = new HashMap<>();

    
    @Nullable
    private static BlockPos myController = null;

    
    public static void accept(PilotChangedPayload payload) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        UUID me = mc.player == null ? null : mc.player.getUUID();
        BlockPos pos = payload.pos();
        if (!payload.hasUser()) {
            OWNER.remove(pos);
            if (pos.equals(myController)) {
                myController = null;
            }
            return;
        }
        OWNER.put(pos, payload.user());
        if (me != null && me.equals(payload.user())) {
            myController = pos;
        } else if (pos.equals(myController)) {
            
            myController = null;
        }
    }

    






    public static boolean amDriving(BlockPos pos) {
        return myController != null && myController.equals(pos);
    }

    
    @Nullable
    public static BlockPos myController() {
        return myController;
    }

    
    public static boolean amDriving() {
        return myController != null;
    }

    
    public static void setMyController(@Nullable BlockPos pos) {
        myController = pos == null ? null : pos.immutable();
    }

    
    public static void clear() {
        OWNER.clear();
        myController = null;
    }
}
