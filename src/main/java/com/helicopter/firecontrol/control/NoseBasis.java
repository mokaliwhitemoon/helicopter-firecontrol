package com.helicopter.firecontrol.control;



























public final class NoseBasis {

    
    public static final double ADJUST_STEP = 0.5;

    private NoseBasis() {
    }

    








    public static double[] forwardFrom(double headX, double headZ,
                                        double tailX, double tailZ) {
        double dx = headX - tailX;
        double dz = headZ - tailZ;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0e-6) {
            return null;   
        }
        return new double[]{dx / len, 0.0, dz / len};
    }

    







    public static double yawFrom(double[] forward) {
        if (forward == null || forward.length < 3) {
            return 0.0;
        }
        return Math.toDegrees(Math.atan2(-forward[0], -forward[2]));
    }

    








    













    public static double[] nudge(double x, double y, double z,
                                  int dirX, int dirY, int dirZ) {
        double nx = x + clampDir(dirX) * ADJUST_STEP;
        double ny = y + clampDir(dirY) * ADJUST_STEP;
        double nz = z + clampDir(dirZ) * ADJUST_STEP;
        return new double[]{nx, ny, nz};
    }

    private static int clampDir(int d) {
        return Math.max(-1, Math.min(1, d));
    }

    




    public static boolean isValidPair(double headX, double headZ,
                                       double tailX, double tailZ) {
        double dx = headX - tailX;
        double dz = headZ - tailZ;
        return dx * dx + dz * dz > 1.0e-6;
    }
}
