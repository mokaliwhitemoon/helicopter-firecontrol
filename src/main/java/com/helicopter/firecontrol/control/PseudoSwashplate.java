package com.helicopter.firecontrol.control;











































































public final class PseudoSwashplate {

    
















    public static final double DEFAULT_KP = 300.0;

    






    public static final double DEFAULT_KD = 30.0;

    





    public static final double DEFAULT_TAU_MAX = 120.0;

    
    public static final double DEFAULT_GAIN_PER_KG = 2.8;

    





    public static final double DAMPING_RATIO_KP_OVER_KD = 10.0;

    
    public static final double DEFAULT_BODY_LEVEL_TILT_DEG = 8.0;

    
    public static final int DEFAULT_FAIL_LIMIT = 60;

    
    private static final double[] WORLD_UP = {0.0, 1.0, 0.0};

    
    private static final double EPS = 1.0e-9;

    
    public static final double ZERO_TORQUE_EPS = 1.0e-12;

    
    private double kp = DEFAULT_KP;
    private double kd = DEFAULT_KD;
    private double tauMax = DEFAULT_TAU_MAX;
    private double bodyLevelTiltDeg = DEFAULT_BODY_LEVEL_TILT_DEG;
    private int failLimit = DEFAULT_FAIL_LIMIT;

    
    private boolean massScaled;
    
    private double scaledMassKg;
    
    private double scaledGainPerKg;

    
    private int consecutiveFailures;
    private int totalRejects;
    private boolean latched;

    
    public static final class Result {

        
        public final double[] torqueWorld = new double[3];

        
        public final double[] torqueLocal = new double[3];

        
        public final boolean wantApply;

        
        public final int failStreak;

        
        public final boolean latched;

        
        public final boolean justLatched;

        
        public final double desiredTiltDeg;

        
        public final double actualTiltDeg;

        
        public final double errorDeg;

        
        public final String reason;

        private Result(double[] torqueWorld, double[] torqueLocal, boolean wantApply,
                       int failStreak, boolean latched, boolean justLatched,
                       double desiredTiltDeg, double actualTiltDeg, double errorDeg,
                       String reason) {
            if (torqueWorld != null) {
                this.torqueWorld[0] = torqueWorld[0];
                this.torqueWorld[1] = torqueWorld[1];
                this.torqueWorld[2] = torqueWorld[2];
            }
            if (torqueLocal != null) {
                this.torqueLocal[0] = torqueLocal[0];
                this.torqueLocal[1] = torqueLocal[1];
                this.torqueLocal[2] = torqueLocal[2];
            }
            this.wantApply = wantApply;
            this.failStreak = failStreak;
            this.latched = latched;
            this.justLatched = justLatched;
            this.desiredTiltDeg = desiredTiltDeg;
            this.actualTiltDeg = actualTiltDeg;
            this.errorDeg = errorDeg;
            this.reason = reason;
        }

        
        public double torqueMagnitude() {
            return Math.sqrt(torqueWorld[0] * torqueWorld[0]
                    + torqueWorld[1] * torqueWorld[1]
                    + torqueWorld[2] * torqueWorld[2]);
        }

        
        public boolean ok() {
            return reason == null;
        }
    }

    public PseudoSwashplate() {
        
    }

    






    public PseudoSwashplate(double kp, double kd, double tauMax,
                            double bodyLevelTiltDeg, int failLimit) {
        configure(kp, kd, tauMax, bodyLevelTiltDeg);
        this.failLimit = Math.max(0, failLimit);
    }

    




    public void configure(double kp, double kd, double tauMax, double bodyLevelTiltDeg) {
        this.massScaled = false;
        this.scaledMassKg = 0.0;
        this.scaledGainPerKg = 0.0;
        applyFixedGains(kp, kd, tauMax, bodyLevelTiltDeg);
    }

    













    public void configureScaled(double kp, double kd, double tauMax, double bodyLevelTiltDeg,
                                double massKg, double gainPerKg) {
        boolean usable = Double.isFinite(massKg) && massKg > 0.0
                && Double.isFinite(gainPerKg) && gainPerKg > 0.0;
        if (!usable) {
            configure(kp, kd, tauMax, bodyLevelTiltDeg);
            return;
        }
        double kpEff = gainPerKg * massKg;
        double kdEff = kpEff / DAMPING_RATIO_KP_OVER_KD;
        this.massScaled = true;
        this.scaledMassKg = massKg;
        this.scaledGainPerKg = gainPerKg;
        applyFixedGains(kpEff, kdEff, tauMax, bodyLevelTiltDeg);
    }

    
    private void applyFixedGains(double kp, double kd, double tauMax, double bodyLevelTiltDeg) {
        this.kp = (Double.isFinite(kp) && kp >= 0.0) ? kp : DEFAULT_KP;
        this.kd = (Double.isFinite(kd) && kd >= 0.0) ? kd : DEFAULT_KD;
        this.tauMax = (Double.isFinite(tauMax) && tauMax > 0.0) ? tauMax : DEFAULT_TAU_MAX;
        this.bodyLevelTiltDeg = (Double.isFinite(bodyLevelTiltDeg) && bodyLevelTiltDeg >= 0.0)
                ? Math.min(45.0, bodyLevelTiltDeg) : DEFAULT_BODY_LEVEL_TILT_DEG;
    }

    
    public void setFailLimit(int failLimit) {
        this.failLimit = Math.max(0, failLimit);
    }

    public double kp() {
        return kp;
    }

    public double kd() {
        return kd;
    }

    public double tauMax() {
        return tauMax;
    }

    public double bodyLevelTiltDeg() {
        return bodyLevelTiltDeg;
    }

    
    public boolean isMassScaled() {
        return massScaled;
    }

    
    public double scaledMassKg() {
        return scaledMassKg;
    }

    
    public double scaledGainPerKg() {
        return scaledGainPerKg;
    }

    











    public static double[] clampTiltUp(double[] up, double maxTiltDeg) {
        if (up == null || up.length < 3
                || !Double.isFinite(up[0]) || !Double.isFinite(up[1])
                || !Double.isFinite(up[2])) {
            return null;
        }
        double len = Math.sqrt(up[0] * up[0] + up[1] * up[1] + up[2] * up[2]);
        if (!Double.isFinite(len) || len < EPS) {
            return null;
        }
        double ux = up[0] / len;
        double uy = up[1] / len;
        double uz = up[2] / len;
        double maxRad = Math.toRadians(Math.max(0.0, Double.isFinite(maxTiltDeg) ? maxTiltDeg : 0.0));
        double tiltCos = Math.max(-1.0, Math.min(1.0, uy));          
        double tiltRad = Math.acos(tiltCos);
        if (!Double.isFinite(tiltRad) || tiltRad <= maxRad + 1.0e-12) {
            return new double[]{ux, uy, uz};                        
        }
        
        double hx = ux;
        double hy = uy - tiltCos;                                   
        double hz = uz;
        double hlen = Math.sqrt(hx * hx + hy * hy + hz * hz);
        if (!Double.isFinite(hlen) || hlen < EPS) {
            return new double[]{0.0, 1.0, 0.0};                     
        }
        hx /= hlen;
        hy /= hlen;
        hz /= hlen;
        double sm = Math.sin(maxRad);
        double cm = Math.cos(maxRad);
        double x = hx * sm;
        double y = cm + hy * sm;
        double z = hz * sm;
        double nlen = Math.sqrt(x * x + y * y + z * z);
        if (!Double.isFinite(nlen) || nlen < EPS) {
            return null;
        }
        return new double[]{x / nlen, y / nlen, z / nlen};
    }

    












    public static double disturbanceTorqueNm(double liftN, double armM, double tiltDeg) {
        if (!Double.isFinite(liftN) || !Double.isFinite(armM) || !Double.isFinite(tiltDeg)) {
            return Double.NaN;
        }
        return Math.abs(liftN) * Math.abs(armM) * Math.abs(Math.sin(Math.toRadians(tiltDeg)));
    }

    







    public static double counterToDisturbanceRatio(double impulseNms,
                                                   double disturbanceNm, double dtSec) {
        if (!Double.isFinite(impulseNms) || !Double.isFinite(disturbanceNm)
                || !Double.isFinite(dtSec) || dtSec <= 0.0
                || !(disturbanceNm > 0.0)) {
            return Double.NaN;
        }
        return (impulseNms / dtSec) / disturbanceNm;
    }

    





    public static double requiredImpulseFor8Deg(double massKg, double gravity, double radiusM,
                                                double dtSec) {
        if (!Double.isFinite(massKg) || !Double.isFinite(gravity)
                || !Double.isFinite(radiusM) || !Double.isFinite(dtSec)) {
            return Double.NaN;
        }
        return massKg * gravity * radiusM * Math.sin(Math.toRadians(DEFAULT_BODY_LEVEL_TILT_DEG))
                * dtSec;
    }

    public boolean isLatched() {
        return latched;
    }

    public int failStreak() {
        return consecutiveFailures;
    }

    public int totalRejects() {
        return totalRejects;
    }

    
    public void reset() {
        consecutiveFailures = 0;
        latched = false;
    }

    






    public static boolean shouldRun(boolean enabled, boolean isPilot,
                                    boolean forceChannelOn, boolean hasManeuverCommand) {
        return enabled && isPilot && !forceChannelOn && hasManeuverCommand;
    }

    










    public double[] targetUp(double forwardInput, double lateralInput,
                             double noseX, double noseZ) {
        double f = clampUnit(forwardInput);
        double l = clampUnit(lateralInput);
        return TiltLead.upTiltedInFrame(f * bodyLevelTiltDeg, l * bodyLevelTiltDeg,
                noseX, noseZ);
    }

    










    public Result step(double qx, double qy, double qz, double qw,
                       double upX, double upY, double upZ,
                       double wx, double wy, double wz,
                       double dt) {
        
        if (latched) {
            return lockedResult("已自锁");
        }
        try {
            
            if (!Double.isFinite(qx) || !Double.isFinite(qy) || !Double.isFinite(qz)
                    || !Double.isFinite(qw)) {
                return fail("四元数含 NaN/Inf");
            }
            if (!Double.isFinite(upX) || !Double.isFinite(upY) || !Double.isFinite(upZ)) {
                return fail("目标 up 含 NaN/Inf");
            }
            if (!Double.isFinite(wx) || !Double.isFinite(wy) || !Double.isFinite(wz)) {
                return fail("角速度含 NaN/Inf");
            }
            if (!Double.isFinite(dt) || dt <= 0.0) {
                return fail("dt 非法");
            }

            
            double qn = Math.sqrt(qx * qx + qy * qy + qz * qz + qw * qw);
            if (!Double.isFinite(qn) || qn < EPS) {
                return fail("四元数退化");
            }
            qx /= qn;
            qy /= qn;
            qz /= qn;
            qw /= qn;

            
            double[] up = rotate(WORLD_UP, qx, qy, qz, qw);
            if (up == null) {
                return fail("机身 up 退化");
            }

            
            double ul = Math.sqrt(upX * upX + upY * upY + upZ * upZ);
            if (!Double.isFinite(ul) || ul < EPS) {
                return fail("目标 up 退化");
            }
            upX /= ul;
            upY /= ul;
            upZ /= ul;

            double desiredTilt = TiltLead.tiltFromUpDeg(new double[]{upX, upY, upZ});
            double actualTilt = TiltLead.tiltFromUpDeg(up);
            if (!Double.isFinite(desiredTilt) || !Double.isFinite(actualTilt)) {
                return fail("倾角不可读");
            }

            
            double dot = up[0] * upX + up[1] * upY + up[2] * upZ;
            dot = Math.max(-1.0, Math.min(1.0, dot));
            double angle = Math.acos(dot);                    
            double cx = up[1] * upZ - up[2] * upY;            
            double cy = up[2] * upX - up[0] * upZ;
            double cz = up[0] * upY - up[1] * upX;
            double cl = Math.sqrt(cx * cx + cy * cy + cz * cz);   

            double ex;
            double ey;
            double ez;
            if (angle < 1.0e-9) {
                ex = 0.0;
                ey = 0.0;
                ez = 0.0;
            } else if (cl < 1.0e-9) {
                
                return fail("姿态误差 180°，旋转轴退化");
            } else {
                double k = angle / cl;
                ex = cx * k;
                ey = cy * k;
                ez = cz * k;
            }
            if (!Double.isFinite(ex) || !Double.isFinite(ey) || !Double.isFinite(ez)) {
                return fail("轴角误差含 NaN/Inf");
            }

            
            double twx = kp * ex - kd * wx;
            double twy = kp * ey - kd * wy;
            double twz = kp * ez - kd * wz;
            if (!Double.isFinite(twx) || !Double.isFinite(twy) || !Double.isFinite(twz)) {
                return fail("力矩含 NaN/Inf");
            }

            
            double mag = Math.sqrt(twx * twx + twy * twy + twz * twz);
            if (!Double.isFinite(mag)) {
                return fail("力矩幅值非有限");
            }
            if (mag > tauMax) {
                double s = tauMax / mag;
                twx *= s;
                twy *= s;
                twz *= s;
                mag = tauMax;
            }

            
            double[] local = rotate(new double[]{twx, twy, twz}, -qx, -qy, -qz, qw);
            if (local == null) {
                return fail("局部力矩变换退化");
            }

            
            consecutiveFailures = 0;
            boolean apply = mag > ZERO_TORQUE_EPS;
            return new Result(new double[]{twx, twy, twz}, local, apply,
                    0, false, false, desiredTilt, actualTilt,
                    Math.toDegrees(angle), null);
        } catch (Throwable t) {
            
            return fail("异常: " + t.getClass().getSimpleName());
        }
    }

    





    public Result reportExternalFailure(String reason) {
        if (latched) {
            return lockedResult("已自锁");
        }
        return fail(reason);
    }

    

    private Result lockedResult(String reason) {
        return new Result(null, null, false, consecutiveFailures, true, false,
                Double.NaN, Double.NaN, Double.NaN, reason);
    }

    private Result fail(String reason) {
        consecutiveFailures++;
        totalRejects++;
        boolean just = false;
        if (!latched && consecutiveFailures >= Math.max(1, failLimit)) {
            latched = true;
            just = true;
        }
        return new Result(null, null, false, consecutiveFailures, latched, just,
                Double.NaN, Double.NaN, Double.NaN, reason);
    }

    private static double clampUnit(double v) {
        if (!Double.isFinite(v)) {
            return 0.0;
        }
        return Math.max(-1.0, Math.min(1.0, v));
    }

    






    private static double[] rotate(double[] v, double qx, double qy, double qz, double qw) {
        if (v == null || v.length < 3) {
            return null;
        }
        if (!Double.isFinite(v[0]) || !Double.isFinite(v[1]) || !Double.isFinite(v[2])
                || !Double.isFinite(qx) || !Double.isFinite(qy) || !Double.isFinite(qz)
                || !Double.isFinite(qw)) {
            return null;
        }
        double qn = Math.sqrt(qx * qx + qy * qy + qz * qz + qw * qw);
        if (!Double.isFinite(qn) || qn < EPS) {
            return null;
        }
        qx /= qn;
        qy /= qn;
        qz /= qn;
        qw /= qn;

        double tx = 2.0 * (qy * v[2] - qz * v[1]);
        double ty = 2.0 * (qz * v[0] - qx * v[2]);
        double tz = 2.0 * (qx * v[1] - qy * v[0]);

        double rx = v[0] + qw * tx + (qy * tz - qz * ty);
        double ry = v[1] + qw * ty + (qz * tx - qx * tz);
        double rz = v[2] + qw * tz + (qx * ty - qy * tx);
        if (!Double.isFinite(rx) || !Double.isFinite(ry) || !Double.isFinite(rz)) {
            return null;
        }
        return new double[]{rx, ry, rz};
    }
}
