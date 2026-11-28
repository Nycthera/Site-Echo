package com.siteecho.story;

import java.util.UUID;

/** Also executable offline; the JUnit wrapper invokes the same checks in CI. */
public final class StoryLogicChecks {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    static StoryProgress started() {
        StoryProgress progress = new StoryProgress();
        progress.initialize();
        progress.bindSite("minecraft:overworld", 24, -60, 10);
        check(progress.advance(StoryTrigger.TRACE_SIGNAL), "Start must enter security");
        return progress;
    }
    public static void transitions() {
        StoryProgress progress = started();
        check(!progress.advance(StoryTrigger.RECOVER_CORE), "Cannot skip combat");
        check(!progress.advance(StoryTrigger.DEFEAT_BREACH), "Cannot defeat an unreleased breach");
        check(progress.advance(StoryTrigger.OPEN_SEAL), "Keycard opens the seal");
        check(!progress.advance(StoryTrigger.OPEN_SEAL), "Repeated click cannot advance twice");
        check(progress.advance(StoryTrigger.DEFEAT_BREACH), "Defeat unlocks the core");
        check(!progress.advance(StoryTrigger.DEFEAT_BREACH), "Duplicate death is ignored");
        check(progress.advance(StoryTrigger.RECOVER_CORE), "Core grants one reward");
        for (StoryTrigger trigger : StoryTrigger.values()) check(!progress.advance(trigger), "Interlude cannot grant duplicate rewards");
        check(progress.chapter() == StoryChapter.INTERLUDE, "Prototype completion is an interlude, not the seven-chapter finale");
    }
    public static void exhaustiveRules() {
        int accepted = 0;
        for (StoryChapter chapter : StoryChapter.values()) for (StoryTrigger trigger : StoryTrigger.values()) {
            if (StoryStateMachine.next(chapter, trigger).isPresent()) accepted++;
        }
        check(accepted == 4, "Only four implemented transitions may run");
        check(StoryChapter.fromId("future_chapter") == StoryChapter.PROLOGUE, "Unknown names have a safe fallback");
        check(!new StoryProgress().advance(StoryTrigger.TRACE_SIGNAL), "No progression without a site");
    }
    public static void legacyStages() {
        check(StoryStateMachine.fromLegacyStage(0) == StoryChapter.PROLOGUE, "Legacy unstarted");
        check(StoryStateMachine.fromLegacyStage(1) == StoryChapter.SECURITY, "Legacy security");
        check(StoryStateMachine.fromLegacyStage(2) == StoryChapter.BREACH, "Legacy breach");
        check(StoryStateMachine.fromLegacyStage(3) == StoryChapter.CORE_RECOVERY, "Legacy core");
        check(StoryStateMachine.fromLegacyStage(4) == StoryChapter.INTERLUDE, "Legacy completion");
        check(StoryStateMachine.fromLegacyStage(-1) == StoryChapter.PROLOGUE, "Invalid legacy stage");
    }
    public static void respawnCopy() {
        StoryProgress original = started();
        original.unlockCodex("vale_log"); original.learnSpell("pulse"); original.choose("sat_in_chair", true);
        original.markScene("arrival"); original.setResources(23, 57); original.setEncounter(UUID.randomUUID());
        StoryProgress copy = new StoryProgress(); copy.copyFrom(original);
        check(copy.chapter() == original.chapter() && copy.hasSite() && copy.y() == -60, "Progress and site survive cloning");
        check(copy.encounter().equals(original.encounter()), "Encounter identity survives cloning");
        check(copy.resonance() == 23 && copy.dissonance() == 57, "Meters survive cloning");
        check(copy.choices().get("sat_in_chair") && copy.learnedSpells().contains("pulse"), "Choices/spells survive cloning");
        copy.unlockCodex("intake"); copy.choose("sat_in_chair", false);
        check(!original.codex().contains("intake") && original.choices().get("sat_in_chair"), "Cloned collections must be independent");
        check(!copy.markScene("arrival"), "Previously heard cues stay heard after death");
    }
    public static void boundedState() {
        StoryProgress progress = new StoryProgress();
        progress.setResources(-4, 1000);
        check(progress.resonance() == 0 && progress.dissonance() == 100, "Clamp meters");
        progress.setResources(Float.NaN, Float.POSITIVE_INFINITY);
        check(progress.resonance() == 0 && progress.dissonance() == 0, "Reject nonfinite meters");
        progress.markClean(); progress.setResources(0,0);
        check(!progress.dirty(), "No redundant network updates");
        progress.unlockCodex("signal"); check(progress.dirty(), "Discovery schedules a sync");
        try { progress.codex().add("forged"); throw new AssertionError("Mutable codex exposed"); }
        catch (UnsupportedOperationException expected) { }
    }
    public static void main(String[] args) {
        transitions(); exhaustiveRules(); legacyStages(); respawnCopy(); boundedState();
        System.out.println("PASS: 5 story logic suites (progression, idempotency, migration mapping, clone isolation, bounded state)");
    }
}
