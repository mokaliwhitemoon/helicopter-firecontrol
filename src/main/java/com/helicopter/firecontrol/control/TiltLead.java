package com.helicopter.firecontrol.control;


























public final class TiltLead {

    private TiltLead() {
    }

    






    public static final double ALIGN_TOL_DEG = 2.0;

    









    public static double[] upTiltedInFrame(double phiPitchDeg, double phiRollDeg,
                                          double fx, double fz) {
        if (!Double.isFinite(phiPitchDeg) || !Double.isFinite(phiRollDeg)
                || !Double.isFinite(fx) || !Double.isFinite(fz)) {
            return null;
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

        double sp = Math.sin(Math.toRadians(phiPitchDeg));
        double cp = Math.cos(Math.toRadians(phiPitchDeg));
        double sr = Math.sin(Math.toRadians(phiRollDeg));
        double cr = Math.cos(Math.toRadians(phiRollDeg));

        double x = fx * sp + cp * rx * sr;
        double y = cp * cr;
        double z = fz * sp + cp * rz * sr;
        double len = Math.sqrt(x * x + y * y + z * z);
        if (!Double.isFinite(len) || len < 1.0e-9) {
            return null;
        }
        return new double[]{x / len, y / len, z / len};
    }

    




    public static double angleDeg(double[] a, double[] b) {
        if (a == null || b == null || a.length < 3 || b.length < 3) {
            return Double.NaN;
        }
        double la = Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
        double lb = Math.sqrt(b[0] * b[0] + b[1] * b[1] + b[2] * b[2]);
        if (!Double.isFinite(la) || !Double.isFinite(lb) || la < 1.0e-9 || lb < 1.0e-9) {
            return Double.NaN;
        }
        double dot = (a[0] * b[0] + a[1] * b[1] + a[2] * b[2]) / (la * lb);
        dot = Math.max(-1.0, Math.min(1.0, dot));
        return Math.toDegrees(Math.acos(dot));
    }

    
    public static double tiltFromUpDeg(double[] v) {
        return angleDeg(v, new double[]{0.0, 1.0, 0.0});
    }

    




    public static boolean isAligned(double[] bodyUp, double[] targetUp) {
        double ang = angleDeg(bodyUp, targetUp);
        return Double.isFinite(ang) && ang <= ALIGN_TOL_DEG;
    }

    














    public static double[] worldDirToLocal(double[] world,
                                           double qx, double qy, double qz, double qw) {
        return rotateByQuaternion(world, -qx, -qy, -qz, qw);
    }

    
    public static double[] localDirToWorld(double[] local,
                                           double qx, double qy, double qz, double qw) {
        return rotateByQuaternion(local, qx, qy, qz, qw);
    }

    




    private static double[] rotateByQuaternion(double[] v,
                                               double qx, double qy, double qz, double qw) {
        if (v == null || v.length < 3) {
            return null;
        }
        if (!Double.isFinite(v[0]) || !Double.isFinite(v[1]) || !Double.isFinite(v[2])
                || !Double.isFinite(qx) || !Double.isFinite(qy) || !Double.isFinite(qz)
                || !Double.isFinite(qw)) {
            return null;
        }
        double qn = Math.sqrt(qx * qx + qy * qy + qz * qz + qw * qw);
        if (!Double.isFinite(qn) || qn < 1.0e-9) {
            return null;
        }
        qx /= qn;
        qy /= qn;
        qz /= qn;
        qw /= qn;

        
        double tx = 2.0 * (qy * v[2] - qz * v[1]);
        double ty = 2.0 * (qz * v[0] - qx * v[2]);
        double tz = 2.0 * (qx * v[1] - qy * v[0]);

        
        double rx = v[0] + qw * tx + (qy * tz - qz * ty);
        double ry = v[1] + qw * ty + (qz * tx - qx * tz);
        double rz = v[2] + qw * tz + (qx * ty - qy * tx);

        double len = Math.sqrt(rx * rx + ry * ry + rz * rz);
        if (!Double.isFinite(len) || len < 1.0e-9) {
            return null;
        }
        return new double[]{rx / len, ry / len, rz / len};
    }
}
