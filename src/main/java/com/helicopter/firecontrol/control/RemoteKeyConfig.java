package com.helicopter.firecontrol.control;

import net.minecraft.nbt.CompoundTag;















public final class RemoteKeyConfig {

    
    public static final int ACTION_COUNT = 6;

    
    public static final int FORWARD = 0;
    public static final int BACK = 1;
    public static final int LEFT = 2;
    public static final int RIGHT = 3;
    public static final int UP = 4;
    public static final int DOWN = 5;

    
    private static final String[] ACTION_NAMES = {
            "前进", "后退", "左移", "右移", "上升", "下降"
    };

    
    private static final int[] DEFAULT_CHANNEL = {
            1, 2, 3, 4, 5, 6
    };

    
    public static final int DEFAULT_THRESHOLD = 8;

    
    private final int[] channel = new int[ACTION_COUNT];

    
    private int threshold = DEFAULT_THRESHOLD;

    public RemoteKeyConfig() {
        System.arraycopy(DEFAULT_CHANNEL, 0, channel, 0, ACTION_COUNT);
    }

    
    public static String actionName(int action) {
        if (action < 0 || action >= ACTION_COUNT) {
            return "?";
        }
        return ACTION_NAMES[action];
    }

    
    public int getChannel(int action) {
        if (action < 0 || action >= ACTION_COUNT) {
            return -1;
        }
        return channel[action];
    }

    
    public void setChannel(int action, int ch) {
        if (action < 0 || action >= ACTION_COUNT) {
            return;
        }
        channel[action] = Math.max(-1, Math.min(15, ch));
    }

    
    public void cycleChannel(int action) {
        int cur = getChannel(action);
        int next = cur + 1;
        if (next > 15) {
            next = -1;
        }
        setChannel(action, next);
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int t) {
        threshold = Math.max(1, Math.min(15, t));
    }

    





    public boolean[] decode(java.util.Map<Integer, Integer> signals) {
        boolean[] out = new boolean[ACTION_COUNT];
        if (signals == null || signals.isEmpty()) {
            return out;
        }
        for (int i = 0; i < ACTION_COUNT; i++) {
            int ch = channel[i];
            if (ch < 0) {
                continue;
            }
            Integer v = signals.get(ch);
            if (v != null && v >= threshold) {
                out[i] = true;
            }
        }
        return out;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        for (int i = 0; i < ACTION_COUNT; i++) {
            tag.putInt("Ch" + i, channel[i]);
        }
        tag.putInt("Threshold", threshold);
        return tag;
    }

    public void load(CompoundTag tag) {
        for (int i = 0; i < ACTION_COUNT; i++) {
            if (tag.contains("Ch" + i)) {
                channel[i] = tag.getInt("Ch" + i);
            }
        }
        if (tag.contains("Threshold")) {
            threshold = Math.max(1, Math.min(15, tag.getInt("Threshold")));
        }
    }
}
