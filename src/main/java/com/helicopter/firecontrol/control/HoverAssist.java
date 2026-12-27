package com.helicopter.firecontrol.control;


















public final class HoverAssist {

    private HoverAssist() {
    }

    
    
    

    
    public static final class AltResult {
        public final double collective;   
        public final double altErrM;      
        public final boolean engaged;
        AltResult(double collective, double altErrM, boolean engaged) {
            this.collective = collective;
            this.altErrM = altErrM;
            this.engaged = engaged;
        }
    }

    











    public static AltResult altHold(double collective, double altTarget, double altNow,
                                    double vy, double dt, double kAlt, double kVy,
                                    double deadband) {
        if (!isFinite(collective) || !isFinite(altTarget) || !isFinite(altNow)
                || !isFinite(vy) || !isFinite(dt) || dt <= 0.0
                || !isFinite(kAlt) || !isFinite(kVy) || !isFinite(deadband)) {
            return new AltResult(collective, 0.0, false);
        }
        double err = altTarget - altNow;
        double errUsed = Math.abs(err) <= deadband ? 0.0 : err;
        double next = clamp01(collective + kAlt * errUsed * dt - kVy * vy * dt);
        return new AltResult(next, errUsed, true);
    }

    
    
    

    
    public static final class HeadingPid {

        
        public static final HeadingPid DEFAULT = new HeadingPid(0.006, 0.0008, 0.002, 0.6, 0.5);
        private final double kp, ki, kd, deadband;
        private final double integralLimit;
        private double integral = 0.0;
        private double prevErr = 0.0;
        private boolean first = true;

        public HeadingPid(double kp, double ki, double kd, double deadband, double integralLimit) {
            this.kp = kp;
            this.ki = ki;
            this.kd = kd;
            this.deadband = deadband;
            this.integralLimit = integralLimit;
        }

        




        public double step(double targetDeg, double currentDeg, double dt) {
            if (!isFinite(targetDeg) || !isFinite(currentDeg) || !isFinite(dt) || dt <= 0.0) {
                return 0.0;
            }
            double err = angleDiff(targetDeg, currentDeg);
            if (Math.abs(err) <= deadband) {
                
                prevErr = err;
                first = false;
                return 0.0;
            }
            if (Math.abs(err) < 30.0) {
                integral = clamp(integral + err * dt, -integralLimit, integralLimit);
            }
            double deriv = first ? 0.0 : (err - prevErr) / dt;
            first = false;
            prevErr = err;
            double out = kp * err + ki * integral + kd * deriv;
            return clamp(out, -1.0, 1.0);
        }

        public void reset() {
            integral = 0.0;
            prevErr = 0.0;
            first = true;
        }
    }

    
    public static double angleDiff(double targetDeg, double currentDeg) {
        return (targetDeg - currentDeg + 180.0) % 360.0 - 180.0;
    }

    
    
    

    
    public static final class PosResult {
        public final double forward;   
        public final double right;     
        public final boolean engaged;
        PosResult(double forward, double right, boolean engaged) {
            this.forward = forward; this.right = right; this.engaged = engaged;
        }
    }

    







    public static double[] toBodyFrame(double yawDeg, double dx, double dy) {
        double h = Math.toRadians(yawDeg);
        double fwd = Math.sin(h) * dx - Math.cos(h) * dy;
        double right = Math.cos(h) * dx + Math.sin(h) * dy;
        return new double[]{fwd, right};
    }

    












    public static PosResult posHold(double yawDeg, double dx, double dy, double dt,
                                    double kp, double kd, double prevFwd, double prevRight,
                                    double deadband, double maxTilt) {
        if (!isFinite(yawDeg) || !isFinite(dx) || !isFinite(dy) || !isFinite(dt) || dt <= 0.0) {
            return new PosResult(0.0, 0.0, false);
        }
        double[] body = toBodyFrame(yawDeg, dx, dy);
        double fwd = Math.abs(body[0]) < deadband ? 0.0 : body[0];
        double right = Math.abs(body[1]) < deadband ? 0.0 : body[1];
        double dFwd = isFinite(prevFwd) ? (fwd - prevFwd) / dt : 0.0;
        double dRight = isFinite(prevRight) ? (right - prevRight) / dt : 0.0;
        double f = clamp(kp * fwd + kd * dFwd, -maxTilt, maxTilt);
        double r = clamp(kp * right + kd * dRight, -maxTilt, maxTilt);
        return new PosResult(f, r, true);
    }

    
    
    

    private static boolean isFinite(double v) {
        return Double.isFinite(v);
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static double clamp01(double v) {
        return clamp(v, 0.0, 1.0);
    }
}
