package com.helicopter.firecontrol.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.helicopter.firecontrol.HelicopterFireControl;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;



































public final class ChaseCameraConfig {

    
    public static final String SUBDIRECTORY = "helicopter_firecontrol";

    
    public static final String FILE_NAME = "camera.json";

    
    public static final String CONFIG_DIR_PROPERTY = "hfc.configDir";

    

    
    public static final double DEFAULT_HEIGHT_OFFSET = 0.0;
    
    public static final double DEFAULT_SIDE_OFFSET = 0.0;
    







    public static final double DEFAULT_PITCH_OFFSET_DEG = -10.0;
    
    public static final double DEFAULT_DISTANCE_SCALE = 1.0;

    
    public static final boolean DEFAULT_ANTI_CLIP = true;
    
    public static final double DEFAULT_ANTI_CLIP_MARGIN_BLOCKS = 0.5;
    
    public static final double DEFAULT_CAMERA_LOCK_TAU_SEC = 0.0;
    
    public static final double DEFAULT_CAMERA_LOCK_YAW_RATE_MAX = 720.0;

    
    public static final int CONFIG_VERSION = 2;

    








    public static final boolean DEFAULT_FIRST_PERSON_PITCH_OFFSET = true;
    private static volatile boolean firstPersonPitchOffset = DEFAULT_FIRST_PERSON_PITCH_OFFSET;

    

    public static final double HEIGHT_OFFSET_MIN = -3.0;
    public static final double HEIGHT_OFFSET_MAX = 8.0;
    public static final double SIDE_OFFSET_MIN = -4.0;
    public static final double SIDE_OFFSET_MAX = 4.0;
    public static final double PITCH_OFFSET_MIN = -30.0;
    public static final double PITCH_OFFSET_MAX = 30.0;
    public static final double DISTANCE_SCALE_MIN = 0.5;
    public static final double DISTANCE_SCALE_MAX = 2.0;
    
    public static final double ANTI_CLIP_MARGIN_MIN = 0.0;
    public static final double ANTI_CLIP_MARGIN_MAX = 3.0;
    
    public static final double CAMERA_LOCK_TAU_MIN = 0.0;
    public static final double CAMERA_LOCK_TAU_MAX = 1.0;
    
    public static final double CAMERA_LOCK_RATE_MIN = 5.0;
    public static final double CAMERA_LOCK_RATE_MAX = 720.0;

    
    private static final double ROUND_FACTOR = 1000.0;

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    

    private static volatile double heightOffset = DEFAULT_HEIGHT_OFFSET;
    private static volatile double sideOffset = DEFAULT_SIDE_OFFSET;
    private static volatile double pitchOffsetDeg = DEFAULT_PITCH_OFFSET_DEG;
    private static volatile double distanceScale = DEFAULT_DISTANCE_SCALE;
    private static volatile boolean antiClip = DEFAULT_ANTI_CLIP;
    private static volatile double antiClipMarginBlocks = DEFAULT_ANTI_CLIP_MARGIN_BLOCKS;
    private static volatile double cameraLockTauSec = DEFAULT_CAMERA_LOCK_TAU_SEC;
    private static volatile double cameraLockYawRateMax = DEFAULT_CAMERA_LOCK_YAW_RATE_MAX;

    
    private static volatile boolean loaded;

    
    private static volatile boolean dirty;

    
    private static volatile long lastSaveMs;

    private ChaseCameraConfig() {
    }

    

    
    public static double heightOffset() {
        return heightOffset;
    }

    
    public static double sideOffset() {
        return sideOffset;
    }

    
    public static double pitchOffsetDeg() {
        return pitchOffsetDeg;
    }

    
    public static double distanceScale() {
        return distanceScale;
    }

    
    public static boolean antiClip() {
        return antiClip;
    }

    
    public static double antiClipMarginBlocks() {
        return antiClipMarginBlocks;
    }

    
    public static double cameraLockTauSec() {
        return cameraLockTauSec;
    }

    
    public static double cameraLockYawRateMaxDegPerSec() {
        return cameraLockYawRateMax;
    }

    
    public static boolean firstPersonPitchOffset() {
        return firstPersonPitchOffset;
    }

    
    public static boolean isLoaded() {
        return loaded;
    }

    

    







    public static void adjust(double addHeight, double addSide, double addPitchUp, double addDistance) {
        ensureLoaded();
        synchronized (ChaseCameraConfig.class) {
            heightOffset = clampRound(heightOffset + finiteOrZero(addHeight),
                    HEIGHT_OFFSET_MIN, HEIGHT_OFFSET_MAX);
            sideOffset = clampRound(sideOffset + finiteOrZero(addSide),
                    SIDE_OFFSET_MIN, SIDE_OFFSET_MAX);
            pitchOffsetDeg = clampRound(pitchOffsetDeg + finiteOrZero(addPitchUp),
                    PITCH_OFFSET_MIN, PITCH_OFFSET_MAX);
            distanceScale = clampRound(distanceScale + finiteOrZero(addDistance),
                    DISTANCE_SCALE_MIN, DISTANCE_SCALE_MAX);
            dirty = true;
        }
    }

    
    public static boolean hasUnsaved() {
        return dirty;
    }

    private static double finiteOrZero(double v) {
        return Double.isFinite(v) ? v : 0.0;
    }

    private static double clampRound(double v, double min, double max) {
        double c = Math.max(min, Math.min(max, v));
        return Math.round(c * ROUND_FACTOR) / ROUND_FACTOR;
    }

    

    
    public static synchronized void ensureLoaded() {
        if (!loaded) {
            load();
        }
    }

    
    public static Path configFile() {
        String override = System.getProperty(CONFIG_DIR_PROPERTY);
        Path dir = (override != null && !override.isBlank())
                ? Paths.get(override)
                : FMLPaths.CONFIGDIR.get();
        return dir.resolve(SUBDIRECTORY).resolve(FILE_NAME);
    }

    
    public static synchronized void load() {
        Path file = configFile();
        try {
            ensureDefaultFile(file);
        } catch (IOException | RuntimeException e) {
            HelicopterFireControl.LOGGER.error(
                    "[镜头配置] 生成默认配置失败（本轮用内存默认值） 路径={} 原因={}", file, e.toString());
        }
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(text);
            if (!parsed.isJsonObject()) {
                throw new IllegalStateException("根节点不是 JSON 对象");
            }
            JsonObject root = parsed.getAsJsonObject();
            double h = num(root, "chaseHeightOffset", DEFAULT_HEIGHT_OFFSET,
                    HEIGHT_OFFSET_MIN, HEIGHT_OFFSET_MAX);
            double s = num(root, "chaseSideOffset", DEFAULT_SIDE_OFFSET,
                    SIDE_OFFSET_MIN, SIDE_OFFSET_MAX);
            
            
            
            
            int version = intValue(root, "chaseConfigVersion", 0);
            double p = num(root, "chasePitchOffsetDeg", DEFAULT_PITCH_OFFSET_DEG,
                    PITCH_OFFSET_MIN, PITCH_OFFSET_MAX);
            if (version < CONFIG_VERSION) {
                p = DEFAULT_PITCH_OFFSET_DEG;
            }
            double d = num(root, "chaseDistanceScale", DEFAULT_DISTANCE_SCALE,
                    DISTANCE_SCALE_MIN, DISTANCE_SCALE_MAX);
            boolean ac = bool(root, "chaseAntiClip", DEFAULT_ANTI_CLIP);
            double acm = num(root, "chaseAntiClipMarginBlocks", DEFAULT_ANTI_CLIP_MARGIN_BLOCKS,
                    ANTI_CLIP_MARGIN_MIN, ANTI_CLIP_MARGIN_MAX);
            double tau = num(root, "cameraLockTauSec", DEFAULT_CAMERA_LOCK_TAU_SEC,
                    CAMERA_LOCK_TAU_MIN, CAMERA_LOCK_TAU_MAX);
            double rate = num(root, "cameraLockYawRateMaxDegPerSec", DEFAULT_CAMERA_LOCK_YAW_RATE_MAX,
                    CAMERA_LOCK_RATE_MIN, CAMERA_LOCK_RATE_MAX);
            boolean fpPitch = bool(root, "firstPersonPitchOffset",
                    DEFAULT_FIRST_PERSON_PITCH_OFFSET);   
            synchronized (ChaseCameraConfig.class) {
                heightOffset = h;
                sideOffset = s;
                pitchOffsetDeg = p;
                distanceScale = d;
                antiClip = ac;
                antiClipMarginBlocks = acm;
                cameraLockTauSec = tau;
                cameraLockYawRateMax = rate;
                firstPersonPitchOffset = fpPitch;
            }
        } catch (IOException | RuntimeException e) {
            
            HelicopterFireControl.LOGGER.warn(
                    "[镜头配置] 读取失败，保持当前值不变 路径={} 原因={}", file, e.toString());
        }
        loaded = true;
        HelicopterFireControl.LOGGER.info(
                "[镜头配置] 载入 路径={} 高={} 侧={} 俯={}° 距={} 防穿模={} 余量={} 过渡τ={}s 角速度上限={}°/s",
                file, heightOffset, sideOffset, pitchOffsetDeg, distanceScale,
                antiClip, antiClipMarginBlocks, cameraLockTauSec, cameraLockYawRateMax);
    }

    





    public static final long SAVE_INTERVAL_MS = 1000L;

    public static void saveIfDue(long nowMs) {
        if (!dirty) {
            return;
        }
        synchronized (ChaseCameraConfig.class) {
            if (!dirty) {
                return;
            }
            if (nowMs - lastSaveMs < SAVE_INTERVAL_MS) {
                return;
            }
            saveLocked();
            dirty = false;
            lastSaveMs = nowMs;
        }
    }

    
    public static void saveNow() {
        if (!dirty) {
            return;
        }
        synchronized (ChaseCameraConfig.class) {
            if (!dirty) {
                return;
            }
            saveLocked();
            dirty = false;
            lastSaveMs = System.currentTimeMillis();
        }
    }

    
    private static void saveLocked() {
        Path file = configFile();
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, jsonText(heightOffset, sideOffset, pitchOffsetDeg, distanceScale,
                            antiClip, antiClipMarginBlocks, cameraLockTauSec, cameraLockYawRateMax),
                    StandardCharsets.UTF_8);
            HelicopterFireControl.LOGGER.info(
                    "[镜头配置] 已保存 路径={} 高={} 侧={} 俯={}° 距={} 防穿模={}",
                    file, heightOffset, sideOffset, pitchOffsetDeg, distanceScale, antiClip);
        } catch (IOException | RuntimeException e) {
            HelicopterFireControl.LOGGER.warn(
                    "[镜头配置] 保存失败（调整仍在本局生效） 路径={} 原因={}", file, e.toString());
        }
    }

    

    private static void ensureDefaultFile(Path file) throws IOException {
        if (Files.exists(file)) {
            return;
        }
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, jsonText(DEFAULT_HEIGHT_OFFSET, DEFAULT_SIDE_OFFSET,
                DEFAULT_PITCH_OFFSET_DEG, DEFAULT_DISTANCE_SCALE,
                DEFAULT_ANTI_CLIP, DEFAULT_ANTI_CLIP_MARGIN_BLOCKS,
                DEFAULT_CAMERA_LOCK_TAU_SEC, DEFAULT_CAMERA_LOCK_YAW_RATE_MAX),
                StandardCharsets.UTF_8);
        HelicopterFireControl.LOGGER.info("[镜头配置] 未找到配置文件，已生成默认值：{}", file);
    }

    
    static String jsonText(double h, double s, double p, double d,
                           boolean antiClipOn, double antiClipMargin,
                           double lockTau, double lockRate) {
        JsonObject root = new JsonObject();
        root.addProperty("chaseConfigVersion", CONFIG_VERSION);
        root.addProperty("_comment_chaseConfigVersion",
                "配置版本号。旧版文件（无此键）升级时会按新版默认值迁移俯仰偏移（新默认 −10°）。");
        root.addProperty("_readme",
                "直升机火控 · 第三人称镜头偏好（纯客户端，按玩家本地保存）。游戏内驾驶本模组火控"
                        + "且第三人称时用方向键实时调：↑↓ 高度、←→ 侧向；按住 Shift 步长 1.0；"
                        + "Ctrl+↑↓ 俯仰、Ctrl+←→ 距离。改完保存即可（游戏内调整会自动写盘）。");
        root.addProperty("_warning",
                "非法值（非数字 / NaN / 超范围）会被回退成默认值并在客户端日志 WARN。");
        numEntry(root, "chaseHeightOffset", h, HEIGHT_OFFSET_MIN, HEIGHT_OFFSET_MAX,
                "高度偏移（格，正 = 镜头抬高）。↑/↓ 每次 ±0.25，按住 Shift ±1.0。");
        numEntry(root, "chaseSideOffset", s, SIDE_OFFSET_MIN, SIDE_OFFSET_MAX,
                "侧向偏移（格，正 = 镜头偏向画面右侧＝右肩后；负 = 左肩后）。←/→ 每次 ±0.25，Shift ±1.0。");
        numEntry(root, "chasePitchOffsetDeg", p, PITCH_OFFSET_MIN, PITCH_OFFSET_MAX,
                "俯仰偏移（度，正 = 抬头/视线抬高，与 Minecraft getXRot 正=低头相反）。Ctrl+↑/↓ 每次 ±1°。");
        numEntry(root, "chaseDistanceScale", d, DISTANCE_SCALE_MIN, DISTANCE_SCALE_MAX,
                "距离缩放（1.0 = 自适应默认距离，乘在滚轮缩放之后）。Ctrl+←/→ 每次 ∓0.05。");
        numEntry(root, "chaseAntiClipMarginBlocks", antiClipMargin,
                ANTI_CLIP_MARGIN_MIN, ANTI_CLIP_MARGIN_MAX,
                "机体包围盒防穿模余量（格）：相机落进机体 bbox 外扩这么多格的范围内时，"
                        + "沿「相机→机体中心」方向推到盒外。0 = 贴着机体表面推。");
        numEntry(root, "cameraLockTauSec", lockTau,
                CAMERA_LOCK_TAU_MIN, CAMERA_LOCK_TAU_MAX,
                "头瞄世界锁定的相机一阶低通 τ 秒（0 = 只限角速度，不平滑）。默认 0.12。");
        numEntry(root, "cameraLockYawRateMaxDegPerSec", lockRate,
                CAMERA_LOCK_RATE_MIN, CAMERA_LOCK_RATE_MAX,
                "头瞄世界锁定的相机偏航角速度上限 度/秒。默认 90；调小=视角过渡更慢更稳。");
        root.addProperty("_comment_chaseAntiClip",
                "机体包围盒防穿模开关。默认 true —— 相机落进机体内部时沿「相机→机体中心」推出去（只改位置）。");
        root.addProperty("chaseAntiClip", antiClipOn);
        root.addProperty("_comment_firstPersonPitchOffset",
                "★ v0.4.0：第一人称是否吃与第三人称同一个俯仰偏移。默认 true ⇒ 两种视角朝向一致；"
                        + "false ⇒ 回到旧行为（第一人称不吃俯仰偏移）。");
        root.addProperty("firstPersonPitchOffset", firstPersonPitchOffset);
        return GSON.toJson(root) + System.lineSeparator();
    }

    
    private static int intValue(JsonObject root, String key, int def) {
        JsonElement e = root.get(key);
        if (e == null || e.isJsonNull()) {
            return def;
        }
        try {
            return e.getAsInt();
        } catch (RuntimeException ex) {
            return def;
        }
    }

    
    private static boolean bool(JsonObject root, String key, boolean def) {
        JsonElement e = root.get(key);
        if (e == null || e.isJsonNull()) {
            return def;
        }
        if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isBoolean()) {
            HelicopterFireControl.LOGGER.warn("[镜头配置] {}=…（不是 true/false），回退默认 {}", key, def);
            return def;
        }
        return e.getAsBoolean();
    }

    private static void numEntry(JsonObject root, String key, double value,
                                 double min, double max, String comment) {
        root.addProperty("_comment_" + key, comment + "  范围 [" + min + ", " + max + "]");
        root.addProperty(key, value);
    }

    




    private static double num(JsonObject root, String key, double def, double min, double max) {
        JsonElement e = root.get(key);
        if (e == null || e.isJsonNull()) {
            return def;   
        }
        if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) {
            HelicopterFireControl.LOGGER.warn("[镜头配置] {}=…（不是数字），回退默认 {}", key, def);
            return def;
        }
        double v;
        try {
            v = e.getAsDouble();
        } catch (RuntimeException ex) {
            HelicopterFireControl.LOGGER.warn("[镜头配置] {}=…（类型转换失败），回退默认 {}", key, def);
            return def;
        }
        if (!Double.isFinite(v)) {
            HelicopterFireControl.LOGGER.warn("[镜头配置] {}={}（NaN/无穷），回退默认 {}", key, v, def);
            return def;
        }
        if (v < min || v > max) {
            HelicopterFireControl.LOGGER.warn(
                    "[镜头配置] {}={}（超出 {}~{}），回退默认 {}", key, v, min, max, def);
            return def;
        }
        return v;
    }
}
