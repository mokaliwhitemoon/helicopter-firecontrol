package com.helicopter.firecontrol.control;



































public final class AttitudeStabilizer {

    private AttitudeStabilizer() {
    }

    
    public static final double OMEGA0 = 2.0;

    
    public static final double ZETA = 1.05;

    
    public static final double MAX_DELTA_OMEGA = 0.40;

    
    public static final double DT = 0.05;

    










    public static double[] localTorqueImpulse(double qx, double qy, double qz, double qw,
                                              double[] currentUp, double[] targetUp,
                                              double[] angularVelocityW,
                                              double inertia, double dt) {
        if (currentUp == null || currentUp.length < 3
                || targetUp == null || targetUp.length < 3
                || angularVelocityW == null || angularVelocityW.length < 3) {
            return null;
        }
        for (int i = 0; i < 3; i++) {
            if (!Double.isFinite(currentUp[i]) || !Double.isFinite(targetUp[i])
                    || !Double.isFinite(angularVelocityW[i])) {
                return null;
            }
        }
        if (!Double.isFinite(qx) || !Double.isFinite(qy) || !Double.isFinite(qz)
                || !Double.isFinite(qw)) {
            return null;
        }
        double qn = Math.sqrt(qx * qx + qy * qy + qz * qz + qw * qw);
        if (!Double.isFinite(qn) || qn < 1.0e-9) {
            return null;
        }
        qx /= qn; qy /= qn; qz /= qn; qw /= qn;

        double[] cu = norm3(currentUp);
        double[] tu = norm3(targetUp);
        if (cu == null || tu == null) {
            return null;
        }
        
        double ex = cu[1] * tu[2] - cu[2] * tu[1];
        double ey = cu[2] * tu[0] - cu[0] * tu[2];
        double ez = cu[0] * tu[1] - cu[1] * tu[0];
        if (!Double.isFinite(ex) || !Double.isFinite(ey) || !Double.isFinite(ez)) {
            return null;
        }
        double I = (Double.isFinite(inertia) && inertia > 0.0) ? inertia : 1.0;
        double d = (Double.isFinite(dt) && dt > 0.0) ? dt : DT;
        double kp = OMEGA0 * OMEGA0;
        double kd = 2.0 * ZETA * OMEGA0;

        
        
        
        
        double wAlong = angularVelocityW[0] * cu[0]
                + angularVelocityW[1] * cu[1] + angularVelocityW[2] * cu[2];
        double wxTilt = angularVelocityW[0] - wAlong * cu[0];
        double wyTilt = angularVelocityW[1] - wAlong * cu[1];
        double wzTilt = angularVelocityW[2] - wAlong * cu[2];

        
        double lx = I * (kp * ex - kd * wxTilt) * d;
        double ly = I * (kp * ey - kd * wyTilt) * d;
        double lz = I * (kp * ez - kd * wzTilt) * d;
        if (!Double.isFinite(lx) || !Double.isFinite(ly) || !Double.isFinite(lz)) {
            return null;
        }
        
        double max = I * MAX_DELTA_OMEGA;
        double mag = Math.sqrt(lx * lx + ly * ly + lz * lz);
        if (mag > max && mag > 1.0e-12) {
            double s = max / mag;
            lx *= s; ly *= s; lz *= s;
        }
        
        
        
        
        
        
        
        return new double[]{lx, ly, lz};
    }

    private static double[] norm3(double[] v) {
        double len = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (!Double.isFinite(len) || len < 1.0e-9) {
            return null;
        }
        return new double[]{v[0] / len, v[1] / len, v[2] / len};
    }

    



    public static double scalarInertia(double[] m9) {
        if (m9 == null || m9.length < 9) {
            return Double.NaN;
        }
        double a = (m9[0] + m9[4] + m9[8]) / 3.0;
        return Double.isFinite(a) && a > 0.0 ? a : Double.NaN;
    }
}
