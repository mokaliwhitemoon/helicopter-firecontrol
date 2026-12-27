package com.helicopter.firecontrol.control;

import java.util.UUID;

































public final class NoseBindSession {

    
    public enum Phase {
        
        IDLE,
        
        AWAIT_HEAD,
        
        AWAIT_TAIL,
        
        AWAIT_CONFIRM,
        
        ADJUST
    }

    
    private static final java.util.Map<UUID, State> STATES =
            new java.util.concurrent.ConcurrentHashMap<>();

    private NoseBindSession() {
    }

    
    public static final class State {
        Phase phase = Phase.IDLE;
        
        int headX, headY, headZ;
        
        int tailX, tailY, tailZ;
        
        boolean hasHead = false;
        
        boolean hasTail = false;
    }

    

    public static Phase phaseOf(UUID id) {
        State s = states().get(id);
        return s == null ? Phase.IDLE : s.phase;
    }

    
    public static boolean isActive(UUID id) {
        return phaseOf(id) != Phase.IDLE;
    }

    

    




    public static void begin(UUID id) {
        if (id == null) {
            return;
        }
        State s = new State();
        s.phase = Phase.AWAIT_HEAD;
        STATES.put(id, s);
    }

    








    public static String clickBlock(UUID id, int x, int y, int z) {
        if (id == null) {
            return null;
        }
        State s = states().get(id);
        if (s == null) {
            return null;
        }
        switch (s.phase) {
            case AWAIT_HEAD: {
                s.headX = x;
                s.headY = y;
                s.headZ = z;
                s.hasHead = true;
                s.phase = Phase.AWAIT_TAIL;
                return String.format(java.util.Locale.ROOT,
                        "§a机头已记录 (%d,%d,%d) §e现在点击机尾", x, y, z);
            }
            case AWAIT_TAIL: {
                
                if (x == s.headX && y == s.headY && z == s.headZ) {
                    return "§c机尾不能和机头是同一个方块";
                }
                s.tailX = x;
                s.tailY = y;
                s.tailZ = z;
                s.hasTail = true;
                s.phase = Phase.AWAIT_CONFIRM;
                return "§a机尾已记录 §e现在右键火控方块确认";
            }
            case AWAIT_CONFIRM: {
                return "§e两点已记录，请右键火控方块确认（不要点其他方块）";
            }
            default:
                return null;
        }
    }

    




    public static boolean confirm(UUID id) {
        if (id == null) {
            return false;
        }
        State s = states().get(id);
        if (s == null || s.phase != Phase.AWAIT_CONFIRM) {
            return false;
        }
        s.phase = Phase.IDLE;
        return true;
    }

    
    public static void cancel(UUID id) {
        if (id == null) {
            return;
        }
        State s = states().get(id);
        if (s != null && s.phase != Phase.IDLE) {
            s.phase = Phase.IDLE;
        }
    }

    




    public static boolean beginAdjust(UUID id) {
        if (id == null) {
            return false;
        }
        State s = states().get(id);
        if (s == null || !s.hasHead) {
            return false;   
        }
        s.phase = Phase.ADJUST;
        return true;
    }

    
    public static boolean nudge(UUID id, int dx, int dy, int dz) {
        if (id == null) {
            return false;
        }
        State s = states().get(id);
        if (s == null || s.phase != Phase.ADJUST || !s.hasHead) {
            return false;
        }
        double[] next = NoseBasis.nudge(s.headX, s.headY, s.headZ, dx, dy, dz);
        s.headX = (int) Math.round(next[0]);
        s.headY = (int) Math.round(next[1]);
        s.headZ = (int) Math.round(next[2]);
        return true;
    }

    
    public static void endAdjust(UUID id) {
        if (id == null) {
            return;
        }
        State s = states().get(id);
        if (s != null && s.phase == Phase.ADJUST) {
            s.phase = Phase.IDLE;
        }
    }

    

    
    public static int[] headOf(UUID id) {
        State s = states().get(id);
        if (s == null || !s.hasHead) {
            return null;
        }
        return new int[]{s.headX, s.headY, s.headZ};
    }

    
    public static int[] tailOf(UUID id) {
        State s = states().get(id);
        if (s == null || !s.hasTail) {
            return null;
        }
        return new int[]{s.tailX, s.tailY, s.tailZ};
    }

    
    public static void forget(UUID id) {
        if (id != null) {
            STATES.remove(id);
        }
    }

    
    public static void clearAll() {
        STATES.clear();
    }

    private static java.util.Map<UUID, State> states() {
        return STATES;
    }
}
