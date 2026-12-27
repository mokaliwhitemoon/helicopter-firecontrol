package com.helicopter.firecontrol.network;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.binding.BindTarget;
import com.helicopter.firecontrol.binding.BindingSession;
import com.helicopter.firecontrol.binding.BindingSessions;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.network.handling.IPayloadContext;































public record BindRequestPayload(BlockPos controllerPos, BlockPos targetPos) implements CustomPacketPayload {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "bind_request");

    public static final Type<BindRequestPayload> TYPE = new Type<>(ID);

    





    public static final boolean STRICT_SERVER_SIDE_BINDING = true;

    
    private static final double MAX_BIND_DISTANCE = 16.0;

    public static final StreamCodec<RegistryFriendlyByteBuf, BindRequestPayload> CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, BindRequestPayload::controllerPos,
                    BlockPos.STREAM_CODEC, BindRequestPayload::targetPos,
                    BindRequestPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    


    public static void handle(BindRequestPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            Level level = player.level();

            BlockEntity be = level.getBlockEntity(payload.controllerPos());
            if (!(be instanceof FireControlBlockEntity fc)) {
                player.displayClientMessage(Component.literal("§c[火控] 找不到火控方块"), true);
                return;
            }

            
            
            
            
            
            
            
            
            double distSq;
            try {
                var worldCenter = dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(
                        level, net.minecraft.world.phys.Vec3.atCenterOf(payload.controllerPos()));
                distSq = player.distanceToSqr(worldCenter.x, worldCenter.y, worldCenter.z);
            } catch (Throwable t) {
                distSq = player.distanceToSqr(
                        payload.controllerPos().getX() + 0.5,
                        payload.controllerPos().getY() + 0.5,
                        payload.controllerPos().getZ() + 0.5);
            }
            
            if (distSq > MAX_BIND_DISTANCE * MAX_BIND_DISTANCE) {
                HelicopterFireControl.LOGGER.info(
                        "[绑定] 目标 {} 校验=拒绝(离火控太远 {})",
                        BindTarget.describeAt(level, payload.targetPos()), Math.sqrt(distSq));
                player.displayClientMessage(Component.literal("§c[火控] 距离太远"), true);
                return;
            }

            if (STRICT_SERVER_SIDE_BINDING) {
                String reject = strictValidate(payload, player, level);
                if (reject != null) {
                    HelicopterFireControl.LOGGER.info(
                            "[绑定] 目标 {} 校验=拒绝({})",
                            BindTarget.describeAt(level, payload.targetPos()), reject);
                    player.displayClientMessage(Component.literal(reject), true);
                    return;
                }
            }

            BindTarget.Result result = fc.bindAt(level, payload.targetPos());
            player.displayClientMessage(Component.literal(result.message()), true);
        });
    }

    




    @org.jetbrains.annotations.Nullable
    private static String strictValidate(BindRequestPayload payload, ServerPlayer player, Level level) {
        BlockPos target = payload.targetPos();

        
        BindTarget.Kind kind = BindTarget.classify(level.getBlockState(target));
        if (kind == BindTarget.Kind.UNKNOWN) {
            return "§c[火控] 该方块不可绑定";
        }

        
        
        
        
        
        BindingSession session = BindingSessions.get(player, level.getGameTime());
        boolean fromServerCandidate = session != null
                && session.controllerPos().equals(payload.controllerPos())
                && session.candidates().stream().anyMatch(c -> c.pos().equals(target));
        if (fromServerCandidate) {
            return null;
        }

        
        BlockPos sightPos = null;
        try {
            HitResult hit = player.pick(MAX_BIND_DISTANCE, 1.0F, false);
            if (hit instanceof BlockHitResult blockHit) {
                sightPos = blockHit.getBlockPos();
            }
        } catch (Throwable t) {
            
            HelicopterFireControl.LOGGER.warn("[绑定] 视线反查失败，按拒绝处理", t);
            return "§c[火控] 绑定目标与视线不一致，已拒绝";
        }
        if (!target.equals(sightPos)) {
            return "§c[火控] 绑定目标与视线不一致，已拒绝";
        }

        
        double eyeDistSq;
        try {
            var worldTarget = dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(
                    level, net.minecraft.world.phys.Vec3.atCenterOf(target));
            eyeDistSq = player.getEyePosition().distanceToSqr(worldTarget);
        } catch (Throwable t) {
            eyeDistSq = player.getEyePosition().distanceToSqr(
                    target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        }
        if (eyeDistSq > MAX_BIND_DISTANCE * MAX_BIND_DISTANCE) {
            
            
            return "§c[火控] 绑定目标与视线不一致，已拒绝";
        }
        return null;
    }
}
