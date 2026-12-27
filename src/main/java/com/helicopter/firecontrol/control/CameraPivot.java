package com.helicopter.firecontrol.control;






























public final class CameraPivot {

    





    public static final double MAX_OFFSET = 4.0;

    






    public static final double SMOOTHING = 0.35;

    private CameraPivot() {
    }

    






    public static double[] centerOf(double minX, double minY, double minZ,
                                    double maxX, double maxY, double maxZ) {
        if (!Double.isFinite(minX) || !Double.isFinite(minY) || !Double.isFinite(minZ)
                || !Double.isFinite(maxX) || !Double.isFinite(maxY) || !Double.isFinite(maxZ)) {
            return null;
        }
        return new double[]{
                (minX + maxX) * 0.5,
                (minY + maxY) * 0.5,
                (minZ + maxZ) * 0.5
        };
    }

    










    public static double[] offset(double pivotX, double pivotY, double pivotZ,
                                  double camX, double camY, double camZ) {
        if (!Double.isFinite(pivotX) || !Double.isFinite(pivotY) || !Double.isFinite(pivotZ)
                || !Double.isFinite(camX) || !Double.isFinite(camY) || !Double.isFinite(camZ)) {
            return null;
        }
        double dx = pivotX - camX;
        double dy = pivotY - camY;
        double dz = pivotZ - camZ;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (!Double.isFinite(len)) {
            return null;
        }
        if (len > MAX_OFFSET) {
            double s = MAX_OFFSET / len;
            dx *= s;
            dy *= s;
            dz *= s;
        }
        return new double[]{dx, dy, dz};
    }

    







    public static double[] smooth(double[] current, double[] target, double factor) {
        double f = Double.isFinite(factor) ? Math.max(0.0, Math.min(1.0, factor)) : 1.0;

        
        if (target == null) {
            if (current == null) {
                return null;
            }
            double[] out = new double[3];
            for (int i = 0; i < 3; i++) {
                out[i] = current[i] * (1.0 - f);
            }
            return out;
        }

        if (current == null || current.length < 3) {
            return new double[]{target[0] * f, target[1] * f, target[2] * f};
        }

        double[] out = new double[3];
        for (int i = 0; i < 3; i++) {
            out[i] = current[i] + (target[i] - current[i]) * f;
        }
        return out;
    }

    
    public static boolean isNegligible(double[] offset) {
        if (offset == null || offset.length < 3) {
            return true;
        }
        double len2 = offset[0] * offset[0] + offset[1] * offset[1] + offset[2] * offset[2];
        return len2 < 1.0e-6;
    }
}
