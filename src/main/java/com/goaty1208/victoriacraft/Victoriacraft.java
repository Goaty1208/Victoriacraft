package com.goaty1208.victoriacraft;

import net.minecraft.commands.Commands;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(Victoriacraft.MOD_ID)
public final class Victoriacraft {
    public static final String MOD_ID = "victoriacraft";

    public Victoriacraft(IEventBus modEventBus) {
        DebugRegistries.BLOCKS.register(modEventBus);
        DebugRegistries.ITEMS.register(modEventBus);
        DebugRegistries.BLOCK_ENTITIES.register(modEventBus);

        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(this::addCreativeTabContents);

        NeoForge.EVENT_BUS.addListener(Victoriacraft::registerCommands);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            DebugHudRenderer.register();
            modEventBus.addListener(DebugHudRenderer::registerBlockEntityRenderers);
        }
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                DebugRegistries.DEBUG_WHEAT_SOURCE_BLOCK_ENTITY.get(),
                (blockEntity, context) -> blockEntity.getInventory());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                DebugRegistries.DEBUG_STORAGE_BLOCK_ENTITY.get(),
                (blockEntity, context) -> blockEntity.getInventory());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                DebugRegistries.DEBUG_CONSUMER_BLOCK_ENTITY.get(),
                (blockEntity, context) -> blockEntity.getInventory());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                DebugRegistries.DEBUG_MILL_BLOCK_ENTITY.get(),
                (blockEntity, context) -> blockEntity.getInventory());
    }

    private void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(DebugRegistries.DEBUG_WHEAT_SOURCE_ITEM.get());
            event.accept(DebugRegistries.DEBUG_STORAGE_ITEM.get());
            event.accept(DebugRegistries.DEBUG_CONSUMER_ITEM.get());
            event.accept(DebugRegistries.DEBUG_MILL_ITEM.get());
        }
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("victoriacraft")
                .then(Commands.literal("debug")
                        .executes(context -> {
                            DebugStats.enabled = !DebugStats.enabled;
                            context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(
                                    "Victoriacraft debug overlay: " + (DebugStats.enabled ? "enabled" : "disabled")), true);
                            return 1;
                        })
                        .then(Commands.literal("on").executes(context -> {
                            DebugStats.enabled = true;
                            context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("Victoriacraft debug overlay enabled"), true);
                            return 1;
                        }))
                        .then(Commands.literal("off").executes(context -> {
                            DebugStats.enabled = false;
                            context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("Victoriacraft debug overlay disabled"), true);
                            return 1;
                        }))
                        .then(Commands.literal("stats").executes(context -> {
                            var economy = EconomySavedData.get(context.getSource().getLevel());
                            context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(
                                    "Wheat produced: " + economy.getWheatProduced()
                                            + " | consumed: " + economy.getWheatConsumed()
                                            + " | flour produced: " + economy.getFlourProduced()), false);
                            return 1;
                        }))));
    }
}
