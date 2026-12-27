package com.helicopter.firecontrol.compat;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.control.WeaponHudStatus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3dc;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;





























public final class MianbaoWeaponCompat {

    private MianbaoWeaponCompat() {
    }

    public static final String NAMESPACE = "mianbaos_modernwarfare";
    public static final long COOLDOWN_MS = 1200L;
    private static final String PROC_PACKAGE = "net.mcreator.myfirstmod.procedures.";

    
    private static final Map<String, String> FIRE_PROC = new java.util.HashMap<>();

    static {
        FIRE_PROC.put("agm_missile_1rack", "AgmMissilerackgoProcedure");
        FIRE_PROC.put("agm_missile_2rack", "AgmMissilerackgoProcedure");
        FIRE_PROC.put("ag_mmissilemixed_rack", "AgmmissilemixedrackgoProcedure");
        FIRE_PROC.put("antiairmissilelauncherblock", "AntiairmissilelaunchergoProcedure");
        FIRE_PROC.put("antitankemissilelauncher", "AntitankMissilelaunchergoProcedure");
        FIRE_PROC.put("antitankemissilelauncherh_2", "AntitankMissilelaunchergoProcedure");
        FIRE_PROC.put("bomb", "BombgoProcedure");
        FIRE_PROC.put("bombrack", "BombrackgoProcedure");
        FIRE_PROC.put("close_missile_1rack", "CloseMissile1rackgoProcedure");
        FIRE_PROC.put("clusterbombblock", "ClusterBombgoProcedure");
        FIRE_PROC.put("cluster_bombrack", "ClusterBombrackgoProcedure");
        FIRE_PROC.put("countermeasurelauncher_2", "Countermeasurelauncher2goProcedure");
        FIRE_PROC.put("countermeasurelauncher", "Countermeasure_launcher_goProcedure");
        FIRE_PROC.put("cruisemissileblock", "CruisemissilegoProcedure");
        FIRE_PROC.put("cruisemissilerack", "CruisemissilerackgoProcedure");
        FIRE_PROC.put("earthpenetratorbomb", "EarthpenetratorBombgoProcedure");
        FIRE_PROC.put("earthpenetratorbombrack", "EarthpenetratorBombrackgoProcedure");
        FIRE_PROC.put("far_missile_1rack", "FarMissile1rackgoProcedure");
        FIRE_PROC.put("farrocketslauncherhead", "FarrocketslaunchergoProcedure");
        FIRE_PROC.put("fire_bomb", "FireBombgoProcedure");
        FIRE_PROC.put("fire_bombrack", "FireBombrackgoProcedure");
        FIRE_PROC.put("groundmissile_1", "Groundmissile1goProcedure");
        FIRE_PROC.put("groundmissile_2", "Groundmissile2goProcedure");
        FIRE_PROC.put("groundmissile_3", "Groundmissile3goProcedure");
        FIRE_PROC.put("groundmissilelauncherhead", "GroundmissilelaunchergoProcedure");
        FIRE_PROC.put("heavy_rocketpod_2", "HeavyrocketpodgoProcedure");
        FIRE_PROC.put("heavy_rocketpod", "HeavyrocketpodgoProcedure");
        
        
        
        
        
        FIRE_PROC.put("rocketpod_1", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_2", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_3", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_4", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_5", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_6", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_7", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_8", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_9", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_10", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_11", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_12", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_13", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpod_14", "RocketpodfireProcedure");
        FIRE_PROC.put("rocketpodsecond_1", "Rocketpodfire2Procedure");
        FIRE_PROC.put("rocketpodsecond_2", "Rocketpodfire2Procedure");
        FIRE_PROC.put("rocketpodsecond_3", "Rocketpodfire2Procedure");
        FIRE_PROC.put("rocketpodsecond_4", "Rocketpodfire2Procedure");
        FIRE_PROC.put("rocketpodsecond_5", "Rocketpodfire2Procedure");
        FIRE_PROC.put("rocketpodsecond_6", "Rocketpodfire2Procedure");
        FIRE_PROC.put("rocketpodsecond_7", "Rocketpodfire2Procedure");
        FIRE_PROC.put("rocketpodsecond_8", "Rocketpodfire2Procedure");
        FIRE_PROC.put("rocketpodsecond_9", "Rocketpodfire2Procedure");
        FIRE_PROC.put("rocketpodsecondleft_1", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondleft_2", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondleft_3", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondleft_4", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondleft_5", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondleft_6", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondleft_7", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondleft_8", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondleft_9", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondright_1", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondright_2", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondright_3", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondright_4", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondright_5", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondright_6", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondright_7", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondright_8", "Rocketpodfire3Procedure");
        FIRE_PROC.put("rocketpodsecondright_9", "Rocketpodfire3Procedure");
        FIRE_PROC.put("highresistancebombblock", "HighresistancebombgoProcedure");
        FIRE_PROC.put("highresistancebombrack", "HighresistancebombrackgoProcedure");
        FIRE_PROC.put("jdam_1rack", "Jdam1rackgoProcedure");
        FIRE_PROC.put("jdam_2rack", "Jdam2rackgoProcedure");
        FIRE_PROC.put("littilebombblock", "LittilebombgoProcedure");
        FIRE_PROC.put("medium_bomb", "MediumBombgoProcedure");
        FIRE_PROC.put("medium_bombrack", "MediumBombrackgoProcedure");
        FIRE_PROC.put("mediumrocketpod", "MediumrocketpodgoProcedure");
        FIRE_PROC.put("medium_missile_rack", "Missile2rackgoProcedure");
        FIRE_PROC.put("missilelauncher", "MissilelaunchergoProcedure");
        FIRE_PROC.put("laser_guided_missile_rack", "MissilerackgoProcedure");
        FIRE_PROC.put("nuclearcruisemissile", "Nuclear_cruise_missile_goProcedure");
        FIRE_PROC.put("nuclearcruisemissilerack", "Nuclear_cruise_missile_rack_goProcedure");
        FIRE_PROC.put("portableantimissilesystemon", "PortableantimissilesystemgoProcedure");
    }

    
    public static final Map<String, String> RACK_RELOAD = new java.util.HashMap<>();

    static {
        RACK_RELOAD.put("laser_guided_missile", "laser_guided_missile_rack");
        RACK_RELOAD.put("bombitem", "bombrack");
        RACK_RELOAD.put("medium_missile", "medium_missile_rack");
        RACK_RELOAD.put("jdam_1", "jdam_1rack");
        RACK_RELOAD.put("clusterbombitem", "cluster_bombrack");
        RACK_RELOAD.put("closemissile_1", "close_missile_1rack");
        RACK_RELOAD.put("far_missile_1", "far_missile_1rack");
        RACK_RELOAD.put("earthpenetratorbombitem", "earthpenetratorbombrack");
        RACK_RELOAD.put("jdam_2", "jdam_2rack");
        RACK_RELOAD.put("agmmissile_1", "agm_missile_1rack");
        RACK_RELOAD.put("agmmissile_2", "agm_missile_2rack");
        RACK_RELOAD.put("highresistancebomb", "highresistancebombrack");
        RACK_RELOAD.put("fire_bombitem", "fire_bombrack");
        RACK_RELOAD.put("cruisemissileitem", "cruisemissilerack");
        RACK_RELOAD.put("medium_bombitem", "medium_bombrack");
        RACK_RELOAD.put("nuclearbombitem", "nuclearbombrack");
        RACK_RELOAD.put("nuclearcruisemissileitem", "nuclearcruisemissilerack");
    }

    
    private static final java.util.Set<String> EMPTY_MOUNT_PATHS = java.util.Set.of(
            "rack",
            "rocketpod", "rocketpodsecond",
            "rocketpodsecondleft", "rocketpodsecondright",
            "portableantimissilesystem");

    



    private static final Map<String, String[]> NBT_AMMO_KEYS = new java.util.HashMap<>();

    static {
        String[] heavy = {"高爆", "火焰", "制导"};
        NBT_AMMO_KEYS.put("heavy_rocketpod", heavy);
        NBT_AMMO_KEYS.put("heavy_rocketpod_2", heavy);
        NBT_AMMO_KEYS.put("farrocketslauncherhead",
                new String[]{"高爆", "火焰", "制导", "反导", "集束"});
        NBT_AMMO_KEYS.put("mediumrocketpod", new String[]{"rockets"});
        NBT_AMMO_KEYS.put("ag_mmissilemixed_rack",
                new String[]{"missile1ammo", "missile2ammo"});
        NBT_AMMO_KEYS.put("antiairmissilelauncherblock", new String[]{"missileammo"});
        String[] at = {"missile1ammo", "missile2ammo"};
        NBT_AMMO_KEYS.put("antitankemissilelauncher", at);
        NBT_AMMO_KEYS.put("antitankemissilelauncherh_2", at);
        NBT_AMMO_KEYS.put("countermeasurelauncher", new String[]{"ammo"});
        NBT_AMMO_KEYS.put("countermeasurelauncher_2", new String[]{"ammo"});
        NBT_AMMO_KEYS.put("missilelauncher", new String[]{"missileammo"});
        NBT_AMMO_KEYS.put("groundmissilelauncherhead",
                new String[]{"loadmissile", "loadmissile2", "loadmissile3", "loadmissile4"});
        NBT_AMMO_KEYS.put("portableantimissilesystemon", new String[]{"装填"});
    }

    



    private static final class ProbeBlockEntity extends BlockEntity {
        ProbeBlockEntity(BlockPos pos, BlockState state) {
            super(null, pos, state);
        }

        




        @Override
        public boolean isValidBlockState(BlockState state) {
            return state != null;
        }
    }

    private static final Map<Long, Long> LAST_FIRE_MS = new ConcurrentHashMap<>();

    private static String blockId(BlockEntity be) {
        try {
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock());
            return key == null ? "" : key.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String path(BlockEntity be) {
        String id = blockId(be);
        int i = id.indexOf(':');
        return i >= 0 ? id.substring(i + 1) : id;
    }

    private static String statePath(BlockState state) {
        try {
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            if (key == null || !NAMESPACE.equals(key.getNamespace())) {
                return "";
            }
            return key.getPath();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static boolean isEmptyMountPath(String path) {
        return path != null && EMPTY_MOUNT_PATHS.contains(path);
    }

    


    @Nullable
    private static Integer nbtAmmoReading(@Nullable BlockEntity be) {
        if (be == null) {
            return null;
        }
        try {
            String[] keys = NBT_AMMO_KEYS.get(path(be));
            if (keys == null) {
                return null;
            }
            var data = be.getPersistentData();
            double total = 0.0;
            for (String key : keys) {
                double v = data.getDouble(key);
                if (Double.isFinite(v) && v > 0.0) {
                    total += v;
                }
            }
            return total > 0.0 ? 1 : 0;
        } catch (Throwable ignored) {
            return null;
        }
    }

    
    public static boolean isFireBlockState(@Nullable BlockState state) {
        if (state == null) {
            return false;
        }
        try {
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            if (key == null || !NAMESPACE.equals(key.getNamespace())) {
                return false;
            }
            return FIRE_PROC.containsKey(key.getPath());
        } catch (Throwable ignored) {
            return false;
        }
    }

    








    @Nullable
    public static BlockEntity probe(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return null;
        }
        try {
            BlockEntity real = level.getBlockEntity(pos);
            if (real != null) {
                return real;
            }
            BlockState state = level.getBlockState(pos);
            if (!isFireBlockState(state) && !isEmptyMountPath(statePath(state))) {
                return null;
            }
            ProbeBlockEntity shadow = new ProbeBlockEntity(pos, state);
            shadow.setLevel(level);
            return shadow;
        } catch (Throwable ignored) {
            return null;
        }
    }

    
    public static boolean isWeapon(@Nullable BlockEntity be) {
        if (be == null) {
            return false;
        }
        try {
            String id = blockId(be);
            if (!id.startsWith(NAMESPACE + ":")) {
                return false;
            }
            return FIRE_PROC.containsKey(path(be)) || isEmptyMountPath(path(be));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static long keyOf(BlockEntity be) {
        long lvl = be.getLevel() == null ? 0L : (long) System.identityHashCode(be.getLevel());
        return (lvl << 32) ^ be.getBlockPos().asLong();
    }

    
    public static long cooldownRemainingMs(@Nullable BlockEntity be) {
        if (be == null) {
            return 0L;
        }
        Long last = LAST_FIRE_MS.get(keyOf(be));
        if (last == null) {
            return 0L;
        }
        long d = System.currentTimeMillis() - last;
        return d >= COOLDOWN_MS ? 0L : COOLDOWN_MS - d;
    }

    
    public static String describe(@Nullable BlockEntity be) {
        if (be == null) {
            return "面包武器";
        }
        return "面包·" + path(be);
    }

    
    public static int kindOf(@Nullable BlockEntity be) {
        if (be == null) {
            return TaovWeaponCompat.KIND_UNKNOWN;
        }
        String p = path(be).toLowerCase(java.util.Locale.ROOT);
        if (p.contains("cannon") || p.contains("gun") || p.contains("autocannon")) {
            return TaovWeaponCompat.KIND_MACHINE_GUN;
        }
        return TaovWeaponCompat.KIND_ROCKET;
    }

    
    public static TaovWeaponCompat.WeaponReadiness readiness(@Nullable BlockEntity be, long ownCooldownMs) {
        String name = describe(be);
        if (be == null) {
            return new TaovWeaponCompat.WeaponReadiness(WeaponHudStatus.STATE_UNKNOWN, 0L, name);
        }
        if (isEmptyMountPath(path(be))) {
            return new TaovWeaponCompat.WeaponReadiness(WeaponHudStatus.STATE_NO_AMMO, 0L, name);
        }
        Integer ammo = nbtAmmoReading(be);
        if (ammo != null && ammo <= 0) {
            return new TaovWeaponCompat.WeaponReadiness(WeaponHudStatus.STATE_NO_AMMO, 0L, name);
        }
        long cd = cooldownRemainingMs(be);
        int state = WeaponHudStatus.decideState(ammo, Boolean.TRUE, cd, ownCooldownMs);
        return new TaovWeaponCompat.WeaponReadiness(state, WeaponHudStatus.effectiveCooldownMs(cd, ownCooldownMs), name);
    }

    public static double aimErrorDeg(@Nullable BlockEntity be, @Nullable Vector3dc dir) {
        return (be == null || dir == null) ? Double.NaN : 0.0;
    }

    



    public static Object tryFireAt(@Nullable BlockEntity be, @Nullable Vector3dc target, @Nullable String reason) {
        if (be == null) {
            return TaovWeaponCompat.FireOutcome.failure("方块实体不存在");
        }
        if (target == null) {
            return TaovWeaponCompat.FireOutcome.failure("目标点为空");
        }
        String p = path(be);
        if (isEmptyMountPath(p)) {
            return TaovWeaponCompat.FireOutcome.failure("无弹");
        }
        Integer ammo = nbtAmmoReading(be);
        if (ammo != null && ammo <= 0) {
            return TaovWeaponCompat.FireOutcome.failure("无弹");
        }
        String proc = FIRE_PROC.get(p);
        if (proc == null) {
            return TaovWeaponCompat.FireOutcome.failure("不是面包可开火方块:" + p);
        }
        if (!(be.getLevel() instanceof ServerLevel level)) {
            return TaovWeaponCompat.FireOutcome.failure("仅在服务端开火");
        }
        long cd = cooldownRemainingMs(be);
        if (cd > 0L) {
            return TaovWeaponCompat.FireOutcome.failure("冷却中 " + cd + "ms");
        }
        try {
            BlockPos pos = be.getBlockPos();
            
            var data = be.getPersistentData();
            data.putDouble("target_x", target.x());
            data.putDouble("target_y", target.y());
            data.putDouble("target_z", target.z());
            data.putBoolean("坐标模式", true);
            data.putBoolean("锁定模式", false);

            
            Class<?> pc;
            
            
            ClassLoader procLoader = be.getClass().getClassLoader();
            try {
                BlockState probeState = be.getBlockState();
                if (probeState != null) {
                    procLoader = probeState.getBlock().getClass().getClassLoader();
                }
            } catch (Throwable ignored) {
            }
            try {
                pc = Class.forName(PROC_PACKAGE + proc, false, procLoader);
            } catch (Throwable first) {
                try {
                    pc = Class.forName(PROC_PACKAGE + proc, false, be.getClass().getClassLoader());
                } catch (Throwable second) {
                    pc = Class.forName(PROC_PACKAGE + proc);
                }
            }
            Method exec4 = null;
            Method exec5 = null;
            for (Method m : pc.getMethods()) {
                if (!m.getName().equals("execute")) {
                    continue;
                }
                if (m.getParameterCount() == 4) {
                    exec4 = m;
                } else if (m.getParameterCount() == 5
                        && m.getParameterTypes()[4].isAssignableFrom(net.minecraft.world.level.block.state.BlockState.class)) {
                    exec5 = m;
                }
            }
            if (exec4 == null && exec5 == null) {
                return TaovWeaponCompat.FireOutcome.failure(
                        "找不到 " + proc + ".execute(Level,double,double,double[,BlockState])");
            }
            if (exec4 != null) {
                exec4.setAccessible(true);
                exec4.invoke(null, level, (double) pos.getX(), (double) pos.getY(), (double) pos.getZ());
            } else {
                
                exec5.setAccessible(true);
                exec5.invoke(null, level, (double) pos.getX(), (double) pos.getY(), (double) pos.getZ(),
                        be.getBlockState());
            }
            LAST_FIRE_MS.put(keyOf(be), System.currentTimeMillis());
            return TaovWeaponCompat.FireOutcome.success("面包开火:" + p + " → " + proc + " (target=" +
                    String.format(java.util.Locale.ROOT, "%.1f,%.1f,%.1f", target.x(), target.y(), target.z()) + ")");
        } catch (Throwable t) {
            try {
                HelicopterFireControl.LOGGER.warn("[兼容] 面包开火失败 @ {} proc={}：{}", p, proc, t);
            } catch (Throwable ignored) {
            }
            return TaovWeaponCompat.FireOutcome.failure("面包开火异常:" + t.getClass().getSimpleName());
        }
    }

    
    public static Map<String, String> fireTable() {
        return java.util.Collections.unmodifiableMap(FIRE_PROC);
    }

    public static void resetCooldowns() {
        LAST_FIRE_MS.clear();
    }
}
