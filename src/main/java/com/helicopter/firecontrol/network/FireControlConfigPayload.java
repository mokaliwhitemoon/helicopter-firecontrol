package com.helicopter.firecontrol.network;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.binding.BindTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;






















public record FireControlConfigPayload(Action action, BlockPos pos, BlockPos target,
                                       int index, String name)
        implements CustomPacketPayload {

    
    public enum Action {
        SET_AXIS,
        SET_KEY,
        CLEAR_KEY,
        
        UNBIND
    }

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "config_edit");

    public static final Type<FireControlConfigPayload> TYPE = new Type<>(ID);

    
    private static final int MAX_NAME = 32;

    public static final StreamCodec<RegistryFriendlyByteBuf, FireControlConfigPayload> CODEC =
            new StreamCodec<>() {
                @Override
                public FireControlConfigPayload decode(RegistryFriendlyByteBuf buf) {
                    Action a = Action.values()[buf.readVarInt()];
                    BlockPos pos = buf.readBlockPos();
                    BlockPos target = buf.readBlockPos();
                    int index = buf.readVarInt();
                    String name = buf.readUtf(MAX_NAME);
                    return new FireControlConfigPayload(a, pos, target, index, name);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, FireControlConfigPayload p) {
                    buf.writeVarInt(p.action().ordinal());
                    buf.writeBlockPos(p.pos());
                    buf.writeBlockPos(p.target());
                    buf.writeVarInt(p.index());
                    String n = p.name() == null ? "" : p.name();
                    if (n.length() > MAX_NAME) {
                        n = n.substring(0, MAX_NAME);
                    }
                    buf.writeUtf(n, MAX_NAME);
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    

    public static void sendSetAxis(BlockPos controller, BlockPos target, BindTarget.ThrustAxis axis) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new FireControlConfigPayload(Action.SET_AXIS, controller.immutable(),
                        target.immutable(), axis == null ? -1 : axis.ordinal(), ""));
    }

    public static void sendSetKey(BlockPos controller, int actionIndex, int keyCode, String name) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new FireControlConfigPayload(Action.SET_KEY, controller.immutable(),
                        BlockPos.ZERO, actionIndex, name + "\u0000" + keyCode));
    }

    public static void sendClearKey(BlockPos controller, int actionIndex) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new FireControlConfigPayload(Action.CLEAR_KEY, controller.immutable(),
                        BlockPos.ZERO, actionIndex, ""));
    }

    
    public static void sendUnbind(BlockPos controller, BlockPos target) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new FireControlConfigPayload(Action.UNBIND, controller.immutable(),
                        target.immutable(), 0, ""));
    }

    

    public static void handle(FireControlConfigPayload p, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.level().getBlockEntity(p.pos())
                    instanceof com.helicopter.firecontrol.block.FireControlBlockEntity fc)) {
                return;
            }

            
            
            
            
            
            
            
            
            
            
            
            boolean isPilot = fc.pilotSession().isUser(player.getUUID());
            double distSq;
            try {
                var worldCenter = dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(
                        player.level(), net.minecraft.world.phys.Vec3.atCenterOf(p.pos()));
                distSq = player.distanceToSqr(worldCenter.x, worldCenter.y, worldCenter.z);
            } catch (Throwable t) {
                distSq = player.distanceToSqr(
                        p.pos().getX() + 0.5, p.pos().getY() + 0.5, p.pos().getZ() + 0.5);
            }
            boolean near = distSq < 16.0 * 16.0;
            if (!isPilot && !near) {
                HelicopterFireControl.LOGGER.debug(
                        "[火控] 配置修改被拒 player={} action={} isPilot={} distSq={}",
                        player.getName().getString(), p.action(), isPilot, distSq);
                return;
            }

            switch (p.action()) {
                case SET_AXIS -> {
                    BindTarget.ThrustAxis axis = p.index() < 0
                            ? null
                            : BindTarget.ThrustAxis.values()[Math.min(p.index(),
                            BindTarget.ThrustAxis.values().length - 1)];
                    fc.setThrustAxis(p.target(), axis);
                }
                case SET_KEY -> {
                    String raw = p.name();
                    int sep = raw.indexOf('\u0000');
                    int keyCode = sep >= 0 ? Integer.parseInt(raw.substring(sep + 1)) : -1;
                    String label = sep >= 0 ? raw.substring(0, sep) : raw;
                    fc.flightKeyConfig().setBinding(p.index(), keyCode, label);
                    fc.setChanged();
                }
                case CLEAR_KEY -> {
                    fc.flightKeyConfig().clearBinding(p.index());
                    fc.setChanged();
                }
                case UNBIND -> {
                    
                    
                    
                    fc.unbindAt(player.level(), p.target());
                    HelicopterFireControl.LOGGER.info("[火控] 界面解绑 player={} target={}",
                            player.getName().getString(), p.target());
                }
            }
            HelicopterFireControl.LOGGER.debug("[火控] 配置修改 {} @ {} player={}",
                    p.action(), p.pos(), player.getName().getString());
        });
    }
}
