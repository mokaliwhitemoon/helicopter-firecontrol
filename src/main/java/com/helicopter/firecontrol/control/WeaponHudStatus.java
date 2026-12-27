package com.helicopter.firecontrol.control;
























public final class WeaponHudStatus {

    private WeaponHudStatus() {
    }

    
    
    

    
    public static final int STATE_READY = 0;
    
    public static final int STATE_RELOADING = 1;
    
    public static final int STATE_COOLING = 2;
    
    public static final int STATE_NO_AMMO = 3;
    
    public static final int STATE_UNKNOWN = 4;
    





    public static final int STATE_WAIT_LOCK = 5;

    
    public static String stateLabel(int state) {
        return switch (state) {
            case STATE_READY -> "就绪";
            case STATE_RELOADING -> "装填中";
            case STATE_COOLING -> "冷却";
            case STATE_NO_AMMO -> "无弹";
            case STATE_WAIT_LOCK -> "待锁定";
            default -> "未知";
        };
    }

    





    public static String aggregateText(int weaponCount, int readyCount, int noAmmoCount,
                                       int reloadingCount, int coolingCount) {
        if (weaponCount <= 0) {
            return "无武器";
        }
        int ready = Math.max(0, Math.min(readyCount, weaponCount));
        if (ready >= weaponCount) {
            return "就绪 " + ready + "/" + weaponCount;
        }
        if (noAmmoCount > 0) {
            return "无弹";
        }
        if (reloadingCount > 0 || coolingCount > 0) {
            return "装填中";
        }
        
        if (ready <= 0) {
            return "未知";
        }
        return "就绪 " + ready + "/" + weaponCount;
    }

    



    public static String cooldownText(long cooldownMs) {
        if (cooldownMs <= 0L) {
            return "";
        }
        return String.format(java.util.Locale.ROOT, "%.1fs", cooldownMs / 1000.0);
    }

    



    public static String distanceText(double meters) {
        if (!Double.isFinite(meters) || meters < 0.0) {
            return "--";
        }
        if (meters < 1000.0) {
            return Math.round(meters) + " m";
        }
        return String.format(java.util.Locale.ROOT, "%.2f km", meters / 1000.0);
    }

    











    public static int decideState(Integer ammo, Boolean hasPayload,
                                  long taovCooldownMs, long ownCooldownMs) {
        if (ammo != null && ammo <= 0) {
            return STATE_NO_AMMO;   
        }
        boolean ammoKnownPositive = ammo != null && ammo > 0;
        boolean payloadKnown = hasPayload != null;
        if (ammoKnownPositive || (payloadKnown && hasPayload)) {
            if (payloadKnown && !hasPayload) {
                return STATE_RELOADING;   
            }
            if (taovCooldownMs > 0L) {
                return STATE_RELOADING;
            }
            if (ownCooldownMs > 0L) {
                return STATE_COOLING;
            }
            return STATE_READY;
        }
        if (payloadKnown) {
            return STATE_RELOADING;       
        }
        if (taovCooldownMs > 0L) {
            return STATE_RELOADING;
        }
        if (ownCooldownMs > 0L) {
            return STATE_COOLING;
        }
        return STATE_UNKNOWN;
    }

    
    public static long effectiveCooldownMs(long taovCooldownMs, long ownCooldownMs) {
        return Math.max(0L, Math.max(taovCooldownMs, ownCooldownMs));
    }

    
    
    

    
    public static final int DESIGN_W = 2560;
    
    public static final int DESIGN_H = 1432;

    
    public static final int MAX_ROWS = 4;

    
    public static final int ROW_TOP_Y = 865;
    
    public static final int ROW_H = 23;
    
    public static final int ROW_PITCH = 33;

    
    public static final int SYMBOL_X = 430;
    
    public static final int NAME_X = 463;
    
    public static final int STATUS_RIGHT_X = 1140;
    
    public static final int COOLDOWN_X = 1180;

    
    public static int rowY(int index) {
        return ROW_TOP_Y + Math.max(0, index) * ROW_PITCH;
    }

    
    public static final int OVERFLOW_ROW_Y = ROW_TOP_Y + MAX_ROWS * ROW_PITCH;

    




    public static String selfCheck() {
        StringBuilder err = new StringBuilder();
        for (int i = 0; i < MAX_ROWS; i++) {
            int y = rowY(i);
            if (y < 0 || y + ROW_H > DESIGN_H) {
                err.append("武器行").append(i + 1).append(" y=").append(y).append(" 越界；");
            }
        }
        if (OVERFLOW_ROW_Y + ROW_H > DESIGN_H) {
            err.append("武器汇总行 y=").append(OVERFLOW_ROW_Y).append(" 越界；");
        }
        if (SYMBOL_X < 0 || SYMBOL_X + ROW_H > DESIGN_W) {
            err.append("符号列 x=").append(SYMBOL_X).append(" 越界；");
        }
        if (NAME_X <= SYMBOL_X || NAME_X >= STATUS_RIGHT_X) {
            err.append("名称列 x=").append(NAME_X).append(" 与符号/状态列重叠；");
        }
        if (STATUS_RIGHT_X <= NAME_X || STATUS_RIGHT_X > DESIGN_W) {
            err.append("状态右边界 x=").append(STATUS_RIGHT_X).append(" 非法；");
        }
        if (COOLDOWN_X <= STATUS_RIGHT_X || COOLDOWN_X >= DESIGN_W) {
            err.append("冷却列 x=").append(COOLDOWN_X).append(" 非法；");
        }
        return err.length() == 0 ? null : err.toString();
    }

    
    
    
    
    
    
    
    

    
    public static final double NOSE_MIN_LENGTH = 1.0e-6;

    





    public static boolean noseVectorUsable(double x, double y, double z) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            return false;
        }
        final double len = Math.sqrt(x * x + y * y + z * z);
        return Double.isFinite(len) && len > NOSE_MIN_LENGTH;
    }

    




    public static double[] normalizeNoseVector(double x, double y, double z) {
        if (!noseVectorUsable(x, y, z)) {
            return null;
        }
        final double len = Math.sqrt(x * x + y * y + z * z);
        return new double[]{x / len, y / len, z / len};
    }

    
    
    
    
    
    
    
    

    






    public static double rightAlignedLeftX(double rightX, double textWidthDesign) {
        if (!Double.isFinite(rightX) || !Double.isFinite(textWidthDesign)) {
            return rightX;
        }
        return rightX - Math.max(0.0, textWidthDesign);
    }

    




    public static double keepAspectScale(double physicalWidth, double physicalHeight,
                                         double guiScale) {
        if (!Double.isFinite(physicalWidth) || !Double.isFinite(physicalHeight)
                || !Double.isFinite(guiScale)
                || physicalWidth <= 0.0 || physicalHeight <= 0.0 || guiScale <= 0.0) {
            return Double.NaN;
        }
        return Math.min(physicalWidth / DESIGN_W, physicalHeight / DESIGN_H) / guiScale;
    }

    




    public static double keepAspectOffsetX(double physicalWidth, double physicalHeight,
                                           double guiScale) {
        final double s = keepAspectScale(physicalWidth, physicalHeight, guiScale);
        if (!Double.isFinite(s)) {
            return Double.NaN;
        }
        return (physicalWidth / guiScale - DESIGN_W * s) * 0.5;
    }

    




    public static double designXToGui(double designX, double physicalWidth,
                                      double physicalHeight, double guiScale) {
        final double s = keepAspectScale(physicalWidth, physicalHeight, guiScale);
        final double offX = keepAspectOffsetX(physicalWidth, physicalHeight, guiScale);
        if (!Double.isFinite(designX) || !Double.isFinite(s) || !Double.isFinite(offX)) {
            return Double.NaN;
        }
        return designX * s + offX;
    }

    



    public static double designXToPhysical(double designX, double physicalWidth,
                                           double physicalHeight, double guiScale) {
        final double gui = designXToGui(designX, physicalWidth, physicalHeight, guiScale);
        if (!Double.isFinite(gui) || !Double.isFinite(guiScale)) {
            return Double.NaN;
        }
        return gui * guiScale;
    }
}
