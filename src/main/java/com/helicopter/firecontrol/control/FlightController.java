package com.helicopter.firecontrol.control;
















public final class FlightController {

    
    private ControlMode mode = ControlMode.POINTER;

    
    private boolean freeLookActive = false;

    
    private boolean limitOverride = false;

    
    private double targetPitch = 0.0;
    private double targetYaw = 0.0;
    private double targetRoll = 0.0;

    
    private double viewReturnLerp = 0.0;

    
    private double thrustMultiplier = 1.0;

    











    private double verticalInput = 0.0;

    




    public void setVerticalInput(double v) {
        if (freeLookActive) {
            return;   
        }
        this.verticalInput = Math.max(-1.0, Math.min(1.0, v));
    }

    
    public double getVerticalInput() {
        return verticalInput;
    }

    

    












    private double lateralInput = 0.0;
    private double forwardInput = 0.0;
    private double yawInput = 0.0;

    











    public static final double YAW_DIRECTION_SIGN = -1.0;

    





    public static double calibrateYawInput(double keyYaw) {
        if (!Double.isFinite(keyYaw)) {
            return 0.0;
        }
        double clamped = Math.max(-1.0, Math.min(1.0, keyYaw));
        return YAW_DIRECTION_SIGN * clamped;
    }

    public void setLateralInput(double v) {
        if (freeLookActive) {
            return;
        }
        this.lateralInput = Math.max(-1.0, Math.min(1.0, v));
    }

    public void setForwardInput(double v) {
        if (freeLookActive) {
            return;
        }
        this.forwardInput = Math.max(-1.0, Math.min(1.0, v));
    }

    




    public void setYawInput(double v) {
        if (freeLookActive) {
            return;
        }
        this.yawInput = calibrateYawInput(v);
    }

    public double getLateralInput() {
        return lateralInput;
    }

    public double getForwardInput() {
        return forwardInput;
    }

    public double getYawInput() {
        return yawInput;
    }

    







    public boolean hasAnyFlightInput() {
        return Math.abs(verticalInput) > 1.0e-6
                || Math.abs(lateralInput) > 1.0e-6
                || Math.abs(forwardInput) > 1.0e-6
                || Math.abs(yawInput) > 1.0e-6;
    }

    
    private boolean altitudeLocked = false;
    private double lockedAltitude = 0.0;

    

    




    public boolean toggleMode() {
        if (freeLookActive) {
            return false;
        }
        this.mode = mode.toggle();
        
        if (!mode.isHeadAimOn()) {
            this.thrustMultiplier = 1.0;
        }
        return true;
    }

    public ControlMode getMode() {
        return mode;
    }

    

    
    public void pressFreeLook() {
        if (!freeLookActive) {
            this.freeLookActive = true;
            this.viewReturnLerp = 0.0;
        }
    }

    



    public void releaseFreeLook() {
        if (freeLookActive) {
            this.freeLookActive = false;
            
            this.viewReturnLerp = 1.0;
        }
    }

    public boolean isFreeLookActive() {
        return freeLookActive;
    }

    
    public boolean isReturningView() {
        return viewReturnLerp > 0.0;
    }

    




    public double tickViewReturn() {
        if (viewReturnLerp <= 0.0) {
            return 0.0;
        }
        viewReturnLerp -= FlightLimits.VIEW_RETURN_LERP;
        if (viewReturnLerp < 0.0) {
            viewReturnLerp = 0.0;
        }
        return 1.0 - viewReturnLerp;
    }

    



    public boolean shouldRejectInput() {
        return freeLookActive;
    }

    

    public void setLimitOverride(boolean value) {
        if (freeLookActive) {
            return; 
        }
        this.limitOverride = value;
    }

    


















    public void toggleLimitOverride() {
        if (freeLookActive) {
            return; 
        }
        this.limitOverride = !this.limitOverride;
    }

    public boolean isLimitOverride() {
        return limitOverride;
    }

    

    









    public double setPointerTarget(double pitchDeg, double yawDeg) {
        if (freeLookActive) {
            return targetPitch; 
        }
        this.targetPitch = clampPitch(pitchDeg);
        this.targetYaw = yawDeg;
        return this.targetPitch;
    }

    



    public double clampPitch(double pitchDeg) {
        double limit = limitOverride ? FlightLimits.UNLIMITED_DEG : FlightLimits.MAX_PITCH_DEG;
        if (pitchDeg > limit) {
            return limit;
        }
        if (pitchDeg < -limit) {
            return -limit;
        }
        return pitchDeg;
    }

    public double getTargetPitch() {
        return targetPitch;
    }

    public double getTargetYaw() {
        return targetYaw;
    }

    public double getTargetRoll() {
        return targetRoll;
    }

    



















    public double rollTiltTargetDeg(double maxTiltDeg) {
        if (!Double.isFinite(maxTiltDeg) || maxTiltDeg <= 0.0) {
            return 0.0;
        }
        double lat = Double.isFinite(this.lateralInput) ? this.lateralInput : 0.0;
        lat = Math.max(-1.0, Math.min(1.0, lat));
        return Math.max(-maxTiltDeg, Math.min(maxTiltDeg, lat * maxTiltDeg));
    }

    









    public void restoreMode(ControlMode saved) {
        if (saved == null) {
            return;
        }
        this.mode = saved;
        if (!saved.isHeadAimOn()) {
            
            this.thrustMultiplier = 1.0;
        }
    }

    
    
    
    
    
    
    
    
    
    

    





    public static final int REBIND_MATCH_RADIUS = 4;

    


    public static boolean sameControllerForRebind(int oldX, int oldY, int oldZ,
                                                  int newX, int newY, int newZ) {
        return Math.abs((long) newX - oldX) <= REBIND_MATCH_RADIUS
                && Math.abs((long) newY - oldY) <= REBIND_MATCH_RADIUS
                && Math.abs((long) newZ - oldZ) <= REBIND_MATCH_RADIUS;
    }

    







    public static int[] shiftNoseBasis(int headX, int headY, int headZ,
                                       int tailX, int tailY, int tailZ,
                                       int deltaX, int deltaY, int deltaZ) {
        return new int[]{
                headX + deltaX, headY + deltaY, headZ + deltaZ,
                tailX + deltaX, tailY + deltaY, tailZ + deltaZ
        };
    }

    

    





    public double adjustThrustMultiplier(double delta) {
        if (freeLookActive) {
            return thrustMultiplier; 
        }
        if (!mode.isHeadAimOn()) {
            return thrustMultiplier; 
        }
        thrustMultiplier += delta;
        if (thrustMultiplier < 0.0) {
            thrustMultiplier = 0.0;
        }
        double max = limitOverride ? FlightLimits.MAX_THRUST_MULTIPLIER * 2 : FlightLimits.MAX_THRUST_MULTIPLIER;
        if (thrustMultiplier > max) {
            thrustMultiplier = max;
        }
        return thrustMultiplier;
    }

    public double getThrustMultiplier() {
        return thrustMultiplier;
    }

    

    






    public double scrollAltitude(double scrollDelta, double currentAltitude) {
        if (freeLookActive) {
            return lockedAltitude; 
        }
        if (!altitudeLocked) {
            this.altitudeLocked = true;
            this.lockedAltitude = currentAltitude;
        }
        this.lockedAltitude += scrollDelta;
        return this.lockedAltitude;
    }

    
    public void cancelAltitudeLock() {
        this.altitudeLocked = false;
    }

    

















    public boolean toggleHoverHold(double currentAltitude) {
        if (freeLookActive) {
            return altitudeLocked;   
        }
        if (altitudeLocked) {
            this.altitudeLocked = false;
        } else {
            this.altitudeLocked = true;
            this.lockedAltitude = currentAltitude;
        }
        return this.altitudeLocked;
    }

    public boolean isAltitudeLocked() {
        return altitudeLocked;
    }

    public double getLockedAltitude() {
        return lockedAltitude;
    }

    

    
    public void resetTransient() {
        this.thrustMultiplier = 1.0;
        this.altitudeLocked = false;
        this.viewReturnLerp = 0.0;
        this.freeLookActive = false;
        
        
        this.verticalInput = 0.0;
        this.lateralInput = 0.0;
        this.forwardInput = 0.0;
        this.yawInput = 0.0;
    }
}
