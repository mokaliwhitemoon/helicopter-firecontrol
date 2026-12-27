package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.network.BindingSessionPayload;
import com.helicopter.firecontrol.network.FlightStatusPayload;
import com.helicopter.firecontrol.network.HelicopterAcousticPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;











public final class ClientPayloadHandlers {

    private ClientPayloadHandlers() {
    }

    




    public static void handleBindingSession(BindingSessionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientBindingState.accept(payload);
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[绑定框诊断] 客户端收到会话包 active={} 候选={}",
                    payload.active(), payload.candidates() == null ? -1 : payload.candidates().size());
        });
    }

    







    public static void handleFlightStatus(FlightStatusPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ClientFlightStatus.accept(payload);
            if (payload.active()) {
                ClientPilotState.setMyController(payload.controllerPos());
            }
        });
    }

    
    public static void handleHelicopterAcoustic(HelicopterAcousticPayload payload,
                                               IPayloadContext context) {
        context.enqueueWork(() -> ClientAcousticState.accept(payload));
    }

    





    public static void handleOpenScreen(com.helicopter.firecontrol.network.OpenScreenPayload payload,
                                        IPayloadContext context) {
        context.enqueueWork(() -> {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.screen != null) {
                return;   
            }
            if (mc.level != null
                    && mc.level.getBlockEntity(payload.pos())
                    instanceof com.helicopter.firecontrol.block.FireControlBlockEntity) {
                FireControlScreenOpener.open(payload.pos());
            }
        });
    }

    
    public static void handlePilotChanged(
            com.helicopter.firecontrol.network.PilotChangedPayload payload,
            IPayloadContext context) {
        context.enqueueWork(() -> ClientPilotState.accept(payload));
    }
}
