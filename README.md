# Site Echo: The Hollow Signal

A horror-story mod for **Minecraft Java 1.20.1, Forge 47.4.28, Java 17**. The current playable prototype starts when a player runs `/siteecho start` in the Overworld. The command builds a facility within a 27 × 31 footprint east of the player. Choose dry, flat ground with a clear area to the east. The planned story opening begins in a forest and leads to Relay Nine; see the design plan and roadmap for current scope.

## Play

1. Run `/siteecho start` and follow the coordinates in chat. The command is available to players without cheats.
2. Enter the west doorway. Take the keycard from the chest in the security room.
3. Hold the keycard and use the Security Console. The inner seal opens and an Echo Breach appears.
4. Defeat the marked mob and use the glowing Echo Core. The ending awards a Resonance Blade, which makes struck targets glow briefly.

Right-click the Field Journal to open the Field Codex (Objectives, Lore, Bestiary, Spells), or run `/siteecho status` for the current objective and site coordinates. Opening recovered books unlocks their lore entries. Progress survives death. If the breach mob disappears before you defeat it, use the console again to summon another.

The facility, journal, keycard, console, core, weapon, textures, and 3D block models are original to this project. The Site Echo Creative tab includes six craftable construction blocks: containment panels, reinforced tiles, hazard tiles, vents, emergency lamps and archive racks. The facility has archive, infirmary and generator wings. `/siteecho structure relay` places a separate Relay Nine station and requires cheats/operator permission. Structures are command-generated; they do not spawn naturally. A generated site changes the world permanently. Use a test world or a backed-up save.

## First Resonance spell

Find the Tuning Fork in the archive chest of newly created sites, or craft it using two iron ingots and one amethyst shard in any arrangement. Right-click it to cast Pulse, revealing nearby living creatures for five seconds. Each cast costs 20 Resonance and adds 8 Dissonance. Stand on a Sigil Floor or near the Site Echo core to restore Resonance; darkness slowly increases Dissonance and light reduces it. Craft a Sigil Floor from a Reinforced Tile, an amethyst shard, and glowstone dust in any arrangement. The meters appear after the first successful cast and can be disabled in `siteecho-client.toml`. The Codex explains Pulse after it is learned.

Pulse's cost, range, duration and cooldown can be changed with a datapack using `data/siteecho/spells/pulse.json`; values outside safe limits fall back to defaults. Dissonance currently tracks the cost and environment. Hallucinations, noise-sensitive AI, Hush, Static Lance and the custom boss remain future work. The current breach enemy is a Vindicator placeholder.

## Build

The project uses the Gradle **8.8** wrapper and Java 17. Open the project as a Gradle project in your IDE and select a Java 17 JDK for Gradle imports.

This source uses ForgeGradle 6 and includes the Gradle wrapper from the official Forge 1.20.1–47.4.28 MDK. With Java 17 installed, run `./gradlew runClient` to launch a Minecraft test instance with the mod loaded. Run `./gradlew build` to create `build/libs/siteecho-1.0.0.jar`, which can be copied into a Forge 1.20.1 instance's `mods` directory. `python3 tools/generate_assets.py` regenerates the checked-in PNG textures and model JSON.

## Master plan implementation

Development follows the root Master Design Plan in roadmap order. [Roadmap status](docs/ROADMAP_STATUS.md) records implemented work, test evidence and pending milestones. Phase 0 now includes a versioned story capability, legacy-save migration, explicit transitions, server-to-client synchronization, JUnit checks and a CI workflow. Current playable story content covers Security and the Breach, ending at an interlude; later chapters and most magic mechanics are pending. [Known issues](docs/BUGS.md) includes external SCP recipe errors observed in the successful prototype session.

Run `./gradlew check build` for the build and unit/asset checks, and `./gradlew runGameTestServer` for dedicated structure/lifecycle tests. `python3 tools/check_java.py` can compile against cached Forge libraries and run the same logic/NBT check bodies when Gradle cannot start; it does not create a release JAR.

## Development checks

Run `./gradlew check build` for unit and asset checks, and `./gradlew runGameTestServer` for dedicated structure/lifecycle tests. For manual testing, launch `./gradlew runClient` and use a disposable world. See [the playtest checklist](docs/PLAYTEST.md) for rendering, collision, story and structure checks.

## Guides and roadmap

- [How to write Minecraft mods](HOW_TO_WRITE_MINECRAFT_MODS.md) — a general beginner-to-release guide.
- [Minecraft mod code guide](MINECRAFT_MOD_CODE_GUIDE.md) — explains the Forge Java code and this project's architecture.
- [Master design plan](Site%20Echo%20The%20Hollow%20Signal%20%E2%80%93%20Master%20Design%20Plan.md) — story, systems, and feature design.
- [Roadmap and implementation status](docs/ROADMAP_STATUS.md) — implemented work, evidence, planned milestones, and exit criteria.

## Optional SCP integration

Start with [the SCP setup guide](docs/SCP_SETUP.md) for the recommended [CS] SCP download, its three dependencies, installation instructions and horror design references.

The mod has no hard dependency on another SCP mod. It accepts any item added to the `siteecho:keycards` item tag at the console. It also uses the first entity in the `siteecho:breach_entities` entity type tag for its breach encounter, falling back to a vanilla Vindicator when the tag is empty or the selected entity is not a mob. This supports pack-specific integration without copying another mod's assets or assuming unverified registry IDs.

These are Forge 1.20.1 projects worth trying alongside Site Echo:

- [[CS] SCP](https://www.curseforge.com/minecraft/mc-mods/cs-scp) for anomalies and decorations.
- [SCP: Facility](https://www.curseforge.com/minecraft/mc-mods/scp-facility) for facility blocks and personnel.
- [SCP: Foundation Requisites](https://www.curseforge.com/minecraft/mc-mods/scp-foundation-requisites) for facility gear and structures.

Download the **1.20.1 Forge** file for each. Check the CurseForge Relations tab for dependencies. To use a specific SCP mob or keycard in the story, find its registry ID in-game (advanced tooltips or `/summon` suggestions) and add it through a datapack, e.g. `data/siteecho/tags/entity_types/breach_entities.json` with `{"replace":false,"values":["othermod:entity_id"]}`. Do the same with `data/siteecho/tags/items/keycards.json` for a keycard. Keep the `siteecho:site_keycard` entry in the item tag if you still want the included keycard to work.

SCP is a collaborative fiction setting. If you publish story text using particular SCP entries, verify and follow their attribution and share-alike license terms; this project uses an original setting and no third-party SCP assets.
