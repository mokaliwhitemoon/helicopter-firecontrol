package com.helicopter.firecontrol.control;









































public final class AttitudeLoop {

    







    public static final double KP = 0.35;

    





    public static final double MAX_TILT_DEG = 22.5;

    





    public static final double DEADZONE_DEG = 2.0;

    private AttitudeLoop() {
    }

    












    public static double wrapDeg(double deg) {
        if (!Double.isFinite(deg)) {
            return 0.0;
        }
        double d = deg % 360.0;
        if (d > 180.0) {
            d -= 360.0;
        }
        if (d <= -180.0) {
            d += 360.0;
        }
        return d;
    }

    






    public static double tiltFor(double targetDeg, double currentDeg) {
        if (!Double.isFinite(targetDeg) || !Double.isFinite(currentDeg)) {
            return 0.0;
        }
        
        double err = wrapDeg(targetDeg - currentDeg);

        
        if (Math.abs(err) < DEADZONE_DEG) {
            return 0.0;
        }

        
        double tilt = err * KP;
        return Math.max(-MAX_TILT_DEG, Math.min(MAX_TILT_DEG, tilt));
    }

    












    public static double[] upVector(double pitchTiltDeg, double rollTiltDeg) {
        double p = clampTilt(pitchTiltDeg);
        double r = clampTilt(rollTiltDeg);

        if (Math.abs(p) < 1.0e-6 && Math.abs(r) < 1.0e-6) {
            return new double[]{0, 1, 0};
        }

        double pr = Math.toRadians(p);
        double rr = Math.toRadians(r);

        double x = Math.sin(rr);
        double z = Math.sin(pr);
        double ySq = 1.0 - x * x - z * z;
        double y = Math.sqrt(Math.max(0.0, ySq));

        double len = Math.sqrt(x * x + y * y + z * z);
        if (len < 1.0e-9) {
            return new double[]{0, 1, 0};
        }
        return new double[]{x / len, y / len, z / len};
    }

    private static double clampTilt(double deg) {
        if (!Double.isFinite(deg)) {
            return 0.0;
        }
        return Math.max(-MAX_TILT_DEG, Math.min(MAX_TILT_DEG, deg));
    }

    

















    public static double[] errorsBetween(double curX, double curY, double curZ,
                                          double tgtX, double tgtY, double tgtZ) {
        double cl = Math.sqrt(curX * curX + curY * curY + curZ * curZ);
        double tl = Math.sqrt(tgtX * tgtX + tgtY * tgtY + tgtZ * tgtZ);
        if (cl < 1.0e-9 || tl < 1.0e-9) {
            return null;
        }
        double cx = curX / cl, cy = curY / cl, cz = curZ / cl;
        double tx = tgtX / tl, ty = tgtY / tl, tz = tgtZ / tl;

        double curPitch = Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, cy))));
        double tgtPitch = Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, ty))));

        
        
        
        double curHoriz = Math.hypot(cx, cz);
        double tgtHoriz = Math.hypot(tx, tz);
        double yawErr = (curHoriz < 1.0e-6 || tgtHoriz < 1.0e-6)
                ? 0.0
                : wrapDeg(Math.toDegrees(Math.atan2(-tx, -tz)) - Math.toDegrees(Math.atan2(-cx, -cz)));

        return new double[]{
                wrapDeg(tgtPitch - curPitch),
                yawErr
        };
    }
}
