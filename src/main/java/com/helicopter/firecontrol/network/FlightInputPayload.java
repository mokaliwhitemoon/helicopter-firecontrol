package com.helicopter.firecontrol.network;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;




















































public record FlightInputPayload(
        BlockPos controllerPos,
        float lookX, float lookY, float lookZ,
        boolean toggleMode,
        boolean freeLook,
        boolean toggleLimitOverride,
        float thrustDelta,
        float verticalInput,
        float scrollDelta,
        boolean tiltPresetToggle,
        boolean active,
        float lateralInput,
        float forwardInput,
        float yawInput,
        
        boolean lookIsWorld,
        
        
        boolean pointerAligned
) implements CustomPacketPayload {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "flight_input");

    public static final Type<FlightInputPayload> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, FlightInputPayload> CODEC =
            StreamCodec.of(FlightInputPayload::encode, FlightInputPayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, FlightInputPayload p) {
        buf.writeBlockPos(p.controllerPos());
        buf.writeFloat(p.lookX());
        buf.writeFloat(p.lookY());
        buf.writeFloat(p.lookZ());
        buf.writeBoolean(p.toggleMode());
        buf.writeBoolean(p.freeLook());
        buf.writeBoolean(p.toggleLimitOverride());
        buf.writeFloat(p.thrustDelta());
        buf.writeFloat(p.verticalInput());
        buf.writeFloat(p.scrollDelta());
        buf.writeBoolean(p.tiltPresetToggle());
        buf.writeBoolean(p.active());
        buf.writeFloat(p.lateralInput());
        buf.writeFloat(p.forwardInput());
        buf.writeFloat(p.yawInput());
        
        buf.writeBoolean(p.lookIsWorld());
        
        buf.writeBoolean(p.pointerAligned());
    }

    private static FlightInputPayload decode(RegistryFriendlyByteBuf buf) {
        return new FlightInputPayload(
                buf.readBlockPos(),
                buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
                buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readBoolean(),   
                buf.readBoolean(),   
                buf.readFloat(),     
                buf.readFloat(),     
                buf.readFloat(),     
                buf.readBoolean(),   
                buf.readBoolean()    
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    







    public static void handle(FlightInputPayload p, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!p.active()) {
                return;
            }

            var be = player.level().getBlockEntity(p.controllerPos());
            if (!(be instanceof com.helicopter.firecontrol.block.FireControlBlockEntity fc)) {
                return;
            }

            
            if (!fc.pilotSession().isUser(player.getUUID())) {
                return;
            }

            fc.applyClientInput(p);
        });
    }
}
