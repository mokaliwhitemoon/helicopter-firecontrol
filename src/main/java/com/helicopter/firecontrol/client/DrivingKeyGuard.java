package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.control.PowerLimitAccess;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.core.registries.BuiltInRegistries;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

















public final class DrivingKeyGuard {

    
    private static final Set<Integer> BLOCKED_VK = new HashSet<>();

    static {
        
        
        BLOCKED_VK.add(GLFW.GLFW_KEY_Q);
        BLOCKED_VK.add(GLFW.GLFW_KEY_E);
        BLOCKED_VK.add(GLFW.GLFW_KEY_F);
    }

    private DrivingKeyGuard() {
    }

    









    public static boolean shouldBlock(KeyMapping key) {
        if (key == null) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.level == null) {
            return false;
        }
        
        if (mc.screen != null) {
            return false;
        }
        if (!ClientPilotState.amDriving()) {
            return false;
        }
        Options o = mc.options;
        if (o == null) {
            return false;
        }
        
        
        
        boolean blocked = key == o.keyDrop
                || key == o.keyInventory
                || key == o.keySwapOffhand;

        
        
        
        if (blocked) {
            KeyLog.logBlocked(key);
        } else if (isRelevantKey(key, o)) {
            KeyLog.logAllowed(key);
        }
        return blocked;
    }

    





    private static boolean isRelevantKey(KeyMapping key, Options o) {
        return key == o.keyUse
                || key == o.keyAttack
                || key == o.keyInventory
                || key == o.keyDrop
                || key == o.keySwapOffhand
                || key == o.keyTogglePerspective
                || key == o.keyJump
                || key == o.keyShift
                || key == o.keyPickItem;
    }

    









    public static boolean shouldBlockKeyValue(com.mojang.blaze3d.platform.InputConstants.Key key) {
        if (key == null) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.level == null) {
            return false;
        }
        if (mc.screen != null || !ClientPilotState.amDriving()) {
            return false;
        }
        Options o = mc.options;
        if (o == null) {
            return false;
        }
        return matches(key, o.keyDrop)
                || matches(key, o.keyInventory)
                || matches(key, o.keySwapOffhand);
    }

    private static boolean matches(com.mojang.blaze3d.platform.InputConstants.Key key,
                                   KeyMapping mapping) {
        if (mapping == null) {
            return false;
        }
        try {
            return key.equals(mapping.getKey());
        } catch (Throwable t) {
            return false;
        }
    }

    

    private static boolean failureLogged = false;

    
    public static void reportFailure(Throwable t) {
        if (failureLogged) {
            return;
        }
        failureLogged = true;
        com.helicopter.firecontrol.HelicopterFireControl.LOGGER.error(
                "[火控] 驾驶按键屏蔽执行异常 —— 症状会是"
                        + "「驾驶中按键被吞但仍在累积，下座位时一次性触发」。请报告此日志。", t);
    }

    





    public static void selfCheck() {
        try {
            boolean clickOk = false;
            boolean downOk = false;
            boolean pressOk = false;
            for (var m : KeyMapping.class.getDeclaredMethods()) {
                String n = m.getName();
                if (n.contains("hfc$blockRiskyClick")) {
                    clickOk = true;
                } else if (n.contains("hfc$blockRiskyDown")) {
                    downOk = true;
                } else if (n.contains("hfc$blockRiskyPress")) {
                    pressOk = true;
                }
            }
            if (clickOk && downOk && pressOk) {
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                        "[火控] 驾驶按键屏蔽已生效（Q丢物品/E背包/F副手 在驾驶中被拦；"
                                + "★ 2026-12-12 起 1-9 快捷栏与中键取方块放行，便于换手持物品用遥控器）");
            } else {
                com.helicopter.firecontrol.HelicopterFireControl.LOGGER.warn(
                        "[火控] 驾驶按键屏蔽部分未注入（consumeClick={}, isDown={}, click={}）。"
                                + "驾驶中部分按键仍可能触发原版行为。",
                        clickOk, downOk, pressOk);
            }

            
            double maxP = PowerLimitAccess.maxPercent();
            String src = PowerLimitAccess.sourcePath();
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[火控] 动力上限 = {}（来源 {}）", maxP, src == null ? "默认 1.0" : src);
        } catch (Throwable t) {
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.warn(
                    "[火控] 自检异常（不影响游戏）", t);
        }
    }
}
