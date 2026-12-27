package com.helicopter.firecontrol.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.core.Direction;





































public final class AimIndicator {

    
    private static final int CIRCLE_RADIUS = 14;

    
    private static final int BOX_HALF = 6;

    
    private static final int COLOR_AIM = 0xFFFFFFFF;

    
    private static final int COLOR_NOSE = 0xFF44FFEE;

    
    private static final int COLOR_ALIGNED = 0xFF44FF44;

    
    private static final double ALIGN_PX = 4.0;

    
    private static final double PX_PER_DEG = 4.0;

    
    private static final double MAX_OFFSET_PX = 120.0;

    private AimIndicator() {
    }

    






    public static void draw(GuiGraphics g, int cx, int cy) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        
        double[] nose = noseDirection(mc);
        if (nose == null) {
            return;   
        }

        
        var look = mc.player.getLookAngle();
        double llen = Math.sqrt(look.x * look.x + look.y * look.y + look.z * look.z);
        if (llen < 1.0e-9) {
            return;
        }
        double lx = look.x / llen, ly = look.y / llen, lz = look.z / llen;

        
        
        
        double noseYaw = Math.toDegrees(Math.atan2(-nose[0], -nose[2]));
        double lookYaw = Math.toDegrees(Math.atan2(-lx, -lz));
        double dYaw = wrapDeg(lookYaw - noseYaw);

        
        double nosePitch = Math.toDegrees(Math.asin(clamp(nose[1])));
        double lookPitch = Math.toDegrees(Math.asin(clamp(ly)));
        double dPitch = lookPitch - nosePitch;

        
        
        
        
        
        
        double offX = -dYaw * PX_PER_DEG;
        double offY = dPitch * PX_PER_DEG;

        
        double dist = Math.hypot(offX, offY);
        if (dist > MAX_OFFSET_PX) {
            offX *= MAX_OFFSET_PX / dist;
            offY *= MAX_OFFSET_PX / dist;
            dist = MAX_OFFSET_PX;
        }

        int noseX = cx + (int) Math.round(offX);
        int noseY = cy + (int) Math.round(offY);

        boolean aligned = dist <= ALIGN_PX;

        
        drawCircle(g, cx, cy, CIRCLE_RADIUS, aligned ? COLOR_ALIGNED : COLOR_AIM);

        
        drawSquare(g, noseX, noseY, BOX_HALF, aligned ? COLOR_ALIGNED : COLOR_NOSE);

        
        if (aligned) {
            g.fill(cx - 1, cy - 1, cx + 1, cy + 1, COLOR_ALIGNED);
        }
    }

    







    private static double[] noseDirection(Minecraft mc) {
        try {
            var sl = dev.ryanhcode.sable.Sable.HELPER
                    .getContainingClient(mc.player.position());
            if (sl == null || sl.logicalPose() == null) {
                return null;
            }
            var q = sl.logicalPose().orientation();
            if (q == null) {
                return null;
            }
            org.joml.Vector3d fwd = q.transform(new org.joml.Vector3d(0, 0, -1));
            if (!Double.isFinite(fwd.x) || !Double.isFinite(fwd.y) || !Double.isFinite(fwd.z)) {
                return null;
            }
            double len = fwd.length();
            if (len < 1.0e-9) {
                return null;
            }
            return new double[]{fwd.x / len, fwd.y / len, fwd.z / len};
        } catch (Throwable t) {
            return null;
        }
    }

    private static double wrapDeg(double deg) {
        if (!Double.isFinite(deg)) {
            return 0.0;
        }
        double d = deg % 360.0;
        if (d > 180.0) d -= 360.0;
        if (d < -180.0) d += 360.0;
        return d;
    }

    private static double clamp(double v) {
        if (!Double.isFinite(v)) return 0.0;
        return Math.max(-1.0, Math.min(1.0, v));
    }

    
    private static void drawSquare(GuiGraphics g, int cx, int cy, int r, int color) {
        int x0 = cx - r, x1 = cx + r;
        int y0 = cy - r, y1 = cy + r;
        g.fill(x0, y0, x1, y0 + 1, color);
        g.fill(x0, y1 - 1, x1, y1, color);
        g.fill(x0, y0, x0 + 1, y1, color);
        g.fill(x1 - 1, y0, x1, y1, color);
    }

    
    private static void drawCircle(GuiGraphics g, int cx, int cy, int r, int color) {
        int inner = Math.max(0, r - 2);
        for (int y = -r; y <= r; y++) {
            for (int x = -r; x <= r; x++) {
                int d2 = x * x + y * y;
                if (d2 <= r * r && d2 >= inner * inner) {
                    g.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, color);
                }
            }
        }
    }
}
