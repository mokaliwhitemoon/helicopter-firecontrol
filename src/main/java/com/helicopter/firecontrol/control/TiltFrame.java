package com.helicopter.firecontrol.control;



































public final class TiltFrame {

    













    public static final double MAX_TOTAL_TILT_DEG = 180.0;

    private TiltFrame() {
    }

    



















    public static double[] toNoseFrame(double dx, double dz, double fx, double fz) {
        if (!Double.isFinite(dx) || !Double.isFinite(dz)
                || !Double.isFinite(fx) || !Double.isFinite(fz)) {
            return new double[]{0.0, 0.0};
        }
        
        double flen = Math.sqrt(fx * fx + fz * fz);
        if (flen < 1.0e-9) {
            
            fx = 0.0;
            fz = -1.0;
        } else {
            fx /= flen;
            fz /= flen;
        }

        
        
        double rx = -fz;
        double rz = fx;

        
        double alongNose = dx * fx + dz * fz;
        double alongRight = dx * rx + dz * rz;
        return new double[]{alongNose, alongRight};
    }

    










    public static double[] toWorld(double alongNose, double alongRight, double fx, double fz) {
        if (!Double.isFinite(alongNose) || !Double.isFinite(alongRight)
                || !Double.isFinite(fx) || !Double.isFinite(fz)) {
            return new double[]{0.0, 0.0};
        }
        double flen = Math.sqrt(fx * fx + fz * fz);
        if (flen < 1.0e-9) {
            fx = 0.0;
            fz = -1.0;
        } else {
            fx /= flen;
            fz /= flen;
        }
        double rx = -fz;
        double rz = fx;

        return new double[]{
                alongNose * fx + alongRight * rx,
                alongNose * fz + alongRight * rz
        };
    }

    













    public static double[] upVectorInNoseFrame(double nosePitchDeg, double noseRollDeg,
                                               double fx, double fz, double maxTiltDeg) {
        double max = Double.isFinite(maxTiltDeg) && maxTiltDeg > 0 ? maxTiltDeg : 22.5;
        double p = clamp(nosePitchDeg, max);
        double r = clamp(noseRollDeg, max);

        if (Math.abs(p) < 1.0e-6 && Math.abs(r) < 1.0e-6) {
            return new double[]{0, 1, 0};
        }

        
        
        
        double fl = Math.sqrt(fx * fx + fz * fz);
        if (!(fl > 1.0e-9) || !Double.isFinite(fl)) { fx = 0.0; fz = -1.0; fl = 1.0; }
        fx /= fl; fz /= fl;
        double rx = -fz, rz = fx;

        double pr = Math.toRadians(p), rr = Math.toRadians(r);
        
        double ux = Math.sin(rr) * rx;
        double uy = Math.cos(rr);
        double uz = Math.sin(rr) * rz;
        
        double[] rCrossU = cross(rx, 0, rz, ux, uy, uz);
        
        
        
        double upx = Math.cos(pr) * ux - Math.sin(pr) * rCrossU[0];
        double upy = Math.cos(pr) * uy - Math.sin(pr) * rCrossU[1];
        double upz = Math.cos(pr) * uz - Math.sin(pr) * rCrossU[2];

        double len = Math.sqrt(upx * upx + upy * upy + upz * upz);
        if (len < 1.0e-9 || !Double.isFinite(len)) {
            return new double[]{0, 1, 0};
        }
        return new double[]{upx / len, upy / len, upz / len};
    }

    private static double[] cross(double ax, double ay, double az,
                                  double bx, double by, double bz) {
        return new double[]{ ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx };
    }

    private static double clamp(double deg, double max) {
        if (!Double.isFinite(deg)) {
            return 0.0;
        }
        return Math.max(-max, Math.min(max, deg));
    }
}
