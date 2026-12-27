package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.control.CameraMode;
import com.helicopter.firecontrol.network.FlightInputPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
























@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID, value = Dist.CLIENT)
public final class ClientInputHandler {

    private ClientInputHandler() {
    }

    
    private static float pendingScroll = 0.0f;

    
    private static boolean pendingToggle = false;

    
    private static boolean lastToggleDown = false;

    
    private static boolean lastLimitDown = false;

    
    private static boolean lastTiltPresetDown = false;
    
    private static boolean lastCameraModeDown = false;

    
    private static boolean yawSwapLogged = false;

    
    private static boolean loggedWorldLookFallback = false;


    










    private static void releaseDriving(String reason) {
        try {
            Minecraft mc = Minecraft.getInstance();
            ClientPilotState.setMyController(null);
            if (mc.player != null) {
                mc.player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                                "§7[火控] 已停止驾驶（" + reason + "）"), true);
            }
            com.helicopter.firecontrol.HelicopterFireControl.LOGGER.info(
                    "[火控] 客户端释放驾驶：{}", reason);
        } catch (Throwable ignored) {
            
        }
    }

    



    private static boolean suppressFlightInput = false;

    public static void setSuppressFlightInput(boolean value) {
        suppressFlightInput = value;
    }

    

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (!ClientPilotState.amDriving()) {
            return;
        }
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        pendingScroll = 0.0f;
    }

    

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();

        
        if (!yawSwapLogged) {
            yawSwapLogged = true;
            HelicopterFireControl.LOGGER.info(
                    "[输入] Q/E 方向=已对调（Q=左转 / E=右转；键位不变，施力方向取反，"
                            + "实际取反点在 FlightController.setYawInput）");
        }

        LocalPlayer player = mc.player;

        if (player == null || mc.level == null) {
            resetState();
            return;
        }

        
        BlockPos activeController = ClientPilotState.myController();
        if (activeController == null) {
            resetState();
            return;
        }

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        if (!player.isPassenger()) {
            releaseDriving("未乘坐载具");
            resetState();
            return;
        }

        
        if (!(mc.level.getBlockEntity(activeController) instanceof FireControlBlockEntity)) {
            ClientPilotState.setMyController(null);
            resetState();
            return;
        }

        

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        Vec3 look;
        var mainCamera = mc.gameRenderer == null ? null : mc.gameRenderer.getMainCamera();
        org.joml.Vector3f camLook = (mainCamera != null && mainCamera.isInitialized())
                ? mainCamera.getLookVector() : null;
        double clx = camLook == null ? 0.0 : (double) camLook.x;
        double cly = camLook == null ? 0.0 : (double) camLook.y;
        double clz = camLook == null ? 0.0 : (double) camLook.z;
        double clen = Math.sqrt(clx * clx + cly * cly + clz * clz);
        if (Double.isFinite(clen) && clen > 1.0e-9) {
            look = new Vec3(clx / clen, cly / clen, clz / clen);
        } else {
            look = player.getLookAngle();
            if (!loggedWorldLookFallback) {
                loggedWorldLookFallback = true;
                HelicopterFireControl.LOGGER.warn(
                        "[头瞄] 主相机视线不可用（gameRenderer={} camera={}），"
                                + "回退 player.getLookAngle() —— 该向量可能带机身四元数，"
                                + "世界系未被定死；本条只报一次",
                        mc.gameRenderer == null ? "null" : "ok",
                        mainCamera == null ? "null" : ("initialized=" + mainCamera.isInitialized()));
            }
        }

        boolean freeLook = KeyBindings.FREE_LOOK.isDown();

        
        boolean toggleDown = KeyBindings.TOGGLE_MODE.isDown();
        if (toggleDown && !lastToggleDown) {
            pendingToggle = true;
            
            
            if (!freeLook) {
                int curMode = ClientFlightStatus.getMode();
                
                com.helicopter.firecontrol.control.ControlMode cur =
                        com.helicopter.firecontrol.control.ControlMode.values()[
                                Math.max(0, Math.min(com.helicopter.firecontrol.control.ControlMode.values().length - 1, curMode))];
                String next = cur.toggle().label();
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal("§b[火控] " + next), true);
            }
        }
        lastToggleDown = toggleDown;

        boolean limitDown = KeyBindings.LIMIT_OVERRIDE.isDown();
        boolean limitEdge = limitDown && !lastLimitDown;
        lastLimitDown = limitDown;

        
        
        boolean tiltPresetDown = KeyBindings.TILT_PRESET.isDown();
        boolean tiltPresetEdge = tiltPresetDown && !lastTiltPresetDown;
        lastTiltPresetDown = tiltPresetDown;

        
        
        
        
        boolean camDown = KeyBindings.CAMERA_MODE.isDown();
        if (camDown && !lastCameraModeDown) {
            CameraMode mode = CameraModeState.cycle();
            
            
            if (AcsBridge.active()) {
                AcsBridge.onModeChanged();
            }
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(
                            "§b[火控] 镜头：§f" + mode.label()
                                    + (AcsBridge.active() ? "" : " §7（需装 ACS）")),
                    true);
        }
        lastCameraModeDown = camDown;

        
        
        
        boolean blocked = suppressFlightInput || mc.screen != null;

        float verticalInput = 0.0f;
        float lateralInput = 0.0f;
        float forwardInput = 0.0f;
        float yawInput = 0.0f;
        float thrustDelta = 0.0f;

        
        
        
        FireControlBlockEntity fce = mc.level.getBlockEntity(activeController)
                instanceof FireControlBlockEntity f ? f : null;
        var keys = fce == null ? null : fce.flightKeyConfig();
        boolean[] act = new boolean[com.helicopter.firecontrol.control.FlightKeyConfig.ACTION_COUNT];

        if (!blocked) {
            
            
            
            
            
            
            
            
            
            if (keys != null) {
                for (int i = 0; i < act.length; i++) {
                    act[i] = isActionDown(keys, i);
                }
            }

            
            if (act[com.helicopter.firecontrol.control.FlightKeyConfig.UP]) {
                verticalInput = 1.0f;
            }
            if (act[com.helicopter.firecontrol.control.FlightKeyConfig.DOWN]) {
                verticalInput -= 1.0f;
            }
            
            if (act[com.helicopter.firecontrol.control.FlightKeyConfig.LEFT]) {
                lateralInput = -1.0f;
            }
            if (act[com.helicopter.firecontrol.control.FlightKeyConfig.RIGHT]) {
                lateralInput = 1.0f;
            }
            
            if (act[com.helicopter.firecontrol.control.FlightKeyConfig.FORWARD]) {
                forwardInput = 1.0f;
            }
            if (act[com.helicopter.firecontrol.control.FlightKeyConfig.BACK]) {
                forwardInput = -1.0f;
            }
            
            
            
            
            
            
            
            
            if (act[com.helicopter.firecontrol.control.FlightKeyConfig.YAW_LEFT]) {
                yawInput -= 1.0f;
            }
            if (act[com.helicopter.firecontrol.control.FlightKeyConfig.YAW_RIGHT]) {
                yawInput += 1.0f;
            }
        }

        
        suppressShiftDismount(player, mc);

        
        
        
        
        logInputDiag(blocked, verticalInput, mc, keys, act);
        
        
        logVerticalDiag(keys, act, verticalInput, blocked);

        
        
        
        
        
        
        
        if (!blocked && mc.options != null && mc.options.keyAttack.isDown()) {
            com.helicopter.firecontrol.runtime.PilotingBlockLock.forwardFireIfDriving(player);
        }

        PacketDistributor.sendToServer(new FlightInputPayload(
                activeController,
                (float) look.x, (float) look.y, (float) look.z,
                pendingToggle,
                freeLook,
                limitEdge,
                thrustDelta,
                verticalInput,
                pendingScroll,
                tiltPresetEdge,
                true,
                lateralInput,
                forwardInput,
                yawInput,
                
                
                true,
                
                CameraLevelHandler.isHeadAimCameraAligned()
        ));

        
        pendingToggle = false;
        pendingScroll = 0.0f;
    }

    

    


    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (!ClientPilotState.amDriving()) {
            return;
        }
        if (!KeyBindings.FREE_LOOK.isDown()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        mc.player.input.forwardImpulse = 0.0f;
        mc.player.input.leftImpulse = 0.0f;
        mc.player.input.jumping = false;
        mc.player.input.shiftKeyDown = false;
    }

    

    
    private static int diagCounter = 0;

    
    private static int lastUpDown = -1;
    private static int lastDownDown = -1;
    
    private static long lastVerticalLogMs = 0L;

    














    private static void logInputDiag(boolean blocked, float verticalInput, Minecraft mc,
                                     com.helicopter.firecontrol.control.FlightKeyConfig keys,
                                     boolean[] act) {
        boolean upDown = act != null && act.length > com.helicopter.firecontrol.control.FlightKeyConfig.UP
                && act[com.helicopter.firecontrol.control.FlightKeyConfig.UP];
        boolean downDown = act != null && act.length > com.helicopter.firecontrol.control.FlightKeyConfig.DOWN
                && act[com.helicopter.firecontrol.control.FlightKeyConfig.DOWN];
        
        boolean interesting = blocked || Math.abs(verticalInput) < 1.0e-6
                || upDown || downDown;
        if (!interesting) {
            diagCounter = 0;
            return;
        }
        if ((++diagCounter % 100) != 0) {
            return;   
        }
        String why;
        if (suppressFlightInput) {
            why = "suppressFlightInput=true（界面设置期）";
        } else if (mc.screen != null) {
            why = "mc.screen=" + mc.screen.getClass().getSimpleName() + "（有界面打开）";
        } else {
            
            
            String bind = keys == null ? "无方块实体"
                    : ("上升=" + keys.displayNameOf(com.helicopter.firecontrol.control.FlightKeyConfig.UP)
                    + " 下降=" + keys.displayNameOf(com.helicopter.firecontrol.control.FlightKeyConfig.DOWN));
            why = "未被挡住，读到的 verticalInput=" + verticalInput
                    + "（上升键 down=" + upDown + "，下降键 down=" + downDown
                    + "，" + bind + "）";
        }
        HelicopterFireControl.LOGGER.info(
                "[客户端输入] blocked={} 原因={}", blocked, why);
    }

    
















    private static void logVerticalDiag(com.helicopter.firecontrol.control.FlightKeyConfig keys,
                                        boolean[] act,
                                        float sent,
                                        boolean blocked) {
        int up = act != null && act.length > com.helicopter.firecontrol.control.FlightKeyConfig.UP
                && act[com.helicopter.firecontrol.control.FlightKeyConfig.UP] ? 1 : 0;
        int down = act != null && act.length > com.helicopter.firecontrol.control.FlightKeyConfig.DOWN
                && act[com.helicopter.firecontrol.control.FlightKeyConfig.DOWN] ? 1 : 0;
        boolean pressed = up != 0 || down != 0;
        boolean changed = up != lastUpDown || down != lastDownDown;
        long now = System.currentTimeMillis();
        
        if (!changed && !(pressed && now - lastVerticalLogMs >= 1000L)) {
            return;
        }
        lastUpDown = up;
        lastDownDown = down;
        lastVerticalLogMs = now;

        String upName = keys == null ? "无方块实体"
                : keys.displayNameOf(com.helicopter.firecontrol.control.FlightKeyConfig.UP);
        String downName = keys == null ? "无方块实体"
                : keys.displayNameOf(com.helicopter.firecontrol.control.FlightKeyConfig.DOWN);
        int upKey = keys == null ? -1
                : keys.keyCodeOf(com.helicopter.firecontrol.control.FlightKeyConfig.UP);
        int downKey = keys == null ? -1
                : keys.keyCodeOf(com.helicopter.firecontrol.control.FlightKeyConfig.DOWN);
        HelicopterFireControl.LOGGER.info(
                "[垂直输入] 键={} down={} raw=GLFW({})=>{} | 键={} down={} raw=GLFW({})=>{}"
                        + " 发送={} 挡住={}",
                upName, up == 1, upKey, up,
                downName, down == 1, downKey, down,
                sent, blocked);
    }

    








    private static void suppressShiftDismount(LocalPlayer player, Minecraft mc) {
        if (!ClientPilotState.amDriving()) {
            return;
        }
        if (!player.isPassenger()) {
            return;
        }
        if (mc.screen != null) {
            return;
        }
        if (player.isShiftKeyDown()) {
            player.setShiftKeyDown(false);
        }
    }

    


    









    private static void resetState() {
        pendingScroll = 0.0f;
        pendingToggle = false;
        lastToggleDown = false;
        lastLimitDown = false;
        lastTiltPresetDown = false;
        lastCameraModeDown = false;
        
        lastUpDown = -1;
        lastDownDown = -1;
        lastVerticalLogMs = 0L;
    }

    
    public static void resetAll() {
        resetState();
        lastLimitDown = false;
        lastTiltPresetDown = false;
        lastCameraModeDown = false;
        suppressFlightInput = false;
    }

    

    






    public static String[] currentKeyNames() {
        Minecraft mc = Minecraft.getInstance();
        BlockPos pos = ClientPilotState.myController();
        if (pos != null && mc.level != null
                && mc.level.getBlockEntity(pos) instanceof FireControlBlockEntity fc) {
            return keyNamesOf(fc);
        }
        
        
        
        
        
        
        
        long now = mc.level == null ? 0L : mc.level.getGameTime();
        if (nearCachePos != null && now - nearCacheTick < 40L
                && mc.level != null
                && mc.level.getBlockEntity(nearCachePos) instanceof FireControlBlockEntity fc) {
            return keyNamesOf(fc);
        }
        if (nearCachePos == null && nearCacheTick >= 0L && now - nearCacheTick < 10L) {
            return DEFAULT_KEY_NAMES;
        }
        if (mc.player != null && mc.level != null) {
            BlockPos near = findNearestController(mc, 8);
            nearCacheTick = now;
            if (near != null && mc.level.getBlockEntity(near)
                    instanceof FireControlBlockEntity fc) {
                nearCachePos = near;
                return keyNamesOf(fc);
            }
            nearCachePos = null;
        }
        return DEFAULT_KEY_NAMES;
    }

    
    private static BlockPos nearCachePos = null;
    
    private static long nearCacheTick = -1L;

    private static final String[] DEFAULT_KEY_NAMES =
            new String[]{"↑ 空格", "↓ 左Alt", "W", "S", "A", "D", "Z", "R"};

    
    private static String[] keyNamesOf(FireControlBlockEntity fc) {
        var k = fc.flightKeyConfig();
        return new String[]{
                k.displayNameOf(com.helicopter.firecontrol.control.FlightKeyConfig.UP),
                k.displayNameOf(com.helicopter.firecontrol.control.FlightKeyConfig.DOWN),
                k.displayNameOf(com.helicopter.firecontrol.control.FlightKeyConfig.FORWARD),
                k.displayNameOf(com.helicopter.firecontrol.control.FlightKeyConfig.BACK),
                k.displayNameOf(com.helicopter.firecontrol.control.FlightKeyConfig.LEFT),
                k.displayNameOf(com.helicopter.firecontrol.control.FlightKeyConfig.RIGHT),
                "Q",
                "E"
        };
    }

    
    private static BlockPos findNearestController(Minecraft mc, int radius) {
        BlockPos base = mc.player.blockPosition();
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(
                base.offset(-radius, -radius, -radius),
                base.offset(radius, radius, radius))) {
            if (!mc.level.isLoaded(p)) {
                continue;
            }
            if (mc.level.getBlockEntity(p) instanceof FireControlBlockEntity) {
                double d = p.distSqr(base);
                if (d < bestD) {
                    bestD = d;
                    best = p.immutable();
                }
            }
        }
        return best;
    }

    











    private static boolean isActionDown(com.helicopter.firecontrol.control.FlightKeyConfig keys, int action) {
        var combo = keys.get(action);
        if (!combo.isBound()) {
            return false;
        }
        long window = Minecraft.getInstance().getWindow().getWindow();
        int key = combo.key();
        if (key <= com.helicopter.firecontrol.control.KeyCombo.MOUSE_BASE) {
            
            int button = com.helicopter.firecontrol.control.KeyCombo.MOUSE_BASE - key;
            return org.lwjgl.glfw.GLFW.glfwGetMouseButton(window, button) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
        }
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(window, key);
    }
}
