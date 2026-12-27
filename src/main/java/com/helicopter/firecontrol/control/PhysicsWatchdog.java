package com.helicopter.firecontrol.control;




























public final class PhysicsWatchdog {

    
    public enum Health {
        
        OK,
        
        REMOVED,
        
        BAD_MASS,
        
        BAD_POSE,
        
        LOCKED
    }

    
    private static final int LOCK_THRESHOLD = 40;

    
    private boolean locked = false;

    
    private int consecutiveFailures = 0;

    
    private Health lastHealth = Health.OK;

    private Health lastReported = null;

    







    public Health check(boolean removed, double mass, boolean poseFinite) {
        if (locked) {
            lastHealth = Health.LOCKED;
            return Health.LOCKED;
        }

        Health h;
        if (removed) {
            h = Health.REMOVED;
            consecutiveFailures = 0;   
        } else if (!poseFinite) {
            h = Health.BAD_POSE;
            consecutiveFailures++;
        } else if (!(mass > 0.0)) {
            h = Health.BAD_MASS;
            consecutiveFailures++;
        } else {
            h = Health.OK;
            consecutiveFailures = 0;
        }

        if (consecutiveFailures >= LOCK_THRESHOLD) {
            locked = true;
            h = Health.LOCKED;
        }

        lastHealth = h;
        return h;
    }

    
    public boolean allowsForce() {
        return !locked && lastHealth == Health.OK;
    }

    
    public boolean isLocked() {
        return locked;
    }

    
    public int consecutiveFailures() {
        return consecutiveFailures;
    }

    
    public Health health() {
        return lastHealth;
    }

    




    public boolean shouldReport() {
        if (lastHealth == lastReported) {
            return false;
        }
        
        if (lastHealth == Health.OK) {
            lastReported = lastHealth;
            return false;
        }
        lastReported = lastHealth;
        return true;
    }

    
    public String playerMessage() {
        return switch (lastHealth) {
            case OK -> "";
            case REMOVED -> "[火控] 飞行器结构已卸载，火控待机。";
            case BAD_MASS ->
                    "§c[火控] 检测到这个飞行器的质量数据无效（质量≤0），已停止出力。"
                            + "可能原因：结构里有异常方块，或物理数据已损坏。";
            case BAD_POSE ->
                    "§c[火控] 检测到这个飞行器的姿态数据已损坏（NaN），已停止出力。"
                            + "§7这个结构需要拆掉重建——当前存档里它已经是坏的了。";
            case LOCKED ->
                    "§c[火控] 连续检测到物理数据异常，已进入保护停机。"
                            + "请拆掉重建这个飞行器。";
        };
    }

    
    public void reset() {
        locked = false;
        consecutiveFailures = 0;
        lastHealth = Health.OK;
        lastReported = null;
    }
}
