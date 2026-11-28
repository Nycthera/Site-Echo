package com.siteecho.story;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** A death is not lost if the investigator is offline or in another dimension. */
public final class EncounterRecords extends SavedData {
    private final Map<UUID, UUID> defeated = new HashMap<>();
    public static EncounterRecords get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(EncounterRecords::load, EncounterRecords::new, "siteecho_encounters");
    }
    private static EncounterRecords load(CompoundTag tag) {
        EncounterRecords records = new EncounterRecords();
        ListTag entries = tag.getList("defeated", Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            if (entry.hasUUID("owner") && entry.hasUUID("encounter")) records.defeated.put(entry.getUUID("owner"), entry.getUUID("encounter"));
        }
        return records;
    }
    @Override public CompoundTag save(CompoundTag tag) {
        ListTag entries = new ListTag();
        defeated.forEach((owner, encounter) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("owner", owner); entry.putUUID("encounter", encounter);
            entries.add(entry);
        });
        tag.put("defeated", entries);
        return tag;
    }
    public void record(UUID owner, UUID encounter) { defeated.put(owner, encounter); setDirty(); }
    public static void apply(ServerPlayer player) {
        EncounterRecords records = get(player.server);
        UUID dead = records.defeated.remove(player.getUUID());
        if (dead == null) return;
        records.setDirty();
        StoryProgress state = StoryCapabilities.get(player);
        if (state.chapter() == StoryChapter.BREACH && (state.encounter() == null || dead.equals(state.encounter()))
                && state.advance(StoryTrigger.DEFEAT_BREACH)) {
            state.setEncounter(null);
            state.unlockCodex("echo_breach");
            player.sendSystemMessage(Component.literal("[Site Echo] The chamber falls silent. Recover the transmission from the Echo Core."));
        }
    }
}
