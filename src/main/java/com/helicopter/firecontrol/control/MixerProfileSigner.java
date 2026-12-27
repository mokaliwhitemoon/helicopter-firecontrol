package com.helicopter.firecontrol.control;

import java.util.List;




















public final class MixerProfileSigner {

    private MixerProfileSigner() {
    }

    
    public static final long NO_SIGNATURE = Long.MIN_VALUE;

    






    public static long signature(List<ManeuverMixer.Geometry> geometries, List<String> axes) {
        long sig = 19L;
        if (geometries != null) {
            for (ManeuverMixer.Geometry g : geometries) {
                if (g == null) {
                    sig = sig * 31 + 7L;
                    continue;
                }
                double[] n = g.normal();
                if (n != null) {
                    for (double v : n) {
                        sig = sig * 31 + Double.hashCode(v);
                    }
                }
                double[] off = g.offset();
                if (off != null) {
                    for (double v : off) {
                        sig = sig * 31 + Double.hashCode(v);
                    }
                }
                sig = sig * 31 + Double.hashCode(g.maxThrust());
                sig = sig * 31 + Double.hashCode(g.halfAngleDeg());
            }
        }
        if (axes != null) {
            for (String a : axes) {
                sig = sig * 31 + (a == null ? 0 : a.hashCode());
            }
        }
        return sig;
    }

    










    public static boolean needsRefresh(long lastSignature, int lastSize,
                                       List<ManeuverMixer.Geometry> geometries,
                                       List<String> axes) {
        if (lastSignature == NO_SIGNATURE) {
            return true;   
        }
        int size = geometries == null ? 0 : geometries.size();
        if (size != lastSize) {
            return true;   
        }
        return signature(geometries, axes) != lastSignature;
    }
}
