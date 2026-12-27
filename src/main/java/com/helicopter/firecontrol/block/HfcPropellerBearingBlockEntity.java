package com.helicopter.firecontrol.block;

import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.propeller_bearing.PropellerBearingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

































public class HfcPropellerBearingBlockEntity extends PropellerBearingBlockEntity {

    
    private static final String NBT_CONTROLLER = "HfcBoundController";
    
    private static final String NBT_PERCENT = "HfcBoundPercent";

    
    @Nullable
    private java.util.UUID boundController;

    
    private double boundPercent = RotorState.SAFE_DEFAULT_ON_BOUND;

    
    private boolean loadedFromDisk;
    





    private double hfcThrustScale = RotorState.UNBOUND;
    






    private boolean hfcVirtualTailActive = false;
    private double hfcVirtualTailCoeff = 0.0;
    
    public static final double TAIL_VIRTUAL_NOMINAL_THRUST = 372.0;
    






    public static final double TAIL_VIRTUAL_FORCE_SIGN = -1.0;
    private static long hfcLastVirtualForceLogMs = 0L;

    public HfcPropellerBearingBlockEntity(BlockPos pos, BlockState state) {
        super(
                com.helicopter.firecontrol.registry.BlockEntityRegistry.HFC_PROPELLER_BEARING.get(),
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
            this.hfcVirtualTailActive = false;
            this.hfcVirtualTailCoeff = 0.0;
        } else if (controllerChanged) {
            
            
            this.hfcThrustScale = RotorState.SAFE_DEFAULT_ON_BOUND;
            this.hfcVirtualTailActive = false;
            this.hfcVirtualTailCoeff = 0.0;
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

    
    
    public void pushVirtualTail(@Nullable java.util.UUID controllerId, double coeff, boolean active) {
        if (controllerId == null || !controllerId.equals(boundController)) {
            return;
        }
        double next = Double.isFinite(coeff) ? Math.max(-1.0, Math.min(1.0, coeff)) : 0.0;
        if (this.hfcVirtualTailActive == active && Math.abs(next - hfcVirtualTailCoeff) < 1.0e-5) {
            return;
        }
        this.hfcVirtualTailActive = active;
        this.hfcVirtualTailCoeff = next;
        setChanged();
    }

    public boolean virtualTailActive() {
        return boundController != null && hfcVirtualTailActive;
    }

    public double effectiveVirtualTailCoeff() {
        if (boundController == null || !hfcVirtualTailActive) {
            return 0.0;
        }
        double c = hfcVirtualTailCoeff;
        return Double.isFinite(c) ? Math.max(-1.0, Math.min(1.0, c)) : 0.0;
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
        
        if (hfcVirtualTailActive) {
            double c = hfcVirtualTailCoeff;
            double fin = Double.isFinite(c)
                    ? TAIL_VIRTUAL_FORCE_SIGN * TAIL_VIRTUAL_NOMINAL_THRUST * Math.max(-1.0, Math.min(1.0, c))
                    : 0.0;
            try {
                long now = System.currentTimeMillis();
                if (now - hfcLastVirtualForceLogMs >= 1000L && getLevel() != null && !getLevel().isClientSide) {
                    hfcLastVirtualForceLogMs = now;
                    com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                            "[R18-H2] tailForce 桨={}@{} coeff={} forceSign={} nominal={} final={}",
                            getClass().getSimpleName(), getBlockPos().toShortString(),
                            String.format(java.util.Locale.ROOT, "%.3f", Double.isFinite(c) ? c : 0.0),
                            String.format(java.util.Locale.ROOT, "%.0f", TAIL_VIRTUAL_FORCE_SIGN),
                            String.format(java.util.Locale.ROOT, "%.1f", TAIL_VIRTUAL_NOMINAL_THRUST),
                            String.format(java.util.Locale.ROOT, "%.2f", fin));
                }
            } catch (Throwable ignored) {
            }
            return fin;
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

    





    @Override
    public double getScaledThrust() {
        double thrust = getThrust();
        double pressure = getCurrentAirPressure();
        if (!Double.isFinite(pressure)) {
            pressure = 1.0;
        }
        if (boundController != null && hfcVirtualTailActive) {
            double airflowScaling = getAirflowScaling();
            if (!Double.isFinite(airflowScaling)) {
                airflowScaling = 1.0;
            }
            double raw = -thrust * airflowScaling * pressure;
            double bypass = -thrust * pressure;
            try {
                long now = System.currentTimeMillis();
                if (now - hfcLastVirtualForceLogMs >= 1000L && getLevel() != null && !getLevel().isClientSide) {
                    hfcLastVirtualForceLogMs = now;
                    com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                            "[R18-H3] tailScaled coeff={} force={} airflowScaling={} pressure={} raw={} bypass={}",
                            String.format(java.util.Locale.ROOT, "%.3f", hfcVirtualTailCoeff),
                            String.format(java.util.Locale.ROOT, "%.2f", thrust),
                            String.format(java.util.Locale.ROOT, "%.3f", airflowScaling),
                            String.format(java.util.Locale.ROOT, "%.3f", pressure),
                            String.format(java.util.Locale.ROOT, "%.2f", raw),
                            String.format(java.util.Locale.ROOT, "%.2f", bypass));
                }
            } catch (Throwable ignored) {
            }
            return bypass;
        }
        return -thrust * getAirflowScaling() * pressure;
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
            this.hfcVirtualTailActive = false;   
            this.hfcVirtualTailCoeff = 0.0;
            this.loadedFromDisk = true;
        } else {
            this.boundController = null;
            this.boundPercent = RotorState.UNBOUND;
            this.hfcThrustScale = RotorState.UNBOUND;
            this.hfcVirtualTailActive = false;
            this.hfcVirtualTailCoeff = 0.0;
        }
    }
}
