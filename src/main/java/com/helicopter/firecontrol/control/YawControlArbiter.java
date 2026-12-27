package com.helicopter.firecontrol.control;







public final class YawControlArbiter {

    public enum Owner {
        NONE, MANUAL, HEAD_AIM, AUTO_YAW_HOLD
    }

    public record Inputs(boolean manualActive, double manualYaw,
                         boolean headAimActive, double headAimCmd,
                         boolean autoHoldActive, double autoHoldCmd) {
    }

    public record Decision(Owner owner, double yawCommand) {
    }

    private YawControlArbiter() {
    }

    





    public static Decision decide(Inputs in) {
        if (in == null) {
            return new Decision(Owner.NONE, 0.0);
        }
        if (in.manualActive() && finite(in.manualYaw())) {
            return new Decision(Owner.MANUAL, clamp(in.manualYaw()));
        }
        if (in.headAimActive() && finite(in.headAimCmd())) {
            return new Decision(Owner.HEAD_AIM, clamp(in.headAimCmd()));
        }
        if (in.autoHoldActive() && finite(in.autoHoldCmd())) {
            return new Decision(Owner.AUTO_YAW_HOLD, clamp(in.autoHoldCmd()));
        }
        return new Decision(Owner.NONE, 0.0);
    }

    private static boolean finite(double v) {
        return Double.isFinite(v);
    }

    private static double clamp(double v) {
        return Math.max(-1.0, Math.min(1.0, v));
    }
}
