package com.siteecho.story;

/** Stable names are stored on disk; never persist enum ordinals. */
public enum StoryChapter {
    PROLOGUE("prologue"), SECURITY("security"), BREACH("breach"),
    CORE_RECOVERY("core_recovery"), INTERLUDE("interlude");

    private final String id;
    StoryChapter(String id) { this.id = id; }
    public String id() { return id; }
    public String objectiveKey() { return "story.siteecho.objective." + id; }

    public static StoryChapter fromId(String id) {
        for (StoryChapter value : values()) if (value.id.equals(id)) return value;
        return PROLOGUE;
    }
}
