package com.helicopter.firecontrol.control;

import org.joml.Vector3d;






















public final class ForceSanitizer {

    private ForceSanitizer() {
    }

    






    public static final double MAX_FORCE_PER_AXIS = 1.0e6;

    
    public static final double MAX_POS_ABS = 1.0e7;

    





    public static boolean sanitize(Vector3d force) {
        if (force == null) {
            return false;
        }
        
        if (!Double.isFinite(force.x) || !Double.isFinite(force.y) || !Double.isFinite(force.z)) {
            force.set(0, 0, 0);
            return false;
        }
        
        if (Math.abs(force.x) > MAX_FORCE_PER_AXIS
                || Math.abs(force.y) > MAX_FORCE_PER_AXIS
                || Math.abs(force.z) > MAX_FORCE_PER_AXIS) {
            force.set(0, 0, 0);
            return false;
        }
        return true;
    }

    







    public static boolean isPositionSane(Vector3d pos) {
        if (pos == null) {
            return false;
        }
        if (!Double.isFinite(pos.x) || !Double.isFinite(pos.y) || !Double.isFinite(pos.z)) {
            return false;
        }
        return Math.abs(pos.x) < MAX_POS_ABS
                && Math.abs(pos.y) < MAX_POS_ABS
                && Math.abs(pos.z) < MAX_POS_ABS;
    }

    





    public static Vector3d toSafeVector(double[] arr) {
        if (arr == null || arr.length < 3) {
            return null;
        }
        Vector3d v = new Vector3d(arr[0], arr[1], arr[2]);
        return sanitize(v) ? v : null;
    }
}
