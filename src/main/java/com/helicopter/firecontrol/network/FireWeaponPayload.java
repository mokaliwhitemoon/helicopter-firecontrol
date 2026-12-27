package com.helicopter.firecontrol.network;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.config.HandlingTuning;
import com.helicopter.firecontrol.control.WeaponLink;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.joml.Vector3d;




























public record FireWeaponPayload(BlockPos controllerPos,
                                float lookX, float lookY, float lookZ)
        implements CustomPacketPayload {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "fire_weapon");

    public static final Type<FireWeaponPayload> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, FireWeaponPayload> CODEC =
            StreamCodec.of(FireWeaponPayload::encode, FireWeaponPayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, FireWeaponPayload p) {
        buf.writeBlockPos(p.controllerPos());
        buf.writeFloat(p.lookX());
        buf.writeFloat(p.lookY());
        buf.writeFloat(p.lookZ());
    }

    private static FireWeaponPayload decode(RegistryFriendlyByteBuf buf) {
        return new FireWeaponPayload(buf.readBlockPos(),
                buf.readFloat(), buf.readFloat(), buf.readFloat());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    
    public static void sendToServer(BlockPos controllerPos, double[] look) {
        if (controllerPos == null || look == null || look.length < 3) {
            return;
        }
        PacketDistributor.sendToServer(new FireWeaponPayload(controllerPos.immutable(),
                (float) look[0], (float) look[1], (float) look[2]));
    }

    









    public static void handle(FireWeaponPayload p, IPayloadContext context) {
        context.enqueueWork(() -> {
            try {
                if (!(context.player() instanceof ServerPlayer player)) {
                    return;
                }
                if (!WeaponLink.ENABLE_TAOV_WEAPON_LINK) {
                    return;
                }
                HandlingTuning.Snapshot cfg = HandlingTuning.get();
                if (cfg != null && !cfg.enableTaovWeaponLink) {
                    return;
                }
                var be = player.level().getBlockEntity(p.controllerPos());
                if (!(be instanceof FireControlBlockEntity fc)) {
                    return;
                }
                if (!fc.pilotSession().isUser(player.getUUID())) {
                    return;   
                }
                if (!fc.hasWeaponBinding()) {
                    return;   
                }

                double distance = cfg == null
                        ? WeaponLink.DEFAULT_AIM_DISTANCE : cfg.weaponAimDistance;
                double[] dir = WeaponLink.normalizeLook(p.lookX(), p.lookY(), p.lookZ());
                if (dir == null) {
                    
                    Vec3 fallback = player.getLookAngle();
                    dir = WeaponLink.normalizeLook(fallback.x, fallback.y, fallback.z);
                }
                if (dir == null) {
                    return;
                }
                Vec3 eye = player.getEyePosition();
                double[] target = WeaponLink.targetPoint(eye.x, eye.y, eye.z, dir, distance);
                if (target == null) {
                    return;
                }
                fc.fireBoundWeapons(player,
                        new Vector3d(target[0], target[1], target[2]), distance, "hfc-headaim");
            } catch (Throwable t) {
                HelicopterFireControl.LOGGER.warn("[武器] 开火请求处理失败（忽略）", t);
            }
        });
    }
}
