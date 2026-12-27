package com.helicopter.firecontrol.control;




























public enum CameraMode {

    




    FREE_LOOK("自由视角"),

    




    FOLLOW_NOSE("跟随机头");

    private final String label;

    CameraMode(String label) {
        this.label = label;
    }

    
    public String label() {
        return label;
    }

    
    public CameraMode next() {
        return this == FREE_LOOK ? FOLLOW_NOSE : FREE_LOOK;
    }

    

    


































    public double cameraYawDeg(double noseYawDeg, double mouseYawDeg, double offsetDeg) {
        double raw = switch (this) {
            case FREE_LOOK -> mouseYawDeg;
            case FOLLOW_NOSE -> noseYawDeg + offsetDeg;
        };
        return wrapDeg(raw);
    }

    






    public boolean shouldRecalibrateOnFollow() {
        return this == FOLLOW_NOSE;
    }

    














    public static double updateOffset(double offsetDeg, double mouseDeg, double prevMouseDeg) {
        if (!Double.isFinite(offsetDeg) || !Double.isFinite(mouseDeg)
                || !Double.isFinite(prevMouseDeg)) {
            return 0.0;
        }
        return wrapDeg(offsetDeg + wrapDeg(mouseDeg - prevMouseDeg));
    }

    




    public static double calibrateOffset(double noseYawDeg, double mouseYawDeg) {
        if (!Double.isFinite(noseYawDeg) || !Double.isFinite(mouseYawDeg)) {
            return 0.0;
        }
        return wrapDeg(mouseYawDeg - noseYawDeg);
    }

    












    public double cameraRollDeg(double bodyRollDeg) {
        return 0.0;
    }

    









    public double cameraPitchDeg(double mousePitchDeg) {
        return Math.max(-90.0, Math.min(90.0, mousePitchDeg));
    }

    






    public static double wrapDeg(double deg) {
        double d = deg % 360.0;
        if (d <= -180.0) {
            d += 360.0;
        } else if (d > 180.0) {
            d -= 360.0;
        }
        return d;
    }

    




    public static CameraMode parse(String name) {
        if (name == null) {
            return FREE_LOOK;
        }
        for (CameraMode m : values()) {
            if (m.name().equalsIgnoreCase(name)) {
                return m;
            }
        }
        return FREE_LOOK;
    }
}
