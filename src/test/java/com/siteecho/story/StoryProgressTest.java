package com.siteecho.story;

import org.junit.jupiter.api.Test;

final class StoryProgressTest {
    @Test void progressionIsOrderedAndRewardsAreIdempotent() { StoryLogicChecks.transitions(); }
    @Test void onlyImplementedTransitionsAreAccepted() { StoryLogicChecks.exhaustiveRules(); }
    @Test void prototypeStagesKeepTheirMeaning() { StoryLogicChecks.legacyStages(); }
    @Test void respawnCopiesProgressWithoutSharedCollections() { StoryLogicChecks.respawnCopy(); }
    @Test void resourcesAreBoundedAndSyncTracksChanges() { StoryLogicChecks.boundedState(); }
    @Test void persistencePreservesAllFields() { StoryNbtChecks.roundTrip(); }
    @Test void oldSavesUpgradeOnlyOnce() { StoryNbtChecks.migration(); }
    @Test void corruptedValuesHaveSafeDefaults() { StoryNbtChecks.malformedData(); }
    @Test void pulseCostsAndFailedCastsAreAtomic() { SpellChecks.costs(); }
    @Test void spellSettingsHaveSafeLimits() { SpellChecks.badValues(); }
}
