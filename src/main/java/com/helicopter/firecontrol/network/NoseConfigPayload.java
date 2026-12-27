package com.helicopter.firecontrol.network;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;




























public record NoseConfigPayload(
        BlockPos controllerPos,
        int headX, int headY, int headZ,
        int tailX, int tailY, int tailZ
) implements CustomPacketPayload {

    
    public static final int MAX_DISTANCE = 64;

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "nose_config");

    public static final Type<NoseConfigPayload> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, NoseConfigPayload> CODEC =
            StreamCodec.of(NoseConfigPayload::encode, NoseConfigPayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, NoseConfigPayload p) {
        buf.writeBlockPos(p.controllerPos());
        buf.writeVarInt(p.headX());
        buf.writeVarInt(p.headY());
        buf.writeVarInt(p.headZ());
        buf.writeVarInt(p.tailX());
        buf.writeVarInt(p.tailY());
        buf.writeVarInt(p.tailZ());
    }

    private static NoseConfigPayload decode(RegistryFriendlyByteBuf buf) {
        BlockPos cp = buf.readBlockPos();
        int hx = buf.readVarInt();
        int hy = buf.readVarInt();
        int hz = buf.readVarInt();
        int tx = buf.readVarInt();
        int ty = buf.readVarInt();
        int tz = buf.readVarInt();
        return new NoseConfigPayload(cp, hx, hy, hz, tx, ty, tz);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    


    public static void handle(NoseConfigPayload p, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }

            
            var be = player.level().getBlockEntity(p.controllerPos());
            if (!(be instanceof com.helicopter.firecontrol.block.FireControlBlockEntity fc)) {
                return;
            }

            
            double dx = p.headX() - p.tailX();
            double dz = p.headZ() - p.tailZ();
            double distSq = dx * dx + dz * dz;
            if (distSq < 1.0e-6) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                                "§c[火控] 机头与机尾不能是同一位置"), true);
                return;
            }

            
            if (distSq > (double) MAX_DISTANCE * MAX_DISTANCE) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                                "§c[火控] 机头与机尾距离超过 " + MAX_DISTANCE + " 格，请重新选择"), true);
                return;
            }

            
            fc.setNoseBasis(new BlockPos(p.headX(), p.headY(), p.headZ()),
                    new BlockPos(p.tailX(), p.tailY(), p.tailZ()));

            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(
                            "§a[火控] 机头方向已设置"), true);
        });
    }
}
