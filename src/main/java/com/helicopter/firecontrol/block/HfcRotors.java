package com.helicopter.firecontrol.block;

import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;











public final class HfcRotors {

    private HfcRotors() {
    }

    




    public static boolean isOurRotor(@Nullable BlockEntity be) {
        return be instanceof HfcPropellerBearingBlockEntity
                || be instanceof HfcGyroBearingBlockEntity;
    }

    




    public static boolean bind(@Nullable BlockEntity be, @Nullable UUID controllerId) {
        if (controllerId == null) {
            return false;
        }
        if (be instanceof HfcPropellerBearingBlockEntity rotor) {
            rotor.setBoundController(controllerId);
            return true;
        }
        if (be instanceof HfcGyroBearingBlockEntity rotor) {
            rotor.setBoundController(controllerId);
            return true;
        }
        return false;
    }

    




    public static boolean unbind(@Nullable BlockEntity be) {
        if (be instanceof HfcPropellerBearingBlockEntity rotor) {
            rotor.setBoundController(null);
            
            RotorSpeedControl.restore(rotor);
            return true;
        }
        if (be instanceof HfcGyroBearingBlockEntity rotor) {
            rotor.setBoundController(null);
            RotorSpeedControl.restore(rotor);
            return true;
        }
        return false;
    }

    
    @Nullable
    public static UUID boundControllerOf(@Nullable BlockEntity be) {
        if (be instanceof HfcPropellerBearingBlockEntity rotor) {
            return rotor.boundController();
        }
        if (be instanceof HfcGyroBearingBlockEntity rotor) {
            return rotor.boundController();
        }
        return null;
    }

    










    
    public static void ensureBound(@Nullable BlockEntity be, @Nullable UUID controllerId) {
        try {
            if (controllerId == null || be == null) {
                return;
            }
            if (be instanceof HfcPropellerBearingBlockEntity || be instanceof HfcGyroBearingBlockEntity) {
                if (!controllerId.equals(boundControllerOf(be))) {
                    bind(be, controllerId);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean push(@Nullable BlockEntity be, @Nullable UUID controllerId, double percent) {
        if (controllerId == null) {
            return false;
        }
        ensureBound(be, controllerId);
        if (be instanceof HfcPropellerBearingBlockEntity rotor) {
            rotor.pushPercent(controllerId, percent);
            
            
            
            RotorSpeedControl.apply(rotor, percent, controllerId);
            return true;
        }
        if (be instanceof HfcGyroBearingBlockEntity rotor) {
            rotor.pushPercent(controllerId, percent);
            RotorSpeedControl.apply(rotor, percent, controllerId);
            return true;
        }
        return false;
    }
}
