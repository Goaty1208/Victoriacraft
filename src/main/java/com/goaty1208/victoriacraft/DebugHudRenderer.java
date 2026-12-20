package com.goaty1208.victoriacraft;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class DebugHudRenderer {
    private DebugHudRenderer() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(DebugHudRenderer::registerClientCommands);
    }

        public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(DebugRegistries.DEBUG_WHEAT_SOURCE_BLOCK_ENTITY.get(),
            context -> new DebugStatsRenderer<>());
        event.registerBlockEntityRenderer(DebugRegistries.DEBUG_STORAGE_BLOCK_ENTITY.get(),
            context -> new DebugStatsRenderer<>());
        event.registerBlockEntityRenderer(DebugRegistries.DEBUG_CONSUMER_BLOCK_ENTITY.get(),
            context -> new DebugStatsRenderer<>());
        event.registerBlockEntityRenderer(DebugRegistries.DEBUG_MILL_BLOCK_ENTITY.get(),
            context -> new DebugStatsRenderer<>());
        }

    private static void registerClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("victoriacraft")
                .then(Commands.literal("overlay")
                        .executes(context -> {
                            DebugStats.enabled = !DebugStats.enabled;
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "Victoriacraft debug overlay " + (DebugStats.enabled ? "enabled" : "disabled")), false);
                            return 1;
                        })
                        .then(Commands.literal("on").executes(context -> {
                            DebugStats.enabled = true;
                            context.getSource().sendSuccess(() -> Component.literal("Victoriacraft debug overlay enabled"), false);
                            return 1;
                        }))
                        .then(Commands.literal("off").executes(context -> {
                            DebugStats.enabled = false;
                            context.getSource().sendSuccess(() -> Component.literal("Victoriacraft debug overlay disabled"), false);
                            return 1;
                        }))));
    }

}
