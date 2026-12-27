package com.helicopter.firecontrol.control;








































public final class GyroArbiter {

    
    public enum Mode {
        
        GYROSCOPE,
        
        FIRE_CONTROL
    }

    
    public static final int GYRO_FULL = 100;

    
    @Deprecated
    public static final int GYRO_OFF = 0;

    
    private long lastSwitchTick = Long.MIN_VALUE;

    
    private long tickInMode = 0;

    
    private int switchCount = 0;

    public Mode mode() {
        return Mode.FIRE_CONTROL;
    }

    
    public int gyroPercent() {
        return GYRO_FULL;
    }

    
    public boolean fireControlOwnsAttitude() {
        return true;
    }

    public long tickInMode() {
        return tickInMode;
    }

    public int switchCount() {
        return switchCount;
    }

    







    public boolean update(boolean pilotActive, boolean anyInput, long gameTime) {
        tickInMode++;
        return false;
    }

    
    public String displayName() {
        return "火控";
    }

    
    public void resetToGyroscope() {
        this.tickInMode = 0;
        this.switchCount = 0;
        this.lastSwitchTick = Long.MIN_VALUE;
    }

    
    public boolean gyroActive() {
        return false;
    }

    






    public boolean suspectsGyroInterference(boolean commanded, double orientationDeltaDeg) {
        return commanded && orientationDeltaDeg < 2.0;
    }

    
    private static final int INTERFERENCE_TICKS = 20;

    
    private int interferenceStreak = 0;

    
    private boolean interferenceReported = false;

    





    public boolean sampleInterference(boolean commanded, double orientationDeltaDeg) {
        if (!suspectsGyroInterference(commanded, orientationDeltaDeg)) {
            interferenceStreak = 0;
            return false;
        }
        interferenceStreak++;
        if (interferenceStreak >= INTERFERENCE_TICKS && !interferenceReported) {
            interferenceReported = true;
            return true;
        }
        return false;
    }

    
    public boolean interferenceConfirmed() {
        return interferenceReported;
    }

    
    public void clearInterference() {
        interferenceStreak = 0;
        interferenceReported = false;
    }
}
