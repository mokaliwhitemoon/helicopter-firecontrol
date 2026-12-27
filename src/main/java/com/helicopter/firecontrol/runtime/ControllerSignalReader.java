package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;






















public final class ControllerSignalReader {

    
    private static final String SIGNAL_STORE =
            "edn.stratodonut.drivebywire.compat.ControllerSignalStore";

    
    private static Class<?> storeClass;
    private static boolean storeClassResolved = false;

    
    private static Method getSignalsMethod;
    private static boolean getSignalsResolved = false;

    private ControllerSignalReader() {
    }

    






    @SuppressWarnings("unchecked")
    public static Map<Integer, Integer> readSignals(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return Collections.emptyMap();
        }
        Class<?> cls = resolveStoreClass();
        if (cls == null) {
            return Collections.emptyMap();
        }
        Method m = resolveGetSignals(cls);
        if (m == null) {
            return Collections.emptyMap();
        }
        try {
            Object result = m.invoke(null, level, pos);
            if (result instanceof Map<?, ?> map) {
                
                Map<Integer, Integer> out = new java.util.HashMap<>();
                for (Map.Entry<?, ?> e : map.entrySet()) {
                    if (e.getKey() instanceof Number k && e.getValue() instanceof Number v) {
                        out.put(k.intValue(), v.intValue());
                    }
                }
                return out;
            }
        } catch (Throwable t) {
            
        }
        return Collections.emptyMap();
    }

    
    public static boolean isAvailable() {
        return resolveStoreClass() != null;
    }

    
    public static void reset() {
        storeClass = null;
        storeClassResolved = false;
        getSignalsMethod = null;
        getSignalsResolved = false;
    }

    @Nullable
    private static synchronized Class<?> resolveStoreClass() {
        if (storeClassResolved) {
            return storeClass;
        }
        storeClassResolved = true;
        try {
            storeClass = Class.forName(SIGNAL_STORE);
            HelicopterFireControl.LOGGER.debug(
                    "[直升机火控] 检测到 Drive By Wire 信号库，可读遥控输入");
        } catch (Throwable t) {
            storeClass = null;
            HelicopterFireControl.LOGGER.debug(
                    "[直升机火控] 未安装 Drive By Wire，遥控输入不可用");
        }
        return storeClass;
    }

    @Nullable
    private static synchronized Method resolveGetSignals(Class<?> cls) {
        if (getSignalsResolved) {
            return getSignalsMethod;
        }
        getSignalsResolved = true;
        try {
            getSignalsMethod = cls.getMethod("getSignals", Level.class, BlockPos.class);
        } catch (Throwable t) {
            getSignalsMethod = null;
            HelicopterFireControl.LOGGER.warn(
                    "[直升机火控] Drive By Wire 的 getSignals 签名与预期不符", t);
        }
        return getSignalsMethod;
    }
}
