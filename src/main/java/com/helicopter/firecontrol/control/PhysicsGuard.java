package com.helicopter.firecontrol.control;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;







































public final class PhysicsGuard {

    
    public enum Mode {
        
        OFF,
        
        PROBE,
        
        FULL
    }

    
    private static final String CONFIG_NAME = "helicopter_firecontrol_force.txt";

    
    private static final String[] CANDIDATE_PATHS = {
            "config/" + CONFIG_NAME,
            CONFIG_NAME
    };

    
    private static Mode mode = Mode.FULL;

    
    private static boolean loaded = false;

    
    private static String loadedRaw;

    private PhysicsGuard() {
    }

    


    public static Mode mode() {
        if (!loaded) {
            loadOnce();
        }
        return mode;
    }

    
    public static void setMode(Mode m) {
        mode = m == null ? Mode.FULL : m;
        loaded = true;
        loadedRaw = "forced:" + mode;
    }

    
    public static void reset() {
        loaded = false;
        loadedRaw = null;
        mode = Mode.FULL;
    }

    
    public static boolean allowsForce() {
        return mode() != Mode.OFF;
    }

    




    public static void applyMode(double[][] forces) {
        if (forces == null || forces.length == 0) {
            return;
        }
        Mode m = mode();
        if (m == Mode.OFF) {
            zeroAll(forces);
            return;
        }
        if (m == Mode.PROBE) {
            
            
            double maxAbs = 0.0;
            for (double[] f : forces) {
                for (double v : f) {
                    if (Double.isFinite(v)) {
                        maxAbs = Math.max(maxAbs, Math.abs(v));
                    }
                }
            }
            if (maxAbs <= 1.0e-9) {
                zeroAll(forces);
                return;
            }
            double s = 1.0 / maxAbs / forces.length;
            for (double[] f : forces) {
                f[0] *= s;
                f[1] *= s;
                f[2] *= s;
            }
        }
    }

    private static void zeroAll(double[][] forces) {
        for (double[] f : forces) {
            f[0] = 0.0;
            f[1] = 0.0;
            f[2] = 0.0;
        }
    }

    
    private static void loadOnce() {
        loaded = true;
        for (String p : CANDIDATE_PATHS) {
            try {
                Path path = Paths.get(p);
                if (!Files.isRegularFile(path)) {
                    continue;
                }
                String raw = new String(Files.readAllBytes(path), StandardCharsets.UTF_8).trim();
                loadedRaw = raw;
                mode = parse(raw);
                return;
            } catch (IOException | RuntimeException ignored) {
                
            }
        }
        mode = Mode.FULL;
    }

    
    static Mode parse(String raw) {
        if (raw == null) {
            return Mode.FULL;
        }
        for (String line : raw.split("\\R")) {
            String s = line.trim();
            if (s.isEmpty() || s.startsWith("#") || s.startsWith("//")) {
                continue;
            }
            String low = s.toLowerCase();
            if (low.startsWith("off")) {
                return Mode.OFF;
            }
            if (low.startsWith("probe")) {
                return Mode.PROBE;
            }
            if (low.startsWith("full")) {
                return Mode.FULL;
            }
        }
        return Mode.FULL;
    }

    
    public static String loadedRaw() {
        return loadedRaw;
    }

    












    public static boolean flag(String key, boolean defFlag) {
        if (!loaded) {
            loadOnce();
        }
        String text = loadedRaw;
        if (text == null || text.isEmpty()) {
            return defFlag;
        }
        for (String line : text.split("\\R")) {
            String s = line.trim();
            if (s.isEmpty() || s.startsWith("#") || s.startsWith("//")) {
                continue;
            }
            int eq = s.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String k = s.substring(0, eq).trim();
            if (!k.equalsIgnoreCase(key)) {
                continue;
            }
            String v = s.substring(eq + 1).trim().toLowerCase();
            return v.equals("on") || v.equals("true") || v.equals("1")
                    || v.equals("yes") || v.equals("enabled");
        }
        return defFlag;
    }

    
    public static String describe() {
        return switch (mode()) {
            case OFF -> "关闭（不出力）";
            case PROBE -> "探针（总出力≈1N）";
            case FULL -> "正常";
        };
    }
}
