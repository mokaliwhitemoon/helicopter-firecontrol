package com.helicopter.firecontrol.control;













































public final class HeadAimPriority {

    
    public static final double ENGAGE_THRESHOLD = 0.05;

    
    public static final double FULL_THRESHOLD = 0.15;

    private HeadAimPriority() {
    }

    





    public static double wsPriorityWeight(double forwardInput) {
        if (!Double.isFinite(forwardInput)) {
            return 0.0;
        }
        double mag = Math.min(1.0, Math.abs(forwardInput));
        if (mag <= ENGAGE_THRESHOLD) {
            return 0.0;
        }
        if (mag >= FULL_THRESHOLD) {
            return 1.0;
        }
        return (mag - ENGAGE_THRESHOLD) / (FULL_THRESHOLD - ENGAGE_THRESHOLD);
    }

    













    public static double blendedPitchElevDeg(double lookElevDeg,
                                             double noseElevDeg,
                                             double forwardInput,
                                             double maxTiltDeg,
                                             double maxAbsElevDeg) {
        if (!Double.isFinite(lookElevDeg)) {
            return 0.0;
        }
        double w = wsPriorityWeight(forwardInput);
        if (w <= 0.0) {
            
            return lookElevDeg;
        }
        double nose = Double.isFinite(noseElevDeg) ? noseElevDeg : 0.0;
        double maxTilt = Double.isFinite(maxTiltDeg) ? Math.abs(maxTiltDeg) : 0.0;
        double forward = Double.isFinite(forwardInput)
                ? Math.max(-1.0, Math.min(1.0, forwardInput))
                : 0.0;
        double wsElevDeg = nose - forward * maxTilt;
        double elevDeg = lookElevDeg * (1.0 - w) + wsElevDeg * w;
        double maxAbs = (Double.isFinite(maxAbsElevDeg) && maxAbsElevDeg > 0.0)
                ? maxAbsElevDeg
                : 85.0;
        return Math.max(-maxAbs, Math.min(maxAbs, elevDeg));
    }
}
