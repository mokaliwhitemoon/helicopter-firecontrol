package com.helicopter.firecontrol.control;











public final class WtTable {

    private WtTable() {
    }

    






    public static double eval2(double[] table, double x, double fallback) {
        if (table == null || table.length < 4) {
            return fallback;
        }
        double x0 = table[0], y0 = table[1], x1 = table[2], y1 = table[3];
        if (!Double.isFinite(x0) || !Double.isFinite(y0) || !Double.isFinite(x1)
                || !Double.isFinite(y1) || !Double.isFinite(x)) {
            return fallback;
        }
        if (Math.abs(x1 - x0) < 1.0e-12) {
            return y0;   
        }
        double u = (x - x0) / (x1 - x0);
        if (u < 0.0) {
            u = 0.0;
        } else if (u > 1.0) {
            u = 1.0;
        }
        return y0 + (y1 - y0) * u;
    }

    






    public static double yawRateTargetDegPerSec(double yawErrDeg, double[] table) {
        double[] t = (table != null && table.length >= 4) ? table : DEFAULT_YAW_TO_RATE;
        return eval2(t, yawErrDeg, 0.0);
    }

    






    public static double bankTargetDeg(double yawErrDeg, double[] table) {
        double[] t = (table != null && table.length >= 4) ? table : DEFAULT_HEADING_TO_ROLL;
        
        double v = eval2(t, Math.abs(yawErrDeg), 0.0);
        return yawErrDeg >= 0.0 ? v : -v;
    }

    
    public static final double[] DEFAULT_YAW_TO_RATE = {0.0, 0.0, 14.0, 40.0};

    
    public static final double[] DEFAULT_HEADING_TO_ROLL = {3.0, 0.0, 60.0, 45.0};

    
    public static final double[] DEFAULT_HEADING_TO_ROLL_IAS = {10.0, 0.0, 120.0, 1.0};

    
    public static final double[] DEFAULT_YAW_RATE_MULT_BY_REQ_ROLL = {0.0, 1.0, 55.0, 0.2};

    
    public static final double[] DEFAULT_THROTTLE_TO_YAW = {0.0, 1.0, 1.0, 0.9};
}
