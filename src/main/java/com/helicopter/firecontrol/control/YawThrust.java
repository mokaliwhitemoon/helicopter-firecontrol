package com.helicopter.firecontrol.control;



































public final class YawThrust {

    
    public static final double FULL = 1.0;   

    
    public static final double DEADZONE = 0.05;

    







    public static final double SIDE_AXIS_DEADZONE = 0.15;

    






    public static final int SIGN_FLIP_CONFIRM_TICKS = 10;

    







    public static final double MOMENT_ARM_DEADZONE = 0.05;

    




    public static final double CANCEL_RATIO = 0.10;

    






    public static final double SINGLE_ROTOR_SIGN = -1.0;

    private YawThrust() {
    }

    
    public static boolean hasMeaningfulSide(double side) {
        return Double.isFinite(side) && Math.abs(side) >= SIDE_AXIS_DEADZONE;
    }

    










    public static double singleRotorCoeff(double yawInput) {
        if (!Double.isFinite(yawInput)) {
            return 0.0;
        }
        double y = Math.max(-1.0, Math.min(1.0, yawInput));
        if (Math.abs(y) < DEADZONE) {
            return 0.0;
        }
        return SINGLE_ROTOR_SIGN * y * FULL;
    }

    private static double effectiveAxisEps(double axisEps) {
        double eps = Double.isFinite(axisEps) ? axisEps : 0.0;
        
        return Math.max(eps, SIDE_AXIS_DEADZONE);
    }

    







    public static double coeffForLockedSign(double yawInput, double side,
                                            double lockedSign, double axisEps) {
        if (!Double.isFinite(yawInput) || !Double.isFinite(side) || !Double.isFinite(lockedSign)) {
            return 0.0;
        }
        double y = Math.max(-1.0, Math.min(1.0, yawInput));
        if (Math.abs(y) < DEADZONE) {
            return 0.0;
        }
        if (Math.abs(side) < effectiveAxisEps(axisEps)) {
            return 0.0;
        }
        double sign = lockedSign > 0.0 ? 1.0 : (lockedSign < 0.0 ? -1.0 : 0.0);
        if (sign == 0.0) {
            return 0.0;
        }
        return -y * sign * FULL;
    }

    












    public static final class SideSignLatch {
        private double sign = 0.0;
        private double pendingSign = 0.0;
        private int pendingTicks = 0;

        
        public double update(double side) {
            if (!Double.isFinite(side) || Math.abs(side) < SIDE_AXIS_DEADZONE) {
                
                
                pendingSign = 0.0;
                pendingTicks = 0;
                return 0.0;
            }
            double candidate = Math.signum(side);
            if (sign == 0.0) {
                sign = candidate;
                pendingSign = 0.0;
                pendingTicks = 0;
                return sign;
            }
            if (candidate == sign) {
                pendingSign = 0.0;
                pendingTicks = 0;
                return sign;
            }
            if (candidate != pendingSign) {
                pendingSign = candidate;
                pendingTicks = 1;
            } else {
                pendingTicks++;
            }
            if (pendingTicks >= SIGN_FLIP_CONFIRM_TICKS) {
                sign = candidate;
                pendingSign = 0.0;
                pendingTicks = 0;
            }
            return sign;
        }

        
        public double sign() {
            return sign;
        }

        
        public int pendingTicks() {
            return pendingTicks;
        }

        
        public void reset() {
            sign = 0.0;
            pendingSign = 0.0;
            pendingTicks = 0;
        }
    }

    








    public static double sideFactor(double noseX, double noseZ, double relX, double relZ) {
        if (!Double.isFinite(noseX) || !Double.isFinite(noseZ)
                || !Double.isFinite(relX) || !Double.isFinite(relZ)) {
            return 0.0;
        }
        
        
        return (-noseZ) * relX + noseX * relZ;
    }

    










    public static double coeffFor(double yawInput, double side, double axisEps) {
        if (!Double.isFinite(yawInput) || !Double.isFinite(side)) {
            return 0.0;
        }
        double y = Math.max(-1.0, Math.min(1.0, yawInput));
        if (Math.abs(y) < DEADZONE) {
            return 0.0;
        }
        if (Math.abs(side) < effectiveAxisEps(axisEps)) {
            return 0.0;   
        }
        double sign = Math.signum(side);
        
        
        
        
        
        return -y * sign * FULL;
    }

    
    public static boolean hasInput(double yawInput) {
        return Double.isFinite(yawInput) && Math.abs(yawInput) >= DEADZONE;
    }

    































    public static double combineWithStrafe(double lateralTarget, double yawCoeff) {
        double strafe = Double.isFinite(lateralTarget)
                ? Math.max(-1.0, Math.min(1.0, lateralTarget)) : 0.0;
        
        
        
        
        
        double yaw = Double.isFinite(yawCoeff)
                ? Math.max(-1.0, Math.min(1.0, yawCoeff)) : 0.0;

        if (yaw == 0.0) {
            return strafe;              
        }

        
        
        
        double ref = FULL > 1.0e-6 ? FULL : 1.0;
        double yawRatio = Math.min(1.0, Math.abs(yaw) / ref);    
        double strafeBudget = Math.max(0.0, 1.0 - yawRatio);

        double sum = strafe * strafeBudget + yaw;

        return Math.max(-1.0, Math.min(1.0, sum));
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    














    public static double yawMomentArm(double relX, double relZ,
                                      double thrustX, double thrustZ) {
        if (!Double.isFinite(relX) || !Double.isFinite(relZ)
                || !Double.isFinite(thrustX) || !Double.isFinite(thrustZ)) {
            return 0.0;
        }
        return relZ * thrustX - relX * thrustZ;
    }

    










    public static double normalizedCoeff(double yawInput, int rotorCount) {
        int n = Math.max(1, rotorCount);
        return singleRotorCoeff(yawInput) / n;
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    






    public static double momentArmSign(double arm) {
        if (!Double.isFinite(arm) || Math.abs(arm) < MOMENT_ARM_DEADZONE) {
            return 0.0;
        }
        return Math.signum(arm);
    }

    










    public static double autoSignedCoeff(double yawInput, double arm, int rotorCount) {
        if (!Double.isFinite(yawInput) || !Double.isFinite(arm)) {
            return 0.0;
        }
        double y = Math.max(-1.0, Math.min(1.0, yawInput));
        if (Math.abs(y) < DEADZONE) {
            return 0.0;
        }
        double sign = momentArmSign(arm);
        if (sign == 0.0) {
            return 0.0;
        }
        int n = Math.max(1, rotorCount);
        return sign * y * (FULL / n);
    }

    






    public static double[] autoSignedCoeffs(double yawInput, double[] arms) {
        if (arms == null) {
            return new double[0];
        }
        double[] out = new double[arms.length];
        for (int i = 0; i < arms.length; i++) {
            out[i] = autoSignedCoeff(yawInput, arms[i], arms.length);
        }
        return out;
    }

    






    public static double netTorque(double[] coeffs, double[] arms) {
        if (coeffs == null || arms == null) {
            return 0.0;
        }
        int n = Math.min(coeffs.length, arms.length);
        double sum = 0.0;
        for (int i = 0; i < n; i++) {
            if (!Double.isFinite(coeffs[i]) || !Double.isFinite(arms[i])) {
                continue;
            }
            sum += coeffs[i] * arms[i];
        }
        return sum;
    }

    
    public static double absTorqueSum(double[] coeffs, double[] arms) {
        if (coeffs == null || arms == null) {
            return 0.0;
        }
        int n = Math.min(coeffs.length, arms.length);
        double sum = 0.0;
        for (int i = 0; i < n; i++) {
            if (!Double.isFinite(coeffs[i]) || !Double.isFinite(arms[i])) {
                continue;
            }
            sum += Math.abs(coeffs[i] * arms[i]);
        }
        return sum;
    }

    





    public static boolean isSymmetricCancellation(int rotorCount, double netTorque,
                                                  double absTorqueSum) {
        if (rotorCount < 2 || !Double.isFinite(netTorque) || !Double.isFinite(absTorqueSum)) {
            return false;
        }
        if (absTorqueSum <= 1.0e-9) {
            return false;   
        }
        return Math.abs(netTorque) <= CANCEL_RATIO * absTorqueSum;
    }
}
