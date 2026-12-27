package com.helicopter.firecontrol.network;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.binding.BindingCandidate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.UUID;



















public record BindingSessionPayload(boolean active, List<BindingCandidate> candidates)
        implements CustomPacketPayload {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "binding_session");

    public static final Type<BindingSessionPayload> TYPE = new Type<>(ID);

    






    public static final StreamCodec<RegistryFriendlyByteBuf, BindingCandidate> CANDIDATE_CODEC =
            new StreamCodec<>() {
                @Override
                public BindingCandidate decode(RegistryFriendlyByteBuf buf) {
                    BlockPos pos = buf.readBlockPos();
                    UUID sub = buf.readBoolean() ? buf.readUUID() : null;
                    boolean bound = buf.readBoolean();
                    boolean hasWorld = buf.readBoolean();
                    if (!hasWorld) {
                        return new BindingCandidate(pos, sub, bound);
                    }
                    return new BindingCandidate(pos, sub, bound,
                            buf.readDouble(), buf.readDouble(), buf.readDouble());
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, BindingCandidate c) {
                    buf.writeBlockPos(c.pos());
                    buf.writeBoolean(c.subLevelId() != null);
                    if (c.subLevelId() != null) {
                        buf.writeUUID(c.subLevelId());
                    }
                    buf.writeBoolean(c.bound());
                    buf.writeBoolean(c.hasWorldPos());
                    if (c.hasWorldPos()) {
                        buf.writeDouble(c.worldX());
                        buf.writeDouble(c.worldY());
                        buf.writeDouble(c.worldZ());
                    }
                }
            };

    public static final StreamCodec<RegistryFriendlyByteBuf, BindingSessionPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, BindingSessionPayload::active,
                    CANDIDATE_CODEC.apply(ByteBufCodecs.list()), BindingSessionPayload::candidates,
                    BindingSessionPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    
    public static BindingSessionPayload inactive() {
        return new BindingSessionPayload(false, List.of());
    }
}
