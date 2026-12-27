package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Map;



























public final class KeyLog {

    
    private static final long THROTTLE_MS = 250L;

    
    private static final int MAX_ENTRIES = 300;

    private static final Map<String, Long> LAST_LOGGED = new HashMap<>();
    private static int count = 0;

    private KeyLog() {
    }

    






    public static void log(String what, String source, String result) {
        try {
            boolean blocked = result != null && result.contains("拦截");
            if (count >= MAX_ENTRIES && !blocked) {
                return;   
            }
            long now = System.currentTimeMillis();
            String key = what + "|" + source + "|" + result;
            Long last = LAST_LOGGED.get(key);
            if (last != null && now - last < THROTTLE_MS) {
                return;
            }
            LAST_LOGGED.put(key, now);
            count++;

            Minecraft mc = Minecraft.getInstance();
            String ctx = "";
            if (mc != null) {
                boolean driving = ClientPilotState.amDriving();
                String screen = mc.screen == null ? "-" : mc.screen.getClass().getSimpleName();
                ctx = "| 驾驶=" + driving + " 界面=" + screen
                        + " 载具=" + (mc.player != null && mc.player.isPassenger());
            }
            HelicopterFireControl.LOGGER.info("[按键] {} ({}) -> {}{}", what, source, result, ctx);
        } catch (Throwable ignored) {
            
        }
    }

    
    public static void logBlocked(KeyMapping mapping) {
        log(nameOf(mapping), "原版键", "已拦截");
    }

    
    public static void logAllowed(KeyMapping mapping) {
        log(nameOf(mapping), "原版键", "放行");
    }

    
    public static void reset() {
        LAST_LOGGED.clear();
        count = 0;
    }

    
    private static String nameOf(KeyMapping m) {
        if (m == null) {
            return "<null>";
        }
        try {
            String raw = m.getName();
            if (raw != null && !raw.isEmpty()) {
                return raw;
            }
        } catch (Throwable ignored) {
        }
        return m.getClass().getSimpleName() + "@"
                + Integer.toHexString(System.identityHashCode(m));
    }
}
