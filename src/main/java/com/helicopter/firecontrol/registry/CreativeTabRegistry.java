package com.helicopter.firecontrol.registry;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;






public final class CreativeTabRegistry {
    private CreativeTabRegistry() {
    }

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HelicopterFireControl.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FIRE_CONTROL_TAB =
            TABS.register("fire_control", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.helicopter_firecontrol.fire_control"))
                    .icon(() -> new ItemStack(ItemRegistry.FIRE_CONTROL.get()))
                    .displayItems((params, output) -> {
                        output.accept(ItemRegistry.FIRE_CONTROL.get());
                        
                        
                        
                        
                        output.accept(ItemRegistry.HFC_GYRO_BEARING.get());
                        output.accept(ItemRegistry.HFC_PROPELLER_BEARING.get());
                    })
                    .build());

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
