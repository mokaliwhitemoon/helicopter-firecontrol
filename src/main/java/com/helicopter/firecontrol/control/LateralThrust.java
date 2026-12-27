package com.helicopter.firecontrol.control;

















































public final class LateralThrust {

    
    public static final double FULL = 1.0;

    
    public static final double STOP = 0.0;

    





    public static final double ACCEL_SECONDS = 0.6;

    





    public static final double DECEL_SECONDS = 0.8;

    
    public static final double INPUT_DEADZONE = 0.08;

    private LateralThrust() {
    }

    





    public static double targetFor(double lateralInput) {
        if (!Double.isFinite(lateralInput)) {
            return STOP;
        }
        double l = Math.max(-1.0, Math.min(1.0, lateralInput));
        if (Math.abs(l) < INPUT_DEADZONE) {
            return STOP;
        }
        return l;
    }

    







    public static double approach(double current, double target, double dtSeconds) {
        if (!Double.isFinite(current)) {
            return STOP;
        }
        double c = clamp(current);
        double t = clamp(target);
        if (!Double.isFinite(dtSeconds) || dtSeconds <= 0.0) {
            return c;
        }
        double diff = t - c;
        if (Math.abs(diff) < 1.0e-6) {
            return t;
        }

        
        
        boolean accelerating = Math.abs(t) > Math.abs(c);
        double seconds = accelerating ? ACCEL_SECONDS : DECEL_SECONDS;
        double maxStep = dtSeconds / Math.max(0.01, seconds);

        if (Math.abs(diff) <= maxStep) {
            return t;
        }
        return clamp(c + Math.signum(diff) * maxStep);
    }

    




    public static boolean isIdle(double coefficient) {
        return Math.abs(coefficient) < 0.01;
    }

    private static double clamp(double v) {
        if (!Double.isFinite(v)) {
            return STOP;
        }
        return Math.max(-1.0, Math.min(1.0, v));
    }
}
