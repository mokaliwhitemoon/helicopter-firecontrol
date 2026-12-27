package com.helicopter.firecontrol.control;























































public final class InputShaper {

    
    public static final double DEFAULT_RISE_SEC = 1.0;

    
    public static final double DEFAULT_RETURN_SEC = 0.5;

    
    public static final double DEFAULT_DEADZONE = 0.05;

    
    public static final double DEFAULT_THROTTLE_SLEW_PER_SEC = 0.6;

    private InputShaper() {
    }

    









    public static double deadzone(double x, double dz) {
        if (!Double.isFinite(x)) {
            return 0.0;
        }
        double d = (Double.isFinite(dz) && dz > 0.0) ? dz : 0.0;
        return Math.abs(x) < d ? 0.0 : x;
    }

    



















    public static double shape(double current, double target, double dt,
                               double riseSec, double returnSec) {
        
        if (!Double.isFinite(riseSec) || !Double.isFinite(returnSec)
                || riseSec <= 0.0 || returnSec <= 0.0) {
            return target;
        }
        
        if (!Double.isFinite(target)) {
            return Double.isFinite(current) ? current : 0.0;
        }
        if (!Double.isFinite(current)) {
            return target;
        }
        
        if (!Double.isFinite(dt) || dt <= 0.0) {
            return current;
        }

        final double magT = Math.abs(target);
        final double magC = Math.abs(current);
        final double sign = target >= 0.0 ? 1.0 : -1.0;

        
        boolean sameSign = current == 0.0
                || (current > 0.0 && target > 0.0)
                || (current < 0.0 && target < 0.0);
        if (!sameSign) {
            double u = Math.max(0.0, invSmoothstep(magC) - dt / returnSec);
            if (u <= 0.0) {
                return 0.0;   
            }
            return Math.copySign(smoothstep(u), current);
        }

        if (magT == magC) {
            
            return target;
        }

        double uT = invSmoothstep(magT);
        double uC = invSmoothstep(magC);
        double uNext;
        if (magT > magC) {
            uNext = Math.min(uT, uC + dt / riseSec);          
        } else {
            uNext = Math.max(uT, uC - dt / returnSec);        
        }
        if (uNext == uT) {
            return target;   
        }
        return sign * smoothstep(uNext);
    }

    











    public static double throttleShape(double current, double target, double dt,
                                       double slewPerSec) {
        if (!Double.isFinite(target)) {
            return Double.isFinite(current) ? current : 0.0;
        }
        if (!Double.isFinite(current)) {
            return target;
        }
        if (!Double.isFinite(dt) || dt <= 0.0
                || !Double.isFinite(slewPerSec) || slewPerSec <= 0.0) {
            return target;
        }
        double maxStep = slewPerSec * dt;
        if (!Double.isFinite(maxStep) || maxStep <= 0.0) {
            return target;
        }
        double delta = target - current;
        if (Math.abs(delta) <= maxStep) {
            return target;
        }
        return current + Math.copySign(maxStep, delta);
    }

    
    
    

    
    static double smoothstep(double u) {
        double t = Math.max(0.0, Math.min(1.0, u));
        return t * t * (3.0 - 2.0 * t);
    }

    





    static double invSmoothstep(double x) {
        if (!(x > 0.0)) {
            return 0.0;
        }
        if (x >= 1.0) {
            return 1.0;
        }
        double lo = 0.0;
        double hi = 1.0;
        for (int i = 0; i < 60; i++) {
            double mid = (lo + hi) * 0.5;
            if (smoothstep(mid) < x) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return (lo + hi) * 0.5;
    }
}
