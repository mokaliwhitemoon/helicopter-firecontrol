package com.helicopter.firecontrol.control;























public final class WtSpeedGovernor {

    private WtSpeedGovernor() {
    }

    
    public static final double Kp = 0.06;
    
    public static final double MAX_CUT = 0.6;
    
    public static final double DEFAULT_TARGET_MPS = 300.0 / 3.6;
    
    public static final double VNE_CONTROL_MPS = 320.0 / 3.6;

    





    public static double forceScale(double speedMps, double targetMps) {
        if (!Double.isFinite(speedMps) || speedMps <= 0.0) {
            return 1.0;
        }
        double target = (Double.isFinite(targetMps) && targetMps > 0.0)
                ? targetMps : DEFAULT_TARGET_MPS;
        double err = speedMps - target;
        if (err <= 0.0) {
            return 1.0;
        }
        double cut = Math.min(MAX_CUT, Math.max(0.0, Kp * err));
        if (!Double.isFinite(cut)) {
            return 1.0;
        }
        return 1.0 - cut;
    }
}
