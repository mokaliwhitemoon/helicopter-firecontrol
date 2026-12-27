package com.helicopter.firecontrol.control;

import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;










public final class AttitudeSolver {

    
    public static final Vector3d WORLD_UP = new Vector3d(0.0, 1.0, 0.0);

    private AttitudeSolver() {
    }

    














    



    private static final double NEAR_VERTICAL_HORIZ_EPS = 0.02;

    public static Quaterniond solveTarget(Vector3dc lookDir, boolean allowRoll, double rollDeg) {
        return solveTarget(lookDir, allowRoll, rollDeg, 0.0);
    }

    













    public static Quaterniond solveTarget(Vector3dc lookDir, boolean allowRoll, double rollDeg,
                                          double fallbackYawRad) {
        Vector3d forward = new Vector3d(lookDir);
        if (forward.lengthSquared() < 1.0e-12) {
            forward.set(0.0, 0.0, -1.0);
        }
        forward.normalize();

        double fallbackYaw = Double.isFinite(fallbackYawRad) ? fallbackYawRad : 0.0;
        
        boolean unlimitedPitch = allowRoll;
        double limitDeg = unlimitedPitch ? 90.0 : FlightLimits.MAX_PITCH_DEG;
        double maxY = Math.sin(Math.toRadians(limitDeg));

        
        Vector3d horizontal = new Vector3d(forward.x, 0.0, forward.z);
        double horizLen = horizontal.length();
        double yawForDegenerate = horizLen < NEAR_VERTICAL_HORIZ_EPS ? fallbackYaw : Double.NaN;

        if (horizLen < 1.0e-6) {
            
            double y = clamp(forward.y, -1.0, 1.0);
            if (!unlimitedPitch && Math.abs(y) > maxY) {
                y = y > 0 ? maxY : -maxY;
            }
            double h = Math.sqrt(Math.max(0.0, 1.0 - y * y));
            forward.set(Math.sin(fallbackYaw) * h, y, -Math.cos(fallbackYaw) * h);
            forward.normalize();
        } else {
            double currentY = forward.y;
            if (!unlimitedPitch && (currentY > maxY || currentY < -maxY)) {
                double clampedY = currentY > 0 ? maxY : -maxY;
                double scale = Math.sqrt(Math.max(0.0, 1.0 - clampedY * clampedY)) / horizLen;
                forward.set(horizontal.x * scale, clampedY, horizontal.z * scale);
                forward.normalize();
            }
            
        }

        
        
        
        double yaw;
        if (Double.isFinite(yawForDegenerate)) {
            yaw = yawForDegenerate;
        } else {
            double h2 = Math.hypot(forward.x, forward.z);
            yaw = h2 < NEAR_VERTICAL_HORIZ_EPS ? fallbackYaw : Math.atan2(forward.x, -forward.z);
        }
        double pitch = Math.asin(clamp(forward.y, -1.0, 1.0));
        double roll = Math.toRadians(allowRoll ? rollDeg : 0.0);

        Quaterniond qYaw = axisAngleY(yaw);
        Quaterniond qPitch = axisAngleX(pitch);
        Quaterniond qRoll = axisAngleZ(roll);

        return multiply(multiply(qYaw, qPitch), qRoll);
    }

    


    public static double clampPitch(Vector3dc forward, boolean limitOverride) {
        double pitch = Math.toDegrees(Math.asin(clamp(forward.y(), -1.0, 1.0)));
        double limit = limitOverride ? FlightLimits.UNLIMITED_DEG : FlightLimits.MAX_PITCH_DEG;
        if (pitch > limit) {
            return limit;
        }
        if (pitch < -limit) {
            return -limit;
        }
        return pitch;
    }

    


    private static Vector3d applyPitchLimit(Vector3d forward, double allowedPitchDeg) {
        double maxY = Math.sin(Math.toRadians(allowedPitchDeg));
        if (forward.y > maxY) {
            forward.y = maxY;
            forward.normalize();
        } else if (forward.y < -maxY) {
            forward.y = -maxY;
            forward.normalize();
        }
        return forward;
    }
    




    public static Quaterniond buildOrientation(Vector3dc forward, double rollDeg) {
        Vector3d f = new Vector3d(forward).normalize();

        double yaw = Math.atan2(f.x, -f.z);
        
        double pitch = Math.asin(clamp(f.y, -1.0, 1.0));
        double roll = Math.toRadians(rollDeg);

        Quaterniond qYaw = axisAngleY(yaw);
        Quaterniond qPitch = axisAngleX(pitch);
        Quaterniond qRoll = axisAngleZ(roll);

        return multiply(multiply(qYaw, qPitch), qRoll);
    }

    





    public static Quaterniond axisAngleX(double radians) {
        double half = radians * 0.5;
        return new Quaterniond(Math.sin(half), 0.0, 0.0, Math.cos(half));
    }

    
    public static Quaterniond axisAngleY(double radians) {
        double half = radians * 0.5;
        return new Quaterniond(0.0, Math.sin(half), 0.0, Math.cos(half));
    }

    
    public static Quaterniond axisAngleZ(double radians) {
        double half = radians * 0.5;
        return new Quaterniond(0.0, 0.0, Math.sin(half), Math.cos(half));
    }

    



    public static Quaterniond multiply(Quaterniond a, Quaterniond b) {
        double x = a.w * b.x + a.x * b.w + a.y * b.z - a.z * b.y;
        double y = a.w * b.y - a.x * b.z + a.y * b.w + a.z * b.x;
        double z = a.w * b.z + a.x * b.y - a.y * b.x + a.z * b.w;
        double w = a.w * b.w - a.x * b.x - a.y * b.y - a.z * b.z;
        return new Quaterniond(x, y, z, w).normalize();
    }

    





    public static Vector3d forwardFromOrientation(Quaterniond orientation) {
        return rotate(new Vector3d(0.0, 0.0, -1.0), orientation);
    }

    


    public static Vector3d upFromOrientation(Quaterniond orientation) {
        return rotate(new Vector3d(0.0, 1.0, 0.0), orientation);
    }

    








    public static Vector3d rotate(Vector3d v, Quaterniond q) {
        double qx = q.x, qy = q.y, qz = q.z, qw = q.w;

        
        double tx = 2.0 * (qy * v.z - qz * v.y);
        double ty = 2.0 * (qz * v.x - qx * v.z);
        double tz = 2.0 * (qx * v.y - qy * v.x);

        
        double rx = v.x + qw * tx + (qy * tz - qz * ty);
        double ry = v.y + qw * ty + (qz * tx - qx * tz);
        double rz = v.z + qw * tz + (qx * ty - qy * tx);

        return new Vector3d(rx, ry, rz);
    }

    








    public static double[] pitchYawRoll(Quaterniond orientation) {
        Quaterniond q = new Quaterniond(orientation).normalize();

        
        Vector3d forward = rotate(new Vector3d(0, 0, -1), q);
        Vector3d up = rotate(new Vector3d(0, 1, 0), q);

        double pitch = Math.toDegrees(Math.asin(clamp(forward.y, -1.0, 1.0)));
        double yaw = Math.toDegrees(Math.atan2(forward.x, -forward.z));

        
        Vector3d refUp = new Vector3d(0, 1, 0).fma(-forward.dot(new Vector3d(0, 1, 0)), forward);
        if (refUp.lengthSquared() < 1.0e-9) {
            
            return new double[]{pitch, yaw, 0.0};
        }
        refUp.normalize();

        Vector3d actualUp = new Vector3d(up).fma(-up.dot(forward), forward);
        if (actualUp.lengthSquared() < 1.0e-9) {
            return new double[]{pitch, yaw, 0.0};
        }
        actualUp.normalize();

        
        double sin = forward.dot(refUp.cross(actualUp, new Vector3d()));
        double cos = clamp(refUp.dot(actualUp), -1.0, 1.0);
        double roll = Math.toDegrees(Math.atan2(sin, cos));

        return new double[]{pitch, yaw, roll};
    }

    


    public static Quaterniond conjugate(Quaterniond q) {
        return new Quaterniond(-q.x, -q.y, -q.z, q.w);
    }

    



    public static Vector3d rotationErrorWorld(Quaterniond current, Quaterniond target) {
        Quaterniond qErr = multiply(
                new Quaterniond(target).normalize(),
                conjugate(new Quaterniond(current).normalize()));
        if (qErr.w < 0.0) {
            qErr.x = -qErr.x;
            qErr.y = -qErr.y;
            qErr.z = -qErr.z;
            qErr.w = -qErr.w;
        }

        double sinHalf = Math.sqrt(qErr.x * qErr.x + qErr.y * qErr.y + qErr.z * qErr.z);
        if (sinHalf < 1.0e-9) {
            return new Vector3d();
        }
        double angle = 2.0 * Math.atan2(sinHalf, qErr.w);
        return new Vector3d(qErr.x / sinHalf, qErr.y / sinHalf, qErr.z / sinHalf).mul(angle);
    }

    






    public static Quaterniond slerp(Quaterniond from, Quaterniond to, double t) {
        double tt = clamp(t, 0.0, 1.0);
        Quaterniond a = new Quaterniond(from).normalize();
        Quaterniond b = new Quaterniond(to).normalize();

        double dot = a.x * b.x + a.y * b.y + a.z * b.z + a.w * b.w;
        
        if (dot < 0.0) {
            b.set(-b.x, -b.y, -b.z, -b.w);
            dot = -dot;
        }
        dot = clamp(dot, -1.0, 1.0);

        double w1;
        double w2;
        if (dot > 0.9995) {
            
            w1 = 1.0 - tt;
            w2 = tt;
        } else {
            double theta = Math.acos(dot);
            double sinTheta = Math.sin(theta);
            w1 = Math.sin((1.0 - tt) * theta) / sinTheta;
            w2 = Math.sin(tt * theta) / sinTheta;
        }

        return new Quaterniond(
                a.x * w1 + b.x * w2,
                a.y * w1 + b.y * w2,
                a.z * w1 + b.z * w2,
                a.w * w1 + b.w * w2
        ).normalize();
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}
