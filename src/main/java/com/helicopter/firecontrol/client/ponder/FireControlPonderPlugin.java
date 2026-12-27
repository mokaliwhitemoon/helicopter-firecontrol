package com.helicopter.firecontrol.client.ponder;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.registry.BlockRegistry;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;









































public final class FireControlPonderPlugin implements PonderPlugin {

    








    public static final ResourceLocation USAGE_SCHEMATIC =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "fire_control_usage");

    
    public static final ResourceLocation FIRE_CONTROL_TAG =
            ResourceLocation.fromNamespaceAndPath(HelicopterFireControl.MOD_ID, "fire_control");

    @Override
    public String getModId() {
        return HelicopterFireControl.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        FireControlPonderScenes.register(helper);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        ResourceLocation blockId = BlockRegistry.FIRE_CONTROL.getId();

        helper.registerTag(FIRE_CONTROL_TAG)
                .addToIndex()
                .item((ItemLike) BlockRegistry.FIRE_CONTROL.get(), true, true)
                .title("火控系统")
                .description("把火控方块装上、接好动力、用扳手绑定推力器和座椅")
                .register();

        helper.addToTag(FIRE_CONTROL_TAG).add(blockId);
    }
}
