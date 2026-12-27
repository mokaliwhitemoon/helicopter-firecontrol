package com.helicopter.firecontrol.registry;

import com.helicopter.firecontrol.HelicopterFireControl;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;







public final class SoundRegistry {

    private SoundRegistry() {
    }

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, HelicopterFireControl.MOD_ID);

    
    public static final DeferredHolder<SoundEvent, SoundEvent> HELI_ROTOR_LOOP =
            register("heli_rotor_loop");

    
    public static final DeferredHolder<SoundEvent, SoundEvent> HELI_TAIL_LOOP =
            register("heli_tail_loop");

    
    public static final DeferredHolder<SoundEvent, SoundEvent> HELI_ENGINE_IDLE_LOOP =
            register("heli_engine_idle_loop");

    
    public static final DeferredHolder<SoundEvent, SoundEvent> HELI_ENGINE_LOW_LOOP =
            register("heli_engine_low_loop");

    
    public static final DeferredHolder<SoundEvent, SoundEvent> HELI_ENGINE_FULL_LOOP =
            register("heli_engine_full_loop");

    
    public static final DeferredHolder<SoundEvent, SoundEvent> HELI_ROTOR_EXT_LOOP =
            register("heli_rotor_ext_loop");

    
    public static final DeferredHolder<SoundEvent, SoundEvent> HELI_ENGINE_EXT_IDLE_LOOP =
            register("heli_engine_ext_idle_loop");

    
    public static final DeferredHolder<SoundEvent, SoundEvent> HELI_ENGINE_EXT_LOW_LOOP =
            register("heli_engine_ext_low_loop");

    
    public static final DeferredHolder<SoundEvent, SoundEvent> HELI_ENGINE_EXT_FULL_LOOP =
            register("heli_engine_ext_full_loop");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                HelicopterFireControl.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void register(IEventBus bus) {
        SOUND_EVENTS.register(bus);
    }
}
