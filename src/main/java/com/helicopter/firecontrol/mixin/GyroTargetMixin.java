package com.helicopter.firecontrol.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;














































@Mixin(targets = "com.mred231.aeroworks.content.gyroscope.GyroscopeController")
public abstract class GyroTargetMixin {

    






    private static final java.lang.reflect.Field SUBLEVEL_FIELD = hfc$findSubLevelField();

    
    private static final java.util.concurrent.atomic.AtomicBoolean HFC_SUBLEVEL_FIELD_MISSING_LOGGED =
            new java.util.concurrent.atomic.AtomicBoolean(false);

    private static java.lang.reflect.Field hfc$findSubLevelField() {
        try {
            java.lang.reflect.Field f = Class
                    .forName("com.mred231.aeroworks.content.gyroscope.GyroscopeController")
                    .getDeclaredField("subLevel");
            f.setAccessible(true);
            return f;
        } catch (Throwable t) {
            return null;
        }
    }

    









    @Redirect(
            method = "tick(DLdev/ryanhcode/sable/api/physics/handle/RigidBodyHandle;D)V",
            at = @At(
                    value = "FIELD",
                    opcode = org.objectweb.asm.Opcodes.GETSTATIC,
                    target = "Lcom/mred231/aeroworks/content/gyroscope/GyroscopeController;"
                            + "WORLD_UP:Lorg/joml/Vector3dc;",
                    ordinal = 2
            ),
            require = 1
    )
    private org.joml.Vector3dc hfc$redirectTargetUp() {
        try {
            if (SUBLEVEL_FIELD == null) {
                
                
                if (HFC_SUBLEVEL_FIELD_MISSING_LOGGED.compareAndSet(false, true)) {
                    com.helicopter.firecontrol.HelicopterFireControl.LOGGER.error(
                            "[HFC] GyroTargetMixin 找不到 GyroscopeController.subLevel 字段 → 目标重定向失效，"
                                    + "陀螺仪回退世界向上（火控姿态目标不生效）");
                }
                return new org.joml.Vector3d(0.0, 1.0, 0.0);
            }
            Object owner = SUBLEVEL_FIELD.get(this);
            double[] up = com.helicopter.firecontrol.control.AttitudeTarget
                    .currentUpVector(owner);
            if (up == null) {
                
                return new org.joml.Vector3d(0.0, 1.0, 0.0);
            }
            
            
            return new org.joml.Vector3d(up[0], up[1], up[2]);
        } catch (Throwable t) {
            
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.error(
                    "[HFC] 陀螺仪目标方向计算异常，本 tick 退回世界向上", t);
            return new org.joml.Vector3d(0.0, 1.0, 0.0);
        }
    }

    
    
    
    
    
    
    
    
    
}



