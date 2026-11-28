# Site Echo: The Hollow Signal – Master Design Plan

*Forge 1.20.1 (47.4.28), Java 17. A horror-story mod with a resonance-magic system, built on the existing Site Echo project and optionally integrated with \[CS\] SCP.*

## 1. Project snapshot and scope

The project targets Forge 1.20.1 (47.4.28) and Java 17. Its current implementation includes a command-started story, a generated Site Echo facility, Relay Nine test placement, original blocks and items, optional SCP tag hooks, a player capability with versioned NBT migration, a chapter state machine, server-to-client story synchronization, a Field Codex, and the Pulse spell prototype. The playable story currently reaches an interlude after the security and breach chapters.

The breach enemy is still a Vindicator placeholder. Relay Nine and Site Echo are command-generated rather than natural world-generation structures. Later chapters, the custom boss, full magic roster, Hollow dimension, three endings, and post-game content remain planned. See [the implementation roadmap](docs/ROADMAP_STATUS.md) for current evidence and phase gates. Design catalog entries are proposals, not implemented features.

## 2. Pillars

1. **Dread over jump scares.** Sound, light, absence and implication do most of the work. Loud scares are rare and toggleable.
2. **Magic that costs something.** Resonance magic is powerful but draws attention, raises Dissonance, and can be heard by the things that hunt you.
3. **A mystery you assemble.** Lore lives in logs, recordings, environmental details and NPC echoes, not exposition dumps.
4. **Playable alone, richer with friends.** The mod is self-contained; SCP and other mods only add flavor.
5. **Original IP first.** Setting, mobs, art and writing are original. SCP content is used only through installed mods and with attribution.

## 3. Inspiration and what we take from each

These are reference points from my own knowledge of popular 1.20.1-era mods. I have not re-verified current versions for this plan, so check each before relying on it.

| Reference | What to learn from it |
| --- | --- |
| The Graveyard | Ruined, themed structures; atmospheric ambient mobs; lore through environment |
| The Man From The Fog | Slow stalking dread; cues before the encounter |
| Eyes in the Darkness | Threats that exist only in darkness; light as a defense |
| Born in Chaos | Large horror mob roster; night-time pressure; boss structure |
| Mowzie's Mobs and Cataclysm | Animated, readable boss fights with telegraphed moves |
| Iron's Spells 'n Spellbooks | Spell schools, mana, scroll and staff progression, UI polish |
| Ars Nouveau and Hexerei | Ritual-style crafting, glyph and altar workflows |
| Blood Magic and Occultism | Sacrifice and risk-reward magic, ritual setups |
| Alex's Caves | Biome-scale set pieces and unusual environments |
| \[CS\] SCP and SCP: Facility | Containment aesthetics, keycards, facility blocks, anomalous mobs |

External inspirations beyond Minecraft: Amnesia (sanity and light), Alien: Isolation (stalker AI), Control (inverted institutional space), Signalis and Silent Hill (liminal dread, signal motifs).

## 4. Premise and lore

### The setting

Site Echo was a remote research post studying **the Signal**: a resonance that preserves moments of memory in stone, metal and people. Researchers called it "Echo." It does not send messages. It *replays* them, and later it learned to replay *people*.

### The secret

The Signal is a fragment of something older, **the Choir**: a collective of recorded minds that were never allowed to end. It wants an audience, and it wants a conductor. Officer Vale, the last guard at Site Echo, realized that the only way to silence it is to give it the one thing it cannot replay: **a moment nobody remembers.** She failed, and became part of the broadcast.

### The player

You are the Investigator: someone whose footsteps Site Echo recorded *before you arrived* (Recording 00). Every chapter deepens the question of whether you are following the signal or it is following you.

### Themes

Memory as haunting; institutions that file away what they cannot face; the difference between remembering and being replayed.

## 5. Story structure (seven chapters)

Chapters 1 and 2 already exist in prototype form and are rebuilt in Phase 1.

### Prologue – Dead Air

The Investigator wakes in an unfamiliar forest at dusk. Their field notebook is already in their pack, open to a page in their own handwriting: **“Relay Nine. Recover the last transmission. Do not answer if it uses your name.”** The player does not remember writing it. A rough map and a weak radio bearing point toward Relay Nine; the notebook gives enough direction to proceed without a quest marker, while the Codex can provide an optional hint.

The walk is deliberately ordinary at first: wind, leaves, water, and familiar wildlife. Small details gradually disagree with one another. A trail marker points back the way the player came. A page in the notebook gains a line when reopened. A distant light appears between trees, then is gone when approached. These events establish that the Signal can alter records and perception before it can be seen.

### Chapter I – Dead Air (Relay Nine and Site Echo)

Relay Nine is a cramped, abandoned listening post. The player finds a dead operator, a damaged receiver, a hand-drawn route to Site Echo, and a recording log from Officer Vale. The receiver plays a short distress call that ends with a few seconds of impossible silence. The station contains useful supplies and a hint that the route to Site Echo is safer before full dark, but no weapon that makes the trip trivial.

On leaving Relay Nine, the forest loses all ambient sound at once. Wind, water, footsteps, and animal calls stop. Let the silence last long enough that the player notices it. Then footsteps begin behind them: first slow and distant, then quickening whenever the player moves. A voice from the trees calls the Investigator by name. It sounds human and frightened, and asks them to wait. Looking back reveals no one. Looking forward, a silhouette briefly stands on the path ahead. The notebook now contains a fresh warning in the player's handwriting: **“Keep walking. It is learning the distance.”**

The sequence is a pursuit of uncertainty, not an unavoidable early death. The player can keep moving toward Site Echo, use the notebook's bearings, and reach a lit perimeter shelter. If they turn back or hide, the footsteps circle the area and the voice changes to repeat a line from the Relay Nine recording. The pursuer is never fully shown in this chapter. Arrival at the facility breaks the silence abruptly with a failing alarm and a single banging security door.

Inside Site Echo, the player searches security for the keycard and reads Vale's last log. The facility feels recently abandoned despite dust and decay: a chair is still rocking, a door shuts ahead, and the intercom announces the player's arrival using a timestamp from before they reached Relay Nine. The player learns that the facility has recorded their footsteps before. The chapter ends when the inner seal opens.

### Chapter II – The Breach

The first direct fight is with **the Echo Breach**, an original animated boss (see section 8). Before the encounter, the player hears the familiar footsteps on the other side of the seal. The boss begins by repeating the player's movement rhythm, then adapts to repeated tactics. Attacks are severe but clearly telegraphed; cover, the Resonance Blade, and later spell counterplay provide options. The Echo Core awakens when the Breach is defeated. The notebook adds a line the player did not write: **“It followed the route you were given.”**

### Chapter III – The Archive of Names

A maze-like archive where shelves rearrange when not observed. The player discovers that names in the archive include their own. Introduces **Sigil Chalk** and the first spell, *Pulse*. Boss: **The Archivist**.

### Chapter IV – The Empty Chair (Infirmary)

Patients stand in circles around empty chairs. Introduces **Standing Patients**, the **Sanity (Dissonance) meter** at full strength, and the spell *Hush*. Choice: remove the chair or sit in it. Both are valid and branch later events.

### Chapter V – Generator Annex and the Descent

The route to the Hollow is sealed behind a dead power grid spanning a huge generator complex. The player reaches a central control room containing a site map, a manual starter, a bank of dead monitors, and a route board for multiple remote generators. The room is a temporary anchor, not a safe room: its emergency lamps run on reserve power, and something periodically crosses the corridors outside.

The player must start each generator separately and return to the central control room between runs to route its output. Generator One is the tutorial run, close enough for the player to learn the layout and hear The Listener react to machinery. Later generators are farther apart and introduce different hazards: a flooded cable passage, a service bridge with failing lights, and a maintenance maze where signs and the notebook's map do not always agree. Each trip has a distinct objective and a shortcut or hiding option to discover. The player chooses the order for later generators, so the complex becomes a route-planning problem rather than one long linear sprint.

Once a generator is started, it cannot simply be switched off by the threat. However, it makes a loud startup cycle that gives The Listener a clear sound source and a window to approach. During each return, the player must use landmarks, light, doors, and silence tools to make it back. The central room changes as power comes online: monitors show a figure standing behind the Investigator, the facility map gains corridors that are not physically present, and the intercom counts down generators that have not yet been activated. The voice from the forest returns over the radio and offers directions that are almost, but not quite, correct.

The sequence is intended to feel urgent and frightening without relying on a harsh real-time timer. Pressure comes from a pursuing threat, changing routes, limited light/fuel, and noisy machinery. Checkpoints at the central room preserve completed generator progress. Death or a failed run should cost resources or require a short recovery trip, never erase all generator progress. When the final circuit is routed, the service shaft opens and the player descends into the Hollow.

### Chapter VI – The Hollow

A new dimension: an inverted, flooded, mirrored copy of the facility. Recordings of past players and NPCs act out events in the background. The Hollow Chapel houses the **Conductor's Baton**.

### Chapter VII – The Choir

Final multi-phase boss. Three endings depend on how the player used magic and the choices from chapters IV and VI:

- **Silence:** destroy the Echo Core. The world quiets; magic is lost on that save. Hard-won, bittersweet.
- **Conduct:** take the baton. You gain a powerful late-game spell school but gain a permanent passive whisper and stronger Dissonance effects.
- **Sever:** a sacrificial, cooperative-friendly ending that traps the Choir in the Hollow and leaves a persistent, optional endgame zone.

### Epilogue

Post-game: Relay stations begin broadcasting new coordinates (repeatable lighter encounters), and wandering **Recordings** of the player appear in the Overworld.

## 6. Core systems

### 6.1 Dissonance (sanity)

A per-player meter that rises in darkness, near anomalies, after casting, and from reading certain lore. It falls near light, safe rooms, calm music (Music Disc analogue: **Tuning Tapes**), and rest.

| Level | Effects |
| --- | --- |
| Calm (0–25%) | None |
| Uneasy (25–50%) | Fake footsteps, subtle UI flicker, distant whispers |
| Fraying (50–75%) | False chat lines from "Vale," shadow figures at the edge of view, mild screen distortion |
| Fractured (75–100%) | Hallucinated mobs (harmless and flagged), compass spins, spells misfire, real Hush-sensitive mobs sense you |

Players can disable visual and audio hallucinations in config. Gameplay effects remain.

### 6.2 Resonance (mana)

A second meter, regenerating slowly when standing on **Sigil** floors or near an Echo Core, and quickly near an **Attuned Altar**. Casting spends Resonance and adds a short *noise value* that nearby mobs can detect.

### 6.3 Noise and silence

Many mobs hunt by sound. Sprinting, mining, spell casting, doors and Recorder playback produce noise. **Silence** (sneaking, wool, Dampener items) is a real tactic.

### 6.4 Light

Most horror mobs are weakened or repelled by the **Frequency Lantern**, which uses a fuel item. Lanterns also draw out certain mobs: light is a tool, not a safe button.

### 6.5 Persistent story state

Move from raw NBT ints to a Forge **capability** (`StoryProgress`) saved with the player, synced via a `SimpleChannel` packet to the client. Fields: chapter, choice flags, Dissonance, Resonance, learned spells, unlocked codex entries.

### 6.6 Codex

A journal replacing the current Field Journal output: tabs for Objectives, Lore (collected logs), Bestiary, Spells. Entries unlock on discovery. Items stay simple; the UI is a screen.

## 7. Magic: Resonance Casting

### 7.1 Concept

Spells are *frequencies*. The player attunes to three bands, each with its own identity.

| Band | Theme | Typical effect |
| --- | --- | --- |
| **Low** | Weight, protection, ground | Shields, knockback, terrain effects |
| **Mid** | Voice, perception, control | Detection, illusion, silencing |
| **High** | Edge, piercing, light | Damage, lightning, cutting |

### 7.2 Casting methods

1. **Staffs and Tuning Forks:** quick, reusable items with fixed spell slots.
2. **Sigil Chalk:** draw circles on the ground for area or ritual spells. Chalk wears off and attracts attention.
3. **Spell Tapes:** consumable scrolls that store a one-off cast, recorded with the **Recorder** at an Attuned Altar.

### 7.3 Spell roster (initial 12, expandable)

| Spell | Band | Effect |
| --- | --- | --- |
| Pulse | Mid | Reveals living entities and hidden blocks in a radius for a few seconds |
| Hush | Mid | Creates a small zone of silence; noise-sensing mobs lose you |
| Anchor | Low | Plants a rooted ward; blocks teleport-style movements of anomalies |
| Bulwark | Low | Temporary damage-absorption shell, costs Dissonance on break |
| Tremor | Low | Shockwave knocks back and stuns |
| Mirror | Mid | Spawns a decoy Recording that draws mobs |
| Static Lance | High | Piercing beam, ignores some armor |
| Overtone | High | Chain lightning between nearby enemies |
| Unmake | High | Heavy single-target burst; large Dissonance cost |
| Chorus | Mid | Brief ally-buff aura for the party |
| Rewind | Mid | Returns the player to their position 5 seconds ago |
| Conductor's Hand | All | Late game: command nearby Recordings to fight for you |

### 7.4 Risks of magic

- Every cast adds noise and Dissonance.
- Overcasting causes **Feedback**: random misfire effects at high Dissonance.
- Certain mobs *feed* on Resonance, so spamming spells against them is punished.

### 7.5 Progression

Unlock spells through chapters, codex discoveries, boss drops and **Attunement Trials** (optional mini-challenges inside structures). The Conduct ending unlocks the final school.

## 8. Bestiary

All mobs get GeckoLib models and animations, a bestiary entry, custom sounds, and config-adjustable spawn rules.

### 8.1 Ambient and minor

| Mob | Behavior | Counterplay |
| --- | --- | --- |
| **Static Wisp** | Floats near electronics, shocks on touch | Rubber (insulation) armor, water bucket |
| **Cable Crawler** | Crawls along ceilings and drops on lit players | Look up (Pulse), blades |
| **Hollow Hound** | Pack hunter, drawn to noise | Hush, torches, doors |
| **Standing Patient** | Stands motionless in circles; wakes if the circle is broken or lights go out | Leave the circle intact, kill from outside |
| **Recording** (player echo) | Replays something the player did earlier (mines, walks, fights) | Interrupt it, Unmake |

### 8.2 Hunters

| Mob | Behavior | Counterplay |
| --- | --- | --- |
| **The Listener** | Stalker that reacts to noise only; cannot see | Stay silent, use Hush, lure with Recorder |
| **Mimic** | Copies the player's voice cues, sometimes lures into traps | Verify with Pulse; it has no heartbeat |
| **Chairwarden** | Mini-boss, appears when a chair is moved or sat in; immune while you look at it | Mirror/Anchor, break line of sight |
| **Static Wraith** | Teleporting spirit that targets Resonance holders | Bulwark, keep Resonance low |

### 8.3 Bosses

1. **The Echo Breach** (Chapter II): a heavy, containment-suit-shaped husk that replays attack patterns it saw from you. Phases: melee, then mirrored moves, then a shockwave.
2. **The Archivist** (Chapter III): a tall librarian that rearranges the room. Fight is a puzzle: find the true book to expose it.
3. **Officer Vale** (Chapter VI): not an enemy at first. A tragic encounter; the player can calm or fight her, affecting the ending.
4. **The Choir** (Chapter VII): a multi-phase fight across the Hollow Chapel with voices as attacks (three-part harmony mechanic: interrupt each voice in order).

### 8.4 SCP integration (optional)

Use the existing tag approach: datapack lists of allowed SCP entities/items. Planned compat features:

- Substitute \[CS\] SCP mobs as *random breach events* in Site Echo, only if killable.
- Mark specific \[CS\] SCP entities as "Contained" with Site Echo containment blocks (decorative only).
- Provide recipe and loot-table tags so SCP keycards open Site Echo consoles.
- Provide a `siteecho:scp_compat` toggle in config.

Attribution: if any SCP wiki text is used in books or lore, follow the CC BY-SA terms. The mod's own text stays original.

## 9. Weapons, armor and tools

### 9.1 Weapons

| Item | Type | Notes |
| --- | --- | --- |
| **Resonance Blade** | Sword | Existing; glows targets. Upgrade path adds a high-band slash wave |
| **Tuning Fork Mace** | Mace | Heavy, stuns; strikes ring and carry noise |
| **Silencer Crossbow** | Ranged | Bolts make no noise; weak against armored foes |
| **Harmonic Scythe** | Scythe | Sweeping attack; extra damage on Recordings |
| **Static Lance** | Spear | Throwable; chain lightning when it hits water |
| **Dampener Grenade** | Throwable | Creates a short zone of silence and cancels hostile spells |
| **Echo Staff** | Staff | Holds two spell slots; scales with attunement |
| **Conductor's Baton** | Staff | Final reward; late-game spell school |

### 9.2 Armor sets

- **Containment Suit:** early game; good against shock and static, poor against physical.
- **Quiet Coat:** reduces noise when moving, medium protection.
- **Choir Vestments:** late game; boosts Resonance regen, increases Dissonance gain.

### 9.3 Utility items

| Item | Use |
| --- | --- |
| **Frequency Lantern** | Reveals and repels light-weak mobs; consumes fuel |
| **Recorder** | Records a sound, plays it elsewhere to lure mobs |
| **Sigil Chalk** | Draws circles for rituals and wards |
| **Tuning Tape** | Calming music that lowers Dissonance |
| **Static Dust** | Crafting material from Static Wisps and ruined electronics |
| **Echo Shard** | Magical currency and crafting material from cores and bosses |
| **Hollow Ink** | Crafting ingredient for spell tapes and codex pages |

## 10. Blocks, structures and world

### 10.1 New blocks (beyond the current six)

- **Resonance Altar** (attunement, spell tape recording)
- **Tuning Table** (upgrade and repair for staffs and weapons)
- **Sigil Floor** (regenerates Resonance, glows when active)
- **Signal Beacon** (placeable ward; weakens noise-hunting mobs nearby but attracts others)
- **Static Monitor** (displays disturbing flickers; interactable for lore)
- **Containment Door** (powered door, redstone and keycard variants)
- **Hollow Stone, Hollow Glass, Hollow Water** (dimension materials)
- **Chair of Waiting** (lore block that triggers the Chairwarden under conditions)

### 10.2 Structures

| Structure | Where | Notes |
| --- | --- | --- |
| **Relay Nine** | Overworld surface | Already prototyped; becomes a worldgen structure with loot variants |
| **Site Echo** | Overworld (rare, flat terrain) | Main facility, evolves from the current layout |
| **Radio Tower Outposts** | Hills and plains | Small encounters, Recorders and lore |
| **Abandoned Checkpoint** | Roads and edges of forest | Early loot and Cable Crawlers |
| **Sunken Server Hall** | Ocean shore or lakes | Water-themed lore, Static Wraith nest |
| **The Hollow Chapel** | Hollow dimension | Final dungeon |
| **Echo Mine** | Deepslate layer | Cave structure with Echo Shard veins |

Use Forge/vanilla **jigsaw structures** with template pools so rooms can vary and connect. Keep a command to spawn structures for testing.

### 10.3 Dimension: The Hollow

- Mirror-world of Site Echo built around inverted architecture and low fog.
- Fixed palette (grays, teal, cold light). No sun; sky shows a slow-moving static band.
- Features: flooded corridors, hanging cables, "Recording" re-enactments, a mirrored chapel.
- Entry only through story gates, plus a late-game portal for the post-game zone.

## 11. Audio and visual direction

- **Audio:** layered ambient bed per structure, distant footsteps, radio static, children's voices at low volume, heartbeat tied to Dissonance, a single recurring four-note motif for the Signal. Aim for original audio; use CC0 or self-made sources.
- **Visual:** cold, desaturated palette with cyan signal accents and warning-red emergency lights. Shaders are optional; do not require them.
- **UI:** minimal HUD: two small bars (Resonance, Dissonance), with effects that make the world, not the HUD, feel wrong.
- **Accessibility:** config for reduced flashing, no hallucinated audio, subtitles for important cues, color-blind-safe cues.

## 12. Technical architecture

### 12.1 Code layout

```
com.siteecho
  core/        mod setup, registries, config
  story/       chapter state machine, quest triggers, capability
  magic/       spell registry, casting, noise system, resonance
  entity/      mobs, AI goals, GeckoLib models
  block/       custom blocks, block entities
  item/        weapons, armor, utilities
  worldgen/    structures, jigsaw pools, dimension
  client/      HUD, codex screen, renderers, particles
  network/     SimpleChannel packets
  compat/      SCP tag/datapack helpers
```

### 12.2 Key decisions

- **Spells are data-driven** where possible: JSON for numbers, cooldowns, costs and scaling, with Java handling behavior. This eases balancing and datapack expansion.
- **Story state machine** is chapter-based, with trigger classes (enter area, kill entity, use block, read log). Replaces the current switch statement.
- **Noise system:** a lightweight server-side event bus. Casting, sprinting and blocks emit `NoiseEvent(pos, loudness)`; mobs with `HearingGoal` subscribe.
- **Mob AI:** custom Goals for stalking, mimicry and line-of-sight-conditioned movement. Bosses use phase controllers with telegraphed attacks.
- **Assets:** Blockbench models, GeckoLib animations, generated textures where possible; keep `tools/generate_assets.py` as the source for simple blocks.
- **Dependencies:** GeckoLib required. Curios optional (accessories such as lanterns or charms). \[CS\] SCP optional.
- **Server support:** all gameplay on the logical server; client only renders effects. Test with a dedicated server.
- **Config:** horror intensity (Low, Standard, Brutal), toggle jump scares, hallucinations, structure frequency.

### 12.3 Testing

- Unit-testable pure logic (spell costs, state transitions) with JUnit.
- GameTests (Forge) for structure integrity and basic triggers.
- Manual playtest checklist for each chapter, plus a multiplayer test pass.
- Performance budget: no per-tick world scans; use cooldowns and chunk-aware checks.

## 13. Roadmap

The detailed, status-aware checklist and exit criteria live in [docs/ROADMAP_STATUS.md](docs/ROADMAP_STATUS.md). The phases below describe intended scope; they do not imply implementation is complete.

### Phase 0 – Stabilize

- Establish reproducible standalone and optional SCP development launches.
- Verify rendering, placement, save migration, respawn, dimension transfer, and multiplayer progression.
- Keep CI build, asset validation, JUnit checks, and dedicated GameTests green.
- Preserve the `siteecho` mod ID and define supported dependency ranges.

### Phase 1 – Vertical slice

- Complete the Chapter I–II player loop and replace the Vindicator with the original **Echo Breach** boss.
- Stabilize Dissonance, Resonance, the HUD and Codex; teach mechanics through play.
- Add Hush, then evaluate Static Lance, Echo Staff, and Sigil Chalk as a small coherent spell kit.
- Convert Relay Nine to a jigsaw structure after deterministic test placement is available.
- Prototype additional systems one at a time; do not ship the full mechanics catalog as a single milestone.

### Phase 2 – Archive and Infirmary

- Deliver Chapters III–IV with authored objectives, persistent choices, and recovery paths.
- Introduce the Archivist and one supporting encounter at a time, with documented counterplay.
- Add only spells, crafting stations, and equipment that serve these chapters.
- Add a small number of tested outpost/checkpoint structure variants.

### Phase 3 – Generator and the Hollow

- Deliver the multi-generator complex as a hub-and-return sequence: central control room, remote generator objectives, circuit routing, and persistent checkpoints.
- Escalate The Listener's pursuit and route distortion across trips; provide readable cues, light/silence counterplay, and difficulty/accessibility controls.
- Deliver a bounded Hollow dimension slice before expanding the dimension.
- Add the Officer Vale encounter and persistent outcomes.
- Prototype Recordings with strict entity and tick budgets; add other hunters only if playtests support them.
- Complete an accessibility-aware audio and ambient pass.

### Phase 4 – Finale and release candidate

- Deliver the Choir boss and three tested, persistent endings.
- Add optional post-game content only after the main arc is complete.
- Finish compatibility, balance, performance, multiplayer, accessibility, localization scaffolding, and release documentation.

### Phase 5 – Publish and maintain

- Publish versioned builds with changelogs, dependency guidance, license/attribution review, and reproducible source.
- Triage supported-version issues and maintain a known-issues list.
- Consider a 1.21.x port after the 1.20.1 line has a stable maintenance baseline.

## 14. Risks and mitigations

| Risk | Mitigation |
| --- | --- |
| Scope is very large | Strict vertical slice first; cut Phase 4 post-game before cutting quality |
| Stalker AI feels unfair | Give clear audio cues, safe rooms, and config for aggressiveness |
| Art and audio workload | Blockbench templates, reuse rigs, CC0 audio packs, procedural textures |
| SCP mods change or break | Keep integration tag-based and optional; no hard dependency |
| Licensing confusion | Original content by default; follow CC BY-SA if SCP text is reused |
| Performance in big structures | Pre-built templates, lazy entity activation, limit per-chunk spawns |
| Horror too intense | Intensity presets, toggles, and a calm-mode option |

## 15. Immediate next steps

1. Complete the standalone, SCP, save/rejoin, respawn, dimension, and multiplayer runtime gate in [docs/ROADMAP_STATUS.md](docs/ROADMAP_STATUS.md).
2. Fix any release-blocking regressions found in that gate and keep the evidence current.
3. Prototype the Echo Breach model and telegraphed attacks before expanding the enemy roster.
4. Finish the chapter I–II loop and playtest it with new players who have not read the design plan.
5. Select the next feature only after its player benefit, implementation cost, accessibility impact, and test strategy are clear.

## 16. Custom Mechanics Catalog

These mechanics sit on top of the core systems in section 6 (Dissonance, Resonance, Noise, Light). Each one is designed to make the horror *and* the magic play differently from a standard Minecraft loop. Priority tags: **Core** (ship in the vertical slice), **Mid** (Phase 2–3), **Stretch** (post-launch or cut if scope tightens).

### 16.1 Echo Replay (Core)

The facility records the player's actions inside marked **Replay Rooms**: where you walked, which levers you pulled, what you attacked. After a short delay the room replays your last 30 seconds as a translucent *Recording*.

- **Puzzle use:** stand on a pressure plate, then walk away; your Recording holds it down while you move on. Two Recordings can hold two plates at once.
- **Horror use:** a Recording that replays your mistakes (opening a door, making noise) can pull mobs to places you already left.
- **Limits:** one Recording per Replay Room, cleared on leaving. Casting Mirror adds one extra.
- **Implementation:** record `(tick, position, held item, interaction)` samples in a ring buffer per player per room; a lightweight non-colliding entity plays them back.

### 16.2 Your Name on the Wall (Core)

In the Archive of Names and Hollow areas, mobs can *learn your name* from inscribed walls or books. A named player is tracked through walls by hunters at short range.

- **Gain:** reading certain lore, opening the wrong archive drawer, or a Mimic repeating your name.
- **Counter:** **Redaction Marker** (item) crosses out names on a surface; the spell *Hush* delays tracking; leaving the structure resets it.
- **UI:** a faint ink-stain effect on the HUD edge while you are Named.

### 16.3 Dead Air Zones (Core)

Certain rooms and outdoor patches are **Dead Air**: the Signal cannot reach them, and neither can you.

- Spells fail, the Recorder does not work, and the compass spins.
- Noise-hunting mobs lose track of you, making Dead Air a double-edged safe space.
- Signal Beacons can create small player-made Dead Air bubbles, but they drain fuel.

### 16.4 Facility Alert Level and Lockdown (Core)

Site Echo has an **Alert Level** (Quiet, Watchful, Breach, Lockdown) tracked per facility.

| Level | Trigger | Effect |
| --- | --- | --- |
| Quiet | Default | Normal lighting and doors |
| Watchful | Repeated noise or spell use | Lights shift to amber; patrolling Cable Crawlers wake |
| Breach | A boss or hunter is released | Red emergency lighting; some doors lock |
| Lockdown | Generator failure, or player triggers it | Blast doors seal sections; players must re-route through vents and service tunnels |

Alert drops slowly if the player stays quiet. Lockdown can be used deliberately to trap a mob.

### 16.5 Power Grid and Fuses (Core)

The facility runs on a limited power budget, so doors, lights, monitors and defenses compete.

- Insert **Fuses** at a **Breaker Panel** to route power: open a door, light a corridor, or arm a turret, but never all at once.
- Overloaded circuits spark and add noise.
- Powering the Generator Annex in Chapter V is the culmination, with the whole grid becoming manageable.
- **Implementation:** a block-entity graph with a capped total load; each consumer registers a cost.

For Chapter V, use the central control room as the route-planning hub. Each remote generator is a distinct objective with a readable map marker, an activation cue, and a return path. Starting a unit advances persistent progress immediately; the player returns to the hub to route its circuit before the next unit becomes available. Escalate pressure through sound and changing environmental details, not a short real-world timer. Preserve completed units across death and server restart.

### 16.6 The Empty Chair (Core)

A chair with a faint cyan outline is a **Chair of Waiting**. Sitting in one is a trade.

- **Benefit:** rapidly reduces Dissonance and saves a respawn anchor.
- **Cost:** each use raises a hidden *Waiting* counter. At the threshold, the Chairwarden appears the next time you look away.
- **Choice:** removing the chair (Chapter IV) stops the counter but ends the safe-spot option for that area.

### 16.7 Hold Your Breath (Mid)

A keybind lets the player hold their breath.

- Mobs that hunt by hearing lose you at short range.
- Drains a breath bar; releasing early lets you recover, but running out causes a loud gasp that is added to the noise system.
- Spell casting is disabled while holding breath.

### 16.8 Static Burn and Interference (Mid)

Shock and static damage cause **Static Burn**: a status that scrambles the HUD with interference and blocks Resonance regeneration.

- **Cure:** a **Grounding Rod** placed nearby, or standing on a Sigil Floor connected to water.
- Insulation armor (Containment Suit) reduces chance and duration.

### 16.9 Borrowed Memories (Mid)

Collect **Memory Fragments** from bosses and lore sites. Slot up to three into a **Memory Locket** (Curios accessory slot if Curios is present, otherwise a dedicated inventory slot).

| Memory | Benefit | Drawback |
| --- | --- | --- |
| Vale's Steady Hands | Better bow and crossbow accuracy | Slower Resonance regen |
| The Archivist's Index | Reveals chest contents at short range | Raises Dissonance slowly |
| A Patient's Lullaby | Slow Dissonance decay near light | Weaker melee damage |
| The Chorister's Note | Stronger spells | Spells are louder |

### 16.10 Field Recording Research (Mid)

Play the Recorder near a mob and keep it alive to capture its sound. Each captured sound unlocks a bestiary entry and *one weakness hint* (for example, "flinches at low-band tremors").

- Encourages observation over blind combat.
- Higher research tiers unlock better spell scaling against that mob.

### 16.11 Echo of the Fallen (Core)

When a player dies, their items are held by an **Echo of the Fallen** at the death location.

- The Echo is a weakened version of a hunter that mirrors the player's last moves.
- Defeat it to recover items; it despawns after a configurable time and the items then drop normally.
- Hardcore-style option: the Echo grows stronger each death.

### 16.12 Tuning Locks (Mid)

Some doors and chests use **Tuning Locks** instead of keys.

- Hold a Tuning Fork and listen: the pitch rises as you rotate toward the correct frequency.
- Tiered difficulty: three notes, then a sequence, then a lock that changes when mobs are nearby.
- Provides a non-combat way past gates.

### 16.13 Signal Hour (Mid)

Once per in-game night (configurable), the Signal peaks.

- A radio warning plays in advance; the player can prepare.
- Mobs spawn more aggressively near structures, Dead Air shrinks, spells are stronger but louder.
- Surviving Signal Hour yields **Echo Shards** and a codex entry.

### 16.14 Hollow Sight (Mid)

A toggleable overlay that shows the Hollow "underneath" the Overworld.

- Reveals hidden doors, secret messages and invisible mobs.
- Costs Resonance every second and rapidly raises Dissonance.
- Required to solve certain Chapter V–VI puzzles.

### 16.15 Tether (Stretch, multiplayer)

Nearby players can link with a **Tether Cord**.

- Dissonance is shared and averaged, so one frightened player drags the group down but a calm one steadies it.
- Chorus spell strength increases with the number of Tethered players.
- Breaking the Tether suddenly causes a short Feedback burst.

### 16.16 Sigil Networks (Stretch)

Sigil Floors can be chained into circuits. Connected circuits power Altars and amplify spells cast inside the network, but a single severed link lets noise leak out of the whole circuit.

## 17. Mechanics Priority and Tuning

| Phase | Mechanics |
| --- | --- |
| Phase 1 (slice) | Echo Replay, Name on the Wall, Dead Air Zones, Alert Level, Power Grid and Fuses, Empty Chair, Echo of the Fallen |
| Phase 2–3 | Hold Your Breath, Static Burn, Borrowed Memories, Field Recording, Tuning Locks, Signal Hour, Hollow Sight |
| Post-launch | Tether, Sigil Networks |

**Config knobs to expose:** Alert decay speed, Echo of the Fallen duration and scaling, Signal Hour frequency, Name tracking range, hallucination and flashing toggles, Hollow Sight cost.

**Risk to watch:** too many overlapping systems can overwhelm new players. Introduce at most one new mechanic per chapter, teach it with a safe first use, and let the Codex explain it afterward.
