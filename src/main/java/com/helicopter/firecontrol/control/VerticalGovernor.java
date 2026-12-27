package com.helicopter.firecontrol.control;




























public final class VerticalGovernor {

    private VerticalGovernor() {
    }

    
    
    

    











    public static double lowPass(double previous, double instantaneous, double dtSec, double tauSec) {
        if (!Double.isFinite(instantaneous)) {
            return Double.isFinite(previous) ? previous : Double.NaN;
        }
        if (!Double.isFinite(previous)) {
            return instantaneous;   
        }
        if (!Double.isFinite(dtSec) || dtSec <= 0.0) {
            return previous;
        }
        if (!Double.isFinite(tauSec) || tauSec <= 1.0e-6) {
            return instantaneous;
        }
        double alpha = 1.0 - Math.exp(-dtSec / tauSec);
        if (!Double.isFinite(alpha) || alpha <= 0.0) {
            return previous;
        }
        double out = previous + (instantaneous - previous) * Math.min(1.0, alpha);
        return Double.isFinite(out) ? out : instantaneous;
    }

    








    public static double slew(double current, double target, double dtSec, double maxRatePerSec) {
        if (!Double.isFinite(target)) {
            return Double.isFinite(current) ? current : 0.0;
        }
        if (!Double.isFinite(current)) {
            return target;
        }
        if (!Double.isFinite(dtSec) || dtSec <= 0.0) {
            return current;
        }
        double step = maxRatePerSec * dtSec;
        if (!Double.isFinite(step) || step <= 0.0) {
            return target;   
        }
        double delta = target - current;
        if (delta > step) {
            delta = step;
        } else if (delta < -step) {
            delta = -step;
        }
        double out = current + delta;
        return Double.isFinite(out) ? out : current;
    }

    












    public static double shape(double target, double current, double dtSec,
                               double maxRatePerSec, double tauSec) {
        if (!Double.isFinite(target)) {
            return Double.isFinite(current) ? current : 0.0;
        }
        double filtered = lowPass(current, target, dtSec, tauSec);
        return slew(current, filtered, dtSec, maxRatePerSec);
    }

    
    
    

    


















    public static double sinkLimit(double heightAboveGround, double nearH, double nearLimit,
                                   double farH, double farLimit) {
        if (!Double.isFinite(heightAboveGround) || !Double.isFinite(nearH)
                || !Double.isFinite(farH) || !(nearH > 0.0) || !(farH > nearH)) {
            return Double.NaN;
        }
        if (!(heightAboveGround > 0.0) || heightAboveGround >= farH) {
            return Double.NaN;   
        }
        if (heightAboveGround < nearH) {
            return Double.isFinite(nearLimit) && nearLimit > 0.0 ? nearLimit : Double.NaN;
        }
        return Double.isFinite(farLimit) && farLimit > 0.0 ? farLimit : Double.NaN;
    }

    












    public static boolean sinkClampActive(double heightAboveGround, double sinkRate,
                                          double minHeight, double range, double limit) {
        if (!Double.isFinite(heightAboveGround) || !Double.isFinite(sinkRate)
                || !Double.isFinite(minHeight) || !Double.isFinite(range)
                || !Double.isFinite(limit) || !(limit > 0.0)) {
            return false;
        }
        if (!(heightAboveGround > minHeight) || heightAboveGround >= range) {
            return false;
        }
        return sinkRate < -limit;
    }

    






















    public static double decelCollective(double hoverCollective, double gravity,
                                         double sinkRate, double sinkTarget,
                                         double maxExtraAccel, double decelTauSec,
                                         double maxCollective) {
        if (!Double.isFinite(hoverCollective) || !Double.isFinite(gravity)
                || !Double.isFinite(sinkRate) || !Double.isFinite(sinkTarget)
                || !Double.isFinite(maxExtraAccel) || !Double.isFinite(decelTauSec)
                || !Double.isFinite(maxCollective)) {
            return Double.NaN;
        }
        if (!(gravity > 1.0e-6) || !(hoverCollective > 0.0) || !(maxCollective > 0.0)
                || !(decelTauSec > 1.0e-6)) {
            return Double.NaN;
        }
        double excess = -sinkRate - sinkTarget;   
        if (!(excess > 0.0)) {
            return Math.min(maxCollective, Math.max(0.0, hoverCollective));
        }
        double accel = excess / decelTauSec;
        if (!Double.isFinite(accel)) {
            accel = 0.0;
        }
        if (maxExtraAccel > 0.0) {
            accel = Math.min(accel, maxExtraAccel);
        }
        double need = hoverCollective * (gravity + accel) / gravity;
        if (!Double.isFinite(need)) {
            return Double.NaN;
        }
        return Math.max(0.0, Math.min(maxCollective, need));
    }

    
    
    

    
























    public static double igeThrustRatio(double heightAboveGround, double rotorRadius,
                                        double rotorHeightAboveGround,
                                        double fadeDiameters) {
        if (!Double.isFinite(heightAboveGround) || !Double.isFinite(rotorRadius)
                || !Double.isFinite(rotorHeightAboveGround) || !Double.isFinite(fadeDiameters)
                || !(rotorRadius > 0.0) || !(fadeDiameters > 1.0)) {
            return Double.NaN;
        }
        double z = heightAboveGround + rotorHeightAboveGround;
        if (!(z > 0.0)) {
            return Double.NaN;   
        }
        double diameter = 2.0 * rotorRadius;
        double fadeDist = diameter * fadeDiameters;
        double weight;
        if (z <= diameter) {
            weight = 1.0;
        } else if (z >= fadeDist) {
            return 1.0;
        } else {
            weight = (fadeDist - z) / (fadeDist - diameter);
        }
        double zClamped = Math.max(z, 0.5 * rotorRadius);
        double k = rotorRadius / (4.0 * zClamped);
        double denom = 1.0 - k * k;
        if (!(denom > 1.0e-6)) {
            return NaN();
        }
        double ratio = 1.0 / denom;
        if (!Double.isFinite(ratio) || ratio < 1.0) {
            ratio = 1.0;
        }
        double out = 1.0 + (ratio - 1.0) * weight;
        return Double.isFinite(out) && out >= 1.0 ? out : 1.0;
    }

    









    public static double igeCollectiveFloor(double hoverCollective, double igeRatio) {
        if (!Double.isFinite(hoverCollective) || !Double.isFinite(igeRatio)
                || !(hoverCollective > 0.0) || !(igeRatio >= 1.0)) {
            return Double.NaN;
        }
        double floor = hoverCollective / igeRatio;
        return Double.isFinite(floor) ? Math.max(0.0, floor) : Double.NaN;
    }

    
    
    

    














    public static boolean touchdownCandidate(double heightAboveGround, double sinkRate, double tiltDeg,
                                             double maxHeight, double maxSinkAbs, double maxTiltDeg) {
        if (!Double.isFinite(heightAboveGround) || !Double.isFinite(sinkRate)
                || !Double.isFinite(tiltDeg) || !Double.isFinite(maxHeight)
                || !Double.isFinite(maxSinkAbs) || !Double.isFinite(maxTiltDeg)) {
            return false;
        }
        if (!(heightAboveGround >= 0.0) || heightAboveGround > maxHeight) {
            return false;
        }
        if (Math.abs(sinkRate) > maxSinkAbs) {
            return false;
        }
        return Math.abs(tiltDeg) <= maxTiltDeg;
    }

    
    
    

    





    public static String selfCheck() {
        StringBuilder err = new StringBuilder();
        double minH = 0.3, range = 10.0, nearH = 5.0, nearLim = 1.0, farLim = 2.0;
        double g = 11.0;

        
        double lim20 = sinkLimit(20.0, nearH, nearLim, range, farLim);
        if (sinkClampActive(20.0, -10.0, minH, range, lim20)) {
            err.append("h=20 不应介入；");
        }
        if (!Double.isNaN(lim20)) {
            err.append("h=20 不应有限制值；");
        }

        
        double lim5 = sinkLimit(5.0, nearH, nearLim, range, farLim);
        if (!(Math.abs(lim5 - 2.0) < 1e-9)) {
            err.append("h=5 限制值应为 2.0，实际=").append(lim5).append("；");
        }
        if (!sinkClampActive(5.0, -5.0, minH, range, lim5)) {
            err.append("h=5 v=-5 应介入；");
        }
        double need5 = decelCollective(0.5, g, -5.0, lim5, 4.0, 0.5, 1.0);
        if (!(need5 > 0.5) || !(need5 <= 1.0) || !Double.isFinite(need5)) {
            err.append("h=5 v=-5 补偿总距应 (>0.5,<=1]，实际=").append(need5).append("；");
        }

        
        double limLow = sinkLimit(0.1, nearH, nearLim, range, farLim);
        if (sinkClampActive(0.1, -5.0, minH, range, limLow)) {
            err.append("h=0.1 不应介入；");
        }

        
        if (sinkClampActive(Double.NaN, -5.0, minH, range, farLim)
                || sinkClampActive(5.0, Double.NaN, minH, range, farLim)
                || !Double.isNaN(decelCollective(Double.NaN, g, -5.0, 2.0, 4.0, 0.5, 1.0))
                || !Double.isNaN(igeThrustRatio(Double.NaN, 3.0, 1.5, 1.5))) {
            err.append("NaN 输入必须不介入；");
        }

        
        double cur = 0.0;
        for (int i = 0; i < 400; i++) {
            double next = shape(1.0, cur, 0.05, 0.35, 0.30);
            if (next - cur > 0.35 * 0.05 + 1e-9) {
                err.append("整形单 tick 步长超限：").append(next - cur).append("；");
                break;
            }
            cur = next;
        }
        if (Math.abs(cur - 1.0) > 1e-3) {
            err.append("整形应最终收敛到目标，实际=").append(cur).append("；");
        }
        
        if (Math.abs(shape(0.42, Double.NaN, 0.05, 0.35, 0.30) - 0.42) > 1e-9) {
            err.append("首次整形应对齐目标；");
        }

        
        double r03 = igeThrustRatio(0.3, 3.0, 1.5, 1.5);
        double r2 = igeThrustRatio(2.0, 3.0, 1.5, 1.5);
        double r5 = igeThrustRatio(5.0, 3.0, 1.5, 1.5);
        if (!(r03 > r2 && r2 > r5 && r5 >= 1.0)) {
            err.append("地效应随高度单调减小：").append(r03).append(',')
                    .append(r2).append(',').append(r5).append("；");
        }
        if (!(r5 < 1.03)) {
            err.append("5 格高度地效应 <3%：").append(r5).append("；");
        }
        double floor03 = igeCollectiveFloor(0.5, r03);
        if (!(floor03 > 0.0 && floor03 < 0.5)) {
            err.append("地效下限应低于悬停总距：").append(floor03).append("；");
        }

        
        if (!touchdownCandidate(1.5, -0.3, 10.0, 2.0, 0.5, 30.0)) {
            err.append("触地候选应成立；");
        }
        if (touchdownCandidate(1.5, -1.0, 10.0, 2.0, 0.5, 30.0)
                || touchdownCandidate(5.0, -0.3, 10.0, 2.0, 0.5, 30.0)
                || touchdownCandidate(1.5, -0.3, 45.0, 2.0, 0.5, 30.0)
                || touchdownCandidate(Double.NaN, -0.3, 10.0, 2.0, 0.5, 30.0)) {
            err.append("触地候选边界判断错误；");
        }

        return err.length() == 0 ? null : err.toString();
    }

    
    private static double NaN() {
        return Double.NaN;
    }
}
