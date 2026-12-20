package com.goaty1208.victoriacraft;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DebugRegistries {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(Victoriacraft.MOD_ID);
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Victoriacraft.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Victoriacraft.MOD_ID);

    public static final DeferredBlock<DebugWheatSourceBlock> DEBUG_WHEAT_SOURCE = BLOCKS.register(
            "debug_wheat_source",
            () -> new DebugWheatSourceBlock(
                    net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                            .strength(2.0F)
                            .mapColor(net.minecraft.world.level.material.MapColor.METAL)));

    public static final DeferredHolder<Item, BlockItem> DEBUG_WHEAT_SOURCE_ITEM = ITEMS.register(
            "debug_wheat_source",
            () -> new BlockItem(DEBUG_WHEAT_SOURCE.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DebugWheatSourceBlockEntity>>
            DEBUG_WHEAT_SOURCE_BLOCK_ENTITY = BLOCK_ENTITIES.register(
                    "debug_wheat_source",
                    () -> BlockEntityType.Builder.of(
                                    DebugWheatSourceBlockEntity::new,
                                    DEBUG_WHEAT_SOURCE.get())
                            .build(null));

    public static final DeferredBlock<DebugStorageBlock> DEBUG_STORAGE = BLOCKS.register(
            "debug_storage",
            () -> new DebugStorageBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .mapColor(net.minecraft.world.level.material.MapColor.METAL)));

    public static final DeferredHolder<Item, BlockItem> DEBUG_STORAGE_ITEM = ITEMS.register(
            "debug_storage",
            () -> new BlockItem(DEBUG_STORAGE.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DebugStorageBlockEntity>>
            DEBUG_STORAGE_BLOCK_ENTITY = BLOCK_ENTITIES.register("debug_storage",
                    () -> BlockEntityType.Builder.of(DebugStorageBlockEntity::new, DEBUG_STORAGE.get()).build(null));

    public static final DeferredBlock<DebugConsumerBlock> DEBUG_CONSUMER = BLOCKS.register(
            "debug_wheat_consumer",
            () -> new DebugConsumerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .mapColor(net.minecraft.world.level.material.MapColor.METAL)));

    public static final DeferredHolder<Item, BlockItem> DEBUG_CONSUMER_ITEM = ITEMS.register(
            "debug_wheat_consumer",
            () -> new BlockItem(DEBUG_CONSUMER.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DebugConsumerBlockEntity>>
            DEBUG_CONSUMER_BLOCK_ENTITY = BLOCK_ENTITIES.register("debug_wheat_consumer",
                    () -> BlockEntityType.Builder.of(DebugConsumerBlockEntity::new, DEBUG_CONSUMER.get()).build(null));

    public static final DeferredBlock<DebugMillBlock> DEBUG_MILL = BLOCKS.register(
            "debug_mill",
            () -> new DebugMillBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                    .strength(2.0F)
                    .mapColor(net.minecraft.world.level.material.MapColor.METAL)));

    public static final DeferredHolder<Item, BlockItem> DEBUG_MILL_ITEM = ITEMS.register(
            "debug_mill",
            () -> new BlockItem(DEBUG_MILL.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DebugMillBlockEntity>>
            DEBUG_MILL_BLOCK_ENTITY = BLOCK_ENTITIES.register("debug_mill",
                    () -> BlockEntityType.Builder.of(DebugMillBlockEntity::new, DEBUG_MILL.get()).build(null));

    private DebugRegistries() {
    }
}
