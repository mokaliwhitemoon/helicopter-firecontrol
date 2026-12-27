package com.helicopter.firecontrol.control;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;






















public final class PowerLimitAccess {

    
    public static final String FILE_NAME = "helicopter_firecontrol_power.txt";

    
    private static final String[] CANDIDATE_PATHS = {
            "config/" + FILE_NAME,
            FILE_NAME
    };

    
    private static double cached = PowerLimit.DEFAULT_MAX;
    private static boolean loaded = false;
    
    private static boolean forced = false;

    private PowerLimitAccess() {
    }

    




    public static double maxPercent() {
        if (!loaded && !forced) {
            loadOnce();
        }
        return cached;
    }

    
    public static boolean isOverdrive() {
        return PowerLimit.isOverdrive(maxPercent());
    }

    
    public static void forceMax(double value) {
        cached = PowerLimit.sanitize(value);
        loaded = true;
        forced = true;
    }

    
    public static void reset() {
        loaded = false;
        forced = false;
        cached = PowerLimit.DEFAULT_MAX;
    }

    








    private static void loadOnce() {
        loaded = true;
        for (String p : CANDIDATE_PATHS) {
            try {
                Path path = Paths.get(p);
                if (!Files.isRegularFile(path)) {
                    continue;
                }
                String raw = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
                cached = PowerLimit.parse(raw);
                loadedFrom = path.toAbsolutePath().toString();
                return;
            } catch (IOException | RuntimeException ignored) {
                
            }
        }
        cached = PowerLimit.DEFAULT_MAX;
        loadedFrom = null;
    }

    
    private static String loadedFrom;

    
    public static String sourcePath() {
        if (!loaded && !forced) {
            loadOnce();
        }
        return loadedFrom;
    }
}
