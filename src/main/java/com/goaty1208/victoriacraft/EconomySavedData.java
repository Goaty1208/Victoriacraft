package com.goaty1208.victoriacraft;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class EconomySavedData extends SavedData {
    private static final String NAME = "victoriacraft_economy";

    private long wheatProduced;
    private long wheatConsumed;
    private long flourProduced;

    public static EconomySavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new Factory<>(EconomySavedData::new, EconomySavedData::load),
                NAME);
    }

    private static EconomySavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        EconomySavedData data = new EconomySavedData();
        data.wheatProduced = tag.getLong("WheatProduced");
        data.wheatConsumed = tag.getLong("WheatConsumed");
        data.flourProduced = tag.getLong("FlourProduced");
        return data;
    }

    public void producedWheat(int amount) {
        wheatProduced += amount;
        setDirty();
    }

    public void consumedWheat(int amount) {
        wheatConsumed += amount;
        setDirty();
    }

    public void producedFlour(int amount) {
        flourProduced += amount;
        setDirty();
    }

    public long getWheatProduced() {
        return wheatProduced;
    }

    public long getWheatConsumed() {
        return wheatConsumed;
    }

    public long getFlourProduced() {
        return flourProduced;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putLong("WheatProduced", wheatProduced);
        tag.putLong("WheatConsumed", wheatConsumed);
        tag.putLong("FlourProduced", flourProduced);
        return tag;
    }
}
