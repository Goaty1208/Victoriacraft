package com.goaty1208.victoriacraft;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class DebugWheatSourceBlock extends BaseEntityBlock {
    public static final MapCodec<DebugWheatSourceBlock> WHEAT_SOURCE_CODEC = simpleCodec(DebugWheatSourceBlock::new);

    public DebugWheatSourceBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return WHEAT_SOURCE_CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DebugWheatSourceBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }

        if (type != DebugRegistries.DEBUG_WHEAT_SOURCE_BLOCK_ENTITY.get()) {
            return null;
        }

        return (serverLevel, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof DebugWheatSourceBlockEntity source) {
                source.serverTick(serverLevel, pos, blockState);
            }
        };
    }
}
