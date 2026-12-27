package com.helicopter.firecontrol.control;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;










public final class FlightKeyConfig {

    
    public static final int FORWARD = 0;
    public static final int BACK = 1;
    public static final int LEFT = 2;
    public static final int RIGHT = 3;
    public static final int UP = 4;
    public static final int DOWN = 5;
    
    public static final int YAW_LEFT = 6;
    
    public static final int YAW_RIGHT = 7;
    public static final int ACTION_COUNT = 8;

    private static final String[] ACTION_NAMES = {
            "前进", "后退", "左移", "右移", "上升", "下降", "左偏航", "右偏航"
    };

    






    private static final int[] COMBO_COLORS = {
            0xFFFFFFFF,   
            0xFF66CCFF,   
            0xFF66FF88,   
            0xFFFFCC55,   
            0xFFFF88CC,   
            0xFFCC99FF,   
    };

    private final KeyCombo[] bindings = new KeyCombo[ACTION_COUNT];

    public FlightKeyConfig() {
        applyDefaults();
    }

    

















    private void applyDefaults() {
        bindings[UP] = new KeyCombo(0, GLFW.GLFW_KEY_SPACE);
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        bindings[DOWN] = new KeyCombo(0, GLFW.GLFW_KEY_LEFT_ALT);
        bindings[FORWARD] = new KeyCombo(0, GLFW.GLFW_KEY_W);
        bindings[BACK] = new KeyCombo(0, GLFW.GLFW_KEY_S);
        bindings[LEFT] = new KeyCombo(0, GLFW.GLFW_KEY_A);
        bindings[RIGHT] = new KeyCombo(0, GLFW.GLFW_KEY_D);
        
        
        bindings[YAW_LEFT] = new KeyCombo(0, GLFW.GLFW_KEY_Q);
        bindings[YAW_RIGHT] = new KeyCombo(0, GLFW.GLFW_KEY_E);

        labels[UP] = "空格";
        labels[DOWN] = "左Alt";
        labels[FORWARD] = "W";
        labels[BACK] = "S";
        labels[LEFT] = "A";
        labels[RIGHT] = "D";
        labels[YAW_LEFT] = "Q";
        labels[YAW_RIGHT] = "E";
    }

    
    public boolean isEmpty() {
        for (int i = 0; i < ACTION_COUNT; i++) {
            if (get(i).isBound()) {
                return false;
            }
        }
        return true;
    }

    public static String actionName(int action) {
        return (action >= 0 && action < ACTION_COUNT) ? ACTION_NAMES[action] : "?";
    }

    public KeyCombo get(int action) {
        if (action < 0 || action >= ACTION_COUNT || bindings[action] == null) {
            return KeyCombo.EMPTY;
        }
        return bindings[action];
    }

    




    public void bind(int action, KeyCombo combo) {
        if (action < 0 || action >= ACTION_COUNT || combo == null) {
            return;
        }
        
        for (int i = 0; i < ACTION_COUNT; i++) {
            if (i != action && combo.equals(bindings[i])) {
                bindings[i] = KeyCombo.EMPTY;
            }
        }
        bindings[action] = combo;
    }

    public void clear(int action) {
        if (action >= 0 && action < ACTION_COUNT) {
            bindings[action] = KeyCombo.EMPTY;
        }
    }

    

    




    public void setBinding(int action, int glfwKeyCode, String label) {
        if (action < 0 || action >= ACTION_COUNT) {
            return;
        }
        if (glfwKeyCode < 0) {
            bindings[action] = KeyCombo.EMPTY;
            return;
        }
        bind(action, new KeyCombo(0, glfwKeyCode));
        labels[action] = label == null ? "" : label;
    }

    
    public void clearBinding(int action) {
        clear(action);
        if (action >= 0 && action < ACTION_COUNT) {
            labels[action] = null;
        }
    }

    
    public String displayNameOf(int action) {
        KeyCombo c = get(action);
        if (!c.isBound()) {
            return "未绑定";
        }
        if (action >= 0 && action < ACTION_COUNT && labels[action] != null
                && !labels[action].isEmpty()) {
            return labels[action];
        }
        return c.displayName();
    }

    



    private final String[] labels = new String[ACTION_COUNT];

    
    public int keyCodeOf(int action) {
        return get(action).isBound() ? get(action).key() : 0;
    }

    




    public int boundActionOf(KeyCombo combo) {
        for (int i = 0; i < ACTION_COUNT; i++) {
            if (combo.equals(bindings[i])) {
                return i;
            }
        }
        return -1;
    }

    







    public int colorFor(KeyCombo combo) {
        if (combo == null || !combo.isBound() || !combo.isCombo()) {
            return 0;
        }
        int idx = 0;
        for (int i = 0; i < ACTION_COUNT; i++) {
            KeyCombo b = bindings[i];
            if (b != null && b.isBound() && b.isCombo()) {
                if (b.equals(combo)) {
                    return COMBO_COLORS[idx % COMBO_COLORS.length];
                }
                idx++;
            }
        }
        
        
        return 0;
    }

    
    public int comboCount() {
        int n = 0;
        for (KeyCombo b : bindings) {
            if (b != null && b.isBound() && b.isCombo()) {
                n++;
            }
        }
        return n;
    }

    

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (int i = 0; i < ACTION_COUNT; i++) {
            CompoundTag e = new CompoundTag();
            e.putInt("action", i);
            e.put("key", get(i).save());
            if (labels[i] != null) {
                e.putString("label", labels[i]);
            }
            list.add(e);
        }
        tag.put("bindings", list);
        return tag;
    }

    public void load(CompoundTag tag) {
        if (tag == null || !tag.contains("bindings", Tag.TAG_LIST)) {
            return;
        }
        ListTag list = tag.getList("bindings", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag e = list.getCompound(i);
            int action = e.getInt("action");
            if (action >= 0 && action < ACTION_COUNT) {
                bindings[action] = KeyCombo.load(e.getCompound("key"));
                if (e.contains("label")) {
                    labels[action] = e.getString("label");
                }
            }
        }
        
        
        
        
        
        
        
        
        if (isEmpty()) {
            applyDefaults();
        }
        migrateShiftDownToAlt();
        migrateYawToQE();
    }

    





    private void migrateYawToQE() {
        KeyCombo yawLeft = bindings[YAW_LEFT];
        if (yawLeft != null && yawLeft.isBound() && yawLeft.mods() == 0
                && yawLeft.key() == GLFW.GLFW_KEY_Z) {
            bindings[YAW_LEFT] = new KeyCombo(0, GLFW.GLFW_KEY_Q);
            labels[YAW_LEFT] = "Q";
        }
        KeyCombo yawRight = bindings[YAW_RIGHT];
        if (yawRight != null && yawRight.isBound() && yawRight.mods() == 0
                && yawRight.key() == GLFW.GLFW_KEY_R) {
            bindings[YAW_RIGHT] = new KeyCombo(0, GLFW.GLFW_KEY_E);
            labels[YAW_RIGHT] = "E";
        }
    }

    











    private void migrateShiftDownToAlt() {
        KeyCombo down = bindings[DOWN];
        if (down == null || !down.isBound()) {
            return;
        }
        if (down.mods() != 0) {
            return;   
        }
        int key = down.key();
        if (key == GLFW.GLFW_KEY_LEFT_SHIFT || key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            bindings[DOWN] = new KeyCombo(0, GLFW.GLFW_KEY_LEFT_ALT);
            labels[DOWN] = "左Alt";
        }
    }

    
    public List<KeyCombo> snapshot() {
        List<KeyCombo> out = new ArrayList<>(ACTION_COUNT);
        for (int i = 0; i < ACTION_COUNT; i++) {
            out.add(get(i));
        }
        return out;
    }
}
