package com.helicopter.firecontrol.control;



































public final class EnvelopeLimiter {

    private EnvelopeLimiter() {
    }

    
    
    public static final double MAX_CLIMB_MPS = 2.5;
    
    public static final double MAX_DESCENT_MPS = 4.0;
    
    public static final double MIN_DESCENT_MPS = 2.0;
    
    public static final double MAX_DESCENT_HIGH_MPS = 4.0;
    
    public static final double VY_DEADBAND_MPS = 0.25;
    
    public static final double VY_GAIN = 0.12;
    
    public static final double VY_STEP_MAX = 0.015;
    
    public static final double VY_CORR_MAX = 0.35;
    




    public static final double VY_CORR_FLOOR_FRACTION = 0.5;
    public static final double VY_CORR_FLOOR_MIN_CMD = 0.05;
    
    public static final double VY_I_GAIN = 0.10;
    
    public static final double VY_RATE_DAMP = 0.02;
    
    public static final double VY_HOLD_NEAR = 0.003;
    
    public static final double VY_HOLD_FAR = 0.02;
    
    public static final double VY_RATE_CLAMP = 80.0;

    
    






    public static final double PITCH_DOWN_MAX_DEG = 40.0;
    public static final double PITCH_UP_MAX_DEG = 30.0;
    public static final double ROLL_MAX_DEG = 50.0;
    
    public static final double TILT_MAX_DEG = PITCH_DOWN_MAX_DEG;
    
    public static final double TILT_SLEW_UP_DPS = 30.0;   
    
    public static final double TILT_SLEW_DOWN_DPS = 45.0;
    




    public static final double HORIZ_MAX_MPS = 30.0;
    
    public static final double HORIZ_MARGIN_MPS = 4.0;
    
    public static final double HORIZ_ALPHA_MIN = 0.25;

    

    
    public static final class Vertical {
        public double collective = 0.0;
        public double corr = 0.0;
        public boolean active = false;
        public double vy = Double.NaN;
        public double excess = 0.0;   
        
        public double descentLimitMps = MAX_DESCENT_MPS;
    }

    
    public static final class Tilt {
        public double pitch = 0.0;
        public double roll = 0.0;
        public boolean active = false;
        public double alpha = 1.0;    
        public double vh = Double.NaN;
        public boolean clamped = false;   
        public boolean slewLimited = false;
    }

    private static double approach(double cur, double target, double maxStep) {
        double d = target - cur;
        if (Math.abs(d) <= maxStep) {
            return target;
        }
        return cur + Math.signum(d) * maxStep;
    }

    




    public static double descentLimitForHorSpeed(double horSpeedMps) {
        return WtHeliProfile.gameDescentLimitForHorSpeed(horSpeedMps);
    }

    






    public static Vertical stepVertical(double collectiveCmd, double vyMps, double prevCorr) {
        return stepVertical(collectiveCmd, vyMps, prevCorr, MAX_DESCENT_MPS);
    }

    




    public static Vertical stepVertical(double collectiveCmd, double vyMps, double prevCorr, double descentLimitMps) {
        Vertical out = new Vertical();
        double cmd = Double.isFinite(collectiveCmd) ? collectiveCmd : 0.0;
        double corr = Double.isFinite(prevCorr) ? prevCorr : 0.0;
        double descLimit = (Double.isFinite(descentLimitMps) && descentLimitMps > 0.0)
                ? Math.min(MAX_DESCENT_HIGH_MPS, Math.max(MIN_DESCENT_MPS, descentLimitMps))
                : MAX_DESCENT_MPS;
        out.descentLimitMps = descLimit;
        out.vy = vyMps;
        
        if (!Double.isFinite(vyMps)) {
            out.corr = 0.0;
            out.collective = cmd;
            out.active = false;
            return out;
        }
        double desired = 0.0;
        double excess = 0.0;
        if (Double.isFinite(vyMps)) {
            double up = vyMps - MAX_CLIMB_MPS;
            double down = -descLimit - vyMps;
            if (up > VY_DEADBAND_MPS) {
                excess = up;
                desired = -VY_GAIN * (up - VY_DEADBAND_MPS * 0.0);   
            } else if (down > VY_DEADBAND_MPS) {
                excess = -down;
                desired = +VY_GAIN * (down);                        
            }
        }
        out.excess = excess;
        if (desired != 0.0) {
            desired = Math.max(-VY_CORR_MAX, Math.min(VY_CORR_MAX, desired));
            corr = approach(corr, desired, VY_STEP_MAX);
        } else {
            corr = approach(corr, 0.0, VY_STEP_MAX);
        }
        out.corr = corr;
        
        out.collective = applyVerticalCollective(cmd, corr);
        out.active = Math.abs(corr) > 1.0e-3 || Math.abs(excess) > 1.0e-6;
        return out;
    }

    











    public static Vertical stepVertical(double collectiveCmd, double vyMps, double prevCorr,
                                        double descentLimitMps, double prevVyMps, double dtSec) {
        Vertical out = new Vertical();
        double cmd = Double.isFinite(collectiveCmd) ? collectiveCmd : 0.0;
        double corr = Double.isFinite(prevCorr) ? prevCorr : 0.0;
        double descLimit = (Double.isFinite(descentLimitMps) && descentLimitMps > 0.0)
                ? Math.min(MAX_DESCENT_HIGH_MPS, Math.max(MIN_DESCENT_MPS, descentLimitMps))
                : MAX_DESCENT_MPS;
        out.descentLimitMps = descLimit;
        out.vy = vyMps;
        if (!Double.isFinite(vyMps)) {
            out.corr = 0.0;
            out.collective = cmd;
            out.active = false;
            return out;
        }
        double dt = (Double.isFinite(dtSec) && dtSec > 1.0e-4)
                ? Math.max(0.02, Math.min(0.2, dtSec)) : 0.05;
        double vyRate = 0.0;
        if (Double.isFinite(prevVyMps)) {
            double rawRate = (vyMps - prevVyMps) / dt;
            if (Double.isFinite(rawRate)) {
                vyRate = Math.max(-VY_RATE_CLAMP, Math.min(VY_RATE_CLAMP, rawRate));
            }
        }
        double up = vyMps - MAX_CLIMB_MPS;
        double down = -descLimit - vyMps;
        double desiredRate = 0.0;
        double excess = 0.0;
        if (up > VY_DEADBAND_MPS) {
            excess = up;
            
            desiredRate = Math.min(0.0, -VY_I_GAIN * up - VY_RATE_DAMP * vyRate);
        } else if (down > VY_DEADBAND_MPS) {
            excess = -down;
            
            desiredRate = Math.max(0.0, VY_I_GAIN * down - VY_RATE_DAMP * vyRate);
        }
        out.excess = excess;
        if (desiredRate != 0.0) {
            double delta = desiredRate * dt;
            delta = Math.max(-VY_STEP_MAX, Math.min(VY_STEP_MAX, delta));
            corr = Math.max(-VY_CORR_MAX, Math.min(VY_CORR_MAX, corr + delta));
        } else {
            boolean nearLimit;
            if (corr < 0.0) {
                nearLimit = vyMps > (MAX_CLIMB_MPS - 1.0);
            } else if (corr > 0.0) {
                nearLimit = vyMps < -(descLimit - 1.0);
            } else {
                nearLimit = false;
            }
            corr = approach(corr, 0.0, nearLimit ? VY_HOLD_NEAR : VY_HOLD_FAR);
        }
        out.corr = corr;
        out.collective = applyVerticalCollective(cmd, corr);
        out.active = Math.abs(corr) > 1.0e-3 || Math.abs(excess) > 1.0e-6;
        return out;
    }

    



    private static double applyVerticalCollective(double cmd, double corr) {
        if (corr == 0.0) {
            return cmd;
        }
        double floor = cmd > VY_CORR_FLOOR_MIN_CMD ? cmd * VY_CORR_FLOOR_FRACTION : 0.0;
        return Math.max(floor, Math.min(1.0, cmd + corr));
    }

    












    public static Tilt stepTilt(double pitchDeg, double rollDeg,
                                double noseX, double noseZ,
                                double vxMps, double vzMps,
                                double prevPitchDeg, double prevRollDeg,
                                double dtSec) {
        Tilt out = new Tilt();
        double p = Double.isFinite(pitchDeg) ? pitchDeg : 0.0;
        double r = Double.isFinite(rollDeg) ? rollDeg : 0.0;
        double dt = (Double.isFinite(dtSec) && dtSec > 1.0e-4) ? dtSec : 0.05;

        
        double p0 = p;
        double r0 = r;
        p = Math.max(-PITCH_UP_MAX_DEG, Math.min(PITCH_DOWN_MAX_DEG, p));
        r = Math.max(-ROLL_MAX_DEG, Math.min(ROLL_MAX_DEG, r));
        out.clamped = (p != p0) || (r != r0);

        
        double vh = Double.NaN;
        double alpha = 1.0;
        if (Double.isFinite(vxMps) && Double.isFinite(vzMps)) {
            vh = Math.hypot(vxMps, vzMps);
            out.vh = vh;
            if (vh > HORIZ_MAX_MPS) {
                double nx = noseX, nz = noseZ;
                double nm = Math.hypot(nx, nz);
                if (nm > 1.0e-6) {
                    nx /= nm;
                    nz /= nm;
                    
                    double rx = -nz, rz = nx;
                    double pr = Math.toRadians(p);
                    double rr = Math.toRadians(r);
                    
                    double ax = nx * Math.sin(pr) + rx * Math.sin(rr);
                    double az = nz * Math.sin(pr) + rz * Math.sin(rr);
                    double along = ax * vxMps + az * vzMps;
                    if (along > 0.0) {
                        
                        alpha = 1.0 - (1.0 - HORIZ_ALPHA_MIN)
                                * (vh - HORIZ_MAX_MPS) / HORIZ_MARGIN_MPS;
                        alpha = Math.max(HORIZ_ALPHA_MIN, Math.min(1.0, alpha));
                        
                        
                        
                        if (p <= 0.0) {
                            p *= alpha;
                        }
                    }
                    
                }
            }
        }
        out.alpha = alpha;

        
        double prevP = Double.isFinite(prevPitchDeg) ? prevPitchDeg : 0.0;
        double prevR = Double.isFinite(prevRollDeg) ? prevRollDeg : 0.0;
        double prevMag = Math.hypot(prevP, prevR);
        double newMag = Math.hypot(p, r);
        double maxStep = (newMag > prevMag ? TILT_SLEW_UP_DPS : TILT_SLEW_DOWN_DPS) * dt;
        double dp = p - prevP;
        double dr = r - prevR;
        double dm = Math.hypot(dp, dr);
        if (dm > maxStep && dm > 1.0e-9) {
            double s = maxStep / dm;
            p = prevP + dp * s;
            r = prevR + dr * s;
            out.slewLimited = true;
        }
        out.pitch = p;
        out.roll = r;
        out.active = out.clamped || alpha < 0.999 || out.slewLimited
                || (Double.isFinite(vh) && vh > HORIZ_MAX_MPS);
        return out;
    }
}
