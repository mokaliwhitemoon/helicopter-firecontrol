package com.helicopter.firecontrol.control;
















public final class AutoYawHold {

    private AutoYawHold() {
    }

    
    public record Result(double ff, double pd, double out) {
        public static final Result ZERO = new Result(0.0, 0.0, 0.0);
    }

    












    public static Result compute(double yawRateDegS, double prevYawRateDegS, double dtSec,
                                 double collective01, double collectiveToYaw,
                                 double kp, double kd, double maxTotalAbs, double maxPdAbs, double sign) {
        double limTotal = (Double.isFinite(maxTotalAbs) && maxTotalAbs > 0.0) ? Math.min(1.0, maxTotalAbs) : 0.0;
        double limPd = (Double.isFinite(maxPdAbs) && maxPdAbs > 0.0) ? Math.min(1.0, maxPdAbs) : 0.0;
        if (limTotal <= 0.0 || !Double.isFinite(yawRateDegS)) {
            return Result.ZERO;
        }
        double coll = (Double.isFinite(collective01)) ? Math.max(0.0, Math.min(1.0, collective01)) : 0.0;
        double ffRaw = (Double.isFinite(collectiveToYaw) ? collectiveToYaw : 0.0) * coll;
        double e = -yawRateDegS;   
        double edot = 0.0;
        if (Double.isFinite(prevYawRateDegS) && Double.isFinite(dtSec) && dtSec > 1.0e-6) {
            double rawDeriv = (yawRateDegS - prevYawRateDegS) / dtSec;
            if (Double.isFinite(rawDeriv)) {
                
                edot = -(Math.max(-720.0, Math.min(720.0, rawDeriv)));
            }
        }
        double pdRaw = (Double.isFinite(kp) ? kp : 0.0) * e + (Double.isFinite(kd) ? kd : 0.0) * edot;
        double pdLimited = Double.isFinite(pdRaw) ? Math.max(-limPd, Math.min(limPd, pdRaw)) : 0.0;
        double sg = (Double.isFinite(sign) && sign != 0.0) ? (sign > 0.0 ? 1.0 : -1.0) : 1.0;
        double raw = sg * (ffRaw + pdLimited);
        double out = Double.isFinite(raw) ? Math.max(-limTotal, Math.min(limTotal, raw)) : 0.0;
        return new Result(sg * ffRaw, sg * pdLimited, out);
    }

    public static double holdInput(double yawRateDegS, double prevYawRateDegS, double dtSec,
                                   double collective01, double collectiveToYaw,
                                   double kp, double kd, double maxTotalAbs, double maxPdAbs, double sign) {
        return compute(yawRateDegS, prevYawRateDegS, dtSec, collective01, collectiveToYaw,
                kp, kd, maxTotalAbs, maxPdAbs, sign).out();
    }
}
