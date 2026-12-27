package com.helicopter.firecontrol.control;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.nbt.CompoundTag;
import org.lwjgl.glfw.GLFW;






















public final class KeyCombo {

    
    public static final int MOD_CTRL = 1;
    public static final int MOD_ALT = 2;
    public static final int MOD_SHIFT = 4;
    public static final int MOD_SUPER = 8;

    
    public static final int MOUSE_BASE = -1;

    
    public static final KeyCombo EMPTY = new KeyCombo(0, Integer.MIN_VALUE);

    private final int mods;
    private final int key;

    public KeyCombo(int mods, int key) {
        this.mods = mods;
        this.key = key;
    }

    
    public boolean isBound() {
        return key != Integer.MIN_VALUE;
    }

    
    public boolean isMouse() {
        
        
        
        
        return isBound() && key != Integer.MIN_VALUE && key <= MOUSE_BASE;
    }

    public int mods() {
        return mods;
    }

    public int key() {
        return key;
    }

    
    public int mouseButton() {
        return MOUSE_BASE - key;
    }

    
    public boolean isCombo() {
        return mods != 0;
    }

    


    public String displayName() {
        if (!isBound()) {
            return "未绑定";
        }
        StringBuilder sb = new StringBuilder();
        if ((mods & MOD_CTRL) != 0) sb.append("Ctrl+");
        if ((mods & MOD_ALT) != 0) sb.append("Alt+");
        if ((mods & MOD_SHIFT) != 0) sb.append("Shift+");
        if ((mods & MOD_SUPER) != 0) sb.append("Super+");

        if (isMouse()) {
            sb.append(mouseButtonName(mouseButton()));
        } else {
            sb.append(keyName(key));
        }
        return sb.toString();
    }

    
    public static String mouseButtonName(int button) {
        return switch (button) {
            case 0 -> "鼠标左键";
            case 1 -> "鼠标右键";
            case 2 -> "鼠标中键";
            default -> "鼠标" + (button + 1);
        };
    }

    





    public static String keyName(int key) {
        
        
        
        
        
        if (key > 0 && key <= MAX_REASONABLE_GLFW_KEY) {
            try {
                var k = InputConstants.getKey(key, 0);
                if (k != null) {
                    String name = k.getDisplayName().getString();
                    
                    
                    if (name != null && !name.isEmpty() && !name.startsWith("key.")) {
                        return name;
                    }
                }
            } catch (Throwable ignored) {
                
            }
        }
        return fallbackKeyName(key);
    }

    
    private static final int MAX_REASONABLE_GLFW_KEY = 400;

    
    private static String fallbackKeyName(int key) {
        if (key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F25) {
            return "F" + (key - GLFW.GLFW_KEY_F1 + 1);
        }
        if (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9) {
            return String.valueOf((char) ('0' + key - GLFW.GLFW_KEY_0));
        }
        if (key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z) {
            return String.valueOf((char) ('A' + key - GLFW.GLFW_KEY_A));
        }
        if (key >= GLFW.GLFW_KEY_KP_0 && key <= GLFW.GLFW_KEY_KP_9) {
            return "小键盘" + (key - GLFW.GLFW_KEY_KP_0);
        }
        return switch (key) {
            case GLFW.GLFW_KEY_SPACE -> "空格";
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> "回车";
            case GLFW.GLFW_KEY_TAB -> "Tab";
            case GLFW.GLFW_KEY_ESCAPE -> "Esc";
            case GLFW.GLFW_KEY_BACKSPACE -> "退格";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "左Shift";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "右Shift";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "左Ctrl";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "右Ctrl";
            case GLFW.GLFW_KEY_LEFT_ALT -> "左Alt";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "右Alt";
            case GLFW.GLFW_KEY_UP -> "↑";
            case GLFW.GLFW_KEY_DOWN -> "↓";
            case GLFW.GLFW_KEY_LEFT -> "←";
            case GLFW.GLFW_KEY_RIGHT -> "→";
            case GLFW.GLFW_KEY_KP_DECIMAL -> "小键盘.";
            case GLFW.GLFW_KEY_KP_ADD -> "小键盘+";
            case GLFW.GLFW_KEY_KP_SUBTRACT -> "小键盘-";
            case GLFW.GLFW_KEY_KP_MULTIPLY -> "小键盘*";
            case GLFW.GLFW_KEY_KP_DIVIDE -> "小键盘/";
            default -> "键" + key;
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KeyCombo k)) return false;
        return mods == k.mods && key == k.key;
    }

    @Override
    public int hashCode() {
        return mods * 31 + key;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("mods", mods);
        tag.putInt("key", key);
        return tag;
    }

    public static KeyCombo load(CompoundTag tag) {
        if (tag == null || !tag.contains("key")) {
            return EMPTY;
        }
        return new KeyCombo(tag.getInt("mods"), tag.getInt("key"));
    }
}
