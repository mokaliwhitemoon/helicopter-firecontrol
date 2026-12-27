package com.helicopter.firecontrol.control;








public final class YawRateController {

    public record Config(double kp, double kd, double pdMax, double maxOutput,
                         double maxStepPerTick) {
        public static Config initial() {
            
            return new Config(0.08, 0.004, 0.8, 1.0, 0.20);
        }
    }

    public record State(double error, double output) {
    }

    private YawRateController() {
    }

    public static double step(double targetRateDps, double actualRateDps,
                              double prevErrorDps, double dtSec, double prevOutput,
                              Config cfg) {
        if (cfg == null || !Double.isFinite(targetRateDps) || !Double.isFinite(actualRateDps)
                || !Double.isFinite(prevOutput) || !(dtSec > 0.0) || !Double.isFinite(dtSec)) {
            return Double.isFinite(prevOutput) ? clamp(prevOutput, cfg) : 0.0;
        }
        double err = targetRateDps - actualRateDps;
        if (!Double.isFinite(err)) {
            return clamp(prevOutput, cfg);
        }
        double prevErr = Double.isFinite(prevErrorDps) ? prevErrorDps : err;
        double d = (err - prevErr) / dtSec;
        if (!Double.isFinite(d)) {
            d = 0.0;
        }
        double p = cfg.kp * err;
        double pd = p + cfg.kd * d;
        if (!Double.isFinite(pd)) {
            pd = p;
        }
        double maxPd = Math.max(0.0, Math.min(1.0, cfg.pdMax));
        double maxOut = Math.max(0.0, Math.min(1.0, cfg.maxOutput));
        pd = Math.max(-maxPd, Math.min(maxPd, pd));
        double desired = Math.max(-maxOut, Math.min(maxOut, pd));
        double maxStep = Math.max(0.0, cfg.maxStepPerTick);
        double prev = clamp(prevOutput, cfg);
        if (!Double.isFinite(maxStep) || maxStep <= 0.0) {
            return desired;
        }
        return prev + Math.max(-maxStep, Math.min(maxStep, desired - prev));
    }

    public static State compute(double targetRateDps, double actualRateDps,
                                double prevErrorDps, double dtSec, double prevOutput,
                                Config cfg) {
        double out = step(targetRateDps, actualRateDps, prevErrorDps, dtSec, prevOutput, cfg);
        double err = (Double.isFinite(targetRateDps) && Double.isFinite(actualRateDps))
                ? targetRateDps - actualRateDps : Double.NaN;
        return new State(err, out);
    }

    private static double clamp(double v, Config cfg) {
        double lim = cfg == null ? 1.0
                : Math.max(0.0, Math.min(1.0, cfg.maxOutput()));
        if (!Double.isFinite(v)) {
            return 0.0;
        }
        return Math.max(-lim, Math.min(lim, v));
    }
}
