package com.helicopter.firecontrol.client.ponder;

import com.helicopter.firecontrol.registry.BlockRegistry;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;




















public final class FireControlPonderScenes {

    private FireControlPonderScenes() {
    }

    





    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(BlockRegistry.FIRE_CONTROL.getId())
                .addStoryBoard(
                        FireControlPonderPlugin.USAGE_SCHEMATIC,
                        FireControlPonderScenes::usage,
                        new ResourceLocation[]{FireControlPonderPlugin.FIRE_CONTROL_TAG});
    }

    public static void usage(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("fire_control_usage", "helicopter_firecontrol.ponder.fire_control_usage.header");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();

        
        scene.world().showSection(util.select().fromTo(3, 1, 3, 3, 1, 3), Direction.UP);
        scene.idle(20);

        scene.overlay().showText(70)
                .text("helicopter_firecontrol.ponder.fire_control_usage.text_1")
                .pointAt(util.vector().centerOf(3, 1, 3))
                .placeNearTarget();
        scene.idle(80);

        
        scene.overlay().showText(80)
                .text("helicopter_firecontrol.ponder.fire_control_usage.text_2")
                .pointAt(util.vector().centerOf(3, 1, 3))
                .placeNearTarget();
        scene.idle(20);
        scene.effects().indicateSuccess(new BlockPos(3, 1, 3));
        scene.idle(80);

        
        scene.world().showSection(util.select().position(2, 2, 3), Direction.NORTH);
        scene.world().showSection(util.select().position(4, 1, 3), Direction.NORTH);
        scene.idle(20);

        scene.overlay().showText(80)
                .text("helicopter_firecontrol.ponder.fire_control_usage.text_3")
                .pointAt(util.vector().centerOf(2, 2, 3))
                .placeNearTarget();
        scene.idle(90);

        scene.overlay().showText(70)
                .text("helicopter_firecontrol.ponder.fire_control_usage.text_4")
                .pointAt(util.vector().topOf(4, 1, 3))
                .placeNearTarget();
        scene.idle(80);

        
        scene.overlay().showText(80)
                .text("helicopter_firecontrol.ponder.fire_control_usage.text_5")
                .pointAt(util.vector().centerOf(3, 1, 3))
                .placeNearTarget();
        scene.idle(90);

        
        scene.overlay().showText(90)
                .text("helicopter_firecontrol.ponder.fire_control_usage.text_6")
                .pointAt(util.vector().centerOf(3, 1, 3))
                .placeNearTarget();
        scene.idle(100);

        scene.markAsFinished();
    }
}
