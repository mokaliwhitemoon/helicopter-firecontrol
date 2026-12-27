package com.helicopter.firecontrol.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;



































































@Mixin(targets = "dev.eriksonn.aeronautics.content.blocks.propeller.bearing."
        + "gyroscopic_propeller_bearing.GyroscopicPropellerBearingBlockEntity")
public abstract class GyroDiscTiltMixin {

    









    @Shadow
    @org.spongepowered.asm.mixin.Final
    protected org.joml.Vector3d tiltVector;

    



    @Shadow
    public abstract void applyTilt();

    






    @Inject(
            method = "updateTilt(Lorg/joml/Vector3d;Ldev/ryanhcode/sable/sublevel/SubLevel;D)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private void hfc$applyDirectedTilt(
            org.joml.Vector3d desired,
            dev.ryanhcode.sable.sublevel.SubLevel subLevel,
            double delta,
            CallbackInfo ci) {
        try {
            net.minecraft.world.level.block.entity.BlockEntity self =
                    (net.minecraft.world.level.block.entity.BlockEntity) (Object) this;
            net.minecraft.world.level.Level level = self.getLevel();
            if (level == null) {
                return;   
            }
            double[] dir = com.helicopter.firecontrol.control.GyroTiltDirector
                    .get(level, self.getBlockPos());
            if (dir == null) {
                return;   
            }
            double len = Math.sqrt(dir[0] * dir[0] + dir[1] * dir[1] + dir[2] * dir[2]);
            if (!Double.isFinite(len) || len < 1.0e-6) {
                return;   
            }
            tiltVector.set(dir[0] / len, dir[1] / len, dir[2] / len);
            this.applyTilt();
            ci.cancel();
        } catch (Throwable t) {
            
            if (!HFC_LOGGED) {
                HFC_LOGGED = true;
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.error(
                        "[桨盘] 接管 updateTilt 失败，本 tick 退回原版自动回正", t);
            }
        }
    }

    
    private static volatile boolean HFC_LOGGED = false;
}
