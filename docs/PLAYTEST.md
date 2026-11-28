# Playtest the facility update

Fully quit the Minecraft test client, then run `./gradlew runClient` again. Changes to Java blocks require a restart.

## Rendering regression

- On the old site, look at the floor and wall beside the console and core from several angles. There should be no view through the world around the inset parts.
- The console should have a pedestal, keyboard surface and one front monitor. The screen texture should not repeat on the legs or underside.
- In Creative, find the **Site Echo** tab. Place a console facing each compass direction; its monitor and outline should rotate together.
- The core's rods and centre should be separated by visible gaps. The floor behind those gaps should still render.

## New structures and story

- Create a new Superflat world, Creative, cheats on, Normal difficulty. Run `/siteecho start` on clear ground.
- Follow the yellow floor stripe. Explore the archive north of security, infirmary to the south, and generator annex beyond containment. Each side room has a different layout; archives and infirmary have lore books.
- Entry and archive sound/message cues should play once per investigation, not continuously.
- Take the card from the security chest, hold it, and use the console beside the passage. Check the three-block-wide barrier opens and you can walk through without climbing over the console.
- Defeat Echo Breach, interact with the core, then check `/siteecho status` for the Chapter II interlude.
- Move at least 50 blocks to a separate clear area and run `/siteecho structure relay`. Check the smaller building, antenna and Relay Nine book. This command requires cheats/operator permission.
- Test the six construction recipes and their block drops. The core and console remain protected story blocks in Survival.

These structures are placed by commands, not natural world generation. Existing facilities keep their old room layouts; their models update on restart. Original quest coordinates are still accepted. New structures require flat, dry ground and check their footprint before building.

## Verification performed in the development session

Java compiled with Java 17 against cached Forge 1.20.1–47.4.28 development libraries. `python3 tools/validate_assets.py` checked 43 JSON files, 13 PNG files, model references, all four facing variants and pack metadata. The updated structures and rendering still require the in-game checks above; no completed runtime playtest is claimed.

## Capability and codex regression

The new Phase 0 validation gate is tracked in [ROADMAP_STATUS.md](ROADMAP_STATUS.md). Open the Field Journal to check its Objectives/Lore/Bestiary/Spells tabs. Read each lore book to unlock entries, then check persistence after relogging, death and dimension transfers. Completed prototype saves should migrate to the interlude with their reward already claimed. Tests must cover both standalone and `-PwithScp` launches.

## Pulse and meters

1. Create a new site; the archive chest contains a Tuning Fork. Existing worlds can craft one with two iron ingots and an amethyst shard, in any arrangement.
2. Right-click near a creature. It should glow for five seconds; the spell appears in the codex and Resonance/Dissonance bars appear. With default settings each successful cast spends 20 Resonance and adds 8 Dissonance, with a four-second cooldown.
3. Cast until Resonance is too low. The next cast should fail without adding Dissonance. Stand on a Sigil Floor or within five blocks of the Site Echo core to recharge. Light lowers Dissonance and darkness slowly raises it.
4. Reload the world and check meters and spell discovery persist. Check `show_meters = false` in `run/config/siteecho-client.toml`.
5. Use a datapack override for `data/siteecho/spells/pulse.json` and `/reload` to check that settings update; invalid values must fall back to defaults.
