package com.helicopter.firecontrol.control;

import org.joml.Vector3d;

import java.util.List;


























public final class BalanceDiagnostics {

    private BalanceDiagnostics() {
    }

    
    public static final double MARGIN_WARN = 0.20;

    
    public enum Status {
        
        NO_THRUSTERS,
        
        OK,
        
        MARGINAL,
        
        FAILED
    }

    







    public record Diagnosis(Status status, double margin, Vector3d offset, String hint) {

        public boolean needsAttention() {
            return status == Status.MARGINAL || status == Status.FAILED;
        }
    }

    






    public static Diagnosis evaluate(List<Vector3d> thrusterPositions, Vector3d centerOfMass) {
        if (thrusterPositions == null || thrusterPositions.isEmpty()) {
            return new Diagnosis(Status.NO_THRUSTERS, 0.0, new Vector3d(), "");
        }
        if (centerOfMass == null) {
            return new Diagnosis(Status.OK, 1.0, new Vector3d(), "");
        }

        
        Vector3d mean = new Vector3d();
        for (Vector3d p : thrusterPositions) {
            mean.add(p);
        }
        mean.div(thrusterPositions.size());

        
        
        
        double radius = 0.0;
        for (Vector3d p : thrusterPositions) {
            radius = Math.max(radius, p.distance(mean));
        }
        if (radius < 1.0e-6) {
            
            return new Diagnosis(Status.MARGINAL, 0.0,
                    new Vector3d(centerOfMass).sub(mean),
                    "推力器全挤在一起，无法产生配平力矩");
        }

        
        Vector3d offset = new Vector3d(centerOfMass).sub(mean);
        double dist = offset.length();

        
        double margin = 1.0 - dist / radius;

        
        if (margin < 0.0) {
            return new Diagnosis(Status.FAILED, margin, offset,
                    "重心超出推力器范围 " + String.format("%.1f", dist - radius)
                            + " 格（" + directionName(offset) + "），请把重物移向"
                            + oppositeName(offset) + "或把推力器移向" + directionName(offset));
        }
        if (margin < MARGIN_WARN) {
            return new Diagnosis(Status.MARGINAL, margin, offset,
                    "配平余量仅 " + String.format("%.0f", margin * 100)
                            + "%，重心偏向" + directionName(offset) + "，建议调整布局");
        }
        return new Diagnosis(Status.OK, margin, offset, "");
    }

    
    private static String directionName(Vector3d offset) {
        double ax = Math.abs(offset.x);
        double ay = Math.abs(offset.y);
        double az = Math.abs(offset.z);

        
        if (ax < 0.3 && az < 0.3 && ay > 0.3) {
            return offset.y > 0 ? "上方" : "下方";
        }
        if (ax >= az) {
            return offset.x > 0 ? "东侧(+X)" : "西侧(-X)";
        }
        return offset.z > 0 ? "南侧(+Z)" : "北侧(-Z)";
    }

    





    private static String oppositeName(Vector3d offset) {
        double ax = Math.abs(offset.x);
        double ay = Math.abs(offset.y);
        double az = Math.abs(offset.z);

        if (ax < 0.3 && az < 0.3 && ay > 0.3) {
            return offset.y > 0 ? "下方" : "上方";
        }
        if (ax >= az) {
            return offset.x > 0 ? "西边" : "东边";
        }
        return offset.z > 0 ? "北边" : "南边";
    }
}
