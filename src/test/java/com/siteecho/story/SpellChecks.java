package com.siteecho.story;

import com.siteecho.magic.SpellSettings;

public final class SpellChecks {
    private static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
    public static void costs() {
        StoryProgress state = new StoryProgress();
        SpellSettings spell = SpellSettings.DEFAULT_PULSE;
        check(spell.tryCast(state), "A full meter must allow Pulse");
        check(state.resonance() == 80 && state.dissonance() == 8, "Pulse spends Resonance and adds Dissonance");
        state.setResources(19, 98);
        check(!spell.tryCast(state), "A player with too little Resonance cannot cast");
        check(state.resonance() == 19 && state.dissonance() == 98, "A failed cast must not modify meters");
        state.setResources(20, 98);
        check(spell.tryCast(state) && state.resonance() == 0 && state.dissonance() == 100, "Exact cost works and Dissonance is bounded");
    }
    public static void badValues() {
        try { new SpellSettings(Float.NaN, 8, 12, 100, 80); throw new AssertionError("NaN accepted"); }
        catch (IllegalArgumentException expected) { }
        try { new SpellSettings(20, 8, 1000, 100, 80); throw new AssertionError("Unbounded radius accepted"); }
        catch (IllegalArgumentException expected) { }
        try { new SpellSettings(20, 8, 12, 0, 80); throw new AssertionError("Zero duration accepted"); }
        catch (IllegalArgumentException expected) { }
    }
    public static void main(String[] args) { costs(); badValues(); System.out.println("PASS: Pulse cost and datapack safety checks"); }
}
