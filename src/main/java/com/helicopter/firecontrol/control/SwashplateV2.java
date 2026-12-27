package com.helicopter.firecontrol.control;









































public final class SwashplateV2 {

    





    public static final double MAX_DISC_TILT_DEG = 30.0;

    






    public static final double MAX_HORIZONTAL_FORCE_RATIO = 0.50;

    
    public static final double DEFAULT_GAIN = 1.0;

    
    public static final int FAIL_LIMIT = 60;

    
    private static final double EPS = 1.0e-9;

    
    public static final double ZERO_FORCE_EPS = 1.0e-9;

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final double HORIZONTAL_CAP_MAX_PRESS = 0.40;

    
    public static final double HORIZONTAL_CAP_MIN_SOFTNESS = 0.01;

    











    public static double horizontalCapForceScale(double horizontalSpeedMps, boolean enabled,
                                                double capMps, double softness) {
        if (!enabled || !Double.isFinite(horizontalSpeedMps)) {
            return 1.0;
        }
        if (!Double.isFinite(capMps) || capMps <= 0.0) {
            return 1.0;
        }
        if (horizontalSpeedMps <= capMps) {
            return 1.0;                                  
        }
        double excess = (horizontalSpeedMps - capMps) / capMps;
        if (!Double.isFinite(excess)) {
            return 1.0;
        }
        double band = (Double.isFinite(softness) && softness > HORIZONTAL_CAP_MIN_SOFTNESS)
                ? softness : HORIZONTAL_CAP_MIN_SOFTNESS;
        double press = HORIZONTAL_CAP_MAX_PRESS * excess / band;
        if (!Double.isFinite(press)) {
            return 1.0;
        }
        press = Math.min(HORIZONTAL_CAP_MAX_PRESS, Math.max(0.0, press));
        return 1.0 - press;
    }


    
    private double maxDiscTiltDeg = MAX_DISC_TILT_DEG;
    private double maxHorizontalForceRatio = MAX_HORIZONTAL_FORCE_RATIO;
    private double gain = DEFAULT_GAIN;
    private int failLimit = FAIL_LIMIT;

    
    private int consecutiveFailures;
    private int totalRejects;
    private boolean latched;

    


    public static final class Result {

        
        public final double[] forceWorld = new double[3];

        
        public final boolean wantApply;

        
        public final double desiredTiltDeg;

        
        public final double appliedTiltDeg;

        
        public final double magnitudeN;

        
        public final double directionDeg;

        
        public final int failStreak;

        
        public final boolean latched;

        
        public final boolean justLatched;

        
        public final String reason;

        private Result(double[] forceWorld, boolean wantApply,
                       double desiredTiltDeg, double appliedTiltDeg,
                       double magnitudeN, double directionDeg,
                       int failStreak, boolean latched, boolean justLatched,
                       String reason) {
            if (forceWorld != null && forceWorld.length >= 3) {
                this.forceWorld[0] = forceWorld[0];
                this.forceWorld[1] = forceWorld[1];
                this.forceWorld[2] = forceWorld[2];
            }
            this.wantApply = wantApply;
            this.desiredTiltDeg = desiredTiltDeg;
            this.appliedTiltDeg = appliedTiltDeg;
            this.magnitudeN = magnitudeN;
            this.directionDeg = directionDeg;
            this.failStreak = failStreak;
            this.latched = latched;
            this.justLatched = justLatched;
            this.reason = reason;
        }

        
        public boolean ok() {
            return reason == null;
        }

        
        public double forceMagnitudeN() {
            return magnitudeN;
        }
    }

    public SwashplateV2() {
        
    }

    





    public SwashplateV2(double maxDiscTiltDeg, double maxHorizontalForceRatio,
                        double gain, int failLimit) {
        configure(maxDiscTiltDeg, maxHorizontalForceRatio, gain);
        this.failLimit = Math.max(0, failLimit);
    }

    




    public void configure(double maxDiscTiltDeg, double maxHorizontalForceRatio, double gain) {
        this.maxDiscTiltDeg = (Double.isFinite(maxDiscTiltDeg)
                && maxDiscTiltDeg >= 0.0 && maxDiscTiltDeg <= 89.0)
                ? maxDiscTiltDeg : MAX_DISC_TILT_DEG;
        this.maxHorizontalForceRatio = (Double.isFinite(maxHorizontalForceRatio)
                && maxHorizontalForceRatio >= 0.0 && maxHorizontalForceRatio <= 10.0)
                ? maxHorizontalForceRatio : MAX_HORIZONTAL_FORCE_RATIO;
        this.gain = (Double.isFinite(gain) && gain >= 0.0 && gain <= 100.0)
                ? gain : DEFAULT_GAIN;
    }

    
    public void setFailLimit(int failLimit) {
        this.failLimit = Math.max(0, failLimit);
    }

    public double maxDiscTiltDeg() {
        return maxDiscTiltDeg;
    }

    public double maxHorizontalForceRatio() {
        return maxHorizontalForceRatio;
    }

    public double gain() {
        return gain;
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

    





    public static boolean shouldRun(boolean compileEnabled, boolean configEnabled,
                                    boolean isPilot, boolean forceChannelOn) {
        return compileEnabled && configEnabled && isPilot && !forceChannelOn;
    }

    














    public static double[] directionFromYawAndInputs(double yawDeg,
                                                     double forwardInput, double lateralInput) {
        if (!Double.isFinite(yawDeg) || !Double.isFinite(forwardInput)
                || !Double.isFinite(lateralInput)) {
            return null;
        }
        double f = clampUnit(forwardInput);
        double l = clampUnit(lateralInput);
        double yaw = Math.toRadians(yawDeg);
        double fx = Math.sin(yaw);
        double fz = Math.cos(yaw);
        double rx = -Math.cos(yaw);
        double rz = Math.sin(yaw);
        double x = fx * f + rx * l;
        double z = fz * f + rz * l;
        double len = Math.sqrt(x * x + z * z);
        if (!Double.isFinite(len)) {
            return null;
        }
        if (len < EPS) {
            return new double[]{0.0, 0.0, 0.0};
        }
        return new double[]{x / len, 0.0, z / len};
    }

    








    public static double[] directionFromUp(double[] up) {
        if (up == null || up.length < 3
                || !Double.isFinite(up[0]) || !Double.isFinite(up[1])
                || !Double.isFinite(up[2])) {
            return null;
        }
        double len = Math.sqrt(up[0] * up[0] + up[2] * up[2]);
        if (!Double.isFinite(len) || len < EPS) {
            return null;   
        }
        return new double[]{up[0] / len, 0.0, up[2] / len};
    }

    









    public static double[] rotateWorldVectorToLocal(double[] world,
                                                    double qx, double qy, double qz, double qw) {
        if (world == null || world.length < 3
                || !Double.isFinite(world[0]) || !Double.isFinite(world[1])
                || !Double.isFinite(world[2])
                || !Double.isFinite(qx) || !Double.isFinite(qy)
                || !Double.isFinite(qz) || !Double.isFinite(qw)) {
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
        
        double cx = -qx;
        double cy = -qy;
        double cz = -qz;
        double cw = qw;
        double tx = 2.0 * (cy * world[2] - cz * world[1]);
        double ty = 2.0 * (cz * world[0] - cx * world[2]);
        double tz = 2.0 * (cx * world[1] - cy * world[0]);
        double rx = world[0] + cw * tx + (cy * tz - cz * ty);
        double ry = world[1] + cw * ty + (cz * tx - cx * tz);
        double rz = world[2] + cw * tz + (cx * ty - cy * tx);
        if (!Double.isFinite(rx) || !Double.isFinite(ry) || !Double.isFinite(rz)) {
            return null;
        }
        return new double[]{rx, ry, rz};
    }

    











    public Result step(double thrustN, double fullThrustN, double tiltDeg,
                       double dirX, double dirZ, double dt) {
        if (latched) {
            return lockedResult("已自锁");
        }
        try {
            
            if (!Double.isFinite(thrustN) || thrustN < 0.0) {
                return fail("推力含 NaN/Inf/负值");
            }
            if (!Double.isFinite(tiltDeg)) {
                return fail("期望倾角含 NaN/Inf");
            }
            if (!Double.isFinite(dirX) || !Double.isFinite(dirZ)) {
                return fail("方向含 NaN/Inf");
            }
            if (!Double.isFinite(dt) || dt <= 0.0) {
                return fail("dt 非法");
            }

            
            double desired = tiltDeg;
            double applied = Math.max(-maxDiscTiltDeg, Math.min(maxDiscTiltDeg, desired));
            if (!Double.isFinite(applied)) {
                return fail("倾角钳位后非有限");
            }

            
            
            if (Math.abs(applied) < EPS || thrustN < EPS) {
                consecutiveFailures = 0;
                return new Result(null, false, desired, applied, 0.0, Double.NaN,
                        0, false, false, null);
            }

            
            double dirLen = Math.sqrt(dirX * dirX + dirZ * dirZ);
            if (!Double.isFinite(dirLen) || dirLen < EPS) {
                return fail("方向退化");
            }
            double dx = dirX / dirLen;
            double dz = dirZ / dirLen;

            
            double forceMag = thrustN * Math.tan(Math.toRadians(applied)) * gain;
            if (!Double.isFinite(forceMag)) {
                return fail("水平力非有限");
            }

            
            double cap;
            if (Double.isFinite(fullThrustN) && fullThrustN > 0.0) {
                cap = maxHorizontalForceRatio * fullThrustN;
            } else {
                
                cap = maxHorizontalForceRatio * thrustN;
            }
            if (!Double.isFinite(cap) || cap < 0.0) {
                return fail("水平力上限非法");
            }
            double mag = Math.abs(forceMag);
            if (mag > cap) {
                mag = cap;
            }
            if (!Double.isFinite(mag)) {
                return fail("水平力幅值非有限");
            }
            double fx = dx * mag;
            double fz = dz * mag;
            if (!Double.isFinite(fx) || !Double.isFinite(fz)) {
                return fail("水平力分量非有限");
            }

            consecutiveFailures = 0;
            boolean apply = mag > ZERO_FORCE_EPS;
            return new Result(new double[]{fx, 0.0, fz}, apply,
                    desired, applied, mag, Math.toDegrees(Math.atan2(dx, dz)),
                    0, false, false, null);
        } catch (Throwable t) {
            
            return fail("异常: " + t.getClass().getSimpleName());
        }
    }

    










    public Result stepFromYawAndInputs(double thrustN, double fullThrustN, double tiltDeg,
                                       double yawDeg, double forwardInput,
                                       double lateralInput, double dt) {
        if (latched) {
            return lockedResult("已自锁");
        }
        try {
            if (!Double.isFinite(thrustN) || thrustN < 0.0) {
                return fail("推力含 NaN/Inf/负值");
            }
            if (!Double.isFinite(tiltDeg)) {
                return fail("期望倾角含 NaN/Inf");
            }
            if (!Double.isFinite(dt) || dt <= 0.0) {
                return fail("dt 非法");
            }
            double[] dir = directionFromYawAndInputs(yawDeg, forwardInput, lateralInput);
            if (dir == null) {
                return fail("yaw/输入含 NaN/Inf");
            }
            
            if (Math.abs(dir[0]) < EPS && Math.abs(dir[2]) < EPS) {
                consecutiveFailures = 0;
                double applied = Math.max(-maxDiscTiltDeg, Math.min(maxDiscTiltDeg, tiltDeg));
                return new Result(null, false, tiltDeg, applied, 0.0, Double.NaN,
                        0, false, false, null);
            }
            return step(thrustN, fullThrustN, tiltDeg, dir[0], dir[2], dt);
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
        return new Result(null, false, Double.NaN, Double.NaN, 0.0, Double.NaN,
                consecutiveFailures, true, false, reason);
    }

    private Result fail(String reason) {
        consecutiveFailures++;
        totalRejects++;
        boolean just = false;
        if (!latched && consecutiveFailures >= Math.max(1, failLimit)) {
            latched = true;
            just = true;
        }
        return new Result(null, false, Double.NaN, Double.NaN, 0.0, Double.NaN,
                consecutiveFailures, latched, just, reason);
    }

    private static double clampUnit(double v) {
        if (!Double.isFinite(v)) {
            return 0.0;
        }
        return Math.max(-1.0, Math.min(1.0, v));
    }
}
