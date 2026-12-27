package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.binding.BindTarget;
import com.helicopter.firecontrol.control.SeatDetector;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.List;

















public final class ServerFlightTicker {

    private ServerFlightTicker() {
    }

    
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }

        for (ServerPlayer player : players) {
            if (!player.isAlive()) {
                continue;
            }
            tickForPlayer(level, player);
        }
    }

    private static void tickForPlayer(ServerLevel level, ServerPlayer pilot) {
        BlockPos seatPos = SeatDetector.findRiddenSeatPos(pilot);
        if (seatPos == null) {
            return;
        }

        FireControlBlockEntity controller = findControllerForSeat(level, pilot, seatPos);
        if (controller == null) {
            return;
        }

        
        controller.tickServer(pilot);
    }

    private static FireControlBlockEntity findControllerForSeat(ServerLevel level, ServerPlayer player, BlockPos seatPos) {
        BlockPos base = player.blockPosition();
        
        
        int range = 8;

        for (BlockPos p : BlockPos.betweenClosed(
                base.offset(-range, -range, -range),
                base.offset(range, range, range))) {
            if (!level.isLoaded(p)) {
                continue;
            }
            if (!(level.getBlockEntity(p) instanceof FireControlBlockEntity fc)) {
                continue;
            }
            for (BindTarget t : fc.getBindings()) {
                if (t.kind() == BindTarget.Kind.SEAT && t.pos().equals(seatPos)) {
                    return fc;
                }
            }
        }
        return null;
    }
}
