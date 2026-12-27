package com.helicopter.firecontrol.control;

import com.helicopter.firecontrol.binding.BindTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;















public final class SeatDetector {

    
    private static final double SEARCH_RADIUS = 1.5;

    private SeatDetector() {
    }

    







    @Nullable
    public static BlockPos findRiddenSeatPos(Player player) {
        Level level = player.level();

        
        Entity vehicle = player.getVehicle();
        if (vehicle != null) {
            BlockPos p = vehicle.blockPosition();
            if (isSeat(level, p)) {
                return p;
            }
            
            BlockPos below = p.below();
            if (isSeat(level, below)) {
                return below;
            }
        }

        
        BlockPos base = player.blockPosition();
        for (BlockPos candidate : List.of(base, base.below(), base.below(2))) {
            if (isSeat(level, candidate)) {
                return candidate;
            }
        }

        
        AABB area = player.getBoundingBox().inflate(SEARCH_RADIUS);
        BlockPos min = BlockPos.containing(area.minX, area.minY, area.minZ);
        BlockPos max = BlockPos.containing(area.maxX, area.maxY, area.maxZ);
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(min, max)) {
            if (isSeat(level, p)) {
                double d = p.distSqr(player.blockPosition());
                if (d < bestDist) {
                    bestDist = d;
                    best = p.immutable();
                }
            }
        }
        return best;
    }

    
    public static boolean isSeat(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return false;
        }
        return BindTarget.classify(state) == BindTarget.Kind.SEAT;
    }

    





    public static boolean isPlayerOnSeat(Player player, BlockPos seatPos) {
        BlockPos ridden = findRiddenSeatPos(player);
        return ridden != null && ridden.equals(seatPos);
    }
}
