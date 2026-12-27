package com.helicopter.firecontrol.control;













public final class AltitudeController {

    
    private double lastAltitude = Double.NaN;
    private double verticalVelocity = 0.0;
    private long lastTickNanos = 0;

    






    public double update(double targetAltitude, double currentAltitude) {
        long now = System.nanoTime();
        if (!Double.isNaN(lastAltitude) && lastTickNanos > 0) {
            double dt = (now - lastTickNanos) / 1_000_000_000.0;
            if (dt > 0.001) {
                
                double instant = (currentAltitude - lastAltitude) / dt;
                this.verticalVelocity = verticalVelocity * 0.75 + instant * 0.25;
            }
        }
        this.lastAltitude = currentAltitude;
        this.lastTickNanos = now;

        double error = targetAltitude - currentAltitude;
        double output = FlightLimits.ALTITUDE_KP * error - FlightLimits.ALTITUDE_KD * verticalVelocity;
        return clampToClimbRate(output);
    }

    
    private double clampToClimbRate(double output) {
        double max = FlightLimits.MAX_CLIMB_RATE;
        if (output > max) {
            return max;
        }
        if (output < -max) {
            return -max;
        }
        return output;
    }

    
    public boolean isSettled(double targetAltitude, double currentAltitude) {
        return Math.abs(targetAltitude - currentAltitude) < 0.5
                && Math.abs(verticalVelocity) < 0.2;
    }

    public double getVerticalVelocity() {
        return verticalVelocity;
    }

    
    public void reset() {
        this.lastAltitude = Double.NaN;
        this.verticalVelocity = 0.0;
        this.lastTickNanos = 0;
    }
}
