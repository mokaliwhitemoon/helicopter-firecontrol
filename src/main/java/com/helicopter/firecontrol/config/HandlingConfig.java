package com.helicopter.firecontrol.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.helicopter.firecontrol.control.HeadAimDirector;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;














































public final class HandlingConfig {

    
    public static final String SUBDIRECTORY = "helicopter_firecontrol";

    
    public static final String FILE_NAME = "handling.json";

    
    public static final String CONFIG_DIR_PROPERTY = "hfc.configDir";

    
    public static volatile boolean AUTO_RELOAD = true;

    
    public static final int AUTO_RELOAD_INTERVAL_TICKS = 100;

    

















































    public static final int FIELD_COUNT = 90;

    private static final Logger LOG = LoggerFactory.getLogger("HelicopterFireControl");

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    
    private static volatile boolean loaded;

    
    private static volatile int lastAppliedCount;

    
    private static volatile List<String> lastWarnings = Collections.emptyList();

    
    private static volatile long lastModifiedSeen = Long.MIN_VALUE;

    
    private static int autoReloadTickCounter;

    private HandlingConfig() {
    }

    
    
    

    





    public static Path configFile() {
        String override = System.getProperty(CONFIG_DIR_PROPERTY);
        Path dir = (override != null && !override.isBlank())
                ? Paths.get(override)
                : FMLPaths.CONFIGDIR.get();
        return dir.resolve(SUBDIRECTORY).resolve(FILE_NAME);
    }

    
    
    

    
    public static synchronized void ensureLoaded() {
        if (!loaded) {
            load();
        }
    }

    




    public static synchronized void load() {
        Path file = configFile();
        try {
            ensureDefaultFile(file);
        } catch (IOException | RuntimeException e) {
            LOG.error("[手感配置] 生成默认配置失败（本轮用内存默认值） 路径={} 原因={}",
                    file, e.toString());
        }
        loaded = true;
        reload();
        LOG.info("[手感配置] 载入 路径={} 项数={} 版本={}",
                file, lastAppliedCount, HandlingTuning.VERSION);
    }

    







    public static synchronized int reload() {
        Path file = configFile();
        JsonObject root;
        try {
            ensureDefaultFile(file);
            String text = Files.readString(file, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(text);
            if (!parsed.isJsonObject()) {
                throw new IllegalStateException("根节点不是 JSON 对象");
            }
            root = parsed.getAsJsonObject();
            lastModifiedSeen = Files.getLastModifiedTime(file).toMillis();
        } catch (IOException | RuntimeException e) {
            lastWarnings = List.of("读取失败: " + e);
            LOG.warn("[手感配置] 读取失败，保持当前值不变 路径={} 原因={}", file, e.toString());
            return -1;
        }

        List<String> warns = new ArrayList<>();
        HandlingTuning.Snapshot next = readSnapshot(root, warns);
        HandlingTuning.apply(next);
        applyToHeadAimDirector(next);

        lastAppliedCount = FIELD_COUNT;
        lastWarnings = List.copyOf(warns);
        for (String w : warns) {
            LOG.warn("[手感配置] {}（已回退默认值）", w);
        }
        
        LOG.info("[手感] {}（其余键见 handling.json）", HandlingTuning.describePreset(next));
        LOG.info("[手感配置] 已重载 {} 项（非法回退 {} 项） 路径={}",
                lastAppliedCount, warns.size(), file);
        return lastAppliedCount;
    }

    


    public static void onServerTick() {
        if (!AUTO_RELOAD) {
            return;
        }
        if (++autoReloadTickCounter < AUTO_RELOAD_INTERVAL_TICKS) {
            return;
        }
        autoReloadTickCounter = 0;
        checkAutoReload();
    }

    
    public static synchronized void checkAutoReload() {
        ensureLoaded();
        Path file = configFile();
        try {
            if (!Files.exists(file)) {
                reload();
                return;
            }
            long mtime = Files.getLastModifiedTime(file).toMillis();
            if (mtime == lastModifiedSeen) {
                return;
            }
        } catch (IOException e) {
            LOG.warn("[手感配置] 检查文件时间戳失败：{}", e.toString());
            return;
        }
        reload();
    }

    
    
    

    
    public static int lastAppliedCount() {
        return lastAppliedCount;
    }

    
    public static List<String> lastWarnings() {
        return lastWarnings;
    }

    
    public static boolean isLoaded() {
        return loaded;
    }

    
    public static String currentPreset() {
        return HandlingTuning.get().preset;
    }

    
    private static final java.util.regex.Pattern PRESET_KEY_PATTERN =
            java.util.regex.Pattern.compile("(\"preset\"\\s*:\\s*)\"[^\"]*\"");

    










    public static synchronized int writePreset(String preset) {
        String target = HandlingTuning.normalizePreset(preset);
        Path file = configFile();
        try {
            ensureDefaultFile(file);
            String text = Files.readString(file, StandardCharsets.UTF_8);
            
            
            if (!PRESET_KEY_PATTERN.matcher(text).find()) {
                String stripped = stripLegacyPresetKeys(text);
                if (!stripped.equals(text)) {
                    text = stripped;
                    LOG.info("[手感配置] 旧版文件没有 preset 键：已移除被档位接管的旧键 {}",
                            String.join("/", HandlingTuning.PRESET_OVERRIDDEN_KEYS));
                }
            }
            String replaced = replacePresetKey(text, target);
            if (!replaced.equals(text)) {
                Files.writeString(file, replaced, StandardCharsets.UTF_8);
            }
        } catch (IOException | RuntimeException e) {
            lastWarnings = List.of("写入 preset 失败: " + e);
            LOG.warn("[手感配置] 写入 preset={} 失败 路径={} 原因={}",
                    target, file, e.toString());
            return -1;
        }
        return reload();
    }

    






    private static String stripLegacyPresetKeys(String text) {
        try {
            JsonElement parsed = JsonParser.parseString(text);
            if (!parsed.isJsonObject()) {
                return text;
            }
            JsonObject root = parsed.getAsJsonObject();
            boolean removed = false;
            for (String key : HandlingTuning.PRESET_OVERRIDDEN_KEYS) {
                if (root.has(key)) {
                    root.remove(key);
                    removed = true;
                }
            }
            if (!removed) {
                return text;
            }
            return GSON.toJson(root) + System.lineSeparator();
        } catch (RuntimeException e) {
            return text;
        }
    }

    





    static String replacePresetKey(String text, String target) {
        java.util.regex.Matcher m = PRESET_KEY_PATTERN.matcher(text);
        String line = "\"preset\": \"" + target + "\"";
        if (m.find()) {
            return m.replaceFirst(java.util.regex.Matcher.quoteReplacement(line));
        }
        int brace = text.indexOf('{');
        if (brace < 0) {
            return text;
        }
        String newline = text.contains("\r\n") ? "\r\n" : System.lineSeparator();
        String ins = newline + "  " + line + ",";
        return text.substring(0, brace + 1) + ins + text.substring(brace + 1);
    }

    
    
    

    
    private static HandlingTuning.Snapshot readSnapshot(JsonObject root, List<String> warns) {
        
        
        
        
        
        String rawPreset = HandlingTuning.DEFAULT_PRESET;
        boolean hasPresetKey = root.has("preset");
        JsonElement presetEl = root.get("preset");
        if (presetEl != null && !presetEl.isJsonNull()) {
            if (presetEl.isJsonPrimitive() && presetEl.getAsJsonPrimitive().isString()) {
                rawPreset = presetEl.getAsString();
            } else {
                warns.add("preset=" + presetEl + "（不是字符串）");
            }
        }
        String preset = HandlingTuning.normalizePreset(rawPreset);
        if (!HandlingTuning.isValidPreset(rawPreset)) {
            warns.add("preset=" + rawPreset + "（非法/写错，回退 "
                    + HandlingTuning.DEFAULT_PRESET + "）");
        }
        
        
        HandlingTuning.Snapshot d = HandlingTuning.presetBaseline(preset);
        HandlingTuning.Snapshot s = d.copy();

        
        
        if (hasPresetKey) {
            s.enableVerticalGovernor = bool(root, "enableVerticalGovernor",
                    d.enableVerticalGovernor, warns);
            s.enableLandingAssist = bool(root, "enableLandingAssist",
                    d.enableLandingAssist, warns);
        }

        
        JsonElement versionEl = root.get("version");
        if (versionEl != null && versionEl.isJsonPrimitive()
                && !HandlingTuning.VERSION.equals(versionEl.getAsString())) {
            warns.add("version=" + versionEl.getAsString() + "（程序版本 " + HandlingTuning.VERSION
                    + "，仍按当前字段名解析）");
        }

        
        s.vzMaxUp = num(root, "vzMaxUp", d.vzMaxUp, 0.10, 20.0, warns);
        s.vzMaxDown = num(root, "vzMaxDown", d.vzMaxDown, 0.10, 20.0, warns);
        s.accUp = num(root, "accUp", d.accUp, 0.10, 50.0, warns);
        s.accDown = num(root, "accDown", d.accDown, 0.10, 50.0, warns);
        s.deadband = num(root, "deadband", d.deadband, 0.0, 0.50, warns);
        s.kp = num(root, "kp", d.kp, 0.0, 5.0, warns);
        s.ki = num(root, "ki", d.ki, 0.0, 5.0, warns);
        s.vyWindowSec = num(root, "vyWindowSec", d.vyWindowSec, 0.05, 5.0, warns);
        s.tauVy = num(root, "tauVy", d.tauVy, 0.01, 5.0, warns);
        
        s.hudAnimTauSec = num(root, "hudAnimTauSec", d.hudAnimTauSec, 0.0, 2.0, warns);
        s.wLateralPxPerDeg = num(root, "wLateralPxPerDeg", d.wLateralPxPerDeg, 0.0, 5.0, warns);

        
        
        
        
        s.enableVerticalCap = bool(root, "enableVerticalCap", d.enableVerticalCap, warns);
        s.verticalCapUpMps = num(root, "verticalCapUpMps", d.verticalCapUpMps,
                0.10, 20.0, warns);
        s.verticalCapDownMps = num(root, "verticalCapDownMps", d.verticalCapDownMps,
                0.10, 20.0, warns);
        s.verticalCapSoftness = num(root, "verticalCapSoftness", d.verticalCapSoftness,
                HandlingTuning.VERTICAL_CAP_MIN_SOFTNESS, 2.0, warns);
        
        s.verticalAccelLimitMps2 = num(root, "verticalAccelLimitMps2",
                d.verticalAccelLimitMps2, 0.01, 50.0, warns);

        
        
        
        s.enableWeightThrustCap = bool(root, "enableWeightThrustCap",
                d.enableWeightThrustCap, warns);
        s.thrustToWeightMax = num(root, "thrustToWeightMax", d.thrustToWeightMax,
                HandlingTuning.THRUST_TO_WEIGHT_MIN, HandlingTuning.THRUST_TO_WEIGHT_MAX, warns);
        
        s.twAccelScale = num(root, "twAccelScale", d.twAccelScale, 0.01, 5.0, warns);
        s.twClimbRefHeightM = num(root, "twClimbRefHeightM", d.twClimbRefHeightM,
                0.5, 100.0, warns);
        s.twAgilityExponent = num(root, "twAgilityExponent", d.twAgilityExponent,
                0.0, 3.0, warns);
        
        s.enableTwDerivedVertical = bool(root, "enableTwDerivedVertical",
                d.enableTwDerivedVertical, warns);

        
        
        s.enableHorizontalCap = bool(root, "enableHorizontalCap",
                d.enableHorizontalCap, warns);
        
        s.enableWtProfile = bool(root, "enableWtProfile", d.enableWtProfile, warns);
        s.horizontalCapMps = num(root, "horizontalCapMps", d.horizontalCapMps,
                1.0, 100.0, warns);
        s.horizontalCapSoftness = num(root, "horizontalCapSoftness",
                d.horizontalCapSoftness,
                com.helicopter.firecontrol.control.SwashplateV2.HORIZONTAL_CAP_MIN_SOFTNESS,
                2.0, warns);

        
        
        
        
        s.enableCollectiveCeiling = bool(root, "enableCollectiveCeiling",
                d.enableCollectiveCeiling, warns);
        s.collectiveCeilingScale = num(root, "collectiveCeilingScale",
                d.collectiveCeilingScale, 0.05, 2.0, warns);
        s.enableAttitudePriority = bool(root, "enableAttitudePriority",
                d.enableAttitudePriority, warns);
        s.attitudePriorityEnterDeg = num(root, "attitudePriorityEnterDeg",
                d.attitudePriorityEnterDeg, 0.0, 89.0, warns);
        s.attitudePriorityExitDeg = num(root, "attitudePriorityExitDeg",
                d.attitudePriorityExitDeg, 0.0, 89.0, warns);
        s.attitudePriorityScale = num(root, "attitudePriorityScale",
                d.attitudePriorityScale, 0.1, 1.0, warns);

        
        s.collectiveSlewPerSec = num(root, "collectiveSlewPerSec", d.collectiveSlewPerSec,
                0.01, 10.0, warns);
        s.tauCollective = num(root, "tauCollective", d.tauCollective, 0.0, 5.0, warns);
        s.compAccel = num(root, "compAccel", d.compAccel, 0.0, 50.0, warns);
        s.landingRangeM = num(root, "landingRangeM", d.landingRangeM, 0.5, 64.0, warns);
        s.landingNearM = num(root, "landingNearM", d.landingNearM, 0.1, 64.0, warns);
        s.sinkMax = num(root, "sinkMax", d.sinkMax, 0.10, 20.0, warns);
        s.sinkMaxNear = num(root, "sinkMaxNear", d.sinkMaxNear, 0.10, 20.0, warns);
        s.minHeight = num(root, "minHeight", d.minHeight, 0.0, 10.0, warns);
        s.groundEffectRadius = num(root, "groundEffectRadius", d.groundEffectRadius,
                0.10, 16.0, warns);

        
        s.headAimMaxTilt = num(root, "headAimMaxTilt", d.headAimMaxTilt, 0.0, 89.0, warns);
        s.headAimHardLimit = num(root, "headAimHardLimit", d.headAimHardLimit, 0.0, 90.0, warns);
        s.rollTotalMax = num(root, "rollTotalMax", d.rollTotalMax, 0.0, 89.0, warns);
        
        s.allowDeepRoll = bool(root, "allowDeepRoll", d.allowDeepRoll, warns);
        s.wsPitch = num(root, "wsPitch", d.wsPitch, 0.0, 89.0, warns);
        s.manualOverrideThreshold = num(root, "manualOverrideThreshold",
                d.manualOverrideThreshold, 0.01, 1.0, warns);
        s.nearVerticalEnter = num(root, "nearVerticalEnter", d.nearVerticalEnter,
                0.0, 1.0, warns);
        s.nearVerticalExit = num(root, "nearVerticalExit", d.nearVerticalExit,
                0.0, 1.0, warns);

        
        
        s.headAimYawRateMaxDegPerSec = num(root, "headAimYawRateMaxDegPerSec",
                d.headAimYawRateMaxDegPerSec, 1.0, 180.0, warns);
        s.headAimYawDampingGain = num(root, "headAimYawDampingGain",
                d.headAimYawDampingGain, 0.0, 2.0, warns);
        
        
        s.headAimPitchRateMaxDegPerSec = num(root, "headAimPitchRateMaxDegPerSec",
                d.headAimPitchRateMaxDegPerSec, 1.0, 180.0, warns);
        s.headAimBodyYawRateMaxDegPerSec = num(root, "headAimBodyYawRateMaxDegPerSec",
                d.headAimBodyYawRateMaxDegPerSec, 1.0, 180.0, warns);
        
        s.headAimDeadzoneEnterDeg = num(root, "headAimDeadzoneEnterDeg",
                d.headAimDeadzoneEnterDeg, 0.0, 45.0, warns);
        s.headAimDeadzoneExitDeg = num(root, "headAimDeadzoneExitDeg",
                d.headAimDeadzoneExitDeg, 0.0, 45.0, warns);
        
        s.headAimBankLargeErrScale = num(root, "headAimBankLargeErrScale",
                d.headAimBankLargeErrScale, 0.0, 1.0, warns);
        s.headAimBankLargeErrDeg = num(root, "headAimBankLargeErrDeg",
                d.headAimBankLargeErrDeg, 0.0, 89.0, warns);

        
        
        s.enableHeadAimBankFreeze = bool(root, "enableHeadAimBankFreeze",
                d.enableHeadAimBankFreeze, warns);
        s.headAimBankFreezeEnterDeg = num(root, "headAimBankFreezeEnterDeg",
                d.headAimBankFreezeEnterDeg, 0.0, 89.0, warns);
        s.headAimBankFreezeExitDeg = num(root, "headAimBankFreezeExitDeg",
                d.headAimBankFreezeExitDeg, 0.0, 89.0, warns);

        
        s.cameraWorldLock = bool(root, "cameraWorldLock", d.cameraWorldLock, warns);
        s.autoMeasure = bool(root, "autoMeasure", d.autoMeasure, warns);

        
        s.collectiveToYaw = num(root, "collectiveToYaw", d.collectiveToYaw, -10.0, 10.0, warns);
        s.collectiveToLateral = num(root, "collectiveToLateral", d.collectiveToLateral,
                -10.0, 10.0, warns);
        
        s.autoYawHold = bool(root, "autoYawHold", d.autoYawHold, warns);
        s.autoYawHoldKp = num(root, "autoYawHoldKp", d.autoYawHoldKp, -1.0, 1.0, warns);
        s.autoYawHoldKd = num(root, "autoYawHoldKd", d.autoYawHoldKd, -0.1, 0.1, warns);
        s.autoYawHoldMax = num(root, "autoYawHoldMax", d.autoYawHoldMax, 0.0, 1.0, warns);
        s.autoYawHoldPdMax = num(root, "autoYawHoldPdMax", d.autoYawHoldPdMax, 0.0, 1.0, warns);
        s.autoYawHoldSign = num(root, "autoYawHoldSign", d.autoYawHoldSign, -1.0, 1.0, warns);

        
        
        
        s.enableInputShaping = bool(root, "enableInputShaping",
                d.enableInputShaping, warns);
        
        s.enableLateralYawShaping = bool(root, "enableLateralYawShaping",
                d.enableLateralYawShaping, warns);
        
        s.enableCoordinatedTurnAssist = bool(root, "enableCoordinatedTurnAssist",
                d.enableCoordinatedTurnAssist, warns);
        
        s.enableGyroDiscVisualTilt = bool(root, "enableGyroDiscVisualTilt",
                d.enableGyroDiscVisualTilt, warns);
        s.gyroDiscVisualTiltMaxDeg = num(root, "gyroDiscVisualTiltMaxDeg",
                d.gyroDiscVisualTiltMaxDeg, 0.0, 30.0, warns);
        s.lateralInputRiseSec = num(root, "lateralInputRiseSec",
                d.lateralInputRiseSec, 0.0, 5.0, warns);
        s.lateralInputReturnSec = num(root, "lateralInputReturnSec",
                d.lateralInputReturnSec, 0.0, 5.0, warns);
        s.yawInputRiseSec = num(root, "yawInputRiseSec",
                d.yawInputRiseSec, 0.0, 5.0, warns);
        s.yawInputReturnSec = num(root, "yawInputReturnSec",
                d.yawInputReturnSec, 0.0, 5.0, warns);
        
        s.inputRiseSec = num(root, "inputRiseSec", d.inputRiseSec, 0.0, 5.0, warns);
        s.inputReturnSec = num(root, "inputReturnSec", d.inputReturnSec, 0.0, 5.0, warns);
        s.inputDeadzone = num(root, "inputDeadzone", d.inputDeadzone, 0.0, 0.50, warns);
        s.throttleSlewPerSec = num(root, "throttleSlewPerSec", d.throttleSlewPerSec,
                0.01, 10.0, warns);

        
        
        s.enablePseudoSwashplate = bool(root, "enablePseudoSwashplate",
                d.enablePseudoSwashplate, warns);
        s.pseudoSwashplateKp = num(root, "pseudoSwashplateKp",
                d.pseudoSwashplateKp, 0.0, 20000.0, warns);
        s.pseudoSwashplateKd = num(root, "pseudoSwashplateKd",
                d.pseudoSwashplateKd, 0.0, 2000.0, warns);
        s.pseudoSwashplateTauMax = num(root, "pseudoSwashplateTauMax",
                d.pseudoSwashplateTauMax, 0.0, 1.0e6, warns);
        s.pseudoSwashplateBodyLevelTiltDeg = num(root, "pseudoSwashplateBodyLevelTiltDeg",
                d.pseudoSwashplateBodyLevelTiltDeg, 0.0, 45.0, warns);
        s.pseudoSwashplateMassScaling = bool(root, "pseudoSwashplateMassScaling",
                d.pseudoSwashplateMassScaling, warns);
        s.pseudoSwashplateGainPerKg = num(root, "pseudoSwashplateGainPerKg",
                d.pseudoSwashplateGainPerKg, 0.0, 100.0, warns);

        
        
        
        s.enableSwashplateV2 = bool(root, "enableSwashplateV2",
                d.enableSwashplateV2, warns);
        s.swashplateMaxDiscTiltDeg = num(root, "swashplateMaxDiscTiltDeg",
                d.swashplateMaxDiscTiltDeg, 0.0, 45.0, warns);
        s.swashplateMaxHorizontalForceRatio = num(root, "swashplateMaxHorizontalForceRatio",
                d.swashplateMaxHorizontalForceRatio, 0.0, 2.0, warns);
        s.swashplateGain = num(root, "swashplateGain",
                d.swashplateGain, 0.0, 10.0, warns);

        
        s.lockBlockInteractionWhilePiloting = bool(root, "lockBlockInteractionWhilePiloting",
                d.lockBlockInteractionWhilePiloting, warns);

        
        
        s.enableTaovWeaponLink = bool(root, "enableTaovWeaponLink",
                d.enableTaovWeaponLink, warns);
        s.weaponAimDistance = num(root, "weaponAimDistance",
                d.weaponAimDistance, 8.0, 4096.0, warns);
        s.weaponFireCooldownMs = (int) Math.round(num(root, "weaponFireCooldownMs",
                d.weaponFireCooldownMs, 0.0, 5000.0, warns));

        
        
        s.showLockConeFrame = bool(root, "showLockConeFrame",
                d.showLockConeFrame, warns);
        s.lockConeFallbackDeg = num(root, "lockConeFallbackDeg",
                d.lockConeFallbackDeg, 0.5, 60.0, warns);
        s.lockConeFallbackRangeM = num(root, "lockConeFallbackRangeM",
                d.lockConeFallbackRangeM, 1.0, 10000.0, warns);
        s.requireLockForMissiles = bool(root, "requireLockForMissiles",
                d.requireLockForMissiles, warns);
        s.allowTaovInteractionWhilePiloting = bool(root, "allowTaovInteractionWhilePiloting",
                d.allowTaovInteractionWhilePiloting, warns);

        
        
        s.noseMarkerRadiusPx = num(root, "noseMarkerRadiusPx",
                d.noseMarkerRadiusPx, 40.0, 600.0, warns);
        s.noseMarkerEdgeDeg = num(root, "noseMarkerEdgeDeg",
                d.noseMarkerEdgeDeg, 5.0, 89.9, warns);
        s.noseMarkerDebugBoth = bool(root, "noseMarkerDebugBoth",
                d.noseMarkerDebugBoth, warns);
        s.noseMarkerLog = bool(root, "noseMarkerLog",
                d.noseMarkerLog, warns);

        
        
        
        s.tailRotorAutoSign = bool(root, "tailRotorAutoSign",
                d.tailRotorAutoSign, warns);

        
        
        
        
        
        
        
        if (!hasPresetKey) {
            boolean hadLegacyKeys = root.has("enableVerticalGovernor")
                    || root.has("enableLandingAssist")
                    || root.has("collectiveSlewPerSec")
                    || root.has("tauCollective")
                    || root.has("compAccel")
                    || root.has("rollTotalMax")
                    || root.has("enableInputShaping");
            s.enableVerticalGovernor = d.enableVerticalGovernor;
            s.enableLandingAssist = d.enableLandingAssist;
            s.collectiveSlewPerSec = d.collectiveSlewPerSec;
            s.tauCollective = d.tauCollective;
            s.compAccel = d.compAccel;
            s.rollTotalMax = d.rollTotalMax;
            s.enableInputShaping = d.enableInputShaping;
            if (hadLegacyKeys) {
                warns.add("旧版配置（无 preset 键）：" + String.join("/", HandlingTuning.PRESET_OVERRIDDEN_KEYS)
                        + " 已由档位接管，按 " + preset + " 基线生效；要自定义请同时写 \"preset\" 键");
            }
        }

        
        if (!(s.landingNearM < s.landingRangeM)) {
            warns.add("landingNearM=" + s.landingNearM + " 必须 < landingRangeM=" + s.landingRangeM
                    + "（否则两层下沉率钳制会静默失效）");
            s.landingNearM = d.landingNearM;
            s.landingRangeM = d.landingRangeM;
        }
        if (s.sinkMaxNear > s.sinkMax) {
            warns.add("sinkMaxNear=" + s.sinkMaxNear + " 不能 > sinkMax=" + s.sinkMax);
            s.sinkMaxNear = d.sinkMaxNear;
            s.sinkMax = d.sinkMax;
        }
        if (!(s.minHeight < s.landingRangeM)) {
            warns.add("minHeight=" + s.minHeight + " 必须 < landingRangeM=" + s.landingRangeM);
            s.minHeight = d.minHeight;
            s.landingRangeM = d.landingRangeM;
        }
        if (!(s.nearVerticalExit < s.nearVerticalEnter)) {
            warns.add("nearVerticalExit=" + s.nearVerticalExit
                    + " 必须 < nearVerticalEnter=" + s.nearVerticalEnter + "（滞回方向反了）");
            s.nearVerticalExit = d.nearVerticalExit;
            s.nearVerticalEnter = d.nearVerticalEnter;
        }
        
        if (!(s.headAimDeadzoneExitDeg < s.headAimDeadzoneEnterDeg)) {
            warns.add("headAimDeadzoneExitDeg=" + s.headAimDeadzoneExitDeg
                    + " 必须 < headAimDeadzoneEnterDeg=" + s.headAimDeadzoneEnterDeg
                    + "（滞回方向反了）");
            s.headAimDeadzoneExitDeg = d.headAimDeadzoneExitDeg;
            s.headAimDeadzoneEnterDeg = d.headAimDeadzoneEnterDeg;
        }
        if (s.headAimHardLimit < s.headAimMaxTilt) {
            warns.add("headAimHardLimit=" + s.headAimHardLimit
                    + " 不能 < headAimMaxTilt=" + s.headAimMaxTilt);
            s.headAimHardLimit = d.headAimHardLimit;
        }
        
        if (!(s.headAimBankFreezeExitDeg < s.headAimBankFreezeEnterDeg)) {
            warns.add("headAimBankFreezeExitDeg=" + s.headAimBankFreezeExitDeg
                    + " 必须 < headAimBankFreezeEnterDeg=" + s.headAimBankFreezeEnterDeg
                    + "（滞回方向反了）");
            s.headAimBankFreezeExitDeg = d.headAimBankFreezeExitDeg;
            s.headAimBankFreezeEnterDeg = d.headAimBankFreezeEnterDeg;
        }
        
        if (!(s.attitudePriorityExitDeg < s.attitudePriorityEnterDeg)) {
            warns.add("attitudePriorityExitDeg=" + s.attitudePriorityExitDeg
                    + " 必须 < attitudePriorityEnterDeg=" + s.attitudePriorityEnterDeg
                    + "（滞回方向反了）");
            s.attitudePriorityExitDeg = d.attitudePriorityExitDeg;
            s.attitudePriorityEnterDeg = d.attitudePriorityEnterDeg;
        }
        
        
        
        s.rollTotalMax = HandlingTuning.effectiveRollTotalMax(s.rollTotalMax, s.allowDeepRoll);
        return s;
    }

    






    private static double num(JsonObject root, String key, double def,
                              double min, double max, List<String> warns) {
        JsonElement e = root.get(key);
        if (e == null || e.isJsonNull()) {
            return def;   
        }
        if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) {
            warns.add(key + "=" + e + "（不是数字）");
            return def;
        }
        double v;
        try {
            v = e.getAsDouble();
        } catch (RuntimeException ex) {
            warns.add(key + "=" + e + "（类型转换失败）");
            return def;
        }
        if (!Double.isFinite(v)) {
            warns.add(key + "=" + v + "（NaN/无穷）");
            return def;
        }
        if (v < min || v > max) {
            warns.add(key + "=" + v + "（超出 " + min + "~" + max + "）");
            return def;
        }
        return v;
    }

    
    private static boolean bool(JsonObject root, String key, boolean def, List<String> warns) {
        JsonElement e = root.get(key);
        if (e == null || e.isJsonNull()) {
            return def;
        }
        if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isBoolean()) {
            warns.add(key + "=" + e + "（不是 true/false）");
            return def;
        }
        return e.getAsBoolean();
    }

    





    private static void applyToHeadAimDirector(HandlingTuning.Snapshot s) {
        HeadAimDirector.ROLL_TOTAL_MAX_DEG = s.rollTotalMax;
        HeadAimDirector.MANUAL_OVERRIDE_THRESHOLD = s.manualOverrideThreshold;
        HeadAimDirector.VERTICAL_ENTER_ABS_Y = s.nearVerticalEnter;
        HeadAimDirector.VERTICAL_EXIT_ABS_Y = s.nearVerticalExit;
        
        HeadAimDirector.YAW_RATE_MAX_DEG_PER_SEC = s.headAimYawRateMaxDegPerSec;
        HeadAimDirector.YAW_DAMPING_GAIN = s.headAimYawDampingGain;
        
        HeadAimDirector.PITCH_RATE_MAX_DEG_PER_SEC = s.headAimPitchRateMaxDegPerSec;
        HeadAimDirector.BODY_YAW_RATE_MAX_DEG_PER_SEC = s.headAimBodyYawRateMaxDegPerSec;
        HeadAimDirector.DEADZONE_ENTER_DEG = s.headAimDeadzoneEnterDeg;
        HeadAimDirector.DEADZONE_EXIT_DEG = s.headAimDeadzoneExitDeg;
        HeadAimDirector.BANK_LARGE_ERR_SCALE = s.headAimBankLargeErrScale;
        HeadAimDirector.BANK_LARGE_ERR_DEG = s.headAimBankLargeErrDeg;
        
        HeadAimDirector.ENABLE_BANK_FREEZE = s.enableHeadAimBankFreeze;
        HeadAimDirector.BANK_FREEZE_ENTER_DEG = s.headAimBankFreezeEnterDeg;
        HeadAimDirector.BANK_FREEZE_EXIT_DEG = s.headAimBankFreezeExitDeg;
    }

    
    
    

    
    private static void ensureDefaultFile(Path file) throws IOException {
        if (Files.exists(file)) {
            return;
        }
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, defaultJsonText(), StandardCharsets.UTF_8);
        LOG.info("[手感配置] 未找到配置文件，已生成默认值：{}", file);
    }

    





    public static String defaultJsonText() {
        HandlingTuning.Snapshot d = new HandlingTuning.Snapshot();
        JsonObject root = new JsonObject();
        root.addProperty("_readme",
                "直升机火控 · 手感调参。改完保存：游戏内 /hfc reload，或等最多 5 秒自动热重载。"
                        + "以 _ 开头的键是说明，不参与解析；删掉某项 = 用默认值。");
        root.addProperty("_warning",
                "非法值（非数字 / NaN / 超范围 / 跨字段矛盾）会被回退成默认值并在服务端日志 WARN。");

        root.addProperty("_group_0", "===== 0. 手感档位（★ 2026-12-09：一次换一整套竖直/姿态参数）=====");
        root.addProperty("preset", d.preset);
        root.addProperty("_comment_preset",
                "手感档位，可选 classic / balanced / aggressive，默认 classic（最接近原味：垂直整形层整体关）。"
                        + "改 preset = 整组换档，下次 /hfc reload 或 5 秒内自动生效。"
                        + "命令：/hfc preset classic|balanced|aggressive（只写这一个键）。");
        root.addProperty("_preset_overrides",
                "改 preset 会覆盖下列 " + HandlingTuning.PRESET_OVERRIDDEN_KEYS.size() + " 个键："
                        + String.join(", ", HandlingTuning.PRESET_OVERRIDDEN_KEYS)
                        + "。它们不写死在文件里（否则显式旧值会顶掉档位）；"
                        + "想让其中某一项不随档位走 —— 在文件里显式写出该键（显式值优先于档位基线）。");
        root.addProperty("_preset_table",
                "classic: 垂直整形=关 近地缓冲=关 slew=5.0/s tau=0.00 compAccel=0.0 roll=80° 输入整形=关 | "
                        + "balanced: 垂直整形=开 近地缓冲=开 slew=0.70/s tau=0.15 compAccel=2.0 roll=80° 输入整形=开 | "
                        + "aggressive: 垂直整形=开 近地缓冲=开 slew=0.35/s tau=0.30 compAccel=4.0 roll=80° 输入整形=开");

        
        root.addProperty("_comment_enableVerticalGovernor",
                "档位控制键（不在此写死）：是否启用整层垂直整形。classic=false / balanced=true / aggressive=true。"
                        + "显式写 true 可强制开启。");
        root.addProperty("_comment_enableLandingAssist",
                "档位控制键（不在此写死）：是否启用近地缓冲。classic=false / balanced=true / aggressive=true。");
        root.addProperty("_comment_collectiveSlewPerSec",
                "档位控制键（不在此写死）：下发总距斜率上限 总距/秒。classic=5.0(≈不限) / balanced=0.70 / aggressive=0.35。");
        root.addProperty("_comment_tauCollective",
                "档位控制键（不在此写死）：总距一阶滤波 τ 秒。classic=0.0(关) / balanced=0.15 / aggressive=0.30。");
        root.addProperty("_comment_compAccel",
                "档位控制键（不在此写死）：近地补总距的额外向上加速度上限 m/s²。classic=0.0 / balanced=2.0 / aggressive=4.0。");
        root.addProperty("_comment_rollTotalMax",
                "档位控制键（不在此写死）：头瞄下手动 A/D 满杆总滚转上限 度。三档统一 80"
                        + "（★ 2026-12-12 用户「无法翻滚」）；allowDeepRoll=true 时实际生效值至少 89°。");
        root.addProperty("_comment_enableInputShaping",
                "档位控制键（不在此写死）：输入整形总开关（W/S、A/D、Q/E 上升/回中曲线 + 总距杆位斜率限制）。"
                        + "classic=false（逐值等于改造前）/ balanced=true / aggressive=true。"
                        + "显式写 true/false 可强制覆盖档位。");

        root.addProperty("version", HandlingTuning.VERSION);
        root.addProperty("_comment_version", "配置版本号；程序按字段名解析，版本只用来提示迁移。");

        root.addProperty("_group_1", "===== 1. 垂直速度环（上升下降的手感主通道）=====");
        numEntry(root, "vzMaxUp", d.vzMaxUp, 0.10, 20.0,
                "满上杆目标爬升率 m/s（旧 VERTICAL_SPEED_UP_MAX）。调大=爬升更猛。");
        numEntry(root, "vzMaxDown", d.vzMaxDown, 0.10, 20.0,
                "满下杆目标下降率 m/s（旧 VERTICAL_SPEED_DOWN_MAX）。");
        numEntry(root, "accUp", d.accUp, 0.10, 50.0,
                "垂速指令向上加速度上限 m/s²（旧 VERTICAL_SPEED_ACCEL_UP）。调小=起步更软。");
        numEntry(root, "accDown", d.accDown, 0.10, 50.0,
                "垂速指令向下加速度上限 m/s²（旧 VERTICAL_SPEED_ACCEL_DOWN）。");
        numEntry(root, "deadband", d.deadband, 0.0, 0.50,
                "杆量与维持总距的死区（归一化总距）；死区内松手定高。");
        numEntry(root, "kp", d.kp, 0.0, 5.0,
                "速度环比例增益：1 m/s 垂速误差对应多少总距（旧 VERTICAL_SPEED_LOOP_KP）。");
        numEntry(root, "ki", d.ki, 0.0, 5.0,
                "速度环积分增益 1/s；0=关（旧 VERTICAL_SPEED_LOOP_KI）。");
        numEntry(root, "vyWindowSec", d.vyWindowSec, 0.05, 5.0,
                "HUD 升降速度窗口斜率窗口 秒（旧 WtHudOverlay.VY_WINDOW_SEC）。");
        numEntry(root, "tauVy", d.tauVy, 0.01, 5.0,
                "HUD 升降速度一阶低通 τ 秒（旧 WtHudOverlay.TAU_VY）。调大=更稳更滞后。");

        root.addProperty("_group_1_5",
                "===== 1.5 垂直速度软限制（★ 2026-12-12：升降「削劲」，全局生效、不随档位）=====");
        boolEntry(root, "enableVerticalCap", d.enableVerticalCap,
                "垂直速度软限制总开关，默认 true。"
                        + "打开后：实测垂速超过下面的上限时，按超速比例回压【本帧下发的总距】——"
                        + "上升超限则压低总距、下降超限则抬高总距，最多 40%。"
                        + "只作用于本帧下发值，不改玩家杆位/状态；|vy| 未超限（悬停、低速微调）"
                        + "逐值不变；紧急收油门不经过这一层。关掉 = 回到改造前。");
        numEntry(root, "verticalCapUpMps", d.verticalCapUpMps, 0.10, 20.0,
                "上升速度上限 m/s，默认 1.5（★ 任务 D 由 3.0 砍一半）。超过它开始回压；"
                        + "实际比较对象是『加速度限幅后的包络』，不是直接比这个数。");
        numEntry(root, "verticalCapDownMps", d.verticalCapDownMps, 0.10, 20.0,
                "下降速度上限 m/s，默认 1.75（★ 任务 D 由 3.5 砍一半）。"
                        + "超过它开始抬高总距抑制下坠；比上升上限大一点，因为下降是主动要的。");
        numEntry(root, "verticalCapSoftness", d.verticalCapSoftness,
                HandlingTuning.VERTICAL_CAP_MIN_SOFTNESS, 2.0,
                "软限幅带宽（超速比例），默认 0.5（★ 任务 D 由 0.35 调大 ⇒ 更早回压）："
                        + "回压 = 0.40 × (|vy|−包络)/包络 ÷ 本值，钳在 0~0.40。");
        numEntry(root, "verticalAccelLimitMps2", d.verticalAccelLimitMps2, 0.01, 50.0,
                "★ 任务 D：垂直加速度上限 m/s²，默认 1.25。给『允许垂速包络』加斜坡："
                        + "包络每 tick 只朝 ±上限移动 本值×dt ⇒ 满杆从 0 到 1.5 m/s 约 1.2 s，"
                        + "不再『瞬间上下』。任务 E 会按实测 T/W 覆盖它（上限 1.875 = 1.25×1.5）。");

        root.addProperty("_group_1_6",
                "===== 1.6 重量自适应总推力上限（★ 2026-12-12：直升机要「有重量感」，"
                        + "像小鸟直升机就说明太轻飘）=====");
        boolEntry(root, "enableWeightThrustCap", d.enableWeightThrustCap,
                "重量自适应推力上限总开关，默认 true。"
                        + "打开后：按【实测质量 × 维度重力】算重量，把本帧下发的总距乘一个比例，"
                        + "使满杆推力不超过 thrustToWeightMax × 重量（默认 1.6 ⇒ 满杆净加速度约 0.6g，"
                        + "原来 T/W 2.6~3.1 ⇒ 1.6~2.1g，这就是「轻飘」的主因）。"
                        + "质量/满推力读不到时回退为不压推力（只受原满推力限制）并 WARN；"
                        + "每 10 tick 重新测量一次，玩家改装机体后自动跟随。"
                        + "只改本帧下发值，不改杆位/状态。关掉 = 回到改造前。");
        numEntry(root, "thrustToWeightMax", d.thrustToWeightMax,
                HandlingTuning.THRUST_TO_WEIGHT_MIN, HandlingTuning.THRUST_TO_WEIGHT_MAX,
                "允许的推力/重量比上限，默认 2.0（★ 任务 E：1.6 → 2.0）。"
                        + "满杆实际推力 ≤ 本值 × (质量×g)。任务 E 的 tw_eff = clamp(实测T/W, 1.0, 本值)，"
                        + "用于推导垂直加速度/速度上限与敏捷度（轻机更灵活）。"
                        + "低于 1.0 永远拉不起来；也支持按每架飞机单独设。");
        numEntry(root, "twAccelScale", d.twAccelScale, 0.01, 5.0,
                "★ 任务 E：T/W → 垂直加速度的手感缩放，默认 0.5。"
                        + "a = g × (tw_eff − 1) × 本值，钳 0.6~4.0（且 ≤ 1.25×1.5 = 1.875）。");
        numEntry(root, "twClimbRefHeightM", d.twClimbRefHeightM, 0.5, 100.0,
                "★ 任务 E：推导上升速度上限的参考爬升高度 格，默认 6.0。"
                        + "capUp = sqrt(2 × a × 本值)，钳 0.8~4.0（且 ≤ 1.5×1.5 = 2.25）。");
        numEntry(root, "twAgilityExponent", d.twAgilityExponent, 0.0, 3.0,
                "★ 任务 E：T/W → 敏捷（姿态角速度上限）缩放指数，默认 0.5。"
                        + "敏捷系数 = (tw_eff/2)^本值，作用在头瞄偏航/俯仰/机体偏航角速度上限上。");
        boolEntry(root, "enableTwDerivedVertical", d.enableTwDerivedVertical,
                "★ v0.2.0（2026-12-15）：垂直速度包络是否用 T/W 派生值，默认 false。"
                        + "false ⇒ 恒用 verticalAccelLimitMps2 / verticalCapUpMps / "
                        + "verticalCapDownMps（砍半基线 1.25/1.5/1.75），升降不再瞬间暴力；"
                        + "true ⇒ 恢复任务 E 派生（强机被放大到 1.5×）。");
        boolEntry(root, "enableHorizontalCap", d.enableHorizontalCap,
                "水平速度软上限总开关，默认 true。"
                        + "打开后：实测水平速度超过 horizontalCapMps 时，按超速比例回压"
                        + "【倾斜盘 v2 的水平推力】（只压这一份，不动原有桨推力/竖向推力），"
                        + "最多压掉 40%。水平力 = 推力 × tan(桨盘倾角) × 增益，"
                        + "所以它决定「多久能加速到多快」，不影响悬停与垂直通道。关掉 = 改造前。");
        numEntry(root, "horizontalCapMps", d.horizontalCapMps, 1.0, 100.0,
                "水平速度上限 m/s，默认 28（≈100.8 km/h）。超过它开始回压 v2 水平推力；"
                        + "未超限（悬停/低速）完全不介入。调大=能飞更快（但更「战斗机」）。");
        numEntry(root, "horizontalCapSoftness", d.horizontalCapSoftness,
                com.helicopter.firecontrol.control.SwashplateV2.HORIZONTAL_CAP_MIN_SOFTNESS, 2.0,
                "水平软限幅带宽（超速比例），默认 0.35（与垂直层同口径）："
                        + "剩余力 = 1 − clamp(0.40 × (v_h−上限)/上限 ÷ 本值, 0, 0.40)。"
                        + "0.35 ⇒ 超过上限 35%（28→37.8 m/s）时压掉 40% 到位，中间线性过渡。");

        root.addProperty("_group_1_8",
                "===== 1.8 推力预算（★ 2026-12-12 任务 F：总距天花板 + 姿态优先，"
                        + "ArduPilot/PX4 的 thrust budget 思路）=====");
        boolEntry(root, "enableCollectiveCeiling", d.enableCollectiveCeiling,
                "总距天花板总开关，默认 true。打开后：a_max = g × (max(tw_eff,1) − 1)，"
                        + "天花板 = 悬停总距 × (1 + a_max/g)，再钳 0~1；"
                        + "下发总距 = min(整形后总距, 天花板 × collectiveCeilingScale)。"
                        + "弱桨/重机（tw_eff≈1.1）按到底也只有约 72% 总距 ⇒ 物理上「追不上就算了」，"
                        + "不会再出现「总距打满、垂直环还在积分」的假饱和。"
                        + "T/W 或维持总距读不到时分别按「不介入」/0.75 回退。关掉 = 回到改造前。");
        numEntry(root, "collectiveCeilingScale", d.collectiveCeilingScale, 0.05, 2.0,
                "天花板缩放，默认 1.0（1.0 = 完全按物理天花板）。"
                        + "调小 = 更早压总距（更「肉」、更没劲）；调大 = 允许更接近物理上限。");
        boolEntry(root, "enableAttitudePriority", d.enableAttitudePriority,
                "姿态优先总开关，默认 true。姿态误差（机身 up 与目标 up 的夹角）"
                        + "≥ attitudePriorityEnterDeg 时，垂直速度上限与总距天花板 × attitudePriorityScale；"
                        + "≤ attitudePriorityExitDeg 恢复 1.0（滞回，防阈值抖动）。"
                        + "目的：正在压坡/翻滚时把推力预算让给姿态，稳了再还给高度。关掉 = 不让步。");
        numEntry(root, "attitudePriorityEnterDeg", d.attitudePriorityEnterDeg, 0.0, 89.0,
                "姿态优先进入阈值 度，默认 20：姿态误差 ≥ 本值开始让步。");
        numEntry(root, "attitudePriorityExitDeg", d.attitudePriorityExitDeg, 0.0, 89.0,
                "姿态优先退出阈值 度，默认 10，必须 < 进入阈值：误差 ≤ 本值恢复满推力预算。");
        numEntry(root, "attitudePriorityScale", d.attitudePriorityScale, 0.1, 1.0,
                "姿态优先让步系数，默认 0.7（让掉 30% 推力预算给姿态）。"
                        + "1.0 = 不让步（等价关掉本层）；越小 = 越优先姿态、越容易掉高度。");

        root.addProperty("_group_2", "===== 2. 垂直整形 + 降落缓冲（防瞬间掉高度）=====");
        
        numEntry(root, "landingRangeM", d.landingRangeM, 0.5, 64.0,
                "降落缓冲介入半径 格；离地高于它完全不介入（旧 LANDING_ASSIST_RANGE）。");
        numEntry(root, "landingNearM", d.landingNearM, 0.1, 64.0,
                "近档分界高度 格，必须小于 landingRangeM（旧 LANDING_NEAR_HEIGHT）。");
        numEntry(root, "sinkMax", d.sinkMax, 0.10, 20.0,
                "远档下沉率上限 m/s（旧 LANDING_MAX_SINK）。");
        numEntry(root, "sinkMaxNear", d.sinkMaxNear, 0.10, 20.0,
                "近档下沉率上限 m/s，必须 ≤ sinkMax（旧 LANDING_MAX_SINK_NEAR）。");
        numEntry(root, "minHeight", d.minHeight, 0.0, 10.0,
                "最小介入高度 格，低于它不再补总距防弹跳（旧 LANDING_ASSIST_MIN_H）。");
        numEntry(root, "groundEffectRadius", d.groundEffectRadius, 0.10, 16.0,
                "地效模型旋翼半径 R 格（旧 LANDING_ROTOR_RADIUS）。");

        root.addProperty("_group_3", "===== 3. 姿态 / 控权（头瞄倾角、手动优先、近竖直冻结）=====");
        
        numEntry(root, "headAimMaxTilt", d.headAimMaxTilt, 0.0, 89.0,
                "头瞄俯仰倾角上限 度（旧 HEAD_AIM_MAX_TILT_DEG）。");
        numEntry(root, "headAimHardLimit", d.headAimHardLimit, 0.0, 90.0,
                "俯仰硬保护上限 度，必须 ≥ headAimMaxTilt（旧 HEAD_AIM_HARD_LIMIT_DEG）。");
        
        boolEntry(root, "allowDeepRoll", d.allowDeepRoll,
                "★ 任务 C：是否允许深度滚转，默认 true。"
                        + "true ⇒ 实际总滚转上限至少 89°（覆盖配置的 80°），配合 TiltFrame 硬钳 89°"
                        + " ⇒ 玩家能一路滚过 90° 附近的旧限制；false ⇒ 只到 rollTotalMax(80°)。"
                        + "注意：本版只放宽坡度上限，不提供 360° 连续桶滚（另立任务）。");
        numEntry(root, "wsPitch", d.wsPitch, 0.0, 89.0,
                "头瞄下 W/S 俯仰杆量最大角 度（旧 HEAD_AIM_WS_PITCH_DEG）。");
        numEntry(root, "manualOverrideThreshold", d.manualOverrideThreshold, 0.01, 1.0,
                "手动输入覆盖头瞄的硬门槛（归一化杆量，旧 HeadAimDirector.MANUAL_OVERRIDE_THRESHOLD）。");
        numEntry(root, "nearVerticalEnter", d.nearVerticalEnter, 0.0, 1.0,
                "近竖直冻结进入阈值 |look.y|（旧 HeadAimDirector.VERTICAL_ENTER_ABS_Y）。");
        numEntry(root, "nearVerticalExit", d.nearVerticalExit, 0.0, 1.0,
                "近竖直冻结退出阈值 |look.y|，必须 < nearVerticalEnter（旧 VERTICAL_EXIT_ABS_Y）。");

        root.addProperty("_group_3_5",
                "===== 3.5 头瞄追击可跟踪（★ 2026-12-11：角速度上限 / 死区滞回 / 大误差降坡；"
                        + "★ 2026-12-12：俯仰限速 + 机体偏航角速度上限）=====");
        numEntry(root, "headAimYawRateMaxDegPerSec", d.headAimYawRateMaxDegPerSec, 1.0, 180.0,
                "偏航追击角速度上限 度/秒（★ 默认 15，原 25）。误差大时指令以这个恒定速度变化"
                        + "（每 tick 步长 = 本值/20/20，15 ⇒ 0.0375/tick）。调大=更跟手但更急。"
                        + "替换旧的写死限速 CMD_RATE_PER_TICK=0.15/tick(≈60°/s)。");
        numEntry(root, "headAimYawDampingGain", d.headAimYawDampingGain, 0.0, 2.0,
                "头瞄偏航角速度阻尼增益（0=关，1=满）。仿真实测 0.5 残余振荡 → 默认 1.0。");
        numEntry(root, "headAimPitchRateMaxDegPerSec", d.headAimPitchRateMaxDegPerSec, 1.0, 180.0,
                "★ 2026-12-12：俯仰追击角速度上限 度/秒（默认 20）。对俯仰倾角目标做"
                        + "低通 + 每 tick 限速（20 ⇒ 1.0°/tick），修「俯仰一次跳 43.6°」。");
        numEntry(root, "headAimBodyYawRateMaxDegPerSec", d.headAimBodyYawRateMaxDegPerSec, 1.0, 180.0,
                "★ 2026-12-12：头瞄下机体偏航角速度上限 度/秒（默认 20）。折算成偏航指令的"
                        + "加速度包络（20 ⇒ 0.05 指令/tick，约 1 秒从 0 到满位），修「机身瞬间甩」。");
        numEntry(root, "headAimDeadzoneEnterDeg", d.headAimDeadzoneEnterDeg, 0.0, 45.0,
                "死区滞回：开始动作阈值 度（默认 3.0）。|Δψ| ≥ 本值才输出指令。"
                        + "替换旧的写死单阈值 DEADZONE_DEG=2.0。");
        numEntry(root, "headAimDeadzoneExitDeg", d.headAimDeadzoneExitDeg, 0.0, 45.0,
                "死区滞回：回零阈值 度（默认 1.5），必须 < enter。"
                        + "动作后要等 |Δψ| < 本值才回零，避免边界抖动。");
        numEntry(root, "headAimBankLargeErrScale", d.headAimBankLargeErrScale, 0.0, 1.0,
                "大误差时协调坡度系数下限（默认 0.5；小误差仍用 K_BANK=0.8）。"
                        + "调大=大误差也压满坡（易甩尾），调小=更平缓。");
        numEntry(root, "headAimBankLargeErrDeg", d.headAimBankLargeErrDeg, 0.0, 89.0,
                "大误差降坡起点 度（默认 20.0）：|Δψ| 超过它后系数从 0.8 线性降到下限，"
                        + "到 起点+10° 完成过渡（20°→30°）。");

        root.addProperty("_group_3_6",
                "===== 3.6 大坡度冻结（★ 2026-12-12：翻滚时头瞄突然大旋转）=====");
        boolEntry(root, "enableHeadAimBankFreeze", d.enableHeadAimBankFreeze,
                "大坡度冻结总开关，默认 true。|roll| ≥ 进入阈值后冻结头瞄的**偏航指令**与"
                        + "**协调坡度**（保持上一帧），< 退出阈值才恢复；手动 A/D 不受影响。"
                        + "关掉 ⇒ 回到只有「视线近竖直冻结」的旧行为。");
        numEntry(root, "headAimBankFreezeEnterDeg", d.headAimBankFreezeEnterDeg, 0.0, 89.0,
                "大坡度冻结进入阈值 度（默认 60）：|roll| ≥ 本值开始冻结。"
                        + "大坡度时偏航轴接近水平，机头水平投影 |f_h|=cos(仰角) 会被拧到 <0.2，"
                        + "yawErr 会翻号 ⇒ 尾桨满量程甩机身；60° 留了 20° 余量。");
        numEntry(root, "headAimBankFreezeExitDeg", d.headAimBankFreezeExitDeg, 0.0, 89.0,
                "大坡度冻结退出阈值 度（默认 50），必须 < 进入阈值。"
                        + "与进入阈值留 10° 滞回带，防在阈值上每 tick 冻结/解冻。");

        root.addProperty("_group_4", "===== 4. 相机 =====");
        boolEntry(root, "cameraWorldLock", d.cameraWorldLock,
                "头瞄相机世界锁（旧 CameraLevelHandler.HEAD_AIM_CAMERA_WORLD_LOCK）。"
                        + "★ 本轮仅占位：接线由后续任务做，当前改了不生效。");
        boolEntry(root, "autoMeasure", d.autoMeasure,
                "自动手感测量：上机自动开始录 CSV（logs/hfc-handling-*.csv），离机自动停，单次最长 300 秒。"
                        + "不需要自己打 /hfc measure 命令；关掉后手动测量仍可用。");

        root.addProperty("_group_5", "===== 5. 总距前馈（学 JSBSim AH-1S）=====");
        numEntry(root, "collectiveToYaw", d.collectiveToYaw, -10.0, 10.0,
                "总距→偏航前馈系数。★ 本轮仅占位（接线由后续任务做）。");
        numEntry(root, "collectiveToLateral", d.collectiveToLateral, -10.0, 10.0,
                "总距→侧推前馈系数（负=加总距时向右推）。★ 本轮仅占位。");
        root.addProperty("_group_5b", "===== 5b. 自动偏航保持（R16-A-3；默认关；保留6%怠速/不停桨/不翻源）=====");
        boolEntry(root, "autoYawHold", d.autoYawHold,
                "自动反扭矩+偏航保持开关（默认 false；启用后无 Q/E、无头瞄偏航时用 总距前馈+偏航角速度PD 抵消地面/悬停 yaw 自转；保留怠速，不是停桨）。");
        numEntry(root, "autoYawHoldKp", d.autoYawHoldKp, -1.0, 1.0,
                "偏航角速度误差比例（eω=0−rate；输出/度每秒）。L3 标定；默认 0.02。");
        numEntry(root, "autoYawHoldKd", d.autoYawHoldKd, -0.1, 0.1,
                "偏航角速度误差微分（ėω；限幅±720°/s²）。默认 0.002。");
        numEntry(root, "autoYawHoldMax", d.autoYawHoldMax, 0.0, 1.0,
                "自动保持总输出限幅（0..1；默认 1.00；与 PD 单独限幅分开）。");
        numEntry(root, "autoYawHoldPdMax", d.autoYawHoldPdMax, 0.0, 1.0,
                "PD 修正量单独限幅（0..1；默认 0.50）；高总距时前馈不挤占 PD 修正空间。");
        numEntry(root, "autoYawHoldSign", d.autoYawHoldSign, -1.0, 1.0,
                "方向标定 ±1（默认 +1；若地面自转更大/反向，改 -1 再测）。");

        root.addProperty("_group_6",
                "===== 6. 输入整形（★ 2026-12-09 P1：上升/回中两条曲线 + 总距杆位斜率）=====");
        
        numEntry(root, "inputRiseSec", d.inputRiseSec, 0.0, 5.0,
                "W/S、A/D、Q/E 上升曲线时间 秒（0→满量程，三次贝塞尔 ease-in-out）。"
                        + "默认 1.0（参考 RWA）；0 = 关整形，逐值不变。"
                        + "注意：到 90% 约 0.805×该值（1.0 s ⇒ 约 0.81 s）。");
        numEntry(root, "inputReturnSec", d.inputReturnSec, 0.0, 5.0,
                "回中曲线时间 秒（满量程→0）。默认 0.5（参考 RWA，松杆更跟手）；0 = 关整形，逐值不变。");
        
        boolEntry(root, "enableLateralYawShaping", d.enableLateralYawShaping,
                "A/D、Q/E 独立输入整形（仅手动输入，在 manualPriorityMix 之前；"
                        + "不改 W/S 的 enableInputShaping、垂直整形、autoBank、尾桨 hold/自动定向/PID/力系数）。"
                        + "默认 false；建议首轮隔离测试显式写 true。");
        boolEntry(root, "enableCoordinatedTurnAssist", d.enableCoordinatedTurnAssist,
                "R19-A：键盘模式同向 A/D 辅助倾斜（仅非头瞄）：A/D 与 Q/E 同向（Q+A / E+D）时"
                        + "在既有滚转目标上叠加最多 5° 的独立偏置；平滑 0.30/0.20 s、最大变化率 20°/s；"
                        + "无积分器、反向 A/D 不辅助、头瞄 autoBank/尾桨/PID/动力写入不变；默认 false。");
        boolEntry(root, "enableGyroDiscVisualTilt", d.enableGyroDiscVisualTilt,
                "主陀螺仪桨盘仅视觉倾斜动画独立开关（GPT 2026-12-26 通过）。"
                        + "默认 false；true 时由客户端独立四元数叠加在渲染层，"
                        + "不改服务端物理 tiltVector / thrustDirection / applyTilt；"
                        + "默认最大角由 gyroDiscVisualTiltMaxDeg 控制（8°）。");
        numEntry(root, "gyroDiscVisualTiltMaxDeg", d.gyroDiscVisualTiltMaxDeg, 0.0, 30.0,
                "仅视觉桨盘最大倾斜角（度，默认 8.0）；不参与任何物理推力/姿态控制。");
        numEntry(root, "lateralInputRiseSec", d.lateralInputRiseSec, 0.0, 5.0,
                "A/D 上升曲线时间 秒（0→满量程）；R18-Y 首轮 0.30，0=不整形。");
        numEntry(root, "lateralInputReturnSec", d.lateralInputReturnSec, 0.0, 5.0,
                "A/D 回中曲线时间 秒（满量程→0）；R18-Y 首轮 0.20，0=不整形。");
        numEntry(root, "yawInputRiseSec", d.yawInputRiseSec, 0.0, 5.0,
                "Q/E 上升曲线时间 秒（0→满量程）；R18-Y 首轮 0.18，0=不整形。");
        numEntry(root, "yawInputReturnSec", d.yawInputReturnSec, 0.0, 5.0,
                "Q/E 回中曲线时间 秒（满量程→0）；R18-Y 首轮 0.15，0=不整形。");
        numEntry(root, "inputDeadzone", d.inputDeadzone, 0.0, 0.50,
                "输入死区（归一化杆量），|x|<该值视为 0，默认 0.05。");
        numEntry(root, "throttleSlewPerSec", d.throttleSlewPerSec, 0.01, 10.0,
                "总距杆位斜率上限 1/s，默认 0.6（满行程约 1.67 s，参考 RWA）。只在上面的输入整形开关打开时生效。");

        root.addProperty("_group_7",
                "===== 7. 伪倾斜盘反力矩（★ 2026-12-11：只加力矩、不加线力）=====");
        boolEntry(root, "enablePseudoSwashplate", d.enablePseudoSwashplate,
                "伪倾斜盘「反力矩」总开关，默认 true。"
                        + "打开后：桨盘被命令倾斜时给机身补一个纯反向力矩（不加线力），"
                        + "抵消机身被桨盘推力力矩带着倾的趋势 ⇒ 「桨盘倾、机身稳」。"
                        + "与力向量推力通道互斥（force 通道开则本功能自动禁用并 WARN）。"
                        + "注意还有编译期总闸 FireControlBlockEntity.ENABLE_PSEUDO_SWASHPLATE（当前默认 true）。");
        numEntry(root, "pseudoSwashplateKp", d.pseudoSwashplateKp, 0.0, 20000.0,
                "反力矩比例增益 Kp（每 tick 角冲量口径 N·m·s/rad），默认 300。"
                        + "τ = clamp(Kp·轴角误差 − Kd·ω, ±τMax)。"
                        + "8° 误差出 41.9 N·m·s ≈ 838 N·m 等效；22.5° 桨盘倾的扰动力矩"
                        + " ≈ m·g·r·sinθ ≈ 450 N·m，比值 1.86 > 1（旧 60 时只有 0.37，打不过）。"
                        + "开到 pseudoSwashplateMassScaling 时本值被 每kg系数×质量 覆盖。调大=回正更硬。");
        numEntry(root, "pseudoSwashplateKd", d.pseudoSwashplateKd, 0.0, 2000.0,
                "反力矩角速度阻尼 Kd（每 tick 角冲量口径 N·m·s/(rad/s)），默认 30（= Kp/10，"
                        + "约 37% 临界阻尼）。调大=抗摆动更强、更迟钝。");
        numEntry(root, "pseudoSwashplateTauMax", d.pseudoSwashplateTauMax, 0.0, 1.0e6,
                "反力矩角冲量幅值上限 τMax（N·m·s/tick），默认 120（= 2400 N·m 等效）。"
                        + "旧默认 2000 等于从不限幅。");
        numEntry(root, "pseudoSwashplateBodyLevelTiltDeg",
                d.pseudoSwashplateBodyLevelTiltDeg, 0.0, 45.0,
                "「机身希望保持的姿态」允许的小倾角 度，默认 8：目标 up = 世界竖直 + 输入×本倾角。"
                        + "伪倾斜盘开启时，完整倾角意图改由桨盘承担，机身只留这个小倾角（接近水平）。");
        boolEntry(root, "pseudoSwashplateMassScaling", d.pseudoSwashplateMassScaling,
                "按实际整机质量自动缩放 Kp/Kd，默认 true：Kp = pseudoSwashplateGainPerKg × 质量(kg)，"
                        + "107 kg 时 = 2.8×107 ≈ 300（与固定默认值一致），换飞机自动适配。"
                        + "质量读不到时回退上面的固定 Kp/Kd。");
        numEntry(root, "pseudoSwashplateGainPerKg", d.pseudoSwashplateGainPerKg, 0.0, 100.0,
                "按质量缩放用的每 kg 系数（N·m·s/rad/kg），默认 2.8（= 300/107）。"
                        + "只在 pseudoSwashplateMassScaling=true 时生效。");

        root.addProperty("_group_7_5",
                "===== 7.5 伪倾斜盘 v2「水平推力型」（★ 2026-12-12：直接产生水平分力）=====");
        boolEntry(root, "enableSwashplateV2", d.enableSwashplateV2,
                "伪倾斜盘 v2 总开关，默认 true。v1（反力矩）实机只能压到 0.28 倍扰动力矩、"
                        + "看不见效果；v2 改为直接产生水平推力："
                        + "F_h = 推力 × tan(倾角) × swashplateGain，作用在质心（不产生力矩），"
                        + "不改竖向推力、不改陀螺仪/姿态控制（机身仍是原手感）。"
                        + "打开时 v1 的 enablePseudoSwashplate 被强制忽略（互斥，WARN 一次）。"
                        + "编译期总闸：FireControlBlockEntity.ENABLE_SWASHLATE_V2（默认 true）。");
        numEntry(root, "swashplateMaxDiscTiltDeg", d.swashplateMaxDiscTiltDeg, 0.0, 45.0,
                "v2 桨盘最大倾角 度，默认 15。超过会被钳到 ±本值；"
                        + "水平力 = 推力 × tan(倾角) × 增益，15° ⇒ tan15°≈0.268（满推力 26.8%）。"
                        + "调大=同样推力下水平推力更猛，但过大容易加速过快。");
        numEntry(root, "swashplateMaxHorizontalForceRatio", d.swashplateMaxHorizontalForceRatio,
                0.0, 2.0, "v2 水平力上限 / 满推力，默认 0.18（★ 2026-12-12 由 0.30 调柔："
                        + "原值让加速像战斗机）。即 MAX_HORIZONTAL_FORCE_N = 本值 × 满推力；"
                        + "只兜底，正常 15° 倾角不触发。");
        numEntry(root, "swashplateGain", d.swashplateGain, 0.0, 10.0,
                "v2 增益，默认 0.7（★ 2026-12-12 由 1.0 调柔）。"
                        + "调大=同样倾角给更大水平力；0 = 关（等价禁用 v2 的力，但代码路径仍走）。");

        root.addProperty("_group_8",
                "===== 8. 驾驶中锁定拆/放方块（★ 2026-12-12）=====");
        boolEntry(root, "lockBlockInteractionWhilePiloting", d.lockBlockInteractionWhilePiloting,
                "坐在本模组火控驾驶时禁止拆/放方块，默认 true。"
                        + "左键破坏、右键对世界方块放置/交互、BreakEvent 一律静默取消"
                        + "（没有任何聊天提示，按键就是没反应）。"
                        + "手持扳手/遥控器、以及对火控方块本身的右键仍然放行（绑定与释放驾驶要用）。"
                        + "编译期总闸：PilotingBlockLock.BLOCK_INTERACT_WHILE_PILOTING。");

        root.addProperty("_group_8_5",
                "===== 8.5 TAOV 武器接入（★ 2026-12-12：头瞄 → 左键开火）=====");
        boolEntry(root, "enableTaovWeaponLink", d.enableTaovWeaponLink,
                "TAOV 武器（Rocket Pod 等）接入火控，默认 true。"
                        + "开启后：扳手绑定会话里右键武器方块 = 绑定到火控武器槽位；"
                        + "驾驶中左键 = 朝「眼睛 + 视线 × weaponAimDistance」开火。"
                        + "关闭后武器方块无法绑定、左键不再发开火包。"
                        + "TAOV 未安装时本项无副作用（反射全程静默失败）。"
                        + "编译期总闸：WeaponLink.ENABLE_TAOV_WEAPON_LINK。");
        numEntry(root, "weaponAimDistance", d.weaponAimDistance, 8.0, 4096.0,
                "头瞄开火目标点距离（格），默认 400。"
                        + "目标点 = 玩家眼睛 + 世界视线 × 本值，不代表射程限制，"
                        + "只是给武器一个足够远的虚拟瞄准点。");
        numEntry(root, "weaponFireCooldownMs", d.weaponFireCooldownMs, 0.0, 5000.0,
                "客户端左键开火重发冷却（毫秒），默认 200（≈5 发/秒）。"
                        + "按住左键时每 tick 轮询，靠本值防连点刷包；0 = 不限制（仅调试）。");

        root.addProperty("_group_8_6",
                "===== 8.6 导演机锁定范围 HUD + 导弹锁定拦截（★ 2026-12-12）=====");
        boolEntry(root, "showLockConeFrame", d.showLockConeFrame,
                "HUD 是否画导演机锁定范围，默认 true。"
                        + "绑定导演机后：机头投影点画虚线圆环（半径 = 焦距 × tan(捕获半角)）"
                        + "+ 圆环标注 + 目标方框 + 屏幕中心瞄准镜；已锁定 → 圆环实线、方框转正、"
                        + "瞄准镜变绿。未绑定导演机整块不出现。"
                        + "编译期总闸：WtHudOverlay.ENABLE_LOCK_CONE_FRAME。");
        numEntry(root, "lockConeFallbackDeg", d.lockConeFallbackDeg, 0.5, 60.0,
                "反射读不到 ACQUIRE_CONE_ANGLE 时的回退捕获半角（度），默认 12。"
                        + "只影响 HUD 圆环半径与「锁定范围 ±12°」文字，不参与锁定/开火判定。");
        numEntry(root, "lockConeFallbackRangeM", d.lockConeFallbackRangeM, 1.0, 10000.0,
                "反射读不到 CLIP_RANGE 时的回退最大距离（米），默认 1200。"
                        + "只用于 HUD 标注文字「锁定范围 ±12°  1200 m」。");
        boolEntry(root, "requireLockForMissiles", d.requireLockForMissiles,
                "导弹类武器是否需要导演机已锁定才能发射，默认 false（★ 2026-12-12 用户要求"
                        + "『暂时性先取消这个功能』：绑了锁定后普通火箭弹也发不出去）。"
                        + "false ⇒ 完全不拦；即使写 true，编译期总闸 WeaponLink.ENFORCE_MISSILE_LOCK"
                        + " 当前默认也是 false ⇒ missileFireBlocked 恒返 false。");
        boolEntry(root, "allowTaovInteractionWhilePiloting", d.allowTaovInteractionWhilePiloting,
                "驾驶中是否放行对 TAOV 武器/导演机方块的右键交互，默认 true。"
                        + "修「驾驶中右键火箭巢/导演机被静默吃掉、GUI 打不开、装不进弹药」："
                        + "放行 TAOV 武器方块、导演机方块与火控方块自身的右键；"
                        + "其它方块仍按 lockBlockInteractionWhilePiloting 拦截。"
                        + "左键不放行（左键是开火，保持拦截 + 转发）。");

        root.addProperty("_group_8_7",
                "===== 8.7 机头方向符 H：真实透视投影（★ 2026-12-12 第 6 轮：去限幅）=====");
        numEntry(root, "noseMarkerRadiusPx", d.noseMarkerRadiusPx, 40.0, 600.0,
                "机头符『最小可见半径』（设计像素），默认 40（★ 第 6 轮由 140 改为只当下限）。"
                        + "真实半径 = focalPx × tan(机头与视线夹角)，focalPx = (设计高/2)/tan(竖直FOV/2)。"
                        + "不做半径上限、不做 0.35R 缩放 ⇒ 符号能正确指出真实机头方向。");
        numEntry(root, "noseMarkerEdgeDeg", d.noseMarkerEdgeDeg, 5.0, 89.9,
                "『贴边』夹角阈值（度），默认 85。夹角 ≥ 本值（或投影出屏）→ 符号沿同方向贴到"
                        + "屏幕边缘并画一个小箭头（指示机头在哪个边），仍然照画、绝不消失。");
        boolEntry(root, "noseMarkerDebugBoth", d.noseMarkerDebugBoth,
                "调试对照，默认 false。true ⇒ 同时画绿色 H（机头方向）与黄色 H（速度方向，"
                        + "旁标 V，绿色标 N），用于确认两者是否同一套屏幕坐标系。定位完关掉。");
        boolEntry(root, "noseMarkerLog", d.noseMarkerLog,
                "机头符观测日志，默认 true（1 s 限频）。"
                        + "格式：[机头符] 夹角=…° 屏幕方向=(…) 半径=…，实机核对用，稳定后可关。");

        root.addProperty("_group_8_8",
                "===== 8.8 尾桨偏航「按力臂自动定符号」（★ 2026-12-12：绑定后即生效，"
                        + "不用改安装朝向）=====");
        boolEntry(root, "tailRotorAutoSign", d.tailRotorAutoSign,
                "尾桨施加符号是否按每片桨自己的力臂自动定向，默认 true。"
                        + "true ⇒ c_i = yawInput × sign(力臂 m_i) × FULL/尾桨数，"
                        + "两片尾桨即使对称反向安装也一起出力（符号相乘后力矩恒同向）；"
                        + "力臂≈0（|m|<0.05 格）的桨自动置 0、不白转。"
                        + "false ⇒ 回到上一版「每桨同一个归一化系数、方向由安装朝向决定」："
                        + "同向安装正常，对称反装会互消（那时才需要把两片桨改成同向）。"
                        + "运行期每 tick 按实时方块朝向重算，绑定时日志会说明该桨判定为 "
                        + "+出力 / −出力。");

        root.addProperty("_group_9",
                "===== 9. HUD 显示层连续动画（★ 2026-12-12：不要到了一个值再跳过去）=====");
        numEntry(root, "hudAnimTauSec", d.hudAnimTauSec, 0.0, 2.0,
                "HUD 显示层一阶动画时间常数 τ 秒，默认 0.06（60fps 每帧走约 24%）。"
                        + "所有有目标值的元素（W 坡度、速度矢量箭头、右侧标尺指针、高度/速度/垂速数字）"
                        + "每帧 当前值 += (目标−当前)×(1−e^(−dt/τ))。0 = 关平滑（直接跳目标）。"
                        + "嫌滞后调小（0.03），嫌还抖调大（0.10~0.15）。");
        numEntry(root, "wLateralPxPerDeg", d.wLateralPxPerDeg, 0.0, 5.0,
                "中心 W 的横向位移系数 设计像素/度坡度，默认 0（参考视频实测 W 只旋转、不平移）。"
                        + "W 绕屏幕中心旋转 −bank；bbox 中心 x std 仅 3.7px ⇒ 不要加平移。"
                        + "0 = W 只旋转不横移（默认）；非 0 会让 W 偏离参考行为。");

        return GSON.toJson(root) + System.lineSeparator();
    }

    private static void numEntry(JsonObject root, String key, double value,
                                 double min, double max, String comment) {
        root.addProperty("_comment_" + key, comment + "  范围 [" + min + ", " + max + "]");
        root.addProperty(key, value);
    }

    private static void boolEntry(JsonObject root, String key, boolean value, String comment) {
        root.addProperty("_comment_" + key, comment);
        root.addProperty(key, value);
    }
}
