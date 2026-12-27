package com.helicopter.firecontrol.block;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.binding.BindTarget;
import com.helicopter.firecontrol.control.RotorSourceChain;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.speedController.SpeedControllerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;















































public final class RotorTopology {

    private RotorTopology() {
    }

    
    public enum Verdict {
        LIFT_OK,
        LIFT_CONFLICT,
        SIDE_EXCLUSIVE,
        SIDE_BLOCKED,
        DUP_CLAIM,
        
        UNRESOLVED,
        
        SNAPSHOT_STALE,
        
        UNKNOWN,
        
        NO_SOURCE,
        ISOLATED
    }

    public enum RootKind {ISOLATED, RESOLVED, UNRESOLVED, NO_SOURCE}

    
    public static final class RootInfo {
        public final RootKind kind;
        public final long rootKey;
        public final @Nullable BlockEntity rootBe;
        
        public final @Nullable String detail;

        private RootInfo(RootKind kind, long rootKey, @Nullable BlockEntity rootBe, @Nullable String detail) {
            this.kind = kind;
            this.rootKey = rootKey;
            this.rootBe = rootBe;
            this.detail = detail;
        }

        private RootInfo(RootKind kind, long rootKey, @Nullable BlockEntity rootBe) {
            this(kind, rootKey, rootBe, null);
        }

        private static RootInfo unresolved(String detail) {
            return new RootInfo(RootKind.UNRESOLVED, 0L, null, detail);
        }

        public static final RootInfo ISOLATED = new RootInfo(RootKind.ISOLATED, 0L, null);
        public static final RootInfo UNRESOLVED = new RootInfo(RootKind.UNRESOLVED, 0L, null);
        
        public static final RootInfo NO_SOURCE = new RootInfo(RootKind.NO_SOURCE, 0L, null);

        public boolean isResolved() {
            return kind == RootKind.RESOLVED && rootBe != null;
        }
    }

    







    public static final class RotorPlan {
        public final Verdict verdict;
        public final long rootKey;
        public final boolean dup;
        public final @Nullable String controllersNote;
        public final @Nullable UUID controllerId;
        public final boolean lift;
        public final boolean mixed;

        public RotorPlan(Verdict verdict, long rootKey, boolean dup, @Nullable String controllersNote,
                         @Nullable UUID controllerId, boolean lift, boolean mixed) {
            this.verdict = verdict;
            this.rootKey = rootKey;
            this.dup = dup;
            this.controllersNote = controllersNote;
            this.controllerId = controllerId;
            this.lift = lift;
            this.mixed = mixed;
        }
    }

    private static final class Claim {
        final BlockPos pos;
        final boolean lift;

        Claim(BlockPos pos, boolean lift) {
            this.pos = pos;
            this.lift = lift;
        }
    }

    private static final class ControllerRec {
        final UUID id;
        WeakReference<FireControlBlockEntity> fcRef;
        ServerLevel lastLevel;
        
        boolean collision;
        
        final List<Claim> claims = new ArrayList<>();

        ControllerRec(UUID id) {
            this.id = id;
        }
    }

    private static final class ClaimAgg {
        final BlockPos pos;
        final Set<UUID> controllers = new HashSet<>();
        boolean hasLift;
        boolean hasSide;
        int claimCount;
        RootInfo rootInfo = RootInfo.UNRESOLVED;
        
        Long networkId;
        boolean dup;
        boolean mixed;

        ClaimAgg(BlockPos pos) {
            this.pos = pos;
        }
    }

    



    private static final class ClaimIssue {
        final BlockPos pos;
        final Verdict verdict;
        final String reason;
        final boolean lift;
        
        final boolean networkKnown;
        final Long networkId;

        ClaimIssue(BlockPos pos, Verdict verdict, String reason, boolean lift,
                     boolean networkKnown, Long networkId) {
            this.pos = pos;
            this.verdict = verdict;
            this.reason = reason;
            this.lift = lift;
            this.networkKnown = networkKnown;
            this.networkId = networkId;
        }
    }

    private static final Map<UUID, ControllerRec> CONTROLLERS = new HashMap<>();
    private static final Map<ServerLevel, Snapshot> SNAPSHOTS = new ConcurrentHashMap<>();

    
    public static final class Snapshot {
        public final ServerLevel level;
        public final int serverTick;
        public final boolean available;
        public final String reason;
        public final Map<Long, RotorPlan> plans;

        private Snapshot(ServerLevel level, int serverTick, boolean available, String reason, Map<Long, RotorPlan> plans) {
            this.level = level;
            this.serverTick = serverTick;
            this.available = available;
            this.reason = reason;
            
            this.plans = available
                    ? Collections.unmodifiableMap(new LinkedHashMap<>(plans))
                    : Collections.emptyMap();
        }
    }

    private static long lastLogMs = 0L;

    private static void logThrottled(String fmt, Object... args) {
        long now = System.currentTimeMillis();
        if (now - lastLogMs < 1000L) {
            return;
        }
        lastLogMs = now;
        try {
            HelicopterFireControl.LOGGER.info("[拓扑] " + fmt, args);
        } catch (Throwable ignored) {
        }
    }

    private static boolean isRotorKind(BindTarget.Kind kind) {
        return kind == BindTarget.Kind.PROPELLER_UP
                || kind == BindTarget.Kind.PROPELLER_TILTED
                || kind == BindTarget.Kind.GYROSCOPE;
    }

    

    




    public static void registerController(@Nullable FireControlBlockEntity fc) {
        if (fc == null) {
            return;
        }
        try {
            UUID id = fc.controllerId();
            synchronized (CONTROLLERS) {
                ControllerRec rec = CONTROLLERS.get(id);
                if (rec != null) {
                    FireControlBlockEntity prev = rec.fcRef == null ? null : rec.fcRef.get();
                    if (prev != null && prev != fc && !prev.isRemoved()) {
                        
                        
                        rec.collision = true;
                        logThrottled("controller UUID 冲突：同一 id 被不同 FCE 实例注册（保留旧登记；该 level fail-closed） id={}", id);
                        return;
                    }
                    
                    if (rec.collision) {
                        rec.collision = false;
                        logThrottled("controller UUID 冲突已解除：旧 FCE 已移除/失效，新实例接管 id={}", id);
                    }
                }
                if (rec == null) {
                    rec = new ControllerRec(id);
                    CONTROLLERS.put(id, rec);
                }
                rec.fcRef = new WeakReference<>(fc);
                if (fc.getLevel() instanceof ServerLevel sl) {
                    rec.lastLevel = sl;
                }
                boolean ok = resyncClaims(rec, fc);
                if (ok && rec.claims.isEmpty()) {
                    CONTROLLERS.remove(id);
                }
            }
        } catch (Throwable ignored) {
            
        }
    }

    
    public static void unregisterController(@Nullable FireControlBlockEntity fc) {
        if (fc == null) {
            return;
        }
        try {
            UUID id = fc.controllerId();
            synchronized (CONTROLLERS) {
                ControllerRec rec = CONTROLLERS.get(id);
                if (rec != null) {
                    rec.fcRef = null;
                    rec.claims.clear();
                }
                CONTROLLERS.remove(id);
            }
        } catch (Throwable ignored) {
        }
    }

    



    private static boolean resyncClaims(ControllerRec rec, FireControlBlockEntity fc) {
        try {
            List<Claim> next = new ArrayList<>();
            for (BindTarget t : fc.getBindings()) {
                if (t == null || !isRotorKind(t.kind())) {
                    continue;
                }
                next.add(new Claim(t.pos(), t.kind() != BindTarget.Kind.PROPELLER_TILTED));
            }
            rec.claims.clear();
            rec.claims.addAll(next);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    

    



    public static void buildSnapshots(@Nullable MinecraftServer server) {
        if (server == null) {
            return;
        }
        int tick = server.getTickCount();
        try {
            for (ServerLevel lvl : server.getAllLevels()) {
                Snapshot snap;
                try {
                    snap = buildForLevel(lvl, tick);
                } catch (Throwable t) {
                    snap = new Snapshot(lvl, tick, false,
                            "构建异常:" + t.getClass().getSimpleName(), Collections.emptyMap());
                    HelicopterFireControl.LOGGER.warn("[拓扑] 快照构建异常（本 tick 该 level 全部 fail-closed）", t);
                }
                SNAPSHOTS.put(lvl, snap);
                logSnapshotDigest(lvl, snap);
            }
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.warn("[拓扑] buildSnapshots 异常（本 tick 不写任何源）", t);
            
        }
    }

    private static final Map<ServerLevel, String> LAST_DIGEST = new ConcurrentHashMap<>();

    
    private static void logSnapshotDigest(ServerLevel lvl, Snapshot snap) {
        try {
            String sig;
            if (!snap.available) {
                sig = "UNAVAILABLE:" + snap.reason;
            } else {
                int lift = 0, side = 0, other = 0;
                for (RotorPlan p : snap.plans.values()) {
                    if (p.verdict == Verdict.LIFT_OK || p.verdict == Verdict.LIFT_CONFLICT) {
                        lift++;
                    } else if (p.verdict == Verdict.SIDE_EXCLUSIVE || p.verdict == Verdict.SIDE_BLOCKED) {
                        side++;
                    } else {
                        other++;
                    }
                }
                sig = "OK 计划=" + snap.plans.size() + "（lift=" + lift + " side=" + side + " 其他=" + other + "）";
            }
            String prev = LAST_DIGEST.put(lvl, sig);
            if (!sig.equals(prev)) {
                logThrottled("快照命中 level={} tick={} {}（available={}）", lvl.dimension().location(), snap.serverTick,
                        sig, snap.available);
            }
        } catch (Throwable ignored) {
        }
    }

    private static Snapshot buildForLevel(ServerLevel lvl, int tick) {
        List<ClaimAgg> raw = new ArrayList<>();
        List<ClaimIssue> issues = new ArrayList<>();
        boolean unavailable = false;
        String reason = null;

        synchronized (CONTROLLERS) {
            for (ControllerRec rec : new ArrayList<>(CONTROLLERS.values())) {
                if (rec.collision) {
                    if (rec.lastLevel == lvl || rec.lastLevel == null) {
                        unavailable = true;
                        reason = "controller UUID 冲突（同 id 不同 FCE 实例；保留旧登记） id=" + rec.id;
                    }
                    continue;
                }
                FireControlBlockEntity fc = rec.fcRef == null ? null : rec.fcRef.get();
                boolean fcHere = false;
                if (fc != null) {
                    try {
                        fcHere = fc.getLevel() == lvl
                                && lvl.isLoaded(fc.getBlockPos())
                                && lvl.getBlockEntity(fc.getBlockPos()) == fc;
                    } catch (Throwable ignored) {
                        fcHere = false;
                    }
                }
                if (fcHere) {
                    rec.lastLevel = lvl;
                    
                    
                    if (!resyncClaims(rec, fc)) {
                        unavailable = true;
                        reason = "控制器 " + rec.id + " 读取 bindings 失败（无法确认本 tick 拓扑）";
                        continue;
                    }
                    for (Claim c : rec.claims) {
                        collectClaim(lvl, rec.id, c, raw, issues, true);
                    }
                } else {
                    boolean affected = rec.lastLevel == lvl || (rec.lastLevel == null && !rec.claims.isEmpty());
                    if (!affected) {
                        continue;
                    }
                    
                    
                    List<Claim> drop = new ArrayList<>();
                    for (Claim c : rec.claims) {
                        if (!lvl.isLoaded(c.pos)) {
                            
                            issues.add(new ClaimIssue(c.pos, Verdict.UNKNOWN,
                                    "控制器 " + rec.id + " 的受控桨未加载 @ " + c.pos.toShortString()
                                            + "（网络归属未知；无法确认是否同网）", c.lift, false, null));
                            continue;
                        }
                        BlockEntity be;
                        try {
                            be = lvl.getBlockEntity(c.pos);
                        } catch (Throwable t) {
                            issues.add(new ClaimIssue(c.pos, Verdict.UNKNOWN,
                                    "读取受控桨 BE 异常 @ " + c.pos.toShortString(), c.lift, false, null));
                            continue;
                        }
                        if (!(be instanceof KineticBlockEntity) || !HfcRotors.isOurRotor(be)) {
                            drop.add(c);
                            continue;
                        }
                        if (!rec.id.equals(HfcRotors.boundControllerOf(be))) {
                            drop.add(c);
                            continue;
                        }
                        collectClaim(lvl, rec.id, c, raw, issues, false);
                    }
                    rec.claims.removeAll(drop);
                    boolean gone = fc == null || fc.isRemoved();
                    if (rec.claims.isEmpty() && gone) {
                        CONTROLLERS.remove(rec.id);
                    }
                }
            }
        }

        if (unavailable) {
            logThrottled("快照不可用 level={} tick={} reason={}（本 tick 全部禁写）", lvl.dimension().location(), tick, reason);
            return new Snapshot(lvl, tick, false, reason == null ? "unavailable" : reason, Collections.emptyMap());
        }

        
        Map<Long, RotorPlan> plans = new HashMap<>();
        List<String> warnings = new ArrayList<>();
        
        
        boolean unknownNetworkFailure = false;
        boolean anyIssueNetworkIdNull = false;
        Set<Long> issuePositions = new HashSet<>();
        for (ClaimIssue f : issues) {
            long fk = f.pos.asLong();
            issuePositions.add(fk);
            plans.put(fk, new RotorPlan(f.verdict, 0L, false,
                    "state=" + f.verdict + " reason=" + f.reason, null, f.lift, false));
            if (f.verdict == Verdict.NO_SOURCE) {
                warnings.add(f.reason + "（正常无动力；仍参与同网检查）");
            } else {
                warnings.add(f.reason + "（只禁本桨）");
            }
            if (!f.networkKnown) {
                unknownNetworkFailure = true;
            }
            if (f.networkId == null) {
                anyIssueNetworkIdNull = true;
            }
        }
        Map<Long, ClaimAgg> byPos = new LinkedHashMap<>();
        for (ClaimAgg c : raw) {
            long key = c.pos.asLong();
            if (issuePositions.contains(key)) {
                continue;   
            }
            ClaimAgg agg = byPos.get(key);
            if (agg == null) {
                agg = new ClaimAgg(c.pos);
                byPos.put(key, agg);
            }
            agg.controllers.addAll(c.controllers);
            agg.claimCount += c.claimCount;
            agg.hasLift |= c.hasLift;
            agg.hasSide |= c.hasSide;
            if (c.rootInfo.isResolved() && !agg.rootInfo.isResolved()) {
                agg.rootInfo = c.rootInfo;
            }
            if (c.networkId != null) {
                agg.networkId = c.networkId;
            }
        }
        for (ClaimAgg agg : byPos.values()) {
            agg.mixed = agg.hasLift && agg.hasSide;
            agg.dup = agg.controllers.size() > 1 || agg.claimCount > 1 || agg.mixed;
        }

        
        Map<Long, List<ClaimAgg>> byRoot = new LinkedHashMap<>();
        for (ClaimAgg agg : byPos.values()) {
            if (agg.rootInfo.kind == RootKind.RESOLVED) {
                byRoot.computeIfAbsent(agg.rootInfo.rootKey, k -> new ArrayList<>()).add(agg);
            }
        }

        
        
        boolean isolatedContaminated = RotorSourceChain.isolatedGroupBlocked(unknownNetworkFailure, anyIssueNetworkIdNull);
        for (ClaimAgg agg : byPos.values()) {
            if (agg.rootInfo.kind == RootKind.ISOLATED) {
                UUID ctrl = agg.controllers.size() == 1 ? agg.controllers.iterator().next() : null;
                if (agg.dup || agg.mixed || ctrl == null) {
                    plans.put(agg.pos.asLong(), new RotorPlan(Verdict.DUP_CLAIM, 0L, true,
                            "controllers=" + agg.controllers, null, agg.hasLift, agg.mixed));
                    warnings.add("DUP(isolated):" + agg.pos.toShortString() + " controllers=" + agg.controllers);
                } else if (isolatedContaminated) {
                    plans.put(agg.pos.asLong(), new RotorPlan(Verdict.UNKNOWN, 0L, false,
                            "存在网络未知/无 networkId 的 Issue（无法证明与 ISOLATED 无关）", null, agg.hasLift, false));
                    warnings.add("UNKNOWN(isolated):" + agg.pos.toShortString() + " 存在网络未知/无 networkId 的 Issue");
                } else {
                    plans.put(agg.pos.asLong(), new RotorPlan(Verdict.ISOLATED, 0L, false, null,
                            ctrl, agg.hasLift, false));
                }
            }
        }
        for (Map.Entry<Long, List<ClaimAgg>> rootEntry : byRoot.entrySet()) {
            long rootKey = rootEntry.getKey();
            List<ClaimAgg> group = rootEntry.getValue();
            int liftCount = 0;
            int sideCount = 0;
            Set<UUID> liftControllers = new HashSet<>();
            boolean anyDup = false;
            boolean dupLift = false;
            Set<UUID> allControllers = new HashSet<>();
            Long groupNet = null;
            for (ClaimAgg a : group) {
                anyDup |= a.dup;
                allControllers.addAll(a.controllers);
                if (a.networkId != null) {
                    groupNet = a.networkId;
                }
                if (a.hasLift) {
                    liftCount++;
                    liftControllers.addAll(a.controllers);
                    if (a.dup) {
                        dupLift = true;
                    }
                }
                if (a.hasSide) {
                    sideCount++;
                }
            }
            
            boolean contaminated = unknownNetworkFailure || groupNet == null;
            String contamNote = unknownNetworkFailure ? "同层存在网络未知的失效桨（无法确认是否同网）"
                    : (groupNet == null ? "本组 network 未知（无法确认同网关系）" : null);
            if (!contaminated) {
                for (ClaimIssue f : issues) {
                    if (f.networkKnown && f.networkId != null && groupNet != null
                            && f.networkId.equals(groupNet)) {
                        contaminated = true;
                        contamNote = "同网无源/失效桨 @ " + f.pos.toShortString() + "（" + f.verdict + "）";
                        break;
                    }
                }
            }
            boolean liftOk = liftCount > 0
                    && RotorSourceChain.liftVerdict(liftControllers.size(), dupLift).equals("LIFT_OK");
            boolean sideOk = liftCount == 0
                    && RotorSourceChain.sideVerdict(liftCount, sideCount, anyDup).equals("SIDE_EXCLUSIVE");
            for (ClaimAgg a : group) {
                UUID ctrl = a.controllers.size() == 1 ? a.controllers.iterator().next() : null;
                String note = a.dup || a.mixed ? "controllers=" + a.controllers : null;
                Verdict v;
                boolean liftRole;
                boolean mixed = a.mixed;
                if (a.dup || a.mixed || ctrl == null) {
                    v = Verdict.DUP_CLAIM;
                    liftRole = a.hasLift;
                    note = "controllers=" + a.controllers + (a.mixed ? " mixedRole" : "");
                    warnings.add("DUP:" + a.pos.toShortString() + " controllers=" + a.controllers
                            + (a.mixed ? " mixedRole" : ""));
                } else if (a.hasLift) {
                    liftRole = true;
                    v = liftOk ? Verdict.LIFT_OK : Verdict.LIFT_CONFLICT;
                } else {
                    liftRole = false;
                    v = sideOk ? Verdict.SIDE_EXCLUSIVE : Verdict.SIDE_BLOCKED;
                }
                if ((v == Verdict.LIFT_OK || v == Verdict.SIDE_EXCLUSIVE) && contaminated) {
                    v = Verdict.UNKNOWN;
                    note = contamNote + " → 禁止本组施力";
                    warnings.add("UNKNOWN(root=" + rootKey + "):" + a.pos.toShortString() + " " + contamNote);
                }
                plans.put(a.pos.asLong(), new RotorPlan(v, rootKey, a.dup, note, ctrl, liftRole, mixed));
            }
            if (anyDup) {
                warnings.add("root=" + rootKey + " 存在 DUP_CLAIM（相关 lift/side 已按冲突/阻塞处理）");
            }
            if (liftCount > 0 && !liftOk) {
                warnings.add("LIFT_CONFLICT root=" + rootKey + " liftControllers=" + liftControllers
                        + " dupLift=" + dupLift + "（整组不写）");
            }
            if (liftCount == 0 && sideCount > 0 && !sideOk) {
                warnings.add("SIDE_BLOCKED root=" + rootKey + " sideCount=" + sideCount + " dup=" + anyDup);
            }
            if (liftCount == 0 && sideCount == 0) {
                warnings.add("root=" + rootKey + " 无可用计划（全部 DUP/混合；不写）");
            }
        }
        if (!warnings.isEmpty()) {
            logThrottled("level={} tick={} {}", lvl.dimension().location(), tick, String.join("; ", warnings));
        }
        return new Snapshot(lvl, tick, true, null, plans);
    }

    




    private static void collectClaim(ServerLevel lvl, UUID controllerId, Claim c, List<ClaimAgg> raw,
                                     List<ClaimIssue> issues, boolean liveController) {
        BlockPos pos = c.pos;
        if (!lvl.isLoaded(pos)) {
            
            issues.add(new ClaimIssue(pos, Verdict.UNKNOWN,
                    "受控桨未加载 @ " + pos.toShortString() + "（controller=" + controllerId
                            + "；网络归属未知，无法确认是否同网）", c.lift, false, null));
            return;
        }
        BlockEntity be;
        try {
            be = lvl.getBlockEntity(pos);
        } catch (Throwable t) {
            issues.add(new ClaimIssue(pos, Verdict.UNKNOWN,
                    "读取受控桨 BE 异常 @ " + pos.toShortString(), c.lift, false, null));
            return;
        }
        if (!(be instanceof KineticBlockEntity)) {
            return;   
        }
        if (!HfcRotors.isOurRotor(be)) {
            return;
        }
        KineticBlockEntity kbe = (KineticBlockEntity) be;
        Long net = kbe.network;
        if (!RotorSourceChain.liveClaimUsable(true, controllerId.equals(HfcRotors.boundControllerOf(be)))) {
            
            
            if (liveController) {
                issues.add(new ClaimIssue(pos, Verdict.UNKNOWN,
                        "绑定归属不一致 @ " + pos.toShortString() + "（FCE controller=" + controllerId
                                + " 转子 bound=" + HfcRotors.boundControllerOf(be) + "；待首 tick 重绑）",
                        c.lift, true, net));
            }
            return;
        }
        RootInfo ri = resolveRoot(kbe);
        if (ri.kind == RootKind.NO_SOURCE) {
            
            
            issues.add(new ClaimIssue(pos, Verdict.NO_SOURCE,
                    "无动力源（离合器断开/无有效源）", c.lift, true, net));
            return;
        }
        if (ri.kind == RootKind.UNRESOLVED) {
            issues.add(new ClaimIssue(pos, Verdict.UNRESOLVED,
                    "root 无法确认 @ " + pos.toShortString() + "（" + (ri.detail != null ? ri.detail : "source 链/网络/源头异常") + "；只禁本桨）",
                    c.lift, true, net));
            return;
        }
        ClaimAgg agg = new ClaimAgg(pos);
        agg.controllers.add(controllerId);
        agg.claimCount = 1;
        agg.hasLift = c.lift;
        agg.hasSide = !c.lift;
        agg.rootInfo = ri;
        agg.networkId = net;
        raw.add(agg);
    }

    





    public static boolean hasOtherBoundRotorOnRoot(@Nullable ServerLevel level, long rootKey, BlockPos excludePos) {
        if (level == null) {
            return false;
        }
        try {
            List<BlockPos> positions = new ArrayList<>();
            synchronized (CONTROLLERS) {
                for (ControllerRec rec : CONTROLLERS.values()) {
                    if (rec.collision) {
                        return true;   
                    }
                    
                    
                    if (rec.lastLevel == null) {
                        if (!rec.claims.isEmpty()) {
                            return true;   
                        }
                        continue;
                    }
                    if (rec.lastLevel != level) {
                        continue;
                    }
                    for (Claim c : rec.claims) {
                        if (!c.pos.equals(excludePos)) {
                            positions.add(c.pos);
                        }
                    }
                }
            }
            for (BlockPos pos : positions) {
                if (!level.isLoaded(pos)) {
                    return true;   
                }
                BlockEntity be = level.getBlockEntity(pos);
                if (!(be instanceof KineticBlockEntity) || !HfcRotors.isOurRotor(be)) {
                    continue;
                }
                if (HfcRotors.boundControllerOf(be) == null) {
                    continue;      
                }
                RootInfo ri = resolveRoot((KineticBlockEntity) be);
                if (ri.kind == RootKind.UNRESOLVED) {
                    return true;   
                }
                if (ri.kind == RootKind.RESOLVED && ri.rootKey == rootKey) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return true;   
        }
    }

    

    
    public static void onLevelUnloaded(@Nullable ServerLevel level) {
        if (level == null) {
            return;
        }
        try {
            SNAPSHOTS.remove(level);
            LAST_DIGEST.remove(level);
            synchronized (CONTROLLERS) {
                CONTROLLERS.entrySet().removeIf(e -> e.getValue().lastLevel == level);
            }
        } catch (Throwable ignored) {
        }
    }

    
    public static void onServerStopped() {
        try {
            SNAPSHOTS.clear();
            LAST_DIGEST.clear();
            synchronized (CONTROLLERS) {
                CONTROLLERS.clear();
            }
        } catch (Throwable ignored) {
        }
    }

    

    


    public static RootInfo resolveRoot(KineticBlockEntity rotor) {
        try {
            Level lvl = rotor.getLevel();
            if (!(lvl instanceof ServerLevel) || lvl.isClientSide) {
                return RootInfo.unresolved("非服务端/未加载");
            }
            Level level = lvl;
            final ServerLevel sl = (ServerLevel) lvl;
            
            if (!sl.isLoaded(rotor.getBlockPos())) {
                return RootInfo.unresolved("rotor 位置未加载");
            }
            BlockPos source = rotor.source;
            if (source == null) {
                if (rotor.network != null) {
                    
                    return RootInfo.NO_SOURCE;
                }
                
                
                
                
                String kind = RotorSourceChain.noSourceRootKind(rotor.network != null, hasKineticNeighbour(rotor));
                return "NO_SOURCE".equals(kind) ? RootInfo.NO_SOURCE : RootInfo.ISOLATED;
            }
            if (rotor.network == null) {
                return RootInfo.unresolved("source 存在但 rotor.network=null");
            }
            if (!sl.isLoaded(source)) {
                return RootInfo.unresolved("source 位置未加载");
            }
            long[] path = RotorSourceChain.walk(source.asLong(), pos -> {
                BlockPos bp = BlockPos.of(pos);
                if (!sl.isLoaded(bp)) {
                    return RotorSourceChain.NO_SOURCE;
                }
                BlockEntity be = level.getBlockEntity(bp);
                if (!(be instanceof KineticBlockEntity k)) {
                    return RotorSourceChain.NO_SOURCE;
                }
                BlockPos up = k.source;
                return up == null ? RotorSourceChain.NO_SOURCE : up.asLong();
            });
            if (path.length == 0) {
                return resolveByNetworkSource(rotor, sl, "source 链为空");
            }
            for (long enc : path) {
                BlockPos bp = BlockPos.of(enc);
                if (!sl.isLoaded(bp)) {
                    return RootInfo.unresolved("source 链含未加载位置");
                }
                BlockEntity be = level.getBlockEntity(bp);
                if (be instanceof SpeedControllerBlockEntity) {
                    return RootInfo.unresolved("source 链含 SpeedController");
                }
            }
            BlockPos rootPos = BlockPos.of(path[path.length - 1]);
            if (!sl.isLoaded(rootPos)) {
                return RootInfo.unresolved("source 链尾未加载");
            }
            BlockEntity rootBe = level.getBlockEntity(rootPos);
            if (!(rootBe instanceof GeneratingKineticBlockEntity gen) || rootBe == rotor) {
                return resolveByNetworkSource(rotor, sl, "链尾不是 GeneratingKinetic/自身");
            }
            if (HfcRotors.isOurRotor(rootBe)) {
                return RootInfo.unresolved("链尾是 HFC 转子");
            }
            float generated = gen.getGeneratedSpeed();
            float observed = Math.abs(generated);
            if (!Float.isFinite(observed) || observed <= 1.0e-4f) {
                return resolveByNetworkSource(rotor, sl, "链尾源头转速无效/0");
            }
            if (Math.signum(generated) == 0.0f) {
                return resolveByNetworkSource(rotor, sl, "链尾源头转速符号为 0");
            }
            Long rotorNet = rotor.network;
            Long rootNet = gen.network;
            if (rotorNet == null || rootNet == null || !rotorNet.equals(rootNet)) {
                
                
                
                return resolveByNetworkSource(rotor, sl, "source 链尾 network≠rotor.network");
            }
            return new RootInfo(RootKind.RESOLVED, rootPos.asLong(), rootBe, "source 链");
        } catch (Throwable ignored) {
            return RootInfo.unresolved("resolveRoot 异常");
        }
    }

    




    private static RootInfo resolveByNetworkSource(KineticBlockEntity rotor, ServerLevel sl, String primaryFail) {
        try {
            if (rotor.network == null) {
                return RootInfo.unresolved(primaryFail + "；兜底:rotor.network=null");
            }
            if (!sl.isLoaded(rotor.getBlockPos())) {
                return RootInfo.unresolved(primaryFail + "；兜底:rotor 未加载");
            }
            KineticNetwork net = rotor.getOrCreateNetwork();
            if (net == null) {
                return RootInfo.unresolved(primaryFail + "；兜底:无 KineticNetwork");
            }
            List<GeneratingKineticBlockEntity> valid = new ArrayList<>(1);
            int unloaded = 0;
            int rejected = 0;
            for (KineticBlockEntity src : new ArrayList<>(net.sources.keySet())) {
                if (src == null || src == rotor || HfcRotors.isOurRotor(src)) {
                    rejected++;
                    continue;
                }
                if (!(src instanceof GeneratingKineticBlockEntity gen) || src.getLevel() != sl) {
                    rejected++;
                    continue;
                }
                if (!sl.isLoaded(src.getBlockPos())) {
                    unloaded++;
                    continue;
                }
                float g = gen.getGeneratedSpeed();
                if (gen.network == null || !gen.network.equals(rotor.network)
                        || !Float.isFinite(g) || Math.abs(g) <= 1.0e-4f || Math.signum(g) == 0.0f) {
                    rejected++;
                    continue;
                }
                valid.add(gen);
            }
            if (valid.size() != 1 || unloaded > 0) {
                return RootInfo.unresolved(primaryFail + "；兜底:网络源=" + valid.size()
                        + " 未加载源=" + unloaded + " 剔除=" + rejected);
            }
            GeneratingKineticBlockEntity root = valid.get(0);
            Long rotorNet = rotor.network;
            Long rootNet = root.network;
            if (rotorNet == null || rootNet == null || !rotorNet.equals(rootNet)) {
                return RootInfo.unresolved(primaryFail + "；兜底:root.network 复核不一致");
            }
            return new RootInfo(RootKind.RESOLVED, root.getBlockPos().asLong(), root, "网络兜底(唯一源)");
        } catch (Throwable t) {
            return RootInfo.unresolved(primaryFail + "；兜底异常 " + t.getClass().getSimpleName());
        }
    }

    




    private static boolean hasKineticNeighbour(KineticBlockEntity rotor) {
        try {
            Level lvl = rotor.getLevel();
            BlockPos p = rotor.getBlockPos();
            if (lvl == null) {
                return true;
            }
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (!lvl.isLoaded(n)) {
                    return true;   
                }
                if (lvl.getBlockState(n).getBlock() instanceof KineticBlock) {
                    return true;
                }
                if (lvl.getBlockEntity(n) instanceof KineticBlockEntity) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return true;   
        }
    }

    



    
    private static final class ClaimState {
        int count;
        Boolean role;
    }

    private static ClaimState currentClaimState(UUID controllerId, BlockPos pos) {
        ClaimState st = new ClaimState();
        try {
            synchronized (CONTROLLERS) {
                ControllerRec rec = CONTROLLERS.get(controllerId);
                if (rec == null) {
                    return st;
                }
                Boolean role = null;
                boolean mixed = false;
                for (Claim c : rec.claims) {
                    if (!c.pos.equals(pos)) {
                        continue;
                    }
                    st.count++;
                    if (role == null) {
                        role = c.lift;
                    } else if (role != c.lift) {
                        mixed = true;
                    }
                }
                st.role = mixed ? null : role;
                return st;
            }
        } catch (Throwable ignored) {
            return st;
        }
    }

    










    private static String controlBlockReason(KineticBlockEntity rotor, ServerLevel sl) {
        try {
            if (rotor.source == null) {
                return "NO_SOURCE";
            }
            if (HfcRotors.boundControllerOf(rotor) == null) {
                return "NOT_BOUND";
            }
            RootInfo ri = resolveRoot(rotor);
            if (ri.kind == RootKind.UNRESOLVED) {
                return "ROOT_UNRESOLVED";
            }
            return "PLAN_MISSING";
        } catch (Throwable ignored) {
            return "ROOT_UNRESOLVED";
        }
    }

    




    public static String controlStateFor(@Nullable BlockEntity be) {
        try {
            if (!(be instanceof KineticBlockEntity k)) {
                return "NOT_BOUND";
            }
            Level lvl = k.getLevel();
            if (!(lvl instanceof ServerLevel sl) || lvl.isClientSide) {
                return "SNAPSHOT_STALE";
            }
            int tick = sl.getServer().getTickCount();
            Snapshot snap = SNAPSHOTS.get(sl);
            if (snap == null || snap.serverTick != tick || !snap.available) {
                return "SNAPSHOT_STALE";
            }
            RotorPlan p = snap.plans.get(k.getBlockPos().asLong());
            if (p != null) {
                
                if (p.verdict == Verdict.UNRESOLVED) {
                    return "ROOT_UNRESOLVED";
                }
                if (p.verdict == Verdict.SNAPSHOT_STALE) {
                    return "SNAPSHOT_STALE";
                }
                if (p.verdict == Verdict.UNKNOWN) {
                    return "UNKNOWN";
                }
                if (p.verdict == Verdict.NO_SOURCE) {
                    return "NO_SOURCE";
                }
                return "ACTIVE";
            }
            return controlBlockReason(k, sl);
        } catch (Throwable ignored) {
            return "ROOT_UNRESOLVED";
        }
    }

    




    @Nullable
    public static RotorPlan planFor(KineticBlockEntity rotor) {
        try {
            Level lvl = rotor.getLevel();
            if (!(lvl instanceof ServerLevel sl) || lvl.isClientSide) {
                return null;
            }
            int tick = sl.getServer().getTickCount();
            Snapshot snap = SNAPSHOTS.get(sl);
            if (snap == null || snap.serverTick != tick || !snap.available) {
                
                logThrottled("转子控制原因：桨={}@{} 原因=SNAPSHOT_STALE（level={} tick={} snap={}）→ fail-closed 告警",
                        rotor.getClass().getSimpleName(), rotor.getBlockPos().toShortString(),
                        sl.dimension().location(), tick,
                        snap == null ? "null" : (snap.serverTick != tick ? "stale@" + snap.serverTick
                                : "unavailable:" + snap.reason));
                return null;
            }
            RotorPlan p = snap.plans.get(rotor.getBlockPos().asLong());
            if (p == null) {
                
                
                String why = controlBlockReason(rotor, sl);
                boolean warn = "PLAN_MISSING".equals(why);
                if (warn) {
                    logThrottled("转子控制原因：桨={}@{} 原因={} → fail-closed 告警（请查：已满足前置却无计划）",
                            rotor.getClass().getSimpleName(), rotor.getBlockPos().toShortString(), why);
                } else {
                    logThrottled("转子控制原因：桨={}@{} 原因={} → 不写（正常无控制条件，非拓扑故障）",
                            rotor.getClass().getSimpleName(), rotor.getBlockPos().toShortString(), why);
                }
                return null;
            }
            
            
            boolean writeCapable = RotorSourceChain.topologyWriteCapable(p.verdict.name());
            if (writeCapable) {
                UUID bound = HfcRotors.boundControllerOf(rotor);
                ClaimState cs = bound == null ? null : currentClaimState(bound, rotor.getBlockPos());
                
                boolean ok = bound != null && p.controllerId != null && p.controllerId.equals(bound)
                        && !p.mixed && cs != null && cs.count == 1 && cs.role != null
                        && cs.role.booleanValue() == p.lift;
                if (!ok) {
                    logThrottled("写入前归属/角色/claim 数复核失败 @ {}（快照 controller={} lift={}；当前 bound={} claims={} role={}）→ 本 tick 拒绝写入",
                            rotor.getBlockPos().toShortString(),
                            p.controllerId == null ? "-" : p.controllerId.toString().substring(0, 8),
                            p.lift, bound == null ? "-" : bound.toString().substring(0, 8),
                            cs == null ? "?" : cs.count,
                            cs == null || cs.role == null ? "mixed/unknown" : cs.role.toString());
                    return null;
                }
            } else if (p.verdict == Verdict.NO_SOURCE) {
                logThrottled("转子控制原因：桨={}@{} 原因=NO_SOURCE（{}）→ 正常无动力，不写（仍参与同网检查）",
                        rotor.getClass().getSimpleName(), rotor.getBlockPos().toShortString(),
                        p.controllersNote == null ? "" : p.controllersNote);
            } else if (p.verdict == Verdict.UNRESOLVED || p.verdict == Verdict.SNAPSHOT_STALE
                    || p.verdict == Verdict.UNKNOWN) {
                
                String state = p.verdict == Verdict.UNRESOLVED ? "ROOT_UNRESOLVED"
                        : (p.verdict == Verdict.SNAPSHOT_STALE ? "SNAPSHOT_STALE" : "UNKNOWN");
                logThrottled("转子控制原因：桨={}@{} 原因={}（{}）→ 只禁本桨/受影响组（不污染独立桨）",
                        rotor.getClass().getSimpleName(), rotor.getBlockPos().toShortString(),
                        state, p.controllersNote == null ? "" : p.controllersNote);
            }
            return p;
        } catch (Throwable ignored) {
            return null;
        }
    }

    




    public static boolean virtualTailWritable(@Nullable KineticBlockEntity rotor, @Nullable RotorPlan p,
                                              @Nullable UUID controllerId) {
        try {
            if (rotor == null || p == null || controllerId == null) {
                return false;
            }
            if (p.verdict != Verdict.SIDE_BLOCKED && p.verdict != Verdict.SIDE_EXCLUSIVE) {
                return false;
            }
            if (p.lift || p.dup || p.mixed || p.controllerId == null || !p.controllerId.equals(controllerId)) {
                return false;
            }
            UUID bound = HfcRotors.boundControllerOf(rotor);
            if (bound == null || !bound.equals(controllerId)) {
                return false;
            }
            ClaimState cs = currentClaimState(controllerId, rotor.getBlockPos());
            return cs != null && cs.count == 1 && cs.role != null && !cs.role;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
