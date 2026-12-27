package com.helicopter.firecontrol.control;

import org.joml.Vector3d;





















public final class TiltGeometry {

    private TiltGeometry() {
    }

    


    public static double angleDeg(Vector3d a, Vector3d b) {
        if (a == null || b == null) {
            return -1.0;
        }
        double la = a.length();
        double lb = b.length();
        if (la < 1.0e-9 || lb < 1.0e-9) {
            return -1.0;
        }
        double dot = (a.x * b.x + a.y * b.y + a.z * b.z) / (la * lb);
        dot = Math.max(-1.0, Math.min(1.0, dot));
        return Math.toDegrees(Math.acos(dot));
    }

    









    public static Vector3d worldUpInBody(org.joml.Quaterniondc q, Vector3d worldUp) {
        if (q == null) {
            return new Vector3d(worldUp);
        }
        return new org.joml.Quaterniond(q).conjugate().transform(new Vector3d(worldUp));
    }

    














    public static Verdict classify(Vector3d tiltVector, Vector3d blockNormal,
                                   Vector3d bodyUpInBody, double toleranceDeg) {
        double toWorldUp = angleDeg(tiltVector, bodyUpInBody);
        double toBody    = angleDeg(tiltVector, blockNormal);

        if (toWorldUp >= 0 && toWorldUp <= toleranceDeg) {
            return new Verdict(Verdict.Kind.TRACKS_WORLD_UP, toWorldUp, toBody);
        }
        if (toBody >= 0 && toBody <= toleranceDeg) {
            return new Verdict(Verdict.Kind.TRACKS_BODY, toWorldUp, toBody);
        }
        
        return new Verdict(Verdict.Kind.INDEPENDENT, toWorldUp, toBody);
    }

    
    public record Verdict(Kind kind, double angleToWorldUpDeg, double angleToBodyDeg) {

        
        public enum Kind {
            
            TRACKS_WORLD_UP,
            
            TRACKS_BODY,
            
            INDEPENDENT
        }

        
        public String describe() {
            return switch (kind) {
                case TRACKS_WORLD_UP -> "跟随世界竖直（自动回正生效）";
                case TRACKS_BODY -> "跟随机身（机身倾斜→推力倾斜，可行）";
                case INDEPENDENT -> "独立目标（倾斜被外部设置）";
            };
        }
    }

    














    public static Vector3d solveThrustDir(double pitchIn, double rollIn, double maxTiltDeg) {
        double p = clamp(pitchIn) * Math.toRadians(maxTiltDeg);
        double r = clamp(rollIn) * Math.toRadians(maxTiltDeg);
        
        double x = Math.sin(r);
        double z = -Math.sin(p);
        double y = Math.sqrt(Math.max(0.0, 1.0 - x * x - z * z));
        Vector3d v = new Vector3d(x, y, z);
        return v.lengthSquared() < 1.0e-12 ? new Vector3d(0, 1, 0) : v.normalize();
    }

    private static double clamp(double v) {
        if (!Double.isFinite(v)) {
            return 0.0;
        }
        return Math.max(-1.0, Math.min(1.0, v));
    }
}
