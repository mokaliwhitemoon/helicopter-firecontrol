package com.helicopter.firecontrol.mixin;

import com.helicopter.firecontrol.control.BalanceCenter;
import dev.ryanhcode.sable.api.physics.mass.MergedMassTracker;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.util.SableMathUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.joml.Matrix3d;
import org.joml.Vector3d;






























@Mixin(value = MergedMassTracker.class, remap = false)
public abstract class MassCenterMixin {

    
    @Shadow
    @org.spongepowered.asm.mixin.Final
    private ServerSubLevel subLevel;

    
    @Shadow
    private Vector3d centerOfMass;

    
    @Shadow
    @org.spongepowered.asm.mixin.Final
    private Matrix3d inertiaTensor;

    
    @Shadow
    @org.spongepowered.asm.mixin.Final
    private Matrix3d inverseInertiaTensor;

    
    @Shadow
    private double mass;

    @Inject(method = "uploadData", at = @At("HEAD"), require = 1)
    private void hfc$forceBalanceCenter(CallbackInfo ci) {
        try {
            if (subLevel == null || centerOfMass == null || inertiaTensor == null
                    || inverseInertiaTensor == null) {
                return;
            }
            if (!(mass > 0.0) || !Double.isFinite(mass)) {
                return;
            }
            double[] c = BalanceCenter.get(subLevel);
            if (c == null || c.length < 3) {
                return;   
            }
            if (!Double.isFinite(c[0]) || !Double.isFinite(c[1]) || !Double.isFinite(c[2])) {
                com.helicopter.firecontrol.ControlFailureLog.warn(
                        "MassCenterMixin 平衡中心非法（非有限）→ 本次跳过质心覆写（保持原状态）",
                        new IllegalArgumentException("bc=" + c[0] + "," + c[1] + "," + c[2]));
                return;
            }
            double dx = c[0] - centerOfMass.x;
            double dy = c[1] - centerOfMass.y;
            double dz = c[2] - centerOfMass.z;
            double d2 = dx * dx + dy * dy + dz * dz;
            if (!Double.isFinite(d2) || d2 < 1.0e-18) {
                return;   
            }

            
            final Matrix3d candI = new Matrix3d(inertiaTensor);
            SableMathUtils.fmaInertiaTensor(new Vector3d(dx, dy, dz), mass, candI);
            final Matrix3d candInv = new Matrix3d();
            candI.invert(candInv);
            if (!hfc$finiteAll(candI) || !hfc$finiteAll(candInv)) {
                com.helicopter.firecontrol.ControlFailureLog.warn(
                        "MassCenterMixin 候选惯量/逆惯量含非有限值 → 本次跳过（保持原质心/原惯量不变）",
                        new IllegalArgumentException("I.m00=" + candI.m00() + " inv.m00=" + candInv.m00()));
                return;
            }

            double oldX = centerOfMass.x, oldY = centerOfMass.y, oldZ = centerOfMass.z;
            
            inertiaTensor.set(candI);
            inverseInertiaTensor.set(candInv);
            centerOfMass.set(c[0], c[1], c[2]);

            
            long now = System.currentTimeMillis();
            if (now - HFC_LAST_LOG >= 1000L) {
                HFC_LAST_LOG = now;
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                        "[平衡中心] 刚体质心 ({},{},{}) → 螺旋桨中心 ({},{},{}) 位移={}m 质量={} 惯量={}",
                        String.format(java.util.Locale.ROOT, "%.1f", oldX),
                        String.format(java.util.Locale.ROOT, "%.1f", oldY),
                        String.format(java.util.Locale.ROOT, "%.1f", oldZ),
                        String.format(java.util.Locale.ROOT, "%.1f", c[0]),
                        String.format(java.util.Locale.ROOT, "%.1f", c[1]),
                        String.format(java.util.Locale.ROOT, "%.1f", c[2]),
                        String.format(java.util.Locale.ROOT, "%.2f", Math.sqrt(d2)),
                        String.format(java.util.Locale.ROOT, "%.1f", mass),
                        String.format(java.util.Locale.ROOT, "%.1f", inertiaTensor.m00()));
            }
        } catch (Throwable t) {
            
            com.helicopter.firecontrol.ControlFailureLog.warn(
                    "MassCenterMixin 质心覆写异常（本次跳过，保持原状态）", t);
        }
    }

    
    private static boolean hfc$finiteAll(Matrix3d m) {
        return Double.isFinite(m.m00()) && Double.isFinite(m.m01()) && Double.isFinite(m.m02())
                && Double.isFinite(m.m10()) && Double.isFinite(m.m11()) && Double.isFinite(m.m12())
                && Double.isFinite(m.m20()) && Double.isFinite(m.m21()) && Double.isFinite(m.m22());
    }

    
    private static long HFC_LAST_LOG = 0L;
}
