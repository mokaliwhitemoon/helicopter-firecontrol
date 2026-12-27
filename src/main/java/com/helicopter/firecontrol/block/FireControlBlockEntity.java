package com.helicopter.firecontrol.block;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.binding.BindTarget;
import com.helicopter.firecontrol.config.HandlingTuning;
import com.helicopter.firecontrol.control.ControlMode;
import com.helicopter.firecontrol.control.FlightController;
import com.helicopter.firecontrol.control.FlightRuntime;
import com.helicopter.firecontrol.registry.BlockEntityRegistry;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.physics.force.ForceGroups;
import dev.ryanhcode.sable.api.physics.force.QueuedForceGroup;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;














public class FireControlBlockEntity extends BlockEntity {

    private static final String TAG_BINDINGS = "Bindings";
    




    private static final String TAG_WEAPON_BINDINGS = "WeaponBindings";
    
    private static final String TAG_CONTROLLER_ID = "ControllerId";
    





    private static final String TAG_DIRECTOR_BINDINGS = "DirectorBindings";
    private static final String TAG_MODE = "BindingMode";
    private static final String TAG_CONTROL_MODE = "ControlMode";
    private static final String TAG_LIMIT_OVERRIDE = "LimitOverride";

    







































    public static final boolean ENABLE_FORCE_VECTOR_THRUST = false;

    


























    public static final boolean ENABLE_GYRO_DISC_TILT = true;

    

















    public static final boolean ENABLE_GYRO_DISC_LEAD = false;

    










































    public static final boolean ENABLE_PSEUDO_SWASHPLATE = false;   

    




































    public static final boolean ENABLE_SWASHLATE_V2 = false;   

    
    private static final boolean SWASHLATE_V2_SANDBOX_LOG = true;

    
    
    
    public static final boolean ENABLE_SELF_STABILIZER = false;

    
    
    public static final boolean ENABLE_BALANCE_CENTER = false;

    
    
    
    
    
    
    
    
    
    
    
    public static final boolean ENABLE_MAGIC_FLIGHT = false;

    
    private static final double MAGIC_DT_SEC = 0.05;

    
    private static final double MAGIC_YAW_ALPHA = 1.5;

    
    private long lastMagicLogMs = 0L;
    private com.helicopter.firecontrol.control.WtHeliController.Controller wtAutoController;
    private boolean wtAutoEngaged = false;
    private double lastWtYawIn = 0.0;


    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final boolean ENABLE_VERTICAL_SMOOTHING = true;

    
    
    
    
    
    
    

    
    public static final boolean LANDING_ASSIST_ENABLE = true;

    
    
    
    
    
    
    
    

    
    public static final double LANDING_SINK_FILTER_TAU_SEC = 0.30;

    
    public static final double LANDING_ASSIST_TAU_SEC = 0.5;

    
    public static final double LANDING_TOUCHDOWN_HEIGHT = 2.0;

    
    public static final double LANDING_TOUCHDOWN_SINK = 0.5;

    
    public static final double LANDING_TOUCHDOWN_TILT_DEG = 30.0;

    
    public static final int LANDING_TOUCHDOWN_CONFIRM_TICKS = 15;

    






    private static final long HOVER_ESTIMATE_CACHE_MS = 2000L;

    






    public static final boolean LANDING_IGE_ENABLE = true;

    
    
    

    
    public static final double LANDING_ROTOR_HEIGHT_ABOVE_PILOT = 1.5;

    
    public static final double LANDING_IGE_FADE_DIAMETERS = 1.5;

    






    private static final double VERTICAL_TICK_SECONDS = 0.05;

    
    private static final double VERTICAL_CAP_COLLECTIVE_SLEW_PER_SEC = 0.9;

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    





    
    
    
    
    
    
    
    
    
    
    public static final boolean ENABLE_VERTICAL_SPEED_LOOP = false;

    






    public static final boolean ENABLE_ENVELOPE_LIMITER = true;

    
    
    
    
    
    
    
    
    

    
    public static final double VERTICAL_SPEED_LOOP_KI_LIMIT = 0.10;

    









    private static volatile HandlingTuning.Snapshot verticalParamsSnapshot;
    private static volatile com.helicopter.firecontrol.control.VerticalSpeedLoop.Params
            verticalParamsCache;

    private static com.helicopter.firecontrol.control.VerticalSpeedLoop.Params
            verticalSpeedLoopParams() {
        HandlingTuning.Snapshot tune = HandlingTuning.get();
        com.helicopter.firecontrol.control.VerticalSpeedLoop.Params cached = verticalParamsCache;
        if (cached != null && verticalParamsSnapshot == tune) {
            return cached;
        }
        com.helicopter.firecontrol.control.VerticalSpeedLoop.Params built =
                new com.helicopter.firecontrol.control.VerticalSpeedLoop.Params(
                        tune.deadband, tune.vzMaxUp, tune.vzMaxDown,
                        tune.accUp, tune.accDown, tune.kp, tune.ki,
                        VERTICAL_SPEED_LOOP_KI_LIMIT);
        verticalParamsSnapshot = tune;
        verticalParamsCache = built;
        return built;
    }

    
    private static final double[] DISC_FOLLOW_BODY = new double[]{0.0, 1.0, 0.0};

    
    private final List<BindTarget> bindings = new ArrayList<>();

    











    private final List<BindTarget> weaponBindings = new ArrayList<>();

    









    private final List<BindTarget> directorBindings = new ArrayList<>();

    
    private long lastDirectorLogMs = 0L;

    
    private long lastWeaponLogMs = 0L;

    











    private final java.util.Map<BlockPos, Long> lastWeaponFireMs = new java.util.HashMap<>();

    
    private boolean bindingMode = false;

    
    private final FlightController flightController = new FlightController();

    






    private final com.helicopter.firecontrol.control.FlightKeyConfig flightKeyConfig =
            new com.helicopter.firecontrol.control.FlightKeyConfig();

    
    public com.helicopter.firecontrol.control.FlightKeyConfig flightKeyConfig() {
        return flightKeyConfig;
    }

    






    private final com.helicopter.firecontrol.control.RemoteKeyConfig remoteKeys =
            new com.helicopter.firecontrol.control.RemoteKeyConfig();

    
    public com.helicopter.firecontrol.control.RemoteKeyConfig remoteKeys() {
        return remoteKeys;
    }

    
    @Nullable
    private com.helicopter.firecontrol.control.FlightRuntime runtime;

    




    private final com.helicopter.firecontrol.control.PilotSession pilotSession =
            new com.helicopter.firecontrol.control.PilotSession();

    
    private final com.helicopter.firecontrol.control.GyroArbiter gyroArbiter =
            new com.helicopter.firecontrol.control.GyroArbiter();

    public com.helicopter.firecontrol.control.PilotSession pilotSession() {
        return pilotSession;
    }

    public com.helicopter.firecontrol.control.GyroArbiter gyroArbiter() {
        return gyroArbiter;
    }

    
    private boolean lastPilotActive = false;

    public boolean isPilotActive() {
        return lastPilotActive;
    }

    












    private int emergencyThrottleDownTicks = 0;

    





    private boolean emergencyThrottleDownPending = false;

    
    private static final int EMERGENCY_CONFIRM_TICKS = 10;

    







    private long emergencyThrottleLastTick = Long.MIN_VALUE;

    
    @Nullable
    private ServerSubLevel lastSubLevel;

    
    private final com.helicopter.firecontrol.control.PhysicsWatchdog watchdog =
            new com.helicopter.firecontrol.control.PhysicsWatchdog();

    
    private static Boolean probeFlagCache;

    public FireControlBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.FIRE_CONTROL.get(), pos, state);
    }

    
    public com.helicopter.firecontrol.control.FlightRuntime runtime() {
        if (this.runtime == null) {
            this.runtime = new com.helicopter.firecontrol.control.FlightRuntime(this);
        }
        return this.runtime;
    }

    










    public void tickServer() {
        if (level == null || level.isClientSide) {
            return;
        }
        tickServer(resolvePilot());
    }

    








    @Nullable
    private Player resolvePilot() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) {
            return null;
        }
        java.util.UUID id = pilotSession.user();
        if (id == null) {
            
            
            if (emergencyThrottleDownPending && confirmEmergencyThrottleDown()) {
                emergencyThrottleDownPending = false;
                emergencyThrottleDown();
                broadcastPilotCleared();
            }
            return null;
        }
        Player p = sl.getPlayerByUUID(id);
        if (p == null) {
            
            
            
            
            
            
            
            
            
            
            
            if (!confirmEmergencyThrottleDown()) {
                return null;   
            }
            pilotSession.disconnect();
            emergencyThrottleDown();
            broadcastPilotCleared();
            return null;
        }
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        double distSq = 0.0;
        boolean sameSubLevel = false;
        try {
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            var playerSub = dev.ryanhcode.sable.Sable.HELPER
                    .getContaining(level, p.blockPosition());
            var blockSub = dev.ryanhcode.sable.Sable.HELPER
                    .getContaining(level, worldPosition);
            sameSubLevel = playerSub != null && blockSub != null
                    && playerSub.getUniqueId().equals(blockSub.getUniqueId());

            if (sameSubLevel) {
                distSq = 0.0;
            } else {
                var worldCenter = dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(
                        level, net.minecraft.world.phys.Vec3.atCenterOf(worldPosition));
                distSq = p.distanceToSqr(worldCenter.x, worldCenter.y, worldCenter.z);
            }
        } catch (Throwable t) {
            
            if (!sameSubLevel) {
                distSq = p.distanceToSqr(
                        worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                        worldPosition.getZ() + 0.5);
            }
        }
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        if (!p.isPassenger()) {
            if (!confirmEmergencyThrottleDown()) {
                return null;   
            }
            pilotSession.disconnect();
            emergencyThrottleDown();
            broadcastPilotCleared();
            return null;
        }

        boolean kept = pilotSession.heartbeatUuid(
                id, distSq, level.getGameTime(), true, p.isAlive() && !p.isSpectator());
        if (!kept) {
            
            
            
            
            
            
            
            
            
            
            
            
            if (!confirmEmergencyThrottleDown()) {
                emergencyThrottleDownPending = true;
                return null;
            }
            emergencyThrottleDownPending = false;
            emergencyThrottleDown();
            broadcastPilotCleared();
            return null;
        }
        
        emergencyThrottleDownTicks = 0;
        emergencyThrottleDownPending = false;
        return p;
    }

    













    private boolean confirmEmergencyThrottleDown() {
        long now = level == null ? 0L : level.getGameTime();
        if (now != emergencyThrottleLastTick) {
            emergencyThrottleLastTick = now;
            if (emergencyThrottleDownTicks < EMERGENCY_CONFIRM_TICKS) {
                emergencyThrottleDownTicks++;
            }
        }
        if (emergencyThrottleDownTicks < EMERGENCY_CONFIRM_TICKS) {
            return false;
        }
        emergencyThrottleDownTicks = 0;
        return true;
    }

    















    private void emergencyThrottleDown() {
        try {
            com.helicopter.firecontrol.control.RotorThrottle.set(controllerId, 0.0);
            
            
            
            
            this.verticalShapedCollective = Double.NaN;
            
            
            this.throttleShapedCollective = Double.NaN;
            HelicopterFireControl.LOGGER.info(
                    "[火控] 停止驾驶（未乘坐载具）→ 总距归零 @ {}", worldPosition);
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.warn("[火控] 停止驾驶时总距归零失败", t);
        }
    }

    



    private void broadcastPilotCleared() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) {
            return;
        }
        var payload = com.helicopter.firecontrol.network.PilotChangedPayload.empty(worldPosition);
        net.minecraft.world.phys.Vec3 tmp;
        try {
            tmp = dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(
                    level, net.minecraft.world.phys.Vec3.atCenterOf(worldPosition));
        } catch (Throwable t) {
            tmp = net.minecraft.world.phys.Vec3.atCenterOf(worldPosition);
        }
        final net.minecraft.world.phys.Vec3 center = tmp;
        for (net.minecraft.server.level.ServerPlayer p : sl.getPlayers(
                sp -> sp.distanceToSqr(center) < 32.0 * 32.0)) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, payload);
        }
    }

    





    @Nullable
    public Player findPilotOnSeat() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) {
            return null;
        }
        for (BindTarget t : bindings) {
            if (t.kind() != BindTarget.Kind.SEAT) {
                continue;
            }
            var box = new net.minecraft.world.phys.AABB(t.pos()).inflate(1.5);
            for (Player p : sl.getEntitiesOfClass(Player.class, box)) {
                var vehicle = p.getVehicle();
                if (vehicle == null) {
                    continue;
                }
                BlockPos vp = vehicle.blockPosition();
                if (vp.equals(t.pos()) || vp.below().equals(t.pos())) {
                    return p;
                }
            }
        }
        return null;
    }

    




    public void tickServer(@Nullable Player pilot) {
        if (level == null || level.isClientSide) return;

        
        
        
        
        
        
        
        
        
        
        
        
        
        try {
            
            
            
            pruneInvalidBindings();
            tickServerInternal(pilot);
            consecutiveTickFailures = 0;
        } catch (StackOverflowError e) {
            
            handleTickFailure(pilot, "StackOverflowError（物理子系统状态异常）", e);
        } catch (Throwable t) {
            handleTickFailure(pilot, t.getClass().getSimpleName(), t);
        }

        
        try {
            broadcastAcousticToNearby();
        } catch (Throwable ignored) {
            
        }
    }

    





    private void broadcastAcousticToNearby() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) {
            return;
        }
        long now = level.getGameTime();
        if (lastAcousticTick != Long.MIN_VALUE
                && now - lastAcousticTick < ACOUSTIC_INTERVAL_TICKS) {
            return;
        }
        lastAcousticTick = now;
        net.minecraft.world.phys.Vec3 center;
        try {
            center = dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(
                    level, net.minecraft.world.phys.Vec3.atCenterOf(worldPosition));
        } catch (Throwable t) {
            center = net.minecraft.world.phys.Vec3.atCenterOf(worldPosition);
        }
        final net.minecraft.world.phys.Vec3 c = center;
        var nearby = sl.getPlayers(sp -> sp.distanceToSqr(c) < ACOUSTIC_RANGE * ACOUSTIC_RANGE);
        if (nearby.isEmpty()) {
            return;
        }
        var payload = new com.helicopter.firecontrol.network.HelicopterAcousticPayload(
                worldPosition.immutable(), center.x, center.y, center.z,
                rpmPercent(), collectivePercent());
        for (net.minecraft.server.level.ServerPlayer p : nearby) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, payload);
        }
    }

    
    private int consecutiveTickFailures = 0;

    
    private static final int FAILURE_LIMIT = 20;

    
    private boolean safeMode = false;

    




    private FlightRuntime.ThrustSink lastThrustSink = null;

    
    private long cleanupLogCounter = 0L;

    


    private final com.helicopter.firecontrol.control.LeaveCycle leaveCycle =
            new com.helicopter.firecontrol.control.LeaveCycle();

    
    private com.helicopter.firecontrol.runtime.NeoForgeThrustSink currentFccSink = null;

    






    private CompositeThrustSink cachedCompositeSink = null;

    







    private CompositeThrustSink sinkOrCreate() {
        if (cachedCompositeSink != null) {
            return cachedCompositeSink;
        }
        if (level == null) {
            return null;
        }
        if (currentFccSink == null
                && com.helicopter.firecontrol.runtime.NeoForgeThrustSink.isFlightControlPresent()) {
            currentFccSink = new com.helicopter.firecontrol.runtime.NeoForgeThrustSink(level);
        }
        cachedCompositeSink = new CompositeThrustSink(level, currentFccSink);
        this.lastThrustSink = cachedCompositeSink;
        return cachedCompositeSink;
    }

    





    private final class CompositeThrustSink implements FlightRuntime.ThrustSink {

        private final net.minecraft.world.level.Level level;
        private final com.helicopter.firecontrol.runtime.NeoForgeThrustSink fccSink;

        CompositeThrustSink(net.minecraft.world.level.Level level,
                            com.helicopter.firecontrol.runtime.NeoForgeThrustSink fccSink) {
            this.level = level;
            this.fccSink = fccSink;
        }

        @Override
        public void apply(BlockPos blockPos, double[] force, ServerSubLevel sl) {
            
            
            
            
            
            
            if (isForceVectorTarget(blockPos)) {
                return;
            }
            if (fccSink != null && fccSink.canDrive(blockPos)) {
                fccSink.apply(blockPos, force, sl);
                return;
            }
            
            
            
            
            
            
            
            var be = level == null ? null : level.getBlockEntity(blockPos);
            if (HfcRotors.isOurRotor(be)) {
                return;
            }
            warnSelfForceDisabledOnce(blockPos);
        }

        @Override
        public void cutAll() {
            if (lastSubLevel != null) {
                cutAllThrust(lastSubLevel);
            }
        }

        @Override
        public double[] readThrusterParams(BlockPos blockPos) {
            if (fccSink == null) {
                return null;
            }
            try {
                return fccSink.readThrusterParams(blockPos);
            } catch (Throwable t) {
                return null;
            }
        }

        @Override
        public boolean canDrive(BlockPos blockPos) {
            return level != null && level.isLoaded(blockPos);
        }

        @Override
        public String debugState(BlockPos blockPos) {
            try {
                return com.helicopter.firecontrol.runtime.NeoForgeThrustSink
                        .debugState(level, blockPos);
            } catch (Throwable t) {
                return null;
            }
        }

        





        @Override
        public com.helicopter.firecontrol.control.FlightRuntime.ThrustSink.ClearVerify
                clearAndVerifyZeroed() {
            java.util.List<com.helicopter.firecontrol.control.ZeroVerify.TargetVerify> out =
                    new java.util.ArrayList<>();
            try {
                
                java.util.List<BlockPos> targets = new java.util.ArrayList<>();
                java.util.List<String> ids = new java.util.ArrayList<>();
                java.util.List<Boolean> attempteds = new java.util.ArrayList<>();
                java.util.List<Boolean> cutOks = new java.util.ArrayList<>();
                java.util.List<String> cutWhys = new java.util.ArrayList<>();

                for (BindTarget b : bindings) {
                    if (!BindTarget.isThrusterKind(b.kind())) {
                        continue;
                    }
                    BlockPos p = b.pos();
                    boolean attempted = false;
                    boolean cutOk = false;
                    String cutWhy = "";
                    if (fccSink == null) {
                        cutWhy = "无FCC";
                    } else if (level == null || !level.isLoaded(p)) {
                        cutWhy = "区块未加载";
                    } else if (lastSubLevel == null) {
                        cutWhy = "无SubLevel";
                    } else {
                        attempted = true;
                        try {
                            com.helicopter.firecontrol.runtime.NeoForgeThrustSink.ApplyResult ar =
                                    fccSink.applyReporting(p, new double[]{0.0, 0.0, 0.0},
                                            lastSubLevel);
                            
                            
                            final boolean forceSet = ar.forceApplied();
                            cutOk = forceSet && ar.throttleSet();
                            if (!forceSet) {
                                cutWhy = "清零未下发:" + ar.reason();
                            } else if (!ar.throttleSet()) {
                                cutWhy = "油门下发失败:" + ar.reason();
                            }
                        } catch (RuntimeException e) {
                            cutWhy = "清零异常:" + e.getClass().getSimpleName();
                        }
                    }
                    targets.add(p);
                    ids.add(targetId(p));
                    attempteds.add(attempted);
                    cutOks.add(cutOk);
                    cutWhys.add(cutWhy);
                }

                
                for (int i = 0; i < targets.size(); i++) {
                    BlockPos p = targets.get(i);
                    double fx = Double.NaN;
                    double fy = Double.NaN;
                    double fz = Double.NaN;
                    boolean readOk = false;
                    String readWhy = "";
                    try {
                        com.helicopter.firecontrol.control.ZeroVerify.ReadResult rr =
                                com.helicopter.firecontrol.runtime.NeoForgeThrustSink
                                        .allocatedRead(level, p);
                        readOk = rr.readOk();
                        fx = rr.fx();
                        fy = rr.fy();
                        fz = rr.fz();
                        if (!readOk) {
                            readWhy = rr.reason();
                        }
                    } catch (RuntimeException e) {
                        readWhy = "读回异常:" + e.getClass().getSimpleName();
                    }

                    String cutWhy = cutWhys.get(i);
                    com.helicopter.firecontrol.control.ZeroVerify.TargetVerify tv =
                            com.helicopter.firecontrol.control.ZeroVerify.target(
                                    ids.get(i), attempteds.get(i), cutOks.get(i), readOk,
                                    fx, fy, fz,
                                    cutWhy + (readWhy.isEmpty() ? ""
                                            : (cutWhy.isEmpty() ? "" : "; ") + readWhy));
                    if (tv.state() == com.helicopter.firecontrol.control.ZeroVerify
                            .ZeroState.FAIL) {
                        HelicopterFireControl.LOGGER.warn(
                                "[火控] ★★ 清零后读回仍非零 @ {} vec=({}, {}, {}) —— "
                                        + "该推力器可能仍在施力", ids.get(i), fx, fy, fz);
                    }
                    out.add(tv);
                }
                return toClearVerify(out, null);
            } catch (RuntimeException e) {
                return toClearVerify(out, e.toString());
            }
        }

        
        private com.helicopter.firecontrol.control.FlightRuntime.ThrustSink.ClearVerify
                toClearVerify(
                        java.util.List<com.helicopter.firecontrol.control.ZeroVerify.TargetVerify> src,
                        String error) {
            java.util.List<com.helicopter.firecontrol.control.FlightRuntime.ThrustSink.TargetVerify>
                    mapped = new java.util.ArrayList<>(src.size());
            for (var t : src) {
                mapped.add(new com.helicopter.firecontrol.control.FlightRuntime.ThrustSink.TargetVerify(
                        t.id(), t.attempted(), t.cutOk(), t.readOk(),
                        t.fx(), t.fy(), t.fz(),
                        com.helicopter.firecontrol.control.FlightRuntime.ThrustSink.ZeroState
                                .of(t.state()),
                        t.detail()));
            }
            return new com.helicopter.firecontrol.control.FlightRuntime.ThrustSink.ClearVerify(
                    mapped, error);
        }
    }

    
    private long lastFailureLogTick = Long.MIN_VALUE;

    









    private void handleTickFailure(@Nullable Player pilot, String what, Throwable t) {
        consecutiveTickFailures++;

        
        long now = level != null ? level.getGameTime() : 0;
        if (lastFailureLogTick == Long.MIN_VALUE || now - lastFailureLogTick >= 100) {
            lastFailureLogTick = now;
            HelicopterFireControl.LOGGER.error(
                    "[直升机火控] tick 异常 @ {}（{}，连续第 {} 次）—— 已拦截，不向上抛以免崩服",
                    worldPosition, what, consecutiveTickFailures, t);
        }

        if (consecutiveTickFailures >= FAILURE_LIMIT && !safeMode) {
            safeMode = true;
            HelicopterFireControl.LOGGER.error(
                    "[直升机火控] 连续失败 {} 次，进入保护停机 @ {} —— "
                            + "本火控不再输出推力，请检查飞行器结构或重建任务",
                    consecutiveTickFailures, worldPosition);

            
            
            
            
            cutAllPersistentAndVerify(lastSubLevel, "保护停机");

            if (pilot != null) {
                pilot.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                                "§c[火控] 检测到物理异常，已进入保护停机（推力已切断）"), true);
            }
        }
    }

    


    public boolean isSafeMode() {
        return safeMode;
    }

    
    private void tickServerInternal(@Nullable Player pilot) {
        
        
        
        
        
        
        if (!baselineRestoreAttempted) {
            baselineRestoreAttempted = true;
            if (!nbtHadConfig) {
                try {
                    restoreControllerBaseline();
                } catch (Throwable t) {
                    HelicopterFireControl.LOGGER.warn(
                            "[绑定] 重绑后恢复基准失败（退回 FACING 回退）@ {}", worldPosition, t);
                }
            }
        }

        
        
        
        
        if (safeMode) {
            cutAllPersistentAndVerify(lastSubLevel, "保护停机");
            clearGyroDiscTilt();
            return;
        }

        
        
        ensureCfcLinks();

        boolean isPilot = pilot != null;
        lastPilotActive = isPilot;
        
        
        if (isPilot) {
            com.helicopter.firecontrol.runtime.PilotingBlockLock.markPiloting(pilot);
        }

        
        
        
        
        
        applyInputShaping(isPilot);

        
        tickHoverAssist(pilot, isPilot);

        
        
        
        
        
        
        boolean gyroSwitched = gyroArbiter.update(
                isPilot,
                isPilot && flightController.hasAnyFlightInput(),
                level == null ? 0L : level.getGameTime());
        if (gyroSwitched) {
            HelicopterFireControl.LOGGER.info(
                    "[火控] 姿态控制权切换 -> {}（陀螺仪 {}%）@ {}",
                    gyroArbiter.displayName(), gyroArbiter.gyroPercent(), worldPosition);
        }

        
        dev.ryanhcode.sable.sublevel.SubLevel raw = Sable.HELPER.getContaining(level, worldPosition);
        if (!(raw instanceof ServerSubLevel subLevel)) {
            
            
            
            
            
            leaveCycle.enterCycle();
            if (leaveCycle.shouldAttemptCleanup()) {
                leaveCycle.recordAttempt();
                boolean released = runtime != null
                        && cutAllPersistentAndVerify(lastSubLevel, "离开子层级");
                if (released) {
                    leaveCycle.recordResult(true);
                    lastSubLevel = null;   
                } else {
                    leaveCycle.recordResult(false);
                    HelicopterFireControl.LOGGER.warn(
                            "[火控] ★离开子层级：清理未验证通过，保留上下文继续重试 @ {}", worldPosition);
                }
            }
            
            
            clearStatusOnClient();
            clearGyroDiscTilt();
            return;
        }
        
        leaveCycle.enterSubLevel();
        lastSubLevel = subLevel;

        
        
        
        
        
        if (isSubLevelUnusable(subLevel)) {
            cutAllPersistentAndVerify(lastSubLevel, "子层级/质量无效");
            clearStatusOnClient();
            clearGyroDiscTilt();
            return;
        }

        
        
        
        FlightRuntime.ThrustSink sink = sinkOrCreate();
        if (sink == null) {
            
            return;
        }

        
        
        
        
        
        
        if (runWatchdog(subLevel, pilot)) {
            clearGyroDiscTilt();
            return;
        }

        
        runTiltProbe(subLevel);

        
        
        
        
        forceVectorModeThisTick = computeForceVectorMode(isPilot);

        
        org.joml.Vector3d lookDir = new org.joml.Vector3d(0, 0, -1);
        if (pilot != null) {
            net.minecraft.world.phys.Vec3 look = pilot.getLookAngle();
            lookDir.set(look.x, look.y, look.z);
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        

        
        double requiredLift = 0.0;
        try {
            var massData = subLevel.getMassTracker();
            if (massData != null) {
                double mass = massData.getMass();
                org.joml.Vector3d blockCenter = JOMLConversion.atCenterOf(worldPosition);
                var gravity = dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData
                        .getGravity(level, blockCenter);
                double g = Math.sqrt(gravity.x() * gravity.x()
                        + gravity.y() * gravity.y()
                        + gravity.z() * gravity.z());
                requiredLift = mass * g;
            }
        } catch (Throwable t) {
            
            requiredLift = 0.0;
        }

        
        
        
        
        
        
        if (ENABLE_BALANCE_CENTER) {
            publishBalanceCenter(isPilot);
        }
        runtime().tick(level, pilot, lookDir, sink, subLevel, requiredLift,
                isPilot, gyroArbiter.fireControlOwnsAttitude());

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        tickAttitudeTarget(isPilot);

        
        
        
        
        
        
        
        if (ENABLE_SELF_STABILIZER) {
            tickAttitudeStabilizer(isPilot);
        }

        
        
        
        
        
        
        
        
        
        tickRotorThrottle(pilot, isPilot);

        
        
        
        
        
        
        
        
        
        
        
        
        
        

        
        
        lastRequiredLift = requiredLift;

        
        
        
        
        
        
        
        tickForceVectorThrust(isPilot);

        
        
        
        
        
        
        tickGyroDiscTilt(isPilot);

        
        
        
        
        
        
        tickPseudoSwashplate(isPilot);

        
        
        
        
        
        
        tickSwashplateV2(isPilot);

        
        
        if (ENABLE_MAGIC_FLIGHT) {
            tickMagicFlight(isPilot);
        }

        
        
        
        
        
        
        applyGyroscopeMode();

        
        
        
        
        
        applyRemoteInput(pilot, isPilot);

        
        
        
        
        
        
        sampleGyroInterference(subLevel);

        
        
        logQueuedForces(subLevel);

        
        
        
        logThrustTiltLimit(isPilot);

        
        sampleHandlingMeasure(isPilot);

        
        logAttitudeDiag(isPilot);

        
        sendStatusToPilot(pilot, isPilot);
    }

    
    
    
    
    private long lastAttDiagMs = 0L;
    private long attDiagSeq = 0L;
    private long lastAttDiagTick = Long.MIN_VALUE;

    private void logAttitudeDiag(boolean isPilot) {
        try {
            if (level == null) {
                return;
            }
            long now = System.currentTimeMillis();
            if (now - lastAttDiagMs < 1000L) {
                return;
            }
            lastAttDiagMs = now;
            final long cycle = level.getGameTime();
            
            
            final long tickGap = lastAttDiagTick == Long.MIN_VALUE
                    ? 0L : Math.max(0L, cycle - lastAttDiagTick - 1L);
            lastAttDiagTick = cycle;
            final long seq = ++attDiagSeq;

            String mode = "unavailable";
            try {
                mode = flightController == null ? "unavailable" : flightController.getMode().name();
            } catch (Throwable ignored) {
                
            }
            final String src = isPilot ? mode : "unmanned";

            ServerSubLevel sl = lastSubLevel;
            String targetStr = "unavailable";
            String targetState = "unavailable";
            String currentStr = "unavailable";
            String errStr = "unavailable";
            String omegaStr = "unavailable";
            if (sl != null) {
                double[] tup = null;
                try {
                    
                    com.helicopter.firecontrol.control.AttitudeTarget.PeekSnapshot pk =
                            com.helicopter.firecontrol.control.AttitudeTarget.peekCurrentUp(sl);
                    targetState = switch (pk.state) {
                        case com.helicopter.firecontrol.control.AttitudeTarget.PEEK_VALID -> "valid";
                        case com.helicopter.firecontrol.control.AttitudeTarget.PEEK_EXPIRED -> "expired";
                        case com.helicopter.firecontrol.control.AttitudeTarget.PEEK_ABSENT -> "absent";
                        default -> "unavailable";
                    };
                    tup = pk.up;
                } catch (Throwable ignored) {
                    
                }
                targetStr = tup == null ? "null" : fmtDiagVec(tup);
                double[] cup = currentBodyUpVector();
                if (cup != null) {
                    currentStr = fmtDiagVec(cup);
                }
                if (tup != null && cup != null) {
                    double dot = tup[0] * cup[0] + tup[1] * cup[1] + tup[2] * cup[2];
                    dot = Math.max(-1.0, Math.min(1.0, dot));
                    errStr = String.format(java.util.Locale.ROOT, "%.1f", Math.toDegrees(Math.acos(dot)));
                }
                try {
                    org.joml.Vector3d w = sl.latestAngularVelocity;
                    if (w != null && Double.isFinite(w.x) && Double.isFinite(w.y) && Double.isFinite(w.z)) {
                        omegaStr = String.format(java.util.Locale.ROOT, "(%.1f,%.1f,%.1f)",
                                w.x * 1000.0, w.y * 1000.0, w.z * 1000.0);
                    }
                } catch (Throwable ignored) {
                    
                }
            }

            
            int gyroBlocks = 0;
            double gyroRpm = 0.0;
            try {
                for (BindTarget b : bindings) {
                    if (!BindTarget.isStabilizerKind(b.kind())) {
                        continue;
                    }
                    if (!level.isLoaded(b.pos())) {
                        continue;
                    }
                    var be = level.getBlockEntity(b.pos());
                    if (be instanceof com.simibubi.create.content.kinetics.base.KineticBlockEntity kb) {
                        gyroBlocks++;
                        double s = kb.getSpeed();
                        if (Double.isFinite(s)) {
                            gyroRpm += Math.abs(s);
                        }
                    }
                }
            } catch (Throwable ignored) {
                gyroBlocks = -1;
            }
            String gyroRpmStr = gyroBlocks > 0
                    ? String.format(java.util.Locale.ROOT, "%.1f", gyroRpm) : "unavailable";
            String gyroAuthStr = "unavailable";
            try {
                gyroAuthStr = String.format(java.util.Locale.ROOT, "%.0f%%", gyroArbiter.gyroPercent());
            } catch (Throwable ignored) {
                
            }
            String legacyDispatch = "unavailable";
            String legacyAtt = "unavailable";
            try {
                FlightRuntime rt = runtime();
                if (rt != null) {
                    legacyDispatch = String.valueOf(rt.lastDispatchLoop());
                    legacyAtt = String.valueOf(rt.lastAttTorqueWritten());
                }
            } catch (Throwable ignored) {
                
            }

            
            int thrusterCount = 0;
            int nonOur = 0;
            int unreadable = 0;
            StringBuilder classes = new StringBuilder();
            try {
                for (BindTarget b : bindings) {
                    if (!BindTarget.isThrusterKind(b.kind())) {
                        continue;
                    }
                    thrusterCount++;
                    if (!level.isLoaded(b.pos())) {
                        unreadable++;
                        continue;
                    }
                    var be = level.getBlockEntity(b.pos());
                    if (be == null) {
                        unreadable++;
                        continue;
                    }
                    if (!HfcRotors.isOurRotor(be)) {
                        nonOur++;
                    }
                    if (classes.length() > 0) {
                        classes.append(',');
                    }
                    classes.append(be.getClass().getSimpleName());
                }
            } catch (Throwable ignored) {
                unreadable = -1;
            }
            final String allOur = thrusterCount == 0 ? "n/a(no-thruster)"
                    : (unreadable != 0 ? "unavailable" : String.valueOf(nonOur == 0));

            String reqLiftStr = "unavailable";
            try {
                if (Double.isFinite(lastRequiredLift)) {
                    reqLiftStr = String.format(java.util.Locale.ROOT, "%.1f", lastRequiredLift);
                }
            } catch (Throwable ignored) {
                
            }

            HelicopterFireControl.LOGGER.info(
                    "[姿态诊断1A] cycleId={} seq={} tickGap={} pilot={} src={} target={} targetState={} currentUp={} errDeg={} omega={}mrad/s | exec: selfStab={} v2={} gyroBlocks={} gyroRpm={} gyroAuth={} legacyDispatchLoop={} legacyAttTorqueWritten={} | bind: thrusterCount={} allOurRotors={} classes=[{}] | fail: reqLift={} safeMode={}",
                    cycle, seq, tickGap, isPilot ? "是" : "否", src, targetStr, targetState, currentStr, errStr, omegaStr,
                    ENABLE_SELF_STABILIZER ? "on" : "off", ENABLE_SWASHLATE_V2 ? "on" : "off",
                    gyroBlocks, gyroRpmStr, gyroAuthStr, legacyDispatch, legacyAtt,
                    thrusterCount, allOur, classes.toString(),
                    reqLiftStr, safeMode);
        } catch (Throwable t) {
            
            try {
                com.helicopter.firecontrol.ControlFailureLog.warn("姿态诊断1A logAttitudeDiag（仅日志）", t);
            } catch (Throwable ignored) {
                
            }
        }
    }

    private static String fmtDiagVec(double[] v) {
        return String.format(java.util.Locale.ROOT, "(%.3f,%.3f,%.3f)", v[0], v[1], v[2]);
    }

    
















    private void applyRemoteInput(@Nullable Player pilot, boolean isPilot) {
        if (!isPilot || pilot == null) {
            return;
        }
        
        BlockPos terminalPos = null;
        for (BindTarget b : bindings) {
            if (b.kind() == BindTarget.Kind.REMOTE_TERMINAL && level.isLoaded(b.pos())) {
                terminalPos = b.pos();
                break;
            }
        }
        if (terminalPos == null) {
            return;
        }
        
        if (!com.helicopter.firecontrol.runtime.ControllerSignalReader.isAvailable()) {
            return;
        }

        java.util.Map<Integer, Integer> signals =
                com.helicopter.firecontrol.runtime.ControllerSignalReader.readSignals(
                        level, terminalPos);
        if (signals.isEmpty()) {
            return;
        }

        boolean[] actions = remoteKeys.decode(signals);

        
        if (actions[com.helicopter.firecontrol.control.RemoteKeyConfig.UP]) {
            flightController.setVerticalInput(1.0);
        } else if (actions[com.helicopter.firecontrol.control.RemoteKeyConfig.DOWN]) {
            flightController.setVerticalInput(-1.0);
        }

        
        
        
        
        
        double yawDelta = 0;
        double pitchDelta = 0;
        if (actions[com.helicopter.firecontrol.control.RemoteKeyConfig.LEFT]) {
            yawDelta -= REMOTE_TURN_RATE;
        }
        if (actions[com.helicopter.firecontrol.control.RemoteKeyConfig.RIGHT]) {
            yawDelta += REMOTE_TURN_RATE;
        }
        if (actions[com.helicopter.firecontrol.control.RemoteKeyConfig.FORWARD]) {
            pitchDelta += REMOTE_TURN_RATE;   
        }
        if (actions[com.helicopter.firecontrol.control.RemoteKeyConfig.BACK]) {
            pitchDelta -= REMOTE_TURN_RATE;
        }
        if (yawDelta != 0 || pitchDelta != 0) {
            flightController.setPointerTarget(
                    flightController.getTargetPitch() + pitchDelta,
                    flightController.getTargetYaw() + yawDelta);
        }
    }

    
    
    
    
    
    
    
    
    
    

    
    public static final boolean ENABLE_HOVER_ASSIST = false;

    private final com.helicopter.firecontrol.control.HoverAssist.HeadingPid
            hoverHeadingPid = new com.helicopter.firecontrol.control.HoverAssist.HeadingPid(
                    0.006, 0.0008, 0.002, 0.6, 0.5);
    private double hoverCollectiveHold = 0.5;
    private double hoverHeadingTargetDeg = Double.NaN;
    private double hoverPosTargetX = Double.NaN;
    private double hoverPosTargetY = Double.NaN;
    private double hoverPrevFwd = Double.NaN;
    private double hoverPrevRight = Double.NaN;
    private long hoverLastTick = Long.MIN_VALUE;

    





    private void tickHoverAssist(@Nullable Player pilot, boolean isPilot) {
        if (!ENABLE_HOVER_ASSIST || !isPilot || pilot == null || level == null) {
            return;
        }
        
        
        
        
        if (flightController.getMode() != ControlMode.KEYBOARD) {
            
            hoverHeadingPid.reset();
            hoverHeadingTargetDeg = Double.NaN;
            return;
        }
        try {
            long tick = level.getGameTime();
            double dt = hoverLastTick == Long.MIN_VALUE ? VERTICAL_TICK_SECONDS
                    : Math.min(0.2, Math.max(0.01, (tick - hoverLastTick) * VERTICAL_TICK_SECONDS));
            hoverLastTick = tick;

            double altNow = pilot.getY();
            double vy = sampleVerticalVelocityMps(pilot, true);
            if (!Double.isFinite(altNow) || !Double.isFinite(vy)) {
                return;
            }
            
            
            
            
            if (Math.abs(flightController.getVerticalInput()) < 1.0e-6) {
                double curLever = com.helicopter.firecontrol.control.RotorThrottle
                        .getOrInitial(controllerId);
                if (curLever > 0.05 && Double.isNaN(hoverCollectiveHold)) {
                    hoverCollectiveHold = holdCollective01();
                }
                if (Double.isFinite(hoverCollectiveHold) && curLever > 0.05) {
                    double altTarget = altNow + 0.5;
                    var alt = com.helicopter.firecontrol.control.HoverAssist.altHold(
                            hoverCollectiveHold, altTarget, altNow, vy, dt,
                            0.012, 0.03, 0.4);
                    if (alt.engaged) {
                        hoverCollectiveHold = alt.collective;
                        com.helicopter.firecontrol.control.RotorThrottle
                                .set(controllerId, hoverCollectiveHold);
                    }
                }
            }

            
            double nose[] = noseDirection();
            double yawNow = nose != null && nose.length >= 3
                    ? java.lang.Math.toDegrees(java.lang.Math.atan2(-nose[0], -nose[2]))
                    : Double.NaN;
            if (Double.isNaN(hoverHeadingTargetDeg) && Double.isFinite(yawNow)) {
                hoverHeadingTargetDeg = yawNow;
            }
            if (Double.isFinite(yawNow) && Double.isFinite(hoverHeadingTargetDeg)
                    && Math.abs(flightController.getYawInput()) < 1.0e-6) {
                
                
                
                double yawOut = hoverHeadingPid.step(hoverHeadingTargetDeg, yawNow, dt);
                flightController.setYawInput(-yawOut);
            }
        } catch (Throwable t) {
            
            
            com.helicopter.firecontrol.ControlFailureLog.warn(
                    "悬停辅助 tickHoverAssist（本 tick 跳过）", t);
        }
    }


    
    private static final double REMOTE_TURN_RATE = 3.0;

    










    




    private boolean runWatchdog(ServerSubLevel subLevel, @Nullable Player pilot) {
        double mass = 0.0;
        boolean poseFinite = false;
        try {
            var md = subLevel.getMassTracker();
            mass = md == null ? 0.0 : md.getMass();
            var pose = subLevel.logicalPose();
            poseFinite = pose != null
                    && isFinite3(pose.position())
                    && isFinite4(pose.orientation());
        } catch (Throwable t) {
            poseFinite = false;
        }

        var health = watchdog.check(false, mass, poseFinite);

        if (watchdog.shouldReport()) {
            HelicopterFireControl.LOGGER.warn(
                    "[火控] 物理看门狗 -> {}（连续异常 {} 次）@ {}",
                    health, watchdog.consecutiveFailures(), worldPosition);
            if (pilot != null) {
                pilot.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(watchdog.playerMessage()), false);
            }
        }

        if (!watchdog.allowsForce()) {
            
            
            
            
            cutAllPersistentAndVerify(lastSubLevel, "看门狗拒绝出力");
            clearStatusOnClient();
            return true;
        }
        return false;
    }

    private static boolean isFinite3(org.joml.Vector3dc v) {
        return v != null && Double.isFinite(v.x()) && Double.isFinite(v.y()) && Double.isFinite(v.z());
    }

    private static boolean isFinite4(org.joml.Quaterniondc q) {
        return q != null && Double.isFinite(q.x()) && Double.isFinite(q.y())
                && Double.isFinite(q.z()) && Double.isFinite(q.w());
    }

    






    private void runTiltProbe(ServerSubLevel subLevel) {
        if (probeFlagCache == null) {
            probeFlagCache = com.helicopter.firecontrol.control.PhysicsGuard.flag("probe", false);
            com.helicopter.firecontrol.runtime.GyroTiltProbe.enabled = probeFlagCache;
            if (probeFlagCache) {
                HelicopterFireControl.LOGGER.info(
                        "[火控] 倾斜探针已开启（只读）。把飞机推歪，看日志里的判定。");
            }
        }
        if (!probeFlagCache) {
            return;
        }
        org.joml.Quaterniondc pose = null;
        try {
            var p = subLevel.logicalPose();
            if (p != null) {
                pose = p.orientation();
            }
        } catch (Throwable ignored) {
            
        }
        long now = level == null ? 0L : level.getGameTime();
        for (BindTarget b : bindings) {
            if (b.kind() != BindTarget.Kind.GYROSCOPE && b.kind() != BindTarget.Kind.PROPELLER_UP
                    && b.kind() != BindTarget.Kind.PROPELLER_TILTED) {
                continue;
            }
            if (!level.isLoaded(b.pos())) {
                continue;
            }
            com.helicopter.firecontrol.runtime.GyroTiltProbe.probe(level, b.pos(), pose, now);
        }
    }

    










    
    private final java.util.Set<BlockPos> selfForceWarned = new java.util.HashSet<>();

    




    private void warnSelfForceDisabledOnce(BlockPos pos) {
        if (selfForceWarned.add(pos)) {
            HelicopterFireControl.LOGGER.warn(
                    "[火控] {} 是普通螺旋桨轴承，火控无法控制（自施力路径已停用）。"
                            + "请解除绑定，改用陀螺仪螺旋桨轴承或 FCC 矢量推进器。", pos);
            Player p = resolvePilot();
            if (p != null) {
                p.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "§e[火控] 检测到普通螺旋桨轴承的旧绑定，它不受火控控制。"
                                + "请解除后改用§f陀螺仪螺旋桨轴承§e。"), false);
            }
        }
    }
    private void applyGyroscopeMode() {
        
        boolean hasStabilizer = false;
        for (BindTarget b : bindings) {
            if (BindTarget.isStabilizerKind(b.kind())) {
                hasStabilizer = true;
                break;
            }
        }
        if (!hasStabilizer) {
            return;
        }

        java.util.List<net.minecraft.world.level.block.entity.BlockEntity> list =
                new java.util.ArrayList<>();
        for (BindTarget b : bindings) {
            if (!BindTarget.isStabilizerKind(b.kind())) {
                continue;
            }
            if (!level.isLoaded(b.pos())) {
                continue;
            }
            var be = level.getBlockEntity(b.pos());
            if (be != null) {
                list.add(be);
            }
        }
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        int authorityPercent = gyroArbiter.gyroPercent();

        
        
        
        if (authorityPercent != lastGyroPercent) {
            lastGyroPercent = authorityPercent;
            HelicopterFireControl.LOGGER.info("[火控] 陀螺仪授权 {}%（{} 个稳定器）",
                    authorityPercent, list.size());
        }
        com.helicopter.firecontrol.runtime.NeoForgeThrustSink.applyGyroMode(authorityPercent, list);

        
        double authority = authorityPercent / 100.0;
        for (var be : list) {
            try {
                applyGyroSpeed(be, authority);
            } catch (Throwable t) {
                HelicopterFireControl.LOGGER.debug("[火控] 陀螺仪调速失败（跳过这一个）", t);
            }
        }
    }

    

























    private void applyGyroSpeed(net.minecraft.world.level.block.entity.BlockEntity be,
                                double authority) {
        if (!(be instanceof com.simibubi.create.content.kinetics.base.KineticBlockEntity kinetic)) {
            return;
        }
        try {
            double a = Math.max(0.0, Math.min(1.0, authority));
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            float current = kinetic.getSpeed();
            logGyroSpeedThrottled(kinetic, current, current, a);
        } catch (Throwable ignored) {
            
        }
    }

    





    private static final double GYRO_REFERENCE_RPM = 256.0;

    private static long lastGyroSpeedLog = 0L;

    



















    private void logGyroSpeedThrottled(
            com.simibubi.create.content.kinetics.base.KineticBlockEntity kinetic,
            float current, float target, double a) {
        long now = System.currentTimeMillis();
        if (now - lastGyroSpeedLog < 2000L) {
            return;
        }
        lastGyroSpeedLog = now;

        
        String collectiveTarget = "不适用（非本模组桨）";
        try {
            Float base = RotorSpeedControl.baselineOf(kinetic);
            if (base != null) {
                double p = com.helicopter.firecontrol.control.RotorThrottle
                        .getOrInitial(controllerId);
                collectiveTarget = String.format(java.util.Locale.ROOT,
                        "%.1f", Math.abs(base) * p);
            }
        } catch (Throwable ignored) {
            
        }

        HelicopterFireControl.LOGGER.info(
                "[陀螺仪] 转速 {} -> {}（强度 {}）目标块={}@{} 总距写者目标={}",
                String.format(java.util.Locale.ROOT, "%.1f", current),
                String.format(java.util.Locale.ROOT, "%.1f", target),
                String.format(java.util.Locale.ROOT, "%.0f%%", a * 100.0),
                kinetic.getClass().getSimpleName(),
                kinetic.getBlockPos(),
                collectiveTarget);
    }

    
    private int lastGyroPercent = Integer.MIN_VALUE;

    
    
    
    
    
    
    
    
    
    
    

    
    private java.util.UUID controllerId = java.util.UUID.randomUUID();

    
    private double lastLoggedThrottle = -1.0;
    






    private double lastLoggedVerticalInput = Double.NaN;
    
    private boolean verticalUnlockLogged = false;
    
    private int powerLimitLoggedCount = 0;

    
    private int diagCounter = 0;

    






    private final java.util.Map<BlockPos, Double> lateralCoeffs = new java.util.HashMap<>();

    








    private final java.util.Map<BlockPos, com.helicopter.firecontrol.control.YawThrust.SideSignLatch>
            yawSignLatches = new java.util.HashMap<>();

    






    @Nullable
    private double[] clientLookDir = null;

    
    private long clientLookGameTime = Long.MIN_VALUE;

    
    private static final long CLIENT_LOOK_FRESH_TICKS = 20L;

    
    private boolean loggedHeadAimLookFallback = false;

    
    private boolean loggedHeadAimNoseFallback = false;

    
    private boolean loggedHeadAimFrameAdoption = false;

    










    private volatile boolean clientLookIsWorld = false;

    
    private long lastHeadAimWorldLookLogMs = 0L;

    
    private long lastHeadAimLogMs = 0L;

    
    private long lastHeadAimWsBlendLogMs = 0L;

    
    private long lastHeadAimHighTiltLogMs = 0L;

    
    private long lastHeadAimHardClampLogMs = 0L;

    
    private double lastWsPriorityWeight = 0.0;

    
    private long lastAttitudeLogMs = 0L;

    
    private boolean loggedHeadAimOff = false;

    
    private long lastYawLogMs = 0L;
    
    private double lastAutoYawRateDegS = Double.NaN;
    private long lastAutoYawHoldLogMs = 0L;
    private long lastAutoYawTick = Long.MIN_VALUE;

    

    





    private double verticalShapedCollective = Double.NaN;

    
    private double verticalLastPilotY = Double.NaN;

    
    private long verticalLastPilotTick = Long.MIN_VALUE;

    
    private double verticalSinkFiltered = Double.NaN;

    
    private int verticalTouchdownTicks = 0;

    
    private double verticalHoverCached = Double.NaN;

    
    private double verticalHoverFiltered = Double.NaN;

    
    private long lastComDiagMs = 0L;
    private long verticalHoverCachedMs = 0L;

    
    private long lastVerticalLogMs = 0L;

    
    private long lastVerticalCapLogMs = 0L;

    
    private double verticalCapPressThisTick = 0.0;
    private double verticalCapRawCollectiveThisTick = Double.NaN;

    



    private double verticalCapEnvelopeVy = Double.NaN;

    







    private double verticalCapSlewedCollective = Double.NaN;

    
    private double verticalHoldFiltered = Double.NaN;

    

    
    private double twDerivedAccelLimitMps2 = Double.NaN;

    
    private double twDerivedCapUpMps = Double.NaN;
    private double twDerivedCapDownMps = Double.NaN;

    
    private double twMeasuredRaw = Double.NaN;
    private double twEffectiveLast = Double.NaN;

    
    private double twAgilityLast = 1.0;

    
    private long lastTwDeriveLogMs = 0L;

    
    
    
    
    
    

    
    private double attitudePriorityErrDeg = Double.NaN;

    
    private boolean attitudePriorityActiveTick = false;

    
    private double attitudePriorityScaleTick = 1.0;

    
    private double thrustBudgetAmax = Double.NaN;
    private double thrustBudgetHover = Double.NaN;
    private double thrustBudgetCeiling = Double.NaN;
    private double thrustBudgetScaleTick = 1.0;
    private double thrustBudgetFinalCollective = Double.NaN;
    private String thrustBudgetGiveWay = "否";

    
    private long lastThrustBudgetLogMs = 0L;

    
    
    
    
    
    

    
    private double inputShapeTargetWS;

    
    private double inputShapeTargetAD;

    
    private double inputShapeTargetQE;

    
    private double throttleShapedCollective = Double.NaN;

    
    private long lastLateralYawShapeLogMs = 0L;

    

    





    private final com.helicopter.firecontrol.control.VerticalSpeedLoop verticalSpeedLoop =
            new com.helicopter.firecontrol.control.VerticalSpeedLoop();

    
    private long lastVerticalSpeedLoopLogMs = 0L;

    
    
    private double envVertCorr = 0.0;
    
    private double envVertPrevVy = Double.NaN;
    private long envVertLastTick = Long.MIN_VALUE;
    
    private double envTiltPitchPrev = 0.0;
    private double envTiltRollPrev = 0.0;
    private long lastEnvVertLogMs = 0L;
    
    private double envVertRequestedCorr = 0.0;
    private double envVertRequestedColl = 0.0;
    private double envVertAppliedCorr = 0.0;
    private double envVertFinalColl = 0.0;
    private double envVertClipped = 0.0;
    private boolean envVertBudgetUnverified = false;
    private boolean envVertActive = false;
    private double envVertVy = Double.NaN;
    private double envVertExcess = 0.0;
    
    private double envVertDescentLimit = 2.0;
    
    private int wtProfileLoggedState = -1;
    private long lastEnvTiltLogMs = 0L;

    
    private double verticalLogLastShaped = Double.NaN;
    private long verticalLogLastMs = 0L;

    
    private String verticalAssistModeThisTick = "无";
    private double verticalHeightThisTick = Double.NaN;
    private double verticalSinkThisTick = Double.NaN;
    private double verticalTargetThisTick = Double.NaN;
    private double verticalSinkLimitThisTick = Double.NaN;

    
    public java.util.UUID controllerId() {
        return controllerId;
    }

    
    public double rotorThrottlePercent() {
        return com.helicopter.firecontrol.control.RotorThrottle.get(controllerId);
    }

    


























    private void applyInputShaping(boolean isPilot) {
        HandlingTuning.Snapshot tune = HandlingTuning.get();
        final boolean fullShaping = tune.enableInputShaping;
        final boolean latYawShaping = tune.enableLateralYawShaping;
        if (!fullShaping && !latYawShaping) {
            
            throttleShapedCollective = Double.NaN;
            return;
        }
        if (!isPilot) {
            
            
            inputShapeTargetWS = 0.0;
            inputShapeTargetAD = 0.0;
            inputShapeTargetQE = 0.0;
            return;
        }
        if (flightController.isFreeLookActive()) {
            
            return;
        }
        final double dt = VERTICAL_TICK_SECONDS;   
        final double dz = tune.inputDeadzone;
        if (fullShaping) {
            
            double ws = com.helicopter.firecontrol.control.InputShaper.shape(
                    flightController.getForwardInput(),
                    com.helicopter.firecontrol.control.InputShaper.deadzone(inputShapeTargetWS, dz),
                    dt, tune.inputRiseSec, tune.inputReturnSec);
            double ad = com.helicopter.firecontrol.control.InputShaper.shape(
                    flightController.getLateralInput(),
                    com.helicopter.firecontrol.control.InputShaper.deadzone(inputShapeTargetAD, dz),
                    dt, tune.inputRiseSec, tune.inputReturnSec);
            
            
            double qe = com.helicopter.firecontrol.control.InputShaper.shape(
                    -flightController.getYawInput(),
                    com.helicopter.firecontrol.control.InputShaper.deadzone(inputShapeTargetQE, dz),
                    dt, tune.inputRiseSec, tune.inputReturnSec);
            flightController.setForwardInput(ws);
            flightController.setLateralInput(ad);
            flightController.setYawInput(qe);
            return;
        }
        
        
        double ad = com.helicopter.firecontrol.control.InputShaper.shape(
                flightController.getLateralInput(),
                com.helicopter.firecontrol.control.InputShaper.deadzone(inputShapeTargetAD, dz),
                dt, tune.lateralInputRiseSec, tune.lateralInputReturnSec);
        double qe = com.helicopter.firecontrol.control.InputShaper.shape(
                -flightController.getYawInput(),
                com.helicopter.firecontrol.control.InputShaper.deadzone(inputShapeTargetQE, dz),
                dt, tune.yawInputRiseSec, tune.yawInputReturnSec);
        flightController.setLateralInput(ad);
        flightController.setYawInput(qe);
        long now = System.currentTimeMillis();
        if (now - lastLateralYawShapeLogMs >= 1000L) {
            lastLateralYawShapeLogMs = now;
            HelicopterFireControl.LOGGER.info(
                    "[输入整形] A/D raw={} shaped={} (rise={}s return={}s) | Q/E raw={} shaped={} (rise={}s return={}s) | manualYawInput={} headAimYawErr={}° tailYawTotal={} actualRoll={}° W/S={}",
                    f2(inputShapeTargetAD), f2(ad), f2(tune.lateralInputRiseSec), f2(tune.lateralInputReturnSec),
                    f2(inputShapeTargetQE), f2(qe), f2(tune.yawInputRiseSec), f2(tune.yawInputReturnSec),
                    f2(this.lastManualYawInput), f1(this.smoothedHeadAimYawErrDeg),
                    f2(this.lastYawInputTotal), f1(currentBankDeg()),
                    f2(flightController.getForwardInput()));
        }
    }

    
    private long lastRebindFixLogMs = 0L;

    




















    private void ensureBindingsBoundToController() {
        try {
            net.minecraft.world.level.Level lvl = this.getLevel();
            if (!(lvl instanceof net.minecraft.server.level.ServerLevel sl) || lvl.isClientSide) {
                return;   
            }
            int n = 0;
            for (BindTarget t : bindings) {
                if (t != null && isRotorBindingKind(t.kind())) {
                    n++;
                }
            }
            if (n == 0) {
                return;
            }
            boolean[] loaded = new boolean[n];
            boolean[] our = new boolean[n];
            boolean[] bound = new boolean[n];
            boolean[] success = new boolean[n];
            int i = 0;
            for (BindTarget t : bindings) {
                if (t == null || !isRotorBindingKind(t.kind())) {
                    continue;
                }
                BlockPos pos = t.pos();
                loaded[i] = sl.isLoaded(pos);
                if (loaded[i]) {
                    net.minecraft.world.level.block.entity.BlockEntity be = sl.getBlockEntity(pos);
                    if (be != null && HfcRotors.isOurRotor(be)) {
                        our[i] = true;
                        java.util.UUID old = HfcRotors.boundControllerOf(be);
                        bound[i] = controllerId.equals(old);
                        if (!bound[i]) {
                            boolean ok = HfcRotors.bind(be, controllerId);
                            
                            success[i] = ok && controllerId.equals(HfcRotors.boundControllerOf(be));
                        }
                    }
                }
                i++;
            }
            com.helicopter.firecontrol.control.RotorSourceChain.RebindPass rp = com.helicopter.firecontrol.control.RotorSourceChain.evaluateRebindPass(loaded, our, bound, success);
            if (rp.rebound > 0 || rp.pending > 0) {
                long now = System.currentTimeMillis();
                if (now - lastRebindFixLogMs >= 1000L) {
                    lastRebindFixLogMs = now;
                    com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                            "[绑定] 重进修复：controllerId={} 重绑={} 成功复核={} 未加载/失败待重试={} 已一致={} 非本桨忽略={}（检查 {} 个）",
                            controllerId, rp.rebound, rp.rebound, rp.pending, rp.ok, rp.ignored, rp.total);
                }
            }
        } catch (Throwable t) {
            
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.warn("[绑定] 重进修复异常（下一 tick 重试；本 tick 拓扑 fail-closed）", t);
        }
    }

    private static boolean isRotorBindingKind(BindTarget.Kind k) {
        return k == BindTarget.Kind.PROPELLER_UP
                || k == BindTarget.Kind.PROPELLER_TILTED
                || k == BindTarget.Kind.GYROSCOPE;
    }

    private void tickRotorThrottle(@Nullable net.minecraft.world.entity.player.Player pilot,
                                   boolean isPilot) {
        
        
        
        
        ensureBindingsBoundToController();
        
        RotorTopology.registerController(this);
        try {
            
            
            
            
            updateAttitudePriority(isPilot);

            
            
            
            
            
            
            double verticalInput = 0.0;
            if (isPilot && pilot != null) {
                
                verticalInput = flightController.getVerticalInput();
            }
            
            com.helicopter.firecontrol.control.RotorThrottle.register(controllerId);
            double next = com.helicopter.firecontrol.control.RotorThrottle
                    .update(controllerId, verticalInput, 0.05);

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            double nextForGovernor = next;
            if (HandlingTuning.get().enableInputShaping) {
                double cur = Double.isFinite(throttleShapedCollective)
                        ? throttleShapedCollective : next;
                nextForGovernor = com.helicopter.firecontrol.control.InputShaper.throttleShape(
                        cur, next, 0.05, HandlingTuning.get().throttleSlewPerSec);
                throttleShapedCollective = nextForGovernor;
            }
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            double nextAfterCap = applyVerticalSpeedCap(nextForGovernor, pilot, isPilot);

            double shaped = shapeVerticalOutput(nextAfterCap, pilot, isPilot);

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            shaped = applyWeightThrustCap(shaped);

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            shaped = applyThrustBudgetCeiling(shaped, isPilot);

            
            
            
            
            if (ENABLE_ENVELOPE_LIMITER) {
                double preEnv = shaped;
                envVertBudgetUnverified = false;
                shaped = applyEnvelopeVertical(shaped, pilot, isPilot);   
                double envRequested = shaped;
                double finalShaped = envRequested;
                double appliedCorr = 0.0;
                double clippedAmt = 0.0;
                if (!isPilot || !Double.isFinite(envRequested)) {
                    envVertCorr = 0.0;
                    finalShaped = preEnv;   
                } else if (Math.abs(envRequested - preEnv) > 1.0e-12) {
                    
                    double capped = enforceHardBudgetAfterEnvelope(envRequested, isPilot);
                    if (Double.isFinite(capped)) {
                        capped = Math.min(envRequested, Math.max(0.0, capped));   
                        clippedAmt = Math.max(0.0, envRequested - capped);
                        finalShaped = capped;
                    } else {
                        envVertBudgetUnverified = true;
                        finalShaped = envRequested;
                    }
                    appliedCorr = finalShaped - preEnv;
                    envVertCorr = appliedCorr;   
                } else {
                    envVertCorr = 0.0;
                    appliedCorr = 0.0;
                }
                envVertAppliedCorr = appliedCorr;
                envVertClipped = clippedAmt;
                envVertFinalColl = finalShaped;
                if (envVertActive || Math.abs(envVertRequestedCorr) > 1.0e-3
                        || clippedAmt > 1.0e-9 || envVertBudgetUnverified) {
                    long now = System.currentTimeMillis();
                    if (now - lastEnvVertLogMs >= 1000L) {
                        lastEnvVertLogMs = now;
                        HelicopterFireControl.LOGGER.info(
                                "[包线拦截] 垂直 指令={}%→请求={}%→实际={}% vy={}m/s 上限=+{}−{} 下降限=-{} 请求修正={} 实际修正={} 预算截断={} 未验证={} 超限={}m/s",
                                String.format(java.util.Locale.ROOT, "%.0f", preEnv * 100.0),
                                String.format(java.util.Locale.ROOT, "%.0f", envRequested * 100.0),
                                String.format(java.util.Locale.ROOT, "%.0f", finalShaped * 100.0),
                                String.format(java.util.Locale.ROOT, "%.2f", envVertVy),
                                String.format(java.util.Locale.ROOT, "%.1f",
                                        com.helicopter.firecontrol.control.EnvelopeLimiter.MAX_CLIMB_MPS),
                                String.format(java.util.Locale.ROOT, "%.1f",
                                        com.helicopter.firecontrol.control.EnvelopeLimiter.MAX_DESCENT_MPS),
                                String.format(java.util.Locale.ROOT, "%.1f", envVertDescentLimit),
                                String.format(java.util.Locale.ROOT, "%+.2f", envVertRequestedCorr),
                                String.format(java.util.Locale.ROOT, "%+.2f", appliedCorr),
                                clippedAmt > 1.0e-9
                                        ? String.format(java.util.Locale.ROOT, "是(%.0f%%)", clippedAmt * 100.0)
                                        : "否",
                                envVertBudgetUnverified ? "是" : "否",
                                String.format(java.util.Locale.ROOT, "%+.2f", envVertExcess));
                    }
                }
                shaped = finalShaped;
            }
            
            
            verticalShapedCollective = shaped;

            
            
            
            
            
            
            
            if (Double.isNaN(lastLoggedVerticalInput)
                    || Math.abs(verticalInput - lastLoggedVerticalInput) > 1.0e-6) {
                lastLoggedVerticalInput = verticalInput;
                HelicopterFireControl.LOGGER.info(
                        "[垂直输入] 服务端收到 verticalInput={} 总距杆位={}% 目标={}% 下发(整形后)={}%（{}）@ {}",
                        String.format(java.util.Locale.ROOT, "%.1f", verticalInput),
                        Math.round(com.helicopter.firecontrol.control.RotorThrottle
                                .inverseCurve(next) * 100.0),
                        Math.round(next * 100.0),
                        Math.round(shaped * 100.0),
                        isPilot ? "驾驶中" : "无人",
                        worldPosition);
            }

            
            
            
            
            
            
            
            if (powerLimitLoggedCount++ % 400 == 0) {
                double maxP = com.helicopter.firecontrol.control.PowerLimitAccess.maxPercent();
                String src = com.helicopter.firecontrol.control.PowerLimitAccess.sourcePath();
                if (com.helicopter.firecontrol.control.PowerLimit.isOverdrive(maxP)) {
                    HelicopterFireControl.LOGGER.warn(
                            "[火控] 动力上限 {}（超转，来源 {}）—— 推力高于原版，"
                                    + "Create 应力可能过载", maxP, src == null ? "默认" : src);
                } else {
                    HelicopterFireControl.LOGGER.info(
                            "[火控] 动力上限 {}（= 原版满速，来源 {}）。"
                                    + "若升力不足，可在 config/{} 写入更大的数",
                            maxP, src == null ? "默认" : src,
                            com.helicopter.firecontrol.control.PowerLimitAccess.FILE_NAME);
                }
            }

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            double lateralInput = isPilot ? flightController.getLateralInput() : 0.0;
            double lateralTarget = com.helicopter.firecontrol.control.LateralThrust
                    .targetFor(lateralInput);

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
        double manualYawInput = isPilot ? flightController.getYawInput() : 0.0;
        double aimYawAuto = isPilot ? aimYawCommand : 0.0;
        
        
        
        
        double headAimCmdForHold = isPilot ? lastHeadAimYawCmd : 0.0;
        double headAimErrForHold = isPilot && Double.isFinite(headAimYawErrDeg) ? headAimYawErrDeg : 0.0;
        long nowHoldMs = System.currentTimeMillis();
        
        
        
        
        
        boolean headAimYawActiveForHold = isPilot && (Math.abs(aimYawAuto) > 0.05
                || (Double.isFinite(headAimCmdForHold) && Math.abs(headAimCmdForHold) > 0.05)
                || Math.abs(headAimErrForHold) > 2.0);
        if (headAimYawActiveForHold) {
            autoYawSuppressUntilMs = nowHoldMs + 400L;
        }
        double yawInput;
        if (MANUAL_INPUT_PRIORITY) {
            yawInput = com.helicopter.firecontrol.control.HeadAimDirector
                    .manualPriorityMix(manualYawInput, aimYawAuto);
        } else {
            yawInput = Math.max(-1.0, Math.min(1.0,
                    manualYawInput + aimYawAuto));
        }
        boolean autoYawManualActive = Math.abs(manualYawInput) > 0.05
                || Math.abs(aimYawAuto) > 0.05
                || (Double.isFinite(headAimCmdForHold) && Math.abs(headAimCmdForHold) > 0.05)
                || Math.abs(yawInput) > 0.05
                || Math.abs(headAimErrForHold) > 2.0
                || nowHoldMs < autoYawSuppressUntilMs;
        
        
        
        
        HandlingTuning.Snapshot autoYawTune = HandlingTuning.get();
        double autoYawRate = Double.NaN;
        double autoYawFf = 0.0;
        double autoYawPd = 0.0;
        double autoYawOut = 0.0;
        boolean autoYawIdle = false;
        if (autoYawTune.autoYawHold && !autoYawManualActive) {
            autoYawRate = currentBodyYawRateDegPerSec();
            double prevRate = Double.isFinite(lastAutoYawRateDegS) ? lastAutoYawRateDegS : autoYawRate;
            double coll01 = Double.isFinite(verticalShapedCollective) ? verticalShapedCollective : 0.0;
            autoYawIdle = coll01 <= 0.08;
            
            long tickNowAuto = level == null ? 0L : level.getGameTime();
            double dtAuto = 0.05;
            if (lastAutoYawTick != Long.MIN_VALUE && tickNowAuto > lastAutoYawTick) {
                dtAuto = (tickNowAuto - lastAutoYawTick) / 20.0;
                if (dtAuto < 0.02) {
                    dtAuto = 0.02;
                } else if (dtAuto > 0.2) {
                    prevRate = autoYawRate;   
                    dtAuto = 0.05;
                }
            }
            lastAutoYawTick = tickNowAuto;
            com.helicopter.firecontrol.control.AutoYawHold.Result hr =
                    com.helicopter.firecontrol.control.AutoYawHold.compute(
                            autoYawRate, prevRate, dtAuto, coll01,
                            autoYawTune.collectiveToYaw,
                            autoYawTune.autoYawHoldKp, autoYawTune.autoYawHoldKd,
                            autoYawTune.autoYawHoldMax, autoYawTune.autoYawHoldPdMax,
                            autoYawTune.autoYawHoldSign);
            autoYawFf = hr.ff();
            autoYawPd = hr.pd();
            autoYawOut = hr.out();
            lastAutoYawRateDegS = Double.isFinite(autoYawRate) ? autoYawRate : Double.NaN;
            yawInput = Math.max(-1.0, Math.min(1.0, yawInput + autoYawOut));
            
            String autoYawTailState = autoYawTailStateForLog();
            long nowAutoYaw = nowHoldMs;
            if (nowAutoYaw - lastAutoYawHoldLogMs >= 1000L) {
                lastAutoYawHoldLogMs = nowAutoYaw;
                HelicopterFireControl.LOGGER.info(
                        "[偏航保持] 怠速={} 总距={} yawRate={} yawRateTarget=0 yawFF={} yawPD={} yawOut={} 尾桨拓扑={} 手动={} 头瞄误差={} 头瞄指令={} 暂停剩余={}ms dt={}",
                        autoYawIdle ? "是" : "否",
                        String.format(java.util.Locale.ROOT, "%.2f", coll01),
                        Double.isFinite(autoYawRate) ? String.format(java.util.Locale.ROOT, "%.1f°/s", autoYawRate) : "NaN",
                        String.format(java.util.Locale.ROOT, "%+.3f", autoYawFf),
                        String.format(java.util.Locale.ROOT, "%+.3f", autoYawPd),
                        String.format(java.util.Locale.ROOT, "%+.3f", autoYawOut),
                        autoYawTailState,
                        autoYawManualActive ? "是" : "否",
                        String.format(java.util.Locale.ROOT, "%+.1f", headAimErrForHold),
                        String.format(java.util.Locale.ROOT, "%+.2f", headAimCmdForHold),
                        Math.max(0L, autoYawSuppressUntilMs - nowHoldMs),
                        String.format(java.util.Locale.ROOT, "%.2f", dtAuto));
            }
        } else {
            lastAutoYawRateDegS = Double.NaN;
            lastAutoYawTick = Long.MIN_VALUE;
            
            if (autoYawTune.autoYawHold && nowHoldMs - lastAutoYawHoldLogMs >= 1000L) {
                lastAutoYawHoldLogMs = nowHoldMs;
                double rateForLog = currentBodyYawRateDegPerSec();
                HelicopterFireControl.LOGGER.info(
                        "[偏航保持] 暂停 手动=是 总距={} yawRate={} yawRateTarget=0 yawOut=+0.000 尾桨拓扑={} 头瞄误差={} 头瞄指令={} 暂停剩余={}ms dt=0.05",
                        String.format(java.util.Locale.ROOT, "%.2f",
                                Double.isFinite(verticalShapedCollective) ? verticalShapedCollective : 0.0),
                        Double.isFinite(rateForLog) ? String.format(java.util.Locale.ROOT, "%.1f°/s", rateForLog) : "NaN",
                        autoYawTailStateForLog(),
                        String.format(java.util.Locale.ROOT, "%+.1f", headAimErrForHold),
                        String.format(java.util.Locale.ROOT, "%+.2f", headAimCmdForHold),
                        Math.max(0L, autoYawSuppressUntilMs - nowHoldMs));
            }
        }
        
        this.lastManualYawInput = manualYawInput;
        this.lastYawInputTotal = yawInput;
        boolean yawActive = com.helicopter.firecontrol.control.YawThrust.hasInput(yawInput);

            
            
            
            
            
            
            
            
            
            
            
            
            
            double[] noseForYaw = yawActive ? noseDirectionRaw() : null;
            double yawNoseX = noseForYaw != null ? noseForYaw[0] : 0.0;
            double yawNoseZ = noseForYaw != null ? noseForYaw[2] : -1.0;   

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            final boolean tailRotorAutoSign = HandlingTuning.get().tailRotorAutoSign;
            int tiltedRotorCount = 0;
            int meaningfulSideCount = 0;
            
            java.util.Map<BlockPos, Double> yawMomentArms = new java.util.HashMap<>();
            if (yawActive) {
                for (BindTarget t : bindings) {
                    if (t.kind() != BindTarget.Kind.PROPELLER_TILTED) {
                        continue;
                    }
                    var probeBe = level == null ? null : level.getBlockEntity(t.pos());
                    if (!HfcRotors.isOurRotor(probeBe)) {
                        continue;
                    }
                    tiltedRotorCount++;
                    double relX = t.pos().getX() - worldPosition.getX();
                    double relZ = t.pos().getZ() - worldPosition.getZ();
                    double side = com.helicopter.firecontrol.control.YawThrust
                            .sideFactor(yawNoseX, yawNoseZ, relX, relZ);
                    if (com.helicopter.firecontrol.control.YawThrust.hasMeaningfulSide(side)) {
                        meaningfulSideCount++;
                    }
                    
                    
                    var facing = t.facing();
                    try {
                        if (level != null) {
                            facing = BindTarget.readDirection(level.getBlockState(t.pos()));
                        }
                    } catch (Throwable ignored) {
                        
                    }
                    double thrustX = facing == null ? 0.0 : facing.getStepX();
                    double thrustZ = facing == null ? 0.0 : facing.getStepZ();
                    if (thrustX == 0.0 && thrustZ == 0.0) {
                        
                        thrustX = side >= 0.0 ? 1.0 : -1.0;
                        thrustZ = 0.0;
                    }
                    yawMomentArms.put(t.pos(), com.helicopter.firecontrol.control.YawThrust
                            .yawMomentArm(relX, relZ, thrustX, thrustZ));
                }
            }
            
            boolean singleRotorMode = tiltedRotorCount <= 1 || meaningfulSideCount <= 1;

            
            java.util.List<Double> yawLogArms = new java.util.ArrayList<>();
            java.util.List<Double> yawLogCoeffs = new java.util.ArrayList<>();

            int pushed = 0;
            int rotorBindings = 0;
            int lateralIdle = 0;
            String notRotorReason = null;
            for (BindTarget t : bindings) {
                if (!isRotorKind(t.kind())) {
                    continue;
                }
                rotorBindings++;
                try {
                    var be = level == null ? null : level.getBlockEntity(t.pos());
                    if (!HfcRotors.isOurRotor(be)) {
                        if (notRotorReason == null) {
                            
                            
                            notRotorReason = t.pos() + " 的方块实体 = "
                                    + (be == null ? "null(区块未加载?)" : be.getClass().getName())
                                    + "，不是我们的螺旋桨";
                        }
                        continue;
                    }

                    if (t.kind() == BindTarget.Kind.PROPELLER_TILTED) {
                        
                        
                        double current = lateralCoeffs.getOrDefault(t.pos(), 0.0);

                        
                        
                        
                        
                        
                        
                        
                        
                        
                        double yawCoeff = 0.0;
                        double yawArm = 0.0;
                        if (yawActive) {
                            yawArm = yawMomentArms.getOrDefault(t.pos(), 0.0);
                            if (singleRotorMode) {
                                
                                
                                
                                yawCoeff = com.helicopter.firecontrol.control.YawThrust
                                        .normalizedCoeff(yawInput, tiltedRotorCount);
                            } else if (tailRotorAutoSign) {
                                
                                
                                
                                yawCoeff = com.helicopter.firecontrol.control.YawThrust
                                        .autoSignedCoeff(yawInput, yawArm, tiltedRotorCount);
                            } else if (Math.abs(yawArm)
                                    >= com.helicopter.firecontrol.control.YawThrust
                                            .MOMENT_ARM_DEADZONE) {
                                
                                
                                
                                yawCoeff = com.helicopter.firecontrol.control.YawThrust
                                        .normalizedCoeff(yawInput, tiltedRotorCount);
                            }
                        }
                        yawLogArms.add(yawArm);
                        yawLogCoeffs.add(yawCoeff);
                        double sideTarget = com.helicopter.firecontrol.control.YawThrust
                                .combineWithStrafe(0.0, yawCoeff);   

                        double nextCoeff = com.helicopter.firecontrol.control.LateralThrust
                                .approach(current, sideTarget, 0.05);
                        lateralCoeffs.put(t.pos(), nextCoeff);
                        if (com.helicopter.firecontrol.control.LateralThrust.isIdle(nextCoeff)) {
                            lateralIdle++;
                        }
                        com.helicopter.firecontrol.block.HfcRotors.ensureBound(be, controllerId);
                        com.helicopter.firecontrol.block.RotorSpeedControl
                                .applySigned(be, nextCoeff, controllerId);
                        pushed++;
                    } else {
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        
                        HfcRotors.push(be, controllerId, shaped);
                        pushed++;
                    }
                } catch (Throwable ex) {
                    if (notRotorReason == null) {
                        notRotorReason = t.pos() + " 取方块实体抛异常: " + ex.getClass().getSimpleName();
                    }
                }
            }

            
            
            
            
            
            if (!yawActive) {
                
                if (!yawSignLatches.isEmpty()) {
                    yawSignLatches.clear();
                }
            } else if (!yawLogCoeffs.isEmpty()) {
                long nowMs = System.currentTimeMillis();
                if (nowMs - lastYawLogMs >= 1000L) {
                    lastYawLogMs = nowMs;
                    int n = Math.min(yawLogArms.size(), yawLogCoeffs.size());
                    double[] arms = new double[n];
                    double[] coeffs = new double[n];
                    for (int i = 0; i < n; i++) {
                        arms[i] = yawLogArms.get(i);
                        coeffs[i] = yawLogCoeffs.get(i);
                    }
                    double net = com.helicopter.firecontrol.control.YawThrust
                            .netTorque(coeffs, arms);
                    double absSum = com.helicopter.firecontrol.control.YawThrust
                            .absTorqueSum(coeffs, arms);
                    StringBuilder signText = new StringBuilder();
                    StringBuilder armText = new StringBuilder();
                    if (singleRotorMode) {
                        
                        signText.append("无(单桨)");
                    } else {
                        for (int i = 0; i < n; i++) {
                            if (signText.length() > 0) {
                                signText.append(',');
                            }
                            
                            signText.append(String.format(java.util.Locale.ROOT, "%+d",
                                    (int) Math.signum(coeffs[i])));
                        }
                    }
                    for (int i = 0; i < n; i++) {
                        if (armText.length() > 0) {
                            armText.append(',');
                        }
                        armText.append(String.format(java.util.Locale.ROOT, "%+.2f", arms[i]));
                    }
                    String coeffText = n == 0 ? "0.00"
                            : String.format(java.util.Locale.ROOT, "%.2f", coeffs[0]);
                    HelicopterFireControl.LOGGER.info(
                            "[偏航] 尾桨数={} 模式={} 每桨 m={} 符号={} 系数={} 净力矩={} 输入={} 有效侧={} 自动定向={}",
                            tiltedRotorCount,
                            singleRotorMode ? "单桨" : "力偶",
                            armText,
                            signText,
                            coeffText,
                            String.format(java.util.Locale.ROOT, "%.2f", net),
                            String.format(java.util.Locale.ROOT, "%.2f", yawInput),
                            meaningfulSideCount,
                            tailRotorAutoSign ? "是" : "否");
                    if (!singleRotorMode && com.helicopter.firecontrol.control.YawThrust
                            .isSymmetricCancellation(tiltedRotorCount, net, absSum)) {
                        
                        
                        
                        HelicopterFireControl.LOGGER.info(
                                "[偏航] 对称尾桨互消：尾桨数={} 每桨 m={} 符号={} 净力矩≈0"
                                        + "（各桨力矩互相抵消）。自动定向={}：true 时已按力臂定向、"
                                        + "无需改安装朝向（若仍互消，检查各桨力臂是否≈0）；"
                                        + "false 时两片桨按安装朝向分配，对称反装本来就互消 —— "
                                        + "把 tailRotorAutoSign 设为 true 即可协同。",
                                tiltedRotorCount, armText, signText,
                                tailRotorAutoSign ? "是" : "否");
                    }
                }
            }

            
            
            
            
            
            
            
            
            
            boolean changed = Math.abs(shaped - lastLoggedThrottle) >= 0.05;
            boolean shouldReportStatus = (++diagCounter % 100) == 0;   

            if (changed || shouldReportStatus) {
                if (changed) {
                    lastLoggedThrottle = shaped;
                }
                HelicopterFireControl.LOGGER.info(
                        "[火控] 总距 -> {}%（目标 {}% / {}） 输入={} 桨绑定={} 已推送={} 侧推停={} @ {}",
                        Math.round(shaped * 100.0),
                        Math.round(next * 100.0),
                        isPilot ? "驾驶中" : "无人·保持",
                        String.format(java.util.Locale.ROOT, "%.0f", verticalInput),
                        rotorBindings,
                        pushed,
                        lateralIdle,
                        worldPosition);
                
                if (notRotorReason != null) {
                    HelicopterFireControl.LOGGER.warn(
                            "[火控] ★ 转速控制未生效：{}。"
                                    + "请改用「螺旋桨轴承（火控）」或「陀螺仪螺旋桨轴承（火控）」这两个方块。",
                            notRotorReason);
                }
            }
        } catch (Throwable t) {
            
            HelicopterFireControl.LOGGER.debug("[火控] 总距更新失败（本 tick 跳过）", t);
        }
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    














    private double applyVerticalSpeedCap(double collective,
                                        @Nullable net.minecraft.world.entity.player.Player pilot,
                                        boolean isPilot) {
        verticalCapPressThisTick = 0.0;
        verticalCapRawCollectiveThisTick = collective;
        
        
        
        
        
        if (ENABLE_VERTICAL_SPEED_LOOP) {
            verticalCapEnvelopeVy = Double.NaN;
            verticalCapSlewedCollective = Double.NaN;
            return collective;
        }
        if (!Double.isFinite(collective)) {
            verticalCapEnvelopeVy = Double.NaN;
            return collective;
        }
        try {
            final HandlingTuning.Snapshot tune = HandlingTuning.get();
            if (!tune.enableVerticalCap) {
                verticalCapEnvelopeVy = Double.NaN;   
                verticalCapSlewedCollective = Double.NaN;
                return collective;
            }
            final double vy = sampleVerticalVelocityMps(pilot, isPilot);
            if (!Double.isFinite(vy) || !isPilot) {
                verticalCapEnvelopeVy = Double.NaN;   
                verticalCapSlewedCollective = Double.NaN;
                return collective;
            }
            
            
            
            
            final boolean useTwDerived = tune.enableTwDerivedVertical;
            final double accelLimit = useTwDerived && Double.isFinite(twDerivedAccelLimitMps2)
                    ? twDerivedAccelLimitMps2 : tune.verticalAccelLimitMps2;
            
            
            final double priorityScale = attitudePriorityScaleTick;
            final double capUp = (useTwDerived && Double.isFinite(twDerivedCapUpMps)
                    ? twDerivedCapUpMps : tune.verticalCapUpMps) * priorityScale;
            final double capDown = (useTwDerived && Double.isFinite(twDerivedCapDownMps)
                    ? twDerivedCapDownMps : tune.verticalCapDownMps) * priorityScale;
            final double envelope = HandlingTuning.verticalCapEnvelope(
                    verticalCapEnvelopeVy, vy, VERTICAL_TICK_SECONDS,
                    accelLimit, capUp, capDown);
            verticalCapEnvelopeVy = envelope;

            final double maxP = com.helicopter.firecontrol.control.PowerLimitAccess.maxPercent();
            
            
            
            
            
            final double rawPress = HandlingTuning.verticalCapPressEnvelope(
                    vy, envelope, tune.verticalCapSoftness);
            double targetCapped;
            if (rawPress <= 0.0) {
                targetCapped = collective;
            } else {
                double out = vy >= 0.0
                        ? collective * (1.0 - rawPress)
                        : collective * (1.0 + rawPress);
                double hi = Double.isFinite(maxP) ? Math.max(0.0, maxP) : 1.0;
                targetCapped = Double.isFinite(out) ? Math.min(hi, Math.max(0.0, out)) : collective;
            }
            if (!Double.isFinite(targetCapped)) {
                return collective;
            }
            if (!Double.isFinite(verticalCapSlewedCollective)) {
                verticalCapSlewedCollective = collective;   
            }
            final double step = VERTICAL_CAP_COLLECTIVE_SLEW_PER_SEC * VERTICAL_TICK_SECONDS;
            double capped = verticalCapSlewedCollective;
            if (targetCapped > capped) {
                capped = Math.min(targetCapped, capped + step);
            } else {
                capped = Math.max(targetCapped, capped - step);
            }
            verticalCapSlewedCollective = capped;
            verticalCapPressThisTick = rawPress;
            if (rawPress > 0.0 && Math.abs(targetCapped - collective) > 1.0e-6) {
                
                logVerticalCap(tune, vy, capped, accelLimit, envelope, capUp, capDown);
            }
            return capped;
        } catch (Throwable t) {
            
            verticalCapPressThisTick = 0.0;
            verticalCapEnvelopeVy = Double.NaN;
            verticalCapSlewedCollective = Double.NaN;
            return collective;
        }
    }

    













    private double sampleVerticalVelocityMps(
            @Nullable net.minecraft.world.entity.player.Player pilot, boolean isPilot) {
        if (!isPilot || pilot == null) {
            return Double.NaN;
        }
        try {
            ServerSubLevel sub = lastSubLevel;
            if (sub != null && sub.latestLinearVelocity != null
                    && Double.isFinite(sub.latestLinearVelocity.y)) {
                return sub.latestLinearVelocity.y;
            }
        } catch (Throwable t) {
            
        }
        return Double.isFinite(verticalSinkFiltered) ? verticalSinkFiltered : Double.NaN;
    }

    



    private double applyEnvelopeVertical(double shapedCmd, @Nullable Player pilot, boolean isPilot) {
        try {
            
            try {
                boolean wtOn = HandlingTuning.get().enableWtProfile;
                int wtSt = wtOn ? 1 : 0;
                if (wtSt != wtProfileLoggedState) {
                    wtProfileLoggedState = wtSt;
                    if (wtOn) {
                        HelicopterFireControl.LOGGER.info(
                                "[WT] profile=Mi-24V 启用：下降限随水平速度 −2→−4 m/s（vh≤11.1→2.0、≥22.2→4.0；NaN→2.0）；头瞄 YAW/PITCH RateMax 55/50°/s；包线 16°/20°/s/22→25/爬升+3/实测 T/W 不变（enableWtProfile=true）");
                    } else {
                        HelicopterFireControl.LOGGER.info("[WT] profile 关闭（enableWtProfile=false；逐值保持 R12 行为）");
                    }
                }
            } catch (Throwable ignored) {
            }
            double vy = sampleVerticalVelocityMps(pilot, isPilot);
            
            envVertActive = false;
            envVertVy = vy;
            envVertExcess = 0.0;
            envVertRequestedCorr = 0.0;
            envVertRequestedColl = Double.isFinite(shapedCmd) ? shapedCmd : 0.0;
            if (!isPilot || !Double.isFinite(vy) || !Double.isFinite(shapedCmd)) {
                envVertPrevVy = Double.NaN;
                envVertLastTick = Long.MIN_VALUE;
                envVertCorr = 0.0;
                return shapedCmd;
            }
            
            double descLimit = com.helicopter.firecontrol.control.EnvelopeLimiter.MAX_DESCENT_MPS;
            try {
                if (HandlingTuning.get().enableWtProfile) {
                    double vhForDesc = sampleHorizontalSpeedMps();
                    descLimit = com.helicopter.firecontrol.control.EnvelopeLimiter.descentLimitForHorSpeed(vhForDesc);
                }
            } catch (Throwable ignored) {
                descLimit = com.helicopter.firecontrol.control.EnvelopeLimiter.MAX_DESCENT_MPS;
            }
            if (!Double.isFinite(descLimit)) {
                descLimit = com.helicopter.firecontrol.control.EnvelopeLimiter.MAX_DESCENT_MPS;
            }
            envVertDescentLimit = descLimit;
            
            long tickNowEnv = level == null ? 0L : level.getGameTime();
            double dtEnv = 0.05;
            double prevVyForEnv = envVertPrevVy;
            if (envVertLastTick != Long.MIN_VALUE && tickNowEnv > envVertLastTick) {
                dtEnv = (tickNowEnv - envVertLastTick) / 20.0;
                if (!(dtEnv >= 0.02 && dtEnv <= 0.2)) {
                    prevVyForEnv = Double.NaN;   
                    dtEnv = 0.05;
                }
            }
            envVertLastTick = tickNowEnv;
            com.helicopter.firecontrol.control.EnvelopeLimiter.Vertical vr =
                    com.helicopter.firecontrol.control.EnvelopeLimiter.stepVertical(
                            shapedCmd, vy, envVertCorr, descLimit, prevVyForEnv, dtEnv);
            envVertPrevVy = vy;
            envVertCorr = vr.corr;   
            envVertActive = vr.active;
            envVertVy = vr.vy;
            envVertExcess = vr.excess;
            envVertRequestedCorr = vr.corr;
            envVertRequestedColl = vr.collective;
            return vr.collective;
        } catch (Throwable t) {
            envVertCorr = 0.0;
            envVertPrevVy = Double.NaN;
            envVertLastTick = Long.MIN_VALUE;
            envVertActive = false;
            envVertVy = Double.NaN;
            envVertExcess = 0.0;
            envVertRequestedCorr = 0.0;
            envVertRequestedColl = shapedCmd;
            return shapedCmd;   
        }
    }

    









    private double enforceHardBudgetAfterEnvelope(double envOut, boolean isPilot) {
        double out = envOut;
        boolean unverified = false;
        try {
            if (!Double.isFinite(out)) {
                return envOut;
            }
            final HandlingTuning.Snapshot tune = HandlingTuning.get();
            final double maxP = com.helicopter.firecontrol.control.PowerLimitAccess.maxPercent();
            final double hi = (Double.isFinite(maxP) && maxP > 0.0) ? Math.max(0.0, maxP) : 1.0;

            
            if (tune.enableWeightThrustCap) {
                if (!Double.isFinite(weightCapWeightN) || !Double.isFinite(weightCapFullThrustN)
                        || !Double.isFinite(weightCapTwrMax) || weightCapWeightN <= 1.0e-9
                        || weightCapTwrMax <= 0.0) {
                    unverified = true;
                } else {
                    final double twrMeasured = weightCapFullThrustN / weightCapWeightN;
                    final double scale = HandlingTuning.weightThrustScale(out, twrMeasured, weightCapTwrMax, true);
                    if (Double.isFinite(scale) && scale < 1.0) {
                        double capped = out * scale;
                        capped = Math.min(hi, Math.max(0.0, capped));
                        if (Double.isFinite(capped)) {
                            out = Math.min(out, capped);   
                        }
                    }
                }
            }
            
            if (tune.enableCollectiveCeiling) {
                if (!Double.isFinite(twEffectiveLast) || !Double.isFinite(thrustBudgetCeiling)
                        || !Double.isFinite(thrustBudgetScaleTick)) {
                    unverified = true;
                } else {
                    double capped = HandlingTuning.thrustBudgetCollective(out, thrustBudgetScaleTick, hi);
                    if (Double.isFinite(capped)) {
                        out = Math.min(out, Math.max(0.0, capped));   
                    } else {
                        unverified = true;
                    }
                }
            }
            envVertBudgetUnverified = unverified;
            return out;
        } catch (Throwable t) {
            envVertBudgetUnverified = true;
            return envOut;
        }
    }

    
    private void resetEnvelopeTiltState() {
        this.envTiltPitchPrev = 0.0;
        this.envTiltRollPrev = 0.0;
    }

    



    private double[] applyEnvelopeTilt(double pitchTilt, double rollTilt, double nx, double nz) {
        try {
            double vx = Double.NaN, vz = Double.NaN;
            ServerSubLevel sub = lastSubLevel;
            if (sub != null && sub.latestLinearVelocity != null) {
                vx = sub.latestLinearVelocity.x;
                vz = sub.latestLinearVelocity.z;
            }
            com.helicopter.firecontrol.control.EnvelopeLimiter.Tilt tl =
                    com.helicopter.firecontrol.control.EnvelopeLimiter.stepTilt(
                            pitchTilt, rollTilt, nx, nz, vx, vz,
                            envTiltPitchPrev, envTiltRollPrev, ATTITUDE_SMOOTH_DT_SECONDS);
            envTiltPitchPrev = tl.pitch;
            envTiltRollPrev = tl.roll;
            if (tl.active) {
                long now = System.currentTimeMillis();
                if (now - lastEnvTiltLogMs >= 1000L) {
                    lastEnvTiltLogMs = now;
                    HelicopterFireControl.LOGGER.info(
                            "[包线拦截] 倾角 俯{}°→{}° 滚{}°→{}° 水平速度={}m/s α={} 幅值钳={} 斜率钳={} 上限=俯下{}°/上{}°/滚{}° 速度包线={}~{}m/s",
                            String.format(java.util.Locale.ROOT, "%.1f", pitchTilt),
                            String.format(java.util.Locale.ROOT, "%.1f", tl.pitch),
                            String.format(java.util.Locale.ROOT, "%.1f", rollTilt),
                            String.format(java.util.Locale.ROOT, "%.1f", tl.roll),
                            String.format(java.util.Locale.ROOT, "%.1f", tl.vh),
                            String.format(java.util.Locale.ROOT, "%.2f", tl.alpha),
                            tl.clamped ? "是" : "否",
                            tl.slewLimited ? "是" : "否",
                            String.format(java.util.Locale.ROOT, "%.1f",
                                    com.helicopter.firecontrol.control.EnvelopeLimiter.PITCH_DOWN_MAX_DEG),
                            String.format(java.util.Locale.ROOT, "%.1f",
                                    com.helicopter.firecontrol.control.EnvelopeLimiter.PITCH_UP_MAX_DEG),
                            String.format(java.util.Locale.ROOT, "%.1f",
                                    com.helicopter.firecontrol.control.EnvelopeLimiter.ROLL_MAX_DEG),
                            String.format(java.util.Locale.ROOT, "%.1f",
                                    com.helicopter.firecontrol.control.EnvelopeLimiter.HORIZ_MAX_MPS),
                            String.format(java.util.Locale.ROOT, "%.1f",
                                    com.helicopter.firecontrol.control.EnvelopeLimiter.HORIZ_MAX_MPS
                                            + com.helicopter.firecontrol.control.EnvelopeLimiter.HORIZ_MARGIN_MPS));
                }
            }
            return new double[]{tl.pitch, tl.roll};
        } catch (Throwable t) {
            
            resetEnvelopeTiltState();
            return new double[]{pitchTilt, rollTilt};   
        }
    }

    





    private void logVerticalCap(HandlingTuning.Snapshot tune, double vy, double capped,
                                double accelLimit, double envelope,
                                double capUp, double capDown) {
        long now = System.currentTimeMillis();
        if (now - lastVerticalCapLogMs < 1000L) {
            return;
        }
        lastVerticalCapLogMs = now;
        HelicopterFireControl.LOGGER.info(
                "[垂直] vy={}m/s 目标={} 加速度={}m/s² 上限=+{}/−{} 回压={}% 总距={}%→{}%",
                String.format(java.util.Locale.ROOT, "%.2f", vy),
                String.format(java.util.Locale.ROOT, "%+.2f", envelope),
                String.format(java.util.Locale.ROOT, "%.2f", accelLimit),
                String.format(java.util.Locale.ROOT, "%.2f", capUp),
                String.format(java.util.Locale.ROOT, "%.2f", capDown),
                Math.round(verticalCapPressThisTick * 100.0),
                Math.round(verticalCapRawCollectiveThisTick * 100.0),
                Math.round(capped * 100.0));
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    private static final int WEIGHT_CAP_SAMPLE_INTERVAL_TICKS = 10;

    
    private static final double WEIGHT_CAP_GRAVITY_FALLBACK = 11.0;

    
    private static final int WEIGHT_CAP_STALE_LIMIT_TICKS = 100;

    
    private static final double WEIGHT_CAP_MIN_P_ACTUAL = 0.02;

    
    private static final long WEIGHT_CAP_WARN_INTERVAL_MS = 10000L;

    
    private long weightCapNextSampleTick = Long.MIN_VALUE;

    
    private int weightCapStaleTicks = 0;

    
    private double weightCapMassKg = Double.NaN;

    
    private double weightCapWeightN = Double.NaN;

    
    private double weightCapFullThrustN = Double.NaN;

    
    private boolean weightCapLocked = false;
    private double weightCapLockCandidate = Double.NaN;
    private int weightCapLockStable = 0;

    








    private final double[] thrustMidBuf = new double[3];
    private int thrustMidCount = 0;
    private int thrustMidNext = 0;

    
    private void midFilterPush(double value) {
        if (!Double.isFinite(value) || value <= 0.0) {
            return;
        }
        thrustMidBuf[thrustMidNext] = value;
        thrustMidNext = (thrustMidNext + 1) % 3;
        if (thrustMidCount < 3) {
            thrustMidCount++;
        }
    }

    
    private double midFilterMedian() {
        if (thrustMidCount == 0) {
            return Double.NaN;
        }
        if (thrustMidCount == 1) {
            return thrustMidBuf[0];
        }
        if (thrustMidCount == 2) {
            return 0.5 * (thrustMidBuf[0] + thrustMidBuf[1]);
        }
        double a = thrustMidBuf[0];
        double b = thrustMidBuf[1];
        double c = thrustMidBuf[2];
        
        return a + b + c - Math.min(a, Math.min(b, c)) - Math.max(a, Math.max(b, c));
    }

    
    private double weightCapTwrMax = Double.NaN;

    
    private String weightCapSource = "回退";

    
    private double weightCapScaleThisTick = 1.0;

    
    private double weightCapThrustBeforeN = Double.NaN;

    
    private long lastWeightCapLogMs = 0L;

    
    private long lastWeightCapWarnMs = 0L;

    








    private void refreshWeightCapMeasurement(boolean active) {
        if (level == null) {
            return;
        }
        if (!active) {
            weightCapStaleTicks = 0;      
            return;
        }
        long now = level.getGameTime();
        if (weightCapNextSampleTick != Long.MIN_VALUE && now < weightCapNextSampleTick) {
            return;
        }
        weightCapNextSampleTick = now + WEIGHT_CAP_SAMPLE_INTERVAL_TICKS;
        try {
            ServerSubLevel sl = lastSubLevel;

            
            double mass = currentMassKg(sl);
            double g = gravityMagnitude(null);      
            if (!Double.isFinite(g) || g <= 1.0e-6) {
                g = WEIGHT_CAP_GRAVITY_FALLBACK;
            }
            double weight = (Double.isFinite(mass) && mass > 1.0e-6) ? mass * g : Double.NaN;

            
            double total = totalScaledThrustN();
            double pActual = liftAuthorityOrNaN();
            double fullThrust = Double.NaN;
            
            
            
            
            if (Double.isFinite(total) && total > 1.0e-6
                    && Double.isFinite(pActual) && pActual >= 0.5) {
                fullThrust = total / pActual;
                if (!Double.isFinite(fullThrust) || fullThrust <= 1.0e-6) {
                    fullThrust = Double.NaN;
                }
            }

            
            HandlingTuning.Snapshot tune = HandlingTuning.get();
            java.util.UUID subId = null;
            try {
                if (sl != null) {
                    subId = sl.getUniqueId();
                }
            } catch (Throwable ignored) {
                
            }
            double twrMax = HandlingTuning.effectiveThrustToWeightMax(subId, tune.thrustToWeightMax);
            boolean perAircraft = HandlingTuning.hasAircraftThrustToWeightMax(subId);

            
            
            
            
            boolean sampleFinite = Double.isFinite(weight) && Double.isFinite(fullThrust)
                    && weight > 0.0 && fullThrust > 0.0;
            if (sampleFinite) {
                weightCapMassKg = mass;
                weightCapWeightN = weight;
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                boolean accept = true;
                
                if (Double.isFinite(weight) && weight > 1.0e-6) {
                    double twrSample = fullThrust / weight;
                    if (!(twrSample >= 1.2 && twrSample <= 20.0)) {
                        accept = false;
                    }
                }
                double curMed = midFilterMedian();
                if (accept && Double.isFinite(curMed) && curMed > 1.0e-6) {
                    double ratio = fullThrust / curMed;
                    if (ratio < 0.5 || ratio > 2.0) {
                        accept = false;
                    }
                }
                
                
                
                
                
                if (accept && Double.isFinite(pActual) && pActual >= 0.9) {
                    if (!weightCapLocked) {
                        if (Double.isFinite(weightCapLockCandidate)
                                && weightCapLockCandidate > 1.0e-6
                                && Math.abs(fullThrust / weightCapLockCandidate - 1.0) <= 0.15) {
                            weightCapLockStable++;
                        } else {
                            weightCapLockCandidate = fullThrust;
                            weightCapLockStable = 1;
                        }
                        if (weightCapLockStable >= 3) {
                            weightCapFullThrustN = weightCapLockCandidate;
                            weightCapLocked = true;
                        }
                    }
                }
                if (!weightCapLocked && accept) {
                    
                    midFilterPush(fullThrust);
                    weightCapFullThrustN = midFilterMedian();
                }
                weightCapTwrMax = twrMax;
                weightCapStaleTicks = 0;
                weightCapSource = perAircraft ? "per-aircraft" : "实测";
                
                deriveTwHandling(tune, twrMax);
            } else {
                weightCapStaleTicks += WEIGHT_CAP_SAMPLE_INTERVAL_TICKS;
                if (weightCapStaleTicks >= WEIGHT_CAP_STALE_LIMIT_TICKS) {
                    
                    weightCapMassKg = Double.NaN;
                    weightCapWeightN = Double.NaN;
                    weightCapFullThrustN = Double.NaN;
                    weightCapTwrMax = Double.NaN;
                    weightCapSource = "回退";
                    
                    twDerivedAccelLimitMps2 = Double.NaN;
                    twDerivedCapUpMps = Double.NaN;
                    twDerivedCapDownMps = Double.NaN;
                    twMeasuredRaw = Double.NaN;
                    twEffectiveLast = Double.NaN;
                    twAgilityLast = 1.0;
                    weightCapLocked = false;
                    weightCapLockCandidate = Double.NaN;
                    weightCapLockStable = 0;
                    warnWeightCapFallback();
                }
            }
        } catch (Throwable t) {
            weightCapStaleTicks += WEIGHT_CAP_SAMPLE_INTERVAL_TICKS;
        }
    }

    









    private double applyWeightThrustCap(double collective) {
        weightCapScaleThisTick = 1.0;
        weightCapThrustBeforeN = Double.NaN;
        if (!Double.isFinite(collective)) {
            return collective;
        }
        try {
            final boolean active = collective > 0.02;
            refreshWeightCapMeasurement(active);
            final HandlingTuning.Snapshot tune = HandlingTuning.get();
            if (!tune.enableWeightThrustCap) {
                return collective;          
            }
            if (!Double.isFinite(weightCapWeightN) || !Double.isFinite(weightCapFullThrustN)
                    || !Double.isFinite(weightCapTwrMax)) {
                if (active) {
                    warnWeightCapFallback();    
                }
                return collective;
            }
            final double twrMeasured = weightCapFullThrustN / weightCapWeightN;
            final double scale = HandlingTuning.weightThrustScale(
                    collective, twrMeasured, weightCapTwrMax, true);
            weightCapScaleThisTick = scale;
            weightCapThrustBeforeN = weightCapFullThrustN * collective;
            if (scale >= 1.0) {
                return collective;          
            }
            double out = collective * scale;
            double maxP = com.helicopter.firecontrol.control.PowerLimitAccess.maxPercent();
            double hi = Double.isFinite(maxP) ? Math.max(0.0, maxP) : 1.0;
            out = Math.min(hi, Math.max(0.0, out));
            if (!Double.isFinite(out)) {
                weightCapScaleThisTick = 1.0;
                return collective;
            }
            
            verticalShapedCollective = out;
            logWeightCap(collective, out);
            return out;
        } catch (Throwable t) {
            
            weightCapScaleThisTick = 1.0;
            return collective;
        }
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    












    private void updateAttitudePriority(boolean isPilot) {
        attitudePriorityErrDeg = Double.NaN;
        attitudePriorityScaleTick = 1.0;
        try {
            final HandlingTuning.Snapshot tune = HandlingTuning.get();
            if (!isPilot || !tune.enableAttitudePriority) {
                attitudePriorityActiveTick = false;
                return;
            }
            final double err = com.helicopter.firecontrol.control.TiltLead.angleDeg(
                    currentBodyUpVector(), lastDesiredAttitudeUp);
            attitudePriorityErrDeg = err;
            
            
            boolean bigTilt = err >= 60.0;
            attitudePriorityActiveTick = !bigTilt && HandlingTuning.attitudePriorityActive(
                    attitudePriorityActiveTick, err, true,
                    tune.attitudePriorityEnterDeg, tune.attitudePriorityExitDeg);
            attitudePriorityScaleTick = HandlingTuning.attitudePriorityScale(
                    attitudePriorityActiveTick, true, tune.attitudePriorityScale);
        } catch (Throwable t) {
            
            attitudePriorityErrDeg = Double.NaN;
            attitudePriorityActiveTick = false;
            attitudePriorityScaleTick = 1.0;
        }
    }

    



















    private double applyThrustBudgetCeiling(double collective, boolean isPilot) {
        thrustBudgetAmax = Double.NaN;
        thrustBudgetHover = Double.NaN;
        thrustBudgetCeiling = Double.NaN;
        thrustBudgetScaleTick = 1.0;
        thrustBudgetFinalCollective = collective;
        thrustBudgetGiveWay = "否";
        if (!Double.isFinite(collective)) {
            return collective;
        }
        try {
            final HandlingTuning.Snapshot tune = HandlingTuning.get();
            if (!tune.enableCollectiveCeiling) {
                return collective;              
            }
            
            if (!Double.isFinite(twEffectiveLast)) {
                return collective;
            }
            double g = gravityMagnitude(null);
            if (!Double.isFinite(g) || g <= 1.0e-6) {
                g = WEIGHT_CAP_GRAVITY_FALLBACK;
            }
            final double hover = holdCollective01();          
            final double aMax = HandlingTuning.thrustBudgetMaxAccel(twEffectiveLast, g);
            final double ceiling = HandlingTuning.collectiveCeiling(hover, aMax, g);
            final double scale = HandlingTuning.thrustBudgetScale(
                    ceiling, true, tune.collectiveCeilingScale,
                    attitudePriorityActiveTick, tune.enableAttitudePriority,
                    tune.attitudePriorityScale);
            final double maxP = com.helicopter.firecontrol.control.PowerLimitAccess.maxPercent();
            final double out = HandlingTuning.thrustBudgetCollective(collective, scale, maxP);
            if (!Double.isFinite(out)) {
                return collective;
            }

            thrustBudgetAmax = aMax;
            thrustBudgetHover = hover;
            thrustBudgetCeiling = ceiling;
            thrustBudgetScaleTick = scale;
            thrustBudgetFinalCollective = out;
            thrustBudgetGiveWay = (tune.enableAttitudePriority && attitudePriorityActiveTick)
                    ? "是" : "否";
            
            if (out < collective - 1.0e-9) {
                verticalShapedCollective = out;
            }
            if (isPilot) {
                logThrustBudget(collective, out);
            }
            return out;
        } catch (Throwable t) {
            
            thrustBudgetScaleTick = 1.0;
            thrustBudgetFinalCollective = collective;
            return collective;
        }
    }

    




    private void logThrustBudget(double before, double after) {
        long now = System.currentTimeMillis();
        if (now - lastThrustBudgetLogMs < 1000L) {
            return;
        }
        lastThrustBudgetLogMs = now;
        HelicopterFireControl.LOGGER.info(
                "[推力预算] tw_eff={} a_max={}m/s² 悬停总距={}% 天花板={}% 姿态误差={}° 让步={} "
                        + "最终总距={}%→{}%（缩放={}）",
                fmtTwr(twEffectiveLast, "%.2f"),
                fmtTwr(thrustBudgetAmax, "%.2f"),
                fmtTwr(thrustBudgetHover * 100.0, "%.0f"),
                fmtTwr(thrustBudgetCeiling * 100.0, "%.0f"),
                fmtTwr(attitudePriorityErrDeg, "%.1f"),
                thrustBudgetGiveWay,
                Math.round(before * 100.0),
                Math.round(after * 100.0),
                fmtTwr(thrustBudgetScaleTick, "%.3f"));
    }

    
    
    
    
    
    
    
    
    
    

    






    private void deriveTwHandling(HandlingTuning.Snapshot tune, double twrMax) {
        if (!Double.isFinite(weightCapWeightN) || !Double.isFinite(weightCapFullThrustN)
                || weightCapWeightN <= 1.0e-9) {
            return;
        }
        try {
            final double g = gravityMagnitude(null);
            final double gUsed = (Double.isFinite(g) && g > 1.0e-6) ? g : WEIGHT_CAP_GRAVITY_FALLBACK;
            final double twRaw = weightCapFullThrustN / weightCapWeightN;
            final double twEff = HandlingTuning.twEffective(twRaw, twrMax);
            final double accel = HandlingTuning.twDerivedVerticalAccelLimit(
                    twEff, gUsed, tune.twAccelScale);
            final double capUp = HandlingTuning.twDerivedVerticalCapUp(
                    accel, tune.twClimbRefHeightM);
            final double capDown = HandlingTuning.twDerivedVerticalCapDown(capUp);
            final double agility = HandlingTuning.twAgilityScale(twEff, tune.twAgilityExponent);

            twMeasuredRaw = twRaw;
            twEffectiveLast = twEff;
            twDerivedAccelLimitMps2 = accel;
            twDerivedCapUpMps = capUp;
            twDerivedCapDownMps = capDown;
            twAgilityLast = agility;

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            double aimYawRate = tune.headAimYawRateMaxDegPerSec;
            double aimPitchRate = tune.headAimPitchRateMaxDegPerSec;
            if (tune.enableWtProfile) {
                try {
                    com.helicopter.firecontrol.control.WtHeliProfile wp =
                            com.helicopter.firecontrol.control.WtHeliProfile.defaultProfile();
                    aimYawRate = com.helicopter.firecontrol.control.WtHeliProfile.fallbackOr(wp.rateMaxDps[2], aimYawRate);
                    aimPitchRate = com.helicopter.firecontrol.control.WtHeliProfile.fallbackOr(wp.rateMaxDps[1], aimPitchRate);
                } catch (Throwable ignored) {
                }
            }
            com.helicopter.firecontrol.control.HeadAimDirector.YAW_RATE_MAX_DEG_PER_SEC = aimYawRate;
            com.helicopter.firecontrol.control.HeadAimDirector.PITCH_RATE_MAX_DEG_PER_SEC = aimPitchRate;
            com.helicopter.firecontrol.control.HeadAimDirector.BODY_YAW_RATE_MAX_DEG_PER_SEC =
                    tune.headAimBodyYawRateMaxDegPerSec;

            logTwDerived(gUsed);
        } catch (Throwable t) {
            
        }
    }

    



    private void logTwDerived(double gravityUsed) {
        long now = System.currentTimeMillis();
        if (now - lastTwDeriveLogMs < 1000L) {
            return;
        }
        lastTwDeriveLogMs = now;
        HelicopterFireControl.LOGGER.info(
                "[重量] 质量={}kg 满推力={}N tw={} tw_eff={} 垂直加速度上限={} 垂直速度上限=+{}/−{} "
                        + "敏捷={}（g={} 爬升参考高度={}m）",
                fmtTwr(weightCapMassKg, "%.1f"),
                fmtTwr(weightCapFullThrustN, "%.0f"),
                fmtTwr(twMeasuredRaw, "%.2f"),
                fmtTwr(twEffectiveLast, "%.2f"),
                fmtTwr(twDerivedAccelLimitMps2, "%.2f"),
                fmtTwr(twDerivedCapUpMps, "%.2f"),
                fmtTwr(twDerivedCapDownMps, "%.2f"),
                fmtTwr(twAgilityLast, "%.3f"),
                String.format(java.util.Locale.ROOT, "%.2f", gravityUsed),
                String.format(java.util.Locale.ROOT, "%.1f",
                        HandlingTuning.get().twClimbRefHeightM));
    }

    




    private void logWeightCap(double before, double after) {
        long now = System.currentTimeMillis();
        if (now - lastWeightCapLogMs < 1000L) {
            return;
        }
        lastWeightCapLogMs = now;
        double twrMeasured = weightCapWeightN > 1.0e-9
                ? weightCapFullThrustN / weightCapWeightN : Double.NaN;
        HelicopterFireControl.LOGGER.info(
                "[重量] 质量={}kg 重量={}N T/W上限={} 实推力={}N 比例={} 来源={}"
                        + "（满推力={}N 实测T/W={} 总距={}%→{}%）",
                fmtTwr(weightCapMassKg, "%.1f"),
                fmtTwr(weightCapWeightN, "%.0f"),
                fmtTwr(weightCapTwrMax, "%.2f"),
                fmtTwr(weightCapThrustBeforeN, "%.0f"),
                fmtTwr(weightCapScaleThisTick, "%.3f"),
                weightCapSource,
                fmtTwr(weightCapFullThrustN, "%.0f"),
                fmtTwr(twrMeasured, "%.2f"),
                Math.round(before * 100.0),
                Math.round(after * 100.0));
    }

    
    private void warnWeightCapFallback() {
        long now = System.currentTimeMillis();
        if (now - lastWeightCapWarnMs < WEIGHT_CAP_WARN_INTERVAL_MS) {
            return;
        }
        lastWeightCapWarnMs = now;
        HelicopterFireControl.LOGGER.warn(
                "[重量] 取数失败（质量/满推力读不到）→ 回退为不压推力"
                        + "（只受原满推力限制；重机不会被硬压到飞不起来）"
                        + " 质量={}kg 满推力={}N 来源={} @ {}",
                fmtTwr(weightCapMassKg, "%.1f"),
                fmtTwr(weightCapFullThrustN, "%.0f"),
                weightCapSource,
                worldPosition);
    }

    
    
    
    
    
    
    
    
    

    










    private double shapeVerticalOutput(double rawTarget,
                                       @Nullable net.minecraft.world.entity.player.Player pilot,
                                       boolean isPilot) {
        final double dt = VERTICAL_TICK_SECONDS;
        
        final HandlingTuning.Snapshot tune = HandlingTuning.get();
        double target = Double.isFinite(rawTarget) ? rawTarget : 0.0;

        
        
        
        
        
        
        
        
        
        
        double sinkPre = Double.NaN;
        if (isPilot && pilot != null && level != null && !level.isClientSide) {
            sinkPre = sampleSinkRate(pilot, dt);
        }
        if (ENABLE_VERTICAL_SPEED_LOOP) {
            if (isPilot && pilot != null) {
                
                
                
                
                double holdRaw = holdCollective01();
                if (Double.isFinite(holdRaw)) {
                    if (!Double.isFinite(verticalHoldFiltered)) {
                        verticalHoldFiltered = holdRaw;
                    } else {
                        verticalHoldFiltered += (holdRaw - verticalHoldFiltered) * 0.08;
                    }
                }
                double holdForSpeedLoop = Double.isFinite(verticalHoldFiltered)
                        ? verticalHoldFiltered : holdRaw;
                com.helicopter.firecontrol.control.VerticalSpeedLoop.Result vzLoop =
                        verticalSpeedLoop.step(
                                target,
                                holdForSpeedLoop,
                                sinkPre,                    
                                dt,
                                verticalSpeedLoopParams(),
                                com.helicopter.firecontrol.control.PowerLimitAccess.maxPercent());
                if (vzLoop.engaged) {
                    target = vzLoop.collective;         
                }
                logVerticalSpeedLoop(vzLoop);
            } else {
                
                verticalSpeedLoop.reset();
                verticalHoldFiltered = Double.NaN;
            }
        }


        
        
        
        
        
        
        
        
        
        
        if (!tune.enableVerticalGovernor) {
            verticalShapedCollective = target;
            verticalAssistModeThisTick = "关(档位)";
            verticalHeightThisTick = Double.NaN;
            verticalSinkThisTick = Double.NaN;
            verticalTargetThisTick = target;
            verticalSinkLimitThisTick = Double.NaN;
            verticalTouchdownTicks = 0;
            
            
            
            
            if (!ENABLE_VERTICAL_SPEED_LOOP) {
                verticalLastPilotY = Double.NaN;
                verticalLastPilotTick = Long.MIN_VALUE;
                verticalSinkFiltered = Double.NaN;
            }
            return target;
        }

        
        double height = Double.NaN;
        double sink = Double.NaN;
        double tiltDeg = Double.NaN;
        if (isPilot && pilot != null && level != null && !level.isClientSide) {
            height = sampleHeightAboveGround(pilot);
            sink = sinkPre;
            double[] up = currentBodyUpVector();
            tiltDeg = up == null ? Double.NaN
                    : com.helicopter.firecontrol.control.TiltLead.tiltFromUpDeg(up);
        } else {
            
            
            verticalLastPilotY = Double.NaN;
            verticalLastPilotTick = Long.MIN_VALUE;
            verticalSinkFiltered = Double.NaN;
            verticalTouchdownTicks = 0;
        }

        
        
        String assist = "无";
        double shapedTarget = target;
        double sinkLimitUsed = Double.NaN;
        if (tune.enableLandingAssist && LANDING_ASSIST_ENABLE
                && Double.isFinite(height) && Double.isFinite(sink)
                && height > tune.minHeight && height < tune.landingRangeM) {
            double hover = holdCollective01();
            if (!Double.isFinite(hover)) {
                
                assist = "无(缺维持总距)";
            } else if (!Double.isFinite(tiltDeg)) {
                assist = "无(姿态不可读)";
            } else {
                double limit = com.helicopter.firecontrol.control.VerticalGovernor
                        .sinkLimit(height, tune.landingNearM, tune.sinkMaxNear,
                                tune.landingRangeM, tune.sinkMax);
                sinkLimitUsed = limit;

                
                if (com.helicopter.firecontrol.control.VerticalGovernor.touchdownCandidate(
                        height, sink, tiltDeg, LANDING_TOUCHDOWN_HEIGHT,
                        LANDING_TOUCHDOWN_SINK, LANDING_TOUCHDOWN_TILT_DEG)) {
                    verticalTouchdownTicks++;
                } else {
                    verticalTouchdownTicks = 0;
                }
                if (verticalTouchdownTicks >= LANDING_TOUCHDOWN_CONFIRM_TICKS
                        && hover > shapedTarget) {
                    shapedTarget = hover;       
                    assist = "冻结下降";
                }

                
                if (Double.isFinite(limit)
                        && com.helicopter.firecontrol.control.VerticalGovernor.sinkClampActive(
                                height, sink, tune.minHeight, tune.landingRangeM, limit)) {
                    double g = gravityMagnitude(pilot);
                    double need = com.helicopter.firecontrol.control.VerticalGovernor
                            .decelCollective(hover, g, sink, limit,
                                    tune.compAccel, LANDING_ASSIST_TAU_SEC,
                                    com.helicopter.firecontrol.control.PowerLimitAccess.maxPercent());
                    if (Double.isFinite(need) && need > shapedTarget) {
                        shapedTarget = need;
                        assist = "补总距";
                    }
                }

                
                if (LANDING_IGE_ENABLE) {
                    double ratio = com.helicopter.firecontrol.control.VerticalGovernor
                            .igeThrustRatio(height, tune.groundEffectRadius,
                                    LANDING_ROTOR_HEIGHT_ABOVE_PILOT,
                                    LANDING_IGE_FADE_DIAMETERS);
                    double igeFloor = com.helicopter.firecontrol.control.VerticalGovernor
                            .igeCollectiveFloor(hover, ratio);
                    if (Double.isFinite(igeFloor) && igeFloor > shapedTarget) {
                        shapedTarget = igeFloor;
                        if ("无".equals(assist)) {
                            assist = "地效下限";
                        }
                    }
                }
            }
        } else {
            verticalTouchdownTicks = 0;
        }

        
        
        
        double current = Double.isFinite(verticalShapedCollective)
                ? verticalShapedCollective : shapedTarget;
        double shaped;
        if (ENABLE_VERTICAL_SMOOTHING) {
            shaped = com.helicopter.firecontrol.control.VerticalGovernor.shape(
                    shapedTarget, current, dt,
                    tune.collectiveSlewPerSec, tune.tauCollective);
        } else {
            shaped = shapedTarget;
        }
        if (!Double.isFinite(shaped) || shaped < 0.0) {
            shaped = Math.max(0.0, Double.isFinite(current) ? current : 0.0);
        }
        verticalShapedCollective = shaped;

        
        verticalAssistModeThisTick = assist;
        verticalHeightThisTick = height;
        verticalSinkThisTick = sink;
        verticalTargetThisTick = shapedTarget;
        verticalSinkLimitThisTick = sinkLimitUsed;
        logVertical(shapedTarget, shaped, height, sink, sinkLimitUsed, assist);
        return shaped;
    }

    



    
    private boolean hasBoundGyroscope() {
        for (BindTarget b : bindings) {
            if (BindTarget.isStabilizerKind(b.kind())) {
                return true;
            }
        }
        return false;
    }

    private boolean shouldHoldPitchOnGround() {
        try {
            net.minecraft.world.entity.player.Player p = resolvePilot();
            if (p == null) {
                return false;
            }
            double h = sampleHeightAboveGround(p);
            double vy = sampleVerticalVelocityMps(p, true);
            if (!Double.isFinite(h)) {
                return false;
            }
            boolean low = h < TAKEOFF_GATE_HEIGHT_M;
            boolean slow = !Double.isFinite(vy) || Math.abs(vy) < TAKEOFF_GATE_SPEED_MPS;
            return low && slow;
        } catch (Throwable ignored) {
            return false;
        }
    }

    











    private double sampleHeightAboveGround(@Nullable net.minecraft.world.entity.player.Player pilot) {
        if (pilot == null || level == null) {
            return Double.NaN;
        }
        try {
            int bx = net.minecraft.util.Mth.floor(pilot.getX());
            int bz = net.minecraft.util.Mth.floor(pilot.getZ());
            int groundY = level.getHeight(
                    net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, bx, bz);
            double h = pilot.getY() - groundY;
            return Double.isFinite(h) ? h : Double.NaN;
        } catch (Throwable t) {
            return Double.NaN;
        }
    }

    
















    private double sampleSinkRate(@Nullable net.minecraft.world.entity.player.Player pilot,
                                  double dtSec) {
        if (pilot == null || level == null) {
            return Double.NaN;
        }
        try {
            long tick = level.getGameTime();
            double y = pilot.getY();
            double inst = Double.NaN;
            double dtReal = Double.NaN;
            if (Double.isFinite(verticalLastPilotY) && tick > verticalLastPilotTick) {
                double dtTicks = tick - verticalLastPilotTick;
                dtReal = dtTicks * dtSec;
                double dy = y - verticalLastPilotY;
                
                if (dtReal > 1.0e-6 && Math.abs(dy) <= 4.0 * dtTicks) {
                    inst = dy / dtReal;
                }
            }
            verticalLastPilotY = y;
            verticalLastPilotTick = tick;
            if (!Double.isFinite(inst) || !Double.isFinite(dtReal)) {
                verticalSinkFiltered = Double.NaN;   
                return Double.NaN;
            }
            verticalSinkFiltered = com.helicopter.firecontrol.control.VerticalGovernor.lowPass(
                    verticalSinkFiltered, inst, dtReal, LANDING_SINK_FILTER_TAU_SEC);
            return Double.isFinite(verticalSinkFiltered) ? verticalSinkFiltered : Double.NaN;
        } catch (Throwable t) {
            verticalSinkFiltered = Double.NaN;
            return Double.NaN;
        }
    }

    






    private double gravityMagnitude(@Nullable net.minecraft.world.entity.player.Player pilot) {
        if (level == null) {
            return Double.NaN;
        }
        try {
            org.joml.Vector3d at = pilot != null
                    ? new org.joml.Vector3d(pilot.getX(), pilot.getY(), pilot.getZ())
                    : JOMLConversion.atCenterOf(worldPosition);
            var gravity = dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData
                    .getGravity(level, at);
            if (gravity == null) {
                return Double.NaN;
            }
            double g = Math.sqrt(gravity.x() * gravity.x()
                    + gravity.y() * gravity.y()
                    + gravity.z() * gravity.z());
            return Double.isFinite(g) && g > 1.0e-6 ? g : Double.NaN;
        } catch (Throwable t) {
            return Double.NaN;
        }
    }

    


















    private double holdCollective01() {
        double fresh = computeHoldCollective01();
        long now = System.currentTimeMillis();
        
        
        
        
        
        if (Double.isFinite(fresh) && fresh > 0.0) {
            
            double stable = Double.NaN;
            if (Double.isFinite(weightCapWeightN) && weightCapWeightN > 1.0e-6
                    && Double.isFinite(weightCapFullThrustN) && weightCapFullThrustN > 1.0e-6) {
                stable = weightCapWeightN / weightCapFullThrustN;
                if (!Double.isFinite(stable) || stable <= 0.0) {
                    stable = Double.NaN;
                } else {
                    stable = Math.min(stable, com.helicopter.firecontrol.control.PowerLimitAccess.maxPercent());
                }
            }
            double target = Double.isFinite(stable) ? stable : fresh;
            if (!Double.isFinite(verticalHoverFiltered)) {
                verticalHoverFiltered = target;
            } else {
                verticalHoverFiltered += (target - verticalHoverFiltered) * 0.05;
            }
            if (!Double.isFinite(verticalHoverFiltered)) {
                verticalHoverFiltered = target;
            }
            verticalHoverCached = verticalHoverFiltered;
            verticalHoverCachedMs = now;
            return verticalHoverFiltered;
        }
        if (Double.isFinite(verticalHoverCached)
                && now - verticalHoverCachedMs <= HOVER_ESTIMATE_CACHE_MS) {
            return verticalHoverCached;
        }
        return Double.NaN;
    }

    


    private double computeHoldCollective01() {
        if (level == null) {
            return Double.NaN;
        }
        try {
            var thrusters = runtime().thrusters();
            if (thrusters.isEmpty()) {
                return Double.NaN;
            }
            double need = lastRequiredLift;   
            if (!(need > 1.0e-9)) {
                return Double.NaN;
            }
            double totalThrust = 0.0;
            int readable = 0;
            for (var t : thrusters) {
                Double th = safeScaledThrust(level.getBlockEntity(t.pos()));
                if (th == null) {
                    continue;
                }
                totalThrust += th;
                readable++;
            }
            if (readable != thrusters.size() || !(totalThrust > 1.0e-6)) {
                return Double.NaN;   
            }
            double pActual = liftAuthorityOrNaN();
            if (!Double.isFinite(pActual) || pActual <= 1.0e-6) {
                return Double.NaN;
            }
            double pct = pActual * need / totalThrust;
            if (!Double.isFinite(pct)) {
                return Double.NaN;
            }
            return Math.max(0.0,
                    Math.min(com.helicopter.firecontrol.control.PowerLimitAccess.maxPercent(), pct));
        } catch (Throwable t) {
            return Double.NaN;
        }
    }

    





    private double shapedCollective01() {
        if (Double.isFinite(verticalShapedCollective)) {
            return verticalShapedCollective;
        }
        return com.helicopter.firecontrol.control.RotorThrottle.getOrInitial(controllerId);
    }

    
    
    
    
    
    
    
    
    
    
    
    

    



    
    private boolean autoMeasureMine;

    private void sampleHandlingMeasure(boolean isPilot) {
        
        
        
        
        if (com.helicopter.firecontrol.config.HandlingTuning.get().autoMeasure) {
            if (isPilot && !autoMeasureMine
                    && !com.helicopter.firecontrol.runtime.HandlingLogger.isRunning()) {
                String started = com.helicopter.firecontrol.runtime.HandlingLogger.startAuto(6000);
                if (started != null && !started.isEmpty()) {
                    autoMeasureMine = true;
                    HelicopterFireControl.LOGGER.info("[手感测量] 自动开始 文件={}", started);
                }
            } else if (!isPilot && autoMeasureMine
                    && com.helicopter.firecontrol.runtime.HandlingLogger.isAutoSession()) {
                int rows = com.helicopter.firecontrol.runtime.HandlingLogger.stop();
                autoMeasureMine = false;
                HelicopterFireControl.LOGGER.info("[手感测量] 自动停止 行数={}", rows);
            }
        }
        if (!com.helicopter.firecontrol.runtime.HandlingLogger.isRunning()) {
            return;
        }
        if (level == null) {
            return;
        }
        final long tick = level.getGameTime();
        final String mode = flightController.getMode().name();   
        final double ws = flightController.getForwardInput();
        final double ad = flightController.getLateralInput();
        final double qe = flightController.getYawInput();

        double pitchDeg = Double.NaN;
        double rollDeg = Double.NaN;
        double yawRateDegS = Double.NaN;
        double pitchRateDegS = Double.NaN;
        double rollRateDegS = Double.NaN;
        double vyMps = Double.NaN;
        try {
            ServerSubLevel sub = lastSubLevel;
            if (sub != null) {
                org.joml.Vector3d lin = sub.latestLinearVelocity;
                if (lin != null && Double.isFinite(lin.y)) {
                    vyMps = lin.y;   
                }
                double[] up = currentBodyUpVector();
                double[] quat = currentOrientationQuat();
                if (up != null && quat != null) {
                    org.joml.Quaterniond q = new org.joml.Quaterniond(
                            quat[0], quat[1], quat[2], quat[3]);
                    org.joml.Vector3d fwd = q.transform(new org.joml.Vector3d(0, 0, -1));
                    org.joml.Vector3d right = q.transform(new org.joml.Vector3d(1, 0, 0));
                    pitchDeg = com.helicopter.firecontrol.control.HudTelemetryFilter
                            .pitchFromForward(fwd.x, fwd.y, fwd.z);
                    rollDeg = com.helicopter.firecontrol.control.HudTelemetryFilter
                            .bankFromVectors(fwd.x, fwd.y, fwd.z, up[0], up[1], up[2]);
                    org.joml.Vector3d ang = sub.latestAngularVelocity;
                    if (ang != null) {
                        
                        double p = ang.dot(fwd);
                        double qq = ang.dot(right);
                        double r = ang.dot(new org.joml.Vector3d(up[0], up[1], up[2]));
                        rollRateDegS = Math.toDegrees(p);
                        pitchRateDegS = Math.toDegrees(qq);
                        yawRateDegS = Math.toDegrees(r);
                    }
                }
            }
        } catch (Throwable t) {
            
        }

        double collectivePct = Double.NaN;
        double shapedPct = Double.NaN;
        try {
            collectivePct = com.helicopter.firecontrol.control.RotorThrottle
                    .get(controllerId) * 100.0;
            shapedPct = shapedCollective01() * 100.0;
        } catch (Throwable t) {
            
        }

        String note = isPilot
                ? (flightController.isFreeLookActive() ? "C自由视角" : "")
                : "无人";
        com.helicopter.firecontrol.runtime.HandlingLogger.sample(
                tick, mode, ws, ad, qe,
                pitchDeg, rollDeg, yawRateDegS, pitchRateDegS, rollRateDegS,
                vyMps, collectivePct, shapedPct, note);
    }

    









    private void logVertical(double target, double shaped, double height, double sink,
                             double sinkLimit, String assist) {
        long now = System.currentTimeMillis();
        if (now - lastVerticalLogMs < 1000L) {
            return;
        }
        lastVerticalLogMs = now;
        double rate = Double.NaN;
        if (Double.isFinite(verticalLogLastShaped) && now > verticalLogLastMs) {
            rate = (shaped - verticalLogLastShaped) / ((now - verticalLogLastMs) / 1000.0);
        }
        verticalLogLastShaped = shaped;
        verticalLogLastMs = now;

        HelicopterFireControl.LOGGER.info(
                "[垂直] 目标={}% 整形后={}% 变化率={}/s 垂直速度={}m/s",
                Math.round(target * 100.0),
                Math.round(shaped * 100.0),
                Double.isFinite(rate)
                        ? String.format(java.util.Locale.ROOT, "%+.3f", rate) : "--",
                Double.isFinite(sink)
                        ? String.format(java.util.Locale.ROOT, "%+.2f", sink) : "--");

        if (Double.isFinite(height)) {
            HelicopterFireControl.LOGGER.info(
                    "[降落] 离地={}格 下沉={}m/s 限制={} 目标={}% 介入={}",
                    String.format(java.util.Locale.ROOT, "%.1f", height),
                    Double.isFinite(sink)
                            ? String.format(java.util.Locale.ROOT, "%.2f", sink) : "--",
                    Double.isFinite(sinkLimit)
                            ? String.format(java.util.Locale.ROOT, "%.1f m/s", sinkLimit) : "无",
                    Math.round(target * 100.0),
                    assist);
        }
    }

    





    private void logVerticalSpeedLoop(
            com.helicopter.firecontrol.control.VerticalSpeedLoop.Result r) {
        long now = System.currentTimeMillis();
        if (now - lastVerticalSpeedLoopLogMs < 1000L) {
            return;
        }
        lastVerticalSpeedLoopLogMs = now;
        if (!r.engaged) {
            
            HelicopterFireControl.LOGGER.info(
                    "[垂直速度环] 未介入（{}）杆位={}% 维持={}% 实际={}m/s",
                    r.reason,
                    Double.isFinite(r.pilotCollective)
                            ? String.valueOf(Math.round(r.pilotCollective * 100.0)) : "--",
                    Double.isFinite(r.holdCollective)
                            ? String.valueOf(Math.round(r.holdCollective * 100.0)) : "--",
                    Double.isFinite(r.measuredVz)
                            ? String.format(java.util.Locale.ROOT, "%+.2f", r.measuredVz) : "--");
            return;
        }
        HelicopterFireControl.LOGGER.info(
                "[垂直速度环] 杆位={}% 维持={}% 死区={} 目标={}m/s 指令={}m/s 实际={}m/s 输出={}%",
                Math.round(r.pilotCollective * 100.0),
                Math.round(r.holdCollective * 100.0),
                r.inDeadband ? "是" : "否",
                String.format(java.util.Locale.ROOT, "%+.2f", r.targetVz),
                String.format(java.util.Locale.ROOT, "%+.2f", r.commandedVz),
                String.format(java.util.Locale.ROOT, "%+.2f", r.measuredVz),
                Math.round(r.collective * 100.0));
    }

    





    private static boolean isRotorKind(BindTarget.Kind kind) {
        return switch (kind) {
            case PROPELLER_UP, PROPELLER_TILTED, GYROSCOPE -> true;
            default -> false;
        };
    }

    
    private String lastLoggedAttitude = "";

    
    
    private double[] diagNose = null;           
    private double[] diagNoseRawPlot = null;    
    private String diagNoseSubText = null;      
    private String diagNoseSubUuid = null;      
    private boolean diagNoseSubNull = true;
    private String diagCurSubUuid = null;       
    private boolean diagCurSubNull = true;
    
    
    private double[] diagTargetNose = null;
    private double[] diagTargetRawPlot = null;
    private String diagTargetNoseSubUuid = null;
    private String diagTargetNoseSubText = null;
    private boolean diagTargetNoseSubNull = true;
    private long lastAttitudeDiagLogMs = 0L;

    




    private void logAttitudeDiagnostic(double[] errs, double[] cur, double[] tgt) {
        try {
            long now = System.currentTimeMillis();
            if (now - lastAttitudeDiagLogMs < 500L) {
                return;
            }
            if (cur == null || tgt == null || errs == null) {
                return;
            }
            double[] nose = diagTargetNose;
            double[] rawPlot = diagTargetRawPlot;
            boolean valid = nose != null && rawPlot != null;
            if (!valid) {
                return;   
            }
            double nl = Math.sqrt(nose[0]*nose[0] + nose[2]*nose[2]);
            double cl = Math.sqrt(cur[0]*cur[0] + cur[2]*cur[2]);
            double noseYaw = Double.NaN, curYaw = Double.NaN, yawDelta = Double.NaN, dotH = Double.NaN;
            if (nl > 1.0e-9 && cl > 1.0e-9) {
                noseYaw = Math.toDegrees(Math.atan2(-nose[0], -nose[2]));
                curYaw = Math.toDegrees(Math.atan2(-cur[0], -cur[2]));
                yawDelta = wrapDeg(noseYaw - curYaw);
                dotH = (nose[0]*cur[0] + nose[2]*cur[2]) / (nl * cl);
            }
            double nl3 = Math.sqrt(nose[0]*nose[0] + nose[1]*nose[1] + nose[2]*nose[2]);
            double cl3 = Math.sqrt(cur[0]*cur[0] + cur[1]*cur[1] + cur[2]*cur[2]);
            double dot3D = Double.NaN;
            if (nl3 > 1.0e-9 && cl3 > 1.0e-9) {
                dot3D = (nose[0]*cur[0] + nose[1]*cur[1] + nose[2]*cur[2]) / (nl3 * cl3);
            }
            
            String subSame;
            if (diagCurSubNull || diagTargetNoseSubNull) {
                subSame = "unknown";
            } else {
                subSame = String.valueOf(diagCurSubUuid).equals(diagTargetNoseSubUuid) ? "true" : "false";
            }
            lastAttitudeDiagLogMs = now;
            HelicopterFireControl.LOGGER.info(
                    "[姿态诊断] cur={} tgt={} nose={} rawPlot={} curYaw={} noseYaw={} "
                            + "yawErr={} yawDelta={} dot3D={} dotH={} subSame={} noseSub={} curSub={} "
                            + "noseSubNull={} curSubNull={}",
                    v3(cur), v3(tgt), v3(nose), v3(rawPlot),
                    v1(curYaw), v1(noseYaw), v1(errs[1]), v1(yawDelta),
                    v3(dot3D), v3(dotH), subSame,
                    diagTargetNoseSubText == null ? "?" : diagTargetNoseSubText,
                    diagCurSubUuid == null ? "null" : diagCurSubUuid,
                    diagTargetNoseSubNull, diagCurSubNull);
        } catch (RuntimeException e) {
            
            HelicopterFireControl.LOGGER.warn("[姿态诊断] 日志构造失败: {}", e.toString());
        }
    }

    private static String v3(double[] v) {
        if (v == null || v.length < 3) return "null";
        return "(" + v1(v[0]) + "," + v1(v[1]) + "," + v1(v[2]) + ")";
    }
    private static String v3(double v) {
        if (!Double.isFinite(v)) return "--";
        return String.format(java.util.Locale.ROOT, "%.3f", v);
    }
    private static String v1(double v) {
        if (!Double.isFinite(v)) return "--";
        return String.format(java.util.Locale.ROOT, "%.1f", v);
    }
    private static double wrapDeg(double deg) {
        double d = deg % 360.0;
        if (d > 180.0) d -= 360.0;
        if (d < -180.0) d += 360.0;
        return d;
    }

    
    private void resetAttitudeDiagSnapshot() {
        diagNose = null;
        diagNoseRawPlot = null;
        diagNoseSubText = null;
        diagNoseSubUuid = null;
        diagNoseSubNull = true;
        diagCurSubUuid = null;
        diagCurSubNull = true;
        diagTargetNose = null;
        diagTargetRawPlot = null;
        diagTargetNoseSubUuid = null;
        diagTargetNoseSubText = null;
        diagTargetNoseSubNull = true;
    }

    

    
    private double lastProbePitch = Double.NaN;

    
    private long lastPitchSignLog = 0L;

    







    private double aimYawCommand = 0.0;

    
    
    
    
    
    
    
    
    
    

    
    public static final boolean ENABLE_WT_HEAD_AIM = true;

    







    public static final boolean ENABLE_HEAD_AIM_BANK = false;

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final boolean ENABLE_HEAD_AIM_HIGH_TILT = true;

    
    
    
    

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    





    
    public static final double ROLL_MAX_TILT_DEG = 50.0;

    
    
    public static final double WT_AIM_PITCH_LIM_DEG = 30.0;
    




    public static final double WT_AIM_PITCH_DOWN_LIM_DEG = 40.0;
    public static final double WT_AIM_PITCH_UP_LIM_DEG = 30.0;

    
    private static final double TAKEOFF_GATE_HEIGHT_M = 2.0;
    private static final double TAKEOFF_GATE_SPEED_MPS = 2.0;

    

    public static final boolean GYRO_AUTONOMOUS_BALANCE = true;

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    public static final boolean MANUAL_INPUT_PRIORITY = true;

    
    

    





    public static final boolean ENABLE_HEAD_AIM_VERTICAL_HOLD = true;

    
    

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    public static final boolean LOG_TWR_LIMIT = true;

    
    private long lastTwrLimitLogMillis = 0L;

    
    private static final double TWR_GRAVITY = 9.81;

    
    private double headAimYawErrDeg = 0.0;

    
    private double headAimSwitchErrOffsetDeg = 0.0;
    private boolean headAimModeWasOn = false;

    




    private boolean headAimAwaitAligned = false;
    private int headAimAwaitTicks = 0;
    
    private static final int HEAD_AIM_ALIGN_TIMEOUT_TICKS = 40;

    
    private static double wrapDeg180(double deg) {
        if (!Double.isFinite(deg)) {
            return deg;
        }
        double d = deg % 360.0;
        if (d > 180.0) d -= 360.0;
        if (d <= -180.0) d += 360.0;
        return d;
    }

    
    private double smoothedHeadAimYawErrDeg = 0.0;

    
    private double lastHeadAimYawCmd = 0.0;
    
    private long autoYawSuppressUntilMs = 0L;

    

    






    private final com.helicopter.firecontrol.control.HeadAimDirector.YawChannel
            headAimYawChannel = new com.helicopter.firecontrol.control.HeadAimDirector.YawChannel();

    







    private final com.helicopter.firecontrol.control.HeadAimDirector.PitchChannel
            headAimPitchChannel = new com.helicopter.firecontrol.control.HeadAimDirector.PitchChannel();

    
    private long lastHeadAimRateLogMs = 0L;

    
    private boolean headAimVerticalFrozen = false;

    






    private boolean headAimBankFrozen = false;

    






    private double headAimBankDeg = Double.NaN;

    
    private long lastHeadAimBankLogMs = 0L;

    




    private double headAimLookNormY = 0.0;

    
    private double lastManualYawInput = 0.0;

    
    private double lastYawInputTotal = 0.0;

    






    private Object attitudeOwner = null;

    

    




















    private double liftAuthority() {
        double best = liftAuthorityOrNaN();
        return Double.isNaN(best) ? 1.0 : best;   
    }

    







    private double liftAuthorityOrNaN() {
        if (level == null) {
            return Double.NaN;
        }
        double best = Double.NaN;
        for (BindTarget b : bindings) {
            if (b.kind() != BindTarget.Kind.PROPELLER_UP
                    && b.kind() != BindTarget.Kind.GYROSCOPE) {
                continue;
            }
            BlockEntity be;
            try {
                be = level.getBlockEntity(b.pos());
            } catch (Throwable t) {
                continue;   
            }
            if (!HfcRotors.isOurRotor(be)) {
                continue;   
            }
            double authority = Double.NaN;
            if (be instanceof com.simibubi.create.content.kinetics.base.KineticBlockEntity kinetic) {
                Float base = RotorSpeedControl.baselineOf(be);
                if (base != null) {
                    authority = com.helicopter.firecontrol.control.AttitudeAuthority
                            .speedRatio(kinetic.getTheoreticalSpeed(), base);
                }
            }
            if (!Double.isFinite(authority)) {
                if (be instanceof HfcPropellerBearingBlockEntity rotor) {
                    authority = rotor.effectivePercent();
                } else if (be instanceof HfcGyroBearingBlockEntity rotor) {
                    authority = rotor.effectivePercent();
                }
            }
            if (Double.isFinite(authority)) {
                best = Double.isNaN(best) ? authority : Math.max(best, authority);
            }
        }
        return best;   
    }

    












    private double updateAttitudeLiftGate() {
        double authority = liftAuthority();
        double scale = com.helicopter.firecontrol.control.AttitudeAuthority.scale(authority);
        boolean suppressed = scale <= 0.0;
        double pct = Math.max(0.0, Math.min(1.0, authority)) * 100.0;
        String desc = String.format(java.util.Locale.ROOT,
                "升力=%.0f%% 缩放=%.2f 抑制=%s", pct, scale, suppressed ? "是" : "否");

        long now = System.currentTimeMillis();
        
        if (!desc.equals(lastLiftGateLog) && now - lastLiftGateLogMs >= 1000L) {
            lastLiftGateLogMs = now;
            lastLiftGateLog = desc;
            HelicopterFireControl.LOGGER.info("[姿态] {}", desc);
            if (suppressed) {
                
                HelicopterFireControl.LOGGER.info(
                        "[姿态] 抑制：升力={}%（地面/未起转）",
                        String.format(java.util.Locale.ROOT, "%.0f", pct));
            }
        }
        return scale;
    }

    







    @Nullable
    private double[] clientLookPlotToWorld(double[] look) {
        try {
            if (look == null || look.length < 3 || lastSubLevel == null) {
                return null;
            }
            var pose = lastSubLevel.logicalPose();
            if (pose == null || pose.orientation() == null) {
                return null;
            }
            var q = pose.orientation();
            return com.helicopter.firecontrol.control.TiltLead
                    .localDirToWorld(look, q.x(), q.y(), q.z(), q.w());
        } catch (Throwable t) {
            return null;
        }
    }

    
    @Nullable
    private double[] serverLookVector() {
        try {
            Player pilot = resolvePilot();
            if (pilot == null) {
                return null;
            }
            net.minecraft.world.phys.Vec3 v = pilot.getLookAngle();
            double len = Math.sqrt(v.x * v.x + v.y * v.y + v.z * v.z);
            if (!Double.isFinite(len) || len < 1.0e-9) {
                return null;
            }
            return new double[]{v.x / len, v.y / len, v.z / len};
        } catch (Throwable t) {
            return null;
        }
    }

    
    private static String f1(double v) {
        return Double.isFinite(v)
                ? String.format(java.util.Locale.ROOT, "%.1f", v) : "--";
    }

    












    private void tickAttitudeTarget(boolean isPilot) {
        resetAttitudeDiagSnapshot();
        
        
        lastDesiredAttitudeUp = null;
        
        final HandlingTuning.Snapshot tune = HandlingTuning.get();
        
        
        Object owner = lastSubLevel != null ? (Object) lastSubLevel : attitudeOwner;
        if (lastSubLevel != null) {
            attitudeOwner = lastSubLevel;
        }
        try {
            if (!isPilot) {
                
                
                
                com.helicopter.firecontrol.control.AttitudeTarget.clearCurrentUp(owner);
                attitudeTargetCleared = true;
                
                pitchAxis.reset();
                rollAxis.reset();
                
                aimYawCommand = 0.0;
                
                lastHeadAimYawCmd = 0.0;
                headAimYawErrDeg = 0.0;
                autoYawSuppressUntilMs = 0L;
                
                this.headAimYawChannel.reset();
                
                this.headAimPitchChannel.reset();
                this.keyAimPitchDeg = 0.0;
                this.keyAimRollDeg = 0.0;
                this.coordinatedTurnAssistDeg = 0.0;
                this.headAimVerticalFrozen = false;
                this.attitudeLiftScale = 1.0;
                
                this.envVertCorr = 0.0;
                this.envVertPrevVy = Double.NaN;
                this.envVertLastTick = Long.MIN_VALUE;
                this.envTiltPitchPrev = 0.0;
                this.envTiltRollPrev = 0.0;
                this.smoothedPitchTiltDeg = 0.0;
                this.smoothedRollTiltDeg = 0.0;
                return;
            }

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            this.attitudeLiftScale = updateAttitudeLiftGate();
            if (this.attitudeLiftScale <= 0.0) {
                
                
                
                com.helicopter.firecontrol.control.AttitudeTarget.setCurrentUp(
                        owner, new double[]{0.0, 1.0, 0.0});
                attitudeTargetCleared = false;
                lastDesiredAttitudeUp = new double[]{0.0, 1.0, 0.0};   
                aimYawCommand = 0.0;
                
                this.headAimYawChannel.reset();
                
                this.headAimPitchChannel.reset();
                this.keyAimPitchDeg = 0.0;
                this.keyAimRollDeg = 0.0;
                this.coordinatedTurnAssistDeg = 0.0;
                this.headAimVerticalFrozen = false;
                
                this.smoothedPitchTiltDeg = 0.0;
                this.smoothedRollTiltDeg = 0.0;
                
                resetEnvelopeTiltState();
                pitchAxis.reset();
                rollAxis.reset();
                return;
            }

            
            
            
            
            
            
            
            
            
            
            
            
            
            

            
            double[] current = currentForwardVector();
            diagCurSubUuid = lastSubLevel == null ? null : String.valueOf(lastSubLevel.getUniqueId());
            diagCurSubNull = lastSubLevel == null;
            if (current == null) {
                
                com.helicopter.firecontrol.control.AttitudeTarget.clearCurrentUp(owner);
                attitudeTargetCleared = true;
                
                
                aimYawCommand = 0.0;
                
                this.headAimYawChannel.reset();
                
                this.headAimPitchChannel.reset();
                this.keyAimPitchDeg = 0.0;
                this.keyAimRollDeg = 0.0;
                this.coordinatedTurnAssistDeg = 0.0;
                this.headAimVerticalFrozen = false;
                this.smoothedPitchTiltDeg = 0.0;
                this.smoothedRollTiltDeg = 0.0;
                resetEnvelopeTiltState();   
                return;
            }

            
            double[] target = desiredForwardVector();
            if (target == null) {
                
                
                
                com.helicopter.firecontrol.control.AttitudeTarget.clearCurrentUp(owner);
                lastDesiredAttitudeUp = null;
                attitudeTargetCleared = true;
                
                aimYawCommand = 0.0;
                
                this.headAimYawChannel.reset();
                
                
                
                
                this.headAimPitchChannel.reset();
                this.keyAimPitchDeg = 0.0;
                this.keyAimRollDeg = 0.0;
                this.coordinatedTurnAssistDeg = 0.0;
                this.headAimVerticalFrozen = false;
                this.smoothedPitchTiltDeg = 0.0;
                this.smoothedRollTiltDeg = 0.0;
                resetEnvelopeTiltState();   
                return;
            }

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            double[] errs = com.helicopter.firecontrol.control.AttitudeLoop
                    .errorsBetween(current[0], current[1], current[2],
                            target[0], target[1], target[2]);
            if (errs == null) {
                
                com.helicopter.firecontrol.control.AttitudeTarget.clearCurrentUp(owner);
                attitudeTargetCleared = true;
                
                
                aimYawCommand = 0.0;
                this.headAimPitchChannel.reset();
                
                this.headAimYawChannel.reset();
                this.headAimVerticalFrozen = false;
                this.smoothedPitchTiltDeg = 0.0;
                this.smoothedRollTiltDeg = 0.0;
                resetEnvelopeTiltState();   
                return;
            }

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            double maxTilt = currentMaxTiltDeg();
            boolean pointerMode = flightController.getMode() == ControlMode.POINTER;

            
            
            
            if (this.lastAttitudePointerMode != null && this.lastAttitudePointerMode != pointerMode) {
                this.keyAimPitchDeg = this.smoothedPitchTiltDeg;
                this.keyAimRollDeg = this.smoothedRollTiltDeg;
                this.headAimYawChannel.reset();
                this.smoothedHeadAimYawErrDeg = 0.0;
            }
            this.lastAttitudePointerMode = pointerMode;

            
            
            
            
            
            
            
            double tiltLimit = Math.min(
                    ENABLE_HEAD_AIM_HIGH_TILT ? tune.headAimMaxTilt : maxTilt,
                    WT_AIM_PITCH_LIM_DEG);

            
            
            
            
            
            
            
            
            
            double rollLimit = ENABLE_HEAD_AIM_HIGH_TILT
                    ? ROLL_MAX_TILT_DEG
                    : maxTilt;

            double pitchFeedForward;
            if (pointerMode) {
                
                pitchFeedForward = -Math.toDegrees(
                        Math.asin(Math.max(-1.0, Math.min(1.0, target[1]))));
                
                
                
                
                
                if (shouldHoldPitchOnGround()) {
                    pitchFeedForward = 0.0;
                }
            } else {
                
                
                this.keyAimPitchDeg = integrateKeyAim(this.keyAimPitchDeg,
                        flightController.getForwardInput(), tiltLimit, ATTITUDE_SMOOTH_DT_SECONDS);
                pitchFeedForward = this.keyAimPitchDeg;
            }
            
            
            
            
            double pitchCorrection = -0.25 * errs[0];
            
            
            
            
            
            
            
            
            
            
            
            
            final double pitchDownLimit = pointerMode
                    ? Math.min(tune.headAimMaxTilt, WT_AIM_PITCH_DOWN_LIM_DEG) : tiltLimit;
            final double pitchUpLimit = pointerMode
                    ? Math.min(tune.headAimMaxTilt, WT_AIM_PITCH_UP_LIM_DEG) : tiltLimit;
            double pitchTiltTarget = Math.max(-pitchUpLimit, Math.min(pitchDownLimit,
                    pitchFeedForward + pitchCorrection));

            
            
            
            
            
            
            if (pointerMode && ENABLE_WT_HEAD_AIM) {
                this.headAimPitchChannel.step(pitchTiltTarget);
                pitchTiltTarget = this.headAimPitchChannel.commandDeg();
            }

            
            
            
            
            
            
            
            
            
            
            
            
            this.keyAimRollDeg = integrateKeyAim(this.keyAimRollDeg,
                    flightController.getLateralInput(), rollLimit, ATTITUDE_SMOOTH_DT_SECONDS);
            double rollTiltTarget = this.keyAimRollDeg;

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            double headAimYawCmd = 0.0;
            double autoBankDeg = 0.0;
            double autoBankRawDeg = 0.0;   
            double manualBankDeg = 0.0;
            double rollTotalLimit = rollLimit;
            this.headAimVerticalFrozen = false;
            this.headAimBankFrozen = false;
            this.headAimBankDeg = Double.NaN;
            this.headAimYawChannel.setHoldEnabled(ENABLE_HEAD_AIM_VERTICAL_HOLD);
            if (pointerMode && ENABLE_WT_HEAD_AIM) {
                
                
                
                
                
                
                this.headAimBankDeg = currentBankDeg();
                
                
                
                this.headAimYawChannel.step(this.headAimYawErrDeg, this.headAimLookNormY,
                        this.headAimBankDeg, currentBodyYawRateDegPerSec());
                this.smoothedHeadAimYawErrDeg = this.headAimYawChannel.smoothedErrDeg();
                headAimYawCmd = this.headAimYawChannel.command();
                this.headAimVerticalFrozen = this.headAimYawChannel.frozen();
                this.headAimBankFrozen = this.headAimYawChannel.frozenByBank();
                
                
                long nowBankMs = System.currentTimeMillis();
                if (nowBankMs - this.lastHeadAimBankLogMs >= 1000L) {
                    this.lastHeadAimBankLogMs = nowBankMs;
                    HelicopterFireControl.LOGGER.info(
                            "[头瞄] 坡度={}° 冻结={} yawErr={} 指令={}",
                            f1(this.headAimBankDeg),
                            (this.headAimVerticalFrozen || this.headAimBankFrozen) ? "是" : "否",
                            f1(this.headAimYawErrDeg),
                            f2(headAimYawCmd));
                }
                
                
                
                
                
                
                if (ENABLE_HEAD_AIM_BANK) {
                    double manualRollInput = rollLimit > 1.0e-9
                            ? Math.max(-1.0, Math.min(1.0, this.keyAimRollDeg / rollLimit))
                            : 0.0;
                    if (MANUAL_INPUT_PRIORITY) {
                        
                        
                        
                        
                        
                        double rollMax = rollLimit;
                        rollTotalLimit = rollMax;
                        
                        autoBankDeg = com.helicopter.firecontrol.control.HeadAimDirector
                                .bankTiltDeg(this.smoothedHeadAimYawErrDeg, rollLimit, 0.0,
                                        rollLimit);
                        autoBankRawDeg = com.helicopter.firecontrol.control.HeadAimDirector
                                .autoBankRawTargetDeg(this.smoothedHeadAimYawErrDeg, rollLimit);
                        manualBankDeg = manualRollInput * rollMax;
                        rollTiltTarget = com.helicopter.firecontrol.control.HeadAimDirector
                                .bankTiltDeg(this.smoothedHeadAimYawErrDeg, rollLimit,
                                        manualRollInput, rollMax);
                    } else {
                        
                        autoBankDeg = com.helicopter.firecontrol.control.HeadAimDirector
                                .bankTiltDeg(this.smoothedHeadAimYawErrDeg, rollLimit, 0.0);
                        autoBankRawDeg = com.helicopter.firecontrol.control.HeadAimDirector
                                .autoBankRawTargetDeg(this.smoothedHeadAimYawErrDeg, rollLimit);
                        manualBankDeg = manualRollInput * rollLimit;
                        rollTiltTarget = com.helicopter.firecontrol.control.HeadAimDirector
                                .bankTiltDeg(this.smoothedHeadAimYawErrDeg, rollLimit,
                                        manualRollInput);
                    }
                } else {
                    
                    
                    
                    manualBankDeg = this.keyAimRollDeg;
                    autoBankDeg = 0.0;
                    autoBankRawDeg = 0.0;
                    rollTiltTarget = this.keyAimRollDeg;
                }
            }
            this.lastHeadAimYawCmd = headAimYawCmd;

            
            
            
            
            
            if (pointerMode && ENABLE_WT_HEAD_AIM) {
                long nowRateMs = System.currentTimeMillis();
                if (nowRateMs - this.lastHeadAimRateLogMs >= 1000L) {
                    this.lastHeadAimRateLogMs = nowRateMs;
                    HelicopterFireControl.LOGGER.info(
                            "[头瞄] 指令速率 偏航={}°/s 俯仰={}°/s 限幅命中={}",
                            f1(this.headAimYawChannel.rateDegPerSec()),
                            f1(this.headAimPitchChannel.rateDegPerSec()),
                            (this.headAimYawChannel.accelLimited()
                                    || this.headAimPitchChannel.rateLimited()) ? "是" : "否");
                }
            }

            
            
            
            double turnAssistBeforeDeg = rollTiltTarget;
            double latIn = flightController.getLateralInput();
            double yawIn = flightController.getYawInput();
            double turnAssistTargetDeg = 0.0;
            if (tune.enableCoordinatedTurnAssist && !pointerMode) {
                turnAssistTargetDeg = com.helicopter.firecontrol.control.CoordinatedTurnAssist
                        .targetDeg(latIn, yawIn);
            }
            this.coordinatedTurnAssistDeg =
                    com.helicopter.firecontrol.control.CoordinatedTurnAssist.step(
                            this.coordinatedTurnAssistDeg, turnAssistTargetDeg,
                            ATTITUDE_SMOOTH_DT_SECONDS);
            if (tune.enableCoordinatedTurnAssist && !pointerMode) {
                rollTiltTarget = Math.max(-rollLimit, Math.min(rollLimit,
                        turnAssistBeforeDeg + this.coordinatedTurnAssistDeg));
            }
            if (tune.enableCoordinatedTurnAssist) {
                long nowTurnAssistLogMs = System.currentTimeMillis();
                if (nowTurnAssistLogMs - lastCoordinatedTurnAssistLogMs >= 1000L) {
                    lastCoordinatedTurnAssistLogMs = nowTurnAssistLogMs;
                    HelicopterFireControl.LOGGER.info(
                            "[转向辅助] A/D={} Q/E={} 同向={} 目标={}° 当前={}° 手动滚转={}° "
                                    + "滚转目标 {}°→{}° 上限={}° 偏航率={}°/s",
                            f2(latIn), f2(yawIn),
                            com.helicopter.firecontrol.control.CoordinatedTurnAssist
                                    .sameDirection(latIn, yawIn) ? "是" : "否",
                            f1(turnAssistTargetDeg), f1(this.coordinatedTurnAssistDeg),
                            f1(this.keyAimRollDeg), f1(turnAssistBeforeDeg), f1(rollTiltTarget),
                            f1(rollLimit), f1(currentBodyYawRateDegPerSec()));
                }
            }

            
            
            
            
            
            
            this.smoothedPitchTiltDeg = com.helicopter.firecontrol.control.AttitudeTarget
                    .smoothTilt(this.smoothedPitchTiltDeg, pitchTiltTarget,
                            ATTITUDE_SMOOTH_DT_SECONDS);
            this.smoothedRollTiltDeg = com.helicopter.firecontrol.control.AttitudeTarget
                    .smoothTilt(this.smoothedRollTiltDeg, rollTiltTarget,
                            ATTITUDE_SMOOTH_DT_SECONDS);
            
            
            
            
            
            
            
            
            double pitchTilt = this.smoothedPitchTiltDeg * this.attitudeLiftScale;
            double rollTilt = this.smoothedRollTiltDeg * this.attitudeLiftScale;

            
            
            
            
            
            
            
            
            
            if (pointerMode) {
                if (Math.abs(pitchTilt) > tune.headAimHardLimit) {
                    double rawPitchTilt = pitchTilt;
                    pitchTilt = Math.copySign(tune.headAimHardLimit, pitchTilt);
                    long nowClampMs = System.currentTimeMillis();
                    if (nowClampMs - lastHeadAimHardClampLogMs >= 1000L) {
                        lastHeadAimHardClampLogMs = nowClampMs;
                        HelicopterFireControl.LOGGER.warn(
                                "[头瞄] 俯仰指令超硬限 原始={}° 已钳到={}°（上限 {}°，超过有回正/失控风险）",
                                f1(rawPitchTilt), f1(pitchTilt), f1(tune.headAimHardLimit));
                    }
                }
                
                
                if (Math.abs(pitchTilt) > 50.0) {
                    long nowHighMs = System.currentTimeMillis();
                    if (nowHighMs - lastHeadAimHighTiltLogMs >= 1000L) {
                        lastHeadAimHighTiltLogMs = nowHighMs;
                        HelicopterFireControl.LOGGER.info(
                                "[头瞄] 大俯仰 指令={}° 上限={}° 升力权限={}",
                                f1(pitchTilt), f1(tiltLimit), f2(this.attitudeLiftScale));
                    }
                }
            }

            
            
            
            
            this.aimYawCommand = pointerMode ? headAimYawCmd : 0.0;
            if (!pointerMode) {
                
                this.headAimYawErrDeg = 0.0;
            }

            
            
            
            
            
            
            
            
            
            
            long nowAttitudeLogMs = System.currentTimeMillis();
            if (nowAttitudeLogMs - lastAttitudeLogMs >= 1000L) {
                lastAttitudeLogMs = nowAttitudeLogMs;
                
                
                
                
                HelicopterFireControl.LOGGER.info(
                        "[姿态] 模式={} W/S优先级={} 俯仰={}° 偏航误差={}°(冻结={}) "
                                + "偏航指令={} 自动坡度={}°(原始{}) 手动坡度={}° 最终滚转={}° 上限={}° "
                                + "实际滚转={}° 手动Q/E={} 尾桨总指令={} 偏航率={}°/s",
                        pointerMode ? "头瞄" : "键盘",
                        f2(this.lastWsPriorityWeight), f1(pitchTilt),
                        f1(this.smoothedHeadAimYawErrDeg),
                        this.headAimVerticalFrozen ? "是" : "否",
                        f2(this.lastHeadAimYawCmd),
                        f1(autoBankDeg), f1(autoBankRawDeg), f1(manualBankDeg), f1(rollTilt),
                        f1(rollTotalLimit),
                        
                        
                        
                        
                        
                        
                        
                        
                        f1(currentBankDeg()),
                        f2(this.lastManualYawInput), f2(this.lastYawInputTotal),
                        f1(currentBodyYawRateDegPerSec()));
            }

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            double[] noseForTilt = noseDirection();
            double nx = 0.0, nz = -1.0;   
            if (noseForTilt != null) {
                nx = noseForTilt[0];
                nz = noseForTilt[2];
            }
            
            
            
            
            
            
            
            
            
            double composeTiltLimit = Math.max(tune.headAimHardLimit, ROLL_MAX_TILT_DEG);

            
            
            if (ENABLE_ENVELOPE_LIMITER && isPilot) {
                double[] envTilt = applyEnvelopeTilt(pitchTilt, rollTilt, nx, nz);
                pitchTilt = envTilt[0];
                rollTilt = envTilt[1];
            } else if (!isPilot) {
                this.envTiltPitchPrev = 0.0;
                this.envTiltRollPrev = 0.0;
            }
            double[] up = com.helicopter.firecontrol.control.TiltFrame
                    .upVectorInNoseFrame(pitchTilt, rollTilt, nx, nz, composeTiltLimit);
            
            lastDesiredAttitudeUp = up == null ? null : up.clone();

            
            boolean level = Math.abs(pitchTilt) < 1.0e-6 && Math.abs(rollTilt) < 1.0e-6;
            if (level) {
                
                
                com.helicopter.firecontrol.control.AttitudeTarget.clearCurrentUp(owner);
                attitudeTargetCleared = true;
                lastDesiredAttitudeUp = new double[]{0.0, 1.0, 0.0};
                this.smoothedPitchTiltDeg = 0.0;
                this.smoothedRollTiltDeg = 0.0;
                
                this.envTiltPitchPrev = 0.0;
                this.envTiltRollPrev = 0.0;
                return;
            }

            com.helicopter.firecontrol.control.AttitudeTarget.setCurrentUp(owner, up);
            attitudeTargetCleared = false;

            
            if (Math.abs(errs[1]) > 45.0) {
                logAttitudeDiagnostic(errs, current, target);
            }

            
            pitchSignProbe(errs[0], pitchTilt, current);

            
            String desc = String.format(java.util.Locale.ROOT,
                    "PID 俯仰误差=%.0f° 偏航误差=%.0f° → 倾角(俯%.1f° 滚%.1f°)",
                    errs[0], errs[1], pitchTilt, rollTilt);
            if (!desc.equals(lastLoggedAttitude)) {
                lastLoggedAttitude = desc;
                HelicopterFireControl.LOGGER.info("[火控] 姿态指令 {}", desc);
            }
        } catch (Throwable t) {
            
            
            com.helicopter.firecontrol.ControlFailureLog.warn(
                    "姿态指令 tickAttitudeTarget（本 tick 回退为清目标/世界向上）", t);
            com.helicopter.firecontrol.control.AttitudeTarget.clearCurrentUp(owner);
            attitudeTargetCleared = true;
            
            this.aimYawCommand = 0.0;
            resetEnvelopeTiltState();   
        }
    }

    

    
    private long lastStabilizerLogMs = 0L;

    
    
    private static volatile double[] lastApiTorqueArg = null;
    
    private long lastStabGeomLogMs = 0L;

    
    private double lastStabilizerImpulse = Double.NaN;

    





















    private void tickAttitudeStabilizer(boolean isPilot) {
        try {
            ServerSubLevel sl = lastSubLevel;
            if (sl == null) {
                return;
            }

            
            double[] targetUp = com.helicopter.firecontrol.control.AttitudeTarget
                    .currentUpVector(sl);
            if (targetUp == null) {
                targetUp = new double[]{0.0, 1.0, 0.0};
            }
            double[] currentUp = currentBodyUpVector();
            
            
            
            if (com.helicopter.firecontrol.control.AttitudeTarget.isExpired(sl)
                    && currentUp != null) {
                targetUp = currentUp.clone();
            }
            if (currentUp == null) {
                return;
            }
            double[] q = currentOrientationQuat();
            if (q == null) {
                return;
            }
            org.joml.Vector3d omega = sl.latestAngularVelocity;
            if (omega == null || !isFinite3(omega)) {
                return;
            }
            
            
            try {
                var mdDiag = sl.getMassTracker();
                long nowDiag = System.currentTimeMillis();
                if (mdDiag != null && nowDiag - lastComDiagMs >= 1000L) {
                    lastComDiagMs = nowDiag;
                    var comNow = mdDiag.getCenterOfMass();
                    double[] bc = com.helicopter.firecontrol.control.BalanceCenter.get(sl);
                    if (comNow != null && bc != null && bc.length >= 3) {
                        double ddx = comNow.x() - bc[0], ddy = comNow.y() - bc[1], ddz = comNow.z() - bc[2];
                        HelicopterFireControl.LOGGER.info(
                                "[质心诊断] md.COM=({},{},{}) BalanceCenter=({},{},{}) 偏差={}m",
                                f1(comNow.x()), f1(comNow.y()), f1(comNow.z()),
                                f1(bc[0]), f1(bc[1]), f1(bc[2]),
                                f2(Math.sqrt(ddx * ddx + ddy * ddy + ddz * ddz)));
                    }
                }
            } catch (Throwable ignored) {}
            double inertia = Double.NaN;
            try {
                var md = sl.getMassTracker();
                if (md != null && md.getInertiaTensor() != null) {
                    var in = md.getInertiaTensor();
                    inertia = (in.m00() + in.m11() + in.m22()) / 3.0;
                    if (!(inertia > 0.0) || !Double.isFinite(inertia)) {
                        inertia = Double.NaN;
                    }
                }
            } catch (Throwable ignored) {
                
            }
            double[] impulseLocal = com.helicopter.firecontrol.control.AttitudeStabilizer
                    .localTorqueImpulse(q[0], q[1], q[2], q[3], currentUp, targetUp,
                            new double[]{omega.x, omega.y, omega.z}, inertia, 0.05);
            if (impulseLocal == null) {
                return;
            }
            double mag = Math.sqrt(impulseLocal[0] * impulseLocal[0]
                    + impulseLocal[1] * impulseLocal[1] + impulseLocal[2] * impulseLocal[2]);
            if (!Double.isFinite(mag)) {
                return;
            }
            if (mag > 1.0e-9) {
                
                
                
                
                
                
                
                applyDirectImpulse(sl, new double[]{0.0, 0.0, 0.0}, impulseLocal);
                
                
                logStabGeomDiag(q, impulseLocal, lastApiTorqueArg, omega, currentUp, targetUp, isPilot);
            }
            lastStabilizerImpulse = mag;
            long now = System.currentTimeMillis();
            if (now - lastStabilizerLogMs >= 1000L) {
                lastStabilizerLogMs = now;
                double errDeg = tiltErrorDeg(currentUp, targetUp);
                
                
                double[] errAxis = new double[]{
                        currentUp[1] * targetUp[2] - currentUp[2] * targetUp[1],
                        currentUp[2] * targetUp[0] - currentUp[0] * targetUp[2],
                        currentUp[0] * targetUp[1] - currentUp[1] * targetUp[0]};
                double dErr = errAxis[0] * impulseLocal[0] + errAxis[1] * impulseLocal[1]
                        + errAxis[2] * impulseLocal[2];
                double dOm = impulseLocal[0] * omega.x + impulseLocal[1] * omega.y
                        + impulseLocal[2] * omega.z;
                HelicopterFireControl.LOGGER.info(
                        "[稳定器] 误差={}° 角冲量={}N·m·s 惯量={} 驾驶={} ω={}mrad/s 推目标={} 阻尼={} up=({},{},{}) tgt=({},{},{})",
                        f1(errDeg), f2(mag),
                        Double.isFinite(inertia) ? f1(inertia) : "?",
                        isPilot ? "是" : "否",
                        f2(omega.length() * 1000.0),
                        dErr > 0 ? "+" : "-",
                        dOm < 0 ? "+" : "-",
                        f2(currentUp[0]), f2(currentUp[1]), f2(currentUp[2]),
                        f2(targetUp[0]), f2(targetUp[1]), f2(targetUp[2]));
            }
        } catch (Throwable ignored) {
            
            
            com.helicopter.firecontrol.ControlFailureLog.warn(
                    "稳定器 tickAttitudeStabilizer（本 tick 未施加稳定器角冲量）", ignored);
        }
    }

    





    private void logStabGeomDiag(double[] q, double[] dLW, double[] actualTorque,
                                 org.joml.Vector3d omega, double[] currentUp, double[] targetUp,
                                 boolean isPilot) {
        try {
            long now = System.currentTimeMillis();
            if (now - lastStabGeomLogMs < 1000L) {
                return;
            }
            if (q == null || q.length < 4 || dLW == null || dLW.length < 3) {
                return;
            }
            lastStabGeomLogMs = now;
            
            double[] expectedLocal = com.helicopter.firecontrol.control.SwashplateV2
                    .rotateWorldVectorToLocal(new double[]{dLW[0], dLW[1], dLW[2]}, q[0], q[1], q[2], q[3]);
            double errDeg = tiltErrorDeg(currentUp, targetUp);
            long tick = level == null ? -1L : level.getGameTime();
            String stepping;
            double partial = Double.NaN;
            try {
                var ss = dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem.getCurrentlySteppingSystem();
                if (ss == null) {
                    stepping = "unavailable";
                } else {
                    stepping = "present";
                    partial = ss.getPartialPhysicsTick();
                }
            } catch (Throwable ex) {
                stepping = "unavailable";
            }
            String partialStr = (stepping.equals("present") && Double.isFinite(partial)) ? f1(partial) : "unavailable";
            HelicopterFireControl.LOGGER.info(
                    "[稳定器几何] q=({},{},{},{}) dLW=({},{},{}) dLL_expected=({},{},{}) apiTorqueArg=({},{},{}) "
                            + "omega=({},{},{}) errDeg={} driver={} tick={} stepping={} partial={}",
                    f2(q[0]), f2(q[1]), f2(q[2]), f2(q[3]),
                    f2(dLW[0]), f2(dLW[1]), f2(dLW[2]),
                    expectedLocal == null ? "null,null,null" : f2(expectedLocal[0]) + "," + f2(expectedLocal[1]) + "," + f2(expectedLocal[2]),
                    actualTorque == null ? "unavailable" : f2(actualTorque[0]) + "," + f2(actualTorque[1]) + "," + f2(actualTorque[2]),
                    f2(omega.x), f2(omega.y), f2(omega.z),
                    f1(errDeg),
                    isPilot ? "是" : "否", tick, stepping, partialStr);
        } catch (RuntimeException ex) {
            HelicopterFireControl.LOGGER.warn("[稳定器几何] 日志构造失败: {}", ex.toString());
        }
    }

    















    private void tickMagicFlight(boolean isPilot) {
        try {
            ServerSubLevel sl = lastSubLevel;
            if (sl == null) {
                return;
            }
            
            if (currentFccSink != null) {
                for (BlockPos p : magicZeroTargets()) {
                    try {
                        currentFccSink.apply(p, new double[]{0.0, 0.0, 0.0}, sl);
                    } catch (Throwable ignored) {
                        
                    }
                }
            }
            if (runtime != null) {
                for (var t : runtime.thrusters()) {
                    if (!level.isLoaded(t.pos())) {
                        continue;
                    }
                    var be = level.getBlockEntity(t.pos());
                    if (!HfcRotors.isOurRotor(be)) {
                        continue;
                    }
                    if (be instanceof com.helicopter.firecontrol.block.HfcPropellerBearingBlockEntity) {
                        com.helicopter.firecontrol.block.RotorSpeedControl.applySigned(be, 0.0);
                    } else {
                        HfcRotors.push(be, controllerId, 0.0);
                    }
                }
            }
            
            double mass = 105.1;
            double gravity = 11.0;
            double twEff = 2.0;
            try {
                var md = sl.getMassTracker();
                if (md != null && md.getMass() > 1.0e-9 && Double.isFinite(md.getMass())) {
                    mass = md.getMass();
                }
            } catch (Throwable ignored) { }
            try {
                double gm = gravityMagnitude(null);
                if (Double.isFinite(gm) && gm > 1.0e-6) {
                    gravity = gm;
                }
            } catch (Throwable ignored) { }
            var tune = com.helicopter.firecontrol.config.HandlingTuning.get();
            try {
                
                
                
                double maxTw = tune.thrustToWeightMax;
                twEff = (Double.isFinite(maxTw) && maxTw >= 1.0) ? maxTw : 2.0;
            } catch (Throwable ignored) { }
            double collective = Math.max(0.0, Math.min(1.0, shapedCollective01()));
            double thrustN = mass * gravity * twEff * collective;
            double[] up = currentBodyUpVector();
            boolean wtAuto = flightController.getMode() == ControlMode.WT_AUTO;
            if (wtAuto) {
                
    
                
                try {
                    com.helicopter.firecontrol.control.WtHeliController.TelemetryState ts =
                            new com.helicopter.firecontrol.control.WtHeliController.TelemetryState();
                    double[] fwd = currentForwardVector();
                    double[] quat = currentOrientationQuat();
                    double pitchDeg = fwd != null ? Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, fwd[1])))) : 0.0;
                    double yawDeg = fwd != null ? Math.toDegrees(Math.atan2(-fwd[0], -fwd[2])) : 0.0;
                    double rollDeg = currentBankDeg();
                    double altM = 0.0;
                    Player pp = resolvePilot();
                    if (pp != null) altM = pp.getY();
                    ts.valid = true;
                    ts.pitchDeg = pitchDeg;
                    ts.rollDeg = rollDeg;
                    ts.yawDeg = ((yawDeg % 360.0) + 360.0) % 360.0;
                    ts.altitudeM = altM;
                    ts.verticalSpeed = sampleVerticalVelocityMps(pp, isPilot);
                    ts.throttle = collective;
                    
                    if (quat != null && sl.latestAngularVelocity != null) {
                        var wv = sl.latestAngularVelocity;
                        
                        double qx = quat[0], qy = quat[1], qz = quat[2], qw = quat[3];
                        double vx = wv.x, vy = wv.y, vz = wv.z;
                        
                        double ix = -qx, iy = -qy, iz = -qz, iw = qw;
                        double tx = 2 * (iy * vz - iz * vy);
                        double ty = 2 * (iz * vx - ix * vz);
                        double tz = 2 * (ix * vy - iy * vx);
                        double bx = vx + iw * tx + (iy * tz - iz * ty);
                        double by = vy + iw * ty + (iz * tx - ix * tz);
                        double bz = vz + iw * tz + (ix * ty - iy * tx);
                        ts.pitchRate = Math.toDegrees(bx);
                        ts.yawRate = Math.toDegrees(by);
                        ts.rollRate = Math.toDegrees(bz);
                    }
                    if (wtAutoController == null) {
                        wtAutoController = new com.helicopter.firecontrol.control.WtHeliController.Controller();
                    }
                    if (!wtAutoEngaged) {
                        wtAutoEngaged = true;
                        wtAutoController.setMode("HOVER");
                        wtAutoController.config.altTargetM = altM;
                        wtAutoController.config.yawTargetDeg = ts.yawDeg;
                    }
                    com.helicopter.firecontrol.control.WtHeliController.HoverCommand hc =
                            wtAutoController.update(ts, level.getGameTime() * 0.05);
                    if (hc != null && hc.valid) {
                        thrustN = mass * gravity * twEff * Math.max(0.0, Math.min(1.0, hc.throttle));
                        collective = Math.max(0.0, Math.min(1.0, hc.throttle));
                        
                        if (up != null && (Math.abs(hc.pitch) > 1e-4 || Math.abs(hc.roll) > 1e-4)) {
                            double nx = fwd != null ? fwd[0] : 0.0, nz = fwd != null ? fwd[2] : -1.0;
                            double tiltPitch = hc.pitch * 30.0;
                            double tiltRoll = hc.roll * 30.0;
                            double[] tgtUp = com.helicopter.firecontrol.control.TiltFrame
                                    .upVectorInNoseFrame(tiltPitch, tiltRoll, nx, nz, 50.0);
                            if (tgtUp != null) {
                                com.helicopter.firecontrol.control.AttitudeTarget
                                        .setCurrentUp(lastSubLevel, tgtUp);
                            }
                        }
                    }
                    lastWtYawIn = hc != null && hc.valid ? hc.yaw : 0.0;
                    if (level.getGameTime() % 20 == 0) {
                        HelicopterFireControl.LOGGER.info(
                                "[WT自动] 模式={} 高度={}m 目标={}m vy={} 油门={} 偏航={} 俯仰={} 滚转={}",
                                hc != null ? hc.mode : "?", f1(altM),
                                f1(wtAutoController.config.altTargetM), f2(ts.verticalSpeed),
                                hc != null ? f2(hc.throttle) : "?", hc != null ? f2(hc.yaw) : "?",
                                hc != null ? f2(hc.pitch) : "?", hc != null ? f2(hc.roll) : "?");
                    }
                } catch (Throwable ignored) {
                    
                    com.helicopter.firecontrol.ControlFailureLog.warn(
                            "WT 自动驾驶 tickMagicFlight（本 tick 跳过自动控制）", ignored);
                }
            } else {
                wtAutoEngaged = false;
            }
            if (up != null && thrustN > 0.0) {
                double imp = thrustN * MAGIC_DT_SEC;
                applyDirectImpulse(sl, new double[]{up[0] * imp, up[1] * imp, up[2] * imp},
                        new double[]{0.0, 0.0, 0.0});
            }
            
            double yawIn = wtAuto ? lastWtYawIn : lastYawInputTotal;
            if (Math.abs(yawIn) > 1.0e-6 && up != null) {
                double inertia = 3878.2;
                try {
                    var md = sl.getMassTracker();
                    if (md != null && md.getInertiaTensor() != null) {
                        var in = md.getInertiaTensor();
                        double avg = (in.m00() + in.m11() + in.m22()) / 3.0;
                        if (Double.isFinite(avg) && avg > 0.0) {
                            inertia = avg;
                        }
                    }
                } catch (Throwable ignored) { }
                double impYaw = inertia * MAGIC_YAW_ALPHA * yawIn * MAGIC_DT_SEC;
                applyDirectImpulse(sl, new double[]{0.0, 0.0, 0.0},
                        new double[]{up[0] * impYaw, up[1] * impYaw, up[2] * impYaw});
            }
            long now = System.currentTimeMillis();
            if (now - lastMagicLogMs >= 1000L) {
                lastMagicLogMs = now;
                HelicopterFireControl.LOGGER.info(
                        "[魔法飞行] 升力={}N（m={} g={} tw={} 总距={}）偏航指令={}",
                        f1(thrustN), f1(mass), f2(gravity), f2(twEff), f2(collective), f2(yawIn));
            }
        } catch (Throwable ignored) {
            
            
            com.helicopter.firecontrol.ControlFailureLog.warn(
                    "魔法飞行 tickMagicFlight（本 tick 未施加升力/偏航冲量）", ignored);
        }
    }

    









    private static void applyDirectImpulse(ServerSubLevel sl,
                                           double[] linearImpulseWorld,
                                           double[] torqueImpulseWorld) {
        
        
        
        lastApiTorqueArg = null;
        try {
            if (sl == null) {
                return;
            }
            var handle = dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle.of(sl);
            if (handle == null) {
                return;
            }
            var _apiTor = new org.joml.Vector3d(torqueImpulseWorld[0], torqueImpulseWorld[1], torqueImpulseWorld[2]);
            
            
            lastApiTorqueArg = new double[]{_apiTor.x, _apiTor.y, _apiTor.z};
            try {
                handle.applyLinearAndAngularImpulse(
                        new org.joml.Vector3d(linearImpulseWorld[0], linearImpulseWorld[1], linearImpulseWorld[2]),
                        _apiTor,
                        true);
            } catch (Throwable apiFailure) {
                lastApiTorqueArg = null;   
                throw apiFailure;
            }
        } catch (Throwable ignored) {
            
            
            com.helicopter.firecontrol.ControlFailureLog.warn(
                    "施力 applyDirectImpulse（本 tick 的平动/转动冲量未生效）", ignored);
        }
    }

    
    private java.util.List<BlockPos> magicZeroTargets() {
        java.util.ArrayList<BlockPos> out = new java.util.ArrayList<>();
        try {
            for (BindTarget b : bindings) {
                if (BindTarget.isThrusterKind(b.kind())) {
                    out.add(b.pos());
                }
            }
        } catch (Throwable ignored) { }
        return out;
    }

    
    private static double tiltErrorDeg(double[] a, double[] b) {
        if (a == null || b == null || a.length < 3 || b.length < 3) {
            return Double.NaN;
        }
        double la = Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
        double lb = Math.sqrt(b[0] * b[0] + b[1] * b[1] + b[2] * b[2]);
        if (!(la > 1.0e-9) || !(lb > 1.0e-9)) {
            return Double.NaN;
        }
        double c = (a[0] * b[0] + a[1] * b[1] + a[2] * b[2]) / (la * lb);
        return Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, c))));
    }

    
    
    
    
    
    
    
    
    
    
    

    
    private long lastDiscTiltLogMillis = 0L;

    
    private boolean discTiltWasWritten = false;

    






















    private double[] discTiltSyncDir = null;

    
    private boolean discTiltSyncActive = false;

    
    private long lastDiscTiltSyncMillis = 0L;

    
    private long discTiltSyncStamp = 0L;

    
    private static final long DISC_TILT_SYNC_FRESH_MILLIS = 1500L;

    
    private boolean visualTiltSyncActive = false;
    private double[] visualTiltSyncDir = null;
    private long lastVisualTiltSyncMillis = 0L;
    private long visualTiltSyncStamp = 0L;
    private static final long VISUAL_TILT_SYNC_FRESH_MILLIS = 1500L;
    private long lastVisualTiltLogMillis = 0L;
    private long lastVisualClientLogMillis = 0L;

    












    private void tickGyroDiscTilt(boolean isPilot) {
        if (level == null || level.isClientSide) {
            return;
        }
        
        
        
        
        
        boolean wantWrite = ENABLE_GYRO_DISC_TILT && (isPilot || lastSubLevel != null);
        
        
        
        
        boolean noLift = wantWrite && this.attitudeLiftScale <= 0.0;
        
        
        
        
        
        pseudoSwashplateActiveThisTick = wantWrite && !noLift
                && pseudoSwashplateModeActive(isPilot);
        double[] leadDir = null;
        if (pseudoSwashplateActiveThisTick) {
            leadDir = pseudoDiscLocalDir();     
        } else if (wantWrite && !noLift && ENABLE_GYRO_DISC_LEAD) {
            leadDir = discLeadLocalDir();
        }
        double[] dir = leadDir != null ? leadDir : DISC_FOLLOW_BODY;

        int written = 0;
        int cleared = 0;
        for (BindTarget b : bindings) {
            if (b.kind() != BindTarget.Kind.GYROSCOPE) {
                continue;
            }
            BlockPos pos = b.pos();
            if (wantWrite) {
                com.helicopter.firecontrol.control.GyroTiltDirector.set(level, pos, dir);
                written++;
            } else {
                com.helicopter.firecontrol.control.GyroTiltDirector.clear(level, pos);
                cleared++;
            }
        }

        
        com.helicopter.firecontrol.config.HandlingTuning.Snapshot visualTune =
                com.helicopter.firecontrol.config.HandlingTuning.get();
        boolean visualWanted = visualTune != null
                && visualTune.enableGyroDiscVisualTilt
                && isPilot && wantWrite && written > 0;
        double[] visualDir = visualWanted
                ? visualDiscLocalDir(visualTune.gyroDiscVisualTiltMaxDeg) : null;
        syncDiscTiltToClient(wantWrite && written > 0, dir,
                visualWanted && visualDir != null, visualDir);
        if (visualTune != null && visualTune.enableGyroDiscVisualTilt) {
            long nowV = System.currentTimeMillis();
            if (nowV - lastVisualTiltLogMillis >= 1000L) {
                lastVisualTiltLogMillis = nowV;
                HelicopterFireControl.LOGGER.info(
                        "[视觉桨盘] 头瞄={} 驾驶={} 启用={} 写入={} 视觉active={} dir=({},{},{}) 目标角={}°",
                        flightController.getMode().isHeadAimOn() ? "是" : "否",
                        isPilot, true, written, visualWanted && visualDir != null,
                        visualDir == null ? "?" : f2(visualDir[0]),
                        visualDir == null ? "?" : f2(visualDir[1]),
                        visualDir == null ? "?" : f2(visualDir[2]),
                        f2(visualTune.gyroDiscVisualTiltMaxDeg));
            }
        }

        
        long now = System.currentTimeMillis();
        if (written > 0) {
            if (now - lastDiscTiltLogMillis >= 1000L) {
                lastDiscTiltLogMillis = now;
                HelicopterFireControl.LOGGER.info(
                        "[桨盘] 目标=({}, {}, {}) 来源={} 已写入={} 领跑={} 伪倾斜盘={} 客户端同步={} 档位倾角={}° @ {}",
                        f2(dir[0]), f2(dir[1]), f2(dir[2]),
                        pseudoSwashplateActiveThisTick ? "PSEUDO(意图up→机体系)"
                                : (leadDir != null ? "LEAD" : "FOLLOW_BODY"),
                        written,
                        ENABLE_GYRO_DISC_LEAD, pseudoSwashplateActiveThisTick,
                        discTiltSyncActive,
                        f2(currentMaxTiltDeg()), worldPosition);
            }
            discTiltWasWritten = true;
        } else if (discTiltWasWritten) {
            discTiltWasWritten = false;
            lastDiscTiltLogMillis = 0L;
            HelicopterFireControl.LOGGER.info(
                    "[桨盘] 已停止接管（无人驾驶/开关关闭），{} 个陀螺仪回到原版自动回正 @ {}",
                    cleared, worldPosition);
        }
    }

    





    private void syncDiscTiltToClient(boolean active, double[] dir,
                                      boolean visualActive, double[] visualDir) {
        long now = System.currentTimeMillis();
        long since = now - lastDiscTiltSyncMillis;
        boolean activeChanged = active != discTiltSyncActive;
        boolean dirChanged = active
                && (discTiltSyncDir == null || dir == null
                    || Math.abs(discTiltSyncDir[0] - dir[0]) > 1.0e-4
                    || Math.abs(discTiltSyncDir[1] - dir[1]) > 1.0e-4
                    || Math.abs(discTiltSyncDir[2] - dir[2]) > 1.0e-4);
        boolean visualActiveChanged = visualActive != visualTiltSyncActive;
        boolean visualDirChanged = visualActive
                && (visualTiltSyncDir == null || visualDir == null
                    || Math.abs(visualTiltSyncDir[0] - visualDir[0]) > 1.0e-4
                    || Math.abs(visualTiltSyncDir[1] - visualDir[1]) > 1.0e-4
                    || Math.abs(visualTiltSyncDir[2] - visualDir[2]) > 1.0e-4);
        
        
        boolean heartbeat = active && since >= 500L;
        if (!activeChanged && !dirChanged && !heartbeat
                && !visualActiveChanged && !visualDirChanged) {
            return;
        }
        if (!activeChanged && !heartbeat && !visualActiveChanged && since < 50L) {
            return;   
        }
        lastDiscTiltSyncMillis = now;
        discTiltSyncActive = active;
        discTiltSyncDir = (active && dir != null && dir.length >= 3)
                ? new double[]{dir[0], dir[1], dir[2]} : null;
        visualTiltSyncActive = visualActive;
        visualTiltSyncDir = (visualActive && visualDir != null && visualDir.length >= 3)
                ? new double[]{visualDir[0], visualDir[1], visualDir[2]} : null;
        lastVisualTiltSyncMillis = now;
        sync();
    }

    



    @Nullable
    private double[] visualDiscLocalDir(double maxDeg) {
        double mag = Math.max(0.0, Math.min(30.0, maxDeg));
        if (!(mag > 0.0)) {
            return null;
        }
        double forward = clampUnit(flightController.getForwardInput());
        double lateral = clampUnit(flightController.getLateralInput());
        double[] plotNose = noseDirectionRaw();
        double fx = plotNose == null ? 0.0 : plotNose[0];
        double fz = plotNose == null ? -1.0 : plotNose[2];
        return com.helicopter.firecontrol.control.TiltLead.upTiltedInFrame(
                forward * mag, lateral * mag, fx, fz);
    }

    








    public void tickClient() {
        if (level == null || !level.isClientSide) {
            return;
        }
        boolean fresh = discTiltSyncActive && discTiltSyncDir != null
                && (System.currentTimeMillis() - discTiltSyncStamp)
                    <= DISC_TILT_SYNC_FRESH_MILLIS;
        boolean freshVisual = visualTiltSyncActive && visualTiltSyncDir != null
                && (System.currentTimeMillis() - visualTiltSyncStamp)
                    <= VISUAL_TILT_SYNC_FRESH_MILLIS;
        long nowCli = System.currentTimeMillis();
        if (nowCli - lastVisualClientLogMillis >= 1000L) {
            lastVisualClientLogMillis = nowCli;
            HelicopterFireControl.LOGGER.info(
                    "[视觉桨盘][客户端] active={} fresh={} dir=({},{},{}) stampAge={}ms mode={}",
                    visualTiltSyncActive, freshVisual,
                    visualTiltSyncDir == null ? "?" : f2(visualTiltSyncDir[0]),
                    visualTiltSyncDir == null ? "?" : f2(visualTiltSyncDir[1]),
                    visualTiltSyncDir == null ? "?" : f2(visualTiltSyncDir[2]),
                    visualTiltSyncStamp == 0L ? -1L : nowCli - visualTiltSyncStamp,
                    flightController.getMode().label());
        }
        for (BindTarget b : bindings) {
            if (b.kind() != BindTarget.Kind.GYROSCOPE) {
                continue;
            }
            if (fresh) {
                com.helicopter.firecontrol.control.GyroTiltDirector
                        .set(level, b.pos(), discTiltSyncDir);
            } else {
                com.helicopter.firecontrol.control.GyroTiltDirector.clear(level, b.pos());
            }
            if (freshVisual) {
                com.helicopter.firecontrol.client.ClientVisualTiltDirector
                        .setTarget(level, b.pos(), visualTiltSyncDir);
            } else {
                com.helicopter.firecontrol.client.ClientVisualTiltDirector
                        .clearTarget(level, b.pos());
            }
        }
    }

    





    private void clearGyroDiscTilt() {
        if (level == null || bindings.isEmpty()) {
            return;
        }
        int n = 0;
        for (BindTarget b : bindings) {
            if (b.kind() == BindTarget.Kind.GYROSCOPE) {
                com.helicopter.firecontrol.control.GyroTiltDirector.clear(level, b.pos());
                n++;
            }
        }
        if (n > 0 && discTiltWasWritten) {
            discTiltWasWritten = false;
            HelicopterFireControl.LOGGER.info(
                    "[桨盘] 异常路径清空 {} 个陀螺仪的桨盘目标（回原版自动回正）@ {}",
                    n, worldPosition);
        }
        
        syncDiscTiltToClient(false, null, false, null);
    }

    
    
    
    
    
    
    
    
    
    
    
    

    
    private static final double PSEUDO_SWASHPLATE_DT_SEC = 0.05;

    
    private final com.helicopter.firecontrol.control.PseudoSwashplate pseudoSwashplate =
            new com.helicopter.firecontrol.control.PseudoSwashplate();

    
    private long lastPseudoSwashplateLogMillis = 0L;

    
    private boolean pseudoSwashplateConflictWarned = false;

    
    private boolean pseudoSwashplateWasApplying = false;

    
    private double lastPseudoSwashplateMassKg = 0.0;

    
    private double lastPseudoSwashplateOmega = 0.0;

    

    











    private double[] lastDesiredAttitudeUp = null;

    
    private boolean pseudoSwashplateActiveThisTick = false;

    
    private double lastPseudoDisturbanceNm = Double.NaN;

    
    private double lastPseudoDiscTiltDeg = Double.NaN;

    








    private void tickPseudoSwashplate(boolean isPilot) {
        
        if (!ENABLE_PSEUDO_SWASHPLATE) {
            return;
        }
        
        if (ENABLE_MAGIC_FLIGHT) {
            return;
        }
        try {
            HandlingTuning.Snapshot cfg = HandlingTuning.get();
            if (cfg == null || !cfg.enablePseudoSwashplate) {
                if (pseudoSwashplateWasApplying) {
                    pseudoSwashplateWasApplying = false;
                    HelicopterFireControl.LOGGER.info(
                            "[伪倾斜盘] 已停止施力（配置关闭）@ {}", worldPosition);
                }
                
                pseudoSwashplate.reset();
                return;
            }

            
            
            
            if (ENABLE_SWASHLATE_V2 && cfg.enableSwashplateV2) {
                if (!pseudoV1SuppressedByV2Warned) {
                    pseudoV1SuppressedByV2Warned = true;
                    HelicopterFireControl.LOGGER.warn(
                            "[伪倾斜盘] v2（水平推力型）已开启 ⇒ v1 反力矩强制忽略"
                                    + "（enablePseudoSwashplate 不生效；两者互斥）@ {}", worldPosition);
                }
                if (pseudoSwashplateWasApplying) {
                    pseudoSwashplateWasApplying = false;
                }
                pseudoSwashplate.reset();
                return;
            }

            
            
            
            
            
            
            double massKg = currentMassKg(lastSubLevel);
            lastPseudoSwashplateMassKg = massKg;
            if (cfg.pseudoSwashplateMassScaling) {
                pseudoSwashplate.configureScaled(cfg.pseudoSwashplateKp, cfg.pseudoSwashplateKd,
                        cfg.pseudoSwashplateTauMax, cfg.pseudoSwashplateBodyLevelTiltDeg,
                        massKg, cfg.pseudoSwashplateGainPerKg);
            } else {
                pseudoSwashplate.configure(cfg.pseudoSwashplateKp, cfg.pseudoSwashplateKd,
                        cfg.pseudoSwashplateTauMax, cfg.pseudoSwashplateBodyLevelTiltDeg);
            }

            double forward = clampUnit(flightController.getForwardInput());
            double lateral = clampUnit(flightController.getLateralInput());
            boolean hasManeuver = flightController.getMode().isHeadAimOn()
                    || Math.abs(forward) > 1.0e-6 || Math.abs(lateral) > 1.0e-6;
            boolean forceChannelOn = ENABLE_FORCE_VECTOR_THRUST || forceVectorModeThisTick;

            if (!com.helicopter.firecontrol.control.PseudoSwashplate.shouldRun(
                    true, isPilot, forceChannelOn, hasManeuver)) {
                
                if (forceChannelOn && !pseudoSwashplateConflictWarned) {
                    pseudoSwashplateConflictWarned = true;
                    HelicopterFireControl.LOGGER.warn(
                            "[伪倾斜盘] force 通道已开（ENABLE_FORCE_VECTOR_THRUST/力向量模式），"
                                    + "本功能自动禁用（两者不叠加）@ {}", worldPosition);
                }
                pseudoSwashplateWasApplying = false;
                return;
            }

            
            
            
            
            
            
            
            
            
            
            
            double[] bodyUp = com.helicopter.firecontrol.control.PseudoSwashplate.clampTiltUp(
                    lastDesiredAttitudeUp, cfg.pseudoSwashplateBodyLevelTiltDeg);
            if (bodyUp != null && lastSubLevel != null) {
                com.helicopter.firecontrol.control.AttitudeTarget
                        .setCurrentUp(lastSubLevel, bodyUp);
                attitudeTargetCleared = false;
            }

            
            lastPseudoDiscTiltDeg = com.helicopter.firecontrol.control.TiltLead
                    .tiltFromUpDeg(lastDesiredAttitudeUp);
            lastPseudoDisturbanceNm = com.helicopter.firecontrol.control.PseudoSwashplate
                    .disturbanceTorqueNm(lastRequiredLift, pseudoBearingArmM(),
                            lastPseudoDiscTiltDeg);

            
            ServerSubLevel sl = lastSubLevel;
            if (sl == null) {
                pseudoFail("不在物理结构里");
                return;
            }
            double[] q = currentOrientationQuat();
            org.joml.Vector3d omega = sl.latestAngularVelocity;
            if (q == null || omega == null) {
                pseudoFail("姿态/角速度不可读");
                return;
            }
            
            lastPseudoSwashplateOmega = Math.sqrt(omega.x * omega.x
                    + omega.y * omega.y + omega.z * omega.z);

            
            double[] nose = noseDirection();
            double nx = nose == null ? 0.0 : nose[0];
            double nz = nose == null ? -1.0 : nose[2];
            double[] targetUp = pseudoSwashplate.targetUp(forward, lateral, nx, nz);
            if (targetUp == null) {
                pseudoFail("目标 up 退化");
                return;
            }

            
            com.helicopter.firecontrol.control.PseudoSwashplate.Result r =
                    pseudoSwashplate.step(q[0], q[1], q[2], q[3],
                            targetUp[0], targetUp[1], targetUp[2],
                            omega.x, omega.y, omega.z, PSEUDO_SWASHPLATE_DT_SEC);

            if (r.justLatched) {
                warnPseudoLatched(r.failStreak);
            }

            
            if (r.wantApply) {
                QueuedForceGroup group =
                        sl.getOrCreateQueuedForceGroup(ForceGroups.PROPULSION.get());
                if (group == null || group.getForceTotal() == null) {
                    pseudoFail("ForceGroup 不可用");
                    return;
                }
                group.getForceTotal().applyTorqueImpulse(new org.joml.Vector3d(
                        r.torqueLocal[0], r.torqueLocal[1], r.torqueLocal[2]));
                pseudoSwashplateWasApplying = true;
            } else if (r.ok()) {
                pseudoSwashplateWasApplying = false;
            }

            logPseudoSwashplate(r);
        } catch (Throwable t) {
            
            pseudoSwashplateWasApplying = false;
            pseudoFail("异常: " + t.getClass().getSimpleName());
        }
    }

    
    private void pseudoFail(String reason) {
        com.helicopter.firecontrol.control.PseudoSwashplate.Result r =
                pseudoSwashplate.reportExternalFailure(reason);
        if (r.justLatched) {
            warnPseudoLatched(r.failStreak);
        }
        logPseudoSwashplate(r);
    }

    
    private void warnPseudoLatched(int failStreak) {
        HelicopterFireControl.LOGGER.warn(
                "[伪倾斜盘] 连续失败 {} 次，已自锁（本 tick 起不再施力；"
                        + "排查日志后重进世界/改开关恢复）@ {}",
                failStreak, worldPosition);
    }

    
    private void logPseudoSwashplate(
            @Nullable com.helicopter.firecontrol.control.PseudoSwashplate.Result r) {
        long now = System.currentTimeMillis();
        if (now - lastPseudoSwashplateLogMillis < 1000L) {
            return;
        }
        lastPseudoSwashplateLogMillis = now;
        boolean applied = r != null && r.wantApply;
        double mag = r == null ? 0.0 : r.torqueMagnitude();
        String desired = (r == null || !Double.isFinite(r.desiredTiltDeg))
                ? "?" : f2(r.desiredTiltDeg);
        String actual = (r == null || !Double.isFinite(r.actualTiltDeg))
                ? "?" : f2(r.actualTiltDeg);
        String error = (r == null || !Double.isFinite(r.errorDeg))
                ? "?" : f2(r.errorDeg);
        String mass = lastPseudoSwashplateMassKg > 0.0
                ? f2(lastPseudoSwashplateMassKg) : "?";
        
        
        final double counterNm = mag / PSEUDO_SWASHPLATE_DT_SEC;
        final double disturbNm = lastPseudoDisturbanceNm;
        final double ratio = com.helicopter.firecontrol.control.PseudoSwashplate
                .counterToDisturbanceRatio(mag, disturbNm, PSEUDO_SWASHPLATE_DT_SEC);
        final String discTilt = Double.isFinite(lastPseudoDiscTiltDeg)
                ? f2(lastPseudoDiscTiltDeg) : "?";
        
        
        HelicopterFireControl.LOGGER.info(
                "[伪倾斜盘] 期望倾={}° 实际倾={}° 误差={}° 角速度={}rad/s 桨盘倾={}° "
                        + "冲量={}N·m·s (反力矩={}N·m 姿态回正力矩≈{}N·m 比值={}) "
                        + "质量={}kg Kp={} Kd={} 作用={} 自锁={}{} @ {}",
                desired, actual, error, f2(lastPseudoSwashplateOmega), discTilt, f2(mag),
                f2(counterNm), f2(disturbNm),
                Double.isFinite(ratio) ? f2(ratio) : "--",
                mass,
                f2(pseudoSwashplate.kp()), f2(pseudoSwashplate.kd()),
                applied ? "是" : "否",
                pseudoSwashplate.isLatched() ? "是" : "否",
                (r == null || r.reason == null) ? "" : " 原因=" + r.reason, worldPosition);
    }

    
    private double currentMassKg(@Nullable ServerSubLevel sl) {
        if (sl == null) {
            return 0.0;
        }
        try {
            var md = sl.getMassTracker();
            return md == null ? 0.0 : md.getMass();
        } catch (Throwable t) {
            return 0.0;
        }
    }

    







    @Nullable
    private double[] discLeadLocalDir() {
        double forward = clampUnit(flightController.getForwardInput());
        double lateral = clampUnit(flightController.getLateralInput());
        
        double maxTilt = com.helicopter.firecontrol.control.TiltFrame.MAX_TOTAL_TILT_DEG;
        double[] plotNose = noseDirectionRaw();
        double fx = plotNose == null ? 0.0 : plotNose[0];
        double fz = plotNose == null ? -1.0 : plotNose[2];
        return com.helicopter.firecontrol.control.TiltLead.upTiltedInFrame(
                forward * maxTilt, lateral * maxTilt, fx, fz);
    }

    







    private boolean pseudoSwashplateModeActive(boolean isPilot) {
        if (!ENABLE_PSEUDO_SWASHPLATE || !isPilot) {
            return false;
        }
        try {
            HandlingTuning.Snapshot cfg = HandlingTuning.get();
            if (cfg == null || !cfg.enablePseudoSwashplate) {
                return false;
            }
            
            if (ENABLE_SWASHLATE_V2 && cfg.enableSwashplateV2) {
                return false;
            }
            if (ENABLE_FORCE_VECTOR_THRUST || forceVectorModeThisTick) {
                return false;
            }
            return this.attitudeLiftScale > 0.0;
        } catch (Throwable t) {
            return false;
        }
    }

    






    @Nullable
    private double[] pseudoDiscLocalDir() {
        double[] desired = lastDesiredAttitudeUp;
        if (desired == null) {
            return null;
        }
        double[] q = currentOrientationQuat();
        if (q == null) {
            return null;
        }
        return com.helicopter.firecontrol.control.TiltLead.worldDirToLocal(
                desired, q[0], q[1], q[2], q[3]);
    }

    



    








    private double[] balanceCenterPlot() {
        java.util.List<double[]> lift = new java.util.ArrayList<>();
        for (BindTarget b : bindings) {
            if (!BindTarget.isThrusterKind(b.kind())) {
                continue;
            }
            BindTarget.ThrustAxis axis = b.resolvedThrustAxis();
            boolean liftRotor = com.helicopter.firecontrol.control.BalanceCenter
                    .isLiftRotor(b.kind().name(), axis == null ? null : axis.name());
            if (liftRotor) {
                lift.add(new double[]{
                        b.pos().getX() + 0.5, b.pos().getY() + 0.5, b.pos().getZ() + 0.5});
            }
        }
        double[] fallback = new double[]{
                worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5};
        return com.helicopter.firecontrol.control.BalanceCenter.resolve(lift, fallback);
    }

    


    










    private double[] physicalCenterOfMassPlot(ServerSubLevel sl) {
        try {
            if (sl == null) {
                return null;
            }
            var md = sl.getMassTracker();
            if (md == null) {
                return null;
            }
            if (md instanceof dev.ryanhcode.sable.api.physics.mass.MergedMassTracker mmt) {
                var rawTracker = mmt.getSelfMassTracker();
                if (rawTracker != null) {
                    var raw = rawTracker.getCenterOfMass();
                    if (raw != null) {
                        return new double[]{raw.x(), raw.y(), raw.z()};
                    }
                }
            }
            
            
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    



    private double liftRotorRadiusPlot() {
        java.util.List<double[]> lift = new java.util.ArrayList<>();
        for (BindTarget b : bindings) {
            if (!BindTarget.isThrusterKind(b.kind())) {
                continue;
            }
            BindTarget.ThrustAxis axis = b.resolvedThrustAxis();
            if (com.helicopter.firecontrol.control.BalanceCenter
                    .isLiftRotor(b.kind().name(), axis == null ? null : axis.name())) {
                lift.add(new double[]{
                        b.pos().getX() + 0.5, b.pos().getY() + 0.5, b.pos().getZ() + 0.5});
            }
        }
        if (lift.isEmpty()) {
            return 0.0;
        }
        double sx = 0.0, sy = 0.0, sz = 0.0;
        for (double[] p : lift) {
            sx += p[0];
            sy += p[1];
            sz += p[2];
        }
        double cx = sx / lift.size(), cy = sy / lift.size(), cz = sz / lift.size();
        double radius = 0.0;
        for (double[] p : lift) {
            double dx = p[0] - cx, dy = p[1] - cy, dz = p[2] - cz;
            radius = Math.max(radius, Math.sqrt(dx * dx + dy * dy + dz * dz));
        }
        return radius;
    }

    
    private void publishBalanceCenter(boolean isPilot) {
        try {
            ServerSubLevel owner = lastSubLevel;
            if (owner == null) {
                return;
            }
            
            boolean hasLift = false;
            for (BindTarget b : bindings) {
                if (BindTarget.isThrusterKind(b.kind())) {
                    BindTarget.ThrustAxis axis = b.resolvedThrustAxis();
                    if (com.helicopter.firecontrol.control.BalanceCenter
                            .isLiftRotor(b.kind().name(), axis == null ? null : axis.name())) {
                        hasLift = true;
                        break;
                    }
                }
            }
            
            
            
            
            
            
            
            
            
            if (hasLift) {
                double[] plot = balanceCenterPlot();
                double[] physCom = physicalCenterOfMassPlot(owner);
                boolean eligible = physCom == null
                        || com.helicopter.firecontrol.control.BalanceCenter
                                .isTiltAcceptable(plot, physCom, liftRotorRadiusPlot());
                if (eligible) {
                    com.helicopter.firecontrol.control.BalanceCenter.set(owner, plot);
                } else {
                    com.helicopter.firecontrol.control.BalanceCenter.clear(owner);
                }
            } else {
                com.helicopter.firecontrol.control.BalanceCenter.clear(owner);
            }
        } catch (Throwable ignored) {
            
            
            com.helicopter.firecontrol.ControlFailureLog.warn(
                    "平衡中心 publishBalanceCenter（沿用上一次发布的平衡中心/清空状态）", ignored);
        }
    }

    private double pseudoBearingArmM() {
        try {
            ServerSubLevel sl = lastSubLevel;
            if (sl == null || bindings.isEmpty()) {
                return Double.NaN;
            }
            
            
            double[] bc = balanceCenterPlot();
            org.joml.Vector3d com = new org.joml.Vector3d(
                    bc == null ? worldPosition.getX() + 0.5 : bc[0],
                    bc == null ? worldPosition.getY() + 0.5 : bc[1],
                    bc == null ? worldPosition.getZ() + 0.5 : bc[2]);
            double maxArm = Double.NaN;
            for (BindTarget b : bindings) {
                if (b.kind() != BindTarget.Kind.GYROSCOPE) {
                    continue;
                }
                org.joml.Vector3d p = JOMLConversion.atCenterOf(b.pos());
                double arm = p.distance(com);
                if (Double.isFinite(arm) && !(maxArm >= arm)) {
                    maxArm = arm;
                }
            }
            return maxArm;
        } catch (Throwable t) {
            return Double.NaN;
        }
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    private final com.helicopter.firecontrol.control.SwashplateV2 swashplateV2 =
            new com.helicopter.firecontrol.control.SwashplateV2();

    
    private long lastSwashV2LogMillis = 0L;

    
    private boolean swashV2WasApplying = false;

    
    private boolean swashV2ForceConflictWarned = false;

    
    private boolean pseudoV1SuppressedByV2Warned = false;

    






    private long lastHorizontalCapLogMs = 0L;

    
    private double lastSwashV2DesiredTiltDeg = Double.NaN;
    private double lastSwashV2AppliedTiltDeg = Double.NaN;
    private double lastSwashV2ThrustN = Double.NaN;
    private double lastSwashV2FullThrustN = Double.NaN;
    private double lastSwashV2MagnitudeN = Double.NaN;
    private double lastSwashV2DirectionDeg = Double.NaN;

    







    private void tickSwashplateV2(boolean isPilot) {
        
        if (!ENABLE_SWASHLATE_V2) {
            return;
        }
        
        if (ENABLE_MAGIC_FLIGHT) {
            return;
        }
        try {
            HandlingTuning.Snapshot cfg = HandlingTuning.get();
            if (cfg == null || !cfg.enableSwashplateV2) {
                if (swashV2WasApplying) {
                    swashV2WasApplying = false;
                    HelicopterFireControl.LOGGER.info(
                            "[倾斜盘v2] 已停止施力（配置关闭）@ {}", worldPosition);
                }
                
                swashplateV2.reset();
                return;
            }

            
            swashplateV2.configure(cfg.swashplateMaxDiscTiltDeg,
                    cfg.swashplateMaxHorizontalForceRatio, cfg.swashplateGain);

            boolean forceChannelOn = ENABLE_FORCE_VECTOR_THRUST || forceVectorModeThisTick;
            if (!com.helicopter.firecontrol.control.SwashplateV2.shouldRun(
                    true, true, isPilot, forceChannelOn)) {
                if (forceChannelOn && !swashV2ForceConflictWarned) {
                    swashV2ForceConflictWarned = true;
                    HelicopterFireControl.LOGGER.warn(
                            "[倾斜盘v2] force 通道已开（ENABLE_FORCE_VECTOR_THRUST/力向量模式），"
                                    + "本功能自动禁用（避免双份推力）@ {}", worldPosition);
                }
                swashV2WasApplying = false;
                return;
            }

            ServerSubLevel sl = lastSubLevel;
            if (sl == null) {
                swashV2Fail("子层级为空");
                return;
            }

            
            
            double[] intentUp = lastDesiredAttitudeUp;
            if (intentUp == null) {
                swashV2WasApplying = false;
                return;
            }
            double tiltDeg = com.helicopter.firecontrol.control.TiltLead
                    .tiltFromUpDeg(intentUp);
            double[] dir = com.helicopter.firecontrol.control.SwashplateV2
                    .directionFromUp(intentUp);

            
            double thrustN;
            double fullThrustN;
            double total = totalScaledThrustN();
            double p = shapedCollective01();
            
            
            
            
            if (Double.isFinite(weightCapFullThrustN) && weightCapFullThrustN > 1.0e-6
                    && Double.isFinite(p) && p > 1.0e-6) {
                fullThrustN = weightCapFullThrustN;
                thrustN = fullThrustN * p;
            } else if (Double.isFinite(total) && total > 1.0e-6
                    && Double.isFinite(p) && p > 1.0e-6) {
                thrustN = total;
                fullThrustN = total / p;
            } else {
                
                thrustN = (Double.isFinite(lastRequiredLift) && lastRequiredLift > 0.0
                        && Double.isFinite(p) && p > 0.0)
                        ? lastRequiredLift * p : 0.0;
                fullThrustN = (Double.isFinite(lastRequiredLift) && lastRequiredLift > 0.0)
                        ? lastRequiredLift : Double.NaN;
            }
            lastSwashV2ThrustN = thrustN;
            lastSwashV2FullThrustN = fullThrustN;

            
            com.helicopter.firecontrol.control.SwashplateV2.Result r = swashplateV2.step(
                    thrustN, fullThrustN, tiltDeg,
                    dir == null ? 0.0 : dir[0],
                    dir == null ? 0.0 : dir[2],
                    PSEUDO_SWASHPLATE_DT_SEC);

            if (r.justLatched) {
                warnSwashV2Latched(r.failStreak);
            }

            lastSwashV2DesiredTiltDeg = r.desiredTiltDeg;
            lastSwashV2AppliedTiltDeg = r.appliedTiltDeg;
            lastSwashV2MagnitudeN = r.magnitudeN;
            lastSwashV2DirectionDeg = r.directionDeg;

            
            if (r.wantApply) {
                
                
                
                
                final double hSpeed = sampleHorizontalSpeedMps();
                double hScale = com.helicopter.firecontrol.control.SwashplateV2
                        .horizontalCapForceScale(hSpeed, cfg.enableHorizontalCap,
                                cfg.horizontalCapMps, cfg.horizontalCapSoftness);
                
                
                
                hScale *= com.helicopter.firecontrol.control.WtSpeedGovernor
                        .forceScale(hSpeed, com.helicopter.firecontrol.control.WtSpeedGovernor.DEFAULT_TARGET_MPS);
                logHorizontalCap(r, hSpeed, hScale);
                
                
                
                
                
                
                double[] worldImpulse = {
                        r.forceWorld[0] * PSEUDO_SWASHPLATE_DT_SEC * hScale,
                        0.0,
                        r.forceWorld[2] * PSEUDO_SWASHPLATE_DT_SEC * hScale};
                
                
                double[] bc = balanceCenterPlot();
                org.joml.Vector3d com = new org.joml.Vector3d(
                        bc == null ? worldPosition.getX() + 0.5 : bc[0],
                        bc == null ? worldPosition.getY() + 0.5 : bc[1],
                        bc == null ? worldPosition.getZ() + 0.5 : bc[2]);
                QueuedForceGroup group =
                        sl.getOrCreateQueuedForceGroup(ForceGroups.PROPULSION.get());
                if (group == null || group.getForceTotal() == null) {
                    swashV2Fail("ForceGroup 不可用");
                    return;
                }
                
                
                group.getForceTotal().applyImpulseAtPoint(sl, com,
                        new org.joml.Vector3d(worldImpulse[0], worldImpulse[1],
                                worldImpulse[2]));
                swashV2WasApplying = true;
            } else if (r.ok()) {
                swashV2WasApplying = false;
            }

            logSwashplateV2(r);
        } catch (Throwable t) {
            
            swashV2WasApplying = false;
            swashV2Fail("异常: " + t.getClass().getSimpleName());
        }
    }

    





    private double sampleHorizontalSpeedMps() {
        try {
            ServerSubLevel sub = lastSubLevel;
            if (sub == null || sub.latestLinearVelocity == null) {
                return Double.NaN;
            }
            double vx = sub.latestLinearVelocity.x;
            double vz = sub.latestLinearVelocity.z;
            if (!Double.isFinite(vx) || !Double.isFinite(vz)) {
                return Double.NaN;
            }
            double s = Math.sqrt(vx * vx + vz * vz);
            return Double.isFinite(s) ? s : Double.NaN;
        } catch (Throwable t) {
            return Double.NaN;
        }
    }

    





    private void logHorizontalCap(com.helicopter.firecontrol.control.SwashplateV2.Result r,
                                 double horizontalSpeedMps, double forceScale) {
        if (!(forceScale < 1.0)) {
            return;                          
        }
        long now = System.currentTimeMillis();
        if (now - lastHorizontalCapLogMs < 1000L) {
            return;
        }
        lastHorizontalCapLogMs = now;
        HandlingTuning.Snapshot tune = HandlingTuning.get();
        HelicopterFireControl.LOGGER.info(
                "[水平] 速度={}m/s 上限={} 回压={}% 水平力={}N→{}N @ {}",
                fmtTwr(horizontalSpeedMps, "%.1f"),
                fmtTwr(tune.horizontalCapMps, "%.1f"),
                Math.round((1.0 - forceScale) * 100.0),
                fmtTwr(r.magnitudeN, "%.0f"),
                fmtTwr(r.magnitudeN * forceScale, "%.0f"),
                worldPosition);
    }

    
    private void swashV2Fail(String reason) {
        com.helicopter.firecontrol.control.SwashplateV2.Result r =
                swashplateV2.reportExternalFailure(reason);
        if (r.justLatched) {
            warnSwashV2Latched(r.failStreak);
        }
        logSwashplateV2(r);
    }

    
    private void warnSwashV2Latched(int failStreak) {
        HelicopterFireControl.LOGGER.warn(
                "[倾斜盘v2] 连续失败 {} 次，已自锁（本 tick 起不再施力；"
                        + "排查日志后重进世界/改开关恢复）@ {}",
                failStreak, worldPosition);
    }

    
    private void logSwashplateV2(
            @Nullable com.helicopter.firecontrol.control.SwashplateV2.Result r) {
        if (!SWASHLATE_V2_SANDBOX_LOG) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastSwashV2LogMillis < 1000L) {
            return;
        }
        lastSwashV2LogMillis = now;
        boolean applied = r != null && r.wantApply;
        String desired = (r == null || !Double.isFinite(r.desiredTiltDeg))
                ? "?" : f2(r.desiredTiltDeg);
        String appliedTilt = (r == null || !Double.isFinite(r.appliedTiltDeg))
                ? "?" : f2(r.appliedTiltDeg);
        String thrust = Double.isFinite(lastSwashV2ThrustN)
                ? String.format(java.util.Locale.ROOT, "%.0f", lastSwashV2ThrustN) : "?";
        String fullThrust = Double.isFinite(lastSwashV2FullThrustN)
                ? String.format(java.util.Locale.ROOT, "%.0f", lastSwashV2FullThrustN) : "?";
        String mag = (r == null || !Double.isFinite(r.magnitudeN))
                ? "0.0" : String.format(java.util.Locale.ROOT, "%.0f", r.magnitudeN);
        String dir = (r == null || !Double.isFinite(r.directionDeg))
                ? "?" : f2(r.directionDeg);
        HelicopterFireControl.LOGGER.info(
                "[倾斜盘v2] 期望倾={}° 推力={}N 水平={}N 方向={}° 作用={}"
                        + " @ {} 实际倾={}° 满推力={}N 自锁={}{}",
                desired, thrust, mag, dir, applied ? "是" : "否",
                worldPosition, appliedTilt, fullThrust,
                swashplateV2.isLatched() ? "是" : "否",
                (r == null || r.reason == null) ? "" : " 原因=" + r.reason);
    }

    





    private double totalScaledThrustN() {
        if (level == null) {
            return Double.NaN;
        }
        try {
            var thrusters = runtime().thrusters();
            if (thrusters.isEmpty()) {
                return Double.NaN;
            }
            double total = 0.0;
            int readable = 0;
            for (var t : thrusters) {
                Double th = safeScaledThrust(level.getBlockEntity(t.pos()));
                if (th == null) {
                    continue;
                }
                total += th;
                readable++;
            }
            if (readable != thrusters.size() || !Double.isFinite(total) || total < 0.0) {
                return Double.NaN;
            }
            return total;
        } catch (Throwable t) {
            return Double.NaN;
        }
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    private boolean forceVectorModeThisTick = false;

    
    private boolean forceVectorWasActive = false;

    
    private int forceVectorLinkedTargets = 0;

    









    private boolean cfcLinkVerified = false;

    
    private long cfcLinkAttemptTick = Long.MIN_VALUE;

    
    private long lastCfcLinkLogMillis = 0L;

    
    private final java.util.Set<BlockPos> cfcRelinkWarned = new java.util.HashSet<>();

    
    private final java.util.Set<BlockPos> forceVectorLinkWarned = new java.util.HashSet<>();

    
    private final java.util.Set<BlockPos> lastForceVectorTargets = new java.util.HashSet<>();

    
    private final java.util.Set<BlockPos> forceVectorWarned = new java.util.HashSet<>();

    
    private long lastForceVectorLogMillis = 0L;

    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    private enum ForceVectorPhase {
        
        IDLE,
        
        LEAD,
        
        FOLLOW,
        
        ALIGN
    }

    
    private ForceVectorPhase forceVectorPhase = ForceVectorPhase.IDLE;

    
    private int forceVectorPhaseTicks = 0;

    
    private double forceVectorLastForward = 0.0;
    private double forceVectorLastLateral = 0.0;

    
    @Nullable
    private double[] forceVectorLeadWorldDir = null;

    
    private static final double LEAD_FORCE_SCALE = 0.35;

    
    private static final int LEAD_TICKS = 6;

    
    private static final int FOLLOW_TICKS = 25;

    
    private static final int ALIGN_TICKS = 4;

    
    private static final double INPUT_CHANGE_EPS = 0.1;

    
    private void resetForceVectorSequence() {
        forceVectorPhase = ForceVectorPhase.IDLE;
        forceVectorPhaseTicks = 0;
        forceVectorLeadWorldDir = null;
        forceVectorLastForward = 0.0;
        forceVectorLastLateral = 0.0;
    }

    


















    private void ensureCfcLinks() {
        if (!ENABLE_FORCE_VECTOR_THRUST) { return; }   
        if (cfcLinkVerified || level == null || level.isClientSide) {
            return;
        }
        if (!com.helicopter.firecontrol.runtime.NeoForgeThrustSink.isFlightControlPresent()) {
            cfcLinkVerified = true;   
            return;
        }
        long now = level.getGameTime();
        if (cfcLinkAttemptTick != Long.MIN_VALUE && now - cfcLinkAttemptTick < 20L) {
            return;   
        }
        cfcLinkAttemptTick = now;

        java.util.List<BlockPos> gyros = new ArrayList<>();
        for (BindTarget b : bindings) {
            if (b.kind() == BindTarget.Kind.GYROSCOPE) {
                gyros.add(b.pos());
            }
        }
        if (gyros.isEmpty()) {
            cfcLinkVerified = true;   
            return;
        }

        int total = 0;
        int linked = 0;
        int relinkOk = 0;
        int relinkFail = 0;
        int unknown = 0;
        StringBuilder unresolved = new StringBuilder();
        for (BlockPos pos : gyros) {
            total++;
            com.helicopter.firecontrol.runtime.NeoForgeThrustSink.LinkCheck before =
                    com.helicopter.firecontrol.runtime.NeoForgeThrustSink
                            .linkState(level, pos, worldPosition);
            if (before.linked()) {
                linked++;
                continue;
            }
            
            boolean ok = com.helicopter.firecontrol.runtime.NeoForgeThrustSink
                    .linkThruster(level, pos, worldPosition);
            com.helicopter.firecontrol.runtime.NeoForgeThrustSink.LinkCheck after =
                    com.helicopter.firecontrol.runtime.NeoForgeThrustSink
                            .linkState(level, pos, worldPosition);
            if (after.linked()) {
                relinkOk++;
            } else {
                relinkFail++;
                if (after.state()
                        == com.helicopter.firecontrol.runtime.NeoForgeThrustSink.LinkState.UNKNOWN) {
                    unknown++;
                }
                if (unresolved.length() < 200) {
                    unresolved.append(" [").append(pos).append(':')
                            .append(before.state()).append("→").append(after.state())
                            .append(' ').append(after.detail()).append(']');
                }
                if (unknown == 0 && after.state()
                        != com.helicopter.firecontrol.runtime.NeoForgeThrustSink.LinkState.UNKNOWN
                        && cfcRelinkWarned.add(pos)) {
                    HelicopterFireControl.LOGGER.warn(
                            "[CFC] ★ link 重链失败 @ {} 原因={}（该桨可能不受火控接管）",
                            pos, after.detail());
                }
            }
        }

        
        if (unknown == 0) {
            cfcLinkVerified = true;
            if (relinkFail == 0) {
                
                forceVectorLinkWarned.clear();
            }
        }
        long nowMs = System.currentTimeMillis();
        boolean conclusive = unknown == 0;
        if (conclusive || nowMs - lastCfcLinkLogMillis >= 5000L) {
            lastCfcLinkLogMillis = nowMs;
            
            
            HelicopterFireControl.LOGGER.info(
                    "[CFC] link 校验：目标={} 已链接={} 重链成功={}{}{}",
                    total, linked + relinkOk, relinkOk,
                    relinkFail > 0 ? " 重链失败=" + relinkFail : "",
                    conclusive ? "" : " 状态未知=" + unknown + "（20tick后重试）" + unresolved);
        }
    }

    













    private boolean computeForceVectorMode(boolean isPilot) {
        forceVectorLinkedTargets = 0;
        if (!ENABLE_FORCE_VECTOR_THRUST || !isPilot) {
            return false;
        }
        if (level == null || lastSubLevel == null || currentFccSink == null) {
            return false;
        }
        if (!com.helicopter.firecontrol.runtime.NeoForgeThrustSink.isFlightControlPresent()) {
            return false;
        }
        int gyroTargets = 0;
        int linkedTargets = 0;
        for (BindTarget b : bindings) {
            if (b.kind() != BindTarget.Kind.GYROSCOPE) {
                continue;
            }
            gyroTargets++;
            if (!level.isLoaded(b.pos())) {
                return false;   
            }
            com.helicopter.firecontrol.runtime.NeoForgeThrustSink.LinkCheck check =
                    com.helicopter.firecontrol.runtime.NeoForgeThrustSink
                            .linkState(level, b.pos(), worldPosition);
            if (!check.linked()) {
                if (forceVectorLinkWarned.add(b.pos())) {
                    HelicopterFireControl.LOGGER.warn(
                            "[力向量] GYROSCOPE @ {} 未确认 CFC 接管（{}），"
                                    + "本 tick 回旧路径（不会出现「以为接管了」）",
                            b.pos(), check.detail());
                }
                return false;
            }
            linkedTargets++;
        }
        forceVectorLinkedTargets = linkedTargets;
        return gyroTargets > 0;
    }

    





    private boolean isForceVectorTarget(BlockPos pos) {
        if (!forceVectorModeThisTick || pos == null) {
            return false;
        }
        for (BindTarget b : bindings) {
            if (b.kind() == BindTarget.Kind.GYROSCOPE && b.pos().equals(pos)) {
                return true;
            }
        }
        return false;
    }

    








































    private void tickForceVectorThrust(boolean isPilot) {
        
        if (ENABLE_MAGIC_FLIGHT) {
            return;
        }
        boolean active = forceVectorModeThisTick && isPilot && currentFccSink != null;
        if (!active) {
            if (forceVectorWasActive) {
                forceVectorWasActive = false;
                HelicopterFireControl.LOGGER.info(
                        "[力向量] 退出力向量模式（回旧路径：整机倾斜 + 转速跟总距）@ {}",
                        worldPosition);
            }
            clearResidualForceVector();
            resetForceVectorSequence();
            return;
        }

        java.util.List<BlockPos> targets = new ArrayList<>();
        for (BindTarget b : bindings) {
            if (b.kind() != BindTarget.Kind.GYROSCOPE) {
                continue;
            }
            if (level == null || !level.isLoaded(b.pos())) {
                continue;
            }
            targets.add(b.pos());
        }
        if (targets.isEmpty()) {
            clearResidualForceVector();
            resetForceVectorSequence();
            return;
        }

        
        
        
        double p = shapedCollective01();
        if (!Double.isFinite(p) || p < 0.0) {
            p = 0.0;
        }
        double w = lastRequiredLift;
        if (!Double.isFinite(w) || w < 0.0) {
            w = 0.0;
        }
        double forward = clampUnit(flightController.getForwardInput());
        double lateral = clampUnit(flightController.getLateralInput());
        
        double maxTilt = com.helicopter.firecontrol.control.TiltFrame.MAX_TOTAL_TILT_DEG;

        
        double phiPitch = forward * maxTilt;   
        double phiRoll = lateral * maxTilt;    
        double thetaDeg = Math.hypot(phiPitch, phiRoll);   

        
        Object owner = lastSubLevel;
        double[] bodyUp = currentBodyUpVector();
        double[] normalUp = (owner == null) ? null
                : com.helicopter.firecontrol.control.AttitudeTarget.currentUpVector(owner);
        
        if (normalUp != null
                && com.helicopter.firecontrol.control.AttitudeTarget.isExpired(owner)) {
            normalUp = bodyUp;
        }
        double bodyTiltDeg = bodyUp == null ? Double.NaN
                : com.helicopter.firecontrol.control.TiltLead.tiltFromUpDeg(bodyUp);
        double[] thetaUp = tiltUpWorld(phiPitch, phiRoll);
        double errToTheta = (bodyUp == null || thetaUp == null)
                ? Double.NaN
                : com.helicopter.firecontrol.control.TiltLead.angleDeg(bodyUp, thetaUp);
        double errToNormal = (bodyUp == null || normalUp == null)
                ? Double.NaN
                : com.helicopter.firecontrol.control.TiltLead.angleDeg(bodyUp, normalUp);
        boolean noManeuver = Math.abs(forward) < 1.0e-6 && Math.abs(lateral) < 1.0e-6;

        
        
        
        boolean aligned;
        if (bodyUp == null) {
            aligned = true;            
        } else if (noManeuver) {
            aligned = true;            
        } else if (Double.isFinite(errToNormal)) {
            aligned = errToNormal <= ALIGN_TOL_DEG;
        } else if (Double.isFinite(errToTheta)) {
            aligned = errToTheta <= ALIGN_TOL_DEG;
        } else {
            aligned = false;
        }
        double phaseErrDeg = Double.isFinite(errToNormal) ? errToNormal : errToTheta;

        
        
        
        
        
        
        
        double[] orientation = currentOrientationQuat();   
        boolean poseOk = orientation != null && bodyUp != null && owner != null;
        boolean inputChanged = forceVectorPhase != ForceVectorPhase.IDLE
                && (Math.abs(forward - forceVectorLastForward) > INPUT_CHANGE_EPS
                || Math.abs(lateral - forceVectorLastLateral) > INPUT_CHANGE_EPS
                || forward * forceVectorLastForward < -1.0e-9
                || lateral * forceVectorLastLateral < -1.0e-9);
        String phaseEvent = null;

        if (!poseOk) {
            
            
            if (forceVectorPhase != ForceVectorPhase.IDLE) {
                phaseEvent = forceVectorPhase.name() + "→IDLE(姿态不可读，回落旧行为)";
            }
            forceVectorPhase = ForceVectorPhase.IDLE;
            forceVectorPhaseTicks = 0;
            forceVectorLeadWorldDir = null;
        } else if (noManeuver) {
            
            if (forceVectorPhase != ForceVectorPhase.IDLE) {
                phaseEvent = forceVectorPhase.name() + "→IDLE(无输入，桨盘回中)";
            }
            forceVectorPhase = ForceVectorPhase.IDLE;
            forceVectorPhaseTicks = 0;
            forceVectorLeadWorldDir = null;
        } else if (forceVectorPhase == ForceVectorPhase.IDLE || inputChanged) {
            
            if (forceVectorPhase != ForceVectorPhase.IDLE) {
                phaseEvent = forceVectorPhase.name() + "→LEAD(输入变化，序列重开)";
            }
            forceVectorPhase = ForceVectorPhase.LEAD;
            forceVectorPhaseTicks = 0;
            forceVectorLeadWorldDir = null;
        }
        forceVectorLastForward = forward;
        forceVectorLastLateral = lateral;

        
        ForceVectorPhase tickPhase = forceVectorPhase;

        
        double[] dir;
        double forceScale = 1.0;
        boolean gyroOverride = false;   
        if (!poseOk) {
            dir = new double[]{0.0, 1.0, 0.0};          
        } else {
            switch (forceVectorPhase) {
                case LEAD -> {
                    
                    dir = discDirLocal(phiPitch, phiRoll);
                    
                    forceScale = LEAD_FORCE_SCALE;
                    gyroOverride = true;
                    if (++forceVectorPhaseTicks >= LEAD_TICKS) {
                        
                        forceVectorLeadWorldDir =
                                com.helicopter.firecontrol.control.TiltLead.localDirToWorld(
                                        dir, orientation[0], orientation[1],
                                        orientation[2], orientation[3]);
                        phaseEvent = "LEAD→FOLLOW(桨盘锁定世界方向，机身开始跟)";
                        forceVectorPhase = ForceVectorPhase.FOLLOW;
                        forceVectorPhaseTicks = 0;
                    }
                }
                case FOLLOW -> {
                    
                    dir = forceVectorLeadWorldDir == null
                            ? new double[]{0.0, 1.0, 0.0}
                            : com.helicopter.firecontrol.control.TiltLead.worldDirToLocal(
                                    forceVectorLeadWorldDir, orientation[0], orientation[1],
                                    orientation[2], orientation[3]);
                    if (dir == null) {
                        dir = new double[]{0.0, 1.0, 0.0};
                    }
                    forceScale = 1.0;
                    
                    if (aligned || ++forceVectorPhaseTicks >= FOLLOW_TICKS) {
                        phaseEvent = "FOLLOW→ALIGN(" + (aligned ? "机身到位" : "超时") + ")";
                        forceVectorPhase = ForceVectorPhase.ALIGN;
                        forceVectorPhaseTicks = 0;
                        forceVectorLeadWorldDir = null;
                    }
                }
                case ALIGN -> {
                    
                    dir = new double[]{0.0, 1.0, 0.0};
                    if (++forceVectorPhaseTicks >= ALIGN_TICKS) {
                        phaseEvent = "ALIGN→IDLE(回中完成)";
                        forceVectorPhase = ForceVectorPhase.IDLE;
                        forceVectorPhaseTicks = 0;
                    }
                }
                default -> {
                    
                    dir = new double[]{0.0, 1.0, 0.0};
                }
            }
        }

        
        if (poseOk) {
            if (gyroOverride) {
                
                
                com.helicopter.firecontrol.control.AttitudeTarget.setCurrentUp(owner, bodyUp);
                attitudeTargetCleared = false;
                attitudeOwner = owner;
            } else if (normalUp != null) {
                
                
                
                com.helicopter.firecontrol.control.AttitudeTarget.setCurrentUp(owner, normalUp);
                attitudeTargetCleared = false;
                attitudeOwner = owner;
            }
        }

        double magnitude = w * p * forceScale;
        int n = targets.size();
        double[] perTarget = new double[]{
                dir[0] * magnitude / n, dir[1] * magnitude / n, dir[2] * magnitude / n};

        
        double[] discWorld = poseOk
                ? com.helicopter.firecontrol.control.TiltLead.localDirToWorld(
                        dir, orientation[0], orientation[1], orientation[2], orientation[3])
                : null;
        double discTiltDeg = discWorld == null ? Double.NaN
                : com.helicopter.firecontrol.control.TiltLead.tiltFromUpDeg(discWorld);
        
        double discRelBodyDeg =
                com.helicopter.firecontrol.control.TiltLead.tiltFromUpDeg(dir);

        
        int applied = 0;
        java.util.Set<BlockPos> written = new java.util.HashSet<>();
        for (BlockPos pos : targets) {
            com.helicopter.firecontrol.runtime.NeoForgeThrustSink.ApplyResult r =
                    currentFccSink.applyReporting(pos, perTarget, lastSubLevel);
            
            boolean throttleOk = com.helicopter.firecontrol.runtime.NeoForgeThrustSink
                    .setThrottle(level, pos, (float) p);
            if (r.forceApplied()) {
                applied++;
                written.add(pos);
            } else if (forceVectorWarned.add(pos)) {
                HelicopterFireControl.LOGGER.warn(
                        "[力向量] ★ 分配力下发失败 @ {} 原因={} 油门={}",
                        pos, r.reason(), throttleOk ? "OK" : "失败");
            }
        }

        
        for (BlockPos old : new ArrayList<>(lastForceVectorTargets)) {
            if (written.contains(old)) {
                continue;
            }
            com.helicopter.firecontrol.runtime.NeoForgeThrustSink.setThrottle(level, old, 0.0f);
            currentFccSink.applyReporting(old, new double[]{0.0, 0.0, 0.0}, lastSubLevel);
        }
        lastForceVectorTargets.clear();
        lastForceVectorTargets.addAll(written);

        
        if (!forceVectorWasActive) {
            forceVectorWasActive = true;
            HelicopterFireControl.LOGGER.info(
                    "[力向量] 进入力向量模式（桨盘领跑→陀螺仪跟随，稳态桨盘与机身持平）"
                            + " 桨数={} 档位倾角={}° 总距={} linked={} @ {}",
                    n, f2(maxTilt), f2(p), forceVectorLinkedTargets == n, worldPosition);
        }

        
        if (phaseEvent != null) {
            HelicopterFireControl.LOGGER.info(
                    "[桨盘时序] {} | 本tick阶段={} 桨盘倾角={}° 机身倾角={}° "
                            + "桨盘相对机身={}° 力={}(x{}) 总距={}",
                    phaseEvent, tickPhase,
                    Double.isFinite(discTiltDeg) ? f2(discTiltDeg) : "?",
                    Double.isFinite(bodyTiltDeg) ? f2(bodyTiltDeg) : "?",
                    f2(discRelBodyDeg),
                    f2(magnitude), f2(forceScale), f2(p));
        }

        
        long now = System.currentTimeMillis();
        if (now - lastForceVectorLogMillis >= 1000L) {
            lastForceVectorLogMillis = now;
            HelicopterFireControl.LOGGER.info(
                    "[力向量] 阶段={} 目标θ={}° 桨盘倾角={}° 机身倾角={}° 桨盘相对机身={}° "
                            + "推力=({}, {}, {}) linked={} 总距={} 误差={}° 桨数={} 已下发={}",
                    tickPhase,
                    f2(thetaDeg),
                    Double.isFinite(discTiltDeg) ? f2(discTiltDeg) : "?",
                    Double.isFinite(bodyTiltDeg) ? f2(bodyTiltDeg) : "?",
                    f2(discRelBodyDeg),
                    f2(perTarget[0]), f2(perTarget[1]), f2(perTarget[2]),
                    forceVectorLinkedTargets == n,
                    f2(p),
                    Double.isFinite(phaseErrDeg) ? f2(phaseErrDeg) : "?",
                    n, applied);
        }
    }

    


    private void clearResidualForceVector() {
        if (lastForceVectorTargets.isEmpty()) {
            return;
        }
        int n = lastForceVectorTargets.size();
        if (currentFccSink != null && level != null) {
            for (BlockPos pos : lastForceVectorTargets) {
                if (!level.isLoaded(pos)) {
                    continue;
                }
                com.helicopter.firecontrol.runtime.NeoForgeThrustSink.setThrottle(level, pos, 0.0f);
                currentFccSink.applyReporting(pos, new double[]{0.0, 0.0, 0.0}, lastSubLevel);
            }
        }
        lastForceVectorTargets.clear();
        lastForceVectorLogMillis = 0L;
        HelicopterFireControl.LOGGER.info(
                "[力向量] 已退出力向量模式，残留分配力清零（{} 个目标）", n);
    }

    








    private static final double ALIGN_TOL_DEG =
            com.helicopter.firecontrol.control.TiltLead.ALIGN_TOL_DEG;

    







    @Nullable
    private double[] currentBodyUpVector() {
        try {
            if (lastSubLevel == null) {
                return null;
            }
            var pose = lastSubLevel.logicalPose();
            if (pose == null || pose.orientation() == null) {
                return null;
            }
            org.joml.Vector3d up = pose.orientation()
                    .transform(new org.joml.Vector3d(0, 1, 0));
            double len = up.length();
            if (!Double.isFinite(len) || len < 1.0e-9) {
                return null;
            }
            return new double[]{up.x / len, up.y / len, up.z / len};
        } catch (Throwable t) {
            return null;
        }
    }

    













    private double currentBankDeg() {
        try {
            if (lastSubLevel == null) {
                return Double.NaN;
            }
            var pose = lastSubLevel.logicalPose();
            if (pose == null || pose.orientation() == null) {
                return Double.NaN;
            }
            org.joml.Vector3d right = pose.orientation()
                    .transform(new org.joml.Vector3d(1.0, 0.0, 0.0));
            double len = right.length();
            if (!Double.isFinite(len) || len < 1.0e-9) {
                return Double.NaN;
            }
            double y = Math.max(-1.0, Math.min(1.0, right.y / len));
            double bank = -Math.toDegrees(Math.asin(y));
            return Double.isFinite(bank) ? bank : Double.NaN;
        } catch (Throwable t) {
            return Double.NaN;
        }
    }

    






    private double currentBodyYawRateDegPerSec() {
        try {
            if (lastSubLevel == null) {
                return Double.NaN;
            }
            org.joml.Vector3d ang = lastSubLevel.latestAngularVelocity;
            if (ang == null) {
                return Double.NaN;
            }
            double[] up = currentBodyUpVector();
            if (up == null) {
                return Double.NaN;
            }
            double r = ang.dot(new org.joml.Vector3d(up[0], up[1], up[2]));
            double deg = Math.toDegrees(r);
            return Double.isFinite(deg) ? deg : Double.NaN;
        } catch (Throwable t) {
            return Double.NaN;
        }
    }

    










    @Nullable
    private double[] currentOrientationQuat() {
        if (lastSubLevel == null) {
            return null;
        }
        var pose = lastSubLevel.logicalPose();
        if (pose == null || pose.orientation() == null) {
            return null;
        }
        var q = pose.orientation();
        double qx = q.x();
        double qy = q.y();
        double qz = q.z();
        double qw = q.w();
        if (!Double.isFinite(qx) || !Double.isFinite(qy)
                || !Double.isFinite(qz) || !Double.isFinite(qw)) {
            return null;
        }
        return new double[]{qx, qy, qz, qw};
    }

    






    @Nullable
    private double[] tiltUpWorld(double phiPitchDeg, double phiRollDeg) {
        double[] nose = noseDirection();
        double fx = nose == null ? 0.0 : nose[0];
        double fz = nose == null ? -1.0 : nose[2];
        return com.helicopter.firecontrol.control.TiltLead
                .upTiltedInFrame(phiPitchDeg, phiRollDeg, fx, fz);
    }

    








    private double[] discDirLocal(double phiPitchDeg, double phiRollDeg) {
        double[] plotNose = noseDirectionRaw();
        double fx = plotNose == null ? 0.0 : plotNose[0];
        double fz = plotNose == null ? -1.0 : plotNose[2];
        double[] d = com.helicopter.firecontrol.control.TiltLead
                .upTiltedInFrame(phiPitchDeg, phiRollDeg, fx, fz);
        return d == null ? new double[]{0.0, 1.0, 0.0} : d;
    }

    private static double clampUnit(double v) {
        if (!Double.isFinite(v)) {
            return 0.0;
        }
        return Math.max(-1.0, Math.min(1.0, v));
    }

    
    private static String f2(double v) {
        return String.format(java.util.Locale.ROOT, "%.2f", v);
    }


    






















    private void pitchSignProbe(double errPitch, double pitchTilt, double[] current) {
        try {
            if (current == null) {
                return;
            }
            double curPitch = Math.toDegrees(
                    Math.asin(Math.max(-1.0, Math.min(1.0, current[1]))));
            long now = System.currentTimeMillis();
            boolean log = now - lastPitchSignLog >= 2000L;
            double delta = Double.isNaN(lastProbePitch) ? 0.0 : curPitch - lastProbePitch;
            if (log) {
                lastPitchSignLog = now;
                String verdict = "样本不足";
                if (Math.abs(delta) > 0.15 && Math.abs(pitchTilt) > 1.0) {
                    
                    verdict = (Math.signum(delta) == Math.signum(pitchTilt))
                            ? "★反向(异常)：命令下压但机身上仰，符号是反的"
                            : "同向(正常)";
                }
                HelicopterFireControl.LOGGER.info(
                        "[火控] 俯仰符号探针 误差={}° 命令倾角={}° 机身俯仰={}°"
                                + " 本窗口变化={}° → {}",
                        String.format(java.util.Locale.ROOT, "%.1f", errPitch),
                        String.format(java.util.Locale.ROOT, "%.1f", pitchTilt),
                        String.format(java.util.Locale.ROOT, "%.1f", curPitch),
                        String.format(java.util.Locale.ROOT, "%.2f", delta),
                        verdict);
            }
            lastProbePitch = curPitch;
        } catch (Throwable ignored) {
            
        }
    }

    











    private void logThrustTiltLimit(boolean isPilot) {
        if (!LOG_TWR_LIMIT || !isPilot) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastTwrLimitLogMillis < 1000L) {
            return;
        }
        lastTwrLimitLogMillis = now;
        try {
            String fail = null;

            
            double mass = Double.NaN;
            ServerSubLevel sl = lastSubLevel;
            if (sl == null) {
                fail = "子层级为空";
            } else {
                var md = sl.getMassTracker();
                if (md == null) {
                    fail = "无质量跟踪器";
                } else {
                    mass = md.getMass();
                    if (!Double.isFinite(mass) || mass <= 1.0e-9) {
                        fail = "质量无效";
                    }
                }
            }

            
            double totalThrust = 0.0;
            if (fail == null) {
                var thrusters = runtime().thrusters();
                if (thrusters.isEmpty()) {
                    fail = "无推力器";
                } else {
                    int readable = 0;
                    for (var t : thrusters) {
                        var be = level == null ? null : level.getBlockEntity(t.pos());
                        Double th = safeScaledThrust(be);
                        if (th == null) {
                            continue;
                        }
                        totalThrust += th;
                        readable++;
                    }
                    if (readable != thrusters.size()) {
                        fail = "有推力器读不到推力(" + readable + "/" + thrusters.size() + ")";
                    } else if (!Double.isFinite(totalThrust) || totalThrust <= 1.0e-6) {
                        fail = "总推力无效";
                    }
                }
            }

            
            double p = 0.0;
            if (fail == null) {
                p = com.helicopter.firecontrol.control.RotorThrottle.getOrInitial(controllerId);
                if (!Double.isFinite(p) || p <= 0.02) {
                    fail = "总距过低(" + fmtTwr(p * 100.0, "%.1f") + "%)";
                }
            }

            
            String tiltStr = "不可读";
            double[] bodyUp = currentBodyUpVector();
            if (bodyUp != null) {
                double cur = com.helicopter.firecontrol.control.TiltLead.tiltFromUpDeg(bodyUp);
                if (Double.isFinite(cur)) {
                    tiltStr = fmtTwr(cur, "%.1f") + "°";
                }
            }

            if (fail != null) {
                HelicopterFireControl.LOGGER.info(
                        "[头瞄] 推力倾角上限 取数失败 原因={}（当前倾角={}）", fail, tiltStr);
                return;
            }

            double maxThrust = totalThrust / p;
            double twr = maxThrust / (mass * TWR_GRAVITY);
            if (!Double.isFinite(twr) || twr <= 1.0) {
                HelicopterFireControl.LOGGER.info(
                        "[头瞄] 推力倾角上限=不可悬停 质量={}kg 满推力={}N T/W={} 当前倾角={}",
                        fmtTwr(mass, "%.0f"), fmtTwr(maxThrust, "%.0f"),
                        fmtTwr(twr, "%.2f"), tiltStr);
                return;
            }
            double limitDeg = Math.toDegrees(Math.acos(1.0 / twr));
            HelicopterFireControl.LOGGER.info(
                    "[头瞄] 推力倾角上限={}° 质量={}kg 满推力={}N T/W={} 当前倾角={}",
                    fmtTwr(limitDeg, "%.1f"), fmtTwr(mass, "%.0f"), fmtTwr(maxThrust, "%.0f"),
                    fmtTwr(twr, "%.2f"), tiltStr);
        } catch (Throwable t) {
            
            HelicopterFireControl.LOGGER.info(
                    "[头瞄] 推力倾角上限 取数失败 原因=异常:{}", t.toString());
        }
    }

    
    private static String fmtTwr(double v, String pattern) {
        
        if (!Double.isFinite(v)) {
            return "--";
        }
        return String.format(java.util.Locale.ROOT, pattern, v);
    }

    




    @Nullable
    private double[] currentForwardVector() {
        try {
            if (lastSubLevel == null) {
                return null;
            }
            var pose = lastSubLevel.logicalPose();
            if (pose == null || pose.orientation() == null) {
                return null;
            }
            org.joml.Vector3d fwd = pose.orientation()
                    .transform(new org.joml.Vector3d(0, 0, -1));
            if (!Double.isFinite(fwd.x) || !Double.isFinite(fwd.y) || !Double.isFinite(fwd.z)) {
                return null;
            }
            double len = fwd.length();
            if (len < 1.0e-9) {
                return null;
            }
            cachedForward.set(fwd.x / len, fwd.y / len, fwd.z / len);
            return new double[]{fwd.x / len, fwd.y / len, fwd.z / len};
        } catch (Throwable t) {
            return null;
        }
    }

    






















    @Nullable
    private double[] noseWorldVectorForHud() {
        double[] body = currentForwardVector();
        if (body != null && Double.isFinite(body[0]) && Double.isFinite(body[1])
                && Double.isFinite(body[2])) {
            return body;
        }
        double[] horizontal = noseDirection();
        if (horizontal != null && Double.isFinite(horizontal[0])
                && Double.isFinite(horizontal[2])) {
            return new double[]{horizontal[0], 0.0, horizontal[2]};
        }
        return null;
    }

    











    private double lockedNoseYawDeg(double fallbackDeg) {
        double[] dir = noseDirection();
        if (dir == null) {
            dir = currentForwardVector();
        }
        if (dir == null) {
            return fallbackDeg;
        }
        double yaw = Math.toDegrees(Math.atan2(dir[0], -dir[2]));
        return Double.isFinite(yaw) ? yaw : fallbackDeg;
    }

    


























    @Nullable
    private double[] desiredForwardVector() {
        
        final HandlingTuning.Snapshot tune = HandlingTuning.get();
        double forward = flightController.getForwardInput();
        double lateral = flightController.getLateralInput();

        boolean pointerMode = flightController.getMode()
                == com.helicopter.firecontrol.control.ControlMode.POINTER;

        
        
        if (pointerMode && this.headAimAwaitAligned) {
            boolean keepHolding = this.headAimAwaitTicks < HEAD_AIM_ALIGN_TIMEOUT_TICKS;
            if (keepHolding) {
                this.headAimAwaitTicks++;
            } else {
                this.headAimAwaitAligned = false;
                this.headAimAwaitTicks = 0;
                HelicopterFireControl.LOGGER.warn(
                        "[头瞄] 等待客户端相机对正超时（{} tick）→ 放弃对正，下 tick 起使用现有视线",
                        HEAD_AIM_ALIGN_TIMEOUT_TICKS);
            }
            this.headAimYawErrDeg = 0.0;
            this.headAimLookNormY = 0.0;
            this.lastWsPriorityWeight = 0.0;
            this.headAimActiveLatch = false;
            this.smoothedHeadAimYawErrDeg = 0.0;
            this.headAimYawChannel.reset();
            double[] hold = currentForwardVector();
            return hold;
        }

        
        
        double[] look = null;
        boolean lookFromClient = false;
        if (pointerMode) {
            look = freshClientLook();
            lookFromClient = look != null;
            if (look == null) {
                look = serverLookVector();
                if (look != null && !loggedHeadAimLookFallback) {
                    loggedHeadAimLookFallback = true;
                    HelicopterFireControl.LOGGER.warn(
                            "[头瞄] 客户端视线缺失（payload 未到或过期），"
                                    + "回退服务端 pilot.getLookAngle() —— 坐标系可能和机头错位");
                }
            }
        }

        
        
        
        double[] nose = noseDirection();
        
        
        diagTargetNose = nose == null ? null : new double[]{nose[0], nose[1], nose[2]};
        diagTargetRawPlot = diagNoseRawPlot == null ? null : new double[]{diagNoseRawPlot[0], diagNoseRawPlot[1], diagNoseRawPlot[2]};
        diagTargetNoseSubUuid = diagNoseSubUuid;
        diagTargetNoseSubText = diagNoseSubText;
        diagTargetNoseSubNull = diagNoseSubNull;
        double[] aimNose = nose;
        String noseSource = "nose";
        if (pointerMode && aimNose == null) {
            aimNose = currentForwardVector();
            noseSource = "facing";
            if (aimNose != null && !loggedHeadAimNoseFallback) {
                loggedHeadAimNoseFallback = true;
                HelicopterFireControl.LOGGER.info(
                        "[头瞄] 机头缺失（没配机头控制器、也没有 FACING），"
                                + "改用机身当前前向作为判据基准");
            }
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        com.helicopter.firecontrol.control.AttitudeAuthority.HeadAimChoice choice = null;
        if (pointerMode && look != null) {
            if (lookFromClient && clientLookIsWorld) {
                
                choice = new com.helicopter.firecontrol.control.AttitudeAuthority.HeadAimChoice(
                        look.clone(), "world-camera", Double.NaN, Double.NaN);
            } else if (lookFromClient) {
                double[] plotLook = clientLookPlotToWorld(look);
                choice = com.helicopter.firecontrol.control.AttitudeAuthority
                        .chooseHeadAimTarget(look, plotLook, aimNose, serverLookVector());
                if (!loggedHeadAimFrameAdoption) {
                    loggedHeadAimFrameAdoption = true;
                    HelicopterFireControl.LOGGER.warn(
                            "[头瞄] 坐标系采纳={} 夹角client={}° 夹角plot转world={}° 机头来源={}",
                            choice.adopted(), f1(choice.angleClientDeg()),
                            f1(choice.anglePlotDeg()), noseSource);
                }
                look = choice.target();   
            } else {
                
                choice = new com.helicopter.firecontrol.control.AttitudeAuthority.HeadAimChoice(
                        look.clone(), "server", Double.NaN, Double.NaN);
            }
        }

        
        double angleDeg = (look != null && aimNose != null)
                ? com.helicopter.firecontrol.control.HeadAim.angleBetweenDeg(
                        look[0], look[1], look[2], aimNose[0], aimNose[1], aimNose[2])
                : Double.NaN;
        
        
        boolean useHeadAim;
        if (!pointerMode || !Double.isFinite(angleDeg)) {
            useHeadAim = false;
            this.headAimActiveLatch = false;
        } else if (this.headAimActiveLatch) {
            useHeadAim = angleDeg >= 1.5;
            if (!useHeadAim) this.headAimActiveLatch = false;
        } else {
            useHeadAim = angleDeg > 3.0;
            if (useHeadAim) this.headAimActiveLatch = true;
        }

        
        long nowMs = System.currentTimeMillis();

        
        
        
        
        if (pointerMode && look != null && nowMs - lastHeadAimWorldLookLogMs >= 1000L) {
            lastHeadAimWorldLookLogMs = nowMs;
            String lookSource = (lookFromClient && clientLookIsWorld) ? "主相机" : "回退 player";
            HelicopterFireControl.LOGGER.info(
                    "[头瞄] 视线来源={} 世界=({},{},{}) 与机头夹角={}°",
                    lookSource, f2(look[0]), f2(look[1]), f2(look[2]), f1(angleDeg));
        }

        if (!pointerMode && !loggedHeadAimOff) {
            loggedHeadAimOff = true;
            HelicopterFireControl.LOGGER.info("[头瞄] 模式=关 俯仰目标=按键 偏航锁定=机头");
        }
        if (pointerMode && nowMs - lastHeadAimLogMs >= 1000L) {
            lastHeadAimLogMs = nowMs;
            double pitchTargetDeg = (useHeadAim && look != null)
                    ? Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, look[1]))))
                    : 0.0;
            HelicopterFireControl.LOGGER.info(
                    "[头瞄] 模式=开 俯仰目标={}° 偏航误差={}° 偏航指令={} 坡度={}° 采纳={} 机头来源={}",
                    f1(pitchTargetDeg),
                    f1(this.smoothedHeadAimYawErrDeg),
                    f2(this.lastHeadAimYawCmd),
                    f1(this.smoothedRollTiltDeg),
                    choice != null ? choice.adopted() : "none",
                    noseSource);
        }

        
        this.headAimYawErrDeg = 0.0;
        if (!pointerMode) {
            this.headAimModeWasOn = false;   
        }
        
        this.headAimLookNormY = 0.0;
        
        this.lastWsPriorityWeight = 0.0;

        if (useHeadAim && look != null) {
            
            
            
            
            
            
            
            
            
            
            
            
            
            double baseX = 0.0;
            double baseZ = -1.0;
            if (aimNose != null) {
                baseX = aimNose[0];
                baseZ = aimNose[2];
            } else {
                double[] curForward0 = currentForwardVector();
                if (curForward0 != null) {
                    baseX = curForward0[0];
                    baseZ = curForward0[2];
                }
            }
            
            
            
            
            
            
            
            
            
            
            
            double dpsi = 0.0;
            if (ENABLE_WT_HEAD_AIM && aimNose != null) {
                
                
                
                
                
                
                
                dpsi = com.helicopter.firecontrol.control.HeadAimDirector
                        .yawErrorDeg(aimNose[0], aimNose[1], aimNose[2],
                                look[0], look[1], look[2]);
                if (!this.headAimModeWasOn) {
                    this.headAimSwitchErrOffsetDeg = dpsi;
                    this.headAimModeWasOn = true;
                }
                if (Double.isFinite(dpsi) && Double.isFinite(this.headAimSwitchErrOffsetDeg)) {
                    dpsi = wrapDeg180(dpsi - this.headAimSwitchErrOffsetDeg);
                }
            }
            
            
            
            this.headAimYawErrDeg = dpsi;
            
            
            double lookLenSq = look[0] * look[0] + look[1] * look[1] + look[2] * look[2];
            double lookLen = Math.sqrt(Math.max(0.0, lookLenSq));
            this.headAimLookNormY = (lookLen > 1.0e-9 && Double.isFinite(lookLen))
                    ? Math.min(1.0, Math.abs(look[1]) / lookLen) : 1.0;

            double[] pitchTarget = com.helicopter.firecontrol.control.HeadAim
                    .pitchOnlyTarget(baseX, baseZ, look[0], look[1], look[2]);
            if (pitchTarget != null) {
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                
                double noseElevDeg = 0.0;
                double[] curForwardNow = currentForwardVector();
                if (curForwardNow != null) {
                    noseElevDeg = Math.toDegrees(Math.asin(
                            Math.max(-1.0, Math.min(1.0, curForwardNow[1]))));
                }
                double lookElevDeg = Math.toDegrees(Math.asin(
                        Math.max(-1.0, Math.min(1.0, pitchTarget[1]))));
                double wsWeight = com.helicopter.firecontrol.control.HeadAimPriority
                        .wsPriorityWeight(forward);
                this.lastWsPriorityWeight = wsWeight;
                if (wsWeight > 0.0) {
                    double newElevDeg = com.helicopter.firecontrol.control.HeadAimPriority
                            .blendedPitchElevDeg(lookElevDeg, noseElevDeg, forward,
                                    tune.wsPitch, tune.headAimMaxTilt);
                    
                    
                    double hx = pitchTarget[0];
                    double hz = pitchTarget[2];
                    double hl = Math.sqrt(hx * hx + hz * hz);
                    if (hl < 1.0e-9) {
                        
                        hx = baseX;
                        hz = baseZ;
                        hl = Math.sqrt(hx * hx + hz * hz);
                    }
                    if (hl >= 1.0e-9) {
                        double newElevRad = Math.toRadians(newElevDeg);
                        double cos = Math.cos(newElevRad);
                        if (nowMs - lastHeadAimWsBlendLogMs >= 1000L) {
                            lastHeadAimWsBlendLogMs = nowMs;
                            HelicopterFireControl.LOGGER.info(
                                    "[头瞄] W/S 优先 输入={} 权重={} 视线仰角={}° 机头仰角={}° → 目标仰角={}°",
                                    f2(forward), f2(wsWeight), f1(lookElevDeg),
                                    f1(noseElevDeg), f1(newElevDeg));
                        }
                        return new double[]{
                                hx / hl * cos,
                                Math.sin(newElevRad),
                                hz / hl * cos
                        };
                    }
                }
                return pitchTarget;
            }
            
            return null;
        }

        
        
        
        
        
        
        
        
        
        

        
        if (Math.abs(forward) < 1.0e-6 && Math.abs(lateral) < 1.0e-6) {
            return null;
        }

        
        
        
        
        if (nose == null) {
            return null;   
        }

        
        double curYaw = Math.toDegrees(Math.atan2(-nose[0], -nose[2]));

        
        
        
        
        double wantPitch = -forward * KEY_LOOK_AHEAD_DEG;
        double wantYaw = curYaw;

        double pr = Math.toRadians(wantPitch);
        double yr = Math.toRadians(wantYaw);
        double cp = Math.cos(pr);
        return new double[]{
                Math.sin(yr) * cp,
                Math.sin(pr),
                -Math.cos(yr) * cp
        };
    }

    




    @Nullable
    private double[] freshClientLook() {
        double[] dir = this.clientLookDir;
        if (dir == null || dir.length != 3) {
            return null;
        }
        long now = level == null ? 0L : level.getGameTime();
        if (now - this.clientLookGameTime > CLIENT_LOOK_FRESH_TICKS) {
            return null;
        }
        return dir;
    }

    









    private static final double KEY_LOOK_AHEAD_DEG = 25.0;

    
    private boolean attitudeTargetCleared = true;

    

    






    private double attitudeLiftScale = 1.0;

    
    private long lastLiftGateLogMs = 0L;
    private String lastLiftGateLog = "";

    
    private double smoothedPitchTiltDeg = 0.0;
    private double smoothedRollTiltDeg = 0.0;

    
    
    private Boolean lastAttitudePointerMode = null;

    
    private boolean headAimActiveLatch = false;

    
    private double keyAimPitchDeg = 0.0;
    
    private double keyAimRollDeg = 0.0;

    
    private double coordinatedTurnAssistDeg = 0.0;
    
    private long lastCoordinatedTurnAssistLogMs = 0L;
    
    private static final double KEY_AIM_RATE_DEG_PER_SEC = com.helicopter.firecontrol.control.KeyAimIntegrator.RATE_DEG_PER_SEC;
    
    private static final double KEY_AIM_RETURN_DEG_PER_SEC = com.helicopter.firecontrol.control.KeyAimIntegrator.RETURN_DEG_PER_SEC;

    
    private static double integrateKeyAim(double currentDeg, double input, double maxDeg, double dt) {
        return com.helicopter.firecontrol.control.KeyAimIntegrator
                .integrate(currentDeg, input, maxDeg, dt);
    }

    
    private static final double ATTITUDE_SMOOTH_DT_SECONDS = 0.05;

    





    private final com.helicopter.firecontrol.control.AttitudePID.Axis pitchAxis =
            new com.helicopter.firecontrol.control.AttitudePID.Axis();

    
    private final com.helicopter.firecontrol.control.AttitudePID.Axis rollAxis =
            new com.helicopter.firecontrol.control.AttitudePID.Axis();

    








    @Nullable
    private BlockPos noseHead = null;
    @Nullable
    private BlockPos noseTail = null;

    
    private boolean loggedNoseFacingFallback = false;

    





    public void setNoseBasis(@Nullable BlockPos head, @Nullable BlockPos tail) {
        this.noseHead = head == null ? null : head.immutable();
        this.noseTail = tail == null ? null : tail.immutable();
        
        this.loggedNoseFacingFallback = false;
        
        pitchAxis.reset();
        rollAxis.reset();
        setChanged();
        HelicopterFireControl.LOGGER.info(
                "[火控] 机头基准已设置 head={} tail={}", this.noseHead, this.noseTail);
    }

    
    @Nullable
    public BlockPos noseHeadPos() {
        return noseHead;
    }

    
    @Nullable
    public BlockPos noseTailPos() {
        return noseTail;
    }

    
























    @Nullable
    private double[] noseDirection() {
        double[] plot = noseDirectionRaw();
        if (plot == null) {
            return null;
        }
        diagNoseRawPlot = plot == null ? null : new double[]{plot[0], plot[1], plot[2]};
        double[] world = plotDirectionToWorld(plot);
        diagNose = world == null ? null : new double[]{world[0], world[1], world[2]};
        return world;
    }

    





    private double[] plotDirectionToWorld(double[] plot) {
        try {
            if (level == null) {
                return plot;
            }
            var sub = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, worldPosition);
            if (sub == null) {
                diagNoseSubText = "null";
                diagNoseSubUuid = null;
                diagNoseSubNull = true;
                return plot;   
            }
            diagNoseSubUuid = String.valueOf(sub.getUniqueId());
            diagNoseSubText = diagNoseSubUuid;
            diagNoseSubNull = false;
            var pose = sub.logicalPose();
            if (pose == null) {
                return plot;
            }
            var q = pose.orientation();
            if (q == null) {
                return plot;
            }
            
            var v = new org.joml.Vector3d(plot[0], plot[1], plot[2]);
            q.transform(v);
            double len = Math.sqrt(v.x * v.x + v.z * v.z);
            if (!Double.isFinite(len) || len < 1.0e-6) {
                return plot;   
            }
            return new double[]{v.x / len, 0.0, v.z / len};
        } catch (Throwable t) {
            return plot;
        }
    }

    









    @Nullable
    private double[] noseDirectionRaw() {
        try {
            
            if (noseHead != null && noseTail != null) {
                double dx = noseHead.getX() - noseTail.getX();
                double dz = noseHead.getZ() - noseTail.getZ();
                double len = Math.sqrt(dx * dx + dz * dz);
                if (len > 1.0e-6) {
                    return new double[]{dx / len, 0.0, dz / len};
                }
            }

            
            for (BindTarget t : bindings) {
                if (t.kind() != BindTarget.Kind.NOSE_MARKER) {
                    continue;
                }
                double dx = t.pos().getX() - worldPosition.getX();
                double dz = t.pos().getZ() - worldPosition.getZ();
                double len = Math.sqrt(dx * dx + dz * dz);
                if (len < 1.0e-6) {
                    continue;
                }
                return new double[]{dx / len, 0.0, dz / len};
            }

            
            
            
            
            
            
            
            var state = level == null ? null : level.getBlockState(worldPosition);
            if (state != null) {
                for (var prop : state.getProperties()) {
                    if (prop instanceof net.minecraft.world.level.block.state.properties.DirectionProperty dp) {
                        net.minecraft.core.Direction d = state.getValue(dp);
                        if (d.getAxis().isHorizontal()) {
                            if (!loggedNoseFacingFallback) {
                                loggedNoseFacingFallback = true;
                                HelicopterFireControl.LOGGER.warn(
                                        "[绑定] 机头基准缺失（没有头尾两点/机头控制器）→ "
                                                + "回退火控方块 FACING={}，前后左右方向可能是反的 @ {}",
                                        d, shortPos(worldPosition));
                            }
                            return new double[]{
                                    d.getStepX(), 0.0, d.getStepZ()
                            };
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            
        }
        return null;
    }

    
    private final org.joml.Vector3d cachedForward = new org.joml.Vector3d(0, 0, -1);

    
    @Nullable
    private org.joml.Quaterniond lastOrientation;

    







    
    private long lastQueuedForcesLogMs = 0L;

    






    private void logQueuedForces(@Nullable ServerSubLevel subLevel) {
        if (subLevel == null || level == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastQueuedForcesLogMs < 1000L) {
            return;
        }
        lastQueuedForcesLogMs = now;
        try {
            var groups = subLevel.getQueuedForceGroups();
            if (groups == null || groups.isEmpty()) {
                return;
            }
            StringBuilder sb = new StringBuilder("[力队列]");
            for (var e : groups.entrySet()) {
                var g = e.getValue();
                if (g == null || g.getForceTotal() == null) {
                    continue;
                }
                var ft = g.getForceTotal();
                var f = ft.getLocalForce();
                var t = ft.getLocalTorque();
                sb.append(' ').append(e.getKey() == null ? "?" : e.getKey().name().getString())
                        .append(" F=(").append(f == null ? "?" : f1(f.x()) + "," + f1(f.y()) + "," + f1(f.z()))
                        .append(") T=(").append(t == null ? "?" : f1(t.x()) + "," + f1(t.y()) + "," + f1(t.z()))
                        .append(") n=").append(g.getRecordedPointForces() == null ? 0 : g.getRecordedPointForces().size());
            }
            HelicopterFireControl.LOGGER.info("{}", sb);
        } catch (Throwable ignored) {
            
        }
    }

    private void sampleGyroInterference(ServerSubLevel subLevel) {
        try {
            var pose = subLevel.logicalPose();
            org.joml.Quaterniond now = pose == null ? null
                    : new org.joml.Quaterniond(pose.orientation());
            final boolean nowOk = now != null && isQuatFinite(now);
            final boolean lastOk = lastOrientation != null && isQuatFinite(lastOrientation);
            
            
            if (!nowOk || !lastOk) {
                lastOrientation = nowOk ? now : null;
                return;
            }
            
            double dot = Math.abs(now.x * lastOrientation.x + now.y * lastOrientation.y
                    + now.z * lastOrientation.z + now.w * lastOrientation.w);
            dot = Math.min(1.0, dot);
            double deltaDeg = Math.toDegrees(2.0 * Math.acos(dot));
            lastOrientation = now;

            boolean commanded = Math.abs(flightController.getLateralInput()) > 1.0e-6
                    || Math.abs(flightController.getYawInput()) > 1.0e-6;
            if (gyroArbiter.sampleInterference(commanded, deltaDeg)) {
                HelicopterFireControl.LOGGER.warn(
                        "[火控] 检测到姿态被外部强行抵消 @ {} —— 火控模式下持续有横移/偏航指令，"
                                + "但机身 1 秒内几乎未转动。最可能原因：aeroworks 陀螺仪仍在施力"
                                + "（setStabilizedPercent(0) 只改显示，不改物理）。"
                                + "如需真正关闭，需要断它的转速（setSpeed(0)）或加 mixin。",
                        worldPosition);
            }
        } catch (Throwable ignored) {
            
        }
    }

    
    private static boolean isQuatFinite(org.joml.Quaterniond q) {
        return Double.isFinite(q.x) && Double.isFinite(q.y)
                && Double.isFinite(q.z) && Double.isFinite(q.w);
    }

    
    private double lastRequiredLift = 0.0;

    
    private static final int STATUS_INTERVAL_TICKS = 2;   

    
    private long lastStatusTick = Long.MIN_VALUE;

    
    private static final int ACOUSTIC_INTERVAL_TICKS = 4;
    
    private static final double ACOUSTIC_RANGE = 48.0;
    
    private long lastAcousticTick = Long.MIN_VALUE;

    
    private boolean lastSentActive = false;

    














    private void clearStatusOnClient() {
        if (!lastSentActive) {
            return;   
        }
        long now = level.getGameTime();
        if (now - lastStatusTick < STATUS_INTERVAL_TICKS) {
            return;   
        }
        lastStatusTick = now;
        lastSentActive = false;

        net.neoforged.neoforge.network.PacketDistributor.sendToAllPlayers(
                new com.helicopter.firecontrol.network.FlightStatusPayload(
                        false,
                        statusModeCode(flightController.getMode()),
                        bindings.size(),
                        0,
                        false,
                        flightController.isLimitOverride(),
                        0,      
                        0,
                        "",
                        0,      
                        0,
                        0,      
                        0,
                        0,      
                        0,      
                        worldPosition,
                        false,  
                        
                        0, new String[0], new int[0], new int[0],
                        0, 0, "",
                        false, false,
                        
                        0, false, false, false, -1, -1,
                        Double.NaN, Double.NaN, Double.NaN,
                        
                        Float.NaN, Float.NaN, Float.NaN));
    }

    

    

























    private int collectivePercent() {        try {
            
            double p = com.helicopter.firecontrol.control.RotorThrottle
                    .getOrInitial(controllerId);
            if (!Double.isFinite(p)) {
                return 0;
            }
            return (int) Math.round(Math.max(0.0, Math.min(1.0, p)) * 100.0);
        } catch (Throwable t) {
            return 0;
        }
    }

    



    private int powerPercent() {
        try {
            double p = shapedCollective01();
            if (!Double.isFinite(p)) {
                return 0;
            }
            return (int) Math.round(Math.max(0.0, Math.min(1.0, p)) * 100.0);
        } catch (Throwable t) {
            return 0;
        }
    }

    















    private int leverPercent() {
        try {
            double p = com.helicopter.firecontrol.control.RotorThrottle
                    .getLeverOrInitial(controllerId);
            if (!Double.isFinite(p)) {
                return 0;
            }
            return (int) Math.round(Math.max(0.0, Math.min(1.0, p)) * 100.0);
        } catch (Throwable t) {
            return 0;
        }
    }

    














    private int leverRatePerSec(boolean isPilot) {
        try {
            if (!isPilot) {
                return 0;
            }
            double rate = com.helicopter.firecontrol.control.RotorThrottle
                    .leverRatePercentPerSecond(controllerId,
                            flightController.getVerticalInput());
            if (!Double.isFinite(rate)) {
                return 0;
            }
            return (int) Math.round(Math.max(-100.0, Math.min(100.0, rate)));
        } catch (Throwable t) {
            return 0;
        }
    }

    









































    private int holdCollectivePercent() {
        try {
            var thrusters = runtime().thrusters();
            if (thrusters.isEmpty()) {
                return 0;
            }
            
            double need = lastRequiredLift;
            if (need <= 1.0e-9) {
                return 0;
            }

            
            
            
            
            
            
            double totalThrust = 0.0;
            int withReading = 0;
            for (var t : thrusters) {
                net.minecraft.world.level.block.entity.BlockEntity be =
                        level == null ? null : level.getBlockEntity(t.pos());
                Double thrust = safeScaledThrust(be);
                if (thrust == null) {
                    continue;
                }
                totalThrust += thrust;
                withReading++;
            }
            double p = com.helicopter.firecontrol.control.RotorThrottle
                    .getOrInitial(controllerId);
            if (withReading == thrusters.size()
                    && totalThrust > 1.0e-6
                    && Double.isFinite(p) && p > 1.0e-6) {
                double hold = p * need / totalThrust;
                return (int) Math.round(Math.max(0.0, Math.min(1.0, hold)) * 100.0);
            }

            
            
            
            
            double maxTotal = 0.0;
            for (var t : thrusters) {
                maxTotal += t.maxThrust();
            }
            if (maxTotal <= 1.0e-9) {
                return 0;
            }
            return (int) Math.round(Math.min(1.0, need / maxTotal) * 100.0);
        } catch (Throwable t) {
            return 0;
        }
    }

    




















    private int rpmPercent() {
        try {
            double maxRate = 0.0;
            for (var t : runtime().thrusters()) {
                net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(t.pos());
                if (be == null) {
                    continue;
                }
                Double rate = safePropellerRate(be);
                if (rate != null && rate > maxRate) {
                    maxRate = rate;
                }
            }
            if (maxRate <= 0.0) {
                return 0;
            }
            return (int) Math.round(Math.min(1.0, maxRate / PROP_FULL_RATE) * 100.0);
        } catch (Throwable t) {
            return 0;
        }
    }

    
    private static final double PROP_FULL_RATE = 256.0 * 360.0 / 60.0 / 20.0;   

    
    private static final double RPM_TO_RAD_PER_TICK = 360.0 / 60.0 / 20.0;      

    











    @Nullable
    private static Double safePropellerRate(net.minecraft.world.level.block.entity.BlockEntity be) {
        
        try {
            var m = be.getClass().getMethod("getClampedRotationRate");
            Object v = m.invoke(be);
            if (v instanceof Number num) {
                return Math.abs(num.doubleValue());
            }
        } catch (NoSuchMethodException ignored) {
            
        } catch (Throwable ignored) {
            
        }

        
        try {
            var m = be.getClass().getMethod("getSpeed");
            Object v = m.invoke(be);
            if (v instanceof Number num) {
                return Math.abs(num.doubleValue()) * RPM_TO_RAD_PER_TICK;
            }
        } catch (Throwable ignored) {
            
        }
        return null;
    }

    






















    @Nullable
    
    private static int statusModeCode(ControlMode m) {
        if (m == null) return 0;
        return m == ControlMode.KEYBOARD ? 1 : (m == ControlMode.WT_AUTO ? 2 : 0);
    }

    private static Double safeScaledThrust(net.minecraft.world.level.block.entity.BlockEntity be) {
        if (be == null) {
            return null;
        }
        try {
            var m = be.getClass().getMethod("getScaledThrust");
            Object v = m.invoke(be);
            if (v instanceof Number num) {
                double d = Math.abs(num.doubleValue());
                return Double.isFinite(d) ? d : null;
            }
        } catch (NoSuchMethodException ignored) {
            
        } catch (Throwable ignored) {
            
        }
        return null;
    }

    













    private void sendStatusToPilot(@Nullable Player pilot, boolean isPilot) {
        long now = level.getGameTime();

        
        
        
        
        
        
        
        
        if (!(pilot instanceof net.minecraft.server.level.ServerPlayer serverPlayer)) {
            
            lastBalanceNoticeTick = Long.MIN_VALUE;
            clearStatusOnClient();
            return;
        }

        if (lastStatusTick != Long.MIN_VALUE
                && now - lastStatusTick < STATUS_INTERVAL_TICKS) {
            return;
        }
        lastStatusTick = now;

        int totalBindings = bindings.size();
        
        
        
        int mode = statusModeCode(flightController.getMode());

        int activeThrusters = runtime().thrusters().size();
        
        
        boolean active = isPilot && activeThrusters > 0;

        
        lastSentActive = active;

        
        WeaponHud wpHud = weaponHudSnapshot();

        
        DirectorHud dirHud = directorHudSnapshot(serverPlayer);

        
        
        double[] noseHud = noseWorldVectorForHud();
        float noseX = Float.NaN;
        float noseY = Float.NaN;
        float noseZ = Float.NaN;
        if (noseHud != null) {
            noseX = (float) noseHud[0];
            noseY = (float) noseHud[1];
            noseZ = (float) noseHud[2];
        }

        com.helicopter.firecontrol.network.FlightStatusPayload payload =
                new com.helicopter.firecontrol.network.FlightStatusPayload(
                        active,
                        mode,
                        totalBindings,
                        activeThrusters,
                        flightController.isFreeLookActive(),
                        flightController.isLimitOverride(),
                        balanceStatusCode(),
                        balancePercent(),
                        balanceHintText(),
                        collectivePercent(),
                        holdCollectivePercent(),
                        powerPercent(),
                        rpmPercent(),
                        leverPercent(),
                        leverRatePerSec(isPilot),
                        worldPosition,
                        flightController.isAltitudeLocked(),
                        wpHud.count(),
                        wpHud.names(),
                        wpHud.states(),
                        wpHud.cooldownMs(),
                        wpHud.readyCount(),
                        wpHud.maxCooldownMs(),
                        wpHud.statusText(),
                        wpHud.hasMachineGun(),
                        wpHud.hasRocket(),
                        dirHud.count(),
                        dirHud.locked(),
                        dirHud.targetValid(),
                        dirHud.hasDirector(),
                        dirHud.qualityPercent(),
                        dirHud.distanceM(),
                        dirHud.targetX(),
                        dirHud.targetY(),
                        dirHud.targetZ(),
                        
                        noseX, noseY, noseZ);

        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(serverPlayer, payload);

        
        notifyBalanceIfNeeded(serverPlayer, payload);
    }

    

    





    private int balanceStatusCode() {
        var diag = runtime().balanceDiagnosis();
        if (diag == null) {
            return 0;
        }
        return switch (diag.status()) {
            case NO_THRUSTERS -> 0;
            case OK -> 1;
            case MARGINAL -> 2;
            case FAILED -> 3;
        };
    }

    
    private int balancePercent() {
        var diag = runtime().balanceDiagnosis();
        if (diag == null) {
            return 0;
        }
        double m = diag.margin();
        
        m = Math.max(-1.0, Math.min(1.0, m));
        return (int) Math.round(m * 100.0);
    }

    
    private String balanceHintText() {
        var diag = runtime().balanceDiagnosis();
        if (diag == null || diag.hint() == null) {
            return "";
        }
        return diag.hint();
    }

    
    private long lastBalanceNoticeTick = Long.MIN_VALUE;

    









    public static final int BALANCE_NOTICE_ONCE = 0;
    public static final int BALANCE_NOTICE_ALWAYS = 1;
    public static final int BALANCE_NOTICE_OFF = 2;
    
    public static final int BALANCE_NOTICE_MODE = BALANCE_NOTICE_ONCE;

    
    private static final int BALANCE_NOTICE_INTERVAL = 20 * 5;

    









    private void notifyBalanceIfNeeded(net.minecraft.server.level.ServerPlayer player,
                                       com.helicopter.firecontrol.network.FlightStatusPayload payload) {
        if (!payload.balanceNeedsAttention()) {
            return;
        }
        if (BALANCE_NOTICE_MODE == BALANCE_NOTICE_OFF) {
            return;
        }
        long now = level.getGameTime();
        if (BALANCE_NOTICE_MODE == BALANCE_NOTICE_ONCE) {
            
            if (lastBalanceNoticeTick != Long.MIN_VALUE) {
                return;
            }
        } else if (lastBalanceNoticeTick != Long.MIN_VALUE
                && now - lastBalanceNoticeTick < BALANCE_NOTICE_INTERVAL) {
            return;
        }
        lastBalanceNoticeTick = now;

        var hint = payload.asPlayerHint();
        if (hint != null) {
            player.displayClientMessage(hint, true);   
        }
    }

    








    private static String targetId(BlockPos p) {
        return p.getX() + "," + p.getY() + "," + p.getZ();
    }

    


    private void cutAllThrust(ServerSubLevel sl) {
        if (runtime == null) return;
        if (sl == null) return;   
        QueuedForceGroup group = sl.getOrCreateQueuedForceGroup(ForceGroups.PROPULSION.get());
        org.joml.Vector3d zero = new org.joml.Vector3d();
        for (com.helicopter.firecontrol.control.FlightRuntime.Thruster t : runtime.thrusters()) {
            org.joml.Vector3d localPos = JOMLConversion.atCenterOf(t.pos());
            group.applyAndRecordPointForce(localPos, zero);
        }
    }

    






















    






    private static boolean isSubLevelUnusable(@Nullable ServerSubLevel subLevel) {
        if (subLevel == null) {
            return true;
        }
        try {
            if (subLevel.isRemoved()) {
                return true;
            }
            var md = subLevel.getMassTracker();
            if (md == null) {
                return true;
            }
            return md.isInvalid();
        } catch (Throwable t) {
            
            return true;
        }
    }

    private boolean cutAllPersistentAndVerify(@Nullable ServerSubLevel sl, String reason) {
        
        
        
        forceVectorWasActive = false;
        lastForceVectorTargets.clear();

        
        if (sl != null) {
            try {
                cutAllThrust(sl);
            } catch (Throwable t) {
                HelicopterFireControl.LOGGER.error(
                        "[火控] ★★ {}：cutAllThrust 失败 {}", reason, t.toString());
            }
        }

        
        
        
        
        FlightRuntime.ThrustSink sink = sinkOrCreate();
        if (sink == null) {
            
            if (cleanupLogCounter++ % 40 == 0) {
                HelicopterFireControl.LOGGER.error(
                        "[火控] ★★ {}：sink 不可用，**无法验证**持久分配力已清零，将继续重试", reason);
            }
            return false;
        }

        boolean verified = false;
        FlightRuntime.ThrustSink.ClearVerify cv = null;
        try {
            cv = sink.clearAndVerifyZeroed();
            verified = cv != null && cv.allZeroed();
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.error(
                    "[火控] ★★ {}：持久清零验证抛异常 {}", reason, t.toString());
        }

        
        long n = cleanupLogCounter++;
        if (verified) {
            if (n % 40 == 0) {
                HelicopterFireControl.LOGGER.info(
                        "[火控] {}：已清零持久分配力并验证为 0 {}", reason,
                        cv == null ? "(无结果)" : cv.summary());
            }
        } else if (n % 20 == 0) {
            HelicopterFireControl.LOGGER.error(
                    "[火控] ★★ {}：持久分配力清零未通过验证，将继续重试 —— {}", reason,
                    cv == null ? "(无结果)" : cv.describe());
        }
        return verified;
    }

    







    public void applyClientInput(com.helicopter.firecontrol.network.FlightInputPayload p) {
        FlightController fc = this.flightController;

        
        if (p.freeLook()) {
            fc.pressFreeLook();
        } else if (fc.isFreeLookActive()) {
            fc.releaseFreeLook();
        }

        
        boolean enteredPointerAwait = false;
        if (p.toggleMode()) {
            boolean changed = fc.toggleMode();
            if (changed) {
                ControlMode nowMode = fc.getMode();
                HelicopterFireControl.LOGGER.info("[火控] H 键 -> {}", nowMode.label());
                HelicopterFireControl.LOGGER.info(nowMode.isHeadAimOn()
                        ? "[头瞄] 模式=开 俯仰目标=视线 偏航锁定=机头"
                        : "[头瞄] 模式=关 俯仰目标=按键 偏航锁定=机头");
                this.headAimModeWasOn = false;
                this.headAimSwitchErrOffsetDeg = 0.0;
                this.headAimYawErrDeg = 0.0;
                if (nowMode.isHeadAimOn()) {
                    
                    this.headAimAwaitAligned = true;
                    this.headAimAwaitTicks = 0;
                    enteredPointerAwait = true;
                    this.headAimYawChannel.reset();
                    this.smoothedHeadAimYawErrDeg = 0.0;
                    HelicopterFireControl.LOGGER.info("[头瞄] 等待客户端主相机对正机头（偏航+俯仰）");
                } else {
                    this.headAimAwaitAligned = false;
                    this.headAimAwaitTicks = 0;
                }
            }
        }

        
        
        
        
        
        
        
        if (p.toggleLimitOverride()) {
            fc.toggleLimitOverride();
        }

        
        if (!p.freeLook()) {
            boolean acceptLook = true;
            
            
            if (fc.getMode() == ControlMode.POINTER && this.headAimAwaitAligned) {
                if (!enteredPointerAwait && p.pointerAligned()) {
                    this.headAimAwaitAligned = false;
                    this.headAimAwaitTicks = 0;
                    this.headAimModeWasOn = false;
                    this.headAimSwitchErrOffsetDeg = 0.0;
                    this.headAimYawChannel.reset();
                    this.smoothedHeadAimYawErrDeg = 0.0;
                    HelicopterFireControl.LOGGER.info(
                            "[头瞄] 客户端主相机已对正机头（偏航+俯仰）→ 开始采信视线");
                } else {
                    acceptLook = false;
                }
            }
            if (acceptLook) {
                double pitchDeg = Math.toDegrees(Math.asin(
                        Math.max(-1.0, Math.min(1.0, p.lookY()))));
                
                
                double lookYawDeg = Math.toDegrees(Math.atan2(p.lookX(), -p.lookZ()));
                fc.setPointerTarget(pitchDeg, lockedNoseYawDeg(lookYawDeg));

                
                
                this.clientLookIsWorld = p.lookIsWorld();

                
                
                
                double lx = p.lookX();
                double ly = p.lookY();
                double lz = p.lookZ();
                double len = Math.sqrt(lx * lx + ly * ly + lz * lz);
                if (Double.isFinite(len) && len > 1.0e-9) {
                    this.clientLookDir = new double[]{lx / len, ly / len, lz / len};
                    this.clientLookGameTime = level == null ? 0L : level.getGameTime();
                }
            }
        }

        
        
        
        
        
        
        
        
        
        
        if (p.thrustDelta() != 0.0f && !fc.isAltitudeLocked()) {
            fc.adjustThrustMultiplier(p.thrustDelta());
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        if (p.verticalInput() != 0.0f) {
            if (fc.isAltitudeLocked()) {
                fc.cancelAltitudeLock();
                if (!verticalUnlockLogged) {
                    verticalUnlockLogged = true;
                    HelicopterFireControl.LOGGER.info(
                            "[火控] 手动升降输入解除高度锁定（旧行为会把升降输入整段丢弃）");
                }
            }
            fc.setVerticalInput(p.verticalInput());
        } else {
            
            fc.setVerticalInput(0.0f);
        }

        
        if (p.scrollDelta() != 0.0f) {
            double currentAlt = this.worldPosition.getY();
            fc.scrollAltitude(p.scrollDelta(), currentAlt);
        }

        
        
        
        
        
        
        
        
        
        
        
        HandlingTuning.Snapshot shapeTune = HandlingTuning.get();
        final boolean shapeADQE = shapeTune.enableInputShaping || shapeTune.enableLateralYawShaping;
        if (shapeADQE) {
            if (!fc.isFreeLookActive()) {
                
                
                inputShapeTargetAD = clampUnit(p.lateralInput());
                inputShapeTargetQE = clampUnit(p.yawInput());
                if (shapeTune.enableInputShaping) {
                    inputShapeTargetWS = clampUnit(p.forwardInput());
                }
            }
        }
        if (!shapeTune.enableInputShaping) {
            fc.setForwardInput(p.forwardInput());
        }
        if (!shapeADQE) {
            fc.setLateralInput(p.lateralInput());
            fc.setYawInput(p.yawInput());
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        if (p.tiltPresetToggle()) {
            tiltPresetIndex = (tiltPresetIndex + 1)
                    % com.helicopter.firecontrol.control.AttitudePID.TILT_PRESETS.length;
            double deg = com.helicopter.firecontrol.control.AttitudePID.TILT_PRESETS[tiltPresetIndex];
            HelicopterFireControl.LOGGER.info("[火控] 倾角档位 -> {}°", deg);
            var pilotNow = resolvePilot();
            if (pilotNow != null) {
                pilotNow.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                                String.format(java.util.Locale.ROOT,
                                        "§b[火控] 倾角档位 -> §f%.1f°", deg)), true);
            }
        }
    }

    





    private int tiltPresetIndex = 0;

    
    public double currentMaxTiltDeg() {
        var presets = com.helicopter.firecontrol.control.AttitudePID.TILT_PRESETS;
        int i = Math.max(0, Math.min(presets.length - 1, tiltPresetIndex));
        return presets[i];
    }

    

    











    @Deprecated
    public boolean isBindingMode() {
        return false;
    }

    


    @Deprecated
    public void setBindingMode(boolean value) {
        
    }

    


    
    private String autoYawTailStateForLog() {
        try {
            if (level != null) {
                for (BindTarget bt : bindings) {
                    if (bt == null) {
                        continue;
                    }
                    net.minecraft.world.level.block.entity.BlockEntity tbe = level.getBlockEntity(bt.pos());
                    if (tbe instanceof HfcPropellerBearingBlockEntity) {
                        return com.helicopter.firecontrol.block.RotorTopology.controlStateFor(tbe);
                    }
                }
            }
        } catch (Throwable ignored) {
            return "UNKNOWN";
        }
        return "NO_TAIL";
    }

    




    private static BlockEntity weaponProbe(Level level, BlockPos pos) {
        try {
            return com.helicopter.firecontrol.compat.MianbaoWeaponCompat.probe(level, pos);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public BindTarget.Result bindAt(Level level, BlockPos targetPos) {
        if (targetPos.equals(this.worldPosition)) {
            return BindTarget.Result.failed("§c不能绑定火控自身");
        }

        BlockState targetState = level.getBlockState(targetPos);
        BindTarget.Kind kind = BindTarget.classify(targetState);
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[绑定诊断] bindAt 目标 {} 方块={} 判定类型={}",
                targetPos, net.minecraft.core.registries.BuiltInRegistries.BLOCK
                        .getKey(targetState.getBlock()), kind);

        
        
        
        
        
        
        
        
        
        net.minecraft.world.level.block.entity.BlockEntity targetBe = weaponProbe(level, targetPos);

        
        
        
        
        
        
        
        if (com.helicopter.firecontrol.compat.TaovWeaponCompat.isDirector(targetBe)) {
            BindTarget director = BindTarget.capture(level, targetPos, BindTarget.Kind.UNKNOWN);
            
            BindTarget duplicate = null;
            for (BindTarget existing : directorBindings) {
                if (existing.sameIdentity(director)) {
                    duplicate = existing;
                    break;
                }
            }
            if (duplicate != null) {
                directorBindings.remove(duplicate);
                this.setChanged();
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                        "[导演机] 解绑={} 剩余导演机={}",
                        duplicate.identityString(), directorBindings.size());
                return BindTarget.Result.success(
                        "§7已解绑导演机 @ " + shortPos(targetPos)
                                + "（剩 " + directorBindings.size() + " 个）");
            }
            directorBindings.add(director);
            this.setChanged();
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[导演机] 绑定={} 槽位={} 类={}",
                    director.identityString(),
                    com.helicopter.firecontrol.binding.BindingSlot.DIRECTOR.displayName(),
                    targetBe == null ? "<null>" : targetBe.getClass().getName());
            return BindTarget.Result.success(
                    "§a已绑定 " + com.helicopter.firecontrol.binding.BindingSlot.DIRECTOR.displayName()
                            + " @ " + shortPos(targetPos)
                            + "（共 " + directorBindings.size() + " 个）");
        }

        if (com.helicopter.firecontrol.compat.TaovWeaponCompat.isWeapon(targetBe)) {
            BindTarget weapon = BindTarget.capture(level, targetPos, BindTarget.Kind.UNKNOWN);
            
            
            
            
            BindTarget duplicate = null;
            for (BindTarget existing : weaponBindings) {
                if (existing.sameIdentity(weapon)) {
                    duplicate = existing;
                    break;
                }
            }
            if (duplicate != null) {
                weaponBindings.remove(duplicate);
                this.setChanged();
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                        "[武器] 解绑={} 剩余武器={}", duplicate.identityString(), weaponBindings.size());
                return BindTarget.Result.success(
                        "§7已解绑武器 @ " + shortPos(targetPos)
                                + "（剩 " + weaponBindings.size() + " 个）");
            }
            weaponBindings.add(weapon);
            this.setChanged();
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[武器] 绑定={} 槽位={} 名称={} 类={}",
                    weapon.identityString(),
                    com.helicopter.firecontrol.binding.BindingSlot.WEAPON.displayName(),
                    com.helicopter.firecontrol.compat.TaovWeaponCompat.describe(targetBe),
                    targetBe == null ? "<null>" : targetBe.getClass().getName());
            return BindTarget.Result.success(
                    "§a已绑定 " + com.helicopter.firecontrol.binding.BindingSlot.WEAPON.displayName()
                            + " @ " + shortPos(targetPos)
                            + "（共 " + weaponBindings.size() + " 个）§b(左键开火)");
        }

        if (kind == BindTarget.Kind.UNKNOWN) {
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[绑定] 目标 {} 校验=拒绝(方块不可绑定)", BindTarget.describeAt(level, targetPos));
            return BindTarget.Result.failed("§c该方块不可绑定（支持螺旋桨 / 陀螺仪 / 坐垫 / 武器 / 导演机 / 机头控制器）");
        }

        
        
        
        
        
        
        
        
        BindTarget candidate = BindTarget.capture(level, targetPos, kind);
        for (BindTarget existing : bindings) {
            if (existing.sameIdentity(candidate)) {
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                        "[绑定] 目标 {} 校验=拒绝(重复绑定)", candidate.identityString());
                return BindTarget.Result.failed("§e该方块已经绑定过了");
            }
        }
        
        

        
        
        
        
        
        
        
        
        
        if (HfcRotors.isOurRotor(level.getBlockEntity(targetPos))) {
            
            bindings.add(candidate);
            HfcRotors.bind(level.getBlockEntity(targetPos), controllerId);
            
            RotorTopology.registerController(this);
            
            
            com.helicopter.firecontrol.control.RotorThrottle.register(controllerId);
            this.setChanged();
            this.sync();
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[绑定] 目标 {} 校验=通过", candidate.identityString());
            
            
            
            
            if (kind == BindTarget.Kind.PROPELLER_TILTED) {
                try {
                    double relX = targetPos.getX() - worldPosition.getX();
                    double relZ = targetPos.getZ() - worldPosition.getZ();
                    net.minecraft.core.Direction facing = BindTarget.readDirection(targetState);
                    if (facing == null) {
                        facing = candidate.facing();
                    }
                    double thrustX = facing == null ? 0.0 : facing.getStepX();
                    double thrustZ = facing == null ? 0.0 : facing.getStepZ();
                    double arm = com.helicopter.firecontrol.control.YawThrust
                            .yawMomentArm(relX, relZ, thrustX, thrustZ);
                    double sign = com.helicopter.firecontrol.control.YawThrust
                            .momentArmSign(arm);
                    boolean autoSign = HandlingTuning.get().tailRotorAutoSign;
                    String verdict = sign > 0.0 ? "+出力（正转）"
                            : (sign < 0.0 ? "−出力（反转）" : "不参与偏航（力臂≈0）");
                    com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                            "[偏航] 尾桨绑定 {} 力臂 m={} 判定={} 自动定向={}",
                            candidate.identityString(),
                            String.format(java.util.Locale.ROOT, "%+.2f", arm),
                            autoSign ? verdict : verdict + "（开关关，改按安装朝向分配）",
                            autoSign ? "是" : "否");
                } catch (Throwable ignored) {
                    
                }
            }
            return BindTarget.Result.success(
                    "§a已绑定 " + kind.displayName() + " @ " + shortPos(targetPos)
                            + "（共 " + bindings.size() + " 个）");
        }

        
        
        
        boolean linked = false;
        
        
        
        boolean fccCapable = false;
        if (BindTarget.isThrusterKind(kind)) {
            boolean fcp = com.helicopter.firecontrol.runtime.NeoForgeThrustSink.isFlightControlPresent();
            var be = level.getBlockEntity(targetPos);
            boolean isThr = com.helicopter.firecontrol.runtime.NeoForgeThrustSink.isThruster(be);
            fccCapable = fcp && isThr;
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[绑定诊断] 推力器检查: FlightControl已安装={} BE={} isThruster={} 走FCC={}",
                    fcp, be == null ? "null" : be.getClass().getName(), isThr, fccCapable);

            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            
            if (!fccCapable) {
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                        "[绑定] 目标 {} 校验=拒绝(不实现飞行控制接口)", candidate.identityString());
                return BindTarget.Result.failed(
                        "§c这个方块不能被火控接管（它不实现飞行控制接口）。"
                                + "§7请改用 §e陀螺仪螺旋桨轴承§7 或 §eFCC 矢量推进器§7。"
                                + "§8普通螺旋桨轴承只能用机械动力自己转，火控插不进手。");
            }
            linked = com.helicopter.firecontrol.runtime.NeoForgeThrustSink
                    .linkThruster(level, targetPos, this.worldPosition);
        }

        
        bindings.add(candidate);

        this.setChanged();
        this.sync();
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[绑定] 目标 {} 校验=通过", candidate.identityString());

        String suffix = BindTarget.isThrusterKind(kind)
                ? (linked ? " §a(已接管)" : " §b(自施力)")
                : "";

        return BindTarget.Result.success(
                "§a已绑定 " + kind.displayName() + " @ " + shortPos(targetPos)
                        + "（共 " + bindings.size() + " 个）" + suffix);
    }

    public void unbindAt(Level level, BlockPos targetPos) {
        
        if (level != null && !level.isClientSide) {
            com.helicopter.firecontrol.runtime.NeoForgeThrustSink.unlinkThruster(level, targetPos);
            
            
            HfcRotors.unbind(level.getBlockEntity(targetPos));
        }
        
        
        
        
        
        
        
        
        java.util.UUID currentSub = BindTarget.containingSubLevelId(level, targetPos);
        boolean removedAny = bindings.removeIf(t -> sameTargetAt(t, targetPos, currentSub));
        
        
        boolean removedWeapon = weaponBindings.removeIf(t -> sameTargetAt(t, targetPos, currentSub));
        if (removedAny || removedWeapon) {
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[绑定] 解绑 目标 {} 校验=通过(已移除)", BindTarget.describeAt(level, targetPos));
        }
        
        onRotorBindingsChanged();
        this.setChanged();
        this.sync();
    }

    






    private static boolean sameTargetAt(BindTarget stored, BlockPos targetPos,
                                        @Nullable java.util.UUID currentSub) {
        if (!stored.pos().equals(targetPos)) {
            return false;
        }
        if (stored.subLevelId() == null || currentSub == null) {
            return true;
        }
        return stored.subLevelId().equals(currentSub);
    }

    









    public boolean setThrustAxis(BlockPos targetPos, BindTarget.ThrustAxis axis) {
        
        java.util.UUID currentSub = BindTarget.containingSubLevelId(level, targetPos);
        for (int i = 0; i < bindings.size(); i++) {
            BindTarget old = bindings.get(i);
            if (!sameTargetAt(old, targetPos, currentSub)) {
                continue;
            }
            
            
            
            
            bindings.set(i, new BindTarget(old.pos(), old.kind(), old.facing(),
                    old.subLevelId(), old.dimensionId(), null,
                    old.blockId(), old.expectsBlockEntity()));
            this.setChanged();
            this.sync();
            
            return true;
        }
        return false;
    }

    



    private void onRotorBindingsChanged() {
        try {
            if (hasRotorBindings()) {
                RotorTopology.registerController(this);
            } else {
                RotorTopology.unregisterController(this);
                resetShapedCollectiveMemory();
            }
        } catch (Throwable ignored) {
            
        }
    }

    
    private boolean hasRotorBindings() {
        try {
            for (BindTarget t : bindings) {
                if (t != null && isRotorKind(t.kind())) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    



    public void resetShapedCollectiveMemoryIfNoRotors() {
        try {
            if (!hasRotorBindings()) {
                resetShapedCollectiveMemory();
            }
        } catch (Throwable ignored) {
        }
    }

    
    public void clearShapedCollectiveMemoryOnRemove() {
        resetShapedCollectiveMemory();
    }

    private void resetShapedCollectiveMemory() {
        this.verticalShapedCollective = Double.NaN;
        this.envVertCorr = 0.0;   
        this.envVertPrevVy = Double.NaN;
        this.envVertLastTick = Long.MIN_VALUE;
    }

    public List<BindTarget> getBindings() {
        return Collections.unmodifiableList(bindings);
    }

    public long countOf(BindTarget.Kind kind) {
        return bindings.stream().filter(t -> t.kind() == kind).count();
    }

    

    
    public List<BindTarget> getWeaponBindings() {
        return Collections.unmodifiableList(weaponBindings);
    }

    
    public boolean hasWeaponBinding() {
        return !weaponBindings.isEmpty()
                && com.helicopter.firecontrol.control.WeaponLink.ENABLE_TAOV_WEAPON_LINK;
    }

    
    public int weaponCount() {
        return weaponBindings.size();
    }

    

    
    public List<BindTarget> getDirectorBindings() {
        return Collections.unmodifiableList(directorBindings);
    }

    
    public boolean hasDirectorBinding() {
        return !directorBindings.isEmpty()
                && com.helicopter.firecontrol.control.WeaponLink.ENABLE_TAOV_WEAPON_LINK;
    }

    
    public int directorCount() {
        return directorBindings.size();
    }

    






















    public int fireBoundWeapons(@Nullable net.minecraft.server.level.ServerPlayer shooter,
                                @org.jetbrains.annotations.Nullable org.joml.Vector3dc target,
                                double aimDistance, String reason) {
        if (!com.helicopter.firecontrol.control.WeaponLink.ENABLE_TAOV_WEAPON_LINK) {
            return 0;
        }
        if (level == null || level.isClientSide || target == null || weaponBindings.isEmpty()) {
            return 0;
        }
        HandlingTuning.Snapshot cfg = HandlingTuning.get();
        if (cfg != null && !cfg.enableTaovWeaponLink) {
            return 0;
        }

        
        
        
        
        

        
        
        List<BindTarget> snapshot = new ArrayList<>(weaponBindings);
        int fired = 0;
        for (BindTarget t : snapshot) {
            
            
            BlockEntity be = weaponProbe(level, t.pos());
            if (be == null) {
                continue;   
            }
            Object raw = com.helicopter.firecontrol.compat.TaovWeaponCompat.tryFireAt(be, target, reason);
            com.helicopter.firecontrol.compat.TaovWeaponCompat.FireOutcome outcome =
                    com.helicopter.firecontrol.compat.TaovWeaponCompat.resultOf(raw);
            if (outcome.ok()) {
                fired++;
                
                lastWeaponFireMs.put(t.pos(), System.currentTimeMillis());
            }
            logWeaponFire(t, be, target, aimDistance, outcome);
        }
        return fired;
    }

    
    private static final long WEAPON_LOG_INTERVAL_MS = 1000L;

    
    private void logWeaponFire(BindTarget t, BlockEntity be, org.joml.Vector3dc target,
                               double aimDistance,
                               com.helicopter.firecontrol.compat.TaovWeaponCompat.FireOutcome outcome) {
        try {
            long now = System.currentTimeMillis();
            if (lastWeaponLogMs != 0L && now - lastWeaponLogMs < WEAPON_LOG_INTERVAL_MS) {
                return;
            }
            lastWeaponLogMs = now;
            double aimErr = com.helicopter.firecontrol.compat.TaovWeaponCompat.aimErrorDeg(be, target);
            String aimNote = Double.isFinite(aimErr)
                    ? String.format(java.util.Locale.ROOT, " 朝向偏差=%.1f°", aimErr)
                    : "";
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[武器] 绑定={} 目标=({},{},{}) 距离={}m 结果={} 名称={}{}",
                    t.identityString(),
                    fmt1(target.x()), fmt1(target.y()), fmt1(target.z()),
                    fmt1(aimDistance),
                    outcome.ok() ? "成功" : ("失败(" + outcome.detail() + ")"),
                    com.helicopter.firecontrol.compat.TaovWeaponCompat.describe(be),
                    aimNote);
        } catch (Throwable ignored) {
            
        }
    }

    





    private boolean anyDirectorLocked() {
        if (directorBindings.isEmpty() || level == null || level.isClientSide) {
            return false;
        }
        List<BindTarget> snapshot = new ArrayList<>(directorBindings);
        for (BindTarget t : snapshot) {
            try {
                BlockEntity be = level.getBlockEntity(t.pos());
                if (com.helicopter.firecontrol.compat.TaovWeaponCompat.readDirector(be).locked()) {
                    return true;
                }
            } catch (Throwable ignored) {
                
            }
        }
        return false;
    }

    
    private static String fmt1(double v) {
        if (!Double.isFinite(v)) {
            return "NaN";
        }
        return String.format(java.util.Locale.ROOT, "%.1f", v);
    }

    

    







    private record WeaponHud(int count, String[] names, int[] states, int[] cooldownMs,
                             int readyCount, int maxCooldownMs, String statusText,
                             boolean hasMachineGun, boolean hasRocket) {
        
        static WeaponHud empty() {
            return new WeaponHud(0, new String[0], new int[0], new int[0],
                    0, 0, "", false, false);
        }
    }

    








    private WeaponHud weaponHudSnapshot() {
        final int total = weaponBindings.size();
        if (total <= 0
                || !com.helicopter.firecontrol.control.WeaponLink.ENABLE_TAOV_WEAPON_LINK
                || level == null) {
            return WeaponHud.empty();
        }
        HandlingTuning.Snapshot cfg = HandlingTuning.get();
        final long ownCooldownMs = cfg == null
                ? com.helicopter.firecontrol.control.WeaponLink.DEFAULT_FIRE_COOLDOWN_MS
                : Math.max(0, cfg.weaponFireCooldownMs);
        
        
        final int shown = Math.min(total,
                com.helicopter.firecontrol.control.WeaponHudStatus.MAX_ROWS);
        final String[] names = new String[shown];
        final int[] states = new int[shown];
        final int[] cds = new int[shown];
        int ready = 0;
        int noAmmo = 0;
        int reloading = 0;
        int cooling = 0;
        int maxCd = 0;
        boolean hasMg = false;
        boolean hasRocket = false;
        final long now = System.currentTimeMillis();
        for (int i = 0; i < total; i++) {
            BindTarget t = weaponBindings.get(i);
            BlockEntity be = null;
            try {
                be = weaponProbe(level, t.pos());
            } catch (Throwable ignored) {
                
            }
            int kind = com.helicopter.firecontrol.compat.TaovWeaponCompat.kindOf(be);
            if (kind == com.helicopter.firecontrol.compat.TaovWeaponCompat.KIND_MACHINE_GUN) {
                hasMg = true;
            }
            if (kind == com.helicopter.firecontrol.compat.TaovWeaponCompat.KIND_ROCKET) {
                hasRocket = true;
            }
            com.helicopter.firecontrol.compat.TaovWeaponCompat.WeaponReadiness r =
                    com.helicopter.firecontrol.compat.TaovWeaponCompat.readiness(
                            be, ownRemainingCooldownMs(t.pos(), now, ownCooldownMs));
            
            
            int state = r.state();
            if (state == com.helicopter.firecontrol.control.WeaponHudStatus.STATE_READY) {
                ready++;
            } else if (state == com.helicopter.firecontrol.control.WeaponHudStatus.STATE_NO_AMMO) {
                noAmmo++;
            } else if (state == com.helicopter.firecontrol.control.WeaponHudStatus.STATE_RELOADING) {
                reloading++;
            } else if (state == com.helicopter.firecontrol.control.WeaponHudStatus.STATE_COOLING) {
                cooling++;
            }
            int cd = (int) Math.min(Integer.MAX_VALUE, Math.max(0L, r.cooldownMs()));
            maxCd = Math.max(maxCd, cd);
            if (i < shown) {
                names[i] = r.name();
                states[i] = state;
                cds[i] = cd;
            }
        }
        String text = com.helicopter.firecontrol.control.WeaponHudStatus.aggregateText(
                total, ready, noAmmo, reloading, cooling);
        return new WeaponHud(total, names, states, cds, ready, maxCd, text,
                hasMg, hasRocket);
    }

    

    












    private record DirectorHud(int count, boolean hasDirector, boolean locked, boolean targetValid,
                               int qualityPercent, int distanceM,
                               double targetX, double targetY, double targetZ) {
        static DirectorHud empty() {
            return new DirectorHud(0, false, false, false, -1, -1,
                    Double.NaN, Double.NaN, Double.NaN);
        }
    }

    














    private DirectorHud directorHudSnapshot(@Nullable Player pilot) {
        final int total = directorBindings.size();
        if (total <= 0
                || !com.helicopter.firecontrol.control.WeaponLink.ENABLE_TAOV_WEAPON_LINK
                || level == null) {
            return DirectorHud.empty();
        }
        double ex = Double.NaN;
        double ey = Double.NaN;
        double ez = Double.NaN;
        try {
            if (pilot != null) {
                net.minecraft.world.phys.Vec3 eye = pilot.getEyePosition();
                ex = eye.x;
                ey = eye.y;
                ez = eye.z;
            }
        } catch (Throwable ignored) {
            
        }

        com.helicopter.firecontrol.compat.TaovWeaponCompat.DirectorState chosen = null;
        com.helicopter.firecontrol.compat.TaovWeaponCompat.DirectorState firstWithTarget = null;
        boolean anyKnown = false;
        boolean hasDirector = false;
        for (int i = 0; i < total; i++) {
            BindTarget t = directorBindings.get(i);
            BlockEntity be = null;
            try {
                be = level.getBlockEntity(t.pos());
            } catch (Throwable ignored) {
                
            }
            if (com.helicopter.firecontrol.compat.TaovWeaponCompat.isDirector(be)) {
                hasDirector = true;   
            }
            com.helicopter.firecontrol.compat.TaovWeaponCompat.DirectorState s =
                    com.helicopter.firecontrol.compat.TaovWeaponCompat.readDirector(be);
            if (!s.known()) {
                continue;
            }
            anyKnown = true;
            if (s.locked()) {
                chosen = s;
                break;      
            }
            if (firstWithTarget == null && hasFiniteTarget(s)) {
                firstWithTarget = s;   
            }
            if (chosen == null) {
                chosen = s; 
            }
        }
        if (chosen == null) {
            
            
            logDirectorState(total, hasDirector, false, Double.NaN, false,
                    Double.NaN, Double.NaN, Double.NaN, Double.NaN, anyKnown);
            return new DirectorHud(total, hasDirector, false, false, -1, -1,
                    Double.NaN, Double.NaN, Double.NaN);
        }
        
        if (!chosen.locked() && firstWithTarget != null) {
            chosen = firstWithTarget;
        }

        final boolean targetValid = hasFiniteTarget(chosen);
        double distance = targetValid
                ? com.helicopter.firecontrol.control.WeaponLink.directorDistance(
                        ex, ey, ez, chosen.targetX(), chosen.targetY(), chosen.targetZ())
                : Double.NaN;
        int qualityPercent = Double.isFinite(chosen.quality())
                ? (int) Math.round(Math.max(0.0, Math.min(1.0, chosen.quality())) * 100.0)
                : -1;
        int distanceM = Double.isFinite(distance)
                ? (int) Math.min(999_999L, Math.max(0L, Math.round(distance)))
                : -1;
        logDirectorState(total, hasDirector, chosen.locked(), chosen.quality(), targetValid,
                chosen.targetX(), chosen.targetY(), chosen.targetZ(), distance, anyKnown);
        return new DirectorHud(total, hasDirector, chosen.locked(), targetValid,
                qualityPercent, distanceM,
                targetValid ? chosen.targetX() : Double.NaN,
                targetValid ? chosen.targetY() : Double.NaN,
                targetValid ? chosen.targetZ() : Double.NaN);
    }

    








    private static boolean hasFiniteTarget(
            com.helicopter.firecontrol.compat.TaovWeaponCompat.DirectorState s) {
        return s != null
                && Double.isFinite(s.targetX())
                && Double.isFinite(s.targetY())
                && Double.isFinite(s.targetZ());
    }

    
    private static final long DIRECTOR_LOG_INTERVAL_MS = 1000L;

    








    private void logDirectorState(int count, boolean hasDirector, boolean locked,
                                  double quality, boolean targetValid,
                                  double tx, double ty, double tz,
                                  double distance, boolean anyKnown) {
        try {
            long now = System.currentTimeMillis();
            if (lastDirectorLogMs != 0L && now - lastDirectorLogMs < DIRECTOR_LOG_INTERVAL_MS) {
                return;
            }
            lastDirectorLogMs = now;
            String q = Double.isFinite(quality)
                    ? com.helicopter.firecontrol.control.WeaponLink.directorQualityText(quality)
                    : "未知";
            String d = Double.isFinite(distance)
                    ? com.helicopter.firecontrol.control.WeaponLink.directorDistanceText(distance)
                    : "未知";
            String target = targetValid
                    ? "(" + fmt1(tx) + "," + fmt1(ty) + "," + fmt1(tz) + ")"
                    : "未知";
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[导演机] valid={} locked={} quality={} 目标={} 距离={} 数量={} 识别={}",
                    targetValid ? "是" : "否",
                    anyKnown ? (locked ? "是" : "否") : "未知",
                    q, target, d,
                    count, hasDirector ? "是" : "否");
        } catch (Throwable ignored) {
            
        }
    }

    



    private long ownRemainingCooldownMs(BlockPos weaponPos, long nowMs, long cooldownMs) {
        if (weaponPos == null || cooldownMs <= 0L) {
            return 0L;
        }
        Long last = lastWeaponFireMs.get(weaponPos);
        if (last == null) {
            return 0L;
        }
        long elapsed = nowMs - last;
        if (elapsed < 0L) {
            return 0L;
        }
        return Math.max(0L, cooldownMs - elapsed);
    }


    



    private void pruneInvalidWeaponBindings(@Nullable java.util.UUID ownerSub) {
        if (weaponBindings.isEmpty() || level == null || level.isClientSide) {
            return;
        }
        List<BindTarget> invalid = null;
        for (BindTarget t : weaponBindings) {
            if (t.isValidIn(level, ownerSub)) {
                continue;
            }
            if (t.invalidReason(level, ownerSub) == null) {
                continue;
            }
            if (invalid == null) {
                invalid = new ArrayList<>();
            }
            invalid.add(t);
        }
        if (invalid == null) {
            return;
        }
        int n = invalid.size();
        weaponBindings.removeAll(invalid);
        
        
        if (!lastWeaponFireMs.isEmpty()) {
            lastWeaponFireMs.keySet().removeIf(
                    pos -> weaponBindings.stream().noneMatch(t -> t.pos().equals(pos)));
        }
        this.setChanged();
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[武器] 清理失效武器 {} 条 @ 火控 {}", n, worldPosition);
    }

    


    private void pruneInvalidDirectorBindings(@Nullable java.util.UUID ownerSub) {
        if (directorBindings.isEmpty() || level == null || level.isClientSide) {
            return;
        }
        List<BindTarget> invalid = null;
        for (BindTarget t : directorBindings) {
            if (t.isValidIn(level, ownerSub)) {
                continue;
            }
            if (t.invalidReason(level, ownerSub) == null) {
                continue;
            }
            if (invalid == null) {
                invalid = new ArrayList<>();
            }
            invalid.add(t);
        }
        if (invalid == null) {
            return;
        }
        int n = invalid.size();
        directorBindings.removeAll(invalid);
        this.setChanged();
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[导演机] 清理失效导演机 {} 条 @ 火控 {}", n, worldPosition);
    }

    

    














    public static final boolean ENABLE_BINDING_PRUNE = true;

    





    private static final int BINDING_PRUNE_INTERVAL_TICKS = resolveBindingPruneInterval();

    private static int resolveBindingPruneInterval() {
        try {
            int v = Integer.getInteger("hfc.bindingPruneInterval", 20);
            return Math.max(1, v);
        } catch (Throwable t) {
            return 20;
        }
    }

    
    private long lastBindingPruneTick = Long.MIN_VALUE;

    









    public void pruneInvalidBindings() {
        if (!ENABLE_BINDING_PRUNE || level == null || level.isClientSide
                || (bindings.isEmpty() && weaponBindings.isEmpty() && directorBindings.isEmpty())) {
            return;
        }
        long now = level.getGameTime();
        if (lastBindingPruneTick != Long.MIN_VALUE
                && now - lastBindingPruneTick < BINDING_PRUNE_INTERVAL_TICKS) {
            return;
        }
        lastBindingPruneTick = now;

        
        java.util.UUID ownerSub = BindTarget.containingSubLevelId(level, worldPosition);

        
        
        
        
        
        migrateBindingsToOwnSubLevel(ownerSub);

        
        
        
        pruneInvalidWeaponBindings(ownerSub);
        
        pruneInvalidDirectorBindings(ownerSub);

        List<BindTarget> invalid = null;
        String sampleReason = null;
        for (BindTarget t : bindings) {
            
            if (t.isValidIn(level, ownerSub)) {
                continue;
            }
            
            
            String reason = t.invalidReason(level, ownerSub);
            if (reason == null) {
                continue;
            }
            if (invalid == null) {
                invalid = new ArrayList<>();
            }
            invalid.add(t);
            if (sampleReason == null) {
                sampleReason = reason;
            }
        }
        if (invalid == null) {
            return;   
        }

        
        
        for (BindTarget t : invalid) {
            try {
                net.minecraft.world.level.block.entity.BlockEntity targetBe =
                        level.getBlockEntity(t.pos());
                if (targetBe != null) {
                    com.helicopter.firecontrol.runtime.NeoForgeThrustSink
                            .unlinkThruster(level, t.pos());
                    HfcRotors.unbind(targetBe);
                }
            } catch (Throwable ex) {
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.debug(
                        "[绑定] 清理时解链失败（忽略）@ {}", t.pos(), ex);
            }
        }

        int n = invalid.size();
        bindings.removeAll(invalid);
        
        onRotorBindingsChanged();
        
        
        
        this.setChanged();
        
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                "[绑定] 清理失效 {} 条（原因样例：{}）@ 火控 {}",
                n, sampleReason, worldPosition);
    }

    
















    private void migrateBindingsToOwnSubLevel(@javax.annotation.Nullable java.util.UUID ownerSub) {
        if (ownerSub == null || level == null || level.isClientSide) {
            return;
        }
        int migrated = 0;
        for (List<BindTarget> list : new ArrayList<List<BindTarget>>() {{
            add(bindings); add(weaponBindings); add(directorBindings);
        }}) {
            for (int i = 0; i < list.size(); i++) {
                BindTarget t = list.get(i);
                if (!t.inDifferentSubLevel(ownerSub)) {
                    continue;
                }
                if (!level.isLoaded(t.pos())) {
                    continue;
                }
                
                java.util.UUID containing = BindTarget.containingSubLevelId(level, t.pos());
                if (!ownerSub.equals(containing)) {
                    continue;
                }
                
                var state = level.getBlockState(t.pos());
                boolean blockOk = t.blockId() != null
                        ? t.blockId().equals(net.minecraft.core.registries.BuiltInRegistries
                                .BLOCK.getKey(state.getBlock()))
                        : BindTarget.classify(state) == t.kind();
                if (!blockOk) {
                    continue;
                }
                list.set(i, t.migrateToSubLevel(ownerSub));
                migrated++;
            }
        }
        if (migrated > 0) {
            this.setChanged();
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[绑定] 结构复制后迁移 {} 条绑定 → 新结构 {} @ 火控 {}",
                    migrated, ownerSub.toString().substring(0, 8), worldPosition);
        }
    }

    

    public FlightController flight() {
        return flightController;
    }

    public ControlMode getControlMode() {
        return flightController.getMode();
    }

    

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public void setChanged() {
        super.setChanged();
        sync();
    }

    

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        
        tag.putUUID(TAG_CONTROLLER_ID, controllerId);

        ListTag list = new ListTag();
        for (BindTarget target : bindings) {
            list.add(target.save());
        }
        tag.put(TAG_BINDINGS, list);
        
        
        ListTag weaponList = new ListTag();
        for (BindTarget target : weaponBindings) {
            weaponList.add(target.save());
        }
        tag.put(TAG_WEAPON_BINDINGS, weaponList);
        
        
        ListTag directorList = new ListTag();
        for (BindTarget target : directorBindings) {
            directorList.add(target.save());
        }
        tag.put(TAG_DIRECTOR_BINDINGS, directorList);
        tag.putBoolean(TAG_MODE, bindingMode);
        tag.putString(TAG_CONTROL_MODE, flightController.getMode().name());
        tag.putBoolean(TAG_LIMIT_OVERRIDE, flightController.isLimitOverride());
        
        tag.put("FlightKeys", flightKeyConfig.save());
        
        tag.put("RemoteKeys", remoteKeys.save());
        
        if (noseHead != null) {
            tag.putIntArray("NoseHead",
                    new int[]{noseHead.getX(), noseHead.getY(), noseHead.getZ()});
        }
        if (noseTail != null) {
            tag.putIntArray("NoseTail",
                    new int[]{noseTail.getX(), noseTail.getY(), noseTail.getZ()});
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        
        if (tag.hasUUID(TAG_CONTROLLER_ID)) {
            try {
                java.util.UUID loaded = tag.getUUID(TAG_CONTROLLER_ID);
                if (loaded != null) {
                    this.controllerId = loaded;
                }
            } catch (Throwable ignored) {
            }
        }

        
        
        
        
        
        this.nbtHadConfig = tag.contains(TAG_CONTROL_MODE) || tag.contains("NoseHead");

        bindings.clear();
        if (tag.contains(TAG_BINDINGS, Tag.TAG_LIST)) {
            ListTag list = tag.getList(TAG_BINDINGS, Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                BindTarget.fromTag(list.getCompound(i)).ifPresent(bindings::add);
            }
        }
        
        weaponBindings.clear();
        if (tag.contains(TAG_WEAPON_BINDINGS, Tag.TAG_LIST)) {
            ListTag weaponList = tag.getList(TAG_WEAPON_BINDINGS, Tag.TAG_COMPOUND);
            for (int i = 0; i < weaponList.size(); i++) {
                BindTarget.fromTag(weaponList.getCompound(i)).ifPresent(weaponBindings::add);
            }
        }
        
        directorBindings.clear();
        if (tag.contains(TAG_DIRECTOR_BINDINGS, Tag.TAG_LIST)) {
            ListTag directorList = tag.getList(TAG_DIRECTOR_BINDINGS, Tag.TAG_COMPOUND);
            for (int i = 0; i < directorList.size(); i++) {
                BindTarget.fromTag(directorList.getCompound(i)).ifPresent(directorBindings::add);
            }
        }
        
        
        cfcLinkVerified = false;
        cfcLinkAttemptTick = Long.MIN_VALUE;
        lastCfcLinkLogMillis = 0L;
        cfcRelinkWarned.clear();
        forceVectorLinkWarned.clear();
        this.bindingMode = tag.getBoolean(TAG_MODE);
        
        if (tag.contains("FlightKeys", Tag.TAG_COMPOUND)) {
            flightKeyConfig.load(tag.getCompound("FlightKeys"));
        }
        
        if (tag.contains("RemoteKeys", Tag.TAG_COMPOUND)) {
            remoteKeys.load(tag.getCompound("RemoteKeys"));
        }
        
        if (tag.contains("NoseHead")) {
            int[] h = tag.getIntArray("NoseHead");
            if (h.length >= 3) {
                this.noseHead = new BlockPos(h[0], h[1], h[2]);
            }
        }
        if (tag.contains("NoseTail")) {
            int[] t = tag.getIntArray("NoseTail");
            if (t.length >= 3) {
                this.noseTail = new BlockPos(t[0], t[1], t[2]);
            }
        }
        if (tag.contains(TAG_CONTROL_MODE)) {
            try {
                ControlMode saved = ControlMode.valueOf(tag.getString(TAG_CONTROL_MODE));
                ControlMode mapped = ControlMode.normalize(saved);
                if (mapped != saved) {
                    HelicopterFireControl.LOGGER.info("[火控] 旧存档 ControlMode={} → {}（R18-H 移除 WT 自动驾驶）", saved, mapped);
                }
                saved = mapped;
                if (saved != flightController.getMode()) {
                    flightController.toggleMode();
                }
            } catch (IllegalArgumentException ignored) {
                
            }
        }

        
        this.discTiltSyncActive = tag.getBoolean("DiscTiltActive");
        this.discTiltSyncDir = null;
        if (this.discTiltSyncActive && tag.contains("DiscTiltX")) {
            double dx = tag.getDouble("DiscTiltX");
            double dy = tag.getDouble("DiscTiltY");
            double dz = tag.getDouble("DiscTiltZ");
            if (Double.isFinite(dx) && Double.isFinite(dy) && Double.isFinite(dz)) {
                this.discTiltSyncDir = new double[]{dx, dy, dz};
                this.discTiltSyncStamp = System.currentTimeMillis();
            } else {
                this.discTiltSyncActive = false;
            }
        } else {
            this.discTiltSyncActive = false;
        }
        
        this.visualTiltSyncActive = tag.getBoolean("VisualTiltActive");
        this.visualTiltSyncDir = null;
        if (this.visualTiltSyncActive && tag.contains("VisualTiltX")) {
            double vx = tag.getDouble("VisualTiltX");
            double vy = tag.getDouble("VisualTiltY");
            double vz = tag.getDouble("VisualTiltZ");
            if (Double.isFinite(vx) && Double.isFinite(vy) && Double.isFinite(vz)) {
                this.visualTiltSyncDir = new double[]{vx, vy, vz};
                this.visualTiltSyncStamp = System.currentTimeMillis();
            } else {
                this.visualTiltSyncActive = false;
            }
        } else {
            this.visualTiltSyncActive = false;
        }
    }

    

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = this.saveWithoutMetadata(registries);
        
        
        tag.putBoolean("DiscTiltActive", discTiltSyncActive);
        if (discTiltSyncActive && discTiltSyncDir != null) {
            
            tag.putDouble("DiscTiltX", discTiltSyncDir[0]);
            tag.putDouble("DiscTiltY", discTiltSyncDir[1]);
            tag.putDouble("DiscTiltZ", discTiltSyncDir[2]);
        }
        tag.putBoolean("VisualTiltActive", visualTiltSyncActive);
        if (visualTiltSyncActive && visualTiltSyncDir != null) {
            tag.putDouble("VisualTiltX", visualTiltSyncDir[0]);
            tag.putDouble("VisualTiltY", visualTiltSyncDir[1]);
            tag.putDouble("VisualTiltZ", visualTiltSyncDir[2]);
        }
        return tag;
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet,
                             HolderLookup.Provider registries) {
        CompoundTag tag = packet.getTag();
        if (tag != null) {
            this.loadAdditional(tag, registries);
        }
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    
    private static final String BASELINE_DATA_NAME =
            "helicopter_firecontrol_controller_baseline";

    
    private static final int BASELINE_MAX_ENTRIES = 100;

    
    private static final long BASELINE_TTL_MILLIS = 60L * 60L * 1000L;

    
    private boolean nbtHadConfig = false;

    
    private boolean baselineRestoreAttempted = false;

    





    public static final class ControllerBaselineData
            extends net.minecraft.world.level.saveddata.SavedData {

        static final net.minecraft.world.level.saveddata.SavedData.Factory<ControllerBaselineData>
                FACTORY = new net.minecraft.world.level.saveddata.SavedData.Factory<>(
                        ControllerBaselineData::new, ControllerBaselineData::load,
                        net.minecraft.util.datafix.DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

        private final java.util.List<CompoundTag> entries = new java.util.ArrayList<>();

        static ControllerBaselineData load(CompoundTag tag, HolderLookup.Provider registries) {
            ControllerBaselineData data = new ControllerBaselineData();
            ListTag list = tag.getList("Entries", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                data.entries.add(list.getCompound(i).copy());
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            for (CompoundTag e : entries) {
                list.add(e.copy());
            }
            tag.put("Entries", list);
            return tag;
        }

        
        void remember(CompoundTag entry) {
            pruneExpired();
            entries.removeIf(e -> sameKey(e, entry));
            entries.add(entry.copy());
            while (entries.size() > BASELINE_MAX_ENTRIES) {
                entries.remove(0);
            }
            setDirty();
        }

        




        @Nullable
        CompoundTag takeNearest(@Nullable net.minecraft.resources.ResourceLocation dim,
                                int x, int y, int z) {
            if (dim == null) {
                return null;
            }
            pruneExpired();
            String dimName = dim.toString();
            CompoundTag best = null;
            double bestDist = Double.MAX_VALUE;
            for (CompoundTag e : entries) {
                if (!dimName.equals(e.getString("Dim"))) {
                    continue;
                }
                if (!FlightController.sameControllerForRebind(
                        e.getInt("X"), e.getInt("Y"), e.getInt("Z"), x, y, z)) {
                    continue;
                }
                double dx = x - e.getInt("X");
                double dy = y - e.getInt("Y");
                double dz = z - e.getInt("Z");
                double d = dx * dx + dy * dy + dz * dz;
                if (d < bestDist) {
                    bestDist = d;
                    best = e;
                }
            }
            if (best == null) {
                return null;
            }
            entries.remove(best);
            setDirty();
            return best.copy();
        }

        private void pruneExpired() {
            long now = System.currentTimeMillis();
            entries.removeIf(e -> now - e.getLong("Time") > BASELINE_TTL_MILLIS);
        }

        private static boolean sameKey(CompoundTag a, CompoundTag b) {
            return a.getString("Dim").equals(b.getString("Dim"))
                    && a.getInt("X") == b.getInt("X")
                    && a.getInt("Y") == b.getInt("Y")
                    && a.getInt("Z") == b.getInt("Z");
        }
    }

    
    @Nullable
    private static ControllerBaselineData baselineStore(
            net.minecraft.server.level.ServerLevel sl) {
        return sl.getDataStorage().computeIfAbsent(
                ControllerBaselineData.FACTORY, BASELINE_DATA_NAME);
    }

    




    private void rememberControllerBaseline() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) {
            return;
        }
        ControllerBaselineData store = baselineStore(sl);
        if (store == null) {
            return;
        }
        CompoundTag e = new CompoundTag();
        e.putString("Dim", sl.dimension().location().toString());
        e.putInt("X", worldPosition.getX());
        e.putInt("Y", worldPosition.getY());
        e.putInt("Z", worldPosition.getZ());
        e.putLong("Time", System.currentTimeMillis());
        if (noseHead != null && noseTail != null) {
            e.putIntArray("NoseHead", new int[]{
                    noseHead.getX(), noseHead.getY(), noseHead.getZ()});
            e.putIntArray("NoseTail", new int[]{
                    noseTail.getX(), noseTail.getY(), noseTail.getZ()});
        }
        e.putString("Mode", flightController.getMode().name());
        e.putInt("TiltPreset", tiltPresetIndex);
        e.put("FlightKeys", flightKeyConfig.save());
        store.remember(e);
        HelicopterFireControl.LOGGER.info(
                "[绑定] 火控被移除：已记住基准（机头={} 模式={} 倾角档={}°）@ {}",
                noseHead != null && noseTail != null
                        ? "head=" + noseHead + " tail=" + noseTail
                        : "无(将继续用 FACING 回退)",
                flightController.getMode().label(), currentMaxTiltDeg(), shortPos(worldPosition));
    }

    




    private boolean restoreControllerBaseline() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) {
            return false;
        }
        ControllerBaselineData store = baselineStore(sl);
        if (store == null) {
            return false;
        }
        CompoundTag e = store.takeNearest(sl.dimension().location(),
                worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
        if (e == null) {
            return false;
        }
        int oldX = e.getInt("X");
        int oldY = e.getInt("Y");
        int oldZ = e.getInt("Z");
        int deltaX = worldPosition.getX() - oldX;
        int deltaY = worldPosition.getY() - oldY;
        int deltaZ = worldPosition.getZ() - oldZ;

        
        boolean noseRestored = false;
        String noseBefore = "无";
        if (e.contains("NoseHead") && e.contains("NoseTail")) {
            int[] h = e.getIntArray("NoseHead");
            int[] t = e.getIntArray("NoseTail");
            if (h.length >= 3 && t.length >= 3
                    && com.helicopter.firecontrol.control.NoseBasis.isValidPair(h[0], h[2], t[0], t[2])) {
                noseBefore = "head=(" + h[0] + "," + h[1] + "," + h[2] + ") tail=("
                        + t[0] + "," + t[1] + "," + t[2] + ")";
                int[] shifted = FlightController.shiftNoseBasis(
                        h[0], h[1], h[2], t[0], t[1], t[2], deltaX, deltaY, deltaZ);
                this.noseHead = new BlockPos(shifted[0], shifted[1], shifted[2]);
                this.noseTail = new BlockPos(shifted[3], shifted[4], shifted[5]);
                this.loggedNoseFacingFallback = false;
                
                pitchAxis.reset();
                rollAxis.reset();
                noseRestored = true;
            }
        }

        
        ControlMode savedMode = null;
        if (e.contains("Mode")) {
            try {
                savedMode = ControlMode.valueOf(e.getString("Mode"));
            } catch (IllegalArgumentException ignored) {
                
            }
        }
        flightController.restoreMode(savedMode);

        
        var presets = com.helicopter.firecontrol.control.AttitudePID.TILT_PRESETS;
        tiltPresetIndex = Math.max(0, Math.min(presets.length - 1, e.getInt("TiltPreset")));
        if (e.contains("FlightKeys", Tag.TAG_COMPOUND)) {
            flightKeyConfig.load(e.getCompound("FlightKeys"));
        }

        this.setChanged();   
        HelicopterFireControl.LOGGER.info(
                "[绑定] 重绑后基准/方向校准=机头[{} -> {}] 平移=({},{},{})"
                        + " 模式={} 倾角档={}° @ {}",
                noseBefore, noseRestored ? ("head=" + noseHead + " tail=" + noseTail) : "无",
                deltaX, deltaY, deltaZ,
                flightController.getMode().label(), currentMaxTiltDeg(),
                shortPos(worldPosition));
        return noseRestored || savedMode != null;
    }

    





    @Override
    public void setRemoved() {
        try {
            if (level != null && !level.isClientSide && isBlockActuallyGone()) {
                rememberControllerBaseline();
            }
        } catch (Throwable t) {
            
            HelicopterFireControl.LOGGER.warn("[绑定] 记住火控基准失败（不影响拆除）", t);
        }
        
        
        
        
        try {
            Object owner = lastSubLevel != null ? (Object) lastSubLevel : attitudeOwner;
            com.helicopter.firecontrol.control.AttitudeTarget.refreshStamp(owner);
            if (lastSubLevel != null) {
                com.helicopter.firecontrol.control.BalanceCenter.clear(lastSubLevel);
            }
        } catch (Throwable ignored) {
            
        }
        super.setRemoved();
    }

    






    private boolean isBlockActuallyGone() {
        try {
            if (level == null) {
                return false;
            }
            net.minecraft.world.level.block.state.BlockState here =
                    level.getBlockState(worldPosition);
            return here.isAir() || here.getBlock() != getBlockState().getBlock();
        } catch (Throwable t) {
            
            return false;
        }
    }

    private static String shortPos(BlockPos pos) {
        return pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }
}

