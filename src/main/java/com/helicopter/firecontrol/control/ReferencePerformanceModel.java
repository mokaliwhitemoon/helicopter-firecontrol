package com.helicopter.firecontrol.control;








public final class ReferencePerformanceModel {

    public static final double DEFAULT_MASS_SCALE = 100.0;
    public static final double UNSET_OVERRIDE_KG = -1.0;
    public static final String DEFAULT_PROFILE = "temporary_wt_comparison";
    public static final double GRAVITY = 9.81;

    private ReferencePerformanceModel() {
    }

    
    public record Settings(boolean enabled,
                           boolean temporaryMapping,
                           double massScale,
                           double massOverrideKg,
                           String profile) {
        public static Settings disabled() {
            return new Settings(false, true, DEFAULT_MASS_SCALE, UNSET_OVERRIDE_KG, DEFAULT_PROFILE);
        }

        public static Settings temporaryDefault() {
            return new Settings(true, true, DEFAULT_MASS_SCALE, UNSET_OVERRIDE_KG, DEFAULT_PROFILE);
        }
    }

    
    public record Result(boolean enabled,
                         String profile,
                         double actualMassKg,
                         double referenceMassKg,
                         double scaleFactor,
                         double actualThrustN,
                         double actualTorqueNm,
                         double actualTW,
                         double referenceTW,
                         double actualSpeedMps,
                         double referenceVneMps,
                         double speedRatio,
                         String fallbackReason) {
        public boolean referenceDataValid() {
            return fallbackReason == null || fallbackReason.isEmpty();
        }
    }

    








    public static Result compute(Settings s,
                                 double actualMassKg,
                                 double actualThrustN,
                                 double actualTorqueNm,
                                 double actualSpeedMps,
                                 double referenceVneMps) {
        if (s == null || !s.enabled()) {
            return null;
        }
        if (!Double.isFinite(actualMassKg) || actualMassKg <= 0.0) {
            return null;
        }
        double refMass;
        double factor;
        if (s.massOverrideKg() > 0.0 && Double.isFinite(s.massOverrideKg())) {
            refMass = s.massOverrideKg();
            factor = refMass / actualMassKg;
        } else if (s.massOverrideKg() == UNSET_OVERRIDE_KG
                && Double.isFinite(s.massScale()) && s.massScale() > 0.0) {
            refMass = actualMassKg * s.massScale();
            factor = s.massScale();
        } else {
            return null;
        }
        if (!Double.isFinite(refMass) || refMass <= 0.0) {
            return null;
        }
        String reason = "";
        double actualTW = (Double.isFinite(actualThrustN))
                ? actualThrustN / (actualMassKg * GRAVITY) : Double.NaN;
        double refTW = (Double.isFinite(actualThrustN))
                ? actualThrustN / (refMass * GRAVITY) : Double.NaN;
        double ratio = Double.NaN;
        if (Double.isFinite(actualSpeedMps) && Double.isFinite(referenceVneMps)
                && referenceVneMps > 0.0) {
            ratio = actualSpeedMps / referenceVneMps;
        } else if (!Double.isFinite(referenceVneMps) || referenceVneMps <= 0.0) {
            reason = "referenceVneUnavailable";
        }
        String profile = (s.profile() == null || s.profile().isBlank())
                ? DEFAULT_PROFILE : s.profile();
        return new Result(true, profile, actualMassKg, refMass, factor,
                actualThrustN, actualTorqueNm, actualTW, refTW,
                actualSpeedMps, referenceVneMps, ratio, reason);
    }

    
    public static double referenceMassKg(Settings s, double actualMassKg) {
        if (s == null || !Double.isFinite(actualMassKg) || actualMassKg <= 0.0) {
            return Double.NaN;
        }
        double ref = s.massOverrideKg() > 0.0 && Double.isFinite(s.massOverrideKg())
                ? s.massOverrideKg()
                : (s.massOverrideKg() == UNSET_OVERRIDE_KG
                        && Double.isFinite(s.massScale()) && s.massScale() > 0.0
                        ? actualMassKg * s.massScale() : Double.NaN);
        return (Double.isFinite(ref) && ref > 0.0) ? ref : Double.NaN;
    }
}
