package com.goaty1208.victoriacraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class DebugStorageBlockEntity extends DebugStatsBlockEntity {
    private final ItemStackHandler inventory = new ItemStackHandler(27) {
        @Override
        protected void onContentsChanged(int slot) {
            markStatsChanged();
        }
    };

    public DebugStorageBlockEntity(BlockPos pos, BlockState state) {
        super(DebugRegistries.DEBUG_STORAGE_BLOCK_ENTITY.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }

    @Override
    public java.util.List<String> getDebugStats() {
        int occupied = 0;
        int items = 0;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                occupied++;
                items += inventory.getStackInSlot(slot).getCount();
            }
        }
        return java.util.List.of("Debug Storage", "Occupied slots: " + occupied + "/27", "Items: " + items);
    }
}
