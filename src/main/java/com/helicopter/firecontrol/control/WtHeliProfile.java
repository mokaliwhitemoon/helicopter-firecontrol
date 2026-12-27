package com.helicopter.firecontrol.control;

import java.util.Locale;


































public final class WtHeliProfile {

    public enum Id {
        MI24V, KA50, KA52, AH64D, MI28N, AH1F
    }

    
    public static final double NA = Double.NaN;

    
    public static final double GAME_TOP_SPEED_MPS = 25.0;
    
    public static final double GAME_HORIZ_SOFT_START_MPS = 22.0;
    
    public static final double GAME_DESCENT_LOW_VH_MPS = 11.11111;
    public static final double GAME_DESCENT_HIGH_VH_MPS = 22.22222;
    public static final double GAME_DESCENT_LOW_MPS = 2.0;
    public static final double GAME_DESCENT_HIGH_MPS = 4.0;

    
    public final Id id;
    public final String displayName;
    
    public final double takeoffMassKg;
    
    public final double[] momentOfInertia;
    
    public final double vneKmh;
    
    public final double vneControlKmh;
    public final double maxSpeedNearGroundKmh;
    public final double maxSpeedAtAltitudeKmh;
    public final double vneMach;
    
    public final double[] rateMaxDps;
    
    public final double[] angleMaxDeg;
    
    public final double[] velMax;
    
    public final String engineType;
    public final double engineThrust;
    public final double rpmMin;
    public final double rpmMax;
    public final double engineMassKg;
    
    public final double[] climbMaxMps;
    public final double[] throttleLimits;
    public final double[] climbMinLimByHorSpeed;

    private WtHeliProfile(Id id, String displayName, double takeoffMassKg, double[] inertia,
                          double vneKmh, double vneControlKmh, double maxNg, double maxAlt, double vneMach,
                          double[] rateMaxDps, double[] angleMaxDeg, double[] velMax,
                          String engineType, double engineThrust, double rpmMin, double rpmMax, double engineMassKg,
                          double[] climbMaxMps, double[] throttleLimits, double[] climbMinLimByHorSpeed) {
        this.id = id;
        this.displayName = displayName;
        this.takeoffMassKg = takeoffMassKg;
        this.momentOfInertia = inertia.clone();
        this.vneKmh = vneKmh;
        this.vneControlKmh = vneControlKmh;
        this.maxSpeedNearGroundKmh = maxNg;
        this.maxSpeedAtAltitudeKmh = maxAlt;
        this.vneMach = vneMach;
        this.rateMaxDps = rateMaxDps.clone();
        this.angleMaxDeg = angleMaxDeg.clone();
        this.velMax = velMax.clone();
        this.engineType = engineType;
        this.engineThrust = engineThrust;
        this.rpmMin = rpmMin;
        this.rpmMax = rpmMax;
        this.engineMassKg = engineMassKg;
        this.climbMaxMps = climbMaxMps.clone();
        this.throttleLimits = throttleLimits.clone();
        this.climbMinLimByHorSpeed = climbMinLimByHorSpeed.clone();
    }

    
    private static final double[] ANGLE_R45_P30 = {45.0, 30.0};
    private static final double[] VEL_30_100 = {30.0, 100.0};
    private static final double[] CLIMB_MAX = {-5.0, 6.0};
    private static final double[] THROTTLE_LIMITS = {0.05, 0.95};
    
    private static final double[] CLIMB_MIN_BY_HOR = {40.0, -3.0, 80.0, -15.0};

    private static final WtHeliProfile[] ALL = {
            new WtHeliProfile(Id.MI24V, "Mi-24V", 11500.0, new double[]{35500, 60500, 60500},
                    520.0, 320.0, 335.0, 300.0, 0.79,
                    new double[]{50.0, 50.0, 55.0}, ANGLE_R45_P30, VEL_30_100,
                    "TurboProp", 8000.0, 7000.0, 15000.0, 900.0,
                    CLIMB_MAX, THROTTLE_LIMITS, CLIMB_MIN_BY_HOR),
            new WtHeliProfile(Id.KA50, "Ka-50", 10800.0, new double[]{35500, 60500, 60500},
                    540.0, 310.0, 299.88, 300.0, 0.79,
                    new double[]{70.0, 60.0, 55.0}, ANGLE_R45_P30, VEL_30_100,
                    "TurboProp", 8000.0, 7000.0, 15000.0, 320.0,
                    CLIMB_MAX, THROTTLE_LIMITS, CLIMB_MIN_BY_HOR),
            new WtHeliProfile(Id.KA52, "Ka-52", 11200.0, new double[]{30500, 60500, 60500},
                    540.0, 310.0, 299.88, 300.0, 0.79,
                    
                    new double[]{NA, NA, NA}, ANGLE_R45_P30, VEL_30_100,
                    "TurboProp", 8000.0, 7000.0, 15000.0, 320.0,
                    CLIMB_MAX, THROTTLE_LIMITS, CLIMB_MIN_BY_HOR),
            new WtHeliProfile(Id.AH64D, "AH-64D", 10433.0, new double[]{22500, 40500, 40500},
                    NA, 340.0, 295.2, 300.0, NA,
                    new double[]{70.0, 70.0, 50.0}, ANGLE_R45_P30, VEL_30_100,
                    "TurboProp", 8000.0, 12500.0, 20900.0, 207.0,
                    CLIMB_MAX, THROTTLE_LIMITS, CLIMB_MIN_BY_HOR),
            new WtHeliProfile(Id.MI28N, "Mi-28N", 11500.0, new double[]{35500, 60500, 60500},
                    NA, 310.0, 335.0, 300.0, NA,
                    new double[]{80.0, 80.0, 55.0}, ANGLE_R45_P30, VEL_30_100,
                    "TurboProp", 8000.0, 7000.0, 15000.0, 350.0,
                    CLIMB_MAX, THROTTLE_LIMITS, CLIMB_MIN_BY_HOR),
            new WtHeliProfile(Id.AH1F, "AH-1F", 4535.0, new double[]{6000, 11000, 11000},
                    450.0, NA, 250.0, 200.0, 0.79,
                    
                    new double[]{NA, NA, 60.0}, ANGLE_R45_P30, VEL_30_100,
                    "TurboProp", 8000.0, 3000.0, 6600.0, 900.0,
                    CLIMB_MAX, THROTTLE_LIMITS, CLIMB_MIN_BY_HOR)
    };

    private static final WtHeliProfile DEFAULT = ALL[0];

    public static WtHeliProfile defaultProfile() {
        return DEFAULT;
    }

    
    public static WtHeliProfile byId(String name) {
        if (name == null) {
            return DEFAULT;
        }
        String k = name.trim().toUpperCase(Locale.ROOT).replace("-", "").replace("_", "");
        for (WtHeliProfile p : ALL) {
            if (p.id.name().equals(k)) {
                return p;
            }
        }
        return DEFAULT;
    }

    public static WtHeliProfile[] all() {
        return ALL.clone();
    }

    

    



    public static double interp4(double[] t, double x) {
        if (t == null || t.length < 4 || !Double.isFinite(x)) {
            return Double.NaN;
        }
        double x0 = t[0], y0 = t[1], x1 = t[2], y1 = t[3];
        if (!Double.isFinite(x0) || !Double.isFinite(y0) || !Double.isFinite(x1) || !Double.isFinite(y1)) {
            return Double.NaN;
        }
        if (x <= x0) {
            return y0;
        }
        if (x >= x1) {
            return y1;
        }
        if (Math.abs(x1 - x0) < 1.0e-12) {
            return y0;
        }
        double r = (x - x0) / (x1 - x0);
        return y0 + (y1 - y0) * r;
    }

    
    public static double climbMinLimMpsForHorSpeed(double horSpeedMps, WtHeliProfile profile) {
        if (!Double.isFinite(horSpeedMps)) {
            return Double.NaN;
        }
        WtHeliProfile p = profile == null ? DEFAULT : profile;
        return interp4(p.climbMinLimByHorSpeed, horSpeedMps * 3.6);
    }

    




    public static double gameDescentLimitForHorSpeed(double horSpeedMps) {
        if (!Double.isFinite(horSpeedMps)) {
            return GAME_DESCENT_LOW_MPS;
        }
        if (horSpeedMps <= GAME_DESCENT_LOW_VH_MPS) {
            return GAME_DESCENT_LOW_MPS;
        }
        if (horSpeedMps >= GAME_DESCENT_HIGH_VH_MPS) {
            return GAME_DESCENT_HIGH_MPS;
        }
        double r = (horSpeedMps - GAME_DESCENT_LOW_VH_MPS) / (GAME_DESCENT_HIGH_VH_MPS - GAME_DESCENT_LOW_VH_MPS);
        return GAME_DESCENT_LOW_MPS + (GAME_DESCENT_HIGH_MPS - GAME_DESCENT_LOW_MPS) * r;
    }

    
    public static double fallbackOr(double value, double fallback) {
        return Double.isFinite(value) ? value : fallback;
    }

    
    public double vneControlMps() {
        return Double.isFinite(vneControlKmh) ? vneControlKmh / 3.6 : Double.NaN;
    }

    

    




    public static java.util.List<String> validate() {
        java.util.List<String> issues = new java.util.ArrayList<>();
        if (ALL.length != 6) {
            issues.add("profile 数量=" + ALL.length + "，应为 6");
        }
        java.util.Set<Id> seen = new java.util.HashSet<>();
        for (WtHeliProfile p : ALL) {
            if (!seen.add(p.id)) {
                issues.add(p.id + " 重复 ID");
            }
            if (!(p.takeoffMassKg > 1.0) || !Double.isFinite(p.takeoffMassKg)) {
                issues.add(p.id + " takeoffMassKg 非法: " + p.takeoffMassKg);
            }
            if (p.momentOfInertia == null || p.momentOfInertia.length != 3 || !allFinitePos(p.momentOfInertia)) {
                issues.add(p.id + " momentOfInertia 非法");
            }
            if (p.rateMaxDps == null || p.rateMaxDps.length != 3) {
                issues.add(p.id + " rateMaxDps 长度≠3");
            }
            if (p.angleMaxDeg == null || p.angleMaxDeg.length != 2 || !allFinitePos(p.angleMaxDeg)) {
                issues.add(p.id + " angleMaxDeg 非法");
            }
            if (p.velMax == null || p.velMax.length != 2) {
                issues.add(p.id + " velMax 长度≠2");
            }
            if (p.climbMaxMps == null || p.climbMaxMps.length != 2 || !allFinite(p.climbMaxMps)) {
                issues.add(p.id + " climbMaxMps 非法");
            }
            if (p.throttleLimits == null || p.throttleLimits.length != 2 || !allFinite(p.throttleLimits)) {
                issues.add(p.id + " throttleLimits 非法");
            }
            if (p.climbMinLimByHorSpeed == null || p.climbMinLimByHorSpeed.length != 4 || !allFinite(p.climbMinLimByHorSpeed)) {
                issues.add(p.id + " climbMinLimByHorSpeed 非法");
            }
            if (!(p.engineThrust > 0.0) || !Double.isFinite(p.engineThrust)) {
                issues.add(p.id + " engineThrust 非法");
            }
            if (!(p.rpmMin > 0.0) || !(p.rpmMax > p.rpmMin) || !Double.isFinite(p.rpmMax)) {
                issues.add(p.id + " RPM 区间非法");
            }
            if (!(p.engineMassKg > 0.0)) {
                issues.add(p.id + " engineMassKg 非法");
            }
            
            for (String f : new String[]{"vneKmh", "vneControlKmh", "maxSpeedNearGroundKmh", "maxSpeedAtAltitudeKmh"}) {
                double v = switch (f) {
                    case "vneKmh" -> p.vneKmh;
                    case "vneControlKmh" -> p.vneControlKmh;
                    case "maxSpeedNearGroundKmh" -> p.maxSpeedNearGroundKmh;
                    default -> p.maxSpeedAtAltitudeKmh;
                };
                if (!Double.isNaN(v) && !(v > 0.0 && Double.isFinite(v))) {
                    issues.add(p.id + " " + f + " 既非 NA 也非正有限: " + v);
                }
            }
            if (!Double.isNaN(p.vneMach) && !(p.vneMach > 0.0 && p.vneMach < 1.5)) {
                issues.add(p.id + " vneMach 非法: " + p.vneMach);
            }
            
        }
        return issues;
    }

    private static boolean allFinite(double[] a) {
        for (double v : a) {
            if (!Double.isFinite(v)) {
                return false;
            }
        }
        return true;
    }

    private static boolean allFinitePos(double[] a) {
        for (double v : a) {
            if (!(v > 0.0) || !Double.isFinite(v)) {
                return false;
            }
        }
        return true;
    }
}
