package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;














@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID, value = Dist.CLIENT)
public final class KeyBindings {

    private KeyBindings() {
    }

    
    public static final KeyMapping TOGGLE_MODE = new KeyMapping(
            "key.helicopter_firecontrol.toggle_mode",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.categories.helicopter_firecontrol"
    );

    
    public static final KeyMapping FREE_LOOK = new KeyMapping(
            "key.helicopter_firecontrol.free_look",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "key.categories.helicopter_firecontrol"
    );

    
    public static final KeyMapping LIMIT_OVERRIDE = new KeyMapping(
            "key.helicopter_firecontrol.limit_override",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            "key.categories.helicopter_firecontrol"
    );

    





















    public static final KeyMapping TILT_PRESET = new KeyMapping(
            "key.helicopter_firecontrol.tilt_preset",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.helicopter_firecontrol"
    );

    






    public static final KeyMapping YAW_LEFT = new KeyMapping(
            "key.helicopter_firecontrol.yaw_left",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Q,
            "key.categories.helicopter_firecontrol"
    );

    
    public static final KeyMapping YAW_RIGHT = new KeyMapping(
            "key.helicopter_firecontrol.yaw_right",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_E,
            "key.categories.helicopter_firecontrol"
    );

    
















    public static final KeyMapping CAMERA_MODE = new KeyMapping(
            "key.helicopter_firecontrol.camera_mode",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.helicopter_firecontrol"
    );

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_MODE);
        event.register(FREE_LOOK);
        event.register(LIMIT_OVERRIDE);
        event.register(TILT_PRESET);
        event.register(YAW_LEFT);
        event.register(YAW_RIGHT);
        event.register(CAMERA_MODE);
        HelicopterFireControl.LOGGER.info("[直升机火控] 按键已注册（7 个）");
    }
}
