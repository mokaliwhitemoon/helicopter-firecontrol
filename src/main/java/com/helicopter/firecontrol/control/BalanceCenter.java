package com.helicopter.firecontrol.control;

import java.util.Map;























public final class BalanceCenter {

    private BalanceCenter() {
    }

    






    public static double[] resolve(java.util.List<double[]> liftRotorCenters,
                                   double[] fallback) {
        if (liftRotorCenters == null || liftRotorCenters.isEmpty()) {
            return fallback == null ? null : fallback.clone();
        }
        double sx = 0, sy = 0, sz = 0;
        int n = 0;
        for (double[] c : liftRotorCenters) {
            if (c == null || c.length < 3) {
                continue;
            }
            if (!Double.isFinite(c[0]) || !Double.isFinite(c[1]) || !Double.isFinite(c[2])) {
                continue;
            }
            sx += c[0];
            sy += c[1];
            sz += c[2];
            n++;
        }
        if (n == 0) {
            return fallback == null ? null : fallback.clone();
        }
        return new double[]{sx / n, sy / n, sz / n};
    }

    






    public static boolean isLiftRotor(String kind, String axis) {
        if ("GYROSCOPE".equals(kind) || "PROPELLER_UP".equals(kind)) {
            return true;
        }
        return "LIFT".equals(axis);
    }

    



    private static final Map<Object, double[]> CENTERS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    
    public static void set(Object owner, double[] center) {
        if (owner == null) {
            return;
        }
        synchronized (CENTERS) {
            if (center == null) {
                CENTERS.remove(owner);
            } else {
                CENTERS.put(owner, center.clone());
            }
        }
    }

    
    public static double[] get(Object owner) {
        if (owner == null) {
            return null;
        }
        synchronized (CENTERS) {
            double[] c = CENTERS.get(owner);
            return c == null ? null : c.clone();
        }
    }

    















    public static boolean isTiltAcceptable(double[] balanceCenterPlot,
                                           double[] physicalComPlot,
                                           double liftRadius) {
        if (balanceCenterPlot == null || balanceCenterPlot.length < 3
                || physicalComPlot == null || physicalComPlot.length < 3) {
            return false;   
        }
        double dx = physicalComPlot[0] - balanceCenterPlot[0];
        double dy = physicalComPlot[1] - balanceCenterPlot[1];
        double dz = physicalComPlot[2] - balanceCenterPlot[2];
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (!Double.isFinite(dist)) {
            return false;   
        }
        
        double r = Math.max(liftRadius, 0.5);
        return dist <= r;
    }

    
    public static void clear(Object owner) {
        if (owner == null) {
            return;
        }
        synchronized (CENTERS) {
            CENTERS.remove(owner);
        }
    }
}
