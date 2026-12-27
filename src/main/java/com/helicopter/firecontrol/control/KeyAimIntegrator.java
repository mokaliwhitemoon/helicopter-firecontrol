package com.helicopter.firecontrol.control;












public final class KeyAimIntegrator {
    private KeyAimIntegrator() {
    }

    
    public static final double RATE_DEG_PER_SEC = 60.0;
    
    public static final double RETURN_DEG_PER_SEC = 90.0;

    







    public static double integrate(double currentDeg, double input,
                                   double maxDeg, double dtSec) {
        double cur = Double.isFinite(currentDeg) ? currentDeg : 0.0;
        double in = Double.isFinite(input) ? Math.max(-1.0, Math.min(1.0, input)) : 0.0;
        double max = (Double.isFinite(maxDeg) && maxDeg >= 0.0) ? maxDeg : 0.0;
        double dt = (Double.isFinite(dtSec) && dtSec > 0.0) ? dtSec : 0.0;
        double step;
        if (Math.abs(in) < 1.0e-6) {
            
            step = -Math.signum(cur) * Math.min(Math.abs(cur), RETURN_DEG_PER_SEC * dt);
        } else {
            step = in * RATE_DEG_PER_SEC * dt;
        }
        return Math.max(-max, Math.min(max, cur + step));
    }
}
