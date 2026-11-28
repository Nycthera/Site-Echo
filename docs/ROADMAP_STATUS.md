# Roadmap and implementation status

The design source is [Site Echo: The Hollow Signal – Master Design Plan](../Site%20Echo%20The%20Hollow%20Signal%20%E2%80%93%20Master%20Design%20Plan.md). This file is the working checklist: it distinguishes implemented work from planned work and defines what must be verified before a phase is called complete. Keep the mod ID `siteecho` to preserve registry IDs and saves. The displayed title is **Site Echo: The Hollow Signal**.

## Release direction

- **Current target:** Forge 1.20.1, Forge 47.4.28, Java 17.
- **Vertical-slice goal:** a polished, playable opening through the first two chapters, with reliable saves, optional SCP compatibility, readable lore, and one original boss. Later chapters remain gated until this slice is stable.
- **Priority rule:** correctness, save safety, accessibility, and a complete player-facing loop take precedence over adding more systems.
- **Status vocabulary:** *Implemented* means code exists; *Verified* means the listed test evidence exists; *Planned* means not yet implemented. A phase is complete only when its exit criteria are met.

## Phase 0 — stabilization

| Task | Status and evidence |
| --- | --- |
| Review baseline standalone/SCP launch | The existing 2026-11-27 `run/logs/latest.log` shows a successful SCP session: facility start at 21:01:52, Relay Nine at 21:02:05, seal opened at 21:02:31, breach defeated at 21:02:47, core reward at 21:02:51, then clean world save/shutdown. This is evidence for the **previous prototype**, not for the new refactor. |
| Rendering and placement regression | Previous fixes retained. No missing Site Echo model errors in that log. Visual confirmation from a fresh launch still required. |
| Capability-backed player state | Implemented in `story/StoryCapabilities`, `StoryProgress`, and `StoryNbt`, including versioned NBT and one-time legacy migration. |
| Chapter state machine | Implemented with named states and explicit triggers. Out-of-order events and duplicate completion rewards are rejected. Current content ends at an interlude after Chapter II, rather than claiming the entire story is complete. |
| Client synchronization | Server-only `SimpleChannel` snapshots; login, respawn, dimension changes, journal use and dirty state updates. No client packet can grant progression. |
| Player lifecycle | Provider state copied on death/End-return even if Forge invalidated the original capability. Old NBT is retained for rollback and ignored after migration. |
| Encounter persistence | Entity UUID tracked. Defeats are saved in world data if the investigator is offline and applied on login; online investigators can receive completion from another dimension. |
| Regression tests | Eight logic/NBT suites pass through `tools/check_java.py`; the same checks have JUnit wrappers for Gradle/CI. Java compilation and asset validation pass. |
| Forge GameTests | The dedicated Forge test server passed three tests on 2026-11-27: facility objectives, invalidated-player cloning, and Pulse's reveal, costs, unlock and cooldown. |
| SCP launch after refactor | The 23:18–23:22 session on 2026-11-27 started with [CS] SCP installed. The investigator died during the breach, subsequently defeated it, recovered the core, received the blade and saw the interlude. This covers one respawn path; migration, reload, dimensions, codex screens, standalone mode and multiplayer remain to be tested. |
| [CS] SCP keycards | Level 0–6 and omni item IDs from the installed JAR are optional entries in the keycard tag; in-game verification pending. |
| GitHub Actions | Build, JUnit, asset checks, dedicated GameTests and artifact upload workflow written. It has not been run on GitHub; this directory has no connected repository configured. |

Gradle 8.8 can run with approved access to the local cache. The standalone dedicated GameTest server and the JUnit build passed on 2026-11-27. The remaining client, migration, multiplayer and SCP keycard playtests below are still required before Phase 0 is fully verified.

## Phase 1 — foundation and vertical slice (in progress)

- Read-only Field Codex screen with Objectives, Lore, Bestiary and Spells tabs.
- Lore unlocks when the actual Site Echo written books are opened; Bestiary unlocks after the breach.
- Pulse is cast with a Tuning Fork, learned on first use, and reveals nearby living creatures. Its range, costs, duration and cooldown are datapack values with safety limits. Resonance and Dissonance persist in the player capability and appear on an optional HUD; Sigil Floor or the Echo Core recharges Resonance while darkness and light change Dissonance. The Gradle build, unit tests and dedicated in-world Pulse test passed; the SCP client loaded its assets successfully. A hands-on client playtest of the meters and recharge is still required. Environmental penalties, hallucinations and noise-sensitive mob reactions are not implemented.
- Optional ambient-audio setting with written cues retained; SCP compatibility toggle.

### Planned work

- [ ] Replace the Vindicator placeholder with the original GeckoLib Echo Breach, with readable telegraphs, phase transitions, defeat recovery, loot, sounds, and a bestiary entry.
- [ ] Complete the opening gameplay loop: tutorialized signal discovery, security/keycard, breach encounter, core interaction, journal recap, and a clear chapter-end state.
- [ ] Add the forest-to-Relay Nine opening: notebook-led destination, authored receiver/log discoveries, a sustained dead-air transition, footsteps, and the first voice calling the Investigator by name.
- [ ] Make the Relay Nine-to-Site Echo pursuit frightening but survivable: use route cues and escalating audio/visual tells, keep the pursuer mostly unseen, and provide a recovery path if the player hides or doubles back.
- [ ] Add Hush as the second spell and a distinct high-band attack (Static Lance) only after spell costs, cooldowns, noise, and Dissonance are balanced together.
- [ ] Add a simple Echo Staff and Sigil Chalk prototype with clear recipes, durability/charges, feedback, and Codex instructions.
- [ ] Convert Relay Nine to a jigsaw worldgen structure while retaining a permission-gated test command and deterministic test placement.
- [ ] Add one stalker prototype only after its audio cues, counterplay, safe-room rules, and intensity settings pass playtests.
- [ ] Prototype one Phase 1 mechanic at a time. Recommended order: Dead Air room behavior, facility alert states, then a small fuse/power puzzle. Keep the rest in the design catalog until each prototype proves fun and understandable.
- [ ] Finish the manual gate below for standalone, optional SCP, save/rejoin, death/respawn, dimension transfer, and two-player progression.

### Exit criteria

- [ ] The opening can be completed from a new world without operator commands or external mods.
- [ ] The Echo Breach is original, recoverable after interruptions, and cannot award duplicate progression/rewards.
- [ ] A clean dedicated server starts without client classes or optional-mod dependencies.
- [ ] All required client assets load; no missing model/texture/sound errors for the slice.
- [ ] Save/rejoin and death/respawn preserve chapter, site coordinates, lore, and encounter state.
- [ ] A fresh player can understand objectives, spell costs, and boss counterplay without reading external documentation.
- [ ] The playtest checklist is completed and remaining issues are recorded before phase sign-off.

The Vindicator remains a placeholder until the boss milestone is complete. GeckoLib remains optional during foundation work and becomes required only when the custom animated boss is shipped; update dependency metadata and installation instructions at that point.

## Phase 2 — Archive and Infirmary chapters (planned)

- [ ] Build Chapter III as a complete objective chain with at least two archive rooms, authored logs, an observation/rearrangement puzzle, and a reliable reset path.
- [ ] Implement the Archivist boss with a readable puzzle-to-combat transition, bounded room changes, and solo-friendly counterplay.
- [ ] Add the Standing Patient as a low-risk teaching encounter before introducing the Chairwarden.
- [ ] Implement the Empty Chair choice as persistent player state, explain its cost before confirmation, and cover both branches in later story logic.
- [ ] Add Chairwarden as an optional/branch encounter; test look-away behavior, accessibility settings, and recovery if it despawns.
- [ ] Add a chapter-specific Hush or utility spell tutorial and a bestiary research loop.
- [ ] Add Tuning Table and Resonance Altar only when upgrade and crafting needs are established; document recipes and prevent resource soft-locks.
- [ ] Introduce one small worldgen outpost after structure placement, loot, and performance tests are in place.

### Exit criteria

- [ ] Chapters III–IV can be completed in order, with both chair choices saved and reflected in the Codex.
- [ ] Boss/encounter retries do not duplicate rewards or strand progression.
- [ ] Structures generate within documented limits and do not overwrite protected player builds.
- [ ] New lore, recipes, and mobs work in a clean instance with no SCP mods.

## Phase 3 — Generator and Hollow (planned)

- [ ] Build the generator chapter around a central control room and multiple remote generators: travel out, activate one, return to route its power, then choose the next run.
- [ ] Give generator trips distinct hazards, shortcuts, and escalating Listener pressure; alter lighting, maps, and radio messages as power returns.
- [ ] Persist each completed generator so death, leaving the world, or server restart never resets the full complex; make failure costly through a short recovery or resource loss instead.
- [ ] Implement the generator chapter as a bounded power-routing puzzle with a non-timed accessibility option and clear failure recovery.
- [ ] Add The Listener only after noise sources are consistent, audible, configurable, and testable; ensure silence tools have visible feedback.
- [ ] Create a versioned Hollow dimension with return/safety rules, spawn points, portal gating, and server restart tests.
- [ ] Build a small Hollow vertical slice (entry, one exploration loop, one puzzle, one return path) before expanding its palette or map.
- [ ] Add Recordings as bounded, server-authoritative playback entities; cap recordings per player/chunk and test cleanup on unload/death.
- [ ] Implement Officer Vale as a story encounter with explicit branch outcomes and a non-combat path.
- [ ] Add Static Wraith or Mimic only if the existing threat roster remains readable; avoid introducing several hunters at once.
- [ ] Add ambient audio with intensity controls, subtitle cues, and no reliance on audio alone for critical information.

### Exit criteria

- [ ] Players can enter and leave the Hollow without losing inventory or becoming trapped by a failed portal.
- [ ] Dimension data, chapter choices, and encounter state survive save/restart and multiplayer transfer.
- [ ] Recording playback has strict entity/tick limits and does not create unbounded world work.
- [ ] Audio and visual effects respect accessibility settings.

## Phase 4 — Finale and release candidate (planned)

- [ ] Implement the Choir as a multi-phase boss whose attack cues and counterplay are teachable before the final fight.
- [ ] Implement Silence, Conduct, and Sever endings as distinct, persistent outcomes; explain irreversible effects before the player commits.
- [ ] Add a world backup/migration note for any ending that changes global world state or disables magic.
- [ ] Add only a small post-game loop after all endings work; keep it optional and bounded.
- [ ] Run balance sessions in solo and multiplayer; tune spell economy, encounter duration, death recovery, and alert/noise escalation.
- [ ] Complete accessibility options (reduced flashes, intensity presets, subtitle/cue clarity, audio toggles) and localization scaffolding.
- [ ] Complete optional SCP integration checks against absent, present, and mismatched dependencies; keep the base mod playable alone.
- [ ] Produce a release checklist, supported-version matrix, license/attribution review, changelog, screenshots, and clean-instance installation test.

### Exit criteria

- [ ] All seven chapters and three endings are completable on a clean save and survive reload.
- [ ] No known progression blockers remain; remaining bugs are documented with severity and workarounds.
- [ ] Build artifact is tested in a clean Forge profile and on a dedicated server.
- [ ] Dependency, license, and content claims match the published artifact.

## Phase 5 — publish and maintain (planned)

- [ ] Publish versioned artifacts and source/build instructions on selected mod platforms.
- [ ] Triage reports by reproducibility, severity, and supported version; publish known issues.
- [ ] Use compatibility branches or separate releases for Minecraft updates; do not silently change supported versions.
- [ ] Back up release metadata and retain reproducible source tags.
- [ ] Consider a 1.21.x port only after the 1.20.1 release has a stable maintenance baseline.

## Additional feature backlog (uncommitted)

These are candidates, not promises. Promote a feature into a phase only after the slice is stable and its cost, player benefit, and test strategy are clear.

- **Research board:** combine discovered logs and sound samples into evidence chains that unlock hints, optional routes, or boss weaknesses.
- **Safe-room restoration:** let players restore a limited number of rooms; restored lighting and storage provide a persistent navigation anchor.
- **Environmental storytelling set:** reusable props, incident markers, power states, and small variations that make repeated structures feel authored.
- **Field equipment progression:** lantern fuel, recorder media, grounding tools, and repair items with clear tradeoffs and no mandatory inventory clutter.
- **Accessibility presets:** Calm, Standard, and Intense presets that tune hallucinations, flashing, audio pressure, and stalker aggression independently.
- **World onboarding:** an optional first-run guide, objective reminder, and `/siteecho help` page that explains controls and recovery commands.
- **Structure variants:** modular room pools for security, archive, and generator layouts, with deterministic seeds for bug reports.
- **Co-op roles by playstyle:** optional support interactions (shared cues, rescue/revive, coordinated tuning) without requiring a fixed party size.
- **Admin diagnostics:** permission-gated commands to inspect story state, locate a site, reset a stuck encounter, and export concise debug data.
- **Datapack authoring kit:** documented schemas and sample packs for spell tuning, tags, lore entries, and structure loot.
- **Performance telemetry for development:** debug-only counters for active custom mobs, recording entities, and per-tick scans; never collect player data.
- **Cosmetic customization:** journal covers, lantern styles, and HUD placement that do not affect gameplay balance.

## Current runtime gate

1. Run `./gradlew test runGameTestServer` for JUnit and dedicated structure/lifecycle checks.
2. Run `./gradlew runClient -PwithScp`; repeat once without `-PwithScp` to check standalone behavior.
3. Open the existing completed test world. `/siteecho status` should show the interlude; the Field Journal should open the codex with the correct site coordinates. No duplicate blade reward should be issued.
4. In a new world, complete security → breach → core. Open each recovered log and check its Lore entry.
5. Save/rejoin, die/respawn, and transfer dimensions. Verify objective, coordinates, lore, and scene flags survive. For multiplayer, have a second player finish the breach while the investigator is away/offline, then verify their objective updates.
6. Set `ambient_audio = false` in `run/config/siteecho-client.toml` and verify optional sounds stop but written cues remain.

Complete this gate before treating the vertical slice as stable or expanding the threat roster. Archive/infirmary chapters, other mobs and bosses, the Hollow dimension, endings, post-game content, and publishing remain planned; do not describe the current mod as a full seven-chapter release.
