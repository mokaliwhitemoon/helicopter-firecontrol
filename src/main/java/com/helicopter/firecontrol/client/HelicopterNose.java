package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.control.NoseBasis;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;








































final class HelicopterNose {

    private HelicopterNose() {
    }

    





    static double noseYawDeg(@Nullable Player player) {
        if (player == null) {
            return 0.0;
        }
        try {
            double[] fwd = worldForward(player);
            if (fwd != null) {
                return NoseBasis.yawFrom(fwd);
            }
        } catch (Throwable ignored) {
            
        }
        return player.getYRot();
    }

    




    private static double @Nullable [] worldForward(Player player) {
        BlockPos pos = ClientPilotState.myController();
        if (pos == null) {
            return null;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        if (!(mc.level.getBlockEntity(pos) instanceof FireControlBlockEntity be)) {
            return null;
        }
        BlockPos head = be.noseHeadPos();
        BlockPos tail = be.noseTailPos();
        if (head == null || tail == null) {
            return null;
        }
        
        double[] plot = NoseBasis.forwardFrom(
                head.getX(), head.getZ(),
                tail.getX(), tail.getZ());
        if (plot == null) {
            return null;
        }
        return plotDirectionToWorld(be, plot);
    }

    













    private static double[] plotDirectionToWorld(FireControlBlockEntity be, double[] plot) {
        try {
            var sub = dev.ryanhcode.sable.Sable.HELPER.getContainingClient(be);
            if (sub == null) {
                return plot;   
            }
            var pose = sub.logicalPose();
            if (pose == null) {
                return plot;
            }
            var q = pose.orientation();
            if (q == null) {
                return plot;
            }
            var v = new org.joml.Vector3d(plot[0], plot[1], plot[2]);
            q.transform(v);
            double len = Math.sqrt(v.x * v.x + v.z * v.z);
            if (!Double.isFinite(len) || len < 1.0e-6) {
                return plot;   
            }
            return new double[]{v.x / len, 0.0, v.z / len};
        } catch (Throwable t) {
            return plot;
        }
    }
}
