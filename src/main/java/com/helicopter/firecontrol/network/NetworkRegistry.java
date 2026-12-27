package com.helicopter.firecontrol.network;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;







@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID)
public final class NetworkRegistry {

    private NetworkRegistry() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        
        registrar.playToServer(
                BindRequestPayload.TYPE,
                BindRequestPayload.CODEC,
                BindRequestPayload::handle
        );

        
        registrar.playToServer(
                FlightInputPayload.TYPE,
                FlightInputPayload.CODEC,
                FlightInputPayload::handle
        );

        
        registrar.playToClient(
                BindingSessionPayload.TYPE,
                BindingSessionPayload.CODEC,
                com.helicopter.firecontrol.client.ClientPayloadHandlers::handleBindingSession
        );

        
        
        registrar.playToClient(
                FlightStatusPayload.TYPE,
                FlightStatusPayload.CODEC,
                com.helicopter.firecontrol.client.ClientPayloadHandlers::handleFlightStatus
        );

        
        registrar.playToClient(
                OpenScreenPayload.TYPE,
                OpenScreenPayload.CODEC,
                com.helicopter.firecontrol.client.ClientPayloadHandlers::handleOpenScreen
        );

        
        registrar.playToClient(
                HelicopterAcousticPayload.TYPE,
                HelicopterAcousticPayload.CODEC,
                com.helicopter.firecontrol.client.ClientPayloadHandlers::handleHelicopterAcoustic
        );

        
        
        
        registrar.playToClient(
                PilotChangedPayload.TYPE,
                PilotChangedPayload.CODEC,
                com.helicopter.firecontrol.client.ClientPayloadHandlers::handlePilotChanged
        );

        
        registrar.playToServer(
                FireControlConfigPayload.TYPE,
                FireControlConfigPayload.CODEC,
                FireControlConfigPayload::handle
        );

        
        registrar.playToServer(
                NoseConfigPayload.TYPE,
                NoseConfigPayload.CODEC,
                NoseConfigPayload::handle
        );

        
        
        registrar.playToServer(
                FireWeaponPayload.TYPE,
                FireWeaponPayload.CODEC,
                FireWeaponPayload::handle
        );

        HelicopterFireControl.LOGGER.info("[直升机火控] 网络包已注册（10 个）");
    }
}
