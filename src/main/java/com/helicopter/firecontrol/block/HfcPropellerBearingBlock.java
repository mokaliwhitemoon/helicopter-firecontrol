package com.helicopter.firecontrol.block;

import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.propeller_bearing.PropellerBearingBlock;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.propeller_bearing.PropellerBearingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

































public class HfcPropellerBearingBlock extends PropellerBearingBlock {

    public HfcPropellerBearingBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HfcPropellerBearingBlockEntity(pos, state);
    }

    
    public static Class<PropellerBearingBlockEntity> beClass() {
        return PropellerBearingBlockEntity.class;
    }
}
