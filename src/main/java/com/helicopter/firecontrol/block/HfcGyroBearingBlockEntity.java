package com.helicopter.firecontrol.block;

import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.gyroscopic_propeller_bearing.GyroscopicPropellerBearingBlockEntity;
import dev.ryanhcode.sable.api.physics.force.ForceGroups;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.UUID;



















public class HfcGyroBearingBlockEntity extends GyroscopicPropellerBearingBlockEntity {

    private static final String NBT_CONTROLLER = "HfcBoundController";
    private static final String NBT_PERCENT = "HfcBoundPercent";

    
    @Nullable
    private java.util.UUID boundController;

    
    private double boundPercent = RotorState.SAFE_DEFAULT_ON_BOUND;

    
    private boolean loadedFromDisk;
    





    private double hfcThrustScale = RotorState.UNBOUND;

    public HfcGyroBearingBlockEntity(BlockPos pos, BlockState state) {
        super(
                com.helicopter.firecontrol.registry.BlockEntityRegistry.HFC_GYRO_BEARING.get(),
                pos, state);
    }

    
    @Nullable
    public java.util.UUID boundController() {
        return boundController;
    }

    



    public double effectivePercent() {
        if (boundController == null) {
            return RotorState.UNBOUND;
        }
        return RotorState.clamp(boundPercent);
    }

    
    public void setBoundController(@Nullable java.util.UUID controllerId) {
        
        
        boolean controllerChanged = !java.util.Objects.equals(this.boundController, controllerId);
        this.boundController = controllerId;
        if (controllerId == null) {
            this.boundPercent = RotorState.UNBOUND;
            this.hfcThrustScale = RotorState.UNBOUND;
        } else if (controllerChanged) {
            
            this.hfcThrustScale = RotorState.SAFE_DEFAULT_ON_BOUND;
            if (!loadedFromDisk) {
                this.boundPercent = RotorState.SAFE_DEFAULT_ON_BOUND;
            }
        }
        setChanged();
    }

    





    public void pushPercent(@Nullable java.util.UUID controllerId, double percent) {
        if (controllerId == null || !controllerId.equals(boundController)) {
            return;
        }
        double next = RotorState.clamp(percent);
        if (Math.abs(next - boundPercent) < 1.0e-4) {
            return;
        }
        this.boundPercent = next;
        setChanged();
    }

    



    @Override
    public void addBehaviours(java.util.List<com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        try {
            var opt = getThrustDirectionOption();
            if (opt != null) {
                opt.setValue(0);
                behaviours.remove(opt);
            }
        } catch (Throwable ignored) {
            
        }
    }

    
    public void pushThrustScale(@Nullable java.util.UUID controllerId, double scale) {
        
        
        if (controllerId == null) {
            return;
        }
        if (boundController != null && !controllerId.equals(boundController)) {
            return;
        }
        double next = Double.isFinite(scale) ? Math.max(-1.0, Math.min(1.0, scale)) : 0.0;
        if (Math.abs(next - hfcThrustScale) < 1.0e-5) {
            return;
        }
        this.hfcThrustScale = next;
        setChanged();
    }

    
    public double effectiveThrustScale() {
        if (boundController == null) {
            return RotorState.UNBOUND;
        }
        double s = hfcThrustScale;
        return Double.isFinite(s) ? Math.max(-1.0, Math.min(1.0, s)) : 0.0;
    }

    




    private static long hfcLastThrustLogMs = 0L;

    @Override
    public double getThrust() {
        double base = super.getThrust();
        
        
        if (boundController == null) {
            return 0.0;
        }
        
        
        double s = hfcThrustScale;
        if (!Double.isFinite(s)) {
            s = 0.0;
        }
        double fin = base * Math.max(-1.0, Math.min(1.0, s));
        try {
            long now = System.currentTimeMillis();
            if (now - hfcLastThrustLogMs >= 1000L && getLevel() != null && !getLevel().isClientSide) {
                hfcLastThrustLogMs = now;
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                        "[R18-F] getThrust 桨={}@{} bound={} scale={} base={} final={}",
                        getClass().getSimpleName(), getBlockPos().toShortString(),
                        boundController == null ? "null" : boundController.toString().substring(0, 8),
                        String.format(java.util.Locale.ROOT, "%.3f", s),
                        String.format(java.util.Locale.ROOT, "%.2f", base),
                        String.format(java.util.Locale.ROOT, "%.2f", fin));
            }
        } catch (Throwable ignored) {
        }
        return fin;
    }

    



    @Override
    public void tick() {
        if (boundController == null) {
            setRotationSpeed(0.0F);
        }
        super.tick();
        if (boundController == null) {
            setRotationSpeed(0.0F);
        }
    }

    








    private static long lastYawCouplingLogMs = 0L;

    @Override
    public void sable$physicsTick(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep) {
        super.sable$physicsTick(subLevel, handle, timeStep);
        cancelLiftYawCoupling(subLevel, timeStep);
    }

    private void cancelLiftYawCoupling(ServerSubLevel subLevel, double timeStep) {
        if (subLevel == null || boundController == null || !isActive()) {
            return;
        }
        try {
            double thrust = getScaledThrust();
            if (!Double.isFinite(thrust) || Math.abs(thrust) < 1.0e-9 || !Double.isFinite(timeStep)) {
                return;
            }
            var mass = subLevel.getMassTracker();
            if (mass == null) {
                return;
            }
            Vector3dc massCenter = mass.getCenterOfMass();
            if (massCenter == null || !Double.isFinite(massCenter.x()) || !Double.isFinite(massCenter.y())
                    || !Double.isFinite(massCenter.z())) {
                return;
            }
            Vector3d force = new Vector3d(this.thrustDirection).mul(thrust * timeStep);
            Vector3d point = new Vector3d(getBlockPos().getX() + 0.5, getBlockPos().getY() + 0.5,
                    getBlockPos().getZ() + 0.5);
            Vector3d arm = point.sub(massCenter, new Vector3d());
            double yawTorque = arm.z * force.x - arm.x * force.z;
            if (!Double.isFinite(yawTorque) || Math.abs(yawTorque) < 1.0e-9) {
                return;
            }
            subLevel.getOrCreateQueuedForceGroup(ForceGroups.PROPULSION.get())
                    .getForceTotal().applyTorqueImpulse(new Vector3d(0.0, -yawTorque, 0.0));
            long now = System.currentTimeMillis();
            if (now - lastYawCouplingLogMs >= 1000L) {
                lastYawCouplingLogMs = now;
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                        "[左右解耦] 桨@{} 质心=({},{},{}) 力臂=({},{},{}) 推力=({},{},{}) 偏航力矩={} 已抵消=是",
                        getBlockPos().toShortString(),
                        String.format(java.util.Locale.ROOT, "%.2f", massCenter.x()),
                        String.format(java.util.Locale.ROOT, "%.2f", massCenter.y()),
                        String.format(java.util.Locale.ROOT, "%.2f", massCenter.z()),
                        String.format(java.util.Locale.ROOT, "%.2f", arm.x),
                        String.format(java.util.Locale.ROOT, "%.2f", arm.y),
                        String.format(java.util.Locale.ROOT, "%.2f", arm.z),
                        String.format(java.util.Locale.ROOT, "%.1f", force.x),
                        String.format(java.util.Locale.ROOT, "%.1f", force.y),
                        String.format(java.util.Locale.ROOT, "%.1f", force.z),
                        String.format(java.util.Locale.ROOT, "%.2f", yawTorque));
            }
        } catch (Throwable ignored) {
            
        }
    }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (boundController != null) {
            tag.putUUID(NBT_CONTROLLER, boundController);
            tag.putDouble(NBT_PERCENT, boundPercent);
            tag.putBoolean("HfcHasBinding", true);
        } else {
            tag.putBoolean("HfcHasBinding", false);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        boolean has = tag.getBoolean("HfcHasBinding");
        if (has && tag.hasUUID(NBT_CONTROLLER)) {
            this.boundController = tag.getUUID(NBT_CONTROLLER);
            
            this.boundPercent = RotorState.SAFE_DEFAULT_ON_BOUND;
            this.hfcThrustScale = RotorState.SAFE_DEFAULT_ON_BOUND;   
            this.loadedFromDisk = true;
        } else {
            this.boundController = null;
            this.boundPercent = RotorState.UNBOUND;
            this.hfcThrustScale = RotorState.UNBOUND;
        }
    }
}
