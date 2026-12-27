package com.helicopter.firecontrol.control;










































public final class AttitudeTarget {

    











    public static final double MAX_TILT_DEG = 22.5;

    





























    public static double smoothTilt(double currentDeg, double targetDeg, double dtSeconds) {
        if (!Double.isFinite(currentDeg)) {
            return 0.0;
        }
        if (!Double.isFinite(targetDeg)) {
            return currentDeg;
        }
        if (!Double.isFinite(dtSeconds) || dtSeconds <= 0.0) {
            return currentDeg;
        }
        double diff = targetDeg - currentDeg;
        if (Math.abs(diff) < 1.0e-6) {
            return targetDeg;
        }
        
        boolean increasing = Math.abs(targetDeg) > Math.abs(currentDeg);
        double seconds = increasing ? TILT_ATTACK_SECONDS : TILT_RELEASE_SECONDS;
        double maxStep = MAX_TILT_DEG * dtSeconds / Math.max(0.05, seconds);
        if (Math.abs(diff) <= maxStep) {
            return targetDeg;
        }
        return currentDeg + Math.signum(diff) * maxStep;
    }

    





    public static final double TILT_ATTACK_SECONDS = 0.15;

    





    public static final double TILT_RELEASE_SECONDS = 0.20;

    














    public static final double HEAD_AIM_MAX_DEG = 45.0;

    
    private static double clampTo(double deg, double max) {
        if (!Double.isFinite(deg)) {
            return 0.0;
        }
        return Math.max(-max, Math.min(max, deg));
    }

    






    public static final long COMMAND_TTL_MS = 750L;

    
    private static final class Command {
        final double[] up;
        final long stamp;

        Command(double[] up, long stamp) {
            this.up = up;
            this.stamp = stamp;
        }
    }

    











    private static final java.util.Map<Object, Command> COMMANDS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private AttitudeTarget() {
    }

    





    public static void setCurrentUp(Object owner, double[] up) {
        if (owner == null) {
            return;
        }
        synchronized (COMMANDS) {
            if (up == null) {
                COMMANDS.remove(owner);
            } else {
                COMMANDS.put(owner, new Command(up.clone(), System.currentTimeMillis()));
            }
        }
    }

    







    public static void clearCurrentUp(Object owner) {
        if (owner == null) {
            return;
        }
        synchronized (COMMANDS) {
            COMMANDS.remove(owner);
        }
    }

    



    public static void forceStampForTest(Object owner, long stampMillis) {
        if (owner == null) {
            return;
        }
        synchronized (COMMANDS) {
            Command c = COMMANDS.get(owner);
            if (c != null) {
                COMMANDS.put(owner, new Command(c.up, stampMillis));
            }
        }
    }

    



    public static void refreshStamp(Object owner) {
        if (owner == null) {
            return;
        }
        synchronized (COMMANDS) {
            Command c = COMMANDS.get(owner);
            if (c != null) {
                COMMANDS.put(owner, new Command(c.up, System.currentTimeMillis()));
            }
        }
    }

    





    public static double[] currentUpVector(Object owner) {
        if (owner == null) {
            return null;
        }
        Command c;
        synchronized (COMMANDS) {
            c = COMMANDS.get(owner);
        }
        if (c == null) {
            return null;
        }
        if (System.currentTimeMillis() - c.stamp > COMMAND_TTL_MS) {
            
            
            
            
            clearCurrentUp(owner);
            return null;   
        }
        return c.up;
    }

    









    public static boolean isExpired(Object owner) {
        if (owner == null) {
            return true;
        }
        Command c;
        synchronized (COMMANDS) {
            c = COMMANDS.get(owner);
        }
        if (c == null) {
            return true;
        }
        return System.currentTimeMillis() - c.stamp > COMMAND_TTL_MS;
    }

    
    
    
    
    

    
    public static final int PEEK_UNAVAILABLE = -1;
    
    public static final int PEEK_ABSENT = 0;
    
    public static final int PEEK_VALID = 1;
    
    public static final int PEEK_EXPIRED = 2;

    
    public static final class PeekSnapshot {
        public final int state;
        public final double[] up;

        public PeekSnapshot(int state, double[] up) {
            this.state = state;
            this.up = up;
        }
    }

    






    public static PeekSnapshot peekCurrentUp(Object owner) {
        if (owner == null) {
            return new PeekSnapshot(PEEK_UNAVAILABLE, null);
        }
        synchronized (COMMANDS) {
            Command c = COMMANDS.get(owner);
            if (c == null) {
                return new PeekSnapshot(PEEK_ABSENT, null);
            }
            boolean expired = System.currentTimeMillis() - c.stamp > COMMAND_TTL_MS;
            double[] snap = c.up == null ? null : java.util.Arrays.copyOf(c.up, c.up.length);
            return new PeekSnapshot(expired ? PEEK_EXPIRED : PEEK_VALID, snap);
        }
    }

    








    public static double[] upVector(double forwardInput, double lateralInput) {
        return upVector(forwardInput, lateralInput, 0.0, 0.0, false);
    }

    





































    public static double[] upVector(double forwardInput, double lateralInput,
                                     double lookPitchDeg, double lookYawDeg,
                                     boolean useHeadAim) {
        double pitchDeg;
        double rollDeg;

        if (useHeadAim && Double.isFinite(lookPitchDeg) && Double.isFinite(lookYawDeg)) {
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            double headMax = HEAD_AIM_MAX_DEG;

            
            pitchDeg = clampTo(-lookPitchDeg, headMax);

            
            rollDeg = clampTo(lookYawDeg, headMax);
        } else {
            
            pitchDeg = MAX_TILT_DEG * clampInput(forwardInput);
            rollDeg = MAX_TILT_DEG * clampInput(lateralInput);
        }

        double pitchRad = Math.toRadians(clampTo(pitchDeg, HEAD_AIM_MAX_DEG));
        double rollRad = Math.toRadians(clampTo(rollDeg, HEAD_AIM_MAX_DEG));

        double x = Math.sin(rollRad);
        double z = Math.sin(pitchRad);     

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        double horizSq = x * x + z * z;
        if (horizSq > 0.9999) {
            
            double scale = Math.sqrt(0.9999 / horizSq);
            x *= scale;
            z *= scale;
            horizSq = x * x + z * z;
        }
        double y = Math.sqrt(Math.max(1.0e-4, 1.0 - horizSq));

        
        double len = Math.sqrt(x * x + y * y + z * z);
        if (len < 1.0e-9) {
            return new double[]{0, 1, 0};
        }
        return new double[]{x / len, y / len, z / len};
    }

    
    public static boolean hasAttitudeCommand(double forwardInput, double lateralInput) {
        return Math.abs(clampInput(forwardInput)) > 1.0e-6
                || Math.abs(clampInput(lateralInput)) > 1.0e-6;
    }

    private static double clampInput(double v) {
        if (!Double.isFinite(v)) {
            return 0.0;
        }
        return Math.max(-1.0, Math.min(1.0, v));
    }
}

