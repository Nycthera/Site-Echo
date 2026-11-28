package com.siteecho.story;

import java.util.Optional;

/** Pure progression rules. World interaction validates location, actor and inventory first. */
public final class StoryStateMachine {
    private StoryStateMachine() {}

    public static Optional<StoryChapter> next(StoryChapter chapter, StoryTrigger trigger) {
        StoryChapter target = switch (chapter) {
            case PROLOGUE -> trigger == StoryTrigger.TRACE_SIGNAL ? StoryChapter.SECURITY : null;
            case SECURITY -> trigger == StoryTrigger.OPEN_SEAL ? StoryChapter.BREACH : null;
            case BREACH -> trigger == StoryTrigger.DEFEAT_BREACH ? StoryChapter.CORE_RECOVERY : null;
            case CORE_RECOVERY -> trigger == StoryTrigger.RECOVER_CORE ? StoryChapter.INTERLUDE : null;
            case INTERLUDE -> null;
        };
        return Optional.ofNullable(target);
    }

    public static StoryChapter fromLegacyStage(int stage) {
        return switch (stage) {
            case 1 -> StoryChapter.SECURITY;
            case 2 -> StoryChapter.BREACH;
            case 3 -> StoryChapter.CORE_RECOVERY;
            case 4 -> StoryChapter.INTERLUDE;
            default -> StoryChapter.PROLOGUE;
        };
    }
}
