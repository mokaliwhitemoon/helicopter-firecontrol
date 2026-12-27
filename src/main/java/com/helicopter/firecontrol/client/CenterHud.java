package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;













































public final class CenterHud {

    




    public static final boolean ENABLE_CENTER_HUD = true;

    
    public static final String VERSION = "v1-透视投影-20261207";

    
    
    

    
    private static final int COLOR = 0xFF66FF66;

    
    private static final int LINE_THICK = 2;

    
    
    
    
    
    

    
    private static final int BAR_LEN = 20;
    
    private static final int BAR_GAP = 15;

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    private static final double W_HALF = 25.0;
    
    private static final double W_PEAK_DY = -15.0;
    
    private static final double W_VALLEY_X = 13.0;
    
    private static final double W_VALLEY_DY = 15.0;

    
    private static final double[][] W_POINTS = {
            {-W_HALF, W_PEAK_DY},        
            {-W_VALLEY_X, W_VALLEY_DY},  
            {0.0, 0.0},                  
            {W_VALLEY_X, W_VALLEY_DY},   
            {W_HALF, W_PEAK_DY},         
    };

    





    public static final double W_ROLL_SIGN = 1.0;

    
    
    

    









    private static final double ARROW_3D_LENGTH = 60.0;

    
    private static final double ARROW_NEAR_Z = 0.1;

    
    private static final double ARROW_MAX_PX = 90.0;

    






    private static final double ARROW_FALLBACK_PX = 24.0;

    
    private static final double ARROW_HEAD_LEN = 7.0;
    private static final double ARROW_HEAD_HALF = 3.5;

    






    private static final double HOVER_SPEED_EPS = 0.5;
    private static final double HOVER_RELEASE_SPEED_EPS = 1.0;
    private static boolean arrowHoverHeld = true;

    
    private static final double SECONDS_PER_TICK = 0.05;

    
    private static final long LOG_INTERVAL_NANOS = 2_000_000_000L;

    
    private static long lastLogNanos = 0L;

    
    private static boolean initLogged = false;

    private CenterHud() {
    }

    
    
    

    










    public static void draw(GuiGraphics g, Minecraft mc) {
        if (!ENABLE_CENTER_HUD) {
            return;
        }
        if (mc == null || mc.player == null || mc.level == null) {
            return;
        }

        initOnce(mc);

        
        Data d = readData(mc);
        if (!d.poseOk) {
            
            return;
        }

        final int cx = g.guiWidth() / 2;
        final int cy = g.guiHeight() / 2;

        
        
        int lineY = cy - LINE_THICK / 2;
        g.fill(cx - BAR_GAP - BAR_LEN, lineY, cx - BAR_GAP, lineY + LINE_THICK, COLOR);
        g.fill(cx + BAR_GAP, lineY, cx + BAR_GAP + BAR_LEN, lineY + LINE_THICK, COLOR);

        
        drawBodyW(g, cx, cy, d.rollDeg);

        
        drawVelocityArrow(g, mc, cx, cy, d);

        
        logStatus(d, mc);
    }

    
    
    

    














    public static double[] cameraBasis(double camYawDeg, double camPitchDeg) {
        double yaw = Math.toRadians(camYawDeg);
        double pitch = Math.toRadians(camPitchDeg);
        double sy = Math.sin(yaw), cy = Math.cos(yaw);
        double sp = Math.sin(pitch), cp = Math.cos(pitch);

        double rx = -cy, ry = 0.0, rz = -sy;
        double ux = -sy * sp, uy = cp, uz = cy * sp;
        double fx = -sy * cp, fy = -sp, fz = cy * cp;
        return new double[]{rx, ry, rz, ux, uy, uz, fx, fy, fz};
    }

    



















    public static double screenDirForVelocity(double vx, double vy, double vz,
                                              double camYawDeg, double camPitchDeg) {
        if (!Double.isFinite(vx) || !Double.isFinite(vy) || !Double.isFinite(vz)
                || !Double.isFinite(camYawDeg) || !Double.isFinite(camPitchDeg)) {
            return -90.0;
        }
        double[] b = cameraBasis(camYawDeg, camPitchDeg);
        double sRight = vx * b[0] + vy * b[1] + vz * b[2];
        double sUp = vx * b[3] + vy * b[4] + vz * b[5];
        return atan2ScreenDeg(sRight, sUp);
    }

    





    public static double atan2ScreenDeg(double sRight, double sUp) {
        if (!Double.isFinite(sRight) || !Double.isFinite(sUp)) {
            return -90.0;
        }
        if (Math.abs(sRight) < 1e-9 && Math.abs(sUp) < 1e-9) {
            return -90.0;
        }
        
        double deg = Math.toDegrees(Math.atan2(-sUp, sRight));
        
        if (deg <= -180.0) {
            deg += 360.0;
        }
        return deg;
    }

    










    public static double[] rotatePoint(double x, double y, double deg) {
        if (!Double.isFinite(deg)) {
            return new double[]{x, y};
        }
        double rad = Math.toRadians(deg);
        double c = Math.cos(rad);
        double s = Math.sin(rad);
        return new double[]{x * c - y * s, x * s + y * c};
    }

    
























    @Nullable
    public static double[] projectWorldDirToScreen(double dirX, double dirY, double dirZ,
                                                   double camYawDeg, double camPitchDeg,
                                                   double fovDeg, double guiHeight) {
        if (!Double.isFinite(dirX) || !Double.isFinite(dirY) || !Double.isFinite(dirZ)
                || !Double.isFinite(fovDeg) || fovDeg <= 1.0 || fovDeg >= 179.0
                || !Double.isFinite(guiHeight) || guiHeight <= 0.0) {
            return null;
        }
        double len = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
        if (len < 1e-9) {
            return null;
        }
        
        double ux = dirX / len, uy = dirY / len, uz = dirZ / len;

        double[] b = cameraBasis(camYawDeg, camPitchDeg);
        double dX = ux * ARROW_3D_LENGTH;
        double dY = uy * ARROW_3D_LENGTH;
        double dZ = uz * ARROW_3D_LENGTH;

        double pcX = dX * b[0] + dY * b[1] + dZ * b[2];
        double pcY = dX * b[3] + dY * b[4] + dZ * b[5];
        
        double pcZ = -(dX * b[6] + dY * b[7] + dZ * b[8]);

        if (pcZ >= -ARROW_NEAR_Z) {
            return null;   
        }

        double f = (guiHeight / 2.0) / Math.tan(Math.toRadians(fovDeg) / 2.0);
        double sx = (pcX / -pcZ) * f;
        double sy = (pcY / -pcZ) * f;
        if (!Double.isFinite(sx) || !Double.isFinite(sy)) {
            return null;
        }
        return new double[]{sx, sy};
    }

    

























    public static double[] worldDirToScreenPx(double dirX, double dirY, double dirZ,
                                              double camYawDeg, double camPitchDeg,
                                              double fovDeg, double guiHeight,
                                              double maxLenPx, double fallbackLenPx) {
        if (!Double.isFinite(dirX) || !Double.isFinite(dirY) || !Double.isFinite(dirZ)
                || !Double.isFinite(camYawDeg) || !Double.isFinite(camPitchDeg)
                || !Double.isFinite(fovDeg) || fovDeg <= 1.0 || fovDeg >= 179.0
                || !Double.isFinite(guiHeight) || guiHeight <= 0.0
                || !Double.isFinite(maxLenPx) || maxLenPx <= 0.0
                || !Double.isFinite(fallbackLenPx) || fallbackLenPx <= 0.0) {
            return null;
        }
        double len = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
        if (len < 1e-9) {
            return null;
        }
        double ux = dirX / len, uy = dirY / len, uz = dirZ / len;

        double[] b = cameraBasis(camYawDeg, camPitchDeg);
        double sRight = ux * b[0] + uy * b[1] + uz * b[2];
        double sUp = ux * b[3] + uy * b[4] + uz * b[5];
        double sFwd = ux * b[6] + uy * b[7] + uz * b[8];

        
        double scrX = sRight;
        double scrY = -sUp;
        double dirLen = Math.hypot(scrX, scrY);
        if (dirLen < 1e-9) {
            return null;   
        }

        double f = (guiHeight / 2.0) / Math.tan(Math.toRadians(fovDeg) / 2.0);
        double lenPx;
        if (sFwd > 1e-6) {
            
            lenPx = f / sFwd;
            if (!Double.isFinite(lenPx) || lenPx <= 0.0) {
                lenPx = fallbackLenPx;
            }
            lenPx = Math.min(lenPx, maxLenPx);
        } else {
            
            lenPx = fallbackLenPx;
        }
        return new double[]{scrX / dirLen * lenPx, scrY / dirLen * lenPx};
    }

    
    
    

    




    private static void drawBodyW(GuiGraphics g, int cx, int cy, double rollDeg) {
        double rotDeg = W_ROLL_SIGN * rollDeg;
        if (!Double.isFinite(rotDeg)) {
            rotDeg = 0.0;
        }

        int n = W_POINTS.length;
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            double[] p = rotatePoint(W_POINTS[i][0], W_POINTS[i][1], rotDeg);
            xs[i] = cx + (int) Math.round(p[0]);
            ys[i] = cy + (int) Math.round(p[1]);
        }
        for (int i = 0; i < n - 1; i++) {
            drawLine(g, xs[i], ys[i], xs[i + 1], ys[i + 1], COLOR, LINE_THICK);
        }
    }

    







    private static void drawVelocityArrow(GuiGraphics g, Minecraft mc, int cx, int cy, Data d) {
        double[] dir = pickArrowDir(d);
        String src = pickArrowDirSource(d);

        Camera cam = mc.gameRenderer.getMainCamera();
        double yaw = cam == null ? 0.0 : cam.getYRot();
        double pitch = cam == null ? 0.0 : cam.getXRot();
        int fov = readFovDeg(mc);

        double tipX;
        double tipY;
        double[] off = worldDirToScreenPx(dir[0], dir[1], dir[2], yaw, pitch, fov,
                g.guiHeight(), ARROW_MAX_PX, ARROW_FALLBACK_PX);
        if (off == null) {
            
            tipX = cx;
            tipY = cy - ARROW_FALLBACK_PX;
            arrowLogSource = src + "/退化→竖直";
        } else {
            tipX = cx + off[0];
            tipY = cy + off[1];   
            arrowLogSource = src;
        }

        
        arrowDrawnAngleDeg = Math.toDegrees(Math.atan2(tipY - cy, tipX - cx));

        
        drawLine(g, cx, cy, (int) Math.round(tipX), (int) Math.round(tipY), COLOR, LINE_THICK);

        
        double vx = tipX - cx;
        double vy = tipY - cy;
        double vlen = Math.hypot(vx, vy);
        if (vlen < 1e-6) {
            return;
        }
        vx /= vlen;
        vy /= vlen;
        double bx = tipX - vx * ARROW_HEAD_LEN;
        double by = tipY - vy * ARROW_HEAD_LEN;
        double px = -vy;
        double py = vx;
        int tipXi = (int) Math.round(tipX);
        int tipYi = (int) Math.round(tipY);
        int lx = (int) Math.round(bx + px * ARROW_HEAD_HALF);
        int ly = (int) Math.round(by + py * ARROW_HEAD_HALF);
        int rx = (int) Math.round(bx - px * ARROW_HEAD_HALF);
        int ry = (int) Math.round(by - py * ARROW_HEAD_HALF);
        fillTriangle(g, tipXi, tipYi, lx, ly, rx, ry, COLOR);
    }

    
    private static String arrowLogSource = "?";

    
    private static double arrowDrawnAngleDeg = Double.NaN;

    






    private static double[] pickArrowDir(Data d) {
        if (!arrowHoverFallback(d)) {
            return new double[]{d.vx, d.vy, d.vz};
        }
        return new double[]{0.0, 1.0, 0.0};
    }

    
    private static String pickArrowDirSource(Data d) {
        if (!arrowHoverFallback(d)) {
            return "速度";
        }
        return "兜底(世界向上)";
    }

    



    private static boolean arrowHoverFallback(Data d) {
        if (!d.velOk) {
            arrowHoverHeld = true;
        } else if (arrowHoverHeld) {
            if (d.speed > HOVER_RELEASE_SPEED_EPS) {
                arrowHoverHeld = false;
            }
        } else if (d.speed < HOVER_SPEED_EPS) {
            arrowHoverHeld = true;
        }
        return arrowHoverHeld;
    }

    
    
    

    


    private static final class Data {
        boolean poseOk = false;

        double rollDeg = 0.0;

        
        boolean velOk = false;
        double vx = 0.0, vy = 0.0, vz = 0.0;
        double speed = 0.0;
    }

    





    private static Data readData(Minecraft mc) {
        Data d = new Data();
        try {
            var sl = dev.ryanhcode.sable.Sable.HELPER
                    .getContainingClient(mc.player.position());
            if (sl == null || sl.logicalPose() == null) {
                return d;
            }
            d.poseOk = true;

            
            var q = sl.logicalPose().orientation();
            if (q != null) {
                double qx = q.x(), qy = q.y(), qz = q.z(), qw = q.w();

                
                
                double sinr = 2.0 * (qw * qz + qx * qy);
                double cosr = 1.0 - 2.0 * (qy * qy + qz * qz);
                double roll = Math.toDegrees(Math.atan2(sinr, cosr));
                if (Double.isFinite(roll)) {
                    d.rollDeg = roll;
                }
            }

            
            var cur = sl.logicalPose().position();
            var prevPose = sl.lastPose();
            var prev = prevPose == null ? null : prevPose.position();
            if (cur != null && prev != null) {
                double vx = (cur.x() - prev.x()) / SECONDS_PER_TICK;
                double vy = (cur.y() - prev.y()) / SECONDS_PER_TICK;
                double vz = (cur.z() - prev.z()) / SECONDS_PER_TICK;
                if (Double.isFinite(vx) && Double.isFinite(vy) && Double.isFinite(vz)) {
                    d.vx = vx;
                    d.vy = vy;
                    d.vz = vz;
                    d.speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
                    d.velOk = Double.isFinite(d.speed);
                    if (!d.velOk) {
                        d.vx = d.vy = d.vz = 0.0;
                        d.speed = 0.0;
                    }
                }
            }
        } catch (Throwable ignored) {
            
        }
        return d;
    }

    
    private static int readFovDeg(Minecraft mc) {
        try {
            Integer v = mc.options.fov().get();
            if (v != null && v > 1 && v < 179) {
                return v;
            }
        } catch (Throwable ignored) {
            
        }
        return 70;
    }

    
    
    

    





    private static void initOnce(Minecraft mc) {
        if (initLogged) {
            return;
        }
        initLogged = true;
        HelicopterFireControl.LOGGER.info("[HUD] 中央符号层={} 版本={}",
                ENABLE_CENTER_HUD ? "开" : "关", VERSION);
        selfTest();
    }

    










    public static boolean selfTest() {
        StringBuilder err = new StringBuilder();

        
        
        double[] b = cameraBasis(0, 0);
        check(err, "right.x", b[0], -1.0, 1e-9);
        check(err, "right.y", b[1], 0.0, 1e-9);
        check(err, "right.z", b[2], 0.0, 1e-9);
        check(err, "up.y", b[4], 1.0, 1e-9);
        check(err, "fwd.z", b[8], 1.0, 1e-9);

        
        
        check(err, "朝南看+东=屏幕左", screenDirForVelocity(1, 0, 0, 0, 0), 180.0, 1e-6);

        
        check(err, "朝南看+西=屏幕右", screenDirForVelocity(-1, 0, 0, 0, 0), 0.0, 1e-6);

        
        check(err, "上升=屏幕上", screenDirForVelocity(0, 1, 0, 0, 0), -90.0, 1e-6);

        
        check(err, "下降=屏幕下", screenDirForVelocity(0, -1, 0, 0, 0), 90.0, 1e-6);

        
        check(err, "沿视线轴=竖直", screenDirForVelocity(0, 0, 1, 0, 0), -90.0, 1e-6);

        
        double[] p = rotatePoint(1, 0, 90);
        check(err, "顺时针90.x", p[0], 0.0, 1e-9);
        check(err, "顺时针90.y", p[1], 1.0, 1e-9);

        
        
        
        double s45 = Math.sqrt(0.5);
        double[] proj = projectWorldDirToScreen(0, s45, s45, 0, 0, 70, 720);
        if (proj == null) {
            err.append("透视投影前上方 45° 返回 null；");
        } else {
            check(err, "投影.sx", proj[0], 0.0, 1e-6);
            double expectSy = (720.0 / 2.0) / Math.tan(Math.toRadians(70.0) / 2.0);
            check(err, "投影.sy", proj[1], expectSy, 1e-6);
        }

        
        if (projectWorldDirToScreen(0, 0, -1, 0, 0, 70, 720) != null) {
            err.append("朝相机后方应返回 null；");
        }

        
        if (projectWorldDirToScreen(0, 1, 0, 0, 0, 70, 720) != null) {
            err.append("垂直于视线轴应返回 null；");
        }

        
        
        
        
        
        double[] arrUp = worldDirToScreenPx(0, 1, 0, 180, 0, 70, 720, 90, 24);
        double[] arrDown = worldDirToScreenPx(0, -1, 0, 180, 0, 70, 720, 90, 24);
        double[] arrRight = worldDirToScreenPx(1, 0, 0, 180, 0, 70, 720, 90, 24);
        if (arrUp == null || arrDown == null || arrRight == null) {
            err.append("worldDirToScreenPx 三个正交方向返回 null；");
        } else {
            check(err, "箭头:世界向上.dx", arrUp[0], 0.0, 1e-6);
            check(err, "箭头:世界向上.dy", arrUp[1], -24.0, 1e-6);
            check(err, "箭头:世界向下.dx", arrDown[0], 0.0, 1e-6);
            check(err, "箭头:世界向下.dy", arrDown[1], 24.0, 1e-6);
            check(err, "箭头:世界+X.dx", arrRight[0], 24.0, 1e-6);
            check(err, "箭头:世界+X.dy", arrRight[1], 0.0, 1e-6);
        }

        
        
        
        double[] arrEastFacingSouth = worldDirToScreenPx(1, 0, 0, 0, 0, 70, 720, 90, 24);
        if (arrEastFacingSouth == null) {
            err.append("朝南看世界 +X 返回 null；");
        } else {
            check(err, "朝南看世界+X.dx", arrEastFacingSouth[0], -24.0, 1e-6);
            check(err, "朝南看世界+X.dy", arrEastFacingSouth[1], 0.0, 1e-6);
        }

        
        
        
        double[] arrUpPitchDown = worldDirToScreenPx(0, 1, 0, 180, 30, 70, 720, 90, 24);
        if (arrUpPitchDown == null) {
            err.append("低头30°看世界向上返回 null；");
        } else if (!(arrUpPitchDown[1] < 0.0)) {
            err.append("低头30°看世界向上被翻成屏幕下 dy=").append(arrUpPitchDown[1]).append("；");
        }

        
        if (worldDirToScreenPx(0, 0, 1, 0, 0, 70, 720, 90, 24) != null) {
            err.append("沿视线轴方向应返回 null；");
        }

        if (err.length() > 0) {
            HelicopterFireControl.LOGGER.error("[HUD] 中央符号层 数学自检失败：{}", err);
            return false;
        }
        HelicopterFireControl.LOGGER.info("[HUD] 中央符号层 数学自检通过（符号/旋转/投影）");
        return true;
    }

    
    private static void check(StringBuilder err, String name, double actual, double expect, double eps) {
        if (!Double.isFinite(actual) || Math.abs(actual - expect) > Math.max(eps, Math.abs(expect) * 1e-9)) {
            err.append(name).append(" 期望=").append(expect).append(" 实际=").append(actual).append("；");
        }
    }

    





    private static void logStatus(Data d, Minecraft mc) {
        long now = System.nanoTime();
        if (lastLogNanos != 0L && now - lastLogNanos < LOG_INTERVAL_NANOS) {
            return;
        }
        lastLogNanos = now;

        Camera cam = mc.gameRenderer.getMainCamera();
        double yaw = cam == null ? 0.0 : cam.getYRot();
        double pitch = cam == null ? 0.0 : cam.getXRot();
        double dirDeg = d.velOk && d.speed >= HOVER_SPEED_EPS
                ? screenDirForVelocity(d.vx, d.vy, d.vz, yaw, pitch)
                : Double.NaN;
        String angleStr = Double.isFinite(arrowDrawnAngleDeg)
                ? String.format("%+.1f", arrowDrawnAngleDeg) + "°"
                : "未画";
        String dirStr = Double.isFinite(dirDeg)
                ? arrowLogSource + "(正交角=" + String.format("%+.1f", dirDeg) + "°)"
                : arrowLogSource;

        HelicopterFireControl.LOGGER.info(
                "[HUD] 中心符号 滚转={}° 速度=({}, {}, {}) 箭头角={} 方向={} 相机=(yaw={}°, pitch={}°)",
                String.format("%+.1f", d.rollDeg),
                String.format("%.2f", d.vx), String.format("%.2f", d.vy), String.format("%.2f", d.vz),
                angleStr, dirStr,
                String.format("%.1f", yaw), String.format("%.1f", pitch));
    }

    
    
    
    
    
    
    

    
    private static void drawLine(GuiGraphics g, int x0, int y0, int x1, int y1, int color, int thick) {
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
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            int px = (int) Math.round(x0 + (x1 - x0) * t);
            int py = (int) Math.round(y0 + (y1 - y0) * t);
            g.fill(px, py, px + 1, py + 1, color);
        }
    }

    
    private static void fillTriangle(GuiGraphics g, int x0, int y0, int x1, int y1, int x2, int y2, int color) {
        int minX = Math.min(x0, Math.min(x1, x2));
        int maxX = Math.max(x0, Math.max(x1, x2));
        int minY = Math.min(y0, Math.min(y1, y2));
        int maxY = Math.max(y0, Math.max(y1, y2));

        double area = (x1 - x0) * (double) (y2 - y0) - (x2 - x0) * (double) (y1 - y0);
        if (Math.abs(area) < 1e-9) {
            return;
        }
        for (int y = minY; y <= maxY; y++) {
            int runStart = -1;
            for (int x = minX; x <= maxX + 1; x++) {
                boolean inside = x <= maxX && insideTriangle(x, y, x0, y0, x1, y1, x2, y2, area);
                if (inside && runStart < 0) {
                    runStart = x;
                } else if (!inside && runStart >= 0) {
                    g.fill(runStart, y, x, y + 1, color);
                    runStart = -1;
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
}
