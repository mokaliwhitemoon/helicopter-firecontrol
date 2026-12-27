package com.helicopter.firecontrol.mixin;

import com.helicopter.firecontrol.runtime.SableStructureShield;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;





@Mixin(Level.class)
public abstract class LevelStructureShieldMixin {

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z",
            at = @At("HEAD"), cancellable = true)
    private void hfc$shieldSetBlock(BlockPos pos, BlockState state, int flags,
                                    CallbackInfoReturnable<Boolean> cir) {
        Level level = (Level) (Object) this;
        if (SableStructureShield.shouldCancelSetBlock(level, pos, state)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z",
            at = @At("HEAD"), cancellable = true)
    private void hfc$shieldDestroyBlock(BlockPos pos, boolean drop, Entity entity, int recursion,
                                        CallbackInfoReturnable<Boolean> cir) {
        Level level = (Level) (Object) this;
        if (SableStructureShield.shouldCancelRemoval(level, pos)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "removeBlock(Lnet/minecraft/core/BlockPos;Z)Z", at = @At("HEAD"), cancellable = true)
    private void hfc$shieldRemoveBlock(BlockPos pos, boolean moving, CallbackInfoReturnable<Boolean> cir) {
        Level level = (Level) (Object) this;
        if (SableStructureShield.shouldCancelRemoval(level, pos)) {
            cir.setReturnValue(false);
        }
    }
}
