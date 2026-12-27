package com.helicopter.firecontrol.binding;






















public enum BindingSlot {

    
    THRUSTER("推力器"),
    
    SEAT("驾驶座"),
    
    NOSE("机头基准"),
    



    WEAPON("武器"),
    





    DIRECTOR("导演机"),
    
    UNKNOWN("未知");

    private final String display;

    BindingSlot(String display) {
        this.display = display;
    }

    
    public String displayName() {
        return display;
    }
}
