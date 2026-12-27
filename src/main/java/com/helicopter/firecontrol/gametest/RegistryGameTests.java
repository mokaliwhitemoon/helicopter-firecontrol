package com.helicopter.firecontrol.gametest;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.block.FireControlBlockEntity;
import com.helicopter.firecontrol.registry.BlockEntityRegistry;
import com.helicopter.firecontrol.registry.BlockRegistry;
import com.helicopter.firecontrol.registry.ItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;











@GameTestHolder(HelicopterFireControl.MOD_ID)


@PrefixGameTestTemplate(false)
public final class RegistryGameTests {

    private static final String NS = "helicopter_firecontrol";

    private RegistryGameTests() {
    }

    
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void blocks_are_registered(GameTestHelper helper) {
        ResourceLocation fireControl = BuiltInRegistries.BLOCK.getKey(BlockRegistry.FIRE_CONTROL.get());
        helper.assertTrue(
                (NS + ":fire_control").equals(fireControl.toString()),
                "fire_control 的注册 id 不是 " + NS + ":fire_control，而是 " + fireControl);

        ResourceLocation hfcProp = BuiltInRegistries.BLOCK.getKey(BlockRegistry.HFC_PROPELLER_BEARING.get());
        helper.assertTrue(
                (NS + ":hfc_propeller_bearing").equals(hfcProp.toString()),
                "hfc_propeller_bearing 的注册 id 不是 " + NS + ":hfc_propeller_bearing，而是 " + hfcProp);

        ResourceLocation hfcGyro = BuiltInRegistries.BLOCK.getKey(BlockRegistry.HFC_GYRO_BEARING.get());
        helper.assertTrue(
                (NS + ":hfc_gyro_bearing").equals(hfcGyro.toString()),
                "hfc_gyro_bearing 的注册 id 不是 " + NS + ":hfc_gyro_bearing，而是 " + hfcGyro);

        helper.succeed();
    }

    
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void items_are_registered(GameTestHelper helper) {
        for (var pair : new Object[][]{
                {"fire_control", ItemRegistry.FIRE_CONTROL.get()},
                {"hfc_propeller_bearing", ItemRegistry.HFC_PROPELLER_BEARING.get()},
                {"hfc_gyro_bearing", ItemRegistry.HFC_GYRO_BEARING.get()},
        }) {
            String expected = NS + ":" + pair[0];
            ResourceLocation actual = BuiltInRegistries.ITEM.getKey((net.minecraft.world.item.Item) pair[1]);
            helper.assertTrue(
                    expected.equals(actual.toString()),
                    "物品注册 id 不是 " + expected + "，而是 " + actual);
        }
        helper.succeed();
    }

    
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void block_entity_types_are_registered(GameTestHelper helper) {
        ResourceLocation fireControl = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(BlockEntityRegistry.FIRE_CONTROL.get());
        helper.assertTrue(fireControl != null, "fire_control 的 BlockEntityType 取不到注册 id");
        helper.assertTrue(
                (NS + ":fire_control").equals(fireControl.toString()),
                "BlockEntityType id 不是 " + NS + ":fire_control，而是 " + fireControl);

        ResourceLocation hfcProp = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(BlockEntityRegistry.HFC_PROPELLER_BEARING.get());
        helper.assertTrue(hfcProp != null, "hfc_propeller_bearing 的 BlockEntityType 取不到注册 id");

        ResourceLocation hfcGyro = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(BlockEntityRegistry.HFC_GYRO_BEARING.get());
        helper.assertTrue(hfcGyro != null, "hfc_gyro_bearing 的 BlockEntityType 取不到注册 id");

        helper.succeed();
    }

    
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void fire_control_spawns_block_entity(GameTestHelper helper) {
        helper.setBlock(1, 1, 1, BlockRegistry.FIRE_CONTROL.get().defaultBlockState());

        BlockEntity be = helper.getLevel().getBlockEntity(helper.absolutePos(new BlockPos(1, 1, 1)));
        helper.assertTrue(be != null, "放下 fire_control 之后没有生成 BlockEntity");
        helper.assertTrue(
                be instanceof FireControlBlockEntity,
                "BlockEntity 类型不对，实际是 " + (be == null ? "null" : be.getClass().getName()));

        helper.succeed();
    }

    
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void hfc_propeller_bearing_spawns_block_entity(GameTestHelper helper) {
        helper.setBlock(1, 1, 1, BlockRegistry.HFC_PROPELLER_BEARING.get().defaultBlockState());

        BlockEntity be = helper.getLevel().getBlockEntity(helper.absolutePos(new BlockPos(1, 1, 1)));
        helper.assertTrue(be != null, "放下 hfc_propeller_bearing 之后没有生成 BlockEntity");
        helper.assertTrue(
                be instanceof com.helicopter.firecontrol.block.HfcPropellerBearingBlockEntity,
                "BlockEntity 类型不对（应当是 HfcPropellerBearingBlockEntity），实际是 "
                        + (be == null ? "null" : be.getClass().getName()));

        helper.succeed();
    }

    
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void hfc_gyro_bearing_spawns_block_entity(GameTestHelper helper) {
        helper.setBlock(1, 1, 1, BlockRegistry.HFC_GYRO_BEARING.get().defaultBlockState());

        BlockEntity be = helper.getLevel().getBlockEntity(helper.absolutePos(new BlockPos(1, 1, 1)));
        helper.assertTrue(be != null, "放下 hfc_gyro_bearing 之后没有生成 BlockEntity");
        helper.assertTrue(
                be instanceof com.helicopter.firecontrol.block.HfcGyroBearingBlockEntity,
                "BlockEntity 类型不对（应当是 HfcGyroBearingBlockEntity），实际是 "
                        + (be == null ? "null" : be.getClass().getName()));

        helper.succeed();
    }
}
