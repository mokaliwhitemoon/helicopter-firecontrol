package com.helicopter.firecontrol.control;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;




































public final class RotorThrottle {

    










    public static final double RATE_PER_SECOND = 0.5;

    




    public static final double INPUT_DEADZONE = 0.05;

    
    public static final double DEFAULT_PERCENT = 1.0;

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final boolean USE_THROTTLE_CURVE = true;

    
    public static final double CURVE_KNEE = 0.32;

    
    public static final double CURVE_LOW_SLOPE = 0.55;

    
    public static final double CURVE_HIGH_SLOPE =
            (1.0 - CURVE_LOW_SLOPE * CURVE_KNEE) / (1.0 - CURVE_KNEE);

    
    public static final double CURVE_KNEE_OUT = CURVE_LOW_SLOPE * CURVE_KNEE;

    





    public static final double INITIAL_PERCENT = 0.0;

    



    private static final Map<UUID, Double> PERCENT_BY_CONTROLLER = new ConcurrentHashMap<>();

    private RotorThrottle() {
    }

    





    public static void register(UUID controllerId) {
        if (controllerId == null) {
            return;
        }
        PERCENT_BY_CONTROLLER.putIfAbsent(controllerId, INITIAL_PERCENT);
    }

    







    public static double update(UUID controllerId, double verticalInput, double dtSeconds) {
        if (controllerId == null) {
            return DEFAULT_PERCENT;
        }
        if (!Double.isFinite(verticalInput) || !Double.isFinite(dtSeconds) || dtSeconds <= 0.0) {
            return get(controllerId);
        }
        
        double input = Math.abs(verticalInput) < INPUT_DEADZONE ? 0.0 : verticalInput;

        double current = PERCENT_BY_CONTROLLER.getOrDefault(controllerId, INITIAL_PERCENT);
        if (input > 0.0) {
            current += RATE_PER_SECOND * Math.min(1.0, input) * dtSeconds;
        } else if (input < 0.0) {
            current += RATE_PER_SECOND * Math.max(-1.0, input) * dtSeconds;
        }
        
        
        
        
        double linear = clamp(current);
        PERCENT_BY_CONTROLLER.put(controllerId, linear);
        return curve(linear);
    }

    




    public static double get(UUID controllerId) {
        if (controllerId == null) {
            return DEFAULT_PERCENT;
        }
        Double v = PERCENT_BY_CONTROLLER.get(controllerId);
        return v == null ? DEFAULT_PERCENT : curve(clamp(v));
    }

    








    public static double getOrInitial(UUID controllerId) {
        if (controllerId == null) {
            return DEFAULT_PERCENT;
        }
        Double v = PERCENT_BY_CONTROLLER.get(controllerId);
        return v == null ? curve(INITIAL_PERCENT) : curve(clamp(v));
    }

    














    public static double getLeverOrInitial(UUID controllerId) {
        if (controllerId == null) {
            return DEFAULT_PERCENT;
        }
        Double v = PERCENT_BY_CONTROLLER.get(controllerId);
        return v == null ? clamp(INITIAL_PERCENT) : clamp(v);
    }

    













    public static double leverRatePercentPerSecond(UUID controllerId, double verticalInput) {
        if (!Double.isFinite(verticalInput)) {
            return 0.0;
        }
        double input = Math.abs(verticalInput) < INPUT_DEADZONE ? 0.0 : verticalInput;
        if (input == 0.0) {
            return 0.0;
        }
        double rate = RATE_PER_SECOND * Math.max(-1.0, Math.min(1.0, input)) * 100.0;
        double lever = getLeverOrInitial(controllerId);
        double max = PowerLimitAccess.maxPercent();
        if (rate > 0.0 && lever >= max - 1.0e-9) {
            return 0.0;   
        }
        if (rate < 0.0 && lever <= 1.0e-9) {
            return 0.0;   
        }
        return rate;
    }

    





    public static void set(UUID controllerId, double percent) {
        if (controllerId == null) {
            return;
        }
        PERCENT_BY_CONTROLLER.put(controllerId, inverseCurve(clamp(percent)));
    }

    
    public static void forget(UUID controllerId) {
        if (controllerId != null) {
            PERCENT_BY_CONTROLLER.remove(controllerId);
        }
    }

    
    public static void clearAll() {
        PERCENT_BY_CONTROLLER.clear();
    }

    









    
    public static double clamp(double raw) {
        if (!Double.isFinite(raw)) {
            return DEFAULT_PERCENT;
        }
        
        
        
        return Math.max(0.0, Math.min(PowerLimitAccess.maxPercent(), raw));
    }

    

    













    public static double curve(double linearPercent) {
        return map(linearPercent, USE_THROTTLE_CURVE);
    }

    






    static double map(double linearPercent, boolean enabled) {
        if (!Double.isFinite(linearPercent)) {
            return DEFAULT_PERCENT;
        }
        double p = Math.max(0.0, Math.min(PowerLimitAccess.maxPercent(), linearPercent));
        if (!enabled) {
            return p;
        }
        double out = p <= CURVE_KNEE
                ? CURVE_LOW_SLOPE * p
                : CURVE_KNEE_OUT + (p - CURVE_KNEE) * CURVE_HIGH_SLOPE;
        return Math.max(0.0, Math.min(PowerLimitAccess.maxPercent(), out));
    }

    




    public static double inverseCurve(double appliedPercent) {
        return inverse(appliedPercent, USE_THROTTLE_CURVE);
    }

    
    static double inverse(double appliedPercent, boolean enabled) {
        if (!Double.isFinite(appliedPercent)) {
            return DEFAULT_PERCENT;
        }
        double v = clamp(appliedPercent);
        if (!enabled) {
            return v;
        }
        double p = v <= CURVE_KNEE_OUT
                ? v / CURVE_LOW_SLOPE
                : CURVE_KNEE + (v - CURVE_KNEE_OUT) / CURVE_HIGH_SLOPE;
        return Math.max(0.0, Math.min(PowerLimitAccess.maxPercent(), p));
    }
}
