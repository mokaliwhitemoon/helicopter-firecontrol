package com.helicopter.firecontrol.control;












































public final class AttitudePID {

    

    





    public static final double KP = 0.5;

    




    public static final double KI = 0.15;

    





    public static final double KD = 0.08;

    
    public static final double MAX_TILT_DEG = 22.5;

    














    public static final double[] TILT_PRESETS = {12.0, 22.5};

    
    public static final double DEADZONE_DEG = 2.0;

    
    public static final double MAX_INTEGRAL_TILT = 3.0;

    
    public static final double MAX_DERIVATIVE_TILT = 4.0;

    
    public static final double INTEGRAL_SEPARATION_DEG = 30.0;

    private AttitudePID() {
    }

    

    




    public static final class Axis {
        private double integral = 0.0;
        private double lastError = 0.0;
        private boolean hasLast = false;

        
        public void reset() {
            integral = 0.0;
            lastError = 0.0;
            hasLast = false;
        }

        







        public double step(double targetDeg, double currentDeg, double dtSeconds) {
            return step(targetDeg, currentDeg, dtSeconds, MAX_TILT_DEG);
        }

        






        public double step(double targetDeg, double currentDeg, double dtSeconds,
                           double maxTiltDeg) {
            if (!Double.isFinite(targetDeg) || !Double.isFinite(currentDeg)
                    || !Double.isFinite(dtSeconds) || dtSeconds <= 0.0) {
                return 0.0;
            }
            double maxTilt = Double.isFinite(maxTiltDeg) && maxTiltDeg > 0.0
                    ? maxTiltDeg : MAX_TILT_DEG;

            
            double err = AttitudeLoop.wrapDeg(targetDeg - currentDeg);

            
            if (Math.abs(err) < DEADZONE_DEG) {
                
                integral *= 0.9;
                lastError = err;
                hasLast = true;
                return 0.0;
            }

            
            double p = err * KP;

            
            
            
            
            
            if (Math.abs(err) < INTEGRAL_SEPARATION_DEG) {
                integral += err * dtSeconds;
                
                double maxIntegral = MAX_INTEGRAL_TILT / Math.max(1.0e-9, KI);
                integral = Math.max(-maxIntegral, Math.min(maxIntegral, integral));
            } else {
                integral *= 0.95;   
            }
            double i = integral * KI;

            
            double d = 0.0;
            if (hasLast) {
                double rate = (err - lastError) / dtSeconds;   
                d = rate * KD;
                
                d = Math.max(-MAX_DERIVATIVE_TILT, Math.min(MAX_DERIVATIVE_TILT, d));
            }
            lastError = err;
            hasLast = true;

            
            double out = p + i + d;
            return Math.max(-maxTilt, Math.min(maxTilt, out));
        }
    }
}
