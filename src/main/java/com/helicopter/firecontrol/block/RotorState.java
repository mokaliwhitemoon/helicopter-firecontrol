package com.helicopter.firecontrol.block;

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;



























public final class RotorState {

    
    public static final double UNBOUND = 1.0;

    





    public static final double SAFE_DEFAULT_ON_BOUND = 0.0;

    private RotorState() {
    }

    















    public static double clamp(double raw) {
        if (!Double.isFinite(raw)) {
            return UNBOUND;
        }
        double max = com.helicopter.firecontrol.control.PowerLimitAccess.maxPercent();
        return Math.max(0.0, Math.min(max, raw));
    }

    














    public static double clampSigned(double raw) {
        if (!Double.isFinite(raw)) {
            return 0.0;
        }
        return Math.max(-1.0, Math.min(1.0, raw));
    }

    
    public static boolean isValidBinding(@Nullable UUID id) {
        return id != null;
    }
}
