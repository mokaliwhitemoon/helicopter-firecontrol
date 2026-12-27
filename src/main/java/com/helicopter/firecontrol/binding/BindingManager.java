package com.helicopter.firecontrol.binding;

import com.helicopter.firecontrol.block.FireControlBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;




public final class BindingManager {
    private BindingManager() {
    }

    
    public static void sendSummary(ServerPlayer player, FireControlBlockEntity fc) {
        var bindings = fc.getBindings();
        
        int weapons = fc.weaponCount();
        
        int directors = fc.directorCount();

        if (bindings.isEmpty() && weapons == 0 && directors == 0) {
            player.displayClientMessage(
                    Component.literal("§7[火控] 还没有绑定任何方块。用 Create 扳手右键本方块开启绑定模式，再右键目标方块。"), false);
            return;
        }

        player.displayClientMessage(
                Component.literal("§6[火控] 已绑定 " + (bindings.size() + weapons + directors)
                        + " 个方块："), false);

        long up = fc.countOf(BindTarget.Kind.PROPELLER_UP);
        long tilted = fc.countOf(BindTarget.Kind.PROPELLER_TILTED);
        long gyro = fc.countOf(BindTarget.Kind.GYROSCOPE);
        long seat = fc.countOf(BindTarget.Kind.SEAT);

        player.displayClientMessage(
                Component.literal("  §b升力螺旋桨 §f" + up
                        + "  §b侧推螺旋桨 §f" + tilted
                        + "  §b陀螺仪 §f" + gyro
                        + "  §b坐垫 §f" + seat
                        + "  §b" + com.helicopter.firecontrol.binding.BindingSlot.WEAPON.displayName()
                        + " §f" + weapons
                        + "  §b" + com.helicopter.firecontrol.binding.BindingSlot.DIRECTOR.displayName()
                        + " §f" + directors), false);

        for (BindTarget t : bindings) {
            
            
            
            
            String sub = t.subLevelId() == null
                    ? ""
                    : " §8[结构 " + t.subLevelId().toString().substring(0, 8) + "]";
            player.displayClientMessage(
                    Component.literal("  §8- §7" + t.kind().displayName() + " §8@ §7"
                            + t.pos().getX() + "," + t.pos().getY() + "," + t.pos().getZ()
                            + sub), false);
        }

        
        
        for (BindTarget w : fc.getWeaponBindings()) {
            String wsub = w.subLevelId() == null
                    ? ""
                    : " §8[结构 " + w.subLevelId().toString().substring(0, 8) + "]";
            player.displayClientMessage(
                    Component.literal("  §8- §c" + BindingSlot.WEAPON.displayName() + " §8@ §7"
                            + w.pos().getX() + "," + w.pos().getY() + "," + w.pos().getZ()
                            + wsub), false);
        }

        
        for (BindTarget d : fc.getDirectorBindings()) {
            String dsub = d.subLevelId() == null
                    ? ""
                    : " §8[结构 " + d.subLevelId().toString().substring(0, 8) + "]";
            player.displayClientMessage(
                    Component.literal("  §8- §6" + BindingSlot.DIRECTOR.displayName() + " §8@ §7"
                            + d.pos().getX() + "," + d.pos().getY() + "," + d.pos().getZ()
                            + dsub), false);
        }

        
        String modeLabel = fc.getControlMode().label();
        player.displayClientMessage(
                Component.literal("§7[火控] 当前模式: "
                        + (fc.getControlMode().isHeadAimOn() ? "§a" : "§e") + modeLabel), false);
    }
}
