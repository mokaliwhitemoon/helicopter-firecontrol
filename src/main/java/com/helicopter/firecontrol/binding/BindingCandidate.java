package com.helicopter.firecontrol.binding;

import net.minecraft.core.BlockPos;

import java.util.UUID;
































public record BindingCandidate(BlockPos pos, UUID subLevelId, boolean bound,
                               double worldX, double worldY, double worldZ) {

    
    public BindingCandidate(BlockPos pos, UUID subLevelId, boolean bound) {
        this(pos, subLevelId, bound, Double.NaN, Double.NaN, Double.NaN);
    }

    public static BindingCandidate of(BlockPos pos, UUID subLevelId, boolean bound) {
        return new BindingCandidate(pos.immutable(), subLevelId, bound);
    }

    public static BindingCandidate of(BlockPos pos, UUID subLevelId, boolean bound,
                                      double worldX, double worldY, double worldZ) {
        return new BindingCandidate(pos.immutable(), subLevelId, bound, worldX, worldY, worldZ);
    }

    
    public boolean hasWorldPos() {
        return Double.isFinite(worldX) && Double.isFinite(worldY) && Double.isFinite(worldZ);
    }
}
