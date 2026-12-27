package com.helicopter.firecontrol.control;

import java.util.List;



































public final class ZeroVerify {

    private ZeroVerify() {
    }

    
    public enum ZeroState {
        
        VERIFIED_ZERO,
        
        FAIL,
        
        UNKNOWN
    }

    













    public record ReadResult(boolean ok, double fx, double fy, double fz, String reason) {

        
        public static ReadResult failed(String why) {
            return new ReadResult(false, Double.NaN, Double.NaN, Double.NaN,
                    why == null ? "未知原因" : why);
        }

        
        public boolean readOk() {
            return ok;
        }
    }

    











    public record TargetVerify(String id, boolean attempted, boolean cutOk, boolean readOk,
                               double fx, double fy, double fz,
                               ZeroState state, String detail) {
        public boolean verifiedZero() {
            return state == ZeroState.VERIFIED_ZERO;
        }

        
        public double magnitudeForLog() {
            return ZeroVerify.magnitudeForLog(fx, fy, fz);
        }
    }

    












    public static ZeroState judge(boolean attempted, boolean cutOk, boolean readOk,
                                  double fx, double fy, double fz) {
        
        if (!readOk) {
            return ZeroState.UNKNOWN;
        }
        if (!Double.isFinite(fx) || !Double.isFinite(fy) || !Double.isFinite(fz)) {
            return ZeroState.FAIL;
        }
        
        
        if (!(fx == 0.0 && fy == 0.0 && fz == 0.0)) {
            return ZeroState.FAIL;
        }
        
        if (!attempted || !cutOk) {
            return ZeroState.UNKNOWN;
        }
        return ZeroState.VERIFIED_ZERO;
    }

    
    public static TargetVerify target(String id, boolean attempted, boolean cutOk, boolean readOk,
                                      double fx, double fy, double fz, String detail) {
        return new TargetVerify(id, attempted, cutOk, readOk, fx, fy, fz,
                judge(attempted, cutOk, readOk, fx, fy, fz), detail);
    }

    





    public static TargetVerify fromRead(String id, boolean attempted, boolean cutOk,
                                        ReadResult read, String detail) {
        if (read == null) {
            return new TargetVerify(id, attempted, cutOk, false,
                    Double.NaN, Double.NaN, Double.NaN, ZeroState.UNKNOWN,
                    detail + "; 读回结果为空");
        }
        String why = read.ok() ? detail
                : detail + (detail.isEmpty() ? "" : "; ") + read.reason();
        return new TargetVerify(id, attempted, cutOk, read.ok(),
                read.fx(), read.fy(), read.fz(),
                judge(attempted, cutOk, read.ok(), read.fx(), read.fy(), read.fz()), why);
    }

    
    public static TargetVerify unreadable(String id, boolean attempted, boolean cutOk,
                                          String detail) {
        return fromRead(id, attempted, cutOk, ReadResult.failed(detail), "");
    }

    
    public static boolean allZeroed(List<TargetVerify> targets, String error) {
        if (error != null || targets == null || targets.isEmpty()) {
            return false;
        }
        for (TargetVerify t : targets) {
            if (t == null || !t.verifiedZero()) {
                return false;
            }
        }
        return true;
    }

    
    public static int problemCount(List<TargetVerify> targets, String error) {
        if (targets == null) {
            return error != null ? 1 : 0;
        }
        int n = error != null ? 1 : 0;
        for (TargetVerify t : targets) {
            if (t == null || !t.verifiedZero()) {
                n++;
            }
        }
        return n;
    }

    
    public static String summary(List<TargetVerify> targets, String error) {
        if (error != null) {
            return "EXCEPTION:" + error;
        }
        if (targets == null || targets.isEmpty()) {
            return "NO_TARGETS";
        }
        return allZeroed(targets, null) ? "VERIFIED_ZERO(" + targets.size() + ")"
                : "PROBLEM(" + problemCount(targets, null) + "/" + targets.size() + ")";
    }

    
    
    

    






    public static ReadResult readComponents(double[] force, String whyIfMissing) {
        if (force == null) {
            return ReadResult.failed(whyIfMissing == null || whyIfMissing.isEmpty()
                    ? "分配力数组为null" : whyIfMissing);
        }
        if (force.length < 3) {
            return ReadResult.failed("分配力数组长度" + force.length + "<3");
        }
        return new ReadResult(true, force[0], force[1], force[2], "");
    }

    






    public static boolean magnitudeAvailable(double fx, double fy, double fz) {
        return !Double.isNaN(fx) && !Double.isNaN(fy) && !Double.isNaN(fz);
    }

    
    
    

    





    public static double magnitudeForLog(double fx, double fy, double fz) {
        if (!magnitudeAvailable(fx, fy, fz)) {
            return Double.NaN;
        }
        return Math.sqrt(fx * fx + fy * fy + fz * fz);
    }

    
    public static String fmtNum(double v) {
        if (v == 0.0) {
            return "0.0";
        }
        if (!Double.isFinite(v)) {
            return String.valueOf(v);
        }
        if (Math.abs(v) < 1.0e-6) {
            return String.format(java.util.Locale.ROOT, "%.3e", v);
        }
        if (Math.abs(v) >= 1000.0) {
            return String.format(java.util.Locale.ROOT, "%.1f", v);
        }
        return String.format(java.util.Locale.ROOT, "%.4f", v);
    }
}
