package com.helicopter.firecontrol.compat;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;









































public final class MianbaoArmCompat {

    private MianbaoArmCompat() {
    }

    public static final String RACK_ID = "mianbaos_modernwarfare:rack";
    





    public static final java.util.Set<String> HEAVY_POD_IDS = java.util.Set.of(
            "mianbaos_modernwarfare:heavy_rocketpod",
            "mianbaos_modernwarfare:heavy_rocketpod_2");
    public static final ResourceLocation POINT_TYPE_ID =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "mianbao_rack");

    private static RackArmType TYPE;

    
    public static synchronized void register() {
        try {
            if (TYPE == null) {
                TYPE = new RackArmType();
            }
            
            
            try {
                boolean present = CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE.get(POINT_TYPE_ID) == TYPE;
                if (!present) {
                    net.minecraft.core.Registry.register(CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE,
                            POINT_TYPE_ID, TYPE);
                }
                boolean inRegistry = CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE.get(POINT_TYPE_ID) == TYPE;
                if (inRegistry) {
                    HelicopterFireControl.LOGGER.info(
                            "[兼容] 面包机械臂：RackArmType 已注册进 Create ARM_INTERACTION_POINT_TYPE（等待 Create 冻结回调 init 排序；inRegistry=true；空 rack 17 项 + 重型火箭巢 高爆/火焰/制导 自动装填）");
                } else {
                    HelicopterFireControl.LOGGER.warn(
                            "[兼容] 面包机械臂：注册调用后未在注册表找到类型 → 机械臂装填不可用（inRegistry=false；按版本兼容问题记录，不反射兜底）");
                }
            } catch (Throwable t) {
                HelicopterFireControl.LOGGER.warn(
                        "[兼容] 面包机械臂：注册 Create 点类型失败（注册表可能已冻结/无公开入口；inRegistry=false；机械臂装填不可用；按版本兼容问题记录，不反射兜底）：{}",
                        t.toString());
            }
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.warn("[兼容] 面包机械臂兼容初始化失败（忽略；主功能不受影响）", t);
        }
    }

    
    static final class RackArmType extends ArmInteractionPointType {
        @Override
        public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
            try {
                ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                if (id == null) {
                    return false;
                }
                String key = id.toString();
                return RACK_ID.equals(key) || HEAVY_POD_IDS.contains(key);
            } catch (Throwable ignored) {
                return false;
            }
        }

        @Override
        public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
            return new RackArmPoint(this, level, pos, state);
        }

        @Override
        public int getPriority() {
            return 100;   
        }
    }

    
    static final class RackArmPoint extends ArmInteractionPoint {
        RackArmPoint(ArmInteractionPointType type, Level level, BlockPos pos, BlockState state) {
            super(type, level, pos, state);
        }

        @Override
        public int getSlotCount(ArmBlockEntity arm) {
            return 1;
        }

        @Override
        public ItemStack insert(ArmBlockEntity arm, ItemStack stack, boolean simulate) {
            try {
                if (stack == null || stack.isEmpty()) {
                    return stack == null ? ItemStack.EMPTY : stack;
                }
                BlockState state = level.getBlockState(pos);
                ResourceLocation curId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                if (curId == null) {
                    return stack;
                }
                String curKey = curId.toString();
                if (HEAVY_POD_IDS.contains(curKey)) {
                    return insertHeavyPod(stack, state, curKey, simulate);
                }
                if (!RACK_ID.equals(curKey)) {
                    return stack;   
                }
                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (itemId == null) {
                    return stack;
                }
                String loadedId = MianbaoWeaponCompat.RACK_RELOAD.get(itemId.toString());
                if (loadedId == null) {
                    return stack;   
                }
                ResourceLocation blockId = ResourceLocation.tryParse(loadedId);
                if (blockId == null) {
                    return stack;
                }
                Block loaded = BuiltInRegistries.BLOCK.get(blockId);
                if (loaded == null || loaded == net.minecraft.world.level.block.Blocks.AIR) {
                    return stack;
                }
                if (!simulate) {
                    BlockState ns = loaded.defaultBlockState();
                    
                    for (Property<?> prop : ns.getProperties()) {
                        if (state.hasProperty(prop)) {
                            ns = copyProp(ns, state, prop);
                        }
                    }
                    level.setBlock(pos, ns, 3);
                    HelicopterFireControl.LOGGER.info(
                            "[兼容] 面包机械臂：空 rack 装填 {} → {}（剩余物品={}）",
                            itemId, loadedId, stack.getCount() - 1);
                }
                int left = stack.getCount() - 1;
                return left <= 0 ? ItemStack.EMPTY : stack.copyWithCount(left);
            } catch (Throwable t) {
                HelicopterFireControl.LOGGER.warn("[兼容] 面包机械臂装填异常（原样退回，不消耗）", t);
                return stack;
            }
        }

        

        private ItemStack insertHeavyPod(ItemStack stack, BlockState state, String curKey, boolean simulate) {
            try {
                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (itemId == null || !"mianbaos_modernwarfare".equals(itemId.getNamespace())) {
                    return stack;
                }
                String tag;
                switch (itemId.getPath()) {
                    case "farrocketsexplosion": tag = "高爆"; break;
                    case "farrocketsfire": tag = "火焰"; break;
                    case "farrocketlaserguided": tag = "制导"; break;
                    default: return stack;
                }
                BlockEntity be = level.getBlockEntity(pos);
                if (be == null) {
                    return stack;
                }
                var data = be.getPersistentData();
                for (String other : new String[]{"高爆", "火焰", "制导"}) {
                    if (!other.equals(tag) && data.getDouble(other) > 0.0) {
                        return stack;   
                    }
                }
                double cur = data.getDouble(tag);
                if (cur >= 5.0) {
                    return stack;       
                }
                if (!simulate) {
                    data.putDouble(tag, cur + 1.0);
                    be.setChanged();
                    if (level instanceof ServerLevel sl) {
                        sl.sendBlockUpdated(pos, state, state, 3);
                    }
                    HelicopterFireControl.LOGGER.info(
                            "[兼容] 面包机械臂：重型火箭巢装填 {} +1 → {}={}（剩余物品={}）",
                            curKey, tag, (cur + 1.0), stack.getCount() - 1);
                }
                int left = stack.getCount() - 1;
                return left <= 0 ? ItemStack.EMPTY : stack.copyWithCount(left);
            } catch (Throwable t) {
                HelicopterFireControl.LOGGER.warn("[兼容] 面包机械臂重型火箭巢装填异常（原样退回，不消耗）", t);
                return stack;
            }
        }

        @Override
        public ItemStack extract(ArmBlockEntity arm, int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack extract(ArmBlockEntity arm, int slot, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private static BlockState copyProp(BlockState to, BlockState from, Property prop) {
            try {
                return to.setValue(prop, (Comparable) from.getValue(prop));
            } catch (Throwable ignored) {
                return to;
            }
        }
    }
}
