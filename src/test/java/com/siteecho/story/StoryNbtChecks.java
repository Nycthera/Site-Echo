package com.siteecho.story;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

public final class StoryNbtChecks {
    private static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
    public static void roundTrip() {
        StoryProgress original = StoryLogicChecks.started();
        original.learnSpell("pulse"); original.unlockCodex("vale_log"); original.choose("sat_in_chair", true);
        original.markScene("archive"); original.setResources(7,88);
        check(StoryNbt.write(original).equals(StoryNbt.write(StoryNbt.read(StoryNbt.write(original)))), "NBT round trip lost fields");
    }
    public static void migration() {
        CompoundTag legacy = new CompoundTag();
        legacy.putInt("siteecho_stage", 3);
        legacy.putLong("siteecho_origin", new BlockPos(-28, -60, 4096).asLong());
        legacy.putBoolean("siteecho_arrived", true);
        StoryProgress state = new StoryProgress();
        StoryNbt.migrateLegacy(state, legacy);
        check(state.initialized() && state.chapter() == StoryChapter.CORE_RECOVERY, "Legacy stage migration");
        check(state.x() == -28 && state.y() == -60 && state.z() == 4096, "Packed coordinates migration");
        check(state.scenes().contains("arrival"), "Legacy ambience migration");
        state.advance(StoryTrigger.RECOVER_CORE);
        StoryNbt.migrateLegacy(state, legacy);
        check(state.chapter() == StoryChapter.INTERLUDE, "Legacy NBT must not overwrite newer capability state");
        check(legacy.getInt("siteecho_stage") == 3, "Keep legacy NBT available for rollback");
    }
    public static void malformedData() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("has_site", true); tag.putString("chapter", "not_a_chapter");
        tag.putFloat("resonance", Float.NaN); tag.putFloat("dissonance", 500);
        StoryProgress state = StoryNbt.read(tag);
        check(state.chapter() == StoryChapter.PROLOGUE, "Unknown chapter fallback");
        check(state.resonance() == 0 && state.dissonance() == 100, "Malformed resource bounds");
        check(state.dimension().equals("minecraft:overworld"), "Missing dimension fallback");
    }
    public static void main(String[] args) {
        roundTrip(); migration(); malformedData();
        System.out.println("PASS: 3 NBT suites (save round trip, legacy upgrade, malformed data)");
    }
}
