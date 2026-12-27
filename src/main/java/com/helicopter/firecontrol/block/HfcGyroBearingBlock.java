package com.helicopter.firecontrol.block;

import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.gyroscopic_propeller_bearing.GyroscopicPropellerBearingBlock;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.gyroscopic_propeller_bearing.GyroscopicPropellerBearingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;












public class HfcGyroBearingBlock extends GyroscopicPropellerBearingBlock {

    public HfcGyroBearingBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HfcGyroBearingBlockEntity(pos, state);
    }

    
    public static Class<GyroscopicPropellerBearingBlockEntity> beClass() {
        return GyroscopicPropellerBearingBlockEntity.class;
    }
}
