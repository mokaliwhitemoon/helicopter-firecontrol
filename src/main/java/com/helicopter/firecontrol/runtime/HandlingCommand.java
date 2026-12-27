package com.helicopter.firecontrol.runtime;

import com.helicopter.firecontrol.HelicopterFireControl;
import com.helicopter.firecontrol.config.HandlingConfig;
import com.helicopter.firecontrol.config.HandlingTuning;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;





























@EventBusSubscriber(modid = HelicopterFireControl.MOD_ID)
public final class HandlingCommand {

    
    private static final String PREFIX = "[手感配置] ";

    static {
        
        
        try {
            HandlingConfig.ensureLoaded();
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.error("[手感配置] 启动载入失败（继续用内置默认值）", t);
        }
    }

    private HandlingCommand() {
    }

    
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("hfc")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("reload")
                                .executes(context -> {
                                    int applied = HandlingConfig.reload();
                                    if (applied < 0) {
                                        context.getSource().sendFailure(Component.literal(
                                                PREFIX + "重载失败，详见服务端日志"));
                                        return 0;
                                    }
                                    int bad = HandlingConfig.lastWarnings().size();
                                    String suffix = bad > 0
                                            ? "（非法回退 " + bad + " 项，详见日志）" : "";
                                    context.getSource().sendSuccess(() -> Component.literal(
                                            PREFIX + "已重载 " + applied + " 项" + suffix), true);
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.literal("preset")
                                
                                .executes(context -> {
                                    context.getSource().sendSuccess(() -> Component.literal(
                                            PREFIX + "当前档位=" + HandlingConfig.currentPreset()
                                                    + "（可选 " + String.join(" / ",
                                                    HandlingTuning.PRESET_NAMES) + "）"), false);
                                    return Command.SINGLE_SUCCESS;
                                })
                                .then(Commands.literal(HandlingTuning.PRESET_CLASSIC)
                                        .executes(context ->
                                                switchPreset(context, HandlingTuning.PRESET_CLASSIC)))
                                .then(Commands.literal(HandlingTuning.PRESET_BALANCED)
                                        .executes(context ->
                                                switchPreset(context, HandlingTuning.PRESET_BALANCED)))
                                .then(Commands.literal(HandlingTuning.PRESET_AGGRESSIVE)
                                        .executes(context ->
                                                switchPreset(context, HandlingTuning.PRESET_AGGRESSIVE))))
                        
                        .then(Commands.literal("measure")
                                
                                .executes(context -> {
                                    boolean running = HandlingLogger.isRunning();
                                    context.getSource().sendSuccess(() -> Component.literal(
                                            PREFIX + "测量=" + (running ? "进行中" : "未开始")
                                                    + (running ? " 文件=" + HandlingLogger.currentFilePath() : "")
                                                    + "（用法 /hfc measure start|stop）"), false);
                                    return Command.SINGLE_SUCCESS;
                                })
                                .then(Commands.literal("start")
                                        .executes(HandlingCommand::measureStart))
                                .then(Commands.literal("stop")
                                        .executes(HandlingCommand::measureStop))));
    }

    





    private static int measureStart(CommandContext<CommandSourceStack> context) {
        if (HandlingLogger.isRunning()) {
            String path = HandlingLogger.currentFilePath();
            context.getSource().sendSuccess(() -> Component.literal(
                    PREFIX + "已在测量中 文件=" + path), false);
            return Command.SINGLE_SUCCESS;
        }
        String path = HandlingLogger.start();
        if (path == null) {
            context.getSource().sendFailure(Component.literal(
                    PREFIX + "测量启动失败（详见服务端日志）"));
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.literal(
                PREFIX + "已开始测量 文件=" + path + " 行数=0"), true);
        return Command.SINGLE_SUCCESS;
    }

    




    private static int measureStop(CommandContext<CommandSourceStack> context) {
        String path = HandlingLogger.currentFilePath();
        int rows = HandlingLogger.stop();
        if (rows < 0) {
            context.getSource().sendSuccess(() -> Component.literal(
                    PREFIX + "当前没有进行中的测量"), false);
            return 0;
        }
        String shownPath = path == null ? "(已关闭)" : path;
        context.getSource().sendSuccess(() -> Component.literal(
                PREFIX + "已停止测量 文件=" + shownPath + " 行数=" + rows), true);
        return Command.SINGLE_SUCCESS;
    }

    





    private static int switchPreset(CommandContext<CommandSourceStack> context, String preset) {
        int applied = HandlingConfig.writePreset(preset);
        if (applied < 0) {
            context.getSource().sendFailure(Component.literal(
                    PREFIX + "切换档位失败（写文件或重载失败，详见服务端日志）"));
            return 0;
        }
        HandlingTuning.Snapshot now = HandlingTuning.get();
        String detail = "[手感] " + HandlingTuning.describePreset(now) + "（其余键见 handling.json）";
        context.getSource().sendSuccess(() -> Component.literal(
                PREFIX + "已切换档位 → " + now.preset + "；" + detail), true);
        return Command.SINGLE_SUCCESS;
    }

    
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        HandlingConfig.onServerTick();
    }

    





    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        try {
            HandlingLogger.stop();
        } catch (Throwable t) {
            HelicopterFireControl.LOGGER.error("[手感测量] 服务端关闭时停止测量失败", t);
        }
    }
}
