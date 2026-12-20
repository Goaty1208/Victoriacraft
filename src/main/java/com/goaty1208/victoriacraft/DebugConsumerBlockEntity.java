package com.goaty1208.victoriacraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class DebugConsumerBlockEntity extends DebugStatsBlockEntity {
    private static final int CONSUME_INTERVAL_TICKS = 100;

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            markStatsChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(Items.WHEAT);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }
    };

    private int consumeTimer;
    private long totalConsumed;

    public DebugConsumerBlockEntity(BlockPos pos, BlockState state) {
        super(DebugRegistries.DEBUG_CONSUMER_BLOCK_ENTITY.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        consumeTimer++;
        if (consumeTimer < CONSUME_INTERVAL_TICKS) {
            return;
        }
        consumeTimer = 0;

        ItemStack existing = inventory.getStackInSlot(0);
        if (!existing.isEmpty()) {
            int amount = Math.min(existing.getCount(), 1);
            inventory.setStackInSlot(0, existing.copyWithCount(existing.getCount() - amount));
            totalConsumed += amount;
            if (level instanceof ServerLevel serverLevel) {
                EconomySavedData.get(serverLevel).consumedWheat(amount);
            }
            markStatsChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("ConsumeTimer", consumeTimer);
        tag.putLong("TotalConsumed", totalConsumed);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        consumeTimer = tag.getInt("ConsumeTimer");
        totalConsumed = tag.getLong("TotalConsumed");
    }

    @Override
    public java.util.List<String> getDebugStats() {
        return java.util.List.of("Debug Wheat Consumer", "Stock: " + inventory.getStackInSlot(0).getCount(), "Consumed: " + totalConsumed);
    }
}
