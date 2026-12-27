package com.helicopter.firecontrol.binding;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;














public final class BindingSessions {

    private BindingSessions() {
    }

    




    public static final int TIMEOUT_TICKS = 20 * 60;

    












    private static final int WORLD_RADIUS = 12;

    
    private static final double MAX_DIST_SQR = 9216.0;

    





    private static final long MAX_CHECKS = 60_000L;

    
    private static final int MAX_CANDIDATES = 1024;

    
    private static final Map<UUID, BindingSession> SESSIONS = new ConcurrentHashMap<>();

    

    
    public static BindingSession begin(ServerPlayer player, BlockPos controllerPos,
                                       UUID controllerSubLevel, long nowTick) {
        BindingSession session = new BindingSession(
                player.getUUID(), controllerPos.immutable(), controllerSubLevel,
                nowTick + TIMEOUT_TICKS, List.of());

        
        session = session.withCandidates(collectCandidates(player, session));
        SESSIONS.put(player.getUUID(), session);

        HelicopterFireControl.LOGGER.info(
                "[绑定] 会话开启 player={} controller={} subLevel={} 候选={}个",
                player.getName().getString(), controllerPos, controllerSubLevel,
                session.candidates().size());

        return session;
    }

    
    public static BindingSession peek(ServerPlayer player) {
        return SESSIONS.get(player.getUUID());
    }

    
    public static BindingSession get(ServerPlayer player, long nowTick) {
        BindingSession s = SESSIONS.get(player.getUUID());
        if (s == null) {
            return null;
        }
        if (s.isExpired(nowTick)) {
            end(player, "超时");
            return null;
        }
        return s;
    }

    
    public static void end(ServerPlayer player, String reason) {
        BindingSession removed = SESSIONS.remove(player.getUUID());
        if (removed != null) {
            HelicopterFireControl.LOGGER.info(
                    "[绑定] 会话结束 player={} 原因={}", player.getName().getString(), reason);
        }
    }

    
    public static void onLogout(UUID playerId) {
        SESSIONS.remove(playerId);
    }

    
    public static void tickPlayer(ServerPlayer player, long nowTick) {
        BindingSession s = SESSIONS.get(player.getUUID());
        if (s != null && s.isExpired(nowTick)) {
            end(player, "超时");
        }
    }

    
    public static void refreshCandidates(ServerPlayer player, long nowTick) {
        BindingSession s = SESSIONS.get(player.getUUID());
        if (s == null) {
            return;
        }
        SESSIONS.put(player.getUUID(), s.withCandidates(collectCandidates(player, s)));
    }

    

    














    public static List<BindingCandidate> collectCandidates(ServerPlayer player, BindingSession session) {
        Level level = player.level();
        List<BindingCandidate> out = new ArrayList<>();

        BlockEntity be = level.getBlockEntity(session.controllerPos());
        if (!(be instanceof FireControlBlockEntity fc)) {
            return out;
        }

        List<BindTarget> existing = fc.getBindings();

        
        Vec3 controllerWorld;
        try {
            controllerWorld = dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(
                    level, Vec3.atCenterOf(session.controllerPos()));
        } catch (Throwable t) {
            controllerWorld = Vec3.atCenterOf(session.controllerPos());
        }

        
        BlockPos worldCenter = BlockPos.containing(controllerWorld);
        scanBox(level, worldCenter.offset(-WORLD_RADIUS, -WORLD_RADIUS, -WORLD_RADIUS),
                worldCenter.offset(WORLD_RADIUS, WORLD_RADIUS, WORLD_RADIUS),
                controllerWorld, null, existing, out);

        
        try {
            var container = dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(level);
            if (container != null) {
                for (var subLevel : container.getAllSubLevels()) {
                    if (subLevel == null || subLevel.isRemoved() || out.size() >= MAX_CANDIDATES) {
                        continue;
                    }
                    var bounds = subLevel.boundingBox();
                    
                    double cx = Math.max(bounds.minX(), Math.min(bounds.maxX(), controllerWorld.x));
                    double cy = Math.max(bounds.minY(), Math.min(bounds.maxY(), controllerWorld.y));
                    double cz = Math.max(bounds.minZ(), Math.min(bounds.maxZ(), controllerWorld.z));
                    if (controllerWorld.distanceToSqr(cx, cy, cz) > MAX_DIST_SQR) {
                        continue;
                    }

                    
                    var localMin = new org.joml.Vector3d(
                            Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);
                    var localMax = new org.joml.Vector3d(
                            Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY);
                    for (int corner = 0; corner < 8; corner++) {
                        var point = new org.joml.Vector3d(
                                (corner & 1) == 0 ? bounds.minX() : bounds.maxX(),
                                (corner & 2) == 0 ? bounds.minY() : bounds.maxY(),
                                (corner & 4) == 0 ? bounds.minZ() : bounds.maxZ());
                        subLevel.logicalPose().transformPositionInverse(point);
                        localMin.min(point);
                        localMax.max(point);
                    }

                    BlockPos min = BlockPos.containing(
                            Math.floor(localMin.x) - 1, Math.floor(localMin.y) - 1, Math.floor(localMin.z) - 1);
                    BlockPos max = BlockPos.containing(
                            Math.ceil(localMax.x) + 1, Math.ceil(localMax.y) + 1, Math.ceil(localMax.z) + 1);

                    scanBox(subLevel.getLevel(), min, max,
                            controllerWorld, subLevel.getUniqueId(), existing, out);
                }
            }
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.warn("[绑定] SubLevel 扫描失败（可能是 Sable API 变化）", t);
        }

        return out;
    }

    
    private static void scanBox(Level level, BlockPos min, BlockPos max, Vec3 controllerWorld,
                                UUID subLevelId, List<BindTarget> existing, List<BindingCandidate> out) {
        long sizeX = (long) max.getX() - min.getX() + 1;
        long sizeY = (long) max.getY() - min.getY() + 1;
        long sizeZ = (long) max.getZ() - min.getZ() + 1;
        if (sizeX <= 0 || sizeY <= 0 || sizeZ <= 0 || sizeX * sizeY * sizeZ > MAX_CHECKS) {
            return;
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int y = min.getY(); y <= max.getY() && out.size() < MAX_CANDIDATES; y++) {
            for (int z = min.getZ(); z <= max.getZ() && out.size() < MAX_CANDIDATES; z++) {
                for (int x = min.getX(); x <= max.getX() && out.size() < MAX_CANDIDATES; x++) {
                    cursor.set(x, y, z);
                    if (!level.isLoaded(cursor)) {
                        continue;
                    }

                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) {
                        continue;
                    }

                    BindTarget.Kind kind = BindTarget.classify(state);
                    if (kind == BindTarget.Kind.UNKNOWN) {
                        continue;
                    }

                    
                    
                    
                    
                    
                    
                    if (BindTarget.isThrusterKind(kind)) {
                        BlockEntity targetBe = level.getBlockEntity(cursor);
                        if (!com.helicopter.firecontrol.runtime.NeoForgeThrustSink.isThruster(targetBe)) {
                            continue;
                        }
                    }

                    
                    Vec3 world;
                    try {
                        world = dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(
                                level, Vec3.atCenterOf(cursor));
                    } catch (Throwable t) {
                        world = Vec3.atCenterOf(cursor);
                    }
                    if (world.distanceToSqr(controllerWorld) > MAX_DIST_SQR) {
                        continue;
                    }

                    BlockPos immutable = cursor.immutable();
                    boolean bound = existing.stream().anyMatch(t -> t.pos().equals(immutable));
                    
                    
                    
                    
                    
                    out.add(BindingCandidate.of(immutable, subLevelId, bound,
                            world.x - 0.5, world.y - 0.5, world.z - 0.5));
                }
            }
        }
    }
}
