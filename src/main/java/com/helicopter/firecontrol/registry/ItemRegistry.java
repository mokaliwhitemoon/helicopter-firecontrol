package com.helicopter.firecontrol.registry;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;






public final class ItemRegistry {
    private ItemRegistry() {
    }

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(HelicopterFireControl.MOD_ID);

    
    public static final DeferredItem<BlockItem> FIRE_CONTROL =
            ITEMS.registerSimpleBlockItem("fire_control", BlockRegistry.FIRE_CONTROL);

    



    public static final DeferredItem<BlockItem> NOSE_CONTROL =
            ITEMS.registerSimpleBlockItem("nose_control", BlockRegistry.NOSE_CONTROL);

    



    public static final DeferredItem<BlockItem> HFC_PROPELLER_BEARING =
            ITEMS.registerSimpleBlockItem("hfc_propeller_bearing",
                    BlockRegistry.HFC_PROPELLER_BEARING);

    



    public static final DeferredItem<BlockItem> HFC_GYRO_BEARING =
            ITEMS.registerSimpleBlockItem("hfc_gyro_bearing",
                    BlockRegistry.HFC_GYRO_BEARING);

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
