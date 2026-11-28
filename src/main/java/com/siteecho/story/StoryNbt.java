package com.siteecho.story;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import java.util.Set;
import java.util.function.Consumer;

/** Versioned persistence boundary shared by saves and the server-to-client snapshot. */
public final class StoryNbt {
    private StoryNbt() {}
    public static CompoundTag write(StoryProgress state) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("version", 1);
        tag.putBoolean("initialized", state.initialized());
        tag.putString("chapter", state.chapter().id());
        tag.putBoolean("has_site", state.hasSite());
        tag.putString("dimension", state.dimension());
        tag.putInt("x", state.x()); tag.putInt("y", state.y()); tag.putInt("z", state.z());
        tag.putFloat("resonance", state.resonance()); tag.putFloat("dissonance", state.dissonance());
        if (state.encounter() != null) tag.putUUID("encounter", state.encounter());
        tag.put("scenes", strings(state.scenes()));
        tag.put("spells", strings(state.learnedSpells()));
        tag.put("codex", strings(state.codex()));
        CompoundTag choices = new CompoundTag();
        state.choices().forEach(choices::putBoolean);
        tag.put("choices", choices);
        return tag;
    }

    public static StoryProgress read(CompoundTag tag) {
        StoryProgress state = new StoryProgress();
        if (tag.getBoolean("initialized")) state.initialize();
        if (tag.getBoolean("has_site")) {
            String dim = tag.getString("dimension");
            state.bindSite(dim.isBlank() ? "minecraft:overworld" : dim, tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
            state.restoreChapter(StoryChapter.fromId(tag.getString("chapter")));
        }
        state.setResources(tag.contains("resonance") ? tag.getFloat("resonance") : 100, tag.getFloat("dissonance"));
        if (tag.hasUUID("encounter")) state.setEncounter(tag.getUUID("encounter"));
        readStrings(tag, "scenes", state::markScene);
        readStrings(tag, "spells", state::learnSpell);
        readStrings(tag, "codex", state::unlockCodex);
        CompoundTag choices = tag.getCompound("choices");
        choices.getAllKeys().stream().limit(256).forEach(key -> state.choose(key, choices.getBoolean(key)));
        return state;
    }

    /** Called once, on login. Retain legacy data for rollback but never use it after migration. */
    public static void migrateLegacy(StoryProgress state, CompoundTag legacy) {
        if (state.initialized()) return;
        int stage = legacy.getInt("siteecho_stage");
        if (stage >= 1 && stage <= 4 && legacy.contains("siteecho_origin")) {
            BlockPos site = BlockPos.of(legacy.getLong("siteecho_origin"));
            state.bindSite("minecraft:overworld", site.getX(), site.getY(), site.getZ());
            state.restoreChapter(StoryStateMachine.fromLegacyStage(stage));
            state.unlockCodex("signal");
            if (stage >= 3) state.unlockCodex("echo_breach");
            if (legacy.getBoolean("siteecho_arrived")) state.markScene("arrival");
            if (legacy.getBoolean("siteecho_archive_heard")) state.markScene("archive");
        }
        state.initialize();
    }

    private static ListTag strings(Set<String> values) {
        ListTag list = new ListTag();
        values.forEach(value -> list.add(StringTag.valueOf(value)));
        return list;
    }
    private static void readStrings(CompoundTag tag, String key, Consumer<String> add) {
        ListTag list = tag.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < Math.min(256, list.size()); i++) {
            String id = list.getString(i);
            if (id.length() <= 128) add.accept(id);
        }
    }
}
