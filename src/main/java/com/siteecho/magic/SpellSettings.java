package com.siteecho.magic;

import com.siteecho.story.StoryProgress;

/** Data validation shared by loading and tests. Limits protect servers from unsafe datapack values. */
public record SpellSettings(float resonanceCost, float dissonanceCost, double radius, int durationTicks, int cooldownTicks) {
    public static final SpellSettings DEFAULT_PULSE = new SpellSettings(20, 8, 12, 100, 80);
    public SpellSettings {
        if (!Float.isFinite(resonanceCost) || resonanceCost < 0 || resonanceCost > 100 ||
            !Float.isFinite(dissonanceCost) || dissonanceCost < 0 || dissonanceCost > 100 ||
            !Double.isFinite(radius) || radius < 1 || radius > 32 ||
            durationTicks < 1 || durationTicks > 1200 || cooldownTicks < 1 || cooldownTicks > 1200)
            throw new IllegalArgumentException("Pulse values are outside supported bounds");
    }

    /** An unsuccessful cast must not consume resources or teach the spell. */
    public boolean tryCast(StoryProgress state) {
        if (state.resonance() < resonanceCost) return false;
        state.setResources(state.resonance() - resonanceCost, state.dissonance() + dissonanceCost);
        return true;
    }
}
