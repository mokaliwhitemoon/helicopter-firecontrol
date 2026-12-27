package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.client.ponder.FireControlPonderPlugin;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;







@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {

    private ClientSetup() {
    }

    






    private static final boolean ENABLE_ACS_CAMERA = false;

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        
        event.enqueueWork(() -> {
            PonderIndex.addPlugin(new FireControlPonderPlugin());
            HelicopterFireControl.LOGGER.info("[直升机火控] Ponder 插件已注册（物品栏悬停按 W 看说明）");
        });

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        if (ENABLE_ACS_CAMERA && net.neoforged.fml.ModList.get().isLoaded("aero_cam_sync")) {
            AcsBridge.init();
        } else if (!ENABLE_ACS_CAMERA) {
            HelicopterFireControl.LOGGER.info(
                    "[火控] 镜头链路：ACS 集成已关闭（2026-12-04 试验）"
                            + " → 使用原版第三人称 + Sable 水平锁定；G 键镜头模式暂不生效");
        } else {
            HelicopterFireControl.LOGGER.warn(
                    "[火控] 未安装 Aeronautics Camera Sync（ACS），"
                            + "第三人称镜头将退回 Sable 原版行为（G 键无效）");
        }

        
        
        
        
        
        logCameraMods();

        
        com.helicopter.firecontrol.client.DrivingKeyGuard.selfCheck();
    }

    





    private static void logCameraMods() {
        var list = net.neoforged.fml.ModList.get();
        String acs = describe(list, "aero_cam_sync");
        String sable = describe(list, "sable");
        String aero = describe(list, "aeronautics_bundled");
        HelicopterFireControl.LOGGER.info(
                "[火控] 镜头链路 mod 状态：ACS={} | Sable={} | Aeronautics={}",
                acs, sable, aero);
    }

    







    private static String describe(net.neoforged.fml.ModList list, String modId) {
        return list.getModContainerById(modId).isPresent() ? "已加载" : "未安装";
    }

    










    @SubscribeEvent
    public static void onLoggingOut(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        
        HelicopterSoundController.stopAll();
        ClientFlightStatus.clear();
        ClientAcousticState.clear();
        ClientBindingState.clear();
        
        
        ClientInputHandler.resetAll();
        
        
        
        com.helicopter.firecontrol.runtime.NeoForgeThrustSink.resetGyroCache();
        com.helicopter.firecontrol.runtime.ControllerSignalReader.reset();

        
        
        
        
        ClientPilotState.clear();
        
        BindingHighlightRenderer.resetCache();
    }
}
