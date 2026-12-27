package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.control.CameraMode;



















public final class CameraModeState {

    






    private static volatile CameraMode mode = CameraMode.FOLLOW_NOSE;

    private CameraModeState() {
    }

    public static CameraMode mode() {
        return mode;
    }

    public static void setMode(CameraMode m) {
        if (m != null) {
            mode = m;
        }
    }

    
    public static CameraMode cycle() {
        mode = mode.next();
        return mode;
    }

    
    public static void reset() {
        mode = CameraMode.FOLLOW_NOSE;
    }
}
