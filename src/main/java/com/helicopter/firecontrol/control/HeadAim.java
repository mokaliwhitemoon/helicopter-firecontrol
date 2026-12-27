package com.helicopter.firecontrol.control;













































public final class HeadAim {

    






    public static final double MAX_STEER_TILT_DEG = 30.0;

    
    public static final double ALIGN_DEADZONE_DEG = 3.0;

    
    public static final double FULL_STEER_ERROR_DEG = 35.0;

    












    public static final double HEAD_AIM_ANGLE_DEG = 3.0;

    private HeadAim() {
    }

    




    public static double angleBetweenDeg(double ax, double ay, double az,
                                         double bx, double by, double bz) {
        double al = Math.sqrt(ax * ax + ay * ay + az * az);
        double bl = Math.sqrt(bx * bx + by * by + bz * bz);
        if (!Double.isFinite(al) || !Double.isFinite(bl) || al < 1.0e-9 || bl < 1.0e-9) {
            return Double.NaN;
        }
        double dot = (ax * bx + ay * by + az * bz) / (al * bl);
        return Math.toDegrees(Math.acos(clampDot(dot)));
    }

    










    public static boolean isHeadAimActive(boolean pointerMode, double lookNoseAngleDeg) {
        return pointerMode
                && Double.isFinite(lookNoseAngleDeg)
                && lookNoseAngleDeg > HEAD_AIM_ANGLE_DEG;
    }

    
























    public static double[] upVectorForSteering(double forwardX, double forwardY, double forwardZ,
                                                double lookX, double lookY, double lookZ) {
        
        double fl = Math.sqrt(forwardX * forwardX + forwardY * forwardY + forwardZ * forwardZ);
        double ll = Math.sqrt(lookX * lookX + lookY * lookY + lookZ * lookZ);
        if (fl < 1.0e-9 || ll < 1.0e-9) {
            return null;
        }
        double fx = forwardX / fl, fy = forwardY / fl, fz = forwardZ / fl;
        double lx = lookX / ll, ly = lookY / ll, lz = lookZ / ll;

        
        double dot = clampDot(fx * lx + fy * ly + fz * lz);
        double errDeg = Math.toDegrees(Math.acos(dot));

        if (errDeg < ALIGN_DEADZONE_DEG) {
            return null;   
        }

        
        double tilt;
        if (errDeg >= FULL_STEER_ERROR_DEG) {
            tilt = MAX_STEER_TILT_DEG;
        } else {
            double t = (errDeg - ALIGN_DEADZONE_DEG)
                    / (FULL_STEER_ERROR_DEG - ALIGN_DEADZONE_DEG);
            tilt = MAX_STEER_TILT_DEG * t;
        }

        
        
        
        
        
        
        
        
        double dPitch = ly - fy;     
        double dRoll = lx - fx;      

        
        
        
        
        double tiltRad = Math.toRadians(tilt);

        
        
        double rollPart = clampUnit(dRoll) * Math.sin(tiltRad);
        double pitchPart = clampUnit(-dPitch) * Math.sin(tiltRad);

        double x = rollPart;
        double z = pitchPart;
        double ySq = 1.0 - x * x - z * z;
        if (ySq < 0.0) {
            
            double len = Math.sqrt(x * x + z * z);
            if (len < 1.0e-9) {
                return null;
            }
            x /= len;
            z /= len;
            ySq = 0.0;
        }
        double y = Math.sqrt(Math.max(0.0, ySq));

        double len = Math.sqrt(x * x + y * y + z * z);
        if (len < 1.0e-9) {
            return null;
        }
        return new double[]{x / len, y / len, z / len};
    }

    
























    public static double[] pitchOnlyTarget(double baseX, double baseZ,
                                           double lookX, double lookY, double lookZ) {
        double ll = Math.sqrt(lookX * lookX + lookY * lookY + lookZ * lookZ);
        double bh = Math.sqrt(baseX * baseX + baseZ * baseZ);
        if (!Double.isFinite(ll) || !Double.isFinite(bh) || ll < 1.0e-9 || bh < 1.0e-9) {
            return null;   
        }
        
        double y = Math.max(-1.0, Math.min(1.0, lookY / ll));
        double cos = Math.sqrt(Math.max(0.0, 1.0 - y * y));
        return new double[]{
                baseX / bh * cos,
                y,
                baseZ / bh * cos
        };
    }

    private static double clampDot(double v) {
        if (!Double.isFinite(v)) {
            return 0.0;
        }
        return Math.max(-1.0, Math.min(1.0, v));
    }

    private static double clampUnit(double v) {
        if (!Double.isFinite(v)) {
            return 0.0;
        }
        return Math.max(-1.0, Math.min(1.0, v));
    }
}
