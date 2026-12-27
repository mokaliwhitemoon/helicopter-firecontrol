package com.helicopter.firecontrol.binding;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;








































public record BindTarget(
        BlockPos pos,
        Kind kind,
        Direction facing,
        @Nullable UUID subLevelId,
        @Nullable ResourceLocation dimensionId,
        @Nullable ThrustAxis thrustAxis,
        @Nullable ResourceLocation blockId,
        boolean expectsBlockEntity) {

    






    public static final boolean ENABLE_EXTENDED_IDENTITY = true;

    
    public BindTarget(BlockPos pos, Kind kind, Direction facing,
                      @Nullable UUID subLevelId, @Nullable ResourceLocation dimensionId) {
        this(pos, kind, facing, subLevelId, dimensionId, null, null, false);
    }

    
    public BindTarget(BlockPos pos, Kind kind, Direction facing,
                      @Nullable UUID subLevelId, @Nullable ResourceLocation dimensionId,
                      @Nullable ThrustAxis thrustAxis) {
        this(pos, kind, facing, subLevelId, dimensionId, thrustAxis, null, false);
    }

    

    









    public boolean sameIdentity(BindTarget other) {
        if (other == null) {
            return false;
        }
        if (!this.pos.equals(other.pos)) {
            return false;
        }
        if (!java.util.Objects.equals(this.subLevelId, other.subLevelId)) {
            return false;
        }
        if (!java.util.Objects.equals(this.dimensionId, other.dimensionId)) {
            return false;
        }
        return !ENABLE_EXTENDED_IDENTITY
                || java.util.Objects.equals(this.blockId, other.blockId);
    }

    












    public BindTarget migrateToSubLevel(@Nullable UUID newSubLevelId) {
        if (newSubLevelId == null || newSubLevelId.equals(this.subLevelId)) {
            return this;
        }
        return new BindTarget(pos, kind, facing, newSubLevelId, dimensionId,
                thrustAxis, blockId, expectsBlockEntity);
    }

    
    public boolean inDifferentSubLevel(@Nullable UUID ownerSubLevelId) {
        return subLevelId != null && ownerSubLevelId != null
                && !subLevelId.equals(ownerSubLevelId);
    }

    



    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof BindTarget other && sameIdentity(other);
    }

    @Override
    public int hashCode() {
        int h = pos.hashCode();
        h = 31 * h + java.util.Objects.hashCode(subLevelId);
        h = 31 * h + java.util.Objects.hashCode(dimensionId);
        if (ENABLE_EXTENDED_IDENTITY) {
            h = 31 * h + java.util.Objects.hashCode(blockId);
        }
        return h;
    }

    


    public String identityString() {
        return "pos=" + pos.getX() + "," + pos.getY() + "," + pos.getZ()
                + " sub=" + (subLevelId == null ? "-" : subLevelId.toString().substring(0, 8))
                + " dim=" + (dimensionId == null ? "-" : dimensionId)
                + " block=" + (blockId == null ? "-" : blockId);
    }

    









    public enum ThrustAxis {
        
        LIFT("上下"),
        
        LATERAL("左右"),
        
        LONGITUDINAL("前后"),
        
        STABILIZER("平衡");

        private final String display;

        ThrustAxis(String display) {
            this.display = display;
        }

        public String displayName() {
            return display;
        }

        
        public ThrustAxis next() {
            return switch (this) {
                case LIFT -> LATERAL;
                case LATERAL -> LONGITUDINAL;
                case LONGITUDINAL -> STABILIZER;
                case STABILIZER -> LIFT;
            };
        }

        












        public static ThrustAxis autoFromFacing(@Nullable Direction facing,
                                                boolean facingIsGuessed) {
            
            
            
            
            
            
            
            
            
            if (facing == null || facingIsGuessed) {
                return null;
            }
            return switch (facing.getAxis()) {
                case Y -> LIFT;
                case X -> LATERAL;
                case Z -> LONGITUDINAL;
            };
        }

        
        public static ThrustAxis autoFromFacing(@Nullable Direction facing) {
            return autoFromFacing(facing, facing == null);
        }
    }

    




    @Nullable
    public ThrustAxis resolvedThrustAxis() {
        
        
        if (kind == Kind.GYROSCOPE_STABILIZER) {
            return ThrustAxis.STABILIZER;
        }
        if (kind == Kind.REMOTE_TERMINAL || kind == Kind.SEAT) {
            return null;   
        }
        
        
        return ThrustAxis.autoFromFacing(facing, facing == null);
    }

    
    public enum Kind {
        
        PROPELLER_UP("升力螺旋桨"),
        
        PROPELLER_TILTED("侧推螺旋桨"),
        
        GYROSCOPE("陀螺仪螺旋桨轴承"),
        
        HOT_AIR("热气燃烧器"),
        
        STEAM_VENT("蒸汽喷口"),
        
        RCS_THRUSTER("RCS 推进器"),
        
        SWIVEL_BEARING("回转轴承"),
        
        THRUSTER("推力器"),
        













        GYROSCOPE_STABILIZER("姿态稳定器"),
        











        REMOTE_TERMINAL("遥控终端"),
        
        SEAT("驾驶座"),
        











        NOSE_MARKER("机头控制器"),
        UNKNOWN("未知");

        private final String display;

        Kind(String display) {
            this.display = display;
        }

        public String displayName() {
            return display;
        }
    }

    
    public record Result(boolean ok, String message) {
        public static Result success(String msg) {
            return new Result(true, msg);
        }

        public static Result failed(String msg) {
            return new Result(false, msg);
        }
    }

    

    



    private static final Set<String> PROPELLER_CLASSES = Set.of(
            "AndesitePropellerBlock",
            "WoodenPropellerBlock",
            "SmartPropellerBlock",
            "BasePropellerBlock",
            "PropellerBearingBlock",
            "GyroscopicPropellerBearingBlock"
    );

    


    private static final Set<String> GYROSCOPE_CLASSES = Set.of(
            "GyroscopicPropellerBearingBlock"
    );

    


    private static final Set<String> SEAT_CLASSES = Set.of(
            "com.simibubi.create.content.contraptions.actors.seat.SeatBlock",
            "com.aesefficio.interiors.content.block.chair.ChairBlock",
            "com.aesefficio.interiors.content.block.chair.FloorChairBlock",
            "com.aesefficio.interiors.content.block.chair.DirectionalSeatBlock",
            "com.aesefficio.interiors.content.block.chair.BigChairBlock",
            "com.aesefficio.interiors.content.block.CushionBlock"
    );

    

    






    public static BindTarget capture(Level level, BlockPos pos, Kind kind) {
        UUID subLevelId = findSubLevelId(level, pos);
        ResourceLocation dim = level.dimension().location();
        BlockState state = level.getBlockState(pos);
        Direction facing = readDirection(state);
        
        
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        boolean expectsBlockEntity = level.getBlockEntity(pos) != null;
        return new BindTarget(pos.immutable(), kind, facing, subLevelId, dim, null,
                blockId, expectsBlockEntity);
    }

    



    @Nullable
    public static UUID containingSubLevelId(Level level, BlockPos pos) {
        if (level == null) {
            return null;
        }
        return findSubLevelId(level, pos);
    }

    
    public static String describeAt(Level level, BlockPos pos) {
        if (level == null) {
            return "pos=" + pos + " <level=null>";
        }
        try {
            BlockState state = level.getBlockState(pos);
            ResourceLocation b = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            UUID sub = findSubLevelId(level, pos);
            return "pos=" + pos.getX() + "," + pos.getY() + "," + pos.getZ()
                    + " sub=" + (sub == null ? "-" : sub.toString().substring(0, 8))
                    + " dim=" + level.dimension().location()
                    + " block=" + b;
        } catch (Throwable t) {
            return "pos=" + pos + " <读取失败:" + t.getClass().getSimpleName() + ">";
        }
    }

    


    @Nullable
    private static UUID findSubLevelId(Level level, BlockPos pos) {
        try {
            var sl = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, pos);
            return sl == null ? null : sl.getUniqueId();
        } catch (Throwable t) {
            
            return null;
        }
    }

    
    public boolean isOnSubLevel() {
        return subLevelId != null;
    }

    






    public enum Check {
        
        OK,
        
        BAD,
        
        UNKNOWN
    }

    







    public record WorldView(Check dimension, Check subLevel, Check block, Check blockEntity) {

        
        public static WorldView ok() {
            return new WorldView(Check.OK, Check.OK, Check.OK, Check.OK);
        }

        
        public boolean shouldRemove() {
            return dimension == Check.BAD || subLevel == Check.BAD
                    || block == Check.BAD || blockEntity == Check.BAD;
        }
    }

    



    public boolean isValidAgainst(WorldView view) {
        return !view.shouldRemove();
    }

    
















    public WorldView observe(Level level, @Nullable UUID ownerSubLevelId) {
        if (level == null) {
            
            return WorldView.ok();
        }

        
        Check dimension = Check.UNKNOWN;
        if (dimensionId != null) {
            dimension = level.dimension().location().equals(dimensionId) ? Check.OK : Check.BAD;
        }

        
        
        Check subLevel = Check.UNKNOWN;
        dev.ryanhcode.sable.sublevel.SubLevel containing = null;
        boolean subQueryOk = true;
        try {
            containing = dev.ryanhcode.sable.Sable.HELPER.getContaining(level, pos);
        } catch (Throwable t) {
            subQueryOk = false;
        }
        if (subQueryOk) {
            UUID current = containing == null ? null : containing.getUniqueId();
            if (containing != null && containing.isRemoved()) {
                subLevel = Check.BAD;                    
            } else if (subLevelId != null) {
                
                subLevel = (current != null && current.equals(subLevelId)) ? Check.OK : Check.BAD;
            } else if (blockId != null) {
                
                subLevel = (current == null) ? Check.OK : Check.BAD;
            } else {
                
                
                subLevel = (current == null
                        || (ownerSubLevelId != null && current.equals(ownerSubLevelId)))
                        ? Check.OK : Check.BAD;
            }
        }

        
        Check block = Check.UNKNOWN;
        Check blockEntity = Check.UNKNOWN;
        
        
        boolean readable = containing != null || level.isLoaded(pos);
        if (readable) {
            BlockState state = level.getBlockState(pos);
            if (blockId != null) {
                ResourceLocation currentBlock =
                        BuiltInRegistries.BLOCK.getKey(state.getBlock());
                block = blockId.equals(currentBlock) ? Check.OK : Check.BAD;
            } else {
                
                block = classify(state) == kind ? Check.OK : Check.BAD;
            }
            if (expectsBlockEntity) {
                blockEntity = level.getBlockEntity(pos) != null ? Check.OK : Check.BAD;
            } else {
                blockEntity = Check.OK;
            }
        }

        return new WorldView(dimension, subLevel, block, blockEntity);
    }

    












    public static boolean looksLikeStructureCopy(WorldView view, boolean blockMatches) {
        if (view == null) {
            return false;
        }
        return view.subLevel() == Check.BAD && view.dimension() == Check.OK
                && view.block() == Check.OK && view.blockEntity() != Check.BAD
                && blockMatches;
    }

    


    @Nullable
    public String invalidReason(Level level, @Nullable UUID ownerSubLevelId) {
        WorldView v = observe(level, ownerSubLevelId);
        if (!v.shouldRemove()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        if (v.dimension() == Check.BAD) {
            sb.append("维度变了");
        }
        if (v.subLevel() == Check.BAD) {
            if (sb.length() > 0) sb.append('/');
            sb.append("结构消失或换了");
        }
        if (v.block() == Check.BAD) {
            if (sb.length() > 0) sb.append('/');
            sb.append("方块没了或换了");
        }
        if (v.blockEntity() == Check.BAD) {
            if (sb.length() > 0) sb.append('/');
            sb.append("方块实体没了");
        }
        return sb.length() == 0 ? "失效" : sb.toString();
    }

    
    public boolean isValidIn(Level level) {
        return isValidIn(level, null);
    }

    
















    public boolean isValidIn(Level level, @Nullable UUID ownerSubLevelId) {
        return isValidAgainst(observe(level, ownerSubLevelId));
    }

    


    @Nullable
    public BlockEntity resolve(Level level) {
        if (level == null || !level.isLoaded(pos)) return null;
        return level.getBlockEntity(pos);
    }

    

    





    public static boolean isThrusterKind(Kind kind) {
        return switch (kind) {
            case PROPELLER_UP, PROPELLER_TILTED, GYROSCOPE,
                 HOT_AIR, STEAM_VENT, RCS_THRUSTER, SWIVEL_BEARING, THRUSTER -> true;
            
            case GYROSCOPE_STABILIZER, REMOTE_TERMINAL, SEAT, NOSE_MARKER, UNKNOWN -> false;
        };
    }

    
    public static boolean isStabilizerKind(Kind kind) {
        return kind == Kind.GYROSCOPE_STABILIZER;
    }

    


    public static Kind classify(BlockState state) {
        Block block = state.getBlock();
        String className = block.getClass().getName();
        String simpleName = block.getClass().getSimpleName();
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);

        
        if (SEAT_CLASSES.contains(className)) {
            return Kind.SEAT;
        }

        
        
        
        Kind specific = classifySpecific(simpleName, state);
        if (specific != null) {
            return specific;
        }

        
        if (PROPELLER_CLASSES.contains(simpleName)) {
            Direction normal = readDirection(state);
            if (normal != null && normal.getAxis() == Direction.Axis.Y) {
                return Kind.PROPELLER_UP;
            }
            return Kind.PROPELLER_TILTED;
        }

        
        return classifyById(id, state);
    }

    


















    private static Kind classifySpecific(String blockSimpleName, BlockState state) {
        switch (blockSimpleName) {
            case "GyroscopicPropellerBearingBlock":
                return Kind.GYROSCOPE;

            
            
            
            case "GyroscopeBlock":
                return Kind.GYROSCOPE_STABILIZER;

            
            
            
            case "TweakedControllerHubBlock":
            case "ControllerHubBlock":
                return Kind.REMOTE_TERMINAL;

            case "HotAirBurnerBlock":
                return Kind.HOT_AIR;

            case "SteamVentBlock":
                return Kind.STEAM_VENT;

            case "RcsThrusterBlock":
                return Kind.RCS_THRUSTER;

            case "SwivelBearingBlock":
            case "CompactSwivelFlapBlock":
            case "AnalogSwivelBearingBlock":
                return Kind.SWIVEL_BEARING;

            case "PropellerBearingBlock": {
                Direction normal = readDirection(state);
                if (normal != null && normal.getAxis() == Direction.Axis.Y) {
                    return Kind.PROPELLER_UP;
                }
                return Kind.PROPELLER_TILTED;
            }

            
            
            
            
            
            
            
            
            case "HfcPropellerBearingBlock": {
                Direction normal = readDirection(state);
                if (normal != null && normal.getAxis() == Direction.Axis.Y) {
                    return Kind.PROPELLER_UP;
                }
                return Kind.PROPELLER_TILTED;
            }

            case "HfcGyroBearingBlock":
                return Kind.GYROSCOPE;

            
            case "NoseControlBlock":
                return Kind.NOSE_MARKER;

            default:
                return null;
        }
    }

    


    private static Kind classifyById(ResourceLocation id, BlockState state) {
        String path = id.getPath();

        
        
        
        
        
        
        
        
        
        
        
        
        if (path.contains("thruster")) {
            if (path.contains("rcs")) {
                return Kind.RCS_THRUSTER;
            }
            if (path.contains("vector")) {
                return Kind.THRUSTER;
            }
            return Kind.THRUSTER;
        }

        if (path.endsWith("_seat") || path.equals("seat") || path.contains("chair")) {
            return Kind.SEAT;
        }
        if (path.contains("gyroscopic")) {
            return Kind.GYROSCOPE;
        }
        if (path.contains("propeller") || path.contains("rotor") || path.contains("blade")) {
            Direction normal = readDirection(state);
            if (normal != null && normal.getAxis() == Direction.Axis.Y) {
                return Kind.PROPELLER_UP;
            }
            return Kind.PROPELLER_TILTED;
        }

        return Kind.UNKNOWN;
    }

    
    public static Direction readDirection(BlockState state) {
        if (state.hasProperty(BlockStateProperties.FACING)) {
            return state.getValue(BlockStateProperties.FACING);
        }
        if (state.hasProperty(BlockStateProperties.AXIS)) {
            return switch (state.getValue(BlockStateProperties.AXIS)) {
                case X -> Direction.EAST;
                case Y -> Direction.UP;
                case Z -> Direction.SOUTH;
            };
        }
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        }
        return Direction.UP;
    }

    

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("Pos", pos.asLong());
        tag.putString("Kind", kind.name());
        tag.putString("Facing", facing == null ? "" : facing.getName());

        
        if (subLevelId != null) {
            tag.putUUID("SubLevelId", subLevelId);
        }
        if (dimensionId != null) {
            tag.putString("Dim", dimensionId.toString());
        }
        
        
        
        if (blockId != null) {
            tag.putString("Block", blockId.toString());
        }
        tag.putBoolean("HasBlockEntity", expectsBlockEntity);
        
        if (thrustAxis != null) {
            tag.putString("ThrustAxis", thrustAxis.name());
        }
        return tag;
    }

    public static Optional<BindTarget> fromTag(CompoundTag tag) {
        try {
            BlockPos pos = BlockPos.of(tag.getLong("Pos"));
            Kind kind = Kind.valueOf(tag.getString("Kind"));
            String facingName = tag.getString("Facing");
            Direction facing = facingName.isEmpty() ? null : Direction.byName(facingName);

            UUID subLevelId = tag.hasUUID("SubLevelId") ? tag.getUUID("SubLevelId") : null;
            ResourceLocation dim = tag.contains("Dim")
                    ? ResourceLocation.tryParse(tag.getString("Dim"))
                    : null;

            
            
            
            ResourceLocation blockId = tag.contains("Block")
                    ? ResourceLocation.tryParse(tag.getString("Block"))
                    : null;
            boolean expectsBlockEntity = tag.contains("HasBlockEntity")
                    && tag.getBoolean("HasBlockEntity");

            
            ThrustAxis axis = null;
            if (tag.contains("ThrustAxis")) {
                try {
                    axis = ThrustAxis.valueOf(tag.getString("ThrustAxis"));
                } catch (IllegalArgumentException ignored) {
                    axis = null;
                }
            }

            return Optional.of(new BindTarget(pos, kind, facing, subLevelId, dim, axis,
                    blockId, expectsBlockEntity));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
