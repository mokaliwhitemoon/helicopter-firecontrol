package com.helicopter.firecontrol.registry;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.block.FireControlBlock;
import com.helicopter.firecontrol.block.HfcGyroBearingBlock;
import com.helicopter.firecontrol.block.HfcPropellerBearingBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;




public final class BlockRegistry {
    private BlockRegistry() {
    }

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(HelicopterFireControl.MOD_ID);

    




    public static final DeferredBlock<FireControlBlock> FIRE_CONTROL =
            BLOCKS.register("fire_control", () -> new FireControlBlock());

    












    public static final DeferredBlock<HfcPropellerBearingBlock> HFC_PROPELLER_BEARING =
            BLOCKS.register("hfc_propeller_bearing",
                    () -> new HfcPropellerBearingBlock(
                            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                                    .strength(3.0f, 6.0f)
                                    .noOcclusion()));

    





    public static final DeferredBlock<HfcGyroBearingBlock> HFC_GYRO_BEARING =
            BLOCKS.register("hfc_gyro_bearing",
                    () -> new HfcGyroBearingBlock(
                            net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                                    .strength(3.0f, 6.0f)
                                    .noOcclusion()));

    






    public static final DeferredBlock<com.helicopter.firecontrol.block.NoseControlBlock> NOSE_CONTROL =
            BLOCKS.register("nose_control",
                    () -> new com.helicopter.firecontrol.block.NoseControlBlock());

    







    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
