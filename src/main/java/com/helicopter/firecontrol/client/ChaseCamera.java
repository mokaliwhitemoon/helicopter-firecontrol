package com.helicopter.firecontrol.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;












































public final class ChaseCamera {

    

    
    public static final double DEFAULT_DISTANCE = 8.0;

    
    public static final double DEFAULT_HEIGHT = 2.2;

    
    public static final double COLLISION_MARGIN = 0.3;

    
    public static final float MAX_PITCH_DEG = 80.0f;

    
    public static final double DIST_MIN = 4.0;
    











    public static final double DIST_MAX = 24.0;

    





    public static final double HEIGHT_MIN = 1.0;
    public static final double HEIGHT_MAX = 6.0;

    
    public static final double MIN_DISTANCE = 2.5;

    
    public static final double LIFT_STEP = 1.1;
    public static final int LIFT_LEVELS = 3;

    
    public static final double OCCLUSION_RADIUS = 0.30;

    











    public static final double OCCLUSION_MAX_DISTANCE = 64.0;

    















    public static final double BODY_TOP_CLEARANCE = 5.0;

    





    public static final double PITCH_LIFT_FRACTION = 0.6;

    







    public static final double PITCH_LIFT_MAX = 12.0;

    

    





    public static final double ZOOM_MIN = 0.5;
    public static final double ZOOM_MAX = 20.0;

    







    public static final double ZOOM_STEP = 1.25;

    
    private static volatile double chaseZoom = 1.0;

    







    public static void zoomBy(double notches) {
        if (!Double.isFinite(notches) || notches == 0.0) {
            return;
        }
        chaseZoom = Math.max(ZOOM_MIN,
                Math.min(ZOOM_MAX, chaseZoom * Math.pow(ZOOM_STEP, notches)));
    }

    public static double zoomFactor() {
        return chaseZoom;
    }

    public static void resetZoom() {
        chaseZoom = 1.0;
        lastLoggedZoom = Double.NaN;   
    }

    
    private static double lastLoggedZoom = Double.NaN;

    














    public static void reportAppliedDistance(double distance) {
        if (!Double.isFinite(distance)) {
            return;
        }
        double zoom = chaseZoom;
        if (Double.isFinite(lastLoggedZoom) && Math.abs(zoom - lastLoggedZoom) < 1.0e-9) {
            return;   
        }
        lastLoggedZoom = zoom;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[镜头] 缩放={} 距离={}",
                String.format(java.util.Locale.ROOT, "%.2f", zoom),
                String.format(java.util.Locale.ROOT, "%.2f", distance));
    }
    

    
    public static final double ANG_K = 20.0;

    







    public static final double DIST_CONTRACT_K = 25.0;

    
    public static final double DIST_RELEASE_K = 8.0;

    






    public static final double LIFT_CONTRACT_K = 25.0;

    
    public static final double LIFT_RELEASE_K = 5.0;

    






    public static final double DIST_HYSTERESIS = 0.25;

    
    public static final double LIFT_HYSTERESIS = 0.10;

    
    private static final double MIN_DT = 1.0 / 240.0;
    private static final double MAX_DT = 0.1;

    private ChaseCamera() {
    }

    

    






    public static double yawFromWorldForward(double fx, double fz) {
        if (!Double.isFinite(fx) || !Double.isFinite(fz)) {
            return Double.NaN;
        }
        if (Math.abs(fx) < 1.0e-6 && Math.abs(fz) < 1.0e-6) {
            return Double.NaN;
        }
        return wrapDeg(Math.toDegrees(Math.atan2(-fx, fz)));
    }

    












    public static double aimYawDeg(double viewYawDeg, double bodyYawDeg, boolean inheritBodyYaw) {
        if (!Double.isFinite(viewYawDeg)) {
            return 0.0;
        }
        if (!inheritBodyYaw || !Double.isFinite(bodyYawDeg)) {
            return wrapDeg(viewYawDeg);
        }
        return wrapDeg(viewYawDeg + bodyYawDeg);
    }

    





    public static double pitchDeg(double viewPitchDeg) {
        if (!Double.isFinite(viewPitchDeg)) {
            return 0.0;
        }
        double max = MAX_PITCH_DEG;
        return Math.max(-max, Math.min(max, viewPitchDeg));
    }

    



















    public static double pitchDegWithPlayerOffset(double basePitchDeg, double offsetUpDeg) {
        
        if (!Double.isFinite(offsetUpDeg) || offsetUpDeg == 0.0) {
            return basePitchDeg;
        }
        if (!Double.isFinite(basePitchDeg)) {
            return 0.0;
        }
        double value = basePitchDeg - offsetUpDeg;
        return Math.max(-MAX_PITCH_DEG, Math.min(MAX_PITCH_DEG, value));
    }

    

    
























    public static final float WORLD_LOCK_PITCH_LIMIT_DEG = 85.0f;

    





    public static double clampWorldLockPitch(double pitchDeg) {
        if (!Double.isFinite(pitchDeg)) {
            return 0.0;
        }
        double max = WORLD_LOCK_PITCH_LIMIT_DEG;
        return Math.max(-max, Math.min(max, pitchDeg));
    }

    























    public static boolean fillCameraBasis(float yawDeg, float pitchDeg,
                                          Quaternionf outRotation,
                                          Vector3f outForward, Vector3f outUp, Vector3f outLeft) {
        if (!Float.isFinite(yawDeg) || !Float.isFinite(pitchDeg)) {
            return false;
        }
        if (outRotation == null || outForward == null || outUp == null || outLeft == null) {
            return false;
        }
        outRotation.rotationYXZ(
                (float) (Math.PI - Math.toRadians(yawDeg)),
                (float) Math.toRadians(-pitchDeg),
                0.0f);
        outForward.set(0.0f, 0.0f, -1.0f).rotate(outRotation);
        outUp.set(0.0f, 1.0f, 0.0f).rotate(outRotation);
        outLeft.set(-1.0f, 0.0f, 0.0f).rotate(outRotation);
        return true;
    }

    

    





    public static double autoDistance(double width, double length) {
        if (!Double.isFinite(width) || !Double.isFinite(length)) {
            return DEFAULT_DISTANCE;
        }
        double span = Math.min(Math.max(width, length), 16.0);
        
        
        
        
        
        
        
        return Math.max(DIST_MIN, Math.min(DIST_MAX, 3.5 + 0.30 * span));
    }

    
    public static double autoHeight(double height) {
        if (!Double.isFinite(height)) {
            return DEFAULT_HEIGHT;
        }
        return Math.max(HEIGHT_MIN, Math.min(HEIGHT_MAX, 1.2 + 0.08 * Math.min(height, 20.0)));
    }

    






    public static double heightFloorAbovePivot(double pivotWorldY, double bodyTopWorldY) {
        if (!Double.isFinite(pivotWorldY) || !Double.isFinite(bodyTopWorldY)) {
            return Double.NaN;
        }
        return bodyTopWorldY + BODY_TOP_CLEARANCE - pivotWorldY;
    }

    


























    public static double pitchHeightOffset(double pitchDeg, double distance) {
        if (!Double.isFinite(pitchDeg) || !Double.isFinite(distance) || distance <= 0.0) {
            return 0.0;
        }
        double offset = distance * Math.tan(Math.toRadians(pitchDeg));
        if (!Double.isFinite(offset)) {
            return 0.0;
        }
        
        double max = Math.min(PITCH_LIFT_FRACTION * distance, PITCH_LIFT_MAX);
        return Math.max(-max, Math.min(max, offset));
    }

    

    









    public static double[] cameraPosition(double pivotX, double pivotY, double pivotZ,
                                          double yawDeg, double distance, double height) {
        return cameraPosition(pivotX, pivotY, pivotZ, yawDeg, distance, height, Double.NaN);
    }

    















    public static double[] cameraPosition(double pivotX, double pivotY, double pivotZ,
                                          double yawDeg, double distance, double height,
                                          double bodyTopWorldY) {
        if (!Double.isFinite(pivotX) || !Double.isFinite(pivotY) || !Double.isFinite(pivotZ)
                || !Double.isFinite(yawDeg) || !Double.isFinite(distance) || !Double.isFinite(height)) {
            return null;
        }
        if (distance <= 0.0 || height < 0.0) {
            return null;
        }
        double yawRad = Math.toRadians(yawDeg);
        double dirX = -Math.sin(yawRad);
        double dirZ = Math.cos(yawRad);
        double camY = pivotY + height;
        
        if (Double.isFinite(bodyTopWorldY)) {
            double floorY = bodyTopWorldY + BODY_TOP_CLEARANCE;
            if (floorY > camY) {
                camY = floorY;
            }
        }
        return new double[]{
                pivotX - dirX * distance,
                camY,
                pivotZ - dirZ * distance
        };
    }

    

    






























    public static double[] applyPlayerOffset(double[] camPos, double yawDeg,
                                             double heightOffset, double sideOffset) {
        if (camPos == null || camPos.length < 3) {
            return camPos;
        }
        double dh = Double.isFinite(heightOffset) ? heightOffset : 0.0;
        double ds = Double.isFinite(sideOffset) ? sideOffset : 0.0;
        
        if (dh == 0.0 && ds == 0.0) {
            return camPos;
        }
        double yaw = Double.isFinite(yawDeg) ? yawDeg : 0.0;
        double rad = Math.toRadians(yaw);
        
        double rightX = -Math.cos(rad);
        double rightZ = -Math.sin(rad);
        return new double[]{
                camPos[0] + rightX * ds,
                camPos[1] + dh,
                camPos[2] + rightZ * ds
        };
    }

    













    public static double distanceWithPlayerScale(double distance, double scale) {
        if (!Double.isFinite(distance) || !Double.isFinite(scale) || scale <= 0.0) {
            return distance;
        }
        return distance * scale;
    }

    












    public static String formatPlayerAdjustHint(double heightOffset, double sideOffset,
                                                double pitchOffsetUpDeg, double distanceScale) {
        return String.format(java.util.Locale.ROOT,
                "[镜头] 高 %+.2f 侧 %+.2f 俯 %+.0f° 距 %.2f",
                Double.isFinite(heightOffset) ? heightOffset : 0.0,
                Double.isFinite(sideOffset) ? sideOffset : 0.0,
                Double.isFinite(pitchOffsetUpDeg) ? pitchOffsetUpDeg : 0.0,
                Double.isFinite(distanceScale) ? distanceScale : 1.0);
    }

    

    

































    public static double[] antiClipPosition(double[] camPos,
                                            double minX, double minY, double minZ,
                                            double maxX, double maxY, double maxZ,
                                            double margin) {
        if (camPos == null || camPos.length < 3) {
            return camPos;
        }
        double cx = camPos[0], cy = camPos[1], cz = camPos[2];
        if (!Double.isFinite(cx) || !Double.isFinite(cy) || !Double.isFinite(cz)
                || !Double.isFinite(minX) || !Double.isFinite(minY) || !Double.isFinite(minZ)
                || !Double.isFinite(maxX) || !Double.isFinite(maxY) || !Double.isFinite(maxZ)) {
            return camPos;
        }
        double m = (Double.isFinite(margin) && margin > 0.0) ? margin : 0.0;
        
        double bx0 = Math.min(minX, maxX) - m, bx1 = Math.max(minX, maxX) + m;
        double by0 = Math.min(minY, maxY) - m, by1 = Math.max(minY, maxY) + m;
        double bz0 = Math.min(minZ, maxZ) - m, bz1 = Math.max(minZ, maxZ) + m;
        boolean inside = cx > bx0 && cx < bx1 && cy > by0 && cy < by1 && cz > bz0 && cz < bz1;
        if (!inside) {
            return camPos;
        }
        double centerX = (bx0 + bx1) * 0.5, centerY = (by0 + by1) * 0.5, centerZ = (bz0 + bz1) * 0.5;
        double dx = cx - centerX, dy = cy - centerY, dz = cz - centerZ;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (!Double.isFinite(len) || len < 1.0e-9) {
            dx = 0.0;
            dy = 1.0;   
            dz = 0.0;
            len = 1.0;
        }
        dx /= len;
        dy /= len;
        dz /= len;
        double t = Double.POSITIVE_INFINITY;
        if (dx > 1.0e-9) {
            t = Math.min(t, (bx1 - cx) / dx);
        } else if (dx < -1.0e-9) {
            t = Math.min(t, (bx0 - cx) / dx);
        }
        if (dy > 1.0e-9) {
            t = Math.min(t, (by1 - cy) / dy);
        } else if (dy < -1.0e-9) {
            t = Math.min(t, (by0 - cy) / dy);
        }
        if (dz > 1.0e-9) {
            t = Math.min(t, (bz1 - cz) / dz);
        } else if (dz < -1.0e-9) {
            t = Math.min(t, (bz0 - cz) / dz);
        }
        final double eps = 1.0e-3;
        double px = cx, py = cy, pz = cz;
        if (Double.isFinite(t) && t > 0.0) {
            px = cx + dx * (t + eps);
            py = cy + dy * (t + eps);
            pz = cz + dz * (t + eps);
        }
        
        if (px > bx0 && px < bx1 && py > by0 && py < by1 && pz > bz0 && pz < bz1) {
            double dX = Math.min(px - bx0, bx1 - px);
            double dY = Math.min(py - by0, by1 - py);
            double dZ = Math.min(pz - bz0, bz1 - pz);
            if (dX <= dY && dX <= dZ) {
                px = (px - bx0 <= bx1 - px) ? bx0 - eps : bx1 + eps;
            } else if (dY <= dZ) {
                py = (py - by0 <= by1 - py) ? by0 - eps : by1 + eps;
            } else {
                pz = (pz - bz0 <= bz1 - pz) ? bz0 - eps : bz1 + eps;
            }
        }
        if (!Double.isFinite(px) || !Double.isFinite(py) || !Double.isFinite(pz)) {
            return camPos;
        }
        return new double[]{px, py, pz};
    }

    

    






















    public static double smoothLimitedAngle(double prevDeg, double targetDeg, double tauSec,
                                            double dtSec, double maxRateDegPerSec,
                                            boolean shortestArc) {
        if (!Double.isFinite(targetDeg)) {
            return prevDeg;
        }
        if (!Double.isFinite(prevDeg)) {
            return targetDeg;   
        }
        if (!Double.isFinite(dtSec) || dtSec <= 0.0) {
            return prevDeg;
        }
        double delta = shortestArc ? wrapDeg(targetDeg - prevDeg) : (targetDeg - prevDeg);
        
        double step = delta;
        if (Double.isFinite(tauSec) && tauSec > 0.0) {
            step = delta * (1.0 - Math.exp(-dtSec / tauSec));
        }
        
        if (Double.isFinite(maxRateDegPerSec) && maxRateDegPerSec > 0.0) {
            double maxStep = maxRateDegPerSec * dtSec;
            step = Math.max(-maxStep, Math.min(maxStep, step));
        }
        double out = prevDeg + step;
        out = shortestArc ? wrapDeg(out) : out;
        return Double.isFinite(out) ? out : prevDeg;
    }

    

    







    public static double[] occlusionSamplePoints(double pivotX, double pivotY, double pivotZ,
                                                 double camX, double camY, double camZ,
                                                 double radius) {
        double[] out = new double[8 * 6];
        if (!fillOcclusionSamplePoints(pivotX, pivotY, pivotZ, camX, camY, camZ, radius, out)) {
            return null;
        }
        return out;
    }

    









    public static boolean fillOcclusionSamplePoints(double pivotX, double pivotY, double pivotZ,
                                                    double camX, double camY, double camZ,
                                                    double radius, double[] out) {
        if (!Double.isFinite(pivotX) || !Double.isFinite(pivotY) || !Double.isFinite(pivotZ)
                || !Double.isFinite(camX) || !Double.isFinite(camY) || !Double.isFinite(camZ)
                || !Double.isFinite(radius) || radius < 0.0
                || out == null || out.length < 8 * 6) {
            return false;
        }
        int k = 0;
        for (int i = 0; i < 8; i++) {
            double ox = ((i & 1) != 0 ? 1.0 : -1.0) * radius;
            double oy = ((i & 2) != 0 ? 1.0 : -1.0) * radius;
            double oz = ((i & 4) != 0 ? 1.0 : -1.0) * radius;
            out[k++] = pivotX + ox;
            out[k++] = pivotY + oy;
            out[k++] = pivotZ + oz;
            out[k++] = camX + ox;
            out[k++] = camY + oy;
            out[k++] = camZ + oz;
        }
        return true;
    }

    









    public static double allowedDistance(double desiredDistance, double[] hitDistances) {
        if (!Double.isFinite(desiredDistance)) {
            return Double.NaN;
        }
        double allowed = desiredDistance;
        if (hitDistances != null) {
            for (double d : hitDistances) {
                if (Double.isFinite(d) && d >= 0.0) {
                    allowed = Math.min(allowed, d - COLLISION_MARGIN);
                }
            }
        }
        allowed = Math.min(allowed, desiredDistance);
        return Math.max(MIN_DISTANCE, allowed);
    }

    

    
    private static double alpha(double k, double dt) {
        if (!Double.isFinite(k) || !Double.isFinite(dt) || dt <= 0.0) {
            return 0.0;
        }
        return 1.0 - Math.exp(-k * dt);
    }

    









    public static double easeDistance(double current, double target, double dt) {
        if (!Double.isFinite(current)) {
            return target;
        }
        if (!Double.isFinite(target)) {
            return current;
        }
        if (target <= current) {
            
            return current + (target - current) * alpha(DIST_CONTRACT_K, dt);
        }
        if (target - current <= DIST_HYSTERESIS) {
            return current;
        }
        return current + (target - current) * alpha(DIST_RELEASE_K, dt);
    }

    






    public static double easeLift(double current, double target, double dt) {
        if (!Double.isFinite(current)) {
            return target;
        }
        if (!Double.isFinite(target)) {
            return current;
        }
        if (target >= current) {
            
            return current + (target - current) * alpha(LIFT_CONTRACT_K, dt);
        }
        if (current - target <= LIFT_HYSTERESIS) {
            return current;
        }
        return current + (target - current) * alpha(LIFT_RELEASE_K, dt);
    }

    

    private static long lastFrameNanos = 0L;
    private static double frameDt = 1.0 / 60.0;

    private static double smoothYaw = 0.0;
    private static double smoothPitch = 0.0;
    private static double smoothDist = Double.NaN;
    private static double smoothLift = Double.NaN;

    private static boolean smoothInit = false;

    








    public static void beginFrame() {
        long now = System.nanoTime();
        double dt = lastFrameNanos == 0L ? 1.0 / 60.0 : (now - lastFrameNanos) / 1.0e9;
        lastFrameNanos = now;
        if (!Double.isFinite(dt) || dt < MIN_DT) {
            dt = MIN_DT;
        } else if (dt > MAX_DT) {
            dt = MAX_DT;
        }
        frameDt = dt;
    }

    
    public static double frameDt() {
        return frameDt;
    }

    
    public static void resetSmoothing() {
        lastFrameNanos = 0L;
        smoothInit = false;
        smoothDist = Double.NaN;
        smoothLift = Double.NaN;
        frameDt = 1.0 / 60.0;
    }

    
    public static double smoothDistance(double target) {
        if (!Double.isFinite(target)) {
            return Double.isFinite(smoothDist) ? smoothDist : DEFAULT_DISTANCE;
        }
        if (!smoothInit || !Double.isFinite(smoothDist)) {
            smoothDist = target;
            return target;
        }
        smoothDist = easeDistance(smoothDist, target, frameDt);
        return smoothDist;
    }

    
    public static double smoothLift(double target) {
        if (!Double.isFinite(target)) {
            return Double.isFinite(smoothLift) ? smoothLift : 0.0;
        }
        if (!smoothInit || !Double.isFinite(smoothLift)) {
            smoothLift = target;
            return target;
        }
        smoothLift = easeLift(smoothLift, target, frameDt);
        return smoothLift;
    }

    
    public static double smoothAngleDeg(double target, boolean yawAxis) {
        if (!Double.isFinite(target)) {
            return yawAxis ? smoothYaw : smoothPitch;
        }
        if (!smoothInit) {
            if (yawAxis) {
                smoothYaw = target;
            } else {
                smoothPitch = target;
            }
            return target;
        }
        double a = alpha(ANG_K, frameDt);
        if (yawAxis) {
            smoothYaw = wrapDeg(smoothYaw + wrapDeg(target - smoothYaw) * a);
            return smoothYaw;
        }
        smoothPitch += (target - smoothPitch) * a;
        return smoothPitch;
    }

    
    public static void markSmoothInitialized() {
        smoothInit = true;
    }

    

    
    public static double wrapDeg(double deg) {
        double d = deg % 360.0;
        if (d <= -180.0) {
            d += 360.0;
        } else if (d > 180.0) {
            d -= 360.0;
        }
        return d;
    }

    

    private static long lastGeomLogAt = 0L;
    private static double lastGeomDist = -1.0;

    
    public static void logGeometry(double w, double h, double l, double dist, double height) {
        long now = System.currentTimeMillis();
        if (now - lastGeomLogAt < 2000L && Math.abs(dist - lastGeomDist) < 0.5) {
            return;
        }
        lastGeomLogAt = now;
        lastGeomDist = dist;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[镜头] 追击几何：包围盒 {}x{}x{} → 距离={} 抬高={}",
                String.format(java.util.Locale.ROOT, "%.1f", w),
                String.format(java.util.Locale.ROOT, "%.1f", h),
                String.format(java.util.Locale.ROOT, "%.1f", l),
                String.format(java.util.Locale.ROOT, "%.2f", dist),
                String.format(java.util.Locale.ROOT, "%.2f", height));
    }
}
