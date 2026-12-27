package com.helicopter.firecontrol.control;











public final class FlightLimits {
    private FlightLimits() {
    }

    
    public static final double MAX_PITCH_DEG = 75.0;

    
    public static final double MAX_YAW_DEG = 360.0;

    
    public static final double UNLIMITED_DEG = 360.0;

    
    public static final double MAX_THRUST_MULTIPLIER = 2.0;

    
    public static final double MAX_CLIMB_RATE = 8.0;

    
    public static final double VIEW_RETURN_LERP = 0.25;

    
    public static final double ALTITUDE_KP = 0.08;

    
    public static final double ALTITUDE_KD = 0.35;
}
