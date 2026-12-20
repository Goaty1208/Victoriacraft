package com.goaty1208.victoriacraft;

import com.simibubi.create.AllItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public class DebugMillBlockEntity extends DebugStatsBlockEntity {
    private static final int PROCESS_INTERVAL_TICKS = 100;

    private final Item flour = AllItems.WHEAT_FLOUR.get();
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            markStatsChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && stack.is(Items.WHEAT);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 1) {
                return ItemStack.EMPTY;
            }
            ItemStack extracted = super.extractItem(slot, amount, simulate);
            if (!simulate && !extracted.isEmpty()) {
                flowLedger.recordOutput(extracted, extracted.getCount(), currentDay());
                markStatsChanged();
            }
            return extracted;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != 0) {
                return stack;
            }
            ItemStack remainder = super.insertItem(slot, stack, simulate);
            int accepted = stack.getCount() - remainder.getCount();
            if (!simulate && accepted > 0) {
                flowLedger.recordInput(stack, accepted, currentDay());
                markStatsChanged();
            }
            return remainder;
        }
    };

    private final DailyFlowLedger flowLedger = new DailyFlowLedger();
    private int processTimer;
    private long wheatProcessed;
    private long flourProduced;
    private String status = "Waiting for wheat";

    public DebugMillBlockEntity(BlockPos pos, BlockState state) {
        super(DebugRegistries.DEBUG_MILL_BLOCK_ENTITY.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        long day = currentDay();
        ItemStack wheat = inventory.getStackInSlot(0);
        ItemStack output = inventory.getStackInSlot(1);
        if (!wheat.isEmpty() && !flowLedger.hasInputHistory()) {
            flowLedger.recordInput(wheat, wheat.getCount(), day);
        }
        if (wheat.isEmpty()) {
            processTimer = 0;
            setStatus("Waiting for wheat");
            return;
        }
        if (!output.isEmpty() && (output.getCount() >= output.getMaxStackSize() || !output.is(flour))) {
            setStatus("Output full or blocked");
            return;
        }
        long dailyCap = flowLedger.getAverageDailyInput(Items.WHEAT, day);
        if (flowLedger.getDailyProduction(flour, day) >= dailyCap) {
            setStatus("Daily input cap reached");
            return;
        }

        setStatus("Processing wheat");
        processTimer++;
        if (processTimer < PROCESS_INTERVAL_TICKS) {
            return;
        }
        processTimer = 0;

        inventory.setStackInSlot(0, wheat.copyWithCount(wheat.getCount() - 1));
        if (output.isEmpty()) {
            inventory.setStackInSlot(1, new ItemStack(flour));
        } else {
            inventory.setStackInSlot(1, output.copyWithCount(output.getCount() + 1));
        }
        wheatProcessed++;
        flourProduced++;
        flowLedger.recordProduction(new ItemStack(flour), 1, day);
        setStatus("Running");
        if (level instanceof ServerLevel serverLevel) {
            EconomySavedData economy = EconomySavedData.get(serverLevel);
            economy.consumedWheat(1);
            economy.producedFlour(1);
        }
        markStatsChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("ProcessTimer", processTimer);
        tag.putLong("WheatProcessed", wheatProcessed);
        tag.putLong("FlourProduced", flourProduced);
        tag.putString("Status", status);
        tag.put("FlowLedger", flowLedger.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        processTimer = tag.getInt("ProcessTimer");
        wheatProcessed = tag.getLong("WheatProcessed");
        flourProduced = tag.getLong("FlourProduced");
        status = tag.getString("Status");
        if (status.isEmpty()) {
            status = "Waiting for wheat";
        }
        if (tag.contains("FlowLedger")) {
            flowLedger.load(tag.getCompound("FlowLedger"), registries);
        }
    }

    @Override
    public java.util.List<String> getDebugStats() {
        return java.util.List.of(
                "Debug Mill",
                "Wheat: " + inventory.getStackInSlot(0).getCount(),
                "Flour: " + inventory.getStackInSlot(1).getCount(),
                "Processed: " + wheatProcessed,
                "State: " + status,
                "Input today: " + flowLedger.getDailyInput(Items.WHEAT, currentDay()),
                "Average input/day: " + flowLedger.getAverageDailyInput(Items.WHEAT, currentDay()),
                "Output taken today: " + flowLedger.getDailyOutput(flour, currentDay()),
                "Produced today: " + flowLedger.getDailyProduction(flour, currentDay()),
                "Output item: " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(flour));
    }

    private long currentDay() {
        return level == null ? 0 : level.getDayTime() / 24000L;
    }

    private void setStatus(String newStatus) {
        if (!status.equals(newStatus)) {
            status = newStatus;
            markStatsChanged();
        }
    }
}
