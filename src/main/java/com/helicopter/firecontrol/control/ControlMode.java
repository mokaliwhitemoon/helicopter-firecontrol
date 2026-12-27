package com.helicopter.firecontrol.control;

















public enum ControlMode {
    
    POINTER,
    
    KEYBOARD,
    



    WT_AUTO;

    public ControlMode toggle() {
        
        
        return this == POINTER ? KEYBOARD : POINTER;
    }

    
    public boolean isHeadAimOn() {
        return this == POINTER;
    }

    
    public String label() {
        return isHeadAimOn() ? "头瞄：开" : "头瞄：关";
    }

    
    public static ControlMode normalize(ControlMode m) {
        return m == WT_AUTO ? POINTER : (m == null ? POINTER : m);
    }
}
