package com.helicopter.firecontrol.config;































public final class HandlingTuning {

    private HandlingTuning() {
    }

    
    public static final String VERSION = "1";

    
    private static volatile Snapshot current = new Snapshot();

    





    public static Snapshot get() {
        return current;
    }

    




    public static void apply(Snapshot next) {
        if (next != null) {
            current = next;
        }
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    public static final String PRESET_CLASSIC = "classic";
    public static final String PRESET_BALANCED = "balanced";
    public static final String PRESET_AGGRESSIVE = "aggressive";

    
    public static final String DEFAULT_PRESET = PRESET_CLASSIC;

    
    public static final java.util.List<String> PRESET_NAMES =
            java.util.List.of(PRESET_CLASSIC, PRESET_BALANCED, PRESET_AGGRESSIVE);

    




    public static final java.util.List<String> PRESET_OVERRIDDEN_KEYS = java.util.List.of(
            "enableVerticalGovernor",
            "enableLandingAssist",
            "collectiveSlewPerSec",
            "tauCollective",
            "compAccel",
            "rollTotalMax",
            
            "enableInputShaping");

    
    
    
    
    
    
    public static final boolean CLASSIC_ENABLE_VERTICAL_GOVERNOR = false;
    public static final boolean CLASSIC_ENABLE_LANDING_ASSIST = false;
    public static final double CLASSIC_COLLECTIVE_SLEW_PER_SEC = 5.0;
    public static final double CLASSIC_TAU_COLLECTIVE = 0.0;
    public static final double CLASSIC_COMP_ACCEL = 0.0;
    public static final double CLASSIC_ROLL_TOTAL_MAX = 40.0;
    public static final double CLASSIC_WS_PITCH = 40.0;
    public static final double CLASSIC_HEAD_AIM_MAX_TILT = 55.0;
    public static final double CLASSIC_MANUAL_OVERRIDE_THRESHOLD = 0.3;
    public static final boolean CLASSIC_CAMERA_WORLD_LOCK = true;
    
    public static final boolean CLASSIC_ENABLE_INPUT_SHAPING = false;

    
    
    
    public static final boolean BALANCED_ENABLE_VERTICAL_GOVERNOR = true;
    public static final boolean BALANCED_ENABLE_LANDING_ASSIST = true;
    public static final double BALANCED_COLLECTIVE_SLEW_PER_SEC = 0.70;
    public static final double BALANCED_TAU_COLLECTIVE = 0.15;
    public static final double BALANCED_COMP_ACCEL = 2.0;
    public static final double BALANCED_ROLL_TOTAL_MAX = 48.0;
    public static final double BALANCED_WS_PITCH = 40.0;
    public static final double BALANCED_HEAD_AIM_MAX_TILT = 55.0;
    public static final double BALANCED_MANUAL_OVERRIDE_THRESHOLD = 0.3;
    public static final boolean BALANCED_CAMERA_WORLD_LOCK = true;
    
    public static final boolean BALANCED_ENABLE_INPUT_SHAPING = true;

    
    
    
    public static final boolean AGGRESSIVE_ENABLE_VERTICAL_GOVERNOR = true;
    public static final boolean AGGRESSIVE_ENABLE_LANDING_ASSIST = true;
    public static final double AGGRESSIVE_COLLECTIVE_SLEW_PER_SEC = 0.35;
    public static final double AGGRESSIVE_TAU_COLLECTIVE = 0.30;
    public static final double AGGRESSIVE_COMP_ACCEL = 4.0;
    public static final double AGGRESSIVE_ROLL_TOTAL_MAX = 55.0;
    public static final double AGGRESSIVE_WS_PITCH = 40.0;
    public static final double AGGRESSIVE_HEAD_AIM_MAX_TILT = 55.0;
    public static final double AGGRESSIVE_MANUAL_OVERRIDE_THRESHOLD = 0.3;
    public static final boolean AGGRESSIVE_CAMERA_WORLD_LOCK = true;
    
    public static final boolean AGGRESSIVE_ENABLE_INPUT_SHAPING = true;

    
    public static boolean isValidPreset(String raw) {
        return raw != null && PRESET_NAMES.contains(raw.trim().toLowerCase(java.util.Locale.ROOT));
    }

    
    public static String normalizePreset(String raw) {
        if (raw == null) {
            return DEFAULT_PRESET;
        }
        String t = raw.trim().toLowerCase(java.util.Locale.ROOT);
        return PRESET_NAMES.contains(t) ? t : DEFAULT_PRESET;
    }

    




    public static Snapshot presetBaseline(String preset) {
        Snapshot s = new Snapshot();
        String p = normalizePreset(preset);
        s.preset = p;
        if (PRESET_BALANCED.equals(p)) {
            s.enableVerticalGovernor = BALANCED_ENABLE_VERTICAL_GOVERNOR;
            s.enableLandingAssist = BALANCED_ENABLE_LANDING_ASSIST;
            s.collectiveSlewPerSec = BALANCED_COLLECTIVE_SLEW_PER_SEC;
            s.tauCollective = BALANCED_TAU_COLLECTIVE;
            s.compAccel = BALANCED_COMP_ACCEL;
            s.rollTotalMax = BALANCED_ROLL_TOTAL_MAX;
            s.wsPitch = BALANCED_WS_PITCH;
            s.headAimMaxTilt = BALANCED_HEAD_AIM_MAX_TILT;
            s.manualOverrideThreshold = BALANCED_MANUAL_OVERRIDE_THRESHOLD;
            s.cameraWorldLock = BALANCED_CAMERA_WORLD_LOCK;
            s.enableInputShaping = BALANCED_ENABLE_INPUT_SHAPING;
        } else if (PRESET_AGGRESSIVE.equals(p)) {
            s.enableVerticalGovernor = AGGRESSIVE_ENABLE_VERTICAL_GOVERNOR;
            s.enableLandingAssist = AGGRESSIVE_ENABLE_LANDING_ASSIST;
            s.collectiveSlewPerSec = AGGRESSIVE_COLLECTIVE_SLEW_PER_SEC;
            s.tauCollective = AGGRESSIVE_TAU_COLLECTIVE;
            s.compAccel = AGGRESSIVE_COMP_ACCEL;
            s.rollTotalMax = AGGRESSIVE_ROLL_TOTAL_MAX;
            s.wsPitch = AGGRESSIVE_WS_PITCH;
            s.headAimMaxTilt = AGGRESSIVE_HEAD_AIM_MAX_TILT;
            s.manualOverrideThreshold = AGGRESSIVE_MANUAL_OVERRIDE_THRESHOLD;
            s.cameraWorldLock = AGGRESSIVE_CAMERA_WORLD_LOCK;
            s.enableInputShaping = AGGRESSIVE_ENABLE_INPUT_SHAPING;
        } else {
            s.enableVerticalGovernor = CLASSIC_ENABLE_VERTICAL_GOVERNOR;
            s.enableLandingAssist = CLASSIC_ENABLE_LANDING_ASSIST;
            s.collectiveSlewPerSec = CLASSIC_COLLECTIVE_SLEW_PER_SEC;
            s.tauCollective = CLASSIC_TAU_COLLECTIVE;
            s.compAccel = CLASSIC_COMP_ACCEL;
            s.rollTotalMax = CLASSIC_ROLL_TOTAL_MAX;
            s.wsPitch = CLASSIC_WS_PITCH;
            s.headAimMaxTilt = CLASSIC_HEAD_AIM_MAX_TILT;
            s.manualOverrideThreshold = CLASSIC_MANUAL_OVERRIDE_THRESHOLD;
            s.cameraWorldLock = CLASSIC_CAMERA_WORLD_LOCK;
            s.enableInputShaping = CLASSIC_ENABLE_INPUT_SHAPING;
        }
        return s;
    }

    
    public static String describePreset(Snapshot s) {
        if (s == null) {
            return "档位=? 垂直整形=? 近地缓冲=?";
        }
        return "档位=" + s.preset
                + " 垂直整形=" + (s.enableVerticalGovernor ? "开" : "关")
                + " 近地缓冲=" + (s.enableLandingAssist ? "开" : "关")
                + " 输入整形=" + (s.enableInputShaping ? "开" : "关");
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    









    public static final double VERTICAL_CAP_MAX_PRESS = 0.85;

    
    public static final double VERTICAL_CAP_MIN_SOFTNESS = 0.01;

    









    public static double verticalCapPress(double vy, boolean enabled,
                                          double capUp, double capDown, double softness) {
        if (!enabled || !Double.isFinite(vy)) {
            return 0.0;
        }
        double excess;
        if (Double.isFinite(capUp) && capUp > 0.0 && vy > capUp) {
            excess = (vy - capUp) / capUp;
        } else if (Double.isFinite(capDown) && capDown > 0.0 && vy < -capDown) {
            excess = (-vy - capDown) / capDown;
        } else {
            return 0.0;         
        }
        double band = (Double.isFinite(softness) && softness > VERTICAL_CAP_MIN_SOFTNESS)
                ? softness : VERTICAL_CAP_MIN_SOFTNESS;
        double press = VERTICAL_CAP_MAX_PRESS * excess / band;
        if (!Double.isFinite(press)) {
            return 0.0;
        }
        return Math.min(VERTICAL_CAP_MAX_PRESS, Math.max(0.0, press));
    }

    









    public static double verticalCappedCollective(double collective, double vy, boolean enabled,
                                                  double capUp, double capDown, double softness,
                                                  double maxCollective) {
        if (!Double.isFinite(collective)) {
            return collective;     
        }
        double press = verticalCapPress(vy, enabled, capUp, capDown, softness);
        if (press <= 0.0) {
            return collective;     
        }
        
        double out = vy > capUp ? collective * (1.0 - press) : collective * (1.0 + press);
        double hi = Double.isFinite(maxCollective) ? Math.max(0.0, maxCollective) : 1.0;
        if (!Double.isFinite(out)) {
            return collective;
        }
        return Math.min(hi, Math.max(0.0, out));
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final double VERTICAL_ENVELOPE_MIN_SPEED = 0.05;

    













    public static double verticalCapEnvelope(double prevEnvelope, double vy, double dtSec,
                                             double accelLimitMps2,
                                             double capUp, double capDown) {
        double cur = Double.isFinite(prevEnvelope) ? prevEnvelope : 0.0;
        if (!Double.isFinite(vy)) {
            return cur;
        }
        double up = (Double.isFinite(capUp) && capUp > 0.0) ? capUp : 0.0;
        double down = (Double.isFinite(capDown) && capDown > 0.0) ? capDown : 0.0;
        double target = vy >= 0.0 ? up : -down;
        if (!Double.isFinite(dtSec) || dtSec <= 0.0
                || !Double.isFinite(accelLimitMps2) || accelLimitMps2 <= 0.0) {
            return target;   
        }
        double step = accelLimitMps2 * dtSec;
        if (!Double.isFinite(step) || step <= 0.0) {
            return target;
        }
        double delta = target - cur;
        if (delta > step) {
            delta = step;
        } else if (delta < -step) {
            delta = -step;
        }
        double out = cur + delta;
        return Double.isFinite(out) ? out : target;
    }

    











    public static double verticalCapPressEnvelope(double vy, double envelope, double softness) {
        if (!Double.isFinite(vy) || !Double.isFinite(envelope)) {
            return 0.0;
        }
        final double speed = Math.abs(vy);
        final double allowed;
        if (vy >= 0.0) {
            allowed = envelope >= 0.0 ? envelope : 0.0;
        } else {
            allowed = envelope <= 0.0 ? -envelope : 0.0;
        }
        if (speed <= allowed) {
            return 0.0;
        }
        double band = (Double.isFinite(softness) && softness > VERTICAL_CAP_MIN_SOFTNESS)
                ? softness : VERTICAL_CAP_MIN_SOFTNESS;
        double base = Math.max(allowed, VERTICAL_ENVELOPE_MIN_SPEED);
        double press = VERTICAL_CAP_MAX_PRESS * ((speed - allowed) / base) / band;
        if (!Double.isFinite(press)) {
            return 0.0;
        }
        return Math.min(VERTICAL_CAP_MAX_PRESS, Math.max(0.0, press));
    }

    





    public static double verticalCappedCollectiveEnvelope(double collective, double vy,
                                                          double envelope, double softness,
                                                          double maxCollective) {
        if (!Double.isFinite(collective)) {
            return collective;
        }
        double press = verticalCapPressEnvelope(vy, envelope, softness);
        if (press <= 0.0) {
            return collective;
        }
        double out = vy >= 0.0 ? collective * (1.0 - press) : collective * (1.0 + press);
        double hi = Double.isFinite(maxCollective) ? Math.max(0.0, maxCollective) : 1.0;
        if (!Double.isFinite(out)) {
            return collective;
        }
        return Math.min(hi, Math.max(0.0, out));
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    
    
    public static final double D_VERTICAL_ACCEL_LIMIT_MPS2 = 1.25;
    public static final double D_VERTICAL_CAP_UP_MPS = 1.5;
    public static final double D_VERTICAL_CAP_DOWN_MPS = 1.75;

    
    public static final double TW_DERIVED_MAX_FACTOR = 1.5;

    
    
    
    
    
    
    
    
    
    
    public static final double WT_VNE_KMH = 520.0;
    public static final double WT_VNE_CONTROL_KMH = 320.0;
    public static final double WT_MAX_SPEED_NEAR_GROUND_KMH = 335.0;
    public static final double WT_MAX_SPEED_AT_ALTITUDE_KMH = 300.0;
    public static final double WT_AILERON_EFFECTIVE_SPEED_KMH = 482.0;
    public static final double WT_RUDDER_EFFECTIVE_SPEED_KMH = 400.0;
    public static final double WT_ELEVATOR_EFFECTIVE_SPEED_KMH = 500.0;

    
    public static double kmhToMps(double kmh) {
        return kmh / 3.6;
    }

    
    public static double wtVneControlMps() {
        return WT_VNE_CONTROL_KMH / 3.6;
    }

    
    public static double wtMaxSpeedAtAltitudeMps() {
        return WT_MAX_SPEED_AT_ALTITUDE_KMH / 3.6;
    }

    
    public static double twEffective(double twMeasured, double thrustToWeightMax) {
        double max = (Double.isFinite(thrustToWeightMax) && thrustToWeightMax >= 1.0)
                ? thrustToWeightMax : 2.0;
        double tw = Double.isFinite(twMeasured) ? twMeasured : 1.0;
        return Math.max(1.0, Math.min(max, tw));
    }

    
    public static double twAgilityScale(double twEff, double exponent) {
        double e = Double.isFinite(exponent) ? exponent : 0.5;
        double tw = Double.isFinite(twEff) ? twEff : 1.0;
        double s = Math.pow(Math.max(0.05, tw) / 2.0, e);
        if (!Double.isFinite(s)) {
            return 1.0;
        }
        return Math.max(0.5, Math.min(2.0, s));
    }

    
    public static double twDerivedVerticalAccelLimit(double twEff, double gravity,
                                                     double accelScale) {
        double g = (Double.isFinite(gravity) && gravity > 1.0e-6) ? gravity : 11.0;
        double scale = (Double.isFinite(accelScale) && accelScale > 0.0) ? accelScale : 0.5;
        double tw = Double.isFinite(twEff) ? twEff : 1.0;
        double v = g * Math.max(0.0, tw - 1.0) * scale;
        v = Math.max(0.6, Math.min(4.0, v));
        return Math.min(v, D_VERTICAL_ACCEL_LIMIT_MPS2 * TW_DERIVED_MAX_FACTOR);
    }

    
    public static double twDerivedVerticalCapUp(double accelLimitMps2, double climbRefHeightM) {
        double h = (Double.isFinite(climbRefHeightM) && climbRefHeightM > 0.0)
                ? climbRefHeightM : 6.0;
        double a = (Double.isFinite(accelLimitMps2) && accelLimitMps2 > 0.0)
                ? accelLimitMps2 : D_VERTICAL_ACCEL_LIMIT_MPS2;
        double v = Math.sqrt(2.0 * a * h);
        v = Math.max(0.8, Math.min(4.0, v));
        return Math.min(v, D_VERTICAL_CAP_UP_MPS * TW_DERIVED_MAX_FACTOR);
    }

    
    public static double twDerivedVerticalCapDown(double capUpMps) {
        double up = (Double.isFinite(capUpMps) && capUpMps > 0.0)
                ? capUpMps : D_VERTICAL_CAP_UP_MPS;
        double v = up * (D_VERTICAL_CAP_DOWN_MPS / D_VERTICAL_CAP_UP_MPS);
        return Math.min(v, D_VERTICAL_CAP_DOWN_MPS * TW_DERIVED_MAX_FACTOR);
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final double BUDGET_HOVER_FALLBACK = 0.75;

    
    public static final double BUDGET_GRAVITY_FALLBACK = 11.0;

    
    public static final double DEFAULT_ATTITUDE_PRIORITY_ENTER_DEG = 20.0;

    
    public static final double DEFAULT_ATTITUDE_PRIORITY_EXIT_DEG = 10.0;

    
    public static final double DEFAULT_ATTITUDE_PRIORITY_SCALE = 0.7;

    








    public static double thrustBudgetMaxAccel(double twEff, double gravity) {
        final double g = (Double.isFinite(gravity) && gravity > 1.0e-6)
                ? gravity : BUDGET_GRAVITY_FALLBACK;
        final double tw = Double.isFinite(twEff) ? Math.max(1.0, twEff) : 1.0;
        final double a = g * (tw - 1.0);
        if (!Double.isFinite(a) || a <= 0.0) {
            return 0.0;
        }
        return a;
    }

    










    public static double collectiveCeiling(double hoverCollective, double maxAccel, double gravity) {
        final double g = (Double.isFinite(gravity) && gravity > 1.0e-6)
                ? gravity : BUDGET_GRAVITY_FALLBACK;
        final double hover = (Double.isFinite(hoverCollective) && hoverCollective > 0.0)
                ? hoverCollective : BUDGET_HOVER_FALLBACK;
        final double a = (Double.isFinite(maxAccel) && maxAccel > 0.0) ? maxAccel : 0.0;
        final double c = hover * (1.0 + a / g);
        if (!Double.isFinite(c)) {
            return 1.0;
        }
        return Math.min(1.0, Math.max(0.0, c));
    }

    









    public static boolean attitudePriorityActive(boolean prevActive, double attErrDeg,
                                                 boolean enabled,
                                                 double enterDeg, double exitDeg) {
        if (!enabled || !Double.isFinite(attErrDeg)) {
            return false;
        }
        final double enter = (Double.isFinite(enterDeg) && enterDeg > 0.0)
                ? enterDeg : DEFAULT_ATTITUDE_PRIORITY_ENTER_DEG;
        final double exit = (Double.isFinite(exitDeg) && exitDeg >= 0.0)
                ? exitDeg : DEFAULT_ATTITUDE_PRIORITY_EXIT_DEG;
        if (prevActive) {
            return !(attErrDeg <= exit);
        }
        return attErrDeg >= enter;
    }

    




    public static double attitudePriorityScale(boolean active, boolean enabled, double priorityScale) {
        if (!enabled || !active) {
            return 1.0;      
        }
        final double s = (Double.isFinite(priorityScale) && priorityScale > 0.0)
                ? priorityScale : DEFAULT_ATTITUDE_PRIORITY_SCALE;
        return Math.min(1.0, s);
    }

    













    public static double thrustBudgetScale(double ceiling, boolean enableCeiling, double ceilingScale,
                                           boolean priorityActive, boolean enablePriority,
                                           double priorityScale) {
        double scale = 1.0;
        if (enableCeiling) {
            final double c = Double.isFinite(ceiling) ? Math.min(1.0, Math.max(0.0, ceiling)) : 1.0;
            final double cs = (Double.isFinite(ceilingScale) && ceilingScale > 0.0) ? ceilingScale : 1.0;
            scale *= c * cs;
        }
        scale *= attitudePriorityScale(priorityActive, enablePriority, priorityScale);
        if (!Double.isFinite(scale)) {
            return 1.0;
        }
        return Math.min(1.0, Math.max(0.0, scale));
    }

    




    public static double thrustBudgetCollective(double collective, double budgetScale,
                                                double maxCollective) {
        if (!Double.isFinite(collective) || !Double.isFinite(budgetScale)) {
            return collective;
        }
        final double hi = (Double.isFinite(maxCollective) && maxCollective > 0.0)
                ? maxCollective : 1.0;
        final double out = Math.min(collective, Math.max(0.0, budgetScale));
        return Math.min(hi, Math.max(0.0, out));
    }

    
    
    

    
    public static final double DEEP_ROLL_TOTAL_MAX_DEG = 89.0;

    





    public static double effectiveRollTotalMax(double rollTotalMax, boolean allowDeepRoll) {
        double base = (Double.isFinite(rollTotalMax) && rollTotalMax > 0.0)
                ? Math.min(rollTotalMax, 89.0) : 80.0;
        return allowDeepRoll ? Math.max(base, DEEP_ROLL_TOTAL_MAX_DEG) : base;
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final double THRUST_TO_WEIGHT_MIN = 1.0;

    
    public static final double THRUST_TO_WEIGHT_MAX = 10.0;

    
    private static final java.util.concurrent.ConcurrentHashMap<java.util.UUID, Double>
            AIRCRAFT_TWR_MAX = new java.util.concurrent.ConcurrentHashMap<>();

    















    public static double weightThrustScale(double collectiveBefore, double twrMeasured,
                                           double thrustToWeightMax, boolean enabled) {
        if (!enabled) {
            return 1.0;                                  
        }
        if (!Double.isFinite(collectiveBefore) || collectiveBefore <= 0.0) {
            return 1.0;                                  
        }
        if (!Double.isFinite(twrMeasured) || twrMeasured <= 0.0) {
            return 1.0;                                  
        }
        if (!Double.isFinite(thrustToWeightMax) || thrustToWeightMax <= 0.0) {
            return 1.0;
        }
        double scale = thrustToWeightMax / (twrMeasured * collectiveBefore);
        if (!Double.isFinite(scale)) {
            return 1.0;
        }
        return Math.min(1.0, Math.max(0.0, scale));
    }

    




    public static void setAircraftThrustToWeightMax(java.util.UUID subLevelId, double value) {
        if (subLevelId == null) {
            return;
        }
        if (!Double.isFinite(value) || value < THRUST_TO_WEIGHT_MIN
                || value > THRUST_TO_WEIGHT_MAX) {
            AIRCRAFT_TWR_MAX.remove(subLevelId);
            return;
        }
        AIRCRAFT_TWR_MAX.put(subLevelId, value);
    }

    
    public static void clearAircraftThrustToWeightMax(java.util.UUID subLevelId) {
        if (subLevelId != null) {
            AIRCRAFT_TWR_MAX.remove(subLevelId);
        }
    }

    
    public static boolean hasAircraftThrustToWeightMax(java.util.UUID subLevelId) {
        return subLevelId != null && AIRCRAFT_TWR_MAX.containsKey(subLevelId);
    }

    
    public static double aircraftThrustToWeightMax(java.util.UUID subLevelId) {
        if (subLevelId == null) {
            return Double.NaN;
        }
        Double v = AIRCRAFT_TWR_MAX.get(subLevelId);
        return (v != null && Double.isFinite(v) && v > 0.0) ? v : Double.NaN;
    }

    





    public static double effectiveThrustToWeightMax(java.util.UUID subLevelId,
                                                    double globalDefault) {
        double per = aircraftThrustToWeightMax(subLevelId);
        if (Double.isFinite(per)) {
            return per;
        }
        return Double.isFinite(globalDefault) ? globalDefault : 1.6;
    }

    
    public static int aircraftThrustToWeightOverrideCount() {
        return AIRCRAFT_TWR_MAX.size();
    }

    
    public static void clearAllAircraftThrustToWeightMax() {
        AIRCRAFT_TWR_MAX.clear();
    }

    







    public static final class Snapshot {

        
        
        

        





        public String preset = HandlingTuning.DEFAULT_PRESET;

        





        public boolean enableVerticalGovernor = false;

        
        public boolean enableLandingAssist = false;

        
        
        
        

        




        public double vzMaxUp = 2.0;

        




        public double vzMaxDown = 1.2;

        




        public double accUp = 1.8;

        




        public double accDown = 1.8;

        
        public double deadband = 0.08;

        
        public double kp = 0.35;

        
        public double ki = 0.0;

        
        public double vyWindowSec = 0.5;

        
        public double tauVy = 0.25;

        
        
        
        
        
        
        
        
        
        
        

        




        public boolean enableVerticalCap = false;   

        





        public double verticalCapUpMps = D_VERTICAL_CAP_UP_MPS;

        





        public double verticalCapDownMps = D_VERTICAL_CAP_DOWN_MPS;

        





        public double verticalCapSoftness = 0.35;

        







        public double verticalAccelLimitMps2 = D_VERTICAL_ACCEL_LIMIT_MPS2;

        
        
        
        
        
        

        




        public boolean enableWeightThrustCap = false;   

        






        public double thrustToWeightMax = 2.0;

        



        public double twAccelScale = 0.5;

        



        public double twClimbRefHeightM = 6.0;

        



        public double twAgilityExponent = 0.5;

        








        public boolean enableTwDerivedVertical = false;

        
        
        
        
        
        

        







        public boolean enableCollectiveCeiling = false;   

        



        public double collectiveCeilingScale = 1.0;

        







        public boolean enableAttitudePriority = false;   

        
        public double attitudePriorityEnterDeg = HandlingTuning.DEFAULT_ATTITUDE_PRIORITY_ENTER_DEG;

        
        public double attitudePriorityExitDeg = HandlingTuning.DEFAULT_ATTITUDE_PRIORITY_EXIT_DEG;

        
        public double attitudePriorityScale = HandlingTuning.DEFAULT_ATTITUDE_PRIORITY_SCALE;

        
        
        
        
        
        

        




        public boolean enableHorizontalCap = false;   

        






        public boolean enableWtProfile = false;

        




        public double horizontalCapMps = 28.0;

        






        public double horizontalCapSoftness = 0.35;

        
        
        
        
        
        
        

        






        public double hudAnimTauSec = 0.06;

        








        public double wLateralPxPerDeg = 0.0;

        
        
        
        

        



        public double collectiveSlewPerSec = CLASSIC_COLLECTIVE_SLEW_PER_SEC;

        



        public double tauCollective = CLASSIC_TAU_COLLECTIVE;

        



        public double compAccel = CLASSIC_COMP_ACCEL;

        
        public double landingRangeM = 10.0;

        
        public double landingNearM = 5.0;

        
        public double sinkMax = 2.0;

        
        public double sinkMaxNear = 1.0;

        
        public double minHeight = 0.3;

        
        public double groundEffectRadius = 3.0;

        
        
        
        
        

        
        
        public double headAimMaxTilt = 89.0;

        
        
        public double headAimHardLimit = 89.0;

        


        public double rollTotalMax = CLASSIC_ROLL_TOTAL_MAX;

        









        public boolean allowDeepRoll = false;

        
        public double wsPitch = 40.0;

        
        public double manualOverrideThreshold = 0.3;

        
        public double nearVerticalEnter = 0.90;

        
        public double nearVerticalExit = 0.85;

        
        
        
        
        
        
        
        

        







        
    public double headAimYawRateMaxDegPerSec = 40.0;

    
    
    public double headAimYawDampingGain = 0.6;

        






        
    public double headAimPitchRateMaxDegPerSec = 50.0;

        





        
    public double headAimBodyYawRateMaxDegPerSec = 55.0;

        



        
    
    public double headAimDeadzoneEnterDeg = 0.8;

        


        
    public double headAimDeadzoneExitDeg = 0.4;

        



        public double headAimBankLargeErrScale = 0.5;

        



        public double headAimBankLargeErrDeg = 20.0;

        
        
        
        
        
        
        

        



        public boolean enableHeadAimBankFreeze = true;

        




        public double headAimBankFreezeEnterDeg = 60.0;

        



        public double headAimBankFreezeExitDeg = 50.0;

        
        
        

        





        public boolean cameraWorldLock = true;

        






        public boolean autoMeasure = true;

        
        
        

        



        public double collectiveToYaw = 0.65;

        



        public double collectiveToLateral = -0.10;

        
        
        
        
        
        
        public boolean autoYawHold = false;
        
        public double autoYawHoldKp = 0.02;
        
        public double autoYawHoldKd = 0.002;
        
        public double autoYawHoldMax = 1.00;
        
        public double autoYawHoldSign = 1.0;
        
        public double autoYawHoldPdMax = 0.50;

        
        
        
        
        
        

        






        public boolean enableInputShaping = false;

        







        public boolean enableLateralYawShaping = false;

        





        public boolean enableCoordinatedTurnAssist = false;

        




        public boolean enableGyroDiscVisualTilt = false;

        
        public double gyroDiscVisualTiltMaxDeg = 8.0;

        
        public double lateralInputRiseSec = 0.30;

        
        public double lateralInputReturnSec = 0.20;

        
        public double yawInputRiseSec = 0.18;

        
        public double yawInputReturnSec = 0.15;

        
        public double inputRiseSec = 1.0;

        
        public double inputReturnSec = 0.5;

        
        public double inputDeadzone = 0.05;

        
        public double throttleSlewPerSec = 0.6;

        
        
        
        
        
        
        
        
        

        






        public boolean enablePseudoSwashplate = false;

        

















        public double pseudoSwashplateKp = 300.0;

        
        public double pseudoSwashplateKd = 30.0;

        






        public double pseudoSwashplateTauMax = 120.0;

        






        public boolean pseudoSwashplateMassScaling = true;

        
        public double pseudoSwashplateGainPerKg = 2.8;

        






        public double pseudoSwashplateBodyLevelTiltDeg = 8.0;

        
        
        
        
        
        
        
        
        
        

        






        public boolean enableSwashplateV2 = false;   

        





        public double swashplateMaxDiscTiltDeg = 15.0;

        






        public double swashplateMaxHorizontalForceRatio = 0.18;

        
        public double swashplateGain = 0.7;

        







        public boolean lockBlockInteractionWhilePiloting = true;

        
        
        
        
        
        

        






        public boolean enableTaovWeaponLink = true;

        






        public double weaponAimDistance = 400.0;

        




        public int weaponFireCooldownMs = 200;

        
        
        
        
        
        
        
        
        
        

        





        public boolean showLockConeFrame = true;

        




        public double lockConeFallbackDeg = 12.0;

        




        public double lockConeFallbackRangeM = 1200.0;

        







        public boolean requireLockForMissiles = false;

        








        public boolean allowTaovInteractionWhilePiloting = true;

        
        
        
        
        
        
        
        
        
        
        
        

        






        public double noseMarkerRadiusPx = 0.0;

        





        public double noseMarkerEdgeDeg =
                com.helicopter.firecontrol.control.WeaponLink.NOSE_MARKER_DEFAULT_EDGE_DEG;

        




        public boolean noseMarkerDebugBoth = false;

        




        public boolean noseMarkerLog = true;

        
        
        
        
        
        
        
        
        
        
        

        





        public boolean tailRotorAutoSign = true;


        
        public Snapshot copy() {
            Snapshot s = new Snapshot();
            s.preset = preset;
            s.enableVerticalGovernor = enableVerticalGovernor;
            s.enableLandingAssist = enableLandingAssist;
            s.vzMaxUp = vzMaxUp;
            s.vzMaxDown = vzMaxDown;
            s.accUp = accUp;
            s.accDown = accDown;
            s.deadband = deadband;
            s.kp = kp;
            s.ki = ki;
            s.vyWindowSec = vyWindowSec;
            s.tauVy = tauVy;
            
            s.enableVerticalCap = enableVerticalCap;
            s.verticalCapUpMps = verticalCapUpMps;
            s.verticalCapDownMps = verticalCapDownMps;
            s.verticalCapSoftness = verticalCapSoftness;
            s.verticalAccelLimitMps2 = verticalAccelLimitMps2;
            
            s.enableWeightThrustCap = enableWeightThrustCap;
            s.thrustToWeightMax = thrustToWeightMax;
            s.twAccelScale = twAccelScale;
            s.twClimbRefHeightM = twClimbRefHeightM;
            s.twAgilityExponent = twAgilityExponent;
            s.enableTwDerivedVertical = enableTwDerivedVertical;   
            
            s.enableCollectiveCeiling = enableCollectiveCeiling;
            s.collectiveCeilingScale = collectiveCeilingScale;
            s.enableAttitudePriority = enableAttitudePriority;
            s.attitudePriorityEnterDeg = attitudePriorityEnterDeg;
            s.attitudePriorityExitDeg = attitudePriorityExitDeg;
            s.attitudePriorityScale = attitudePriorityScale;
            s.enableHorizontalCap = enableHorizontalCap;
            s.horizontalCapMps = horizontalCapMps;
            s.horizontalCapSoftness = horizontalCapSoftness;
            s.hudAnimTauSec = hudAnimTauSec;
            s.wLateralPxPerDeg = wLateralPxPerDeg;
            s.collectiveSlewPerSec = collectiveSlewPerSec;
            s.tauCollective = tauCollective;
            s.compAccel = compAccel;
            s.landingRangeM = landingRangeM;
            s.landingNearM = landingNearM;
            s.sinkMax = sinkMax;
            s.sinkMaxNear = sinkMaxNear;
            s.minHeight = minHeight;
            s.groundEffectRadius = groundEffectRadius;
            s.headAimMaxTilt = headAimMaxTilt;
            s.headAimHardLimit = headAimHardLimit;
            s.rollTotalMax = rollTotalMax;
            s.allowDeepRoll = allowDeepRoll;
            s.wsPitch = wsPitch;
            s.manualOverrideThreshold = manualOverrideThreshold;
            s.nearVerticalEnter = nearVerticalEnter;
            s.nearVerticalExit = nearVerticalExit;
            s.headAimYawRateMaxDegPerSec = headAimYawRateMaxDegPerSec;
        s.headAimYawDampingGain = headAimYawDampingGain;
            s.headAimPitchRateMaxDegPerSec = headAimPitchRateMaxDegPerSec;
            s.headAimBodyYawRateMaxDegPerSec = headAimBodyYawRateMaxDegPerSec;
            s.headAimDeadzoneEnterDeg = headAimDeadzoneEnterDeg;
            s.headAimDeadzoneExitDeg = headAimDeadzoneExitDeg;
            s.headAimBankLargeErrScale = headAimBankLargeErrScale;
            s.headAimBankLargeErrDeg = headAimBankLargeErrDeg;
            
            s.enableHeadAimBankFreeze = enableHeadAimBankFreeze;
            s.headAimBankFreezeEnterDeg = headAimBankFreezeEnterDeg;
            s.headAimBankFreezeExitDeg = headAimBankFreezeExitDeg;
            s.cameraWorldLock = cameraWorldLock;
            s.autoMeasure = autoMeasure;
            s.collectiveToYaw = collectiveToYaw;
            s.collectiveToLateral = collectiveToLateral;
            s.autoYawHold = autoYawHold;
            s.autoYawHoldKp = autoYawHoldKp;
            s.autoYawHoldKd = autoYawHoldKd;
            s.autoYawHoldMax = autoYawHoldMax;
            s.autoYawHoldPdMax = autoYawHoldPdMax;
            s.autoYawHoldSign = autoYawHoldSign;
            s.enableInputShaping = enableInputShaping;
            s.enableLateralYawShaping = enableLateralYawShaping;
            s.enableCoordinatedTurnAssist = enableCoordinatedTurnAssist;
            s.enableGyroDiscVisualTilt = enableGyroDiscVisualTilt;
            s.gyroDiscVisualTiltMaxDeg = gyroDiscVisualTiltMaxDeg;
            s.lateralInputRiseSec = lateralInputRiseSec;
            s.lateralInputReturnSec = lateralInputReturnSec;
            s.yawInputRiseSec = yawInputRiseSec;
            s.yawInputReturnSec = yawInputReturnSec;
            s.inputRiseSec = inputRiseSec;
            s.inputReturnSec = inputReturnSec;
            s.inputDeadzone = inputDeadzone;
            s.throttleSlewPerSec = throttleSlewPerSec;
            s.enablePseudoSwashplate = enablePseudoSwashplate;
            s.pseudoSwashplateKp = pseudoSwashplateKp;
            s.pseudoSwashplateKd = pseudoSwashplateKd;
            s.pseudoSwashplateTauMax = pseudoSwashplateTauMax;
            s.pseudoSwashplateBodyLevelTiltDeg = pseudoSwashplateBodyLevelTiltDeg;
            s.pseudoSwashplateMassScaling = pseudoSwashplateMassScaling;
            s.pseudoSwashplateGainPerKg = pseudoSwashplateGainPerKg;
            s.enableSwashplateV2 = enableSwashplateV2;
            s.swashplateMaxDiscTiltDeg = swashplateMaxDiscTiltDeg;
            s.swashplateMaxHorizontalForceRatio = swashplateMaxHorizontalForceRatio;
            s.swashplateGain = swashplateGain;
            s.lockBlockInteractionWhilePiloting = lockBlockInteractionWhilePiloting;
            
            s.enableTaovWeaponLink = enableTaovWeaponLink;
            s.weaponAimDistance = weaponAimDistance;
            s.weaponFireCooldownMs = weaponFireCooldownMs;
            
            s.showLockConeFrame = showLockConeFrame;
            s.lockConeFallbackDeg = lockConeFallbackDeg;
            s.lockConeFallbackRangeM = lockConeFallbackRangeM;
            s.requireLockForMissiles = requireLockForMissiles;
            s.allowTaovInteractionWhilePiloting = allowTaovInteractionWhilePiloting;
            
            s.noseMarkerRadiusPx = noseMarkerRadiusPx;
            s.noseMarkerEdgeDeg = noseMarkerEdgeDeg;
            s.noseMarkerDebugBoth = noseMarkerDebugBoth;
            s.noseMarkerLog = noseMarkerLog;
            
            s.tailRotorAutoSign = tailRotorAutoSign;
            return s;
        }
    }
}

