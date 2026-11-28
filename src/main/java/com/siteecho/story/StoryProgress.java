package com.siteecho.story;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.UUID;

/** Server-owned domain state. No Minecraft classes: rules can be tested without a running game. */
public final class StoryProgress {
    private StoryChapter chapter = StoryChapter.PROLOGUE;
    private boolean initialized;
    private boolean hasSite;
    private String dimension = "minecraft:overworld";
    private int x, y, z;
    private float resonance = 100, dissonance;
    private UUID encounter;
    private final Set<String> scenes = new LinkedHashSet<>();
    private final Set<String> learnedSpells = new LinkedHashSet<>();
    private final Set<String> codex = new LinkedHashSet<>();
    private final Map<String, Boolean> choices = new LinkedHashMap<>();
    private boolean dirty = true;

    public StoryChapter chapter() { return chapter; }
    public boolean initialized() { return initialized; }
    public boolean hasSite() { return hasSite; }
    public String dimension() { return dimension; }
    public int x() { return x; }
    public int y() { return y; }
    public int z() { return z; }
    public float resonance() { return resonance; }
    public float dissonance() { return dissonance; }
    public UUID encounter() { return encounter; }
    public Set<String> scenes() { return Collections.unmodifiableSet(scenes); }
    public Set<String> learnedSpells() { return Collections.unmodifiableSet(learnedSpells); }
    public Set<String> codex() { return Collections.unmodifiableSet(codex); }
    public Map<String, Boolean> choices() { return Collections.unmodifiableMap(choices); }
    public void initialize() { initialized = true; dirty = true; }
    public boolean dirty() { return dirty; }
    public void markClean() { dirty = false; }

    public void bindSite(String dimension, int x, int y, int z) {
        this.dimension = dimension;
        this.x = x; this.y = y; this.z = z;
        hasSite = true; dirty = true;
    }

    public boolean advance(StoryTrigger trigger) {
        if (!hasSite) return false;
        var next = StoryStateMachine.next(chapter, trigger);
        if (next.isEmpty()) return false;
        chapter = next.get(); dirty = true;
        return true;
    }

    public void restoreChapter(StoryChapter chapter) { this.chapter = chapter; dirty = true; }
    public void setEncounter(UUID encounter) { this.encounter = encounter; dirty = true; }
    public boolean markScene(String id) { boolean added = scenes.add(id); dirty |= added; return added; }
    public boolean unlockCodex(String id) { boolean added = codex.add(id); dirty |= added; return added; }
    public void learnSpell(String id) { dirty |= learnedSpells.add(id); }
    public void choose(String id, boolean value) { choices.put(id, value); dirty = true; }

    public void setResources(float resonance, float dissonance) {
        float mana = clamp(resonance), stress = clamp(dissonance);
        dirty |= this.resonance != mana || this.dissonance != stress;
        this.resonance = mana; this.dissonance = stress;
    }

    private static float clamp(float value) {
        return Float.isFinite(value) ? Math.max(0, Math.min(100, value)) : 0;
    }

    public void copyFrom(StoryProgress source) {
        if (source == this) return;
        chapter = source.chapter; initialized = source.initialized; hasSite = source.hasSite;
        dimension = source.dimension; x = source.x; y = source.y; z = source.z;
        resonance = source.resonance; dissonance = source.dissonance; encounter = source.encounter;
        scenes.clear(); scenes.addAll(source.scenes);
        learnedSpells.clear(); learnedSpells.addAll(source.learnedSpells);
        codex.clear(); codex.addAll(source.codex);
        choices.clear(); choices.putAll(source.choices);
        dirty = true;
    }
}
