package com.helicopter.firecontrol.control;






































public final class PowerLimit {

    


    public static final double DEFAULT_MAX = 1.0;

    









    public static final double HARD_MAX = 3.0;

    
    public static final double MIN = 0.0;

    private PowerLimit() {
    }

    





    public static double sanitize(double raw) {
        
        
        
        
        
        if (raw == Double.POSITIVE_INFINITY) {
            return HARD_MAX;
        }
        if (raw == Double.NEGATIVE_INFINITY) {
            return MIN;
        }
        if (Double.isNaN(raw)) {
            return DEFAULT_MAX;
        }
        if (raw < MIN) {
            return MIN;
        }
        if (raw > HARD_MAX) {
            return HARD_MAX;
        }
        return raw;
    }

    






    public static double clampTo(double percent, double max) {
        double m = sanitize(max);
        if (!Double.isFinite(percent)) {
            return 0.0;
        }
        return Math.max(MIN, Math.min(m, percent));
    }

    







    public static double parse(String raw) {
        if (raw == null) {
            return DEFAULT_MAX;
        }
        for (String line : raw.split("\\R")) {
            String s = line.trim();
            if (s.isEmpty() || s.startsWith("#") || s.startsWith("//")) {
                continue;
            }
            try {
                return sanitize(Double.parseDouble(s));
            } catch (NumberFormatException e) {
                
            }
        }
        return DEFAULT_MAX;
    }

    
    public static boolean isOverdrive(double max) {
        return sanitize(max) > DEFAULT_MAX + 1.0e-9;
    }
}
