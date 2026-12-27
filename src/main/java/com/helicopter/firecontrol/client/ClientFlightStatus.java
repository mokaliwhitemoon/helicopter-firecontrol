package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.network.FlightStatusPayload;














public final class ClientFlightStatus {

    private ClientFlightStatus() {
    }

    





    private static volatile boolean received = false;
    private static volatile boolean active = false;
    private static volatile int mode = 0;
    private static volatile int totalBindings = 0;
    private static volatile int activeThrusters = 0;
    private static volatile boolean freeLook = false;
    private static volatile boolean limitOverride = false;
    
    private static volatile int balanceStatus = 0;
    
    private static volatile int balancePercent = 0;
    
    private static volatile String balanceHint = "";

    








    private static volatile net.minecraft.core.BlockPos currentController = null;

    
    public static void setCurrentController(net.minecraft.core.BlockPos pos) {
        currentController = pos;
    }

    
    public static net.minecraft.core.BlockPos getCurrentController() {
        return currentController;
    }

    
    private static volatile int collectivePercent = 0;
    
    private static volatile int holdCollectivePercent = 0;
    
    private static volatile int powerPercent = 0;
    
    private static volatile int rpmPercent = 0;
    
    private static volatile int leverPercent = 0;
    
    private static volatile int leverRatePerSec = 0;

    
    private static volatile boolean altitudeLocked = false;

    

    
    private static volatile int weaponCount = 0;
    
    private static volatile String[] weaponNames = new String[0];
    
    private static volatile int[] weaponStates = new int[0];
    
    private static volatile int[] weaponCooldownMs = new int[0];
    
    private static volatile int weaponReadyCount = 0;
    
    private static volatile int weaponMaxCooldownMs = 0;
    
    private static volatile String weaponStatusText = "";
    
    private static volatile boolean hasMachineGun = false;
    
    private static volatile boolean hasRocket = false;

    

    
    private static volatile int directorCount = 0;
    
    private static volatile boolean directorLocked = false;
    



    private static volatile boolean directorTargetValid = false;
    
    private static volatile boolean directorHasDirector = false;
    
    private static volatile int directorQualityPercent = -1;
    
    private static volatile int directorDistanceM = -1;
    
    private static volatile double directorTargetX = Double.NaN;
    private static volatile double directorTargetY = Double.NaN;
    private static volatile double directorTargetZ = Double.NaN;

    
    
    
    
    
    
    
    

    
    private static volatile double noseX = Double.NaN;
    
    private static volatile double noseY = Double.NaN;
    
    private static volatile double noseZ = Double.NaN;

    
    public static void accept(FlightStatusPayload payload) {
        
        
        
        
        
        
        net.minecraft.core.BlockPos from = payload.controllerPos();
        if (!payload.active()) {
            
            if (from != null && currentController != null && !from.equals(currentController)) {
                return;   
            }
        } else if (from != null) {
            
            currentController = from;
        }

        received = true;
        active = payload.active();
        mode = payload.mode();
        totalBindings = payload.totalBindings();
        activeThrusters = payload.activeThrusters();
        freeLook = payload.freeLook();
        limitOverride = payload.limitOverride();
        balanceStatus = payload.balanceStatus();
        balancePercent = payload.balancePercent();
        balanceHint = payload.balanceHint() == null ? "" : payload.balanceHint();
        collectivePercent = payload.collectivePercent();
        holdCollectivePercent = payload.holdCollectivePercent();
        powerPercent = payload.powerPercent();
        rpmPercent = payload.rpmPercent();
        leverPercent = payload.leverPercent();
        leverRatePerSec = payload.leverRatePerSec();
        altitudeLocked = payload.altitudeLocked();
        
        weaponCount = Math.max(0, payload.weaponCount());
        weaponNames = payload.weaponNames() == null
                ? new String[0] : payload.weaponNames().clone();
        weaponStates = payload.weaponStates() == null
                ? new int[0] : payload.weaponStates().clone();
        weaponCooldownMs = payload.weaponCooldownMs() == null
                ? new int[0] : payload.weaponCooldownMs().clone();
        weaponReadyCount = Math.max(0, payload.weaponReadyCount());
        weaponMaxCooldownMs = Math.max(0, payload.weaponMaxCooldownMs());
        weaponStatusText = payload.weaponStatusText() == null ? "" : payload.weaponStatusText();
        hasMachineGun = payload.hasMachineGun();
        hasRocket = payload.hasRocket();
        
        directorCount = Math.max(0, payload.directorCount());
        directorLocked = payload.directorLocked();
        directorTargetValid = payload.directorTargetValid();
        directorHasDirector = payload.directorHasDirector();
        directorQualityPercent = payload.directorQualityPercent();
        directorDistanceM = payload.directorDistanceM();
        directorTargetX = payload.directorTargetX();
        directorTargetY = payload.directorTargetY();
        directorTargetZ = payload.directorTargetZ();
        
        noseX = payload.noseX();
        noseY = payload.noseY();
        noseZ = payload.noseZ();
    }

    




    public static void clear() {
        received = false;
        active = false;
        mode = 0;
        totalBindings = 0;
        activeThrusters = 0;
        freeLook = false;
        limitOverride = false;
        balanceStatus = 0;
        balancePercent = 0;
        balanceHint = "";
        collectivePercent = 0;
        holdCollectivePercent = 0;
        powerPercent = 0;
        rpmPercent = 0;
        leverPercent = 0;
        leverRatePerSec = 0;
        altitudeLocked = false;
        
        weaponCount = 0;
        weaponNames = new String[0];
        weaponStates = new int[0];
        weaponCooldownMs = new int[0];
        weaponReadyCount = 0;
        weaponMaxCooldownMs = 0;
        weaponStatusText = "";
        hasMachineGun = false;
        hasRocket = false;
        
        directorCount = 0;
        directorLocked = false;
        directorTargetValid = false;
        directorHasDirector = false;
        directorQualityPercent = -1;
        directorDistanceM = -1;
        directorTargetX = Double.NaN;
        directorTargetY = Double.NaN;
        directorTargetZ = Double.NaN;
        
        
        noseX = Double.NaN;
        noseY = Double.NaN;
        noseZ = Double.NaN;
        
        
        
        currentController = null;
    }

    
    public static boolean hasReceived() {
        return received;
    }

    
    public static boolean isActive() {
        return received && active;
    }

    
    public static int getMode() {
        return mode;
    }

    
    public static int getTotalBindings() {
        return totalBindings;
    }

    
    public static int getActiveThrusters() {
        return activeThrusters;
    }

    
    public static boolean isFreeLook() {
        return freeLook;
    }

    
    public static boolean isLimitOverride() {
        return limitOverride;
    }

    
    public static int getBalanceStatus() {
        return balanceStatus;
    }

    
    public static int getBalancePercent() {
        return balancePercent;
    }

    
    public static String getBalanceHint() {
        return balanceHint;
    }

    
    public static boolean balanceNeedsAttention() {
        return balanceStatus == 2 || balanceStatus == 3;
    }

    
    public static int getCollectivePercent() {
        return collectivePercent;
    }

    





    public static int getHoldCollectivePercent() {
        return holdCollectivePercent;
    }

    
    public static int getRpmPercent() {
        return rpmPercent;
    }

    



    public static int getPowerPercent() {
        return powerPercent;
    }

    







    public static int getLeverPercent() {
        return leverPercent;
    }

    






    public static int getLeverRatePerSec() {
        return leverRatePerSec;
    }

    
    public static boolean isAltitudeLocked() {
        return altitudeLocked;
    }

    

    
    public static int getWeaponCount() {
        return weaponCount;
    }

    
    public static int getWeaponRowCount() {
        return Math.min(weaponCount,
                Math.min(weaponNames.length, Math.min(weaponStates.length, weaponCooldownMs.length)));
    }

    
    public static String getWeaponName(int index) {
        if (index < 0 || index >= weaponNames.length || weaponNames[index] == null) {
            return "武器";
        }
        return weaponNames[index];
    }

    
    public static int getWeaponState(int index) {
        if (index < 0 || index >= weaponStates.length) {
            return com.helicopter.firecontrol.control.WeaponHudStatus.STATE_UNKNOWN;
        }
        return weaponStates[index];
    }

    
    public static int getWeaponCooldownMs(int index) {
        if (index < 0 || index >= weaponCooldownMs.length) {
            return 0;
        }
        return Math.max(0, weaponCooldownMs[index]);
    }

    
    public static int getWeaponReadyCount() {
        return weaponReadyCount;
    }

    
    public static int getWeaponMaxCooldownMs() {
        return weaponMaxCooldownMs;
    }

    
    public static String getWeaponStatusText() {
        return weaponStatusText;
    }

    
    public static boolean hasMachineGun() {
        return hasMachineGun;
    }

    
    public static boolean hasRocket() {
        return hasRocket;
    }

    

    
    public static int getDirectorCount() {
        return directorCount;
    }

    
    public static boolean isDirectorLocked() {
        return directorLocked;
    }

    





    public static boolean isDirectorTargetValid() {
        return directorTargetValid;
    }

    
    public static boolean hasDirectorDetected() {
        return directorHasDirector;
    }

    



    public static double getDirectorQuality() {
        if (directorQualityPercent < 0) {
            return Double.NaN;
        }
        return Math.min(100, directorQualityPercent) / 100.0;
    }

    
    public static double getDirectorDistanceM() {
        if (directorDistanceM < 0) {
            return Double.NaN;
        }
        return directorDistanceM;
    }

    



    public static boolean isDirectorKnown() {
        return directorQualityPercent >= 0 || directorDistanceM >= 0;
    }

    
    public static boolean hasDirectorTarget() {
        return directorLocked
                && Double.isFinite(directorTargetX)
                && Double.isFinite(directorTargetY)
                && Double.isFinite(directorTargetZ);
    }

    
    public static double getDirectorTargetX() {
        return directorTargetX;
    }

    
    public static double getDirectorTargetY() {
        return directorTargetY;
    }

    
    public static double getDirectorTargetZ() {
        return directorTargetZ;
    }

    

    



    public static double getNoseX() {
        return noseX;
    }

    
    public static double getNoseY() {
        return noseY;
    }

    
    public static double getNoseZ() {
        return noseZ;
    }

    




    public static int verticalTrend() {
        int diff = collectivePercent - holdCollectivePercent;
        if (diff > 3) {
            return 1;
        }
        if (diff < -3) {
            return -1;
        }
        return 0;
    }
}
