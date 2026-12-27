package com.helicopter.firecontrol.block;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.binding.BindTarget;
import com.helicopter.firecontrol.registry.BlockRegistry;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;


















public class FireControlBlock extends BaseEntityBlock implements IWrenchable {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    
    public static final MapCodec<FireControlBlock> CODEC = simpleCodec(FireControlBlock::new);

    public FireControlBlock() {
        this(Properties.of()
                .strength(3.0f, 6.0f)
                .requiresCorrectToolForDrops()
                .noOcclusion());
    }

    public FireControlBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState()
                .setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FireControlBlockEntity(pos, state);
    }

    





    @Nullable
    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        if (level.isClientSide) {
            
            
            
            return (lvl, pos, st, be) -> {
                if (be instanceof FireControlBlockEntity fc) {
                    fc.tickClient();
                }
            };
        }
        return (lvl, pos, st, be) -> {
            if (be instanceof FireControlBlockEntity fc) {
                fc.tickServer();
            }
        };
    }

    

    







    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        
        return InteractionResult.SUCCESS;
    }

    









    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && !context.getLevel().isClientSide) {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(
                            "§e[火控] 火控方块不能拆解（存有全部绑定关系）"), true);
        }
        return InteractionResult.SUCCESS;
    }

    

    
















    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            
            return InteractionResult.SUCCESS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof FireControlBlockEntity fc)) {
            return InteractionResult.PASS;
        }
        if (!(player instanceof ServerPlayer sp)) {
            return InteractionResult.PASS;
        }

        
        boolean seated = isSeatedOnBoundSeat(fc, sp);

        
        if (!seated) {
            com.helicopter.firecontrol.network.OpenScreenPayload.sendTo(sp, pos);
            
            
            sp.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "§7[火控] 已打开火控界面（绑定用扳手右键方块）"), true);
            return InteractionResult.SUCCESS;
        }

        
        var session = fc.pilotSession();
        long now = level.getGameTime();

        if (!session.hasUser()) {
            session.connect(sp.getUUID(), now);
            broadcastPilot(level, pos, sp.getUUID());
            sp.displayClientMessage(Component.literal(
                    "§a[火控] 已接管驾驶 §7— 按键由你在界面里绑定 / 再右键释放 / "
                            + "走远或下座位自动释放"), false);
            HelicopterFireControl.LOGGER.info("[火控] 接管 player={} @ {}",
                    sp.getGameProfile().getName(), pos);
            return InteractionResult.SUCCESS;
        }

        if (session.isUser(sp.getUUID())) {
            session.disconnect();
            broadcastPilot(level, pos, null);
            sp.displayClientMessage(Component.literal("§e[火控] 已释放驾驶"), false);
            HelicopterFireControl.LOGGER.info("[火控] 释放 player={} @ {}",
                    sp.getGameProfile().getName(), pos);
            return InteractionResult.SUCCESS;
        }

        
        sp.displayClientMessage(Component.literal(
                "§c[火控] 该飞行器正被他人操控，无法接管"), false);
        return InteractionResult.SUCCESS;
    }

    










    private static boolean isSeatedOnBoundSeat(FireControlBlockEntity fc, Player player) {
        var seated = com.helicopter.firecontrol.control.SeatDetector.findRiddenSeatPos(player);
        if (seated == null) {
            return false;
        }
        for (BindTarget t : fc.getBindings()) {
            if (t.kind() == BindTarget.Kind.SEAT && t.pos().equals(seated)) {
                return true;
            }
        }
        return false;
    }

    


















    private static void broadcastPilot(net.minecraft.world.level.Level level, BlockPos pos,
                                       java.util.UUID user) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) {
            return;
        }
        var payload = user == null
                ? com.helicopter.firecontrol.network.PilotChangedPayload.empty(pos)
                : new com.helicopter.firecontrol.network.PilotChangedPayload(pos, user);

        net.minecraft.world.phys.Vec3 center = projectToWorld(level, pos);
        for (net.minecraft.server.level.ServerPlayer p : sl.getPlayers(
                sp -> sp.distanceToSqr(center) < 32.0 * 32.0)) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, payload);
        }

        
        if (user != null) {
            net.minecraft.server.level.ServerPlayer self =
                    sl.getServer().getPlayerList().getPlayer(user);
            if (self != null) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(self, payload);
            }
        }
    }

    





    static net.minecraft.world.phys.Vec3 projectToWorld(net.minecraft.world.level.Level level,
                                                         BlockPos pos) {
        try {
            return dev.ryanhcode.sable.Sable.HELPER.projectOutOfSubLevel(
                    level, net.minecraft.world.phys.Vec3.atCenterOf(pos));
        } catch (Throwable t) {
            return net.minecraft.world.phys.Vec3.atCenterOf(pos);
        }
    }
}
