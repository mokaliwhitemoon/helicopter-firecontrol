package com.helicopter.firecontrol.control;








































public final class VelocityAssist {

    
    public static final double MAX_SPEED = 8.0;

    
    public static final double DEADZONE = 0.3;

    
    public static final double FULL_SCALE = 4.0;

    private VelocityAssist() {
    }

    















    public static double thrustFor(double thrustDirX, double thrustDirY, double thrustDirZ,
                                    double desiredVX, double desiredVY, double desiredVZ,
                                    double currentVX, double currentVY, double currentVZ) {
        
        double errX = safe(desiredVX) - safe(currentVX);
        double errY = safe(desiredVY) - safe(currentVY);
        double errZ = safe(desiredVZ) - safe(currentVZ);

        
        
        
        
        
        double proj = thrustDirX * errX + thrustDirY * errY + thrustDirZ * errZ;

        
        if (Math.abs(proj) < DEADZONE) {
            return 0.0;   
        }
        
        if (proj < 0) {
            return 0.0;
        }

        
        double out = proj / FULL_SCALE;
        return clamp01(out);
    }

    








    public static double[] desiredVelocity(double lookX, double lookY, double lookZ, double magnitude) {
        double m = clamp01(magnitude);
        double len = Math.sqrt(safe(lookX) * safe(lookX)
                + safe(lookY) * safe(lookY)
                + safe(lookZ) * safe(lookZ));
        if (len < 1.0e-9 || m <= 1.0e-9) {
            return new double[]{0, 0, 0};
        }
        double scale = MAX_SPEED * m / len;
        return new double[]{
                safe(lookX) * scale,
                safe(lookY) * scale,
                safe(lookZ) * scale
        };
    }

    private static double clamp01(double v) {
        if (!Double.isFinite(v)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static double safe(double v) {
        return Double.isFinite(v) ? v : 0.0;
    }
}
