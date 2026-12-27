package com.helicopter.firecontrol.control;
























public final class AttitudeAuthority {

    










    public static final double FULL_AUTHORITY = 0.15;

    






    public static final double DEAD_AUTHORITY = 0.02;

    






    public static final double SERVER_FALLBACK_ANGLE_DEG = 150.0;

    private AttitudeAuthority() {
    }

    






    public static double speedRatio(double currentRpm, double baselineRpm) {
        if (!Double.isFinite(currentRpm) || !Double.isFinite(baselineRpm)) {
            return Double.NaN;
        }
        double base = Math.abs(baselineRpm);
        if (base < 1.0e-4) {
            return Double.NaN;
        }
        double ratio = Math.abs(currentRpm) / base;
        if (!Double.isFinite(ratio)) {
            return Double.NaN;
        }
        return Math.max(0.0, Math.min(1.0, ratio));
    }

    

















    public static double scale(double liftAuthority) {
        if (!Double.isFinite(liftAuthority)) {
            return 1.0;
        }
        if (liftAuthority >= FULL_AUTHORITY) {
            return 1.0;
        }
        if (liftAuthority < DEAD_AUTHORITY) {
            return 0.0;
        }
        return liftAuthority / FULL_AUTHORITY;
    }

    










    public static boolean suppressAttitude(double liftAuthority) {
        return scale(liftAuthority) <= 0.0;
    }

    
    public record HeadAimChoice(
            
            double[] target,
            
            String adopted,
            
            double angleClientDeg,
            
            double anglePlotDeg) {
    }

    

















    public static HeadAimChoice chooseHeadAimTarget(double[] clientLook, double[] plotLook,
                                                    double[] nose, double[] serverLook) {
        if (nose == null || nose.length < 3) {
            
            double[] fallback = firstUsable(clientLook, plotLook, serverLook);
            return new HeadAimChoice(fallback == null ? null : fallback.clone(),
                    adoptedOf(fallback, clientLook, plotLook),
                    Double.NaN, Double.NaN);
        }
        double angleClient = angle(clientLook, nose);
        double anglePlot = angle(plotLook, nose);

        
        if (Double.isFinite(angleClient) && Double.isFinite(anglePlot)
                && angleClient > SERVER_FALLBACK_ANGLE_DEG
                && anglePlot > SERVER_FALLBACK_ANGLE_DEG
                && serverLook != null) {
            return new HeadAimChoice(serverLook.clone(), "server", angleClient, anglePlot);
        }

        
        boolean clientUsable = Double.isFinite(angleClient);
        boolean plotUsable = Double.isFinite(anglePlot);
        if (clientUsable && plotUsable) {
            if (anglePlot < angleClient) {
                return new HeadAimChoice(plotLook.clone(), "plot", angleClient, anglePlot);
            }
            return new HeadAimChoice(clientLook.clone(), "client", angleClient, anglePlot);
        }
        if (clientUsable) {
            return new HeadAimChoice(clientLook.clone(), "client", angleClient, anglePlot);
        }
        if (plotUsable) {
            return new HeadAimChoice(plotLook.clone(), "plot", angleClient, anglePlot);
        }
        
        double[] fallback = firstUsable(clientLook, plotLook, serverLook);
        return new HeadAimChoice(fallback == null ? null : fallback.clone(),
                adoptedOf(fallback, clientLook, plotLook),
                angleClient, anglePlot);
    }

    
    private static String adoptedOf(double[] chosen, double[] clientLook, double[] plotLook) {
        if (chosen == null) {
            return "none";
        }
        if (chosen == clientLook) {
            return "client";
        }
        if (chosen == plotLook) {
            return "plot";
        }
        return "server";
    }

    private static double angle(double[] a, double[] b) {
        if (a == null || a.length < 3 || b == null || b.length < 3) {
            return Double.NaN;
        }
        return HeadAim.angleBetweenDeg(a[0], a[1], a[2], b[0], b[1], b[2]);
    }

    private static double[] firstUsable(double[] clientLook, double[] plotLook,
                                        double[] serverLook) {
        if (clientLook != null && clientLook.length >= 3) {
            return clientLook;
        }
        if (plotLook != null && plotLook.length >= 3) {
            return plotLook;
        }
        if (serverLook != null && serverLook.length >= 3) {
            return serverLook;
        }
        return null;
    }
}
