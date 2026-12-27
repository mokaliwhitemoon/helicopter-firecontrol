package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.control.SeatDetector;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;









































@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID)
public final class PilotSeatGuard {

    
    private static final String KEY_PREFIX = "hfc_lastSeat_";

    private static final String K_DIM = KEY_PREFIX + "dim";
    private static final String K_X = KEY_PREFIX + "x";
    private static final String K_Y = KEY_PREFIX + "y";
    private static final String K_Z = KEY_PREFIX + "z";
    
    private static final String K_LX = KEY_PREFIX + "lx";
    private static final String K_LY = KEY_PREFIX + "ly";
    private static final String K_LZ = KEY_PREFIX + "lz";
    private static final String K_YAW = KEY_PREFIX + "yaw";
    private static final String K_PITCH = KEY_PREFIX + "pitch";
    private static final String K_SUB = KEY_PREFIX + "sub";
    private static final String K_FC_X = KEY_PREFIX + "fcx";
    private static final String K_FC_Y = KEY_PREFIX + "fcy";
    private static final String K_FC_Z = KEY_PREFIX + "fcz";

    
    public static final double MAX_LEGAL_Y = 320.0;

    
    public static final double MAX_LEGAL_HORIZ = 3.0e7;

    
    public static final double MAX_SPAWN_DIST = 10000.0;

    






    public static final double PLOT_ISOLATION_BAND = 1.0e6;

    
    private static final int SEARCH_RADIUS = 8;

    private PilotSeatGuard() {
    }

    
    
    

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        try {
            recordAndDismount(player);
        } catch (Throwable t) {
            
            HelicopterFireControl.LOGGER.warn("[座位守卫] 退出记录失败（不影响退出）", t);
        }
    }

    
    private static void recordAndDismount(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        FireControlBlockEntity fc = findDrivingController(player);
        if (fc == null) {
            
            clearRecord(player.getPersistentData());
            return;
        }

        
        BlockPos seatPos = SeatDetector.findRiddenSeatPos(player);
        BlockPos fcPos = fc.getBlockPos().immutable();
        BlockPos refPos = seatPos != null ? seatPos : fcPos;

        
        Vec3 cur = player.position();
        Vec3 world;
        try {
            world = dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(level, cur);
            if (world == null || !isFinite(world)) {
                world = cur;
            }
        } catch (Throwable t) {
            world = cur;
        }
        
        
        boolean inPlotSpace = world.distanceToSqr(cur) > 1.0e-4;
        double localX = inPlotSpace ? cur.x : 0.0;
        double localY = inPlotSpace ? cur.y : 0.0;
        double localZ = inPlotSpace ? cur.z : 0.0;

        
        String subUuid = "";
        try {
            SubLevel sub = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, refPos);
            if (sub == null) {
                sub = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, fcPos);
            }
            if (sub == null) {
                sub = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, player.blockPosition());
            }
            if (sub != null && sub.getUniqueId() != null) {
                subUuid = sub.getUniqueId().toString();
            }
        } catch (Throwable ignored) {
            
        }

        
        CompoundTag tag = player.getPersistentData();
        clearRecord(tag);
        tag.putString(K_DIM, level.dimension().location().toString());
        tag.putDouble(K_X, world.x);
        tag.putDouble(K_Y, world.y);
        tag.putDouble(K_Z, world.z);
        if (inPlotSpace) {
            tag.putDouble(K_LX, localX);
            tag.putDouble(K_LY, localY);
            tag.putDouble(K_LZ, localZ);
        }
        tag.putFloat(K_YAW, player.getYRot());
        tag.putFloat(K_PITCH, player.getXRot());
        tag.putString(K_SUB, subUuid);
        tag.putInt(K_FC_X, fcPos.getX());
        tag.putInt(K_FC_Y, fcPos.getY());
        tag.putInt(K_FC_Z, fcPos.getZ());

        
        
        
        
        dismount(player);
        player.setDeltaMovement(Vec3.ZERO);
        try {
            player.teleportTo(level, world.x, world.y, world.z, player.getYRot(), player.getXRot());
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.warn("[座位守卫] 退出时挪到世界坐标失败 pos={}", fmt(world), t);
        }

        HelicopterFireControl.LOGGER.info(
                "[座位守卫] 退出时记录 pos=({}, {}, {}) sub={} 火控=({}, {}, {}) 局部={}",
                fmt(world), shortId(subUuid),
                fcPos.getX(), fcPos.getY(), fcPos.getZ(),
                inPlotSpace ? fmt(localX) + "," + fmt(localY) + "," + fmt(localZ) : "无");
    }

    
    
    

    



    public static void restoreOnLogin(ServerPlayer player) {
        try {
            
            
            
            
            
            
            
            clearSableTrackingPoint(player);
            restoreOnLoginInternal(player);
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.warn("[座位守卫] 登录恢复失败（不影响登录）", t);
        }
    }

    




    private static void clearSableTrackingPoint(ServerPlayer player) {
        try {
            ServerLevel level = player.serverLevel();
            var data = dev.ryanhcode.sable.sublevel.tracking_points
                    .SubLevelTrackingPointSavedData.getOrLoad(level);
            if (data != null) {
                var existing = data.getTrackingPoint(player.getUUID());
                if (existing != null) {
                    data.removeTrackingPoint(player.getUUID());
                    HelicopterFireControl.LOGGER.info(
                            "[座位守卫] 清除 Sable tracking point（防出生在高空）player={} inSubLevel={}",
                            player.getUUID(), existing.inSubLevel());
                }
            }
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.debug(
                    "[座位守卫] 清 Sable tracking point 跳过（不影响登录）", t);
        }
    }

    private static void restoreOnLoginInternal(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        CompoundTag tag = player.getPersistentData();

        if (!tag.contains(K_DIM)) {
            
            fallbackIllegalPosition(player, level, "无记录");
            return;
        }

        String dim = tag.getString(K_DIM);
        double x = tag.getDouble(K_X);
        double y = tag.getDouble(K_Y);
        double z = tag.getDouble(K_Z);
        boolean hasLocal = tag.contains(K_LX) && tag.contains(K_LY) && tag.contains(K_LZ);
        double lx = tag.getDouble(K_LX);
        double ly = tag.getDouble(K_LY);
        double lz = tag.getDouble(K_LZ);
        float yaw = tag.getFloat(K_YAW);
        float pitch = tag.getFloat(K_PITCH);
        String subUuid = tag.getString(K_SUB);
        int fcX = tag.getInt(K_FC_X);
        int fcY = tag.getInt(K_FC_Y);
        int fcZ = tag.getInt(K_FC_Z);

        
        clearRecord(tag);

        
        if (!dim.equals(level.dimension().location().toString())) {
            HelicopterFireControl.LOGGER.warn(
                    "[座位守卫] 登录记录的维度={} 与当前维度={} 不符 → 忽略记录",
                    dim, level.dimension().location());
            fallbackIllegalPosition(player, level, "维度不符");
            return;
        }

        Vec3 target = null;
        String source = null;

        
        if (hasLocal && !subUuid.isEmpty()) {
            try {
                UUID id = UUID.fromString(subUuid);
                SubLevelContainer container = SubLevelContainer.getContainer(level);
                SubLevel sub = container == null ? null : container.getSubLevel(id);
                if (sub != null) {
                    var pose = sub.logicalPose();
                    if (pose != null) {
                        double[] w = seatLocalToWorld(
                                lx, ly, lz,
                                pose.position().x(), pose.position().y(), pose.position().z(),
                                pose.rotationPoint().x(), pose.rotationPoint().y(), pose.rotationPoint().z(),
                                pose.scale().x(), pose.scale().y(), pose.scale().z(),
                                pose.orientation().x(), pose.orientation().y(),
                                pose.orientation().z(), pose.orientation().w());
                        if (w != null && isFinite(w)) {
                            target = new Vec3(w[0], w[1], w[2]);
                            source = "子层级";
                        }
                    }
                }
            } catch (Throwable t) {
                
                HelicopterFireControl.LOGGER.debug("[座位守卫] 子层级换算失败，退回记录坐标", t);
            }
        }

        
        if (target == null) {
            target = new Vec3(x, y, z);
            source = "记录";
        }

        dismount(player);
        player.setDeltaMovement(Vec3.ZERO);
        player.teleportTo(level, target.x, target.y, target.z, yaw, pitch);

        HelicopterFireControl.LOGGER.info(
                "[座位守卫] 登录恢复 pos=({}, {}, {}) 来源={} 记录=({}, {}, {}) sub={} 火控=({}, {}, {})",
                fmt(target), source, fmt(x) + "," + fmt(y) + "," + fmt(z), shortId(subUuid),
                fcX, fcY, fcZ);
    }

    



    private static void fallbackIllegalPosition(ServerPlayer player, ServerLevel level, String reason) {
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        BlockPos spawn = level.getSharedSpawnPos();

        boolean onSubLevel = false;
        try {
            onSubLevel = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, player.blockPosition()) != null;
        } catch (Throwable ignored) {
            
        }

        if (!isIllegalSavedPos(x, y, z, spawn.getX(), spawn.getZ(), onSubLevel)) {
            return;
        }

        Vec3 target = new Vec3(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5);
        dismount(player);
        player.setDeltaMovement(Vec3.ZERO);
        player.teleportTo(level, target.x, target.y, target.z, player.getYRot(), player.getXRot());

        HelicopterFireControl.LOGGER.warn(
                "[座位守卫] 登录位置非法（{}）pos=({}, {}, {}) 在子层级上={} → 传送到世界出生点 ({}, {}, {})",
                reason, fmt(x) + "," + fmt(y) + "," + fmt(z), onSubLevel,
                spawn.getX(), spawn.getY(), spawn.getZ());
    }

    
    
    

    















    public static boolean isIllegalSavedPos(double x, double y, double z,
                                            double spawnX, double spawnZ,
                                            boolean onSubLevel) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            return true;
        }
        if (y > MAX_LEGAL_Y) {
            return true;
        }
        if (Math.abs(x) > MAX_LEGAL_HORIZ || Math.abs(z) > MAX_LEGAL_HORIZ) {
            return true;
        }
        double dx = x - spawnX;
        double dz = z - spawnZ;
        if (dx * dx + dz * dz > MAX_SPAWN_DIST * MAX_SPAWN_DIST && !onSubLevel
                && (Math.abs(x) > PLOT_ISOLATION_BAND || Math.abs(z) > PLOT_ISOLATION_BAND)) {
            return true;
        }
        return false;
    }

    













    public static double[] seatLocalToWorld(double lx, double ly, double lz,
                                            double px, double py, double pz,
                                            double rpx, double rpy, double rpz,
                                            double sx, double sy, double sz,
                                            double qx, double qy, double qz, double qw) {
        double[] in = {lx, ly, lz, px, py, pz, rpx, rpy, rpz, sx, sy, sz, qx, qy, qz, qw};
        for (double v : in) {
            if (!Double.isFinite(v)) {
                return null;
            }
        }
        
        double n = Math.sqrt(qx * qx + qy * qy + qz * qz + qw * qw);
        if (n < 1.0e-9) {
            qx = 0.0;
            qy = 0.0;
            qz = 0.0;
            qw = 1.0;
        } else {
            qx /= n;
            qy /= n;
            qz /= n;
            qw /= n;
        }
        
        double vx = (lx - rpx) * sx;
        double vy = (ly - rpy) * sy;
        double vz = (lz - rpz) * sz;
        
        double tx = 2.0 * (qy * vz - qz * vy);
        double ty = 2.0 * (qz * vx - qx * vz);
        double tz = 2.0 * (qx * vy - qy * vx);
        double rx = vx + qw * tx + (qy * tz - qz * ty);
        double ry = vy + qw * ty + (qz * tx - qx * tz);
        double rz = vz + qw * tz + (qx * ty - qy * tx);
        return new double[]{rx + px, ry + py, rz + pz};
    }

    
    
    

    



    private static FireControlBlockEntity findDrivingController(ServerPlayer player) {
        UUID id = player.getUUID();
        ServerLevel level = player.serverLevel();

        
        Set<BlockPos> bases = new LinkedHashSet<>();
        bases.add(player.blockPosition());
        Entity vehicle = player.getVehicle();
        if (vehicle != null) {
            bases.add(vehicle.blockPosition());
        }
        BlockPos seatPos = null;
        try {
            seatPos = SeatDetector.findRiddenSeatPos(player);
        } catch (Throwable ignored) {
            
        }
        if (seatPos != null) {
            bases.add(seatPos);
        }

        
        Set<net.minecraft.world.level.Level> levels = new LinkedHashSet<>();
        levels.add(level);
        try {
            SubLevel sub = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, player.blockPosition());
            if (sub != null && sub.getLevel() != null) {
                levels.add(sub.getLevel());
            }
        } catch (Throwable ignored) {
            
        }

        for (net.minecraft.world.level.Level lv : levels) {
            for (BlockPos base : bases) {
                FireControlBlockEntity fc = scanForController(lv, base, id);
                if (fc != null) {
                    return fc;
                }
            }
        }
        return null;
    }

    private static FireControlBlockEntity scanForController(net.minecraft.world.level.Level level,
                                                             BlockPos base, UUID pilotId) {
        for (BlockPos p : BlockPos.betweenClosed(
                base.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS),
                base.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS))) {
            try {
                if (!level.isLoaded(p)) {
                    continue;
                }
                if (level.getBlockEntity(p) instanceof FireControlBlockEntity fc
                        && fc.pilotSession().isUser(pilotId)) {
                    return fc;
                }
            } catch (Throwable ignored) {
                
            }
        }
        return null;
    }

    
    private static void dismount(ServerPlayer player) {
        try {
            if (player.isPassenger()) {
                player.stopRiding();
            }
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.warn("[座位守卫] 卸下座位失败", t);
        }
    }

    private static void clearRecord(CompoundTag tag) {
        tag.remove(K_DIM);
        tag.remove(K_X);
        tag.remove(K_Y);
        tag.remove(K_Z);
        tag.remove(K_LX);
        tag.remove(K_LY);
        tag.remove(K_LZ);
        tag.remove(K_YAW);
        tag.remove(K_PITCH);
        tag.remove(K_SUB);
        tag.remove(K_FC_X);
        tag.remove(K_FC_Y);
        tag.remove(K_FC_Z);
    }

    private static boolean isFinite(Vec3 v) {
        return Double.isFinite(v.x) && Double.isFinite(v.y) && Double.isFinite(v.z);
    }

    private static boolean isFinite(double[] v) {
        if (v == null) {
            return false;
        }
        return Double.isFinite(v[0]) && Double.isFinite(v[1]) && Double.isFinite(v[2]);
    }

    private static String fmt(double v) {
        return String.format(java.util.Locale.ROOT, "%.2f", v);
    }

    private static String fmt(Vec3 v) {
        return fmt(v.x) + "," + fmt(v.y) + "," + fmt(v.z);
    }

    private static String shortId(String uuid) {
        if (uuid == null || uuid.isEmpty()) {
            return "-";
        }
        return uuid.length() <= 8 ? uuid : uuid.substring(0, 8);
    }
}
