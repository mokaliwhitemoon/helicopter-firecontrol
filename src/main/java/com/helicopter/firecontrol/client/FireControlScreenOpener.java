package com.helicopter.firecontrol.client;

import com.helicopter.firecontrol.block.FireControlBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;











public final class FireControlScreenOpener {

    private FireControlScreenOpener() {
    }

    
    public static void open(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        if (mc.level.getBlockEntity(pos) instanceof FireControlBlockEntity fc) {
            mc.setScreen(new FireControlScreen(fc));
        }
    }
}
