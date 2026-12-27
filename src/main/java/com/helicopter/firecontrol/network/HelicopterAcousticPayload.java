package com.helicopter.firecontrol.network;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;










public record HelicopterAcousticPayload(
        BlockPos controllerPos,
        double x, double y, double z,
        int rpmPercent,
        int collectivePercent) implements CustomPacketPayload {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "heli_acoustic");

    public static final Type<HelicopterAcousticPayload> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, HelicopterAcousticPayload> CODEC =
            new StreamCodec<>() {
                @Override
                public HelicopterAcousticPayload decode(RegistryFriendlyByteBuf buf) {
                    BlockPos pos = buf.readBlockPos();
                    double x = buf.readDouble();
                    double y = buf.readDouble();
                    double z = buf.readDouble();
                    int rpm = buf.readVarInt();
                    int collective = buf.readVarInt();
                    return new HelicopterAcousticPayload(pos, x, y, z, rpm, collective);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, HelicopterAcousticPayload p) {
                    buf.writeBlockPos(p.controllerPos());
                    buf.writeDouble(p.x());
                    buf.writeDouble(p.y());
                    buf.writeDouble(p.z());
                    buf.writeVarInt(p.rpmPercent());
                    buf.writeVarInt(p.collectivePercent());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
