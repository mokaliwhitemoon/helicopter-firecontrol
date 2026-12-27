package com.helicopter.firecontrol.control;









public final class CoordinatedTurnAssist {

    
    public static final double MAX_DEG = 5.0;
    
    public static final double DEADZONE = 0.08;
    
    public static final double RISE_SEC = 0.30;
    
    public static final double RETURN_SEC = 0.20;
    
    public static final double MAX_RATE_DEG_PER_SEC = 20.0;

    private CoordinatedTurnAssist() {
    }

    
    public static boolean sameDirection(double lateralInput, double yawInput) {
        if (!Double.isFinite(lateralInput) || !Double.isFinite(yawInput)) {
            return false;
        }
        double lat = clampUnit(lateralInput);
        double yaw = clampUnit(yawInput);
        return Math.abs(lat) > DEADZONE && Math.abs(yaw) > DEADZONE && lat * yaw < 0.0;
    }

    



    public static double targetDeg(double lateralInput, double yawInput) {
        if (!Double.isFinite(lateralInput) || !Double.isFinite(yawInput)) {
            return 0.0;
        }
        double lat = clampUnit(lateralInput);
        double yaw = clampUnit(yawInput);
        if (Math.abs(lat) <= DEADZONE || Math.abs(yaw) <= DEADZONE || lat * yaw >= 0.0) {
            return 0.0;
        }
        double sLat = smoothstep(clamp01((Math.abs(lat) - DEADZONE) / (1.0 - DEADZONE)));
        double sYaw = smoothstep(clamp01((Math.abs(yaw) - DEADZONE) / (1.0 - DEADZONE)));
        return Math.signum(lat) * MAX_DEG * sLat * sYaw;
    }

    



    public static double step(double currentDeg, double targetDeg, double dtSec) {
        double cur = Double.isFinite(currentDeg) ? clamp(currentDeg, -MAX_DEG, MAX_DEG) : 0.0;
        double target = Double.isFinite(targetDeg) ? clamp(targetDeg, -MAX_DEG, MAX_DEG) : 0.0;
        if (!Double.isFinite(dtSec) || dtSec <= 0.0) {
            return cur;
        }
        double shapedNorm = InputShaper.shape(cur / MAX_DEG, target / MAX_DEG, dtSec, RISE_SEC, RETURN_SEC);
        double next = clamp(shapedNorm * MAX_DEG, -MAX_DEG, MAX_DEG);
        double maxStep = MAX_RATE_DEG_PER_SEC * dtSec;
        if (!Double.isFinite(maxStep) || maxStep <= 0.0) {
            return cur;
        }
        double delta = next - cur;
        if (Math.abs(delta) > maxStep) {
            next = cur + Math.copySign(maxStep, delta);
        }
        return clamp(next, -MAX_DEG, MAX_DEG);
    }

    private static double clampUnit(double v) {
        return clamp(v, -1.0, 1.0);
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static double clamp01(double v) {
        return v < 0.0 ? 0.0 : (v > 1.0 ? 1.0 : v);
    }

    private static double smoothstep(double u) {
        double t = clamp01(u);
        return t * t * (3.0 - 2.0 * t);
    }
}
