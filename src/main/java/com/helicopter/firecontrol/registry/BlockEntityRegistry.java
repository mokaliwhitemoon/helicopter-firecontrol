package com.helicopter.firecontrol.registry;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.block.HfcGyroBearingBlockEntity;
import com.helicopter.firecontrol.block.HfcPropellerBearingBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;




public final class BlockEntityRegistry {
    private BlockEntityRegistry() {
    }

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, HelicopterFireControl.MOD_ID);

    




    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireControlBlockEntity>> FIRE_CONTROL =
            BLOCK_ENTITIES.register("fire_control", () ->
                    BlockEntityType.Builder
                            .<FireControlBlockEntity>of(FireControlBlockEntity::new,
                                    BlockRegistry.FIRE_CONTROL.get())
                            .build(null));

    






    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HfcPropellerBearingBlockEntity>>
            HFC_PROPELLER_BEARING =
            BLOCK_ENTITIES.register("hfc_propeller_bearing", () ->
                    BlockEntityType.Builder
                            .<HfcPropellerBearingBlockEntity>of(HfcPropellerBearingBlockEntity::new,
                                    BlockRegistry.HFC_PROPELLER_BEARING.get())
                            .build(null));

    


    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HfcGyroBearingBlockEntity>>
            HFC_GYRO_BEARING =
            BLOCK_ENTITIES.register("hfc_gyro_bearing", () ->
                    BlockEntityType.Builder
                            .<HfcGyroBearingBlockEntity>of(HfcGyroBearingBlockEntity::new,
                                    BlockRegistry.HFC_GYRO_BEARING.get())
                            .build(null));

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
