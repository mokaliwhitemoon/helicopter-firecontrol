package com.helicopter.firecontrol;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


















public final class ControlFailureLog {
    private ControlFailureLog() { }

    
    private static final long INTERVAL_MS = 5000L;

    
    private static final Object THROTTLE_LOCK = new Object();

    
    private static final Map<String, Long> LAST_MS = new ConcurrentHashMap<>();

    






    public static void warn(String where, Throwable t) {
        try {
            final long now = System.currentTimeMillis();
            final boolean due;
            synchronized (THROTTLE_LOCK) {
                Long prev = LAST_MS.get(where);
                due = prev == null || now - prev >= INTERVAL_MS;
                if (due) {
                    LAST_MS.put(where, now);
                }
            }
            if (!due) {
                return;
            }
            
            HelicopterFireControl.LOGGER.warn(
                    "[火控] {} 异常（已按原回退继续，不影响其它控制）", where, t);
        } catch (Throwable ignored) {
            
        }
    }
}
