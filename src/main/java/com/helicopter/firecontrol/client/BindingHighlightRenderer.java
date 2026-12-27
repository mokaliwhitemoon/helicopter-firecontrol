package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.binding.BindingCandidate;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


























@EventBusSubscriber(modid = com.helicopter.firecontrol.HelicopterFireControl.MOD_ID,
        value = Dist.CLIENT)
public final class BindingHighlightRenderer {

    private BindingHighlightRenderer() {
    }

    
    private static final float[] UNBOUND_COLOR = {0.25f, 0.6f, 1.0f, 0.8f};
    
    private static final float[] BOUND_COLOR = {1.0f, 0.25f, 0.25f, 0.8f};

    
    private static final double INFLATE = 0.002;

    








    private static final Map<UUID, dev.ryanhcode.sable.sublevel.ClientSubLevel> SUBLEVEL_CACHE =
            new HashMap<>();

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        renderNoseIndicator(event, mc);

        if (!ClientBindingState.isActive()) {
            return;
        }

        List<BindingCandidate> candidates = ClientBindingState.getCandidates();
        if (candidates.isEmpty()) {
            return;
        }

        
        refreshCache(mc);

        
        
        
        logDiagnostics(mc, candidates);

        Vec3 camPos = event.getCamera().getPosition();
        
        
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);

        
        var buffers = mc.renderBuffers().bufferSource();
        var lineBuffer = buffers.getBuffer(net.minecraft.client.renderer.RenderType.lines());

        for (BindingCandidate c : candidates) {
            AABB box = worldBox(mc, c, partialTick);
            if (box == null) {
                continue;
            }

            AABB moved = box.inflate(INFLATE).move(-camPos.x, -camPos.y, -camPos.z);

            float[] color = c.bound() ? BOUND_COLOR : UNBOUND_COLOR;

            LevelRenderer.renderLineBox(
                    event.getPoseStack(), lineBuffer, moved,
                    color[0], color[1], color[2], color[3]);
        }

        buffers.endBatch(net.minecraft.client.renderer.RenderType.lines());
    }

    












    private static void renderNoseIndicator(RenderLevelStageEvent event, Minecraft mc) {
        try {
            
            
            
            
            if (!ClientNoseConfig.isConfiguring()) {
                return;
            }

            
            
            
            if (ClientPilotState.amDriving()) {
                return;
            }
            if (mc.player == null || mc.level == null) {
                return;
            }

            
            
            
            
            
            
            
            
            
            
            
            
            
            float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            var pose = noseRenderPose(mc, partialTick);
            if (pose == null) {
                logNoseDiag();
            }
            Vec3 camPos = event.getCamera().getPosition();
            var buffers = mc.renderBuffers().bufferSource();
            var lineBuffer = buffers.getBuffer(net.minecraft.client.renderer.RenderType.lines());

            BlockPos head = ClientNoseConfig.headPos();
            if (head != null) {
                AABB box = pose != null ? cornerBox(pose, head) : plotBox(head);
                AABB moved = box.inflate(0.05).move(-camPos.x, -camPos.y, -camPos.z);
                LevelRenderer.renderLineBox(event.getPoseStack(), lineBuffer, moved,
                        1.0f, 0.15f, 0.15f, 1.0f);   
            }

            BlockPos tail = ClientNoseConfig.tailPos();
            if (tail != null) {
                AABB box = pose != null ? cornerBox(pose, tail) : plotBox(tail);
                AABB moved = box.inflate(0.05).move(-camPos.x, -camPos.y, -camPos.z);
                LevelRenderer.renderLineBox(event.getPoseStack(), lineBuffer, moved,
                        0.6f, 0.6f, 0.6f, 1.0f);     
            }

            buffers.endBatch(net.minecraft.client.renderer.RenderType.lines());
        } catch (Throwable ignored) {
            
        }
    }

    













    private static dev.ryanhcode.sable.companion.math.Pose3dc noseRenderPose(Minecraft mc, float partialTick) {
        BlockPos controller = ClientNoseConfig.controllerPos();
        if (controller == null) {
            return null;
        }
        try {
            if (!(mc.level.getBlockEntity(controller) instanceof FireControlBlockEntity be)) {
                return null;
            }
            var sl = dev.ryanhcode.sable.Sable.HELPER.getContainingClient(be);
            if (sl == null) {
                return null;
            }
            return sl.renderPose(partialTick);
        } catch (Throwable t) {
            return null;
        }
    }

    
    private static AABB plotBox(BlockPos pos) {
        return new AABB(pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
    }

    
    private static long lastNoseDiagMs = 0L;

    






    private static void logNoseDiag() {
        long now = System.currentTimeMillis();
        if (now - lastNoseDiagMs < 2000L) {
            return;
        }
        lastNoseDiagMs = now;
        try {
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[机头红框] 拿不到 SubLevel/渲染姿态 → 退回 plot 坐标绘制（红框可能不在视野内）"
                            + " controller={}",
                    ClientNoseConfig.controllerPos());
        } catch (Throwable ignored) {
            
        }
    }

    





    private static java.util.UUID currentControllerId(net.minecraft.core.BlockPos pos) {
        return java.util.UUID.nameUUIDFromBytes((
                pos.getX() + ":" + pos.getY() + ":" + pos.getZ()).getBytes());
    }

    
    private static long lastDiagMs = 0L;

    









    private static void logDiagnostics(Minecraft mc, List<BindingCandidate> candidates) {
        long now = System.currentTimeMillis();
        if (now - lastDiagMs < 2000L) {
            return;
        }
        lastDiagMs = now;
        try {
            BindingCandidate first = candidates.isEmpty() ? null : candidates.get(0);
            String firstInfo = "-";
            if (first != null) {
                boolean cached = first.subLevelId() != null
                        && SUBLEVEL_CACHE.containsKey(first.subLevelId());
                firstInfo = "subLevel=" + (first.subLevelId() == null ? "null"
                        : first.subLevelId().toString().substring(0, 8))
                        + " 缓存命中=" + cached
                        + " 服务端世界坐标=" + (first.hasWorldPos()
                        ? String.format(java.util.Locale.ROOT, "%.2f,%.2f,%.2f",
                        first.worldX(), first.worldY(), first.worldZ())
                        : "无");
            }
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[绑定框诊断] 候选={} SubLevel缓存={} 第一个: {}",
                    candidates.size(), SUBLEVEL_CACHE.size(), firstInfo);
        } catch (Throwable ignored) {
            
        }
    }

    
    private static void refreshCache(Minecraft mc) {
        int liveCount;
        boolean needsRebuild = false;
        for (var sl : SUBLEVEL_CACHE.values()) {
            if (sl == null || sl.isRemoved()) {
                needsRebuild = true;
                break;
            }
        }
        try {
            var container = dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(mc.level);
            liveCount = container == null ? 0 : container.getAllSubLevels().size();
            if (!needsRebuild && SUBLEVEL_CACHE.size() == liveCount && !SUBLEVEL_CACHE.isEmpty()) {
                return;
            }
            SUBLEVEL_CACHE.clear();
            if (container != null) {
                for (var sl : container.getAllSubLevels()) {
                    if (sl != null && !sl.isRemoved() && sl.getUniqueId() != null) {
                        SUBLEVEL_CACHE.put(sl.getUniqueId(), sl);
                    }
                }
            }
        } catch (Throwable t) {
            
        }
    }

    




    private static AABB worldBox(Minecraft mc, BindingCandidate c, float partialTick) {
        
        if (c.subLevelId() == null) {
            Vec3 corner = Vec3.atLowerCornerOf(c.pos());
            return new AABB(corner, corner.add(1, 1, 1));
        }

        
        var sl = SUBLEVEL_CACHE.get(c.subLevelId());
        if (sl != null) {
            try {
                var pose = sl.renderPose(partialTick);
                if (pose != null) {
                    org.joml.Vector3d local = new org.joml.Vector3d(
                            c.pos().getX(), c.pos().getY(), c.pos().getZ());
                    org.joml.Vector3d world = pose.transformPosition(local, new org.joml.Vector3d());
                    
                    
                    return cornerBox(pose, c.pos());
                }
            } catch (Throwable ignored) {
                
            }
        }

        
        if (c.hasWorldPos()) {
            return new AABB(c.worldX(), c.worldY(), c.worldZ(),
                    c.worldX() + 1, c.worldY() + 1, c.worldZ() + 1);
        }

        
        Vec3 corner = Vec3.atLowerCornerOf(c.pos());
        return new AABB(corner, corner.add(1, 1, 1));
    }

    
    private static AABB cornerBox(dev.ryanhcode.sable.companion.math.Pose3dc pose,
                                  net.minecraft.core.BlockPos pos) {
        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY,
                minZ = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY,
                maxZ = Double.NEGATIVE_INFINITY;
        for (int corner = 0; corner < 8; corner++) {
            org.joml.Vector3d local = new org.joml.Vector3d(
                    pos.getX() + ((corner & 1) == 0 ? 0 : 1),
                    pos.getY() + ((corner & 2) == 0 ? 0 : 1),
                    pos.getZ() + ((corner & 4) == 0 ? 0 : 1));
            org.joml.Vector3d world = pose.transformPosition(local, new org.joml.Vector3d());
            minX = Math.min(minX, world.x);
            minY = Math.min(minY, world.y);
            minZ = Math.min(minZ, world.z);
            maxX = Math.max(maxX, world.x);
            maxY = Math.max(maxY, world.y);
            maxZ = Math.max(maxZ, world.z);
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    
    public static void resetCache() {
        SUBLEVEL_CACHE.clear();
    }
}
