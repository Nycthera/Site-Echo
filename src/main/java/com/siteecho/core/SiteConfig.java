package com.siteecho.core;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SiteConfig {
    public static final ForgeConfigSpec COMMON;
    public static final ForgeConfigSpec CLIENT;
    public static final ForgeConfigSpec.BooleanValue SCP_COMPAT;
    public static final ForgeConfigSpec.BooleanValue AMBIENT_AUDIO;
    public static final ForgeConfigSpec.BooleanValue SHOW_METERS;
    static {
        ForgeConfigSpec.Builder common = new ForgeConfigSpec.Builder();
        SCP_COMPAT = common.comment("Allow encounter/keycard tags to use installed SCP mods.")
                .define("scp_compat", true);
        COMMON = common.build();
        ForgeConfigSpec.Builder client = new ForgeConfigSpec.Builder();
        AMBIENT_AUDIO = client.comment("Play optional atmospheric cues. Written cues remain visible when disabled.")
                .define("ambient_audio", true);
        SHOW_METERS = client.comment("Show the Resonance and Dissonance meters after learning Pulse.")
                .define("show_meters", true);
        CLIENT = client.build();
    }
    private SiteConfig() {}
}
