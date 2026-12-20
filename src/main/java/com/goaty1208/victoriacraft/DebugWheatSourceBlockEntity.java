package com.goaty1208.victoriacraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class DebugWheatSourceBlockEntity extends DebugStatsBlockEntity {
    private static final int OUTPUT_INTERVAL_TICKS = 100;

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            markStatsChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(Items.WHEAT);
        }
    };

    private int productionTimer;
    private long totalProduced;

    public DebugWheatSourceBlockEntity(BlockPos pos, BlockState state) {
        super(DebugRegistries.DEBUG_WHEAT_SOURCE_BLOCK_ENTITY.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        productionTimer++;
        if (productionTimer < OUTPUT_INTERVAL_TICKS) {
            return;
        }

        productionTimer = 0;
        ItemStack remainder = inventory.insertItem(0, new ItemStack(Items.WHEAT), false);
        if (remainder.isEmpty()) {
            totalProduced++;
            if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                EconomySavedData.get(serverLevel).producedWheat(1);
            }
            markStatsChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("ProductionTimer", productionTimer);
        tag.putLong("TotalProduced", totalProduced);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        productionTimer = tag.getInt("ProductionTimer");
        totalProduced = tag.getLong("TotalProduced");
    }

    @Override
    public java.util.List<String> getDebugStats() {
        return java.util.List.of(
                "Debug Wheat Source",
                "Stock: " + inventory.getStackInSlot(0).getCount(),
                "Produced: " + totalProduced);
    }
}
