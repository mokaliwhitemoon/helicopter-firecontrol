package com.helicopter.firecontrol.runtime;

import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;






















public final class RemoteItemHelper {

    private RemoteItemHelper() {
    }

    
    private static Boolean dbwPresent = null;

    
    public static boolean hasDriveByWire() {
        if (dbwPresent == null) {
            try {
                dbwPresent = ModList.get().isLoaded("drivebywire");
            } catch (Throwable t) {
                dbwPresent = Boolean.FALSE;
            }
        }
        return dbwPresent;
    }

    





    public static boolean isBinder(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        
        try {
            if (stack.is(com.simibubi.create.AllItems.WRENCH.get())) {
                return true;
            }
        } catch (Throwable ignored) {
            
        }
        
        return isRemoteController(stack);
    }

    


    public static boolean isRemoteController(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        String path;
        try {
            
            
            var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (key == null) {
                return false;
            }
            path = key.getPath();
        } catch (Throwable t) {
            return false;
        }
        if (path == null || path.isEmpty()) {
            return false;
        }
        
        return path.contains("linked_controller");
    }
}
