# Stabilization findings

## External SCP recipe errors — open, non-blocking for Site Echo's current story

Evidence: `run/logs/latest.log`, 2026-11-27 at 20:54:08 and subsequent world reloads. `[CS] SCP 1.1.4.3` defines `csscp:scp914_1to1_blue_medkit` and `csscp:scp914_1to1_medkit` recipes that reference the missing item `csscp:blue_medkit`. The game continued and Site Echo's story completed afterward. These recipes and their missing item belong to the external SCP mod; its JAR has not been edited.

Other external warnings include unrecognized recipe-book categories and a missing `csscp:facility_spawns` biome tag. These do not establish that all SCP features work. Record a separate focused compatibility pass before release.

## Source fixes awaiting runtime confirmation

- Migration from raw player NBT to the new capability; death/respawn and dimension transfers.
- Server-to-client codex updates, including entering a second world without stale client state.
- Boss defeat while the investigator is offline or in another dimension.

## Remaining prototype limitations

- Echo Breach is still a renamed Vindicator until the Phase 1 GeckoLib implementation.
- Structures are command-generated; natural jigsaw generation is pending.
- Encounter recovery checks loaded entities. An old encounter left in an unloaded distant chunk could coexist with a replacement; the custom boss needs site confinement/activation rules before release.
- Chapter III onward, resource gameplay, spells and the mechanics catalog are pending.
