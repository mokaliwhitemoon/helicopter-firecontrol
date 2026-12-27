package com.helicopter.firecontrol.binding;

import net.minecraft.core.BlockPos;

import java.util.List;
import java.util.UUID;



















public record BindingSession(
        UUID playerId,
        BlockPos controllerPos,
        UUID controllerSubLevel,
        long expireTick,
        List<BindingCandidate> candidates) {

    
    public boolean isExpired(long nowTick) {
        return nowTick > expireTick;
    }

    public BindingSession withCandidates(List<BindingCandidate> newCandidates) {
        return new BindingSession(playerId, controllerPos, controllerSubLevel, expireTick, newCandidates);
    }

    public BindingSession extended(long newExpireTick) {
        return new BindingSession(playerId, controllerPos, controllerSubLevel, newExpireTick, candidates);
    }
}
