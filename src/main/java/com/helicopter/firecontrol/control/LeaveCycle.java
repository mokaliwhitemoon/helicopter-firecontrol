package com.helicopter.firecontrol.control;
























public final class LeaveCycle {

    
    private boolean clearedThisCycle = false;

    
    private boolean inCycle = false;

    
    private int attempts = 0;

    




    public boolean shouldAttemptCleanup() {
        return !clearedThisCycle;
    }

    
    public void recordAttempt() {
        attempts++;
    }

    





    public boolean recordResult(boolean verifiedZero) {
        if (verifiedZero) {
            clearedThisCycle = true;
            return true;    
        }
        return false;       
    }

    
    public void enterCycle() {
        if (!inCycle) {
            inCycle = true;
            clearedThisCycle = false;
            attempts = 0;
        }
    }

    
    public void enterSubLevel() {
        inCycle = false;
        clearedThisCycle = false;
        attempts = 0;
    }

    
    public boolean isCleared() {
        return clearedThisCycle;
    }

    
    public int attemptCount() {
        return attempts;
    }

    
    public boolean isDone() {
        return clearedThisCycle;
    }
}
