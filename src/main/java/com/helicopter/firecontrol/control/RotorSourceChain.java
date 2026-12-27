package com.helicopter.firecontrol.control;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.LongUnaryOperator;




























public final class RotorSourceChain {

    
    public static final long NO_SOURCE = Long.MIN_VALUE;

    




    public static final int MAX_HOPS = 16;

    private RotorSourceChain() {
    }

    







    public static long[] walk(long start, LongUnaryOperator upstreamOf) {
        if (start == NO_SOURCE || upstreamOf == null) {
            return new long[0];
        }
        long[] buf = new long[MAX_HOPS];
        Set<Long> visited = new HashSet<>();
        long cur = start;
        int n = 0;
        while (n < MAX_HOPS) {
            if (!visited.add(cur)) {
                
                return new long[0];
            }
            buf[n++] = cur;
            long up = upstreamOf.applyAsLong(cur);
            if (up == NO_SOURCE) {
                long[] out = new long[n];
                System.arraycopy(buf, 0, out, 0, n);
                return out;
            }
            if (up == cur) {
                
                return new long[0];
            }
            cur = up;
        }
        
        return new long[0];
    }

    









    public static float scaleSourceSpeed(float sourceBase, double p) {
        if (!Float.isFinite(sourceBase) || sourceBase <= 0.0f) {
            return 0.0f;
        }
        if (!Double.isFinite(p)) {
            return 0.0f;
        }
        double v = sourceBase * p;
        if (!Double.isFinite(v)) {
            return 0.0f;
        }
        if (v > sourceBase) {
            v = sourceBase;
        }
        if (v < 0.0) {
            v = 0.0;
        }
        return (float) v;
    }

    

    









    public static final class RebindPass {
        public final int total;
        public final int ok;
        public final int rebound;
        public final int pending;
        public final int ignored;

        public RebindPass(int total, int ok, int rebound, int pending, int ignored) {
            this.total = total;
            this.ok = ok;
            this.rebound = rebound;
            this.pending = pending;
            this.ignored = ignored;
        }

        public boolean complete() {
            return pending == 0;
        }
    }

    public static RebindPass evaluateRebindPass(boolean[] loaded, boolean[] ourRotor, boolean[] boundMatches,
                                                boolean[] rebindSuccess) {
        if (loaded == null || ourRotor == null || boundMatches == null) {
            return new RebindPass(0, 0, 0, 1, 0);   
        }
        int n = loaded.length;
        int ok = 0, rebound = 0, pending = 0, ignored = 0;
        for (int i = 0; i < n; i++) {
            boolean l = loaded[i];
            boolean o = i < ourRotor.length && ourRotor[i];
            boolean b = i < boundMatches.length && boundMatches[i];
            boolean succ = rebindSuccess != null && i < rebindSuccess.length && rebindSuccess[i];
            if (!l) {
                pending++;
            } else if (!o) {
                ignored++;
            } else if (b) {
                ok++;
            } else if (succ) {
                rebound++;
            } else {
                pending++;
            }
        }
        return new RebindPass(n, ok, rebound, pending, ignored);
    }

    
    public static boolean liveClaimUsable(boolean ourRotor, boolean boundMatches) {
        return ourRotor && boundMatches;
    }

    





    public static boolean claimPerTick(Map<Long, Long> lastTick, long sourceKey, long tick) {
        if (lastTick == null) {
            return true;
        }
        
        final boolean[] claimed = {false};
        lastTick.compute(sourceKey, (k, prev) -> {
            if (prev != null && prev == tick) {
                claimed[0] = false;
                return prev;          
            }
            claimed[0] = true;
            return tick;              
        });
        return claimed[0];
    }

    





    public static float raiseSourceBase(float cached, float observed) {
        if (!Float.isFinite(observed) || observed <= 0.0f) {
            return Float.isFinite(cached) && cached > 0.0f ? cached : 0.0f;
        }
        if (!Float.isFinite(cached) || cached <= 0.0f) {
            return observed;
        }
        return Math.max(cached, observed);
    }

    

    





















    public static SignedStep signedNext(float currentSigned, float srcBase, float idleMag,
                                        float targetMag, float wantWorldSign,
                                        float sameStep, float flipStep, boolean reversing) {
        SignedStep out = new SignedStep();
        float b = Float.isFinite(srcBase) ? Math.abs(srcBase) : 0.0f;
        if (b <= 0.0f) {
            out.write = 0.0f;
            out.reversing = false;
            return out;
        }
        float idle = Float.isFinite(idleMag) ? Math.max(1.0e-3f, Math.min(b, idleMag)) : b;
        float target = Float.isFinite(targetMag) ? Math.max(idle, Math.min(b, targetMag)) : idle;
        float sign = wantWorldSign < 0.0f ? -1.0f : 1.0f;
        float cur = Float.isFinite(currentSigned) ? currentSigned : 0.0f;
        float curMag = Math.abs(cur);
        float curSign = cur < 0.0f ? -1.0f : (cur > 0.0f ? 1.0f : 0.0f);
        float eps = 1.0e-4f;
        float stepSame = Float.isFinite(sameStep) ? Math.max(0.5f, sameStep) : Math.max(2.0f, b * 0.04f);
        float stepFlip = Float.isFinite(flipStep) ? Math.max(1.0f, flipStep) : Math.max(6.0f, b * 0.15f);

        
        if (curMag <= eps || curSign == 0.0f) {
            out.write = sign * idle;
            out.flip = false;
            out.reversing = true;
            return out;
        }
        if (curSign == sign) {
            
            boolean goingUp = target > curMag + eps;
            float step = (reversing && goingUp) ? stepFlip : stepSame;
            float mag;
            if (Math.abs(target - curMag) <= step || Math.abs(target - curMag) <= eps) {
                mag = target;
            } else if (target > curMag) {
                mag = Math.min(target, curMag + step);
            } else {
                mag = Math.max(target, curMag - step);
            }
            mag = Math.max(idle, Math.min(b, mag));
            out.write = sign * mag;
            out.flip = false;
            out.reversing = reversing && Math.abs(mag - target) > eps;
            return out;
        }
        
        if (curMag > idle + eps) {
            float mag = Math.max(idle, Math.min(b, curMag - stepFlip));
            out.write = curSign * mag;
            out.flip = false;
            out.reversing = true;
            return out;
        }
        out.write = sign * idle;   
        out.flip = true;
        out.reversing = true;
        return out;
    }

    
    public static final class SignedStep {
        
        public float write = 0.0f;
        
        public boolean flip = false;
        
        public boolean reversing = false;
    }

    







    public static String liftVerdict(int liftControllers, boolean dupLift) {
        return (liftControllers == 1 && !dupLift) ? "LIFT_OK" : "LIFT_CONFLICT";
    }

    











    public static float naturalDirectionStep(float known, float lastTargetSigned, float genSign, float genMag) {
        if (!Float.isFinite(genSign) || genSign == 0.0f || !Float.isFinite(genMag) || genMag <= 1.0e-4f) {
            return Float.isFinite(known) ? known : 0.0f;
        }
        float g = genSign > 0.0f ? 1.0f : -1.0f;
        if (!Float.isFinite(known) || known == 0.0f) {
            return g;
        }
        float k = known > 0.0f ? 1.0f : -1.0f;
        if (g == k) {
            return k;
        }
        float last = (Float.isFinite(lastTargetSigned) && lastTargetSigned != 0.0f)
                ? (lastTargetSigned > 0.0f ? 1.0f : -1.0f) : 0.0f;
        
        if (last != 0.0f && g == last) {
            return k;
        }
        
        return g;
    }

    



    public static float mappedWriteSign(float sourceNaturalDir, float desiredWorldSign) {
        float d = (Float.isFinite(sourceNaturalDir) && sourceNaturalDir != 0.0f)
                ? (sourceNaturalDir > 0.0f ? 1.0f : -1.0f) : 0.0f;
        float w = (Float.isFinite(desiredWorldSign) && desiredWorldSign != 0.0f)
                ? (desiredWorldSign > 0.0f ? 1.0f : -1.0f) : 0.0f;
        if (d == 0.0f || w == 0.0f) {
            return 0.0f;
        }
        return d * w;
    }

    






    public static String sideVerdict(int liftCount, int sideCount, boolean dup) {
        return (liftCount == 0 && sideCount == 1 && !dup) ? "SIDE_EXCLUSIVE" : "SIDE_BLOCKED";
    }

    





    public static String noSourceRootKind(boolean networkPresent, boolean hasKineticNeighbour) {
        if (networkPresent) {
            return "NO_SOURCE";
        }
        return hasKineticNeighbour ? "NO_SOURCE" : "ISOLATED";
    }

    




    public static boolean topologyWriteCapable(String verdictName) {
        return "LIFT_OK".equals(verdictName)
                || "SIDE_EXCLUSIVE".equals(verdictName)
                || "ISOLATED".equals(verdictName);
    }

    





    public static boolean isolatedGroupBlocked(boolean unknownNetworkFailure, boolean anyIssueNetworkIdNull) {
        return unknownNetworkFailure || anyIssueNetworkIdNull;
    }
}
