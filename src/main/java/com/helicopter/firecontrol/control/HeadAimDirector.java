package com.helicopter.firecontrol.control;




















































































public final class HeadAimDirector {

    private HeadAimDirector() {
    }

    
    public static final double DEADZONE_DEG = 2.0;

    






    public static final double YAW_FULL_DEG = 20.0;

    
    
    
    
    
    
    
    
    
    public static volatile boolean USE_WT_TABLES = true;

    
    public static volatile double[] WT_YAW_HEADING_TO_YAW_RATE =
            {0.0, 0.0, 14.0, 40.0};

    
    public static volatile double[] WT_HEADING_TO_ROLL =
            {3.0, 0.0, 60.0, 45.0};

    
    public static volatile double[] WT_YAW_RATE_MULT_BY_REQ_ROLL =
            {0.0, 1.0, 55.0, 0.2};

    
    public static volatile double[] WT_HEADING_TO_ROLL_MULT_BY_IAS =
            {10.0, 0.0, 120.0, 1.0};

    








    public static double wtYawRateTargetDegPerSec(double yawErrDeg) {
        if (!Double.isFinite(yawErrDeg)) {
            return 0.0;
        }
        double magnitude = WtTable.eval2(WT_YAW_HEADING_TO_YAW_RATE, Math.abs(yawErrDeg), 0.0);
        
        return yawErrDeg >= 0.0 ? magnitude : -magnitude;
    }

    








    public static double wtBankTargetDeg(double yawErrDeg) {
        if (!Double.isFinite(yawErrDeg)) {
            return 0.0;
        }
        double magnitude = WtTable.eval2(WT_HEADING_TO_ROLL, Math.abs(yawErrDeg), 0.0);
        
        return yawErrDeg > 0.0 ? -magnitude : magnitude;
    }

    






    public static final double K_BANK = 0.8;
    




    public static final double AUTO_BANK_MAX_DEG = 25.0;

    








    public static final double YAW_DAMP_FULL_RATE_DEG_PER_SEC = 40.0;

    



    
    public static volatile double YAW_DAMPING_GAIN = 1.0;

    











    public static volatile double YAW_BRAKE_RATE_MAX_DEG_PER_SEC = 100.0;
    public static volatile double YAW_BRAKE_ACCEL_MAX_DEG_PER_SEC2 = 160.0;

    












    
    
    
    public static volatile double ROLL_TOTAL_MAX_DEG = 80.0;

    








    
    public static volatile double MANUAL_OVERRIDE_THRESHOLD = 0.3;

    





    public static final double LP_ALPHA = 0.35;

    





    public static final double CMD_RATE_PER_TICK = 0.15;

    
    private static final double EPS = 1.0e-9;

    












    public static final double HORIZ_DEGENERATE = 1.0e-3;

    





















    public static final double NOSE_HORIZ_DEGENERATE = 0.2;

    







    
    public static volatile double VERTICAL_ENTER_ABS_Y = 0.90;

    





    
    public static volatile double VERTICAL_EXIT_ABS_Y = 0.85;

    
    public static final int VERTICAL_RELEASE_TICKS = 8;

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static volatile boolean ENABLE_BANK_FREEZE = true;

    
    public static volatile double BANK_FREEZE_ENTER_DEG = 60.0;

    





    public static volatile double BANK_FREEZE_EXIT_DEG = 50.0;

    








    public static boolean bankFreezeNext(boolean frozenNow, double bankDeg,
                                         double enterDeg, double exitDeg) {
        double b = Double.isFinite(bankDeg) ? Math.abs(bankDeg) : 0.0;
        double enter = Double.isFinite(enterDeg) ? Math.abs(enterDeg) : 60.0;
        double exit = Double.isFinite(exitDeg) ? Math.abs(exitDeg) : 50.0;
        if (exit > enter) {
            exit = enter;   
        }
        if (frozenNow) {
            return !(b < exit);
        }
        return b >= enter;
    }

    
    
    
    
    
    
    
    
    
    
    

    
    public static final double TICKS_PER_SEC = 20.0;

    














    public static volatile double YAW_RATE_MAX_DEG_PER_SEC = 25.0;

    







    public static volatile double PITCH_RATE_MAX_DEG_PER_SEC = 35.0;

    












    public static volatile double BODY_YAW_RATE_MAX_DEG_PER_SEC = 35.0;

    






    public static volatile double DEADZONE_ENTER_DEG = 0.8;

    





    public static volatile double DEADZONE_EXIT_DEG = 0.4;

    






    public static volatile double BANK_LARGE_ERR_SCALE = 0.5;

    





    public static volatile double BANK_LARGE_ERR_DEG = 20.0;

    






    public static final double BANK_LARGE_ERR_SPAN_DEG = 10.0;

    





    public static double yawCommandStepPerTick() {
        double rate = YAW_RATE_MAX_DEG_PER_SEC;
        if (!Double.isFinite(rate) || rate <= 0.0) {
            return CMD_RATE_PER_TICK;
        }
        double step = rate / YAW_FULL_DEG / TICKS_PER_SEC;
        return Double.isFinite(step) && step > 0.0 ? step : CMD_RATE_PER_TICK;
    }

    






    public static double yawAccelStepPerTick() {
        double rate = BODY_YAW_RATE_MAX_DEG_PER_SEC;
        if (!Double.isFinite(rate) || rate <= 0.0) {
            return CMD_RATE_PER_TICK;
        }
        double step = rate / YAW_FULL_DEG / TICKS_PER_SEC;
        return Double.isFinite(step) && step > 0.0 ? step : CMD_RATE_PER_TICK;
    }

    



    public static double yawBrakeStepPerTick() {
        double rate = YAW_BRAKE_RATE_MAX_DEG_PER_SEC;
        if (!Double.isFinite(rate) || rate <= 0.0) {
            return yawCommandStepPerTick();
        }
        double step = rate / YAW_FULL_DEG / TICKS_PER_SEC;
        return Double.isFinite(step) && step > 0.0 ? step : yawCommandStepPerTick();
    }

    


    public static double yawBrakeAccelStepPerTick() {
        double rate = YAW_BRAKE_ACCEL_MAX_DEG_PER_SEC2;
        if (!Double.isFinite(rate) || rate <= 0.0) {
            return yawAccelStepPerTick();
        }
        double step = rate / YAW_FULL_DEG / TICKS_PER_SEC;
        return Double.isFinite(step) && step > 0.0 ? step : yawAccelStepPerTick();
    }

    





    public static double pitchCommandStepPerTick() {
        double rate = PITCH_RATE_MAX_DEG_PER_SEC;
        if (!Double.isFinite(rate) || rate <= 0.0) {
            return 6.0;
        }
        double step = rate / TICKS_PER_SEC;
        return Double.isFinite(step) && step > 0.0 ? step : 6.0;
    }

    





    public static double bankCoefficient(double dpsiDeg) {
        if (!Double.isFinite(dpsiDeg)) {
            return K_BANK;
        }
        double start = BANK_LARGE_ERR_DEG;
        if (!Double.isFinite(start) || start < 0.0) {
            start = 20.0;   
        }
        double endK = BANK_LARGE_ERR_SCALE;
        if (!Double.isFinite(endK)) {
            endK = K_BANK;
        }
        endK = Math.max(0.0, Math.min(K_BANK, endK));
        double abs = Math.abs(dpsiDeg);
        if (abs <= start) {
            return K_BANK;
        }
        double span = BANK_LARGE_ERR_SPAN_DEG;
        if (!Double.isFinite(span) || span <= 1.0e-9) {
            return endK;
        }
        double t = Math.min(1.0, (abs - start) / span);
        return K_BANK + (endK - K_BANK) * t;
    }

    








    public static boolean deadzoneActiveNext(boolean activeNow, double errDeg,
                                             double enterDeg, double exitDeg) {
        double abs = Double.isFinite(errDeg) ? Math.abs(errDeg) : 0.0;
        double enter = Double.isFinite(enterDeg) ? Math.abs(enterDeg) : DEADZONE_DEG;
        double exit = Double.isFinite(exitDeg) ? Math.abs(exitDeg) : DEADZONE_DEG;
        if (exit > enter) {
            exit = enter;   
        }
        if (activeNow) {
            return !(abs < exit);
        }
        return abs >= enter;
    }

    
    
    

    





























    public static double yawErrorDeg(double nx, double ny, double nz,
                                     double lx, double ly, double lz) {
        if (!finite(nx, ny, nz, lx, ly, lz)) {
            return 0.0;
        }
        double nLen = Math.hypot(nx, nz);
        double lLen = Math.hypot(lx, lz);
        if (nLen < EPS || lLen < EPS) {
            return 0.0;   
        }
        if (nLen < NOSE_HORIZ_DEGENERATE) {
            
            
            
            return Double.NaN;
        }
        if (lLen < HORIZ_DEGENERATE) {
            
            return Double.NaN;
        }
        double fx = nx / nLen;
        double fz = nz / nLen;
        double gx = lx / lLen;
        double gz = lz / lLen;
        
        double sin = fz * gx - fx * gz;
        double cos = fx * gx + fz * gz;
        double deg = Math.toDegrees(Math.atan2(sin, cos));
        return Double.isFinite(deg) ? deg : 0.0;
    }

    













    public static double pitchErrorDeg(double nx, double ny, double nz,
                                       double lx, double ly, double lz) {
        if (!finite(nx, ny, nz, lx, ly, lz)) {
            return 0.0;
        }
        double nLen = Math.sqrt(nx * nx + ny * ny + nz * nz);
        double lLen = Math.sqrt(lx * lx + ly * ly + lz * lz);
        if (nLen < EPS || lLen < EPS) {
            return 0.0;
        }
        double nosePitch = Math.toDegrees(Math.asin(clamp11(ny / nLen)));
        double lookPitch = Math.toDegrees(Math.asin(clamp11(ly / lLen)));
        double deg = lookPitch - nosePitch;
        return Double.isFinite(deg) ? deg : 0.0;
    }

    
    
    

    














    public static double lowPass(double prev, double target, double alpha) {
        if (!Double.isFinite(target)) {
            return 0.0;
        }
        if (!Double.isFinite(prev)) {
            return target;
        }
        double a = Double.isFinite(alpha) ? Math.max(0.0, Math.min(1.0, alpha)) : 0.0;
        double out = prev + a * (target - prev);
        return Double.isFinite(out) ? out : target;
    }

    












    public static double applyDeadzone(double deg, double dz) {
        if (!Double.isFinite(deg) || !Double.isFinite(dz)) {
            return 0.0;
        }
        double d = Math.abs(dz);
        return Math.abs(deg) < d ? 0.0 : deg;
    }

    













    public static double rateLimit(double prev, double target, double maxStep) {
        if (!Double.isFinite(target)) {
            return 0.0;
        }
        if (!Double.isFinite(prev)) {
            return target;
        }
        if (!Double.isFinite(maxStep) || maxStep <= 0.0) {
            return prev;
        }
        double delta = target - prev;
        if (Math.abs(delta) <= maxStep) {
            return target;
        }
        double out = prev + Math.copySign(maxStep, delta);
        return Double.isFinite(out) ? out : target;
    }

    
    
    

    














    public static double yawCommand(double dpsiDeg) {
        if (!Double.isFinite(dpsiDeg)) {
            return 0.0;
        }
        double cmd = dpsiDeg / YAW_FULL_DEG;
        return Math.max(-1.0, Math.min(1.0, cmd));
    }

    












    public static double pitchTiltDeg(double dthetaDeg, double maxTilt) {
        if (!Double.isFinite(dthetaDeg) || !Double.isFinite(maxTilt)) {
            return 0.0;
        }
        double m = Math.abs(maxTilt);
        if (m <= 0.0) {
            return 0.0;
        }
        return Math.max(-m, Math.min(m, -dthetaDeg));
    }

    




    public static double autoBankRawTargetDeg(double dpsiDeg, double maxTilt) {
        if (!Double.isFinite(dpsiDeg) || !Double.isFinite(maxTilt)) {
            return 0.0;
        }
        double m = Math.abs(maxTilt);
        if (m <= 0.0) {
            return 0.0;
        }
        double raw = USE_WT_TABLES
                ? wtBankTargetDeg(dpsiDeg)
                : -bankCoefficient(dpsiDeg) * dpsiDeg;
        return Math.max(-m, Math.min(m, raw));
    }

    




















    public static double bankTiltDeg(double dpsiDeg, double maxTilt, double adInput) {
        if (!Double.isFinite(dpsiDeg) || !Double.isFinite(maxTilt) || !Double.isFinite(adInput)) {
            return 0.0;
        }
        double m = Math.abs(maxTilt);
        if (m <= 0.0) {
            return 0.0;
        }
        
        
        return bankTiltDeg(dpsiDeg, m, adInput, m);
    }

    



































    public static double bankTiltDeg(double dpsiDeg, double maxTilt, double adInput,
                                     double totalMaxDeg) {
        if (!Double.isFinite(dpsiDeg) || !Double.isFinite(maxTilt) || !Double.isFinite(adInput)) {
            return 0.0;
        }
        double m = Math.abs(maxTilt);
        if (m <= 0.0) {
            return 0.0;
        }
        double tm = (Double.isFinite(totalMaxDeg) && Math.abs(totalMaxDeg) > 0.0)
                ? Math.max(Math.abs(totalMaxDeg), m) : m;
        
        
        
        double autoBank = autoBankRawTargetDeg(dpsiDeg, m);
        double autoCap = Math.min(m, AUTO_BANK_MAX_DEG);
        autoBank = Math.max(-autoCap, Math.min(autoCap, autoBank));
        double ad = Math.max(-1.0, Math.min(1.0, adInput));
        double w = manualAuthorityWeight(ad);
        double manual = ad * tm;
        double total = autoBank * (1.0 - w) + manual * w;
        return Math.max(-tm, Math.min(tm, total));
    }

    








    public static double manualAuthorityWeight(double manualInput) {
        if (!Double.isFinite(manualInput)) {
            return 0.0;
        }
        double mag = Math.min(1.0, Math.abs(manualInput));
        return Math.min(1.0, mag / MANUAL_OVERRIDE_THRESHOLD);
    }

    




















    public static double manualPriorityMix(double manualInput, double autoCmd) {
        if (!Double.isFinite(manualInput)) {
            return 0.0;
        }
        double manual = clamp11(manualInput);
        double auto = Double.isFinite(autoCmd) ? clamp11(autoCmd) : 0.0;
        double w = manualAuthorityWeight(manual);
        return clamp11(auto * (1.0 - w) + manual * w);
    }

    
    
    

    

























    public static final class YawChannel {

        private double smoothedErrDeg;
        private double command;
        private boolean frozen;
        private boolean holdEnabled = true;
        private int releaseTicks;

        





        private boolean bankFrozen;

        
        private double stepPerTick;

        
        private boolean accelLimited;

        
        private double rateDegPerSec;

        
        private double dampTargetOffset;

        
        private double actualYawRateDegPerSec = Double.NaN;

        





        private boolean deadzoneActive;

        
        public void setHoldEnabled(boolean enabled) {
            this.holdEnabled = enabled;
        }

        
        public void reset() {
            this.smoothedErrDeg = 0.0;
            this.command = 0.0;
            this.frozen = false;
            this.bankFrozen = false;
            this.releaseTicks = 0;
            this.deadzoneActive = false;
            this.stepPerTick = 0.0;
            this.accelLimited = false;
            this.rateDegPerSec = 0.0;
            this.dampTargetOffset = 0.0;
        }

        
        public double smoothedErrDeg() {
            return smoothedErrDeg;
        }

        
        public double command() {
            return command;
        }

        
        public boolean frozen() {
            return frozen;
        }

        





        public boolean frozenByBank() {
            return bankFrozen;
        }

        
        public boolean frozenAny() {
            return frozen || bankFrozen;
        }

        




        public boolean deadzoneActive() {
            return deadzoneActive;
        }

        
        public boolean releasing() {
            return releaseTicks > 0;
        }

        





        public double rateDegPerSec() {
            return rateDegPerSec;
        }

        
        public boolean accelLimited() {
            return accelLimited;
        }

        
        public double stepPerTick() {
            return stepPerTick;
        }

        








        public void step(double rawYawErrDeg, double lookNormY) {
            step(rawYawErrDeg, lookNormY, 0.0);
        }

        












        public void step(double rawYawErrDeg, double lookNormY, double bankDeg,
                         double yawRateDegPerSec) {
            
            
            
            
            
            double damp = 0.0;
            if (Double.isFinite(yawRateDegPerSec) && YAW_DAMPING_GAIN > 0.0) {
                
                
                
                
                double fullRate = YAW_RATE_MAX_DEG_PER_SEC;
                if (!Double.isFinite(fullRate) || fullRate <= 1.0e-9) {
                    fullRate = YAW_DAMP_FULL_RATE_DEG_PER_SEC;
                }
                double r = yawRateDegPerSec / fullRate;
                damp = Math.max(-1.0, Math.min(1.0, r)) * YAW_DAMPING_GAIN;
            }
            this.dampTargetOffset = damp;
            this.actualYawRateDegPerSec = yawRateDegPerSec;
            step(rawYawErrDeg, lookNormY, bankDeg);
            this.dampTargetOffset = 0.0;
            this.actualYawRateDegPerSec = Double.NaN;
        }

        












        public void step(double rawYawErrDeg, double lookNormY, double bankDeg) {
            
            boolean bankWasFrozen = bankFrozen;
            if (ENABLE_BANK_FREEZE) {
                bankFrozen = bankFreezeNext(bankFrozen, bankDeg,
                        BANK_FREEZE_ENTER_DEG, BANK_FREEZE_EXIT_DEG);
            } else {
                bankFrozen = false;
            }
            if (bankWasFrozen && !bankFrozen) {
                releaseTicks = VERTICAL_RELEASE_TICKS;   
            }
            boolean nextFrozen;
            if (holdEnabled) {
                double a = Double.isFinite(lookNormY) ? Math.abs(lookNormY) : 1.0;
                boolean valid = Double.isFinite(rawYawErrDeg);
                if (!valid) {
                    
                    nextFrozen = true;
                } else if (!frozen) {
                    nextFrozen = a > VERTICAL_ENTER_ABS_Y;
                } else {
                    nextFrozen = !(a < VERTICAL_EXIT_ABS_Y);   
                }
            } else {
                nextFrozen = false;
            }
            if (nextFrozen && !frozen) {
                releaseTicks = 0;                  
            } else if (!nextFrozen && frozen) {
                releaseTicks = VERTICAL_RELEASE_TICKS;   
            }
            frozen = nextFrozen;
            if (frozen || bankFrozen) {
                
                
                
                return;
            }
            if (releaseTicks > 0) {
                releaseTicks--;
            }
            
            
            
            
            deadzoneActive = deadzoneActiveNext(deadzoneActive, rawYawErrDeg,
                    DEADZONE_ENTER_DEG, DEADZONE_EXIT_DEG);
            double dz = deadzoneActive ? rawYawErrDeg : 0.0;
            smoothedErrDeg = lowPass(smoothedErrDeg, dz, LP_ALPHA);
            
            
            
            
            
            
            
            final double maxStep = yawCommandStepPerTick();
            
            
            double targetCmd;
            if (USE_WT_TABLES) {
                double rateTarget = wtYawRateTargetDegPerSec(smoothedErrDeg);
                double fullRate = YAW_RATE_MAX_DEG_PER_SEC;
                if (!(fullRate > 1.0e-9) || !Double.isFinite(fullRate)) {
                    fullRate = 40.0;
                }
                targetCmd = clamp11(rateTarget / fullRate);
            } else {
                targetCmd = yawCommand(smoothedErrDeg);
            }
            
            final double dampedTarget = clamp11(targetCmd - this.dampTargetOffset);
            final double desiredStep = Math.max(-maxStep,
                    Math.min(maxStep, dampedTarget - command));
            final double maxAccel = yawAccelStepPerTick();
            double allowedStep = rateLimit(stepPerTick, desiredStep, maxAccel);
            
            
            if (Double.isFinite(actualYawRateDegPerSec)
                    && command * desiredStep < 0.0
                    && actualYawRateDegPerSec * command > 0.0) {
                final double brakeMaxStep = yawBrakeStepPerTick();
                final double brakeAccel = yawBrakeAccelStepPerTick();
                final double brakeDesired = Math.max(-brakeMaxStep,
                        Math.min(brakeMaxStep, dampedTarget - command));
                final double brakeAllowed = rateLimit(stepPerTick, brakeDesired, brakeAccel);
                if (Math.abs(brakeAllowed) > Math.abs(allowedStep)
                        && brakeAllowed * desiredStep > 0.0) {
                    allowedStep = brakeAllowed;
                }
            }
            accelLimited = Math.abs(allowedStep - desiredStep) > 1.0e-12;
            final double prevCommand = command;
            command = clamp11(command + allowedStep);
            
            stepPerTick = command - prevCommand;
            rateDegPerSec = Math.abs(stepPerTick) * YAW_FULL_DEG * TICKS_PER_SEC;
        }
    }

    














    public static final class PitchChannel {

        private double smoothedDeg;
        private double commandDeg;
        private boolean rateLimited;
        private double rateDegPerSec;

        
        public void reset() {
            this.smoothedDeg = 0.0;
            this.commandDeg = 0.0;
            this.rateLimited = false;
            this.rateDegPerSec = 0.0;
        }

        
        public double commandDeg() {
            return commandDeg;
        }

        
        public boolean rateLimited() {
            return rateLimited;
        }

        
        public double rateDegPerSec() {
            return rateDegPerSec;
        }

        




        public void step(double targetDeg) {
            if (!Double.isFinite(targetDeg)) {
                rateLimited = false;
                rateDegPerSec = 0.0;
                return;
            }
            smoothedDeg = lowPass(smoothedDeg, targetDeg, LP_ALPHA);
            final double maxStep = pitchCommandStepPerTick();
            final double next = rateLimit(commandDeg, smoothedDeg, maxStep);
            rateLimited = Math.abs(next - smoothedDeg) > 1.0e-12;
            final double delta = next - commandDeg;
            commandDeg = next;
            rateDegPerSec = Math.abs(delta) * TICKS_PER_SEC;
        }
    }

    
    
    

    private static boolean finite(double... values) {
        for (double v : values) {
            if (!Double.isFinite(v)) {
                return false;
            }
        }
        return true;
    }

    private static double clamp11(double v) {
        return Math.max(-1.0, Math.min(1.0, v));
    }
}

