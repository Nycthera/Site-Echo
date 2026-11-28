# SCP add-ons for Site Echo

Checked against the authors' CurseForge pages on 2026-11-27. All downloads must target **Minecraft 1.20.1 / Forge**.

## Recommended starting set

| Mod | Version/file | Purpose |
| --- | --- | --- |
| [[CS] SCP](https://www.curseforge.com/minecraft/mc-mods/cs-scp/files/7778623) | `[CS] SCP-1.1.4.3.jar` | SCP anomalies and decorations |
| [[CS] Foundation](https://www.curseforge.com/minecraft/mc-mods/csfoundation/files/7786924) | `[CS] Foundation-1.4.6.46.jar` | Required by [CS] SCP |
| [GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib/files/all?version=1.20.1) | Forge 1.20.1, 4.8.x | Animation dependency required by [CS] SCP |
| [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios/files/all?version=1.20.1) | `curios-forge-5.14.1+1.20.1.jar` | Required by [CS] Foundation |

The [SCP dependency list](https://www.curseforge.com/minecraft/mc-mods/cs-scp/relations/dependencies) lists Foundation and GeckoLib. The [Foundation description](https://www.curseforge.com/minecraft/mc-mods/csfoundation) lists Curios. The previous prototype completed an in-game story session with these mods on 2026-11-27. The latest capability/codex refactor still needs a fresh combined playtest. See [known issues](BUGS.md) for external SCP recipe errors observed during that session.

## Install in a normal Minecraft instance

1. Run `./gradlew build` in the Site Echo project.
2. Create a Minecraft 1.20.1 instance using Forge 47.4.28 in your launcher.
3. Put `build/libs/siteecho-1.0.0.jar` and the four downloads above in that instance's `mods` folder.
4. Start the instance and confirm the mods are listed. Test in a new world first.

## Launch with the downloaded JARs in development

The verified local files are copied into `libs/` under these names:

- `cs-scp-1.1.4.3.jar`
- `cs-foundation-1.4.6.46.jar`
- `curios-5.14.1.jar`
- `geckolib-4.8.4.jar`

Close Minecraft and run `./gradlew runClient -PwithScp` to enable these optional dependencies. The build remaps them for the development client using [ForgeGradle's local dependency support](https://docs.minecraftforge.net/en/fg-6.x/dependencies/#mod-dependencies). Do not put duplicate copies in `run/mods`. Plain `./gradlew runClient` continues to launch Site Echo alone.

The JAR archive integrity, embedded versions, loader types and dependency ranges have been checked. A previous prototype session completed successfully; the latest refactor still needs a fresh combined runtime test. The dependencies are not bundled into the Site Echo release JAR.

With SCP compatibility enabled (the default), [CS] SCP keycards 0–6 and the omni card are accepted by the Site Echo console. These IDs were checked against the installed 1.1.4.3 JAR; blank cards and scanners do not grant access. The entries are optional, so the story can still load without [CS] SCP. Set `scp_compat = false` in `run/config/siteecho-common.toml` to disable third-party keycard and encounter tags.

Installing SCP mods does **not** automatically replace the Site Echo encounter. That still uses a Vindicator until a specific, killable SCP mob is assigned to `siteecho:breach_entities` in a datapack. Invulnerable SCPs do not fit this defeat-based objective. The keycard integration has not yet been verified in-game.

[SCP: Facility](https://www.curseforge.com/minecraft/mc-mods/scp-facility) is an alternative if you primarily want extra building systems and personnel. Its author explicitly states that the SCP creatures are separate mods. It is not required for the Site Echo construction kit.

## Horror design references

- [The Graveyard (Forge)](https://www.curseforge.com/minecraft/mc-mods/the-graveyard-forge): themed structures, ruined environments and lore informed the archive, abandoned infirmary, and relay log design.
- [The Man From The Fog](https://www.curseforge.com/minecraft/mc-mods/the-man-from-the-fog): its stalking setup informed the idea of cues before combat. Site Echo now uses quiet entry sounds and a one-time archive recording. It does not implement that mod's stalking AI.

Site Echo's block textures, geometry, structures and writing are original. These reference mods are not required or bundled.
