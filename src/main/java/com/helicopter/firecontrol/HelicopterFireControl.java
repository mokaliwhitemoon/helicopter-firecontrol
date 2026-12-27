package com.helicopter.firecontrol;

import com.helicopter.firecontrol.client.FlightHudOverlay;
import com.helicopter.firecontrol.network.NetworkRegistry;
import com.helicopter.firecontrol.registry.BlockEntityRegistry;
import com.helicopter.firecontrol.registry.BlockRegistry;
import com.helicopter.firecontrol.registry.CreativeTabRegistry;
import com.helicopter.firecontrol.registry.ItemRegistry;
import com.helicopter.firecontrol.registry.SoundRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
















@Mod(HelicopterFireControl.MOD_ID)
public class HelicopterFireControl {
    public static final String MOD_ID = "helicopter_firecontrol";
    public static final Logger LOGGER = LoggerFactory.getLogger("HelicopterFireControl");

    public HelicopterFireControl(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("[直升机火控] 初始化中...");

        
        BlockRegistry.register(modEventBus);
        
        BlockEntityRegistry.register(modEventBus);
        
        ItemRegistry.register(modEventBus);
        
        CreativeTabRegistry.register(modEventBus);
        
        
        
        
        
        SoundRegistry.register(modEventBus);

        
        
        
        
        
        

        
        
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(FlightHudOverlay::onRegisterGuiLayers);
        }

        LOGGER.info("[直升机火控] 初始化完成（方块/方块实体/物品/创造栏/网络包/HUD 已注册）");
    }
}
