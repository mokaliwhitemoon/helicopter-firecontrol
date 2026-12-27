package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.jetbrains.annotations.Nullable;















public final class FlightHudOverlay {

    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "flight_hud");

    








    public static final boolean HUD_WT_LEFT_BLOCK = true;

    
    
    
    
    
    private static final int COLOR_HORIZON = 0xFF66FF66;   
    private static final int COLOR_BODY = 0xFF66FF66;      
    private static final int COLOR_ARROW = 0xFF66FF66;     
    private static final int COLOR_TEXT = 0xFF66FF66;
    private static final int COLOR_DIM = 0x8866FF66;
    
    private static final int COLOR_HUD = 0xCC66FF66;
    
    private static final int COLOR_RETICLE = 0xAA66FF66;

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    private static final int HORIZON_LEN = 40;
    
    private static final int HORIZON_GAP = 45;
    
    private static final int HORIZON_DY = 8;

    

































    private static final int[][] W_POINTS = {
            {-54, 0},      
            {-30, 0},      
            {-14, 14},     
            {0, -3},       
            {14, 14},      
            {30, 0},       
            {54, 0},       
    };

    
    private static final int W_HALF = 54;

    
    private static final int NOSE_INDEX = 3;

    




    private static final int BASE_GAP = 10;
    
    private static final int BASE_LEN = 20;

    
    
    
    
    
    
    
    
    
    
    
    
    

    





    private static final int SCALE_MARGIN_RIGHT = 410;
    
    private static final int SCALE_TICKS = 20;
    
    private static final int SCALE_STEP = 8;
    
    private static final int SCALE_LONG = 14;
    private static final int SCALE_SHORT = 7;
    
    private static final int SCALE_LONG_EVERY = 4;

    
    
    
    
    
    

    
    private static final int RETICLE_RADIUS = 15;
    
    private static final int RETICLE_BOX_HALF = 7;
    
    private static final int RETICLE_SPIKE = 3;
    
    private static final int RETICLE_OFFSET_Y = -120;

    
    private static final int ARROW_LEN = 56;
    
    private static final int ARROW_HEAD_HALF = 3;
    
    private static final int ARROW_HEAD_H = 7;

    


    private static final float ARROW_MAX_DEG = 60f;

    








    private static final double HOVER_SPEED_EPS = 0.5;

    
    private static final int C_PANEL_BG = 0xA00A0E14;
    private static final int C_LABEL = 0xFF8A9AAA;
    private static final int C_OK = 0xFF4AE04A;
    private static final int C_WARN = 0xFFFFB020;
    private static final int C_ERR = 0xFFFF5555;
    private static final int C_ACCENT = 0xFF3D8BFD;

    private FlightHudOverlay() {
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, LAYER_ID,
                (guiGraphics, deltaTracker) -> render(guiGraphics));
    }

    private static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        if (!ClientPilotState.amDriving()) {
            return;
        }
        
        if (mc.player.getVehicle() == null && !isInSubLevel(mc)) {
            return;
        }

        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        Camera camera = mc.gameRenderer.getMainCamera();
        float pitch = camera.getXRot();       
        float yaw = camera.getYRot();
        float roll = 0.0f;

        
        
        
        
        
        
        
        
        
        
        float inertiaDeg = 0.0f;
        float speedMs = 0.0f;
        try {
            var sl = dev.ryanhcode.sable.Sable.HELPER
                    .getContainingClient(mc.player.position());
            if (sl != null && sl.logicalPose() != null) {
                var q = sl.logicalPose().orientation();
                if (q != null) {
                    
                    double qx = q.x, qy = q.y, qz = q.z, qw = q.w;
                    
                    double siny = 2.0 * (qw * qy + qx * qz);
                    double cosy = 1.0 - 2.0 * (qy * qy + qz * qz);
                    float bodyYaw = (float) Math.toDegrees(Math.atan2(siny, cosy));
                    double sinp = 2.0 * (qw * qx - qy * qz);
                    sinp = Math.max(-1.0, Math.min(1.0, sinp));
                    
                    
                    
                    float bodyPitch = (float) -Math.toDegrees(Math.asin(sinp));

                    
                    double sinr = 2.0 * (qw * qz + qx * qy);
                    double cosr = 1.0 - 2.0 * (qy * qy + qz * qz);
                    roll = (float) Math.toDegrees(Math.atan2(sinr, cosr));

                    
                    inertiaDeg = computeInertiaDeg(sl, bodyYaw, bodyPitch);
                }
            }
        } catch (Throwable ignored) {
            
        }

        
        
        
        
        
        
        if (!WtHudOverlay.ENABLE_WT_HUD) {

        
        drawStatusPanel(g, mc);

        
        
        
        
        
        if (HUD_WT_LEFT_BLOCK) {
            drawWtLeftBlock(g, mc, yaw, pitch);
        }

        
        
        
        
        
        
        int horizonY = cy + HORIZON_DY;
        g.fill(cx - HORIZON_LEN, horizonY, cx - HORIZON_GAP, horizonY + 1, COLOR_HORIZON);
        g.fill(cx + HORIZON_GAP, horizonY, cx + HORIZON_LEN, horizonY + 1, COLOR_HORIZON);

        
        drawBodyW(g, cx, horizonY, roll, pitch, inertiaDeg);

        
        
        
        
        
        
        
        
        AimIndicator.draw(g, cx, cy);

        
        
        String pitchText = String.format("俯仰 %+.1f°", -pitch);
        g.drawString(mc.font, pitchText, cx - 100, horizonY + 14, COLOR_TEXT);

        
        String yawText = String.format("航向 %03d°", wrap360(yaw));
        g.drawString(mc.font, yawText, cx + 40, horizonY + 14, COLOR_TEXT);

        
        String rollText = String.format("滚转 %+.1f°", roll);
        g.drawString(mc.font, rollText, cx - 100, horizonY + 26, COLOR_DIM);

        
        drawCrosshair(g, cx, cy);

        
        

        
        
        
        
        
        
        
        
        int scaleX = g.guiWidth() - SCALE_MARGIN_RIGHT;
        int scaleCenterY = cy - 60;
        int holdV = ClientFlightStatus.getHoldCollectivePercent();
        int collV = ClientFlightStatus.getCollectivePercent();
        float ratio = holdV > 0
                ? Math.clamp((float) collV / (holdV * 2f), 0f, 1f)
                : 0.5f;
        String scaleReadout = String.format("%d/%d%%", collV, holdV);
        drawVerticalScale(g, scaleX, scaleCenterY, ratio, scaleReadout);

        
        
        
        
        
        
        
        if (CenterHud.ENABLE_CENTER_HUD) {
            CenterHud.draw(g, mc);
        }

        }   

        
        
        
        
        
        
        
        WtHudOverlay.draw(g, mc);
    }

    





















    @Nullable
    private static org.joml.Vector3dc estimateWorldVelocity(
            dev.ryanhcode.sable.sublevel.ClientSubLevel csl) {
        try {
            var cur = csl.logicalPose();
            var prev = csl.lastPose();
            if (cur == null || prev == null) {
                return null;
            }
            org.joml.Vector3dc p0 = cur.position();
            org.joml.Vector3dc p1 = prev.position();
            if (p0 == null || p1 == null) {
                return null;
            }
            return new org.joml.Vector3d(
                    (p0.x() - p1.x()) / SECONDS_PER_TICK,
                    (p0.y() - p1.y()) / SECONDS_PER_TICK,
                    (p0.z() - p1.z()) / SECONDS_PER_TICK);
        } catch (Throwable t) {
            return null;
        }
    }

    
    private static final double SECONDS_PER_TICK = 0.05;

    





















    private static float computeInertiaDeg(Object subLevel, float bodyYaw, float bodyPitch) {
        if (!(subLevel instanceof dev.ryanhcode.sable.sublevel.ClientSubLevel csl)) {
            return 0.0f;
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        org.joml.Vector3dc vel = estimateWorldVelocity(csl);
        if (vel == null) {
            return 0.0f;
        }

        double vx = vel.x(), vy = vel.y(), vz = vel.z();
        double horiz = Math.hypot(vx, vz);

        
        if (horiz < HOVER_SPEED_EPS) {
            return 0.0f;
        }

        
        double yawRad = Math.toRadians(bodyYaw);
        double fx = -Math.sin(yawRad);
        double fz = Math.cos(yawRad);

        
        double rx = Math.cos(yawRad);
        double rz = Math.sin(yawRad);

        double forward = vx * fx + vz * fz;
        double right = vx * rx + vz * rz;

        
        
        
        
        
        
        
        
        
        
        double deg;
        if (Math.abs(forward) < 1e-6 && Math.abs(right) < 1e-6) {
            deg = 0.0;
        } else {
            deg = Math.toDegrees(Math.atan2(right, forward));
        }
        return (float) Math.max(-ARROW_MAX_DEG, Math.min(ARROW_MAX_DEG, deg));
    }

    



























    private static void drawBodyW(GuiGraphics g, int cx, int horizonY, float roll, float pitch,
                                  float inertiaDeg) {
        
        
        
        
        
        
        
        final int baseY = horizonY;

        
        
        int yOffset = Math.clamp((int) (pitch * 0.8), -40, 40);

        
        int outerL = W_HALF + BASE_GAP;
        drawThinLine(g, cx - outerL - BASE_LEN, baseY,
                cx - outerL, baseY, COLOR_BODY);
        drawThinLine(g, cx + outerL, baseY,
                cx + outerL + BASE_LEN, baseY, COLOR_BODY);

        
        double rad = Math.toRadians(roll);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);

        int n = W_POINTS.length;
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            double dx = W_POINTS[i][0];
            double dy = W_POINTS[i][1];
            xs[i] = cx + (int) Math.round(dx * cos - dy * sin);
            ys[i] = horizonY + yOffset + (int) Math.round(dx * sin + dy * cos);
        }

        for (int i = 0; i < n - 1; i++) {
            drawThinLine(g, xs[i], ys[i], xs[i + 1], ys[i + 1], COLOR_BODY);
        }

        
        checkSymmetry();

        
        
        
        
        
        
        
        
        
        
        
        
        
        double a = Math.toRadians(inertiaDeg);
        double ox = Math.sin(a) * ARROW_LEN;
        double oy = ARROW_LEN - Math.cos(a) * ARROW_LEN;

        drawSightArrow(g, cx, horizonY + yOffset + W_POINTS[NOSE_INDEX][1],
                ox, oy);
    }

    














    private static void drawSightArrow(GuiGraphics g, int noseX, int noseY,
                                       double offX, double offY) {
        int tipX = noseX + (int) Math.round(offX);
        int tipY = noseY - ARROW_LEN + (int) Math.round(offY);

        
        drawThinLine(g, noseX, noseY, tipX, tipY, COLOR_ARROW);

        
        
        
        double vx = noseX - tipX;
        double vy = noseY - tipY;
        double len = Math.hypot(vx, vy);
        if (len < 1e-6) {
            return;
        }
        vx /= len;
        vy /= len;
        
        double px = -vy;
        double py = vx;

        int baseX = (int) Math.round(tipX + vx * ARROW_HEAD_H);
        int baseY = (int) Math.round(tipY + vy * ARROW_HEAD_H);
        int lx = (int) Math.round(baseX + px * ARROW_HEAD_HALF);
        int ly = (int) Math.round(baseY + py * ARROW_HEAD_HALF);
        int rx = (int) Math.round(baseX - px * ARROW_HEAD_HALF);
        int ry = (int) Math.round(baseY - py * ARROW_HEAD_HALF);

        fillTriangle(g, tipX, tipY, lx, ly, rx, ry, COLOR_ARROW);
    }

    





    private static void fillTriangle(GuiGraphics g,
                                     int x0, int y0, int x1, int y1, int x2, int y2,
                                     int color) {
        int minX = Math.min(x0, Math.min(x1, x2));
        int maxX = Math.max(x0, Math.max(x1, x2));
        int minY = Math.min(y0, Math.min(y1, y2));
        int maxY = Math.max(y0, Math.max(y1, y2));

        double area = (x1 - x0) * (double) (y2 - y0) - (x2 - x0) * (double) (y1 - y0);
        if (Math.abs(area) < 1e-9) {
            return;
        }

        for (int y = minY; y <= maxY; y++) {
            boolean rowStarted = false;
            int runStart = 0;
            for (int x = minX; x <= maxX + 1; x++) {
                boolean inside = x <= maxX && insideTriangle(x, y, x0, y0, x1, y1, x2, y2, area);
                if (inside && !rowStarted) {
                    rowStarted = true;
                    runStart = x;
                } else if (!inside && rowStarted) {
                    
                    g.fill(runStart, y, x, y + 1, color);
                    rowStarted = false;
                }
            }
        }
    }

    
    private static boolean insideTriangle(double px, double py,
                                          int x0, int y0, int x1, int y1, int x2, int y2,
                                          double area) {
        double d0 = (x1 - x0) * (py - y0) - (px - x0) * (double) (y1 - y0);
        double d1 = (x2 - x1) * (py - y1) - (px - x1) * (double) (y2 - y1);
        double d2 = (x0 - x2) * (py - y2) - (px - x2) * (double) (y0 - y2);
        return (d0 >= 0 && d1 >= 0 && d2 >= 0) || (d0 <= 0 && d1 <= 0 && d2 <= 0);
    }

    











    private static void checkSymmetry() {
        if (symmetryChecked) {
            return;
        }
        symmetryChecked = true;

        int n = W_POINTS.length;
        StringBuilder err = new StringBuilder();

        
        if (n % 2 == 0) {
            err.append("点数是偶数，没有唯一中线点；");
        }
        for (int i = 0; i < n / 2; i++) {
            int[] l = W_POINTS[i];
            int[] r = W_POINTS[n - 1 - i];
            if (l[0] != -r[0] || l[1] != r[1]) {
                err.append(String.format("第%d点%s 与 第%d点%s 不对称；",
                        i, java.util.Arrays.toString(l), n - 1 - i, java.util.Arrays.toString(r)));
            }
        }
        if (n % 2 == 1 && W_POINTS[n / 2][0] != 0) {
            err.append("中线点 x 不为 0；");
        }

        if (err.length() > 0) {
            HelicopterFireControl.LOGGER.error("[HUD] W 左右不对称！{}", err);
        } else {
            HelicopterFireControl.LOGGER.debug("[HUD] W 对称性自检通过（{} 个点）", n);
        }
    }

    
    private static boolean symmetryChecked = false;

    









    private static void drawThinLine(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        drawLine(g, x0, y0, x1, y1, color, LINE_THICK);
    }

    





















    private static void drawLine(GuiGraphics g, int x0, int y0, int x1, int y1,
                                 int color, int thick) {
        thick = Math.max(1, thick);
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);

        
        
        
        final int nx, ny;
        if (dx >= dy) {
            nx = 0;
            ny = 1;
        } else {
            nx = 1;
            ny = 0;
        }

        for (int off = 0; off < thick; off++) {
            draw1pxLine(g, x0 + nx * off, y0 + ny * off,
                    x1 + nx * off, y1 + ny * off, color);
        }
    }

    
    private static void draw1pxLine(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        
        if (y0 == y1) {
            g.fill(Math.min(x0, x1), y0, Math.max(x0, x1) + 1, y0 + 1, color);
            return;
        }
        
        if (x0 == x1) {
            g.fill(x0, Math.min(y0, y1), x0 + 1, Math.max(y0, y1) + 1, color);
            return;
        }

        
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int steps = Math.max(dx, dy);
        if (steps == 0) {
            g.fill(x0, y0, x0 + 1, y0 + 1, color);
            return;
        }
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            int px = (int) Math.round(x0 + (x1 - x0) * t);
            int py = (int) Math.round(y0 + (y1 - y0) * t);
            g.fill(px, py, px + 1, py + 1, color);
        }
    }

    
    private static final int LINE_THICK = 2;

    









    private static void drawVerticalScale(GuiGraphics g, int x, int centerY,
                                          float indicatorRatio, String readout) {
        int halfTicks = SCALE_TICKS / 2;
        int top = centerY - halfTicks * SCALE_STEP;

        
        for (int i = 0; i <= SCALE_TICKS; i++) {
            int y = top + i * SCALE_STEP;
            boolean isLong = (i % SCALE_LONG_EVERY) == 0;
            int len = isLong ? SCALE_LONG : SCALE_SHORT;
            drawLine(g, x - len, y, x, y, COLOR_HUD, LINE_THICK);
        }

        
        float r = Math.clamp(indicatorRatio, 0f, 1f);
        int iy = top + Math.round((SCALE_TICKS - r * SCALE_TICKS) * SCALE_STEP);
        drawHollowTriangleLeft(g, x + 8, iy, 6, COLOR_HUD);

        
        if (readout != null && !readout.isEmpty()) {
            Minecraft mc = Minecraft.getInstance();
            g.drawString(mc.font, readout, x + 20, iy - 4, COLOR_HUD, true);
        }
    }

    






    private static void drawHollowTriangleLeft(GuiGraphics g, int tipX, int cy, int size, int color) {
        int baseX = tipX + size * 2;
        drawLine(g, tipX, cy, baseX, cy - size, color, LINE_THICK);
        drawLine(g, tipX, cy, baseX, cy + size, color, LINE_THICK);
        drawLine(g, baseX, cy - size, baseX, cy + size, color, LINE_THICK);
    }

    





    private static void drawCircularReticle(GuiGraphics g, int cx, int cy) {
        
        int r = RETICLE_RADIUS;
        int steps = (int) (2 * Math.PI * r * 1.6);   
        steps = Math.max(48, steps);
        for (int i = 0; i < steps; i++) {
            double a0 = 2 * Math.PI * i / steps;
            double a1 = 2 * Math.PI * (i + 1) / steps;
            int x0 = cx + (int) Math.round(Math.cos(a0) * r);
            int y0 = cy + (int) Math.round(Math.sin(a0) * r);
            int x1 = cx + (int) Math.round(Math.cos(a1) * r);
            int y1 = cy + (int) Math.round(Math.sin(a1) * r);
            drawLine(g, x0, y0, x1, y1, COLOR_RETICLE, LINE_THICK);
        }

        
        int b = RETICLE_BOX_HALF;
        drawLine(g, cx - b, cy - b, cx + b, cy - b, COLOR_RETICLE, LINE_THICK);
        drawLine(g, cx - b, cy + b, cx + b, cy + b, COLOR_RETICLE, LINE_THICK);
        drawLine(g, cx - b, cy - b, cx - b, cy + b, COLOR_RETICLE, LINE_THICK);
        drawLine(g, cx + b, cy - b, cx + b, cy + b, COLOR_RETICLE, LINE_THICK);

        
        int s = RETICLE_SPIKE;
        drawLine(g, cx - b, cy - b, cx - b - s, cy - b - s, COLOR_RETICLE, LINE_THICK);
        drawLine(g, cx + b, cy - b, cx + b + s, cy - b - s, COLOR_RETICLE, LINE_THICK);
        drawLine(g, cx - b, cy + b, cx - b - s, cy + b + s, COLOR_RETICLE, LINE_THICK);
        drawLine(g, cx + b, cy + b, cx + b + s, cy + b + s, COLOR_RETICLE, LINE_THICK);
    }

    
    private static void drawCrosshair(GuiGraphics g, int cx, int cy) {
        g.fill(cx - 6, cy, cx - 2, cy + 1, COLOR_DIM);
        g.fill(cx + 3, cy, cx + 7, cy + 1, COLOR_DIM);
        g.fill(cx, cy - 6, cx + 1, cy - 2, COLOR_DIM);
        g.fill(cx, cy + 3, cx + 1, cy + 7, COLOR_DIM);
    }

    




















    private static void drawWtLeftBlock(GuiGraphics g, Minecraft mc,
                                        float cameraYaw, float cameraPitch) {
        int coll = ClientFlightStatus.getCollectivePercent();
        int power = ClientFlightStatus.getPowerPercent();
        
        
        int lever = ClientFlightStatus.getLeverPercent();
        int leverRate = ClientFlightStatus.getLeverRatePerSec();

        double altitude = Double.NaN;
        double verticalSpeed = Double.NaN;
        double airspeed = Double.NaN;
        double heading = Double.NaN;
        
        double pitchDeg = -cameraPitch;
        double rollDeg = 0.0;

        try {
            var sl = dev.ryanhcode.sable.Sable.HELPER
                    .getContainingClient(mc.player.position());
            if (sl != null && sl.logicalPose() != null) {
                var pos = sl.logicalPose().position();
                if (pos != null) {
                    altitude = pos.y();
                }
                org.joml.Vector3dc vel = estimateWorldVelocity(sl);
                if (vel != null) {
                    verticalSpeed = vel.y();
                    airspeed = Math.hypot(vel.x(), vel.z());
                }
                var q = sl.logicalPose().orientation();
                if (q != null) {
                    
                    double qx = q.x, qy = q.y, qz = q.z, qw = q.w;
                    double siny = 2.0 * (qw * qy + qx * qz);
                    double cosy = 1.0 - 2.0 * (qy * qy + qz * qz);
                    heading = Math.toDegrees(Math.atan2(siny, cosy));
                    double sinp = 2.0 * (qw * qx - qy * qz);
                    sinp = Math.max(-1.0, Math.min(1.0, sinp));
                    pitchDeg = -Math.toDegrees(Math.asin(sinp));
                    double sinr = 2.0 * (qw * qz + qx * qy);
                    double cosr = 1.0 - 2.0 * (qy * qy + qz * qz);
                    rollDeg = Math.toDegrees(Math.atan2(sinr, cosr));
                }
            }
        } catch (Throwable ignored) {
            
        }

        
        if (!Double.isFinite(altitude)) {
            altitude = mc.player.getY();
            
            var dm = mc.player.getDeltaMovement();
            verticalSpeed = dm.y * 20.0;
            airspeed = Math.hypot(dm.x, dm.z) * 20.0;
            pitchDeg = -cameraPitch;
            rollDeg = 0.0;
        }
        if (!Double.isFinite(heading)) {
            heading = cameraYaw;
        }

        HudWtBlock.draw(g, mc, new HudWtBlock.Data(
                coll, power, lever, leverRate,
                altitude, verticalSpeed, airspeed, heading, pitchDeg, rollDeg));
    }

    





















    private static void drawStatusPanel(GuiGraphics g, Minecraft mc) {
        
        
        
        
        
        final int x = 215;
        final int y = 306;        
        final int lineHeight = 10;
        final int padX = 4;
        final int padY = 3;
        
        final int labelWidth = 30;

        String[] labels = {"姿态", "视角", "限制", "推力", "配平", "动力", "总距", "高度", "定高"};
        String[] values = new String[9];
        int[] colors = new int[9];

        
        
        if (ClientFlightStatus.getMode() == 1) {
            values[0] = "按键";
            colors[0] = C_WARN;
        } else {
            values[0] = "头瞄";
            colors[0] = C_ACCENT;
        }

        
        if (ClientFlightStatus.isFreeLook()) {
            values[1] = "自由";
            colors[1] = C_WARN;
        } else {
            values[1] = "锁定";
            colors[1] = C_OK;
        }

        
        if (ClientFlightStatus.isLimitOverride()) {
            values[2] = "解除";
            colors[2] = C_WARN;
        } else {
            values[2] = "±75°";
            colors[2] = C_OK;
        }

        
        int activeThrusters = ClientFlightStatus.getActiveThrusters();
        int totalBindings = ClientFlightStatus.getTotalBindings();
        values[3] = activeThrusters + "/" + totalBindings;
        if (activeThrusters <= 0) {
            
            
            values[3] = values[3] + " 无推力";
            colors[3] = C_ERR;
        } else if (activeThrusters < totalBindings) {
            
            colors[3] = C_WARN;
        } else {
            colors[3] = C_OK;
        }

        
        
        
        
        
        
        int bal = ClientFlightStatus.getBalanceStatus();
        int balPct = ClientFlightStatus.getBalancePercent();
        switch (bal) {
            case 1 -> {
                values[4] = "正常 " + balPct + "%";
                colors[4] = C_OK;
            }
            case 2 -> {
                
                values[4] = "吃紧 " + balPct + "%";
                colors[4] = C_WARN;
            }
            case 3 -> {
                
                values[4] = "失衡 " + balPct + "%";
                colors[4] = C_ERR;
            }
            default -> {
                values[4] = "无推力器";
                colors[4] = C_LABEL;
            }
        }

        
        
        
        
        int rpm = ClientFlightStatus.getRpmPercent();
        int power = ClientFlightStatus.getPowerPercent();
        values[5] = power + "%";
        if (rpm <= 0) {
            values[5] = power + "% 桨未转";
            colors[5] = C_ERR;
        } else if (power <= 0) {
            colors[5] = C_LABEL;
        } else if (power < 30) {
            colors[5] = C_WARN;
        } else {
            colors[5] = C_OK;
        }

        
        
        
        
        int coll = ClientFlightStatus.getCollectivePercent();
        int hold = ClientFlightStatus.getHoldCollectivePercent();
        values[6] = coll + "%";
        colors[6] = C_OK;

        
        
        
        
        
        int trend = ClientFlightStatus.verticalTrend();
        switch (trend) {
            case 1 -> {
                values[7] = "爬升 " + coll + "/" + hold + "%";
                colors[7] = C_ACCENT;
            }
            case -1 -> {
                values[7] = "下降 " + coll + "/" + hold + "%";
                colors[7] = C_WARN;
            }
            default -> {
                values[7] = "保持 " + coll + "/" + hold + "%";
                colors[7] = C_OK;
            }
        }

        
        
        
        
        if (ClientFlightStatus.isAltitudeLocked()) {
            values[8] = "已锁定";
            colors[8] = C_ACCENT;   
        } else {
            values[8] = "关闭";
            colors[8] = C_LABEL;    
        }

        
        
        
        boolean working = ClientFlightStatus.isActive();
        String title = working ? "火控 工作" : "火控 待机";
        int titleColor = working ? C_OK : C_WARN;

        
        if (bal == 3) {
            titleColor = C_ERR;
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        final float s = PANEL_TEXT_SCALE;
        final int rowH = Math.round(9f * s * 1.7f);

        int labelMax = maxLabelWidth(mc, labels);
        labelMax = Math.max(labelMax, mc.font.width(title));
        int valueLeft = Math.round(labelMax + MIN_GAP);
        int valueRight = valueLeft + VALUE_COL_W;

        
        
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(s, s, 1f);

        try {
            int rowY = 0;

            
            drawRow(g, mc, title, "", rowY, 0, valueRight, titleColor);
            rowY += rowH;

            for (int i = 0; i < labels.length; i++) {
                if (labels[i] == null || labels[i].isEmpty()) {
                    rowY += rowH;
                    continue;    
                }
                drawRow(g, mc, labels[i], values[i], rowY, 0, valueRight, colors[i]);
                rowY += rowH;
            }
        } finally {
            pose.popPose();
        }
    }

    









    








    private static final float PANEL_TEXT_SCALE = 1.15f;

    
    private static final int VALUE_COL_W = 96;

    

















    private static final int MIN_GAP = 12;

    




    private static void drawRow(GuiGraphics g, Minecraft mc, String label, String value,
                                int rowY, int labelX, int valueRight, int valueColor) {
        if (label != null && !label.isEmpty()) {
            g.drawString(mc.font, label, labelX, rowY, C_LABEL, true);
        }
        if (value != null && !value.isEmpty()) {
            int w = mc.font.width(value);
            g.drawString(mc.font, value, valueRight - w, rowY, valueColor, true);
        }
    }

    






    private static int maxLabelWidth(Minecraft mc, String[] labels) {
        int max = 0;
        for (String s : labels) {
            if (s != null && !s.isEmpty()) {
                max = Math.max(max, mc.font.width(s));
            }
        }
        return max;
    }

    








    private static boolean isInSubLevel(Minecraft mc) {
        try {
            return dev.ryanhcode.sable.Sable.HELPER
                    .getContainingClient(mc.player.position()) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    private static int wrap360(float deg) {
        return Mth.floor(Mth.positiveModulo(deg, 360.0f));
    }
}
