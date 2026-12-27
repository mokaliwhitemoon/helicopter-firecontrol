package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.compat.TaovWeaponCompat;
import com.helicopter.firecontrol.config.HandlingTuning;
import com.helicopter.firecontrol.control.HudTelemetryFilter;
import com.helicopter.firecontrol.control.WeaponHudStatus;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;






























public final class WtHudOverlay {

    
    
    

    




    public static final boolean ENABLE_WT_HUD = true;

    
    public static final String VERSION = "v6-机头符服务端nose-20261212";

    
    public static final int DESIGN_W = 2560;
    
    public static final int DESIGN_H = 1432;
    
    public static final double DESIGN_CX = 1280.0;
    
    public static final double DESIGN_CY = 716.0;

    
    
    

    
    private static final int C_GREEN = 0xFF00FF66;
    
    private static final int C_ERR = 0xFFFF5555;
    
    private static final int C_WARN = 0xFFFFB020;

    




    private static final int C_GREEN_DARK = 0xFF00A040;

    
    
    
    
    
    
    

    private static final int LEFT_LABEL_X = 430;
    private static final int LEFT_VALUE_X = 588;
    private static final int LEFT_EXTRA_X = 731;
    
    private static final int[] LEFT_ROW_Y = {612, 654, 698, 742, 786, 830};
    
    private static final int[] LEFT_ROW_H = {22, 24, 26, 23, 24, 23};

    
    private static final float FONT_BASE_H = 9.0f;

    
    
    
    
    
    
    

    private static final int SCALE_AXIS_X = 1757;
    private static final int SCALE_AXIS_THICK = 3;
    private static final int SCALE_TOP_Y = 608;
    private static final int SCALE_BOTTOM_Y = 824;
    private static final int SCALE_MAJOR_STEP = 54;
    private static final int SCALE_MAJOR_COUNT = 5;
    private static final int SCALE_LONG_LEN = 59;
    private static final int SCALE_SHORT_LEN = 19;
    
    private static final int SCALE_MINOR_PER_MAJOR = 3;

    





    private static final double SCALE_PX_PER_MS = 10.8;

    private static final int POINTER_TIP_X = 1764;
    private static final int POINTER_BASE_X = 1799;
    private static final int POINTER_HALF_H = 10;

    private static final int VS_TEXT_X = 1838;
    private static final int VS_TEXT_Y = 632;
    private static final int VS_TEXT_H = 28;

    private static final int ALT_TEXT_X = 1600;
    private static final int ALT_TEXT_Y = 704;
    private static final int ALT_TEXT_H = 24;

    
    
    
    
    
    
    
    

    private static final int BASE_LINE_Y = 716;
    private static final int BASE_LINE_THICK = 3;
    
    private static final int BASE_LINE_INNER = 73;
    
    private static final int BASE_LINE_OUTER = 107;

    





    private static final double[][] W_POINTS = {
            {-64.0, 0.0},    
            {-43.0, 0.0},    
            {-22.0, 28.25},  
            {-0.5, -2.0},    
            {21.0, 28.25},   
            {42.0, 0.0},     
            {63.0, 0.0},     
    };

    
    private static final int LINE_THICK = 3;

    
    private static final double ARROW_MAX_PX = 174.0;
    private static final double ARROW_FALLBACK_PX = 48.0;
    
    private static final double ARROW_HEAD_LEN = 14.0;
    private static final double ARROW_HEAD_HALF = 7.0;

    








    private static final double HOVER_SPEED_EPS = 0.5;
    private static final double HOVER_RELEASE_SPEED_EPS = 1.0;
    
    private static boolean arrowHoverHeld = true;

    

    
    private static final double DIFF_MIN_DT = 1.0 / 240.0;
    
    private static final double DIFF_MAX_DT = 0.10;

    
    private static boolean diffReady = false;
    private static double diffX, diffY, diffZ;
    
    private static long diffNanos = 0L;

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    public static final boolean ENABLE_HUD_TELEMETRY_FILTER = true;

    
    public static final double TAU_ATT = 0.08;
    






    
    public static final double HEADING_RATE_WINDOW_SEC = 1.6;
    
    public static final long GAP_HOLD_MS = 300L;
    
    public static final long GAP_FADE_MS = 800L;

    
    private static final double FILTER_MIN_DT = 1.0 / 240.0;
    private static final double FILTER_MAX_DT = 0.25;

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final boolean ENABLE_HUD_SMOOTH_ANIM = true;

    


















    public static final boolean HUD_KEEP_ASPECT = true;

    
    public static final double HUD_ANIM_TAU_SEC = 0.06;

    








    public static final double W_LATERAL_PX_PER_DEG_DEFAULT =
            HudTelemetryFilter.W_LATERAL_PX_PER_DEG_DEFAULT;

    





    
    private static final double ANIM_SNAP_DT = 0.25;
    
    private static final double ANIM_MIN_DT = 1.0 / 1000.0;

    

    
    private static double aBankDeg = Double.NaN;
    
    private static double aArrowX = Double.NaN;
    
    private static double aArrowY = Double.NaN;
    
    private static double aVerticalSpeed = Double.NaN;
    
    private static double aAltitude = Double.NaN;
    
    private static double aAirspeed = Double.NaN;

    
    private static long animLastNanos = 0L;
    
    private static double frameAnimDtSec = 0.0;
    
    private static double aNoseX = Double.NaN;
    private static double aNoseY = Double.NaN;
    private static double aNoseZ = Double.NaN;
    
    private static double frameAnimTauSec = HUD_ANIM_TAU_SEC;
    
    private static double frameCLateralPxPerDeg = W_LATERAL_PX_PER_DEG_DEFAULT;

    
    private static final double SIGN_DEADBAND_DEG = 2.0;

    
    private static double fPitch = Double.NaN;
    private static double fRoll = Double.NaN;
    private static double fHeading = Double.NaN;
    private static double fAltitude = Double.NaN;
    private static double fAirspeed = Double.NaN;
    private static double fVerticalSpeed = Double.NaN;
    
    private static long filterLastSampleNanos = 0L;
    
    private static long lastGoodTelemetryNanos = 0L;
    
    private static double lastHeadingRateDegPerSec = Double.NaN;

    
    private static double frameQuality = 1.0;

    
    public static int signPitchAgreement = 0;
    
    public static int signBankAgreement = 0;
    private static boolean signChecked = false;
    private static boolean signWarnLogged = false;
    
    private static long signFirstAttemptNanos = 0L;
    
    private static final long SIGN_CHECK_GIVE_UP_NANOS = 10_000_000_000L;

    
    private static final int WIN_CAP = 512;
    private static final long[] WIN_T = new long[WIN_CAP];
    private static final double[] WIN_Y = new double[WIN_CAP];
    private static final double[] WIN_HEADING = new double[WIN_CAP];
    private static int winNext = 0;
    private static int winCount = 0;
    
    private static final double[] SLOPE_T = new double[WIN_CAP];
    private static final double[] SLOPE_V = new double[WIN_CAP];

    
    private static final long DATA_LOG_INTERVAL_NANOS = 1_000_000_000L;
    private static long lastDataLogNanos = 0L;

    
    private static double lastArrowAngleDeg = Double.NaN;
    
    private static String lastArrowSource = "?";
    
    private static double lastArrowLenPx = Double.NaN;
    
    private static double lastArrowSpeed = Double.NaN;
    
    private static boolean arrowAngleGuardWarned = false;

    
    private static boolean initLogged = false;

    private WtHudOverlay() {
    }

    
    
    

    





    public static void draw(GuiGraphics g, Minecraft mc) {
        if (!ENABLE_WT_HUD || g == null || mc == null || mc.player == null || mc.level == null) {
            return;
        }
        
        if (!ClientPilotState.amDriving()) {
            return;
        }

        final double[] tf = frameTransform(mc);
        if (tf == null) {
            return;
        }
        final double sx = tf[0];
        final double sy = tf[1];
        final double offX = tf[2];
        final double offY = tf[3];
        if (!Double.isFinite(sx) || !Double.isFinite(sy) || sx <= 0.0 || sy <= 0.0
                || !Double.isFinite(offX) || !Double.isFinite(offY)) {
            return;
        }

        initOnce(mc, sy);

        
        
        
        frameAnimDtSec = animDtSec(System.nanoTime());
        frameAnimTauSec = currentAnimTau();
        frameCLateralPxPerDeg = currentWLateralPxPerDeg();

        g.pose().pushPose();
        try {
            
            
            g.pose().translate((float) offX, (float) offY, 0.0f);
            g.pose().scale((float) sx, (float) sy, 1.0f);

            
            final double cx = (g.guiWidth() / 2.0 - offX) / sx;
            final double cy = (g.guiHeight() / 2.0 - offY) / sy;

            final Data d = readData(mc);
            frameQuality = d.quality;   
            drawLeftBlock(g, mc, d);
            drawRightScale(g, mc, d);
            drawCenterSymbols(g, mc, d, cx, cy);
            
            drawWeaponStatusBlock(g, mc);          
            drawRocketNoseMarker(g, mc, d, cx, cy); 
            drawMgSight(g, mc, cx, cy);            
            
            drawDirectorStatusBlock(g, mc, cx, cy);
            
            logData(d);
        } catch (Throwable t) {
            
            logOnce(t);
        } finally {
            g.pose().popPose();
        }
    }

    











    public static double[] frameTransform(Minecraft mc) {
        if (mc == null || mc.getWindow() == null) {
            return null;
        }
        return aspectTransform(mc.getWindow().getWidth(), mc.getWindow().getHeight(),
                guiScale(mc), HUD_KEEP_ASPECT);
    }

    












    public static double[] aspectTransform(double physicalWidth, double physicalHeight,
                                           double guiScaleValue, boolean keepAspect) {
        if (!Double.isFinite(physicalWidth) || !Double.isFinite(physicalHeight)
                || !Double.isFinite(guiScaleValue)
                || physicalWidth <= 0.0 || physicalHeight <= 0.0 || guiScaleValue <= 0.0) {
            return null;
        }
        double sx = (physicalWidth / DESIGN_W) / guiScaleValue;
        double sy = (physicalHeight / DESIGN_H) / guiScaleValue;
        if (!keepAspect) {
            return new double[]{sx, sy, 0.0, 0.0};
        }
        double s = Math.min(sx, sy);
        if (!Double.isFinite(s) || s <= 0.0) {
            return null;
        }
        
        double guiW = physicalWidth / guiScaleValue;
        double guiH = physicalHeight / guiScaleValue;
        double offX = (guiW - DESIGN_W * s) * 0.5;
        double offY = (guiH - DESIGN_H * s) * 0.5;
        return new double[]{s, s, offX, offY};
    }

    











    public static double frameScale(Minecraft mc) {
        if (mc == null || mc.getWindow() == null) {
            return Double.NaN;
        }
        double physicalHeight = mc.getWindow().getHeight();
        double guiScale = guiScale(mc);
        return designScale(physicalHeight, guiScale);
    }

    











    public static double[] frameScaleXY(Minecraft mc) {
        if (mc == null || mc.getWindow() == null) {
            return null;
        }
        double px = mc.getWindow().getWidth();
        double py = mc.getWindow().getHeight();
        double gs = guiScale(mc);
        if (!Double.isFinite(px) || !Double.isFinite(py) || px <= 0 || py <= 0 || gs <= 0) {
            return null;
        }
        return new double[]{(px / DESIGN_W) / gs, (py / DESIGN_H) / gs};
    }

    






    public static double designScale(double physicalHeight, double guiScale) {
        if (!Double.isFinite(physicalHeight) || physicalHeight <= 0.0
                || !Double.isFinite(guiScale) || guiScale <= 0.0) {
            return Double.NaN;
        }
        return (physicalHeight / DESIGN_H) / guiScale;
    }

    
    private static double guiScale(Minecraft mc) {
        try {
            
            
            
            
            
            
            double actual = mc.getWindow().getGuiScale();
            if (actual > 0.0) {
                return actual;
            }
            Integer opt = mc.options.guiScale().get();
            if (opt != null && opt > 0) {
                return opt;
            }
            return 1.0;
        } catch (Throwable t) {
            return 1.0;
        }
    }

    
    
    

    





    private static void drawLeftBlock(GuiGraphics g, Minecraft mc, Data d) {
        
        
        
        
        
        int powerColor = C_GREEN;
        if (d.power <= 0) {
            powerColor = C_ERR;
        } else if (d.power < 26) {
            powerColor = C_WARN;
        }
        if (!d.statusOk) {
            powerColor = C_GREEN;   
        }
        drawRow(g, mc, 0, "动力", d.statusOk ? Integer.toString(d.power) : "--", "", powerColor);

        
        drawRow(g, mc, 1, "总距",
                (d.statusOk ? Integer.toString(d.collective) : "--") + " %", "", C_GREEN);

        
        
        
        
        if (Double.isFinite(d.airspeed)) {
            aAirspeed = animValue(aAirspeed, d.airspeed);
        } else {
            aAirspeed = Double.NaN;
        }
        String speedText = Double.isFinite(aAirspeed)
                ? Long.toString(Math.round(aAirspeed * 3.6))
                : "--";
        drawRow(g, mc, 2, "速度", speedText + " km/h", "", C_GREEN);

        
        
        
        if (!weaponsBound()) {
            String hdg = "--";
            if (Double.isFinite(d.heading)) {
                double h = ((d.heading % 360.0) + 360.0) % 360.0;
                hdg = String.format(java.util.Locale.ROOT, "%03.0f°", h);
            }
            String pit = Double.isFinite(d.pitchDeg) ? String.format(java.util.Locale.ROOT, "%+.1f°", d.pitchDeg) : "--";
            String rol = Double.isFinite(d.rollDeg) ? String.format(java.util.Locale.ROOT, "%+.1f°", d.rollDeg) : "--";
            drawRow(g, mc, 3, "航向", hdg, "", C_GREEN);
            drawRow(g, mc, 4, "俯仰", pit, "", C_GREEN);
            drawRow(g, mc, 5, "滚转", rol, "", C_GREEN);
            return;
        }
        String targetName = "--";
        drawRow(g, mc, 3, "空对地 /", targetName, "--", C_GREEN);
        drawRow(g, mc, 4, "机炮", "--", "--", C_GREEN);
        drawRow(g, mc, 5, "射速", "--", "", C_GREEN);
    }

    








    private static boolean weaponsBound() {
        return false;
    }

    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final boolean ENABLE_NOSE_AIM_MARKER = true;

    
    public static final boolean ENABLE_MG_SIGHT = true;

    
    public static final boolean ENABLE_MG_LOG = true;

    
    private static final int NOSE_MARK_HALF_W = 10;
    private static final int NOSE_MARK_HALF_H = 6;

    
    private static final int MG_SIGHT_RADIUS = 10;

    
    private static final double MG_MAX_DISTANCE = 2000.0;

    
    private static final int MG_BOX_INSET = 4;

    
    private static final int MG_BLOCK_BOX_HALF = 12;

    
    private static final int MG_LABEL_H = 20;

    
    
    
    
    
    
    
    
    

    
    public static final boolean ENABLE_DIRECTOR_HUD = true;

    
    private static final int DIRECTOR_ROW_Y =
            WeaponHudStatus.OVERFLOW_ROW_Y + WeaponHudStatus.ROW_PITCH;
    
    private static final int DIRECTOR_ROW_H = WeaponHudStatus.ROW_H;

    
    private static final int DIRECTOR_DIAMOND_HALF = 7;

    





    private static final double NOSE_MARKER_PROJECT_DIST = 200.0;

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final boolean ENABLE_LOCK_CONE_FRAME = true;

    
    private static final int LOCK_CONE_DASH_PX = 6;
    private static final int LOCK_CONE_GAP_PX = 4;

    
    private static final double LOCK_CONE_MIN_RADIUS_PX = 6.0;
    private static final double LOCK_CONE_MAX_RADIUS_PX = 1400.0;

    
    private static final double LOCK_CONE_TICK_HALF_PX = 4.0;

    
    private static final double LOCK_CONE_DIM = 0.75;

    
    private static final int LOCK_CONE_LABEL_H = 20;

    
    private static final double LOCK_CONE_LABEL_GAP = 8.0;

    
    private static final double LOCK_CONE_FALLBACK_DEG = 12.0;
    private static final double LOCK_CONE_FALLBACK_RANGE_M = 1200.0;

    
    private static final int LOCK_CONE_SOLID_SEGMENTS = 96;

    
    private static final int DIRECTOR_TARGET_BOX_SIZE = 30;

    
    private static final int DIRECTOR_RETICLE_RADIUS = 18;
    private static final int DIRECTOR_RETICLE_TICK = 5;

    







    public static double focalPx(double screenHeightPx, double fovDeg) {
        if (!Double.isFinite(screenHeightPx) || screenHeightPx <= 0.0
                || !Double.isFinite(fovDeg) || fovDeg <= 1.0 || fovDeg >= 179.0) {
            return Double.NaN;
        }
        return (screenHeightPx / 2.0) / Math.tan(Math.toRadians(fovDeg) / 2.0);
    }

    






    public static double lockConeRadiusPx(double screenHeightPx, double fovDeg, double coneDeg) {
        if (!Double.isFinite(coneDeg) || coneDeg <= 0.0 || coneDeg >= 89.0) {
            return Double.NaN;
        }
        final double f = focalPx(screenHeightPx, fovDeg);
        if (!Double.isFinite(f)) {
            return Double.NaN;
        }
        return f * Math.tan(Math.toRadians(coneDeg));
    }

    









    public static double[][] dashedCircleSegments(double cx, double cy, double radiusPx,
                                                  double dashPx, double gapPx) {
        if (!Double.isFinite(cx) || !Double.isFinite(cy) || !Double.isFinite(radiusPx)
                || radiusPx <= 0.0
                || !Double.isFinite(dashPx) || dashPx <= 0.0
                || !Double.isFinite(gapPx) || gapPx <= 0.0) {
            return new double[0][4];
        }
        final double circumference = 2.0 * Math.PI * radiusPx;
        final int n = (int) Math.max(3L, Math.round(circumference / (dashPx + gapPx)));
        final double step = 2.0 * Math.PI / n;
        final double drawFrac = dashPx / (dashPx + gapPx);
        double[][] out = new double[n][4];
        for (int i = 0; i < n; i++) {
            final double a0 = -Math.PI / 2.0 + i * step;
            final double a1 = a0 + step * drawFrac;
            out[i][0] = cx + Math.cos(a0) * radiusPx;
            out[i][1] = cy + Math.sin(a0) * radiusPx;
            out[i][2] = cx + Math.cos(a1) * radiusPx;
            out[i][3] = cy + Math.sin(a1) * radiusPx;
        }
        return out;
    }

    




    public static double[][] circleSegments(double cx, double cy, double radiusPx, int segments) {
        if (!Double.isFinite(cx) || !Double.isFinite(cy) || !Double.isFinite(radiusPx)
                || radiusPx <= 0.0 || segments < 3) {
            return new double[0][4];
        }
        final int n = Math.min(720, segments);
        final double step = 2.0 * Math.PI / n;
        double[][] out = new double[n][4];
        for (int i = 0; i < n; i++) {
            final double a0 = -Math.PI / 2.0 + i * step;
            final double a1 = a0 + step;
            out[i][0] = cx + Math.cos(a0) * radiusPx;
            out[i][1] = cy + Math.sin(a0) * radiusPx;
            out[i][2] = cx + Math.cos(a1) * radiusPx;
            out[i][3] = cy + Math.sin(a1) * radiusPx;
        }
        return out;
    }

    




    public static double[][] circleTickMarks(double cx, double cy, double radiusPx,
                                             double halfLenPx) {
        if (!Double.isFinite(cx) || !Double.isFinite(cy) || !Double.isFinite(radiusPx)
                || radiusPx <= 0.0 || !Double.isFinite(halfLenPx) || halfLenPx <= 0.0) {
            return new double[0][4];
        }
        return new double[][]{
                {cx, cy - radiusPx - halfLenPx, cx, cy - radiusPx + halfLenPx},   
                {cx, cy + radiusPx - halfLenPx, cx, cy + radiusPx + halfLenPx},   
                {cx - radiusPx - halfLenPx, cy, cx - radiusPx + halfLenPx, cy},   
                {cx + radiusPx - halfLenPx, cy, cx + radiusPx + halfLenPx, cy},   
        };
    }

    





    public static double[][] rotatedSquareCorners(double cx, double cy, double halfSizePx,
                                                  double rotDeg) {
        if (!Double.isFinite(cx) || !Double.isFinite(cy) || !Double.isFinite(halfSizePx)
                || halfSizePx <= 0.0 || !Double.isFinite(rotDeg)) {
            return new double[0][2];
        }
        final double rad = Math.toRadians(rotDeg);
        final double cos = Math.cos(rad);
        final double sin = Math.sin(rad);
        final int[][] base = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
        double[][] out = new double[4][2];
        for (int i = 0; i < 4; i++) {
            final double lx = base[i][0] * halfSizePx;
            final double ly = base[i][1] * halfSizePx;
            out[i][0] = cx + lx * cos - ly * sin;
            out[i][1] = cy + lx * sin + ly * cos;
        }
        return out;
    }

    







    private static void drawWeaponStatusBlock(GuiGraphics g, Minecraft mc) {
        final int count = ClientFlightStatus.getWeaponCount();
        if (count <= 0) {
            return;   
        }
        final int rows = ClientFlightStatus.getWeaponRowCount();
        for (int i = 0; i < rows; i++) {
            drawWeaponRow(g, mc, i);
        }
        if (count > rows) {
            int color = dimColor(C_GREEN, frameQuality);
            String text = "其余 " + (count - rows) + " 件 "
                    + ClientFlightStatus.getWeaponStatusText();
            drawDesignText(g, mc, text.trim(), WeaponHudStatus.SYMBOL_X,
                    WeaponHudStatus.OVERFLOW_ROW_Y, WeaponHudStatus.ROW_H, color);
        }
    }

    
    private static void drawWeaponRow(GuiGraphics g, Minecraft mc, int index) {
        final int state = ClientFlightStatus.getWeaponState(index);
        final int cdMs = ClientFlightStatus.getWeaponCooldownMs(index);
        final int y = WeaponHudStatus.rowY(index);
        
        final double quality = cdMs > 0 ? frameQuality * 0.45 : frameQuality;
        final int symbolColor = dimColor(C_GREEN, quality);
        final int textColor = dimColor(weaponStateColor(state), quality);
        drawWeaponSymbol(g, WeaponHudStatus.SYMBOL_X, y, WeaponHudStatus.ROW_H, symbolColor);
        drawDesignText(g, mc, ClientFlightStatus.getWeaponName(index),
                WeaponHudStatus.NAME_X, y, WeaponHudStatus.ROW_H, textColor);
        drawDesignTextRight(g, mc, WeaponHudStatus.stateLabel(state),
                WeaponHudStatus.STATUS_RIGHT_X, y, WeaponHudStatus.ROW_H, textColor);
        String cdText = WeaponHudStatus.cooldownText(cdMs);
        if (!cdText.isEmpty()) {
            drawDesignText(g, mc, cdText, WeaponHudStatus.COOLDOWN_X, y,
                    WeaponHudStatus.ROW_H, textColor);
        }
    }

    
    
    
    
    
    
    
    
    
    
    
    

    
    private static boolean directorRowLogged = false;

    
    private static boolean lockConeBindLogged = false;

    
    private static boolean lockConeWarned = false;

    





    private static void drawDirectorStatusBlock(GuiGraphics g, Minecraft mc,
                                                double cx, double cy) {
        if (!ENABLE_DIRECTOR_HUD) {
            return;
        }
        final int count = ClientFlightStatus.getDirectorCount();
        if (count <= 0) {
            return;   
        }
        if (!directorRowLogged) {
            directorRowLogged = true;
            HelicopterFireControl.LOGGER.info(
                    "[导演机] HUD 行=开 y={} 字高={}（武器块下方一行，既有行未动）",
                    DIRECTOR_ROW_Y, DIRECTOR_ROW_H);
        }
        if (!lockConeBindLogged) {
            lockConeBindLogged = true;
            logDirectorLockConeConstants();
        }

        final boolean known = ClientFlightStatus.isDirectorKnown();
        final boolean locked = ClientFlightStatus.isDirectorLocked();
        
        final int color = dimColor(locked ? C_GREEN : C_GREEN_DARK, frameQuality);
        final String text = com.helicopter.firecontrol.control.WeaponLink.directorLockLine(
                known, locked,
                ClientFlightStatus.getDirectorQuality(),
                ClientFlightStatus.getDirectorDistanceM());
        drawDesignText(g, mc, text, WeaponHudStatus.SYMBOL_X, DIRECTOR_ROW_Y,
                DIRECTOR_ROW_H, color);

        
        drawDirectorLockConeRing(g, mc, cx, cy, locked);   
        drawDirectorTargetBox(g, mc, cx, cy, locked);      
        drawDirectorReticle(g, cx, cy, locked);            
        logDirectorHud(known, locked);
    }

    
    private static long lastDirectorHudLogMs = 0L;

    
    private static final long DIRECTOR_HUD_LOG_INTERVAL_MS = 1000L;

    





    private static void logDirectorHud(boolean known, boolean locked) {
        try {
            long now = System.currentTimeMillis();
            if (lastDirectorHudLogMs != 0L
                    && now - lastDirectorHudLogMs < DIRECTOR_HUD_LOG_INTERVAL_MS) {
                return;
            }
            lastDirectorHudLogMs = now;
            final boolean valid = ClientFlightStatus.isDirectorTargetValid();
            HelicopterFireControl.LOGGER.info(
                    "[导演机] HUD 识别={} valid={} locked={} known={} 目标=({}, {}, {}) 距离={}m",
                    ClientFlightStatus.hasDirectorDetected() ? "是" : "否",
                    valid ? "是" : "否",
                    locked ? "是" : "否",
                    known ? "是" : "否",
                    fmt(ClientFlightStatus.getDirectorTargetX(), "%.1f"),
                    fmt(ClientFlightStatus.getDirectorTargetY(), "%.1f"),
                    fmt(ClientFlightStatus.getDirectorTargetZ(), "%.1f"),
                    fmt(ClientFlightStatus.getDirectorDistanceM(), "%.0f"));
        } catch (Throwable ignored) {
            
        }
    }

    






    private static void logDirectorLockConeConstants() {
        final double fallbackDeg = currentLockConeFallbackDeg();
        final double fallbackRangeM = currentLockConeFallbackRangeM();
        final double acquire = TaovWeaponCompat.readDirectorConstant(
                "ACQUIRE_CONE_ANGLE", fallbackDeg);
        final double keep = TaovWeaponCompat.readDirectorConstant(
                "KEEP_CONE_ANGLE", fallbackDeg);
        final double range = TaovWeaponCompat.readDirectorConstant(
                "CLIP_RANGE", fallbackRangeM);
        final boolean reflected = TaovWeaponCompat.directorConstantFromReflection(
                "ACQUIRE_CONE_ANGLE");
        HelicopterFireControl.LOGGER.info(
                "[导演机] 捕获半角={}° 保持半角={}° 最大距离={}m 来源={}",
                fmtDeg(acquire), fmtDeg(keep), fmtMeters(range),
                reflected ? "反射" : "回退");
    }

    






    private static void drawDirectorLockConeRing(GuiGraphics g, Minecraft mc,
                                                 double cx, double cy, boolean locked) {
        if (!ENABLE_LOCK_CONE_FRAME || !currentShowLockConeFrame()) {
            return;
        }
        final double[] center = noseProjectedDesignPoint(mc, cx, cy);
        if (center == null) {
            logLockConeOnce("机头方向投影拿不到（不在 Sable 子空间 / 机头在相机后方 / 投影退化）");
            return;
        }
        final double coneDeg = TaovWeaponCompat.readDirectorConstant(
                "ACQUIRE_CONE_ANGLE", currentLockConeFallbackDeg());
        final double rangeM = TaovWeaponCompat.readDirectorConstant(
                "CLIP_RANGE", currentLockConeFallbackRangeM());
        final int fovDeg = readFovDeg(mc);
        final double radius = lockConeRadiusPx(DESIGN_H, fovDeg, coneDeg);
        if (!Double.isFinite(radius)
                || radius < LOCK_CONE_MIN_RADIUS_PX || radius > LOCK_CONE_MAX_RADIUS_PX) {
            logLockConeOnce("半径非法（FOV=" + fovDeg + "° 半角=" + coneDeg
                    + "° 半径=" + radius + "），不画");
            return;
        }
        
        final int ringColor = dimColor(C_GREEN, locked ? frameQuality : frameQuality * LOCK_CONE_DIM);
        final double numX = center[0];
        final double numY = center[1];
        if (locked) {
            for (double[] seg : circleSegments(numX, numY, radius, LOCK_CONE_SOLID_SEGMENTS)) {
                drawLine(g, round(seg[0]), round(seg[1]),
                        round(seg[2]), round(seg[3]), ringColor, LINE_THICK);
            }
        } else {
            for (double[] seg : dashedCircleSegments(
                    numX, numY, radius, LOCK_CONE_DASH_PX, LOCK_CONE_GAP_PX)) {
                drawLine(g, round(seg[0]), round(seg[1]),
                        round(seg[2]), round(seg[3]), ringColor, LINE_THICK);
            }
        }
        for (double[] tick : circleTickMarks(numX, numY, radius, LOCK_CONE_TICK_HALF_PX)) {
            drawLine(g, round(tick[0]), round(tick[1]),
                    round(tick[2]), round(tick[3]), ringColor, LINE_THICK);
        }
        drawLockConeLabel(g, mc, numX, numY, radius, coneDeg, rangeM, locked);
    }

    
    private static void drawLockConeLabel(GuiGraphics g, Minecraft mc,
                                          double centerX, double centerY, double radiusPx,
                                          double coneDeg, double rangeM, boolean locked) {
        final String text = "锁定范围 ±" + fmtDeg(coneDeg) + "°  " + fmtMeters(rangeM) + " m";
        final double k = LOCK_CONE_LABEL_H / (double) FONT_BASE_H;
        final double w = mc.font.width(text) * k;
        double x = centerX - w / 2.0;
        double y = centerY + radiusPx + LOCK_CONE_LABEL_GAP;
        if (y + LOCK_CONE_LABEL_H > DESIGN_H) {
            y = centerY - radiusPx - LOCK_CONE_LABEL_GAP - LOCK_CONE_LABEL_H;   
        }
        x = Math.max(4.0, Math.min(DESIGN_W - 4.0 - w, x));
        y = Math.max(4.0, Math.min(DESIGN_H - 4.0 - LOCK_CONE_LABEL_H, y));
        drawDesignText(g, mc, text, x, y, LOCK_CONE_LABEL_H,
                dimColor(locked ? C_GREEN : C_GREEN_DARK, frameQuality));
    }

    












    private static void drawDirectorTargetBox(GuiGraphics g, Minecraft mc,
                                              double cx, double cy, boolean locked) {
        final boolean targetValid = ClientFlightStatus.isDirectorTargetValid()
                && Double.isFinite(ClientFlightStatus.getDirectorTargetX())
                && Double.isFinite(ClientFlightStatus.getDirectorTargetY())
                && Double.isFinite(ClientFlightStatus.getDirectorTargetZ());
        final int state = com.helicopter.firecontrol.control.WeaponLink
                .directorBoxState(targetValid, locked);
        if (state == com.helicopter.firecontrol.control.WeaponLink.DIRECTOR_BOX_NONE) {
            return;   
        }
        final double tx = ClientFlightStatus.getDirectorTargetX();
        final double ty = ClientFlightStatus.getDirectorTargetY();
        final double tz = ClientFlightStatus.getDirectorTargetZ();
        final Camera cam = mc.gameRenderer == null ? null : mc.gameRenderer.getMainCamera();
        if (cam == null || mc.level == null) {
            return;
        }
        final double[] s = projectPointToDesign(mc, cam, cam.getPosition(), tx, ty, tz, cx, cy);
        if (s == null || s[0] < 0.0 || s[0] > DESIGN_W || s[1] < 0.0 || s[1] > DESIGN_H) {
            return;   
        }
        final boolean isLocked = state == com.helicopter.firecontrol.control.WeaponLink
                .DIRECTOR_BOX_LOCKED;
        final int color = dimColor(isLocked ? C_GREEN : C_ERR, frameQuality);
        final double half = DIRECTOR_TARGET_BOX_SIZE / 2.0;
        final double rotDeg = isLocked ? 0.0 : 45.0;
        final double[][] corners = rotatedSquareCorners(s[0], s[1], half, rotDeg);
        for (int i = 0; i < corners.length; i++) {
            final double[] a = corners[i];
            final double[] b = corners[(i + 1) % corners.length];
            drawLine(g, round(a[0]), round(a[1]), round(b[0]), round(b[1]), color, LINE_THICK);
        }
    }

    





    private static void drawDirectorReticle(GuiGraphics g, double cx, double cy, boolean locked) {
        final int color = dimColor(locked ? C_GREEN : C_ERR, frameQuality);
        final double r = DIRECTOR_RETICLE_RADIUS;
        for (double[] seg : circleSegments(cx, cy, r, 24)) {
            drawLine(g, round(seg[0]), round(seg[1]), round(seg[2]), round(seg[3]),
                    color, LINE_THICK);
        }
        
        drawLine(g, round(cx - r), round(cy), round(cx + r), round(cy), color, LINE_THICK);
        drawLine(g, round(cx), round(cy - r), round(cx), round(cy + r), color, LINE_THICK);
        
        for (int i = 0; i < 4; i++) {
            final double a = Math.toRadians(45.0 + i * 90.0);
            final double ux = Math.cos(a);
            final double uy = Math.sin(a);
            drawLine(g,
                    round(cx + ux * r), round(cy + uy * r),
                    round(cx + ux * (r + DIRECTOR_RETICLE_TICK)),
                    round(cy + uy * (r + DIRECTOR_RETICLE_TICK)),
                    color, LINE_THICK);
        }
    }


    
    
    

    










    private static double[] noseProjectedDesignPoint(Minecraft mc, double cx, double cy) {
        if (mc == null || mc.player == null || mc.level == null) {
            return null;
        }
        final Camera cam = mc.gameRenderer == null ? null : mc.gameRenderer.getMainCamera();
        if (cam == null) {
            return null;
        }
        final double[] nose = bodyForwardWorld(mc);
        if (nose == null) {
            return null;
        }
        final Vec3 camPos = cam.getPosition();
        final double d = NOSE_MARKER_PROJECT_DIST;
        final double px = camPos.x + nose[0] * d;
        final double py = camPos.y + nose[1] * d;
        final double pz = camPos.z + nose[2] * d;
        final double[] off = CenterHud.projectWorldDirToScreen(
                px - camPos.x, py - camPos.y, pz - camPos.z,
                cam.getYRot(), cam.getXRot(), readFovDeg(mc), DESIGN_H);
        if (off == null) {
            return null;
        }
        return new double[]{cx + off[0], cy + off[1]};
    }

    
    private static boolean currentShowLockConeFrame() {
        try {
            return HandlingTuning.get().showLockConeFrame;
        } catch (Throwable t) {
            return true;
        }
    }

    
    private static double currentLockConeFallbackDeg() {
        try {
            final double v = HandlingTuning.get().lockConeFallbackDeg;
            return Double.isFinite(v) && v > 0.0 ? v : LOCK_CONE_FALLBACK_DEG;
        } catch (Throwable t) {
            return LOCK_CONE_FALLBACK_DEG;
        }
    }

    
    private static double currentLockConeFallbackRangeM() {
        try {
            final double v = HandlingTuning.get().lockConeFallbackRangeM;
            return Double.isFinite(v) && v > 0.0 ? v : LOCK_CONE_FALLBACK_RANGE_M;
        } catch (Throwable t) {
            return LOCK_CONE_FALLBACK_RANGE_M;
        }
    }

    
    
    

    
    private static final double NOSE_MARKER_MIN_RADIUS_PX_FALLBACK = 0.0;

    
    private static final double NOSE_MARKER_EDGE_DEG_FALLBACK =
            com.helicopter.firecontrol.control.WeaponLink.NOSE_MARKER_DEFAULT_EDGE_DEG;

    
    private static final int NOSE_MARKER_EDGE_PAD_X = NOSE_MARK_HALF_W + 6;
    private static final int NOSE_MARKER_EDGE_PAD_Y = NOSE_MARK_HALF_H + 6;

    
    private static double currentNoseMarkerRadiusPx() {
        try {
            final double v = HandlingTuning.get().noseMarkerRadiusPx;
            return Double.isFinite(v) && v >= 0.0 ? v : NOSE_MARKER_MIN_RADIUS_PX_FALLBACK;
        } catch (Throwable t) {
            return NOSE_MARKER_MIN_RADIUS_PX_FALLBACK;
        }
    }

    
    private static double currentNoseMarkerEdgeDeg() {
        try {
            final double v = HandlingTuning.get().noseMarkerEdgeDeg;
            return Double.isFinite(v) && v > 0.0 && v < 90.0 ? v : NOSE_MARKER_EDGE_DEG_FALLBACK;
        } catch (Throwable t) {
            return NOSE_MARKER_EDGE_DEG_FALLBACK;
        }
    }

    
    private static boolean currentNoseMarkerDebugBoth() {
        try {
            return HandlingTuning.get().noseMarkerDebugBoth;
        } catch (Throwable t) {
            return false;
        }
    }

    
    private static boolean currentNoseMarkerLog() {
        try {
            return HandlingTuning.get().noseMarkerLog;
        } catch (Throwable t) {
            return true;
        }
    }

    
    private static void logLockConeOnce(String why) {
        if (lockConeWarned) {
            return;
        }
        lockConeWarned = true;
        HelicopterFireControl.LOGGER.warn("[导演机] 锁定范围圆环不画：{}（本条只报一次）", why);
    }

    
    private static String fmtDeg(double v) {
        if (!Double.isFinite(v)) {
            return "--";
        }
        final double rounded = Math.round(v);
        if (Math.abs(v - rounded) < 0.05) {
            return String.valueOf((long) rounded);
        }
        return String.format(java.util.Locale.ROOT, "%.1f", v);
    }

    
    private static String fmtMeters(double v) {
        if (!Double.isFinite(v) || v <= 0.0) {
            return "--";
        }
        return String.valueOf(Math.round(v));
    }

    
    private static int round(double v) {
        return (int) Math.round(v);
    }

    





    private static int weaponStateColor(int state) {
        return switch (state) {
            case WeaponHudStatus.STATE_NO_AMMO, WeaponHudStatus.STATE_UNKNOWN -> C_WARN;
            default -> C_GREEN;
        };
    }

    









    private static void drawWeaponSymbol(GuiGraphics g, int x, int y, int h, int color) {
        final int cx = x + h / 2;
        final int thick = 2;
        final int noseY = y + 3;
        final int bodyTop = noseY + 3;
        final int bodyBottom = y + h - 8;
        
        drawLine(g, cx, bodyTop, cx, bodyBottom, color, thick);
        
        fillTriangle(g, cx, noseY, cx - 4, noseY + 6, cx + 4, noseY + 6, color);
        
        drawLine(g, cx - 4, bodyBottom - 3, cx, bodyBottom + 3, color, thick);
        drawLine(g, cx + 4, bodyBottom - 3, cx, bodyBottom + 3, color, thick);
        
        drawLine(g, cx - 2, y + h - 3, cx + 2, y + h - 3, color, thick);
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    private static boolean noseMarkerWarned = false;

    












































    private static void drawRocketNoseMarker(GuiGraphics g, Minecraft mc, Data d,
                                             double cx, double cy) {
        if (!ENABLE_NOSE_AIM_MARKER || mc.player == null || mc.level == null) {
            return;
        }
        
        
        
        if (!amReallyDriving(mc)) {
            resetNoseAnim();
            logNoseMarkerNotDrivingOnce();
            return;
        }
        if (ClientFlightStatus.getWeaponCount() <= 0 || !ClientFlightStatus.hasRocket()) {
            resetNoseAnim();
            return;   
        }
        Camera cam = mc.gameRenderer.getMainCamera();
        if (cam == null) {
            return;
        }
        
        
        
        
        
        
        double[] nose = com.helicopter.firecontrol.control.WeaponHudStatus
                .normalizeNoseVector(
                        ClientFlightStatus.getNoseX(),
                        ClientFlightStatus.getNoseY(),
                        ClientFlightStatus.getNoseZ());
        if (nose == null) {
            resetNoseAnim();
            logNoseMarkerOnce("服务端机头向量不可用 nose=("
                    + fmt(ClientFlightStatus.getNoseX(), "%.3f") + ", "
                    + fmt(ClientFlightStatus.getNoseY(), "%.3f") + ", "
                    + fmt(ClientFlightStatus.getNoseZ(), "%.3f")
                    + ")（没收到状态包 / 服务端拿不到机头；本条只报一次）");
            return;
        }

        
        
        
        
        if (ENABLE_HUD_SMOOTH_ANIM) {
            double[] cur = (Double.isFinite(aNoseX) && Double.isFinite(aNoseY) && Double.isFinite(aNoseZ))
                    ? new double[]{aNoseX, aNoseY, aNoseZ} : null;
            
            double noseTau = Math.max(frameAnimTauSec, 0.12);
            double[] sm = HudTelemetryFilter.slerpUnit(cur, nose, noseTau, frameAnimDtSec);
            if (sm != null) {
                nose = sm;
                aNoseX = sm[0];
                aNoseY = sm[1];
                aNoseZ = sm[2];
            }
        } else {
            resetNoseAnim();
        }

        
        
        
        
        
        org.joml.Vector3f fwdVec = cam.getLookVector();
        org.joml.Vector3f upVec = cam.getUpVector();
        org.joml.Vector3f leftVec = cam.getLeftVector();
        if (fwdVec == null || upVec == null || leftVec == null) {
            logNoseMarkerOnce("相机基向量拿不到（getLookVector/getUpVector/getLeftVector=null）");
            return;
        }
        final double[] raw = com.helicopter.firecontrol.control.WeaponLink.noseMarkerScreenRaw(
                nose[0], nose[1], nose[2],
                fwdVec.x, fwdVec.y, fwdVec.z,
                upVec.x, upVec.y, upVec.z,
                leftVec.x, leftVec.y, leftVec.z);
        if (raw == null) {
            logNoseMarkerOnce("相机基非法（非有限值）");
            return;
        }
        final double minRadiusCfg = currentNoseMarkerRadiusPx();
        final double edgeDeg = currentNoseMarkerEdgeDeg();
        
        final double angleDeg = com.helicopter.firecontrol.control.WeaponLink
                .noseMarkerAngleDeg(nose[0], nose[1], nose[2],
                        fwdVec.x, fwdVec.y, fwdVec.z);
        
        
        
        final double focal = focalPx(DESIGN_H, readFovDeg(mc));
        if (!Double.isFinite(focal)) {
            logNoseMarkerOnce("焦距非法（FOV 读不到）");
            return;
        }
        final double halfW = Math.min(cx, DESIGN_W - cx) - NOSE_MARKER_EDGE_PAD_X;
        final double halfH = Math.min(cy, DESIGN_H - cy) - NOSE_MARKER_EDGE_PAD_Y;
        final double[] off = com.helicopter.firecontrol.control.WeaponLink
                .noseMarkerOffsetPx(angleDeg, raw[0], raw[1], focal,
                        minRadiusCfg, edgeDeg, halfW, halfH);
        if (off == null) {
            logNoseMarkerOnce("屏幕偏移计算失败（焦距/可用半宽非法）");
            return;
        }
        final double mx = cx + off[0];
        final double my = cy + off[1];
        final boolean atEdge = off[2] > 0.5;
        final double drawnRadius = Math.hypot(off[0], off[1]);
        drawNoseHSymbol(g, mx, my, NOSE_MARK_HALF_W, NOSE_MARK_HALF_H,
                dimColor(C_GREEN, frameQuality));
        if (atEdge) {
            
            drawNoseEdgeArrow(g, mx, my, off[0], off[1],
                    dimColor(C_WARN, frameQuality));
        }

        
        if (currentNoseMarkerDebugBoth()) {
            drawDesignText(g, mc, "N", mx + NOSE_MARK_HALF_W + 4, my - NOSE_MARK_HALF_H - 4,
                    20, dimColor(C_GREEN, frameQuality));
            final double[] vdir = pickArrowDir(d);
            final double[] vRaw = com.helicopter.firecontrol.control.WeaponLink
                    .noseMarkerScreenRaw(vdir[0], vdir[1], vdir[2],
                            fwdVec.x, fwdVec.y, fwdVec.z,
                            upVec.x, upVec.y, upVec.z,
                            leftVec.x, leftVec.y, leftVec.z);
            final double[] vUnit = vRaw == null ? null
                    : com.helicopter.firecontrol.control.WeaponLink
                            .normalizeScreenOffset(vRaw[0], vRaw[1]);
            final double vx = cx + (vUnit == null ? 0.0 : vUnit[0]) * drawnRadius;
            final double vy = cy + (vUnit == null ? 0.0 : vUnit[1]) * drawnRadius;
            final int vColor = dimColor(C_WARN, frameQuality);
            drawNoseHSymbol(g, vx, vy, NOSE_MARK_HALF_W, NOSE_MARK_HALF_H, vColor);
            drawDesignText(g, mc, "V", vx + NOSE_MARK_HALF_W + 4,
                    vy - NOSE_MARK_HALF_H - 4, 20, vColor);
        }

        
        
        
        
        
        final double angleFromOffset = com.helicopter.firecontrol.control.WeaponLink
                .angleFromScreenOffset(raw[0], raw[1]);
        final boolean consistent = Double.isFinite(angleDeg) && Double.isFinite(angleFromOffset)
                && Math.abs(angleFromOffset - angleDeg) < 2.0;

        
        
        logNoseMarker(nose[0], nose[1], nose[2], angleDeg, raw[0], raw[1], drawnRadius, consistent);
        if (!consistent) {
            logNoseMarkerInconsistent(angleDeg, angleFromOffset, raw[0], raw[1], drawnRadius);
        }
    }

    




    private static void drawNoseEdgeArrow(GuiGraphics g, double x, double y,
                                          double dirX, double dirY, int color) {
        final double len = Math.hypot(dirX, dirY);
        if (!(len > 1.0e-6) || !Double.isFinite(len)) {
            return;
        }
        final double ux = dirX / len;
        final double uy = dirY / len;
        final double tipX = x + ux * 20.0;
        final double tipY = y + uy * 20.0;
        final double backX = x + ux * 8.0;
        final double backY = y + uy * 8.0;
        final double px = -uy;
        final double py = ux;
        drawLine(g, round(tipX), round(tipY),
                round(backX + px * 6.0), round(backY + py * 6.0), color, LINE_THICK);
        drawLine(g, round(tipX), round(tipY),
                round(backX - px * 6.0), round(backY - py * 6.0), color, LINE_THICK);
    }

    
    private static boolean amReallyDriving(Minecraft mc) {
        return mc != null && mc.player != null && mc.player.isPassenger()
                && ClientPilotState.amDriving();
    }

    
    private static boolean noseMarkerNotDrivingLogged = false;

    private static void logNoseMarkerNotDrivingOnce() {
        if (noseMarkerNotDrivingLogged) {
            return;
        }
        noseMarkerNotDrivingLogged = true;
        HelicopterFireControl.LOGGER.info(
                "[机头符] 未在驾驶（isPassenger={} 驾驶快照={}）→ 不画",
                Minecraft.getInstance().player != null
                        && Minecraft.getInstance().player.isPassenger(),
                ClientPilotState.amDriving());
    }

    
    private static long lastNoseMarkerLogMs = 0L;

    
    private static final long NOSE_MARKER_LOG_INTERVAL_MS = 1000L;

    





    private static void logNoseMarker(double noseX, double noseY, double noseZ,
                                      double angleDeg, double rawSx, double rawSy,
                                      double radius, boolean consistent) {
        if (!currentNoseMarkerLog()) {
            return;
        }
        try {
            long now = System.currentTimeMillis();
            if (lastNoseMarkerLogMs != 0L
                    && now - lastNoseMarkerLogMs < NOSE_MARKER_LOG_INTERVAL_MS) {
                return;
            }
            lastNoseMarkerLogMs = now;
            HelicopterFireControl.LOGGER.info(
                    "[机头符] 来源=服务端 nose=({}, {}, {}) 夹角={}° 偏移=({}, {}) 半径={}px 一致性={}",
                    fmt(noseX, "%.3f"), fmt(noseY, "%.3f"), fmt(noseZ, "%.3f"),
                    fmt(angleDeg, "%.1f"),
                    fmt(rawSx, "%+.3f"), fmt(rawSy, "%+.3f"),
                    fmt(radius, "%.0f"),
                    consistent ? "OK" : "FAIL");
        } catch (Throwable ignored) {
            
        }
    }

    
    private static long lastNoseInconsistentLogMs = 0L;

    





    private static void logNoseMarkerInconsistent(double angleDeg, double angleFromOffset,
                                                  double rawSx, double rawSy, double radius) {
        try {
            long now = System.currentTimeMillis();
            if (lastNoseInconsistentLogMs != 0L
                    && now - lastNoseInconsistentLogMs < NOSE_MARKER_LOG_INTERVAL_MS) {
                return;
            }
            lastNoseInconsistentLogMs = now;
            HelicopterFireControl.LOGGER.warn(
                    "[机头符][不一致] 夹角={}° 由偏移反推={}° 偏移=({}, {}) 半径={}px"
                            + "（相机基不正交/未归一化，或机头向量非单位）",
                    fmt(angleDeg, "%.1f"), fmt(angleFromOffset, "%.1f"),
                    fmt(rawSx, "%+.3f"), fmt(rawSy, "%+.3f"), fmt(radius, "%.0f"));
        } catch (Throwable ignored) {
            
        }
    }

    



    private static void drawNoseHSymbol(GuiGraphics g, double cx, double cy,
                                        int halfW, int halfH, int color) {
        int left = (int) Math.round(cx - halfW);
        int right = (int) Math.round(cx + halfW);
        int top = (int) Math.round(cy - halfH);
        int bottom = (int) Math.round(cy + halfH);
        int midY = (int) Math.round(cy);
        drawLine(g, left, top, left, bottom, color, LINE_THICK);     
        drawLine(g, right, top, right, bottom, color, LINE_THICK);   
        drawLine(g, left, midY, right, midY, color, LINE_THICK);     
    }

    
    private static double[] bodyForwardWorld(Minecraft mc) {
        try {
            ClientSubLevel sl = resolveSubLevelForTelemetry(mc);
            if (sl == null) {
                return null;
            }
            final float pt = mc.getTimer().getGameTimeDeltaPartialTick(false);
            var pose = sl.renderPose(pt);
            var q = pose == null ? null : pose.orientation();
            if (q == null) {
                return null;
            }
            org.joml.Quaterniond qd = new org.joml.Quaterniond(q.x(), q.y(), q.z(), q.w());
            org.joml.Vector3d v = qd.transform(new org.joml.Vector3d(0.0, 0.0, -1.0));
            double len = Math.sqrt(v.x * v.x + v.y * v.y + v.z * v.z);
            if (!(len > 1.0e-9) || !Double.isFinite(len)) {
                return null;
            }
            return new double[]{v.x / len, v.y / len, v.z / len};
        } catch (Throwable t) {
            return null;
        }
    }

    private static void logNoseMarkerOnce(String why) {
        if (noseMarkerWarned) {
            return;
        }
        noseMarkerWarned = true;
        HelicopterFireControl.LOGGER.warn("[武器] 机头方向标记不画：{}（本条只报一次）", why);
    }

    
    
    

    
    private static long lastMgLogMs = 0L;

    







    private static void drawMgSight(GuiGraphics g, Minecraft mc, double cx, double cy) {
        if (!ENABLE_MG_SIGHT || mc.player == null || mc.level == null) {
            return;
        }
        if (ClientFlightStatus.getWeaponCount() <= 0) {
            return;
        }
        if (!ClientFlightStatus.hasMachineGun() && ClientFlightStatus.hasRocket()) {
            return;   
        }
        final int color = dimColor(C_GREEN, frameQuality);
        
        drawLine(g, (int) Math.round(cx - MG_SIGHT_RADIUS), (int) Math.round(cy),
                (int) Math.round(cx + MG_SIGHT_RADIUS), (int) Math.round(cy), color, 2);
        drawLine(g, (int) Math.round(cx), (int) Math.round(cy - MG_SIGHT_RADIUS),
                (int) Math.round(cx), (int) Math.round(cy + MG_SIGHT_RADIUS), color, 2);
        drawCircle(g, cx, cy, MG_SIGHT_RADIUS, color);
        drawTargetLockBox(g, mc, cx, cy);
    }

    
    private static void drawCircle(GuiGraphics g, double cx, double cy, double radius, int color) {
        final int segments = 24;
        for (int i = 0; i < segments; i++) {
            double a0 = 2.0 * Math.PI * i / segments;
            double a1 = 2.0 * Math.PI * (i + 1) / segments;
            draw1pxLine(g,
                    (int) Math.round(cx + Math.cos(a0) * radius),
                    (int) Math.round(cy + Math.sin(a0) * radius),
                    (int) Math.round(cx + Math.cos(a1) * radius),
                    (int) Math.round(cy + Math.sin(a1) * radius),
                    color);
        }
    }

    




    private static void drawTargetLockBox(GuiGraphics g, Minecraft mc, double cx, double cy) {
        HitResult hit = mc.hitResult;
        if (hit == null || hit.getType() == HitResult.Type.MISS) {
            return;
        }
        Vec3 eye = mc.player.getEyePosition();
        double dist = hit.getLocation().distanceTo(eye);
        if (!Double.isFinite(dist) || dist > MG_MAX_DISTANCE) {
            return;   
        }
        Camera cam = mc.gameRenderer.getMainCamera();
        if (cam == null) {
            return;
        }
        Vec3 camPos = cam.getPosition();
        String name;
        double left;
        double right;
        double top;
        double bottom;
        if (hit instanceof EntityHitResult ehr) {
            Entity ent = ehr.getEntity();
            if (ent == null) {
                return;
            }
            name = ent.getDisplayName() == null ? "?" : ent.getDisplayName().getString();
            var box = ent.getBoundingBox();
            double minX = Double.POSITIVE_INFINITY;
            double minY = Double.POSITIVE_INFINITY;
            double maxX = Double.NEGATIVE_INFINITY;
            double maxY = Double.NEGATIVE_INFINITY;
            for (int corner = 0; corner < 8; corner++) {
                double px = (corner & 1) == 0 ? box.minX : box.maxX;
                double py = (corner & 2) == 0 ? box.minY : box.maxY;
                double pz = (corner & 4) == 0 ? box.minZ : box.maxZ;
                double[] s = projectPointToDesign(mc, cam, camPos, px, py, pz, cx, cy);
                if (s == null) {
                    return;   
                }
                minX = Math.min(minX, s[0]);
                minY = Math.min(minY, s[1]);
                maxX = Math.max(maxX, s[0]);
                maxY = Math.max(maxY, s[1]);
            }
            left = minX + MG_BOX_INSET;
            right = maxX - MG_BOX_INSET;
            top = minY + MG_BOX_INSET;
            bottom = maxY - MG_BOX_INSET;
            
            double midX = (left + right) * 0.5;
            double midY = (top + bottom) * 0.5;
            if (right - left < MG_BLOCK_BOX_HALF || bottom - top < MG_BLOCK_BOX_HALF) {
                left = midX - MG_BLOCK_BOX_HALF;
                right = midX + MG_BLOCK_BOX_HALF;
                top = midY - MG_BLOCK_BOX_HALF;
                bottom = midY + MG_BLOCK_BOX_HALF;
            }
        } else if (hit instanceof BlockHitResult bhr) {
            var pos = bhr.getBlockPos();
            var state = mc.level.getBlockState(pos);
            name = state.getBlock().getName().getString();
            double[] s = projectPointToDesign(mc, cam, camPos,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, cx, cy);
            if (s == null) {
                return;
            }
            left = s[0] - MG_BLOCK_BOX_HALF;
            right = s[0] + MG_BLOCK_BOX_HALF;
            top = s[1] - MG_BLOCK_BOX_HALF;
            bottom = s[1] + MG_BLOCK_BOX_HALF;
        } else {
            return;
        }
        if (right < 0.0 || left > DESIGN_W || bottom < 0.0 || top > DESIGN_H) {
            return;   
        }
        final int boxColor = dimColor(C_ERR, frameQuality);
        drawLine(g, (int) Math.round(left), (int) Math.round(top),
                (int) Math.round(right), (int) Math.round(top), boxColor, LINE_THICK);
        drawLine(g, (int) Math.round(left), (int) Math.round(bottom),
                (int) Math.round(right), (int) Math.round(bottom), boxColor, LINE_THICK);
        drawLine(g, (int) Math.round(left), (int) Math.round(top),
                (int) Math.round(left), (int) Math.round(bottom), boxColor, LINE_THICK);
        drawLine(g, (int) Math.round(right), (int) Math.round(top),
                (int) Math.round(right), (int) Math.round(bottom), boxColor, LINE_THICK);

        String label = (name == null ? "目标" : name) + "  "
                + WeaponHudStatus.distanceText(dist);
        drawTargetLabel(g, mc, label, left, right, top, bottom,
                dimColor(C_WARN, frameQuality));
        logMgTarget(name, dist);
    }

    
    private static double[] projectPointToDesign(Minecraft mc, Camera cam, Vec3 camPos,
                                                 double px, double py, double pz,
                                                 double cx, double cy) {
        double[] off = CenterHud.projectWorldDirToScreen(
                px - camPos.x, py - camPos.y, pz - camPos.z,
                cam.getYRot(), cam.getXRot(), readFovDeg(mc), DESIGN_H);
        if (off == null) {
            return null;
        }
        return new double[]{cx + off[0], cy + off[1]};
    }

    



    private static void drawTargetLabel(GuiGraphics g, Minecraft mc, String text,
                                        double left, double right, double top, double bottom,
                                        int color) {
        if (text == null || text.isEmpty()) {
            return;
        }
        final double k = MG_LABEL_H / (double) FONT_BASE_H;
        final double w = mc.font.width(text) * k;
        final double margin = 10.0;
        double x;
        double y;
        if (right + 8.0 + w > DESIGN_W - margin && left - 8.0 - w >= margin) {
            x = left - 8.0 - w;   
            y = top;
        } else {
            x = right + 8.0;
            y = top;
            if (x + w > DESIGN_W - margin) {
                
                x = Math.max(margin, Math.min(left, DESIGN_W - margin - w));
                y = bottom + 6.0;
            }
        }
        if (y < 0.0) {
            y = 0.0;
        }
        if (y + MG_LABEL_H > DESIGN_H) {
            y = DESIGN_H - MG_LABEL_H;
        }
        drawDesignText(g, mc, text, x, y, MG_LABEL_H, color);
    }

    
    private static void logMgTarget(String name, double dist) {
        if (!ENABLE_MG_LOG) {
            return;
        }
        long now = System.currentTimeMillis();
        if (lastMgLogMs != 0L && now - lastMgLogMs < 1000L) {
            return;
        }
        lastMgLogMs = now;
        HelicopterFireControl.LOGGER.info("[机枪] 目标={} 距离={}",
                name == null || name.isBlank() ? "?" : name,
                WeaponHudStatus.distanceText(dist));
    }


    




    private static void drawRow(GuiGraphics g, Minecraft mc, int row,
                                String label, String value, String extra, int color) {
        if (row < 0 || row >= LEFT_ROW_Y.length) {
            return;
        }
        color = dimColor(color, frameQuality);   
        final int y = LEFT_ROW_Y[row];
        final int h = LEFT_ROW_H[row];
        drawDesignText(g, mc, label, LEFT_LABEL_X, y, h, color);
        drawDesignText(g, mc, value, LEFT_VALUE_X, y, h, color);
        if (extra != null && !extra.isEmpty()) {
            drawDesignText(g, mc, extra, LEFT_EXTRA_X, y, h, color);
        }
    }

    
    
    

    private static void drawRightScale(GuiGraphics g, Minecraft mc, Data d) {
        final int cGreen = dimColor(C_GREEN, frameQuality);   
        
        drawLine(g, SCALE_AXIS_X, SCALE_TOP_Y, SCALE_AXIS_X, SCALE_BOTTOM_Y,
                cGreen, SCALE_AXIS_THICK);

        
        for (int i = 0; i < SCALE_MAJOR_COUNT; i++) {
            int y = SCALE_TOP_Y + i * SCALE_MAJOR_STEP;
            fillThickHLine(g, SCALE_AXIS_X - SCALE_LONG_LEN, SCALE_AXIS_X, y, LINE_THICK, cGreen);
        }

        
        double minorStep = (double) SCALE_MAJOR_STEP / (SCALE_MINOR_PER_MAJOR + 1);
        for (int i = 0; i < SCALE_MAJOR_COUNT - 1; i++) {
            for (int j = 1; j <= SCALE_MINOR_PER_MAJOR; j++) {
                int y = (int) Math.round(SCALE_TOP_Y + i * SCALE_MAJOR_STEP + j * minorStep);
                fillThickHLine(g, SCALE_AXIS_X - SCALE_SHORT_LEN, SCALE_AXIS_X, y, LINE_THICK, cGreen);
            }
        }

        
        
        
        
        
        
        final double vs = d.verticalSpeed;
        if (Double.isFinite(vs)) {
            aVerticalSpeed = animValue(aVerticalSpeed, vs);
        } else {
            aVerticalSpeed = Double.NaN;
        }
        double pointerY = vsPointerY(aVerticalSpeed, DESIGN_CY, SCALE_PX_PER_MS,
                SCALE_TOP_Y, SCALE_BOTTOM_Y);
        fillTriangle(g,
                POINTER_TIP_X, (int) Math.round(pointerY),
                POINTER_BASE_X, (int) Math.round(pointerY) - POINTER_HALF_H,
                POINTER_BASE_X, (int) Math.round(pointerY) + POINTER_HALF_H,
                cGreen);

        
        
        String vsText = Double.isFinite(aVerticalSpeed)
                ? String.format(java.util.Locale.ROOT, "%.1f m/s", aVerticalSpeed)
                : "--";
        drawDesignText(g, mc, vsText, VS_TEXT_X, VS_TEXT_Y, VS_TEXT_H, cGreen);

        
        
        
        if (Double.isFinite(d.altitude)) {
            aAltitude = animValue(aAltitude, d.altitude);
        } else {
            aAltitude = Double.NaN;
        }
        String altText = Double.isFinite(aAltitude)
                ? Math.round(aAltitude) + " 米"
                : "--";
        drawDesignText(g, mc, altText, ALT_TEXT_X, ALT_TEXT_Y, ALT_TEXT_H, cGreen);
    }

    
    
    

    private static void drawCenterSymbols(GuiGraphics g, Minecraft mc, Data d,
                                          double cx, double cy) {
        final int cGreen = dimColor(C_GREEN, frameQuality);   
        
        
        int lineY = BASE_LINE_Y;   
        int cxi = (int) Math.round(cx);
        g.fill(cxi - BASE_LINE_OUTER, lineY,
                cxi - BASE_LINE_INNER + 1, lineY + BASE_LINE_THICK, cGreen);
        g.fill(cxi + BASE_LINE_INNER, lineY,
                cxi + BASE_LINE_OUTER + 1, lineY + BASE_LINE_THICK, cGreen);

        
        
        
        
        
        
        
        
        
        aBankDeg = animValue(aBankDeg, d.rollDeg);   
        final double rotDeg = wRotDeg(aBankDeg);
        final double latPx = wLateralPx(aBankDeg, frameCLateralPxPerDeg);
        int n = W_POINTS.length;
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            double[] p = CenterHud.rotatePoint(W_POINTS[i][0], W_POINTS[i][1], rotDeg);
            xs[i] = (int) Math.round(cx + p[0] + latPx);
            ys[i] = (int) Math.round(cy + p[1]);
        }
        for (int i = 0; i < n - 1; i++) {
            drawLine(g, xs[i], ys[i], xs[i + 1], ys[i + 1], cGreen, LINE_THICK);
        }

        
        drawVelocityArrow(g, mc, d, cx, cy);
    }

    


















    private static void drawVelocityArrow(GuiGraphics g, Minecraft mc, Data d,
                                          double cx, double cy) {
        final int cGreen = dimColor(C_GREEN, frameQuality);   
        final boolean hoverFallback = arrowHoverFallback(d);
        double[] dir = hoverFallback
                ? new double[]{0.0, 1.0, 0.0}
                : new double[]{d.vx, d.vy, d.vz};
        String src = hoverFallback
                ? "兜底(世界向上)"
                : "速度(frame-diff)";

        double tipX;
        double tipY;

        Camera cam = mc.gameRenderer.getMainCamera();
        double yaw = cam == null ? 0.0 : cam.getYRot();
        double pitch = cam == null ? 0.0 : cam.getXRot();
        int fov = readFovDeg(mc);

        
        double targetOffX;
        double targetOffY;
        double[] off = CenterHud.worldDirToScreenPx(
                dir[0], dir[1], dir[2], yaw, pitch, fov, DESIGN_H,
                ARROW_MAX_PX, ARROW_FALLBACK_PX);
        if (off == null) {
            
            targetOffX = 0.0;
            targetOffY = -ARROW_FALLBACK_PX;
            src = src + "/退化→竖直";
        } else {
            targetOffX = off[0];
            targetOffY = off[1];   
        }
        
        
        aArrowX = animValue(aArrowX, targetOffX);
        aArrowY = animValue(aArrowY, targetOffY);
        double offX = Double.isFinite(aArrowX) ? aArrowX : targetOffX;
        double offY = Double.isFinite(aArrowY) ? aArrowY : targetOffY;
        tipX = cx + offX;
        tipY = cy + offY;
        lastArrowAngleDeg = Math.toDegrees(Math.atan2(tipY - cy, tipX - cx));
        lastArrowSource = src;
        lastArrowLenPx = Math.hypot(tipX - cx, tipY - cy);
        lastArrowSpeed = hoverFallback ? 0.0 : d.speed;

        
        
        
        double targetAngle = Math.toDegrees(Math.atan2(targetOffY, targetOffX));
        double pureAngle = HudTelemetryFilter.arrowScreenAngleDeg(
                dir[0], dir[1], dir[2], yaw, pitch);
        if (!arrowAngleGuardWarned
                && Double.isFinite(targetAngle) && Double.isFinite(pureAngle)) {
            double diff = Math.abs(HudTelemetryFilter.wrap180(targetAngle - pureAngle));
            if (diff > 0.5) {
                arrowAngleGuardWarned = true;
                HelicopterFireControl.LOGGER.warn(
                        "[HUD] 箭头屏幕角两路不一致：绘制={}° 纯逻辑镜像={}°（差 {}°）"
                                + "—— CenterHud 与 HudTelemetryFilter.arrowScreenAngleDeg 约定漂移",
                        fmt(targetAngle, "%+.2f"), fmt(pureAngle, "%+.2f"), fmt(diff, "%.2f"));
            }
        }

        
        drawLine(g, (int) Math.round(cx), (int) Math.round(cy),
                (int) Math.round(tipX), (int) Math.round(tipY), cGreen, LINE_THICK);

        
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
        fillTriangle(g,
                (int) Math.round(tipX), (int) Math.round(tipY),
                (int) Math.round(bx + px * ARROW_HEAD_HALF),
                (int) Math.round(by + py * ARROW_HEAD_HALF),
                (int) Math.round(bx - px * ARROW_HEAD_HALF),
                (int) Math.round(by - py * ARROW_HEAD_HALF),
                cGreen);
    }

    






    private static double[] pickArrowDir(Data d) {
        if (!arrowHoverFallback(d)) {
            return new double[]{d.vx, d.vy, d.vz};
        }
        return new double[]{0.0, 1.0, 0.0};
    }

    





    private static boolean arrowHoverFallback(Data d) {
        if (!d.velOk || !Double.isFinite(d.speed)) {
            arrowHoverHeld = true;
            return true;
        }
        if (arrowHoverHeld) {
            if (d.speed > HOVER_RELEASE_SPEED_EPS) {
                arrowHoverHeld = false;
            }
        } else if (d.speed < HOVER_SPEED_EPS) {
            arrowHoverHeld = true;
        }
        return arrowHoverHeld;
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

    
    
    

    





    private static void drawDesignText(GuiGraphics g, Minecraft mc, String text,
                                       double x, double y, int designHeight, int color) {
        if (text == null || text.isEmpty()) {
            return;
        }
        float k = designHeight / FONT_BASE_H;
        if (!Float.isFinite(k) || k <= 0.0f) {
            k = 1.0f;
        }
        var pose = g.pose();
        pose.pushPose();
        try {
            pose.translate((float) x, (float) y, 0.0f);
            pose.scale(k, k, 1.0f);
            
            g.drawString(mc.font, text, 0, 0, color, true);
        } finally {
            pose.popPose();
        }
    }

    









    private static void drawDesignTextRight(GuiGraphics g, Minecraft mc, String text,
                                            double rightX, double y, int designHeight, int color) {
        if (text == null || text.isEmpty()) {
            return;
        }
        float k = designHeight / FONT_BASE_H;
        if (!Float.isFinite(k) || k <= 0.0f) {
            k = 1.0f;
        }
        
        double w = mc.font.width(text) * k;
        drawDesignText(g, mc, text,
                WeaponHudStatus.rightAlignedLeftX(rightX, w), y, designHeight, color);
    }

    
    
    

    
    private static final class Data {
        
        boolean statusOk;
        
        int power;
        
        int collective;

        





        double altitude = Double.NaN;
        
        double altitudeSable = Double.NaN;
        
        double verticalSpeed = Double.NaN;
        
        double airspeed = Double.NaN;

        double rollDeg = 0.0;

        
        
        double pitchDeg = Double.NaN;
        
        double heading = Double.NaN;
        
        double headingRateDegPerSec = Double.NaN;
        
        double rawPitchDeg = Double.NaN;
        
        double rawRollDeg = Double.NaN;
        



        String rollSource = "无";
        
        double rawHeadingDeg = Double.NaN;
        
        double rawVerticalSpeed = Double.NaN;
        
        double quality = 1.0;
        
        long gapMs = 0L;

        boolean velOk = false;
        double vx, vy, vz, speed;
        
        String velSource = "none";
    }

    

















    private static Data readData(Minecraft mc) {
        Data d = new Data();
        d.statusOk = ClientFlightStatus.hasReceived();
        d.power = (int) Math.round(ClientFlightStatus.getPowerPercent() * 256.0 / 100.0);
        d.collective = ClientFlightStatus.getCollectivePercent();
        if (mc == null || mc.player == null) {
            return d;   
        }

        
        d.altitude = mc.player.getY();

        
        dev.ryanhcode.sable.sublevel.ClientSubLevel sl = null;
        try {
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            sl = resolveSubLevelForTelemetry(mc);
            if (sl != null && sl.logicalPose() != null) {
                
                var pos = sl.logicalPose().position();
                if (pos != null) {
                    d.altitudeSable = pos.y();
                }

                
                
                
                
                
                
                
                
                double rollPose = Double.NaN;
                try {
                    final float ptRoll = mc.getTimer().getGameTimeDeltaPartialTick(false);
                    var rp = sl.renderPose(ptRoll);
                    var oq = rp == null ? null : rp.orientation();
                    if (oq != null) {
                        rollPose = HudTelemetryFilter.bankFromQuaternion(
                                oq.x(), oq.y(), oq.z(), oq.w());
                    }
                } catch (Throwable ignored) {
                    
                }
                if (Double.isFinite(rollPose)) {
                    d.rollDeg = rollPose;
                    d.rawRollDeg = rollPose;
                    d.rollSource = "pose";
                }

                
                var q = sl.logicalPose().orientation();
                if (q != null) {
                    double qx = q.x(), qy = q.y(), qz = q.z(), qw = q.w();
                    double sinr = 2.0 * (qw * qz + qx * qy);
                    double cosr = 1.0 - 2.0 * (qy * qy + qz * qz);
                    double roll = Math.toDegrees(Math.atan2(sinr, cosr));
                    if (!Double.isFinite(d.rawRollDeg) && Double.isFinite(roll)) {
                        d.rollDeg = roll;
                        d.rawRollDeg = roll;
                        d.rollSource = "状态包(四元数)";
                    }
                    
                    
                    
                    double siny = 2.0 * (qw * qy + qx * qz);
                    double cosy = 1.0 - 2.0 * (qy * qy + qz * qz);
                    double heading = Math.toDegrees(Math.atan2(siny, cosy));
                    if (Double.isFinite(heading)) {
                        d.rawHeadingDeg = heading;
                    }
                    double sinp = 2.0 * (qw * qx - qy * qz);
                    sinp = Math.max(-1.0, Math.min(1.0, sinp));
                    double pitch = -Math.toDegrees(Math.asin(sinp));
                    if (Double.isFinite(pitch)) {
                        d.rawPitchDeg = pitch;
                    }
                }

                
                readFrameDiffVelocity(mc, sl, d);
            }
        } catch (Throwable ignored) {
            
        }

        
        
        if (!Double.isFinite(d.rawRollDeg)) {
            d.rollSource = "无";   
        }
        applyTelemetryFilter(mc, sl, d);
        
        
        
        if (!Double.isFinite(d.rawRollDeg) || !Double.isFinite(d.rawPitchDeg)) {
            logSourceDiagnosis(mc, sl);
        }
        return d;
    }

    
    
    

    
    private static long lastSourceDiagMs = 0L;
    
    private static int sourceDiagCount = 0;

    















    private static ClientSubLevel resolveSubLevelForTelemetry(Minecraft mc) {
        if (mc == null || mc.player == null) {
            return null;
        }
        
        try {
            BlockPos controller = ClientPilotState.myController();
            if (controller != null && mc.level != null) {
                var be = mc.level.getBlockEntity(controller);
                if (be instanceof FireControlBlockEntity) {
                    ClientSubLevel sub = Sable.HELPER.getContainingClient(be);
                    if (sub != null) {
                        return sub;
                    }
                }
            }
        } catch (Throwable ignored) {
            
        }
        
        try {
            Entity vehicle = mc.player.getVehicle();
            if (vehicle != null) {
                ClientSubLevel sub = Sable.HELPER.getContainingClient(vehicle);
                if (sub != null) {
                    return sub;
                }
            }
        } catch (Throwable ignored) {
            
        }
        
        try {
            return Sable.HELPER.getContainingClient(mc.player.position());
        } catch (Throwable ignored) {
            return null;
        }
    }

    











    private static void logSourceDiagnosis(Minecraft mc, ClientSubLevel sl) {
        long now = System.currentTimeMillis();
        if (now - lastSourceDiagMs < 1000L || sourceDiagCount >= 30) {
            return;
        }
        lastSourceDiagMs = now;
        sourceDiagCount++;
        String slText = sl == null ? "空" : "非空";
        String poseText = "未测";
        String oriText = "未测";
        String errText = "无";
        if (sl == null) {
            poseText = "空";
            oriText = "空";
        } else {
            try {
                final float pt = mc.getTimer().getGameTimeDeltaPartialTick(false);
                var rp = sl.renderPose(pt);
                poseText = rp == null ? "空" : "非空";
                var oq = rp == null ? null : rp.orientation();
                oriText = oq == null ? "空" : "非空";
            } catch (Throwable t) {
                poseText = "异常";
                oriText = "异常";
                errText = t.getClass().getSimpleName() + ":" + t.getMessage();
            }
        }
        HelicopterFireControl.LOGGER.warn(
                "[HUD数据] 源诊断 sl={} pose={} orientation={} 异常={} 诊断次数={}",
                slText, poseText, oriText,
                "无".equals(errText) ? lastPoseError : errText,
                sourceDiagCount);
    }

    













    private static void readFrameDiffVelocity(Minecraft mc,
            dev.ryanhcode.sable.sublevel.ClientSubLevel sl, Data d) {
        final float partialTick;
        try {
            partialTick = mc.getTimer().getGameTimeDeltaPartialTick(false);
        } catch (Throwable t) {
            diffReady = false;
            return;
        }
        var pose = sl.renderPose(partialTick);
        var cur = pose == null ? null : pose.position();
        if (cur == null) {
            diffReady = false;
            return;
        }
        final long now = System.nanoTime();
        if (diffReady) {
            double[] v = frameDiffVelocity(diffX, diffY, diffZ, diffNanos,
                    cur.x(), cur.y(), cur.z(), now);
            if (v != null) {
                d.vx = v[0];
                d.vy = v[1];
                d.vz = v[2];
                d.speed = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
                d.velOk = Double.isFinite(d.speed);
                if (d.velOk) {
                    d.verticalSpeed = v[1];
                    d.rawVerticalSpeed = v[1];
                    d.airspeed = Math.hypot(v[0], v[2]);
                    d.velSource = "frame-diff";
                }
            }
        }
        
        diffX = cur.x();
        diffY = cur.y();
        diffZ = cur.z();
        diffNanos = now;
        diffReady = true;
    }

    







    public static double[] frameDiffVelocity(double x0, double y0, double z0, long nanos0,
                                             double x1, double y1, double z1, long nanos1) {
        if (!Double.isFinite(x0) || !Double.isFinite(y0) || !Double.isFinite(z0)
                || !Double.isFinite(x1) || !Double.isFinite(y1) || !Double.isFinite(z1)
                || nanos0 <= 0L || nanos1 <= nanos0) {
            return null;
        }
        double dt = (nanos1 - nanos0) / 1.0e9;
        if (!(dt >= DIFF_MIN_DT && dt <= DIFF_MAX_DT)) {
            return null;   
        }
        double vx = (x1 - x0) / dt;
        double vy = (y1 - y0) / dt;
        double vz = (z1 - z0) / dt;
        if (!Double.isFinite(vx) || !Double.isFinite(vy) || !Double.isFinite(vz)) {
            return null;
        }
        return new double[]{vx, vy, vz};
    }

    






    public static boolean selfCheckFrameDiff() {
        StringBuilder err = new StringBuilder();
        
        double[] v = frameDiffVelocity(0, 0, 0, 1_000_000_000L,
                1, 2, 3, 1_050_000_000L);
        checkDiff(err, "正常dt", v, 20.0, 40.0, 60.0);
        
        if (frameDiffVelocity(0, 0, 0, 1_000_000_000L, 1, 2, 3, 1_001_000_000L) != null) {
            err.append("dt 太小应返回 null；");
        }
        
        if (frameDiffVelocity(0, 0, 0, 1_000_000_000L, 1, 2, 3, 1_200_000_000L) != null) {
            err.append("dt 太大应返回 null；");
        }
        
        if (frameDiffVelocity(0, 0, 0, 2_000_000_000L, 1, 2, 3, 1_000_000_000L) != null) {
            err.append("时间倒流应返回 null；");
        }
        if (frameDiffVelocity(Double.NaN, 0, 0, 1_000_000_000L,
                1, 2, 3, 1_050_000_000L) != null) {
            err.append("NaN 输入应返回 null；");
        }
        if (err.length() > 0) {
            HelicopterFireControl.LOGGER.error("[HUD] 逐帧差分自检失败：{}", err);
            return false;
        }
        HelicopterFireControl.LOGGER.info("[HUD] 逐帧差分自检通过（5 用例：正常/dt太小/dt太大/时间倒流/NaN）");
        return true;
    }

    private static void checkDiff(StringBuilder err, String name, double[] actual,
                                  double ex, double ey, double ez) {
        if (actual == null) {
            err.append(name).append(" 期望=").append(ex).append(',').append(ey).append(',')
                    .append(ez).append(" 实际=null；");
            return;
        }
        if (Math.abs(actual[0] - ex) > 1e-6 || Math.abs(actual[1] - ey) > 1e-6
                || Math.abs(actual[2] - ez) > 1e-6) {
            err.append(name).append(" 期望=").append(ex).append(',').append(ey).append(',')
                    .append(ez).append(" 实际=").append(actual[0]).append(',')
                    .append(actual[1]).append(',').append(actual[2]).append("；");
        }
    }

    
    
    

    







    public static double telemetryLowPass(boolean enabled, double prev, double target,
                                          double tauSec, double dtSec) {
        return enabled ? HudTelemetryFilter.lowPass(prev, target, tauSec, dtSec) : target;
    }

    
    
    

    





















    public static double animStep(boolean enabled, double current, double target,
                                  double tauSec, double dtSec) {
        if (!enabled) {
            return target;   
        }
        return HudTelemetryFilter.lowPass(current, target, tauSec, dtSec);
    }

    
    private static double animValue(double current, double target) {
        return animStep(ENABLE_HUD_SMOOTH_ANIM, current, target, frameAnimTauSec, frameAnimDtSec);
    }

    















    private static double animDtSec(long now) {
        final long last = animLastNanos;
        animLastNanos = now;
        if (last <= 0L) {
            resetAnimState();   
            return 0.0;
        }
        double dt = (now - last) / 1.0e9;
        if (!Double.isFinite(dt)) {
            resetAnimState();
            return 0.0;
        }
        if (dt > ANIM_SNAP_DT) {
            resetAnimState();   
            return 0.0;
        }
        if (dt < ANIM_MIN_DT) {
            return 0.0;         
        }
        return dt;
    }

    
    private static void resetNoseAnim() {
        aNoseX = Double.NaN;
        aNoseY = Double.NaN;
        aNoseZ = Double.NaN;
    }

    
    private static void resetAnimState() {
        aBankDeg = Double.NaN;
        aArrowX = Double.NaN;
        aArrowY = Double.NaN;
        aNoseX = Double.NaN;
        aNoseY = Double.NaN;
        aNoseZ = Double.NaN;
        aVerticalSpeed = Double.NaN;
        aAltitude = Double.NaN;
        aAirspeed = Double.NaN;
        arrowHoverHeld = true;
    }

    
    private static double currentAnimTau() {
        try {
            final double t = HandlingTuning.get().hudAnimTauSec;
            return Double.isFinite(t) && t >= 0.0 ? t : HUD_ANIM_TAU_SEC;
        } catch (Throwable ignored) {
            return HUD_ANIM_TAU_SEC;
        }
    }

    
    private static double currentWLateralPxPerDeg() {
        try {
            final double k = HandlingTuning.get().wLateralPxPerDeg;
            return Double.isFinite(k) && k >= 0.0 ? k : W_LATERAL_PX_PER_DEG_DEFAULT;
        } catch (Throwable ignored) {
            return W_LATERAL_PX_PER_DEG_DEFAULT;
        }
    }

    









    public static double wRotDeg(double bankDeg) {
        return HudTelemetryFilter.wtRollToScreenDeg(bankDeg);
    }

    










    public static double wLateralPx(double bankDeg, double pxPerDeg) {
        return HudTelemetryFilter.wLateralPx(bankDeg, pxPerDeg);
    }

    












    public static double vsPointerY(double vyMps, double centerY, double pxPerMs,
                                    double topY, double bottomY) {
        if (!Double.isFinite(vyMps) || !Double.isFinite(centerY)
                || !Double.isFinite(pxPerMs)) {
            return centerY;
        }
        double y = centerY - vyMps * pxPerMs;
        if (!Double.isFinite(y)) {
            return centerY;
        }
        return Math.max(topY, Math.min(bottomY, y));
    }

    

















    private static void applyTelemetryFilter(Minecraft mc,
            dev.ryanhcode.sable.sublevel.ClientSubLevel sl, Data d) {
        if (!ENABLE_HUD_TELEMETRY_FILTER) {
            return;   
        }
        final long now = System.nanoTime();
        final Pose3dc pose = renderPoseForTelemetry(mc, sl);
        final boolean fresh = pose != null && pose.orientation() != null
                && pose.position() != null && Double.isFinite(pose.position().y());
        if (!fresh) {
            applyTelemetryGap(d, now);
            return;
        }

        
        var q = pose.orientation();
        org.joml.Vector3d fwd = q.transform(new org.joml.Vector3d(0.0, 0.0, -1.0));
        org.joml.Vector3d up = q.transform(new org.joml.Vector3d(0.0, 1.0, 0.0));
        double physPitch = HudTelemetryFilter.pitchFromForward(fwd.x, fwd.y, fwd.z);
        double physBank = HudTelemetryFilter.bankFromVectors(
                fwd.x, fwd.y, fwd.z, up.x, up.y, up.z);
        
        
        
        if (!Double.isFinite(d.rawRollDeg) && Double.isFinite(physBank)) {
            d.rawRollDeg = physBank;
            d.rollSource = "pose(滤波层)";
        }
        checkAttitudeSigns(d.rawPitchDeg, d.rawRollDeg, physPitch, physBank);

        
        
        final HandlingTuning.Snapshot tune = HandlingTuning.get();
        pushWindow(now, pose.position().y(), d.rawHeadingDeg);
        double winVy = windowSlope(true, tune.vyWindowSec, now);
        double winHeadingRate = windowSlope(false, HEADING_RATE_WINDOW_SEC, now);

        double dt = filterDt(now);
        filterLastSampleNanos = now;
        lastGoodTelemetryNanos = now;

        
        fPitch = telemetryLowPass(ENABLE_HUD_TELEMETRY_FILTER,
                fPitch, d.rawPitchDeg, TAU_ATT, dt);
        fRoll = angleLowPass(fRoll, d.rawRollDeg, TAU_ATT, dt);
        fHeading = angleLowPass(fHeading, d.rawHeadingDeg, TAU_ATT, dt);
        fAltitude = telemetryLowPass(ENABLE_HUD_TELEMETRY_FILTER,
                fAltitude, d.altitude, TAU_ATT, dt);
        fAirspeed = telemetryLowPass(ENABLE_HUD_TELEMETRY_FILTER,
                fAirspeed, d.airspeed, TAU_ATT, dt);
        fVerticalSpeed = telemetryLowPass(ENABLE_HUD_TELEMETRY_FILTER,
                fVerticalSpeed, winVy, tune.tauVy, dt);
        lastHeadingRateDegPerSec = winHeadingRate;

        d.pitchDeg = fPitch;
        
        
        
        d.rollDeg = fRoll;
        d.heading = fHeading;
        d.headingRateDegPerSec = winHeadingRate;
        d.altitude = fAltitude;
        d.airspeed = fAirspeed;
        d.verticalSpeed = fVerticalSpeed;
        d.quality = 1.0;
        d.gapMs = 0L;
        frameQuality = 1.0;
    }

    
    private static String lastPoseError = "无";

    
    private static Pose3dc renderPoseForTelemetry(Minecraft mc,
            dev.ryanhcode.sable.sublevel.ClientSubLevel sl) {
        if (mc == null || sl == null) {
            lastPoseError = "无";   
            return null;
        }
        try {
            float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(false);
            Pose3dc pose = sl.renderPose(partialTick);
            lastPoseError = "无";
            return pose;
        } catch (Throwable t) {
            
            lastPoseError = t.getClass().getSimpleName() + ":" + t.getMessage();
            return null;
        }
    }

    






    private static void applyTelemetryGap(Data d, long now) {
        
        
        
        
        if (lastGoodTelemetryNanos <= 0L) {
            d.gapMs = Long.MAX_VALUE;
            d.quality = 1.0;
            frameQuality = 1.0;
            return;
        }
        long gapMs = (now - lastGoodTelemetryNanos) / 1_000_000L;
        double conf = HudTelemetryFilter.gapState(lastGoodTelemetryNanos,
                now / 1_000_000L, GAP_HOLD_MS, GAP_FADE_MS);
        d.gapMs = gapMs;
        d.quality = conf;
        frameQuality = conf;
        if (conf > 0.0) {
            
            if (Double.isFinite(fPitch)) {
                d.pitchDeg = fPitch;
            }
            if (Double.isFinite(fRoll)) {
                d.rollDeg = fRoll;
            }
            if (Double.isFinite(fHeading)) {
                d.heading = fHeading;
            }
            if (Double.isFinite(fAltitude)) {
                d.altitude = fAltitude;
            }
            if (Double.isFinite(fAirspeed)) {
                d.airspeed = fAirspeed;
            }
            if (Double.isFinite(fVerticalSpeed)) {
                d.verticalSpeed = fVerticalSpeed;
            }
            d.headingRateDegPerSec = lastHeadingRateDegPerSec;
        }
        
        
        
        if (conf <= 0.0 && lastGoodTelemetryNanos > 0L) {
            resetTelemetryState();
        }
    }

    
    private static void resetTelemetryState() {
        fPitch = Double.NaN;
        fRoll = Double.NaN;
        fHeading = Double.NaN;
        fAltitude = Double.NaN;
        fAirspeed = Double.NaN;
        fVerticalSpeed = Double.NaN;
        lastHeadingRateDegPerSec = Double.NaN;
        filterLastSampleNanos = 0L;
        winNext = 0;
        winCount = 0;
    }

    
    private static double filterDt(long now) {
        if (filterLastSampleNanos <= 0L) {
            return FILTER_MIN_DT;
        }
        double dt = (now - filterLastSampleNanos) / 1.0e9;
        if (!Double.isFinite(dt)) {
            return FILTER_MIN_DT;
        }
        return Math.max(FILTER_MIN_DT, Math.min(FILTER_MAX_DT, dt));
    }

    
    private static double angleLowPass(double prev, double target, double tauSec, double dtSec) {
        if (!Double.isFinite(target)) {
            return prev;
        }
        if (!Double.isFinite(prev)) {
            return HudTelemetryFilter.wrap180(target);
        }
        double delta = HudTelemetryFilter.wrap180(target - prev);
        double step = HudTelemetryFilter.lowPass(0.0, delta, tauSec, dtSec);
        if (!Double.isFinite(step)) {
            return prev;
        }
        return HudTelemetryFilter.wrap180(prev + step);
    }

    
    private static void pushWindow(long tNanos, double y, double headingDeg) {
        WIN_T[winNext] = tNanos;
        WIN_Y[winNext] = y;
        WIN_HEADING[winNext] = headingDeg;
        winNext = (winNext + 1) % WIN_CAP;
        if (winCount < WIN_CAP) {
            winCount++;
        }
    }

    





    private static double windowSlope(boolean useY, double windowSec, long newestNanos) {
        if (winCount < 2 || !(windowSec > 0.0) || !Double.isFinite(windowSec)) {
            return Double.NaN;
        }
        final long windowNanos = (long) (windowSec * 1.0e9);
        final int newest = (winNext - 1 + WIN_CAP) % WIN_CAP;
        final long newestT = WIN_T[newest];
        int n = 0;
        for (int k = 0; k < winCount; k++) {
            int idx = (newest - k + WIN_CAP) % WIN_CAP;
            long t = WIN_T[idx];
            if (newestT - t > windowNanos) {
                break;   
            }
            SLOPE_T[n] = (t - newestT) / 1.0e9;   
            SLOPE_V[n] = useY ? WIN_Y[idx] : WIN_HEADING[idx];
            n++;
        }
        return HudTelemetryFilter.windowedSlope(SLOPE_T, SLOPE_V, n);
    }

    







    private static void checkAttitudeSigns(double hudPitch, double hudRoll,
                                           double physPitch, double physBank) {
        if (!ENABLE_HUD_TELEMETRY_FILTER || signChecked) {
            return;
        }
        if (!Double.isFinite(hudPitch) || !Double.isFinite(hudRoll)
                || !Double.isFinite(physPitch) || !Double.isFinite(physBank)) {
            return;   
        }
        signChecked = true;
        int pa = HudTelemetryFilter.signAgreement(hudPitch, physPitch, SIGN_DEADBAND_DEG);
        int ba = HudTelemetryFilter.bankSignConvention(hudRoll, physBank);
        if (pa == 0 && ba == 0) {
            
            
            signChecked = false;
            if (signFirstAttemptNanos == 0L) {
                signFirstAttemptNanos = System.nanoTime();
            }
            if (System.nanoTime() - signFirstAttemptNanos < SIGN_CHECK_GIVE_UP_NANOS) {
                return;
            }
            signChecked = true;
            signPitchAgreement = 0;
            signBankAgreement = 0;
            HelicopterFireControl.LOGGER.info(
                    "[HUD数据] 符号自检未判定（|pitch|/|bank| 一直在 {}° 死区内；只记一次）",
                    SIGN_DEADBAND_DEG);
            return;
        }
        signPitchAgreement = pa;
        signBankAgreement = ba;
        String warn = HudTelemetryFilter.attitudeSignWarning(
                hudPitch, hudRoll, physPitch, physBank);
        if (warn != null) {
            if (!signWarnLogged) {
                signWarnLogged = true;
                HelicopterFireControl.LOGGER.warn("[HUD数据] 符号不一致 {}", warn);
            }
        } else {
            HelicopterFireControl.LOGGER.info(
                    "[HUD数据] 符号自检通过 pitch={} bank={}（+1=同号；只记一次）",
                    signPitchAgreement, signBankAgreement);
        }
    }

    




    private static int dimColor(int base, double quality) {
        if (!ENABLE_HUD_TELEMETRY_FILTER) {
            return base;
        }
        double q = Double.isFinite(quality) ? Math.max(0.0, Math.min(1.0, quality)) : 1.0;
        if (q >= 0.999) {
            return base;
        }
        int alpha = (int) Math.round(255.0 * (0.15 + 0.85 * q));
        return (base & 0x00FFFFFF) | (alpha << 24);
    }

    
    
    

    private static void initOnce(Minecraft mc, double s) {
        if (initLogged) {
            return;
        }
        initLogged = true;
        HelicopterFireControl.LOGGER.info(
                "[HUD] 整屏WT HUD={} 版本={} 物理={}x{} guiScale={} s={} 布局自检={}",
                ENABLE_WT_HUD ? "开" : "关", VERSION,
                mc.getWindow().getWidth(), mc.getWindow().getHeight(),
                String.format(java.util.Locale.ROOT, "%.2f", guiScale(mc)),
                String.format(java.util.Locale.ROOT, "%.4f", s),
                selfCheckLayout() ? "通过" : "失败");
        if (!selfCheckLayout()) {
            HelicopterFireControl.LOGGER.error("[HUD] 整屏WT HUD 设计坐标越界，见 selfCheckLayout 明细");
        }
        
        String weaponLayoutErr = WeaponHudStatus.selfCheck();
        if (weaponLayoutErr != null) {
            HelicopterFireControl.LOGGER.error("[HUD] 武器块布局自检失败：{}", weaponLayoutErr);
        }
        HelicopterFireControl.LOGGER.info(
                "[HUD武器] 武器块=开 行起点y={} 行高={} 机头方向标记={} 机枪瞄具={}",
                WeaponHudStatus.ROW_TOP_Y, WeaponHudStatus.ROW_H,
                ENABLE_NOSE_AIM_MARKER ? "开" : "关",
                ENABLE_MG_SIGHT ? "开" : "关");
        
        HelicopterFireControl.LOGGER.info(
                "[HUD导演机] 行=开 y={} 字高={} 目标菱形半宽={}（武器块下方，既有行未动）",
                DIRECTOR_ROW_Y, DIRECTOR_ROW_H, DIRECTOR_DIAMOND_HALF);
        
        HelicopterFireControl.LOGGER.info(
                "[HUD导演机] 锁定范围={} 圆环虚线={}px/{}px 回退半角={}° 回退距离={}m "
                        + "目标框={}px 中心瞄准镜半径={}px（仅绑定导演机时画）",
                ENABLE_LOCK_CONE_FRAME && currentShowLockConeFrame() ? "开" : "关",
                LOCK_CONE_DASH_PX, LOCK_CONE_GAP_PX,
                fmtDeg(currentLockConeFallbackDeg()), fmtMeters(currentLockConeFallbackRangeM()),
                DIRECTOR_TARGET_BOX_SIZE, DIRECTOR_RETICLE_RADIUS);
        
        
        
        
        
        
        logLayoutOnce(mc);
        
        CenterHud.selfTest();
        
        HelicopterFireControl.LOGGER.info(
                "[HUD动画] 连续动画={} τ={}s W横移={}px/° W旋转=−bank 标尺指针=连续线性映射"
                        + "（首帧/断帧直接吸附；开关 false ⇒ 逐值直接跳目标）",
                ENABLE_HUD_SMOOTH_ANIM ? "开" : "关",
                String.format(java.util.Locale.ROOT, "%.3f", currentAnimTau()),
                String.format(java.util.Locale.ROOT, "%.2f", currentWLateralPxPerDeg()));
        
        selfCheckFrameDiff();
        
        if (ENABLE_HUD_TELEMETRY_FILTER) {
            final HandlingTuning.Snapshot tune = HandlingTuning.get();
            String filterErr = HudTelemetryFilter.selfCheck();
            HelicopterFireControl.LOGGER.info(
                    "[HUD数据] 数据层滤波={} τ_att={}s τ_vy={}s 窗口_vy={}s 窗口_航向={}s "
                            + "断流保持={}ms 淡出={}ms 自检={}",
                    ENABLE_HUD_TELEMETRY_FILTER ? "开" : "关",
                    TAU_ATT, tune.tauVy, tune.vyWindowSec, HEADING_RATE_WINDOW_SEC,
                    GAP_HOLD_MS, GAP_FADE_MS, filterErr == null ? "通过" : "失败");
            if (filterErr != null) {
                HelicopterFireControl.LOGGER.error("[HUD数据] 数据层滤波自检失败：{}", filterErr);
            }
        }
    }

    
    private static boolean errorLogged = false;

    


















    private static void logLayoutOnce(Minecraft mc) {
        try {
            final double gsValue = guiScale(mc);
            final double[] tf = frameTransform(mc);
            if (tf == null) {
                HelicopterFireControl.LOGGER.warn("[HUD] 布局 窗口信息不可用（拿不到窗口尺寸/guiScale）");
                return;
            }
            final double s = tf[0];
            final double offX = tf[2];
            final double offY = tf[3];
            final double pw = mc.getWindow().getWidth();
            final double ph = mc.getWindow().getHeight();
            final double ratioX = pw / DESIGN_W;
            final double ratioY = ph / DESIGN_H;
            
            final double labelYGui = offY + LEFT_ROW_Y[0] * s;
            final double scaleXGui = offX + SCALE_AXIS_X * s;
            final double cxDesign = (pw / gsValue / 2.0 - offX) / s;
            final double cyDesign = (ph / gsValue / 2.0 - offY) / s;
            
            
            
            final double wpStatusGui = WeaponHudStatus.designXToGui(
                    WeaponHudStatus.STATUS_RIGHT_X, pw, ph, gsValue);
            final double wpStatusPhys = WeaponHudStatus.designXToPhysical(
                    WeaponHudStatus.STATUS_RIGHT_X, pw, ph, gsValue);
            final double wpCooldownGui = WeaponHudStatus.designXToGui(
                    WeaponHudStatus.COOLDOWN_X, pw, ph, gsValue);
            HelicopterFireControl.LOGGER.info(
                    "[HUD武器] 状态右对齐 设计x={} → {}GUI/{}物理；冷却列 设计x={} → {}GUI/{}物理"
                            + "（窗口 {}x{} guiScale={}；等比=是 ⇒ 物理值与 guiScale 无关）",
                    WeaponHudStatus.STATUS_RIGHT_X, f1(wpStatusGui), f1(wpStatusPhys),
                    WeaponHudStatus.COOLDOWN_X, f1(wpCooldownGui),
                    f1(wpCooldownGui * gsValue),
                    (int) pw, (int) ph, f2(gsValue));
            HelicopterFireControl.LOGGER.info(
                    "[HUD] 布局 窗口={}x{} guiScale={} 比例X={} 比例Y={} 设计比例={} 等比={} "
                            + "sx={} sy={} offX={} offY={} 左块标签y={}GUI/{}物理 "
                            + "右标尺x={}GUI/{}物理 中心cx={} cy={}",
                    (int) pw, (int) ph, f2(gsValue), f4(ratioX), f4(ratioY),
                    f4((double) DESIGN_W / DESIGN_H), HUD_KEEP_ASPECT ? "是" : "否",
                    f4(tf[0]), f4(tf[1]), f2(offX), f2(offY),
                    f1(labelYGui), f1(labelYGui * gsValue),
                    f1(scaleXGui), f1(scaleXGui * gsValue),
                    f1(cxDesign), f1(cyDesign));
        } catch (Throwable t) {
            
            HelicopterFireControl.LOGGER.warn("[HUD] 布局日志失败：{}", t.toString());
        }
    }

    private static String f1(double v) {
        return Double.isFinite(v) ? String.format(java.util.Locale.ROOT, "%.1f", v) : "--";
    }

    private static String f2(double v) {
        return Double.isFinite(v) ? String.format(java.util.Locale.ROOT, "%.2f", v) : "--";
    }

    private static String f4(double v) {
        return Double.isFinite(v) ? String.format(java.util.Locale.ROOT, "%.4f", v) : "--";
    }

    private static void logOnce(Throwable t) {
        if (errorLogged) {
            return;
        }
        errorLogged = true;
        HelicopterFireControl.LOGGER.error("[HUD] 整屏WT HUD 绘制异常（已跳过本帧）", t);
    }

    










    private static void logData(Data d) {
        long now = System.nanoTime();
        if (lastDataLogNanos != 0L && now - lastDataLogNanos < DATA_LOG_INTERVAL_NANOS) {
            return;
        }
        lastDataLogNanos = now;
        HelicopterFireControl.LOGGER.info(
                "[HUD] 数据 高度={} 升降={} 水平={} 箭头角={} 来源={}/{} (Sable高度={})",
                fmt(d.altitude, "%.1f"),
                fmt(d.verticalSpeed, "%+.2f"),
                fmt(d.airspeed, "%.2f"),
                Double.isFinite(lastArrowAngleDeg)
                        ? String.format(java.util.Locale.ROOT, "%+.1f°", lastArrowAngleDeg) : "未画",
                d.velSource, lastArrowSource,
                fmt(d.altitudeSable, "%.1f"));
        
        HelicopterFireControl.LOGGER.info(
                "[HUD] 箭头 速度={}m/s 屏幕角={}° 长度={}px 来源={}",
                fmt(lastArrowSpeed, "%.2f"),
                fmt(lastArrowAngleDeg, "%+.1f"),
                fmt(lastArrowLenPx, "%.0f"),
                lastArrowSource);
        
        if (ENABLE_HUD_TELEMETRY_FILTER) {
            HelicopterFireControl.LOGGER.info(
                    "[HUD数据] 置信={} pitch={}(raw={},f) bank={}(raw={},f) roll来源={} "
                            + "W旋转={}° vy={}(win) 断流={}ms 航向变化率={}/s",
                    fmt(d.quality, "%.2f"),
                    fmt(d.pitchDeg, "%+.1f"), fmt(d.rawPitchDeg, "%+.1f"),
                    fmt(d.rollDeg, "%+.1f"), fmt(d.rawRollDeg, "%+.1f"),
                    d.rollSource,
                    fmt(wRotDeg(aBankDeg), "%+.1f"),
                    fmt(d.verticalSpeed, "%+.2f"),
                    d.gapMs == Long.MAX_VALUE ? "∞" : Long.toString(d.gapMs),
                    fmt(d.headingRateDegPerSec, "%+.1f"));
        }
    }

    
    private static String fmt(double v, String pattern) {
        if (!Double.isFinite(v)) {
            return "--";
        }
        return String.format(java.util.Locale.ROOT, pattern, v);
    }

    






    public static boolean selfCheckLayout() {
        StringBuilder err = new StringBuilder();
        checkIn(err, "左侧标签列 x", LEFT_LABEL_X, 0, DESIGN_W);
        checkIn(err, "左侧数值列 x", LEFT_VALUE_X, 0, DESIGN_W);
        checkIn(err, "左侧附加列 x", LEFT_EXTRA_X, 0, DESIGN_W);
        for (int i = 0; i < LEFT_ROW_Y.length; i++) {
            checkIn(err, "左行" + (i + 1) + " y", LEFT_ROW_Y[i], 0, DESIGN_H);
            checkIn(err, "左行" + (i + 1) + " y+字高", LEFT_ROW_Y[i] + LEFT_ROW_H[i], 0, DESIGN_H);
        }
        
        for (int i = 0; i < WeaponHudStatus.MAX_ROWS; i++) {
            checkIn(err, "武器行" + (i + 1) + " y", WeaponHudStatus.rowY(i), 0, DESIGN_H);
            checkIn(err, "武器行" + (i + 1) + " y+字高",
                    WeaponHudStatus.rowY(i) + WeaponHudStatus.ROW_H, 0, DESIGN_H);
        }
        checkIn(err, "武器汇总行 y+字高",
                WeaponHudStatus.OVERFLOW_ROW_Y + WeaponHudStatus.ROW_H, 0, DESIGN_H);
        checkIn(err, "武器符号列 x", WeaponHudStatus.SYMBOL_X, 0, DESIGN_W);
        checkIn(err, "武器名称列 x", WeaponHudStatus.NAME_X, 0, DESIGN_W);
        checkIn(err, "武器状态右边界 x", WeaponHudStatus.STATUS_RIGHT_X, 0, DESIGN_W);
        checkIn(err, "武器冷却列 x", WeaponHudStatus.COOLDOWN_X, 0, DESIGN_W);
        
        checkIn(err, "导演机行 y", DIRECTOR_ROW_Y, 0, DESIGN_H);
        checkIn(err, "导演机行 y+字高", DIRECTOR_ROW_Y + DIRECTOR_ROW_H, 0, DESIGN_H);
        checkIn(err, "导演机菱形半宽", DIRECTOR_DIAMOND_HALF, 0, DESIGN_W);
        checkIn(err, "标尺主轴 x", SCALE_AXIS_X + SCALE_AXIS_THICK, 0, DESIGN_W);
        checkIn(err, "标尺长刻度左端 x", SCALE_AXIS_X - SCALE_LONG_LEN, 0, DESIGN_W);
        checkIn(err, "标尺上端 y", SCALE_TOP_Y, 0, DESIGN_H);
        checkIn(err, "标尺下端 y", SCALE_BOTTOM_Y, 0, DESIGN_H);
        checkIn(err, "指针尖端 x", POINTER_TIP_X, 0, DESIGN_W);
        checkIn(err, "指针底座 x", POINTER_BASE_X, 0, DESIGN_W);
        checkIn(err, "垂直速度文字 x", VS_TEXT_X, 0, DESIGN_W);
        checkIn(err, "垂直速度文字 y+字高", VS_TEXT_Y + VS_TEXT_H, 0, DESIGN_H);
        checkIn(err, "高度文字 x", ALT_TEXT_X, 0, DESIGN_W);
        checkIn(err, "高度文字 y+字高", ALT_TEXT_Y + ALT_TEXT_H, 0, DESIGN_H);
        checkIn(err, "基准线1 y", BASE_LINE_Y + BASE_LINE_THICK, 0, DESIGN_H);
        checkIn(err, "基准线左外端(2560 宽)", DESIGN_CX - BASE_LINE_OUTER, 0, DESIGN_W);
        checkIn(err, "基准线右外端(2560 宽)", DESIGN_CX + BASE_LINE_OUTER, 0, DESIGN_W);
        
        for (double[] p : W_POINTS) {
            checkIn(err, "W 点 x(2560 宽)", DESIGN_CX + p[0], 0, DESIGN_W);
            checkIn(err, "W 点 y", DESIGN_CY + p[1], 0, DESIGN_H);
        }
        checkIn(err, "箭头最大 x(中心+174)", DESIGN_CX + ARROW_MAX_PX, 0, DESIGN_W);
        checkIn(err, "箭头最小 y(中心-174)", DESIGN_CY - ARROW_MAX_PX, 0, DESIGN_H);
        if (err.length() > 0) {
            HelicopterFireControl.LOGGER.error("[HUD] 整屏WT HUD 坐标越界：{}", err);
            return false;
        }
        return true;
    }

    private static void checkIn(StringBuilder err, String name, double v, double lo, double hi) {
        if (!Double.isFinite(v) || v < lo || v > hi) {
            err.append(name).append('=').append(v).append(" 不在 [").append(lo).append(',')
                    .append(hi).append("]；");
        }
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

    
    private static void fillThickHLine(GuiGraphics g, int x0, int x1, int y, int thick, int color) {
        g.fill(Math.min(x0, x1), y, Math.max(x0, x1), y + Math.max(1, thick), color);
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
