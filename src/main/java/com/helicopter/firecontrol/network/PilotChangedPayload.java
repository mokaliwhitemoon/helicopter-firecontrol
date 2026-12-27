package com.helicopter.firecontrol.network;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;














public record PilotChangedPayload(BlockPos pos, UUID user) implements CustomPacketPayload {

    
    public static final UUID NO_USER = new UUID(0L, 0L);

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "pilot_changed");

    public static final Type<PilotChangedPayload> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, PilotChangedPayload> CODEC =
            new StreamCodec<>() {
                @Override
                public PilotChangedPayload decode(RegistryFriendlyByteBuf buf) {
                    return new PilotChangedPayload(buf.readBlockPos(), buf.readUUID());
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, PilotChangedPayload p) {
                    buf.writeBlockPos(p.pos());
                    buf.writeUUID(p.user() == null ? NO_USER : p.user());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    
    public boolean hasUser() {
        return user != null && !NO_USER.equals(user);
    }

    
    public static PilotChangedPayload empty(BlockPos pos) {
        return new PilotChangedPayload(pos, NO_USER);
    }
}
