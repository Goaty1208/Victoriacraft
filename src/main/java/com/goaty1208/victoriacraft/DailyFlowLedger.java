package com.goaty1208.victoriacraft;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class DailyFlowLedger {
    private static final int WINDOW_DAYS = 7;
    private static final String INPUT = "Input";
    private static final String OUTPUT = "Output";
    private static final String PRODUCED = "Produced";

    private final Map<Long, DailyBucket> days = new HashMap<>();
    private long firstInputDay = -1;

    public void recordInput(ItemStack stack, int amount, long day) {
        if (stack.isEmpty() || amount <= 0) {
            return;
        }
        firstInputDay = firstInputDay < 0 ? day : Math.min(firstInputDay, day);
        values(day).input.merge(key(stack.getItem()), (long) amount, Long::sum);
        discardExpiredDays(day);
    }

    public void recordOutput(ItemStack stack, int amount, long day) {
        if (stack.isEmpty() || amount <= 0) {
            return;
        }
        values(day).output.merge(key(stack.getItem()), (long) amount, Long::sum);
        discardExpiredDays(day);
    }

    public void recordProduction(ItemStack stack, int amount, long day) {
        if (stack.isEmpty() || amount <= 0) {
            return;
        }
        values(day).produced.merge(key(stack.getItem()), (long) amount, Long::sum);
        discardExpiredDays(day);
    }

    public long getAverageDailyInput(Item item, long currentDay) {
        if (firstInputDay < 0) {
            return 0;
        }
        long windowStart = Math.max(firstInputDay, currentDay - WINDOW_DAYS + 1);
        long daysInWindow = Math.min(WINDOW_DAYS, Math.max(1, currentDay - firstInputDay + 1));
        long total = sum(item, windowStart, currentDay, INPUT);
        return total / daysInWindow;
    }

    public boolean hasInputHistory() {
        return firstInputDay >= 0;
    }

    public long getDailyInput(Item item, long day) {
        return getValue(item, day, INPUT);
    }

    public long getDailyOutput(Item item, long day) {
        return getValue(item, day, OUTPUT);
    }

    public long getDailyProduction(Item item, long day) {
        return getValue(item, day, PRODUCED);
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putLong("FirstInputDay", firstInputDay);
        ListTag dayList = new ListTag();
        days.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    CompoundTag dayTag = new CompoundTag();
                    dayTag.putLong("Day", entry.getKey());
                    dayTag.put("Flows", saveFlows(entry.getValue()));
                    dayList.add(dayTag);
                });
        tag.put("Days", dayList);
        return tag;
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        days.clear();
        firstInputDay = tag.getLong("FirstInputDay");
        ListTag dayList = tag.getList("Days", Tag.TAG_COMPOUND);
        for (int index = 0; index < dayList.size(); index++) {
            CompoundTag dayTag = dayList.getCompound(index);
            days.put(dayTag.getLong("Day"), loadFlows(dayTag.getCompound("Flows")));
        }
    }

    private DailyBucket values(long day) {
        return days.computeIfAbsent(day, ignored -> new DailyBucket());
    }

    private long getValue(Item item, long day, String flowType) {
        DailyBucket bucket = days.get(day);
        if (bucket == null) {
            return 0;
        }
        return flowMap(bucket, flowType).getOrDefault(key(item), 0L);
    }

    private long sum(Item item, long startDay, long endDay, String flowType) {
        long total = 0;
        for (Map.Entry<Long, DailyBucket> entry : days.entrySet()) {
            if (entry.getKey() >= startDay && entry.getKey() <= endDay) {
                total += flowMap(entry.getValue(), flowType).getOrDefault(key(item), 0L);
            }
        }
        return total;
    }

    private void discardExpiredDays(long currentDay) {
        long firstRetainedDay = currentDay - WINDOW_DAYS + 1;
        Iterator<Long> iterator = days.keySet().iterator();
        while (iterator.hasNext()) {
            if (iterator.next() < firstRetainedDay) {
                iterator.remove();
            }
        }
    }

    private static String key(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return id.toString();
    }

    private static CompoundTag saveFlows(DailyBucket bucket) {
        CompoundTag tag = new CompoundTag();
        writeMap(tag, INPUT, bucket.input);
        writeMap(tag, OUTPUT, bucket.output);
        writeMap(tag, PRODUCED, bucket.produced);
        return tag;
    }

    private static DailyBucket loadFlows(CompoundTag tag) {
        DailyBucket bucket = new DailyBucket();
        readMap(tag, INPUT, bucket.input);
        readMap(tag, OUTPUT, bucket.output);
        readMap(tag, PRODUCED, bucket.produced);
        return bucket;
    }

    private static void writeMap(CompoundTag target, String name, Map<String, Long> values) {
        CompoundTag mapTag = new CompoundTag();
        values.forEach(mapTag::putLong);
        target.put(name, mapTag);
    }

    private static void readMap(CompoundTag source, String name, Map<String, Long> target) {
        CompoundTag mapTag = source.getCompound(name);
        for (String id : mapTag.getAllKeys()) {
            target.put(id, mapTag.getLong(id));
        }
    }

    private static Map<String, Long> flowMap(DailyBucket bucket, String flowType) {
        return switch (flowType) {
            case INPUT -> bucket.input;
            case OUTPUT -> bucket.output;
            case PRODUCED -> bucket.produced;
            default -> throw new IllegalArgumentException("Unknown flow type: " + flowType);
        };
    }

    private static final class DailyBucket {
        private final Map<String, Long> input = new HashMap<>();
        private final Map<String, Long> output = new HashMap<>();
        private final Map<String, Long> produced = new HashMap<>();
    }
}
