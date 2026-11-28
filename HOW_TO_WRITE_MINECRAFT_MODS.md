# How to Write Minecraft Mods

This guide takes you from an idea to a working, distributable Minecraft Java Edition mod. It uses **Minecraft 1.20.1, Forge 47.4.28, Java 17** as its concrete example because that is the setup used by this repository. Other Minecraft versions and loaders have different APIs and project templates; always use documentation and mappings for the exact versions you target.

## 1. What a mod is

A mod adds or changes game content and behavior. It can register items and blocks, react to game events, add commands, generate structures, change interfaces, or communicate with a server. A mod typically contains:

- Java or Kotlin source code for behavior.
- Metadata describing the mod, loader, version, and dependencies.
- Resources such as textures, models, sounds, translations, recipes, loot tables, and data files.
- A build configuration that compiles and packages the project into a JAR.

Minecraft uses registries to identify content. A registered item might be `examplemod:steel_key`; the namespace (`examplemod`) belongs to your mod, and the path (`steel_key`) names the entry. Registry IDs and resource file paths need to agree exactly.

## 2. Choose a loader and target version

Common Java Edition mod loaders include **Forge**, **NeoForge**, and **Fabric**. They overlap in what they can do but have different APIs, metadata, events, networking, and setup. Pick a loader based on your users, dependencies, and the APIs you need. Do not mix code or metadata from different loaders without an explicit compatibility layer.

Pick the Minecraft version deliberately. A mod targeting 1.20.1 generally cannot be installed on 1.21.x. Updating versions may require source changes, dependency updates, metadata changes, and a new build. For this repository the versions are Forge 47.4.28, Minecraft 1.20.1, Java 17, and Gradle 8.8.

## 3. Install the development tools

For the example project, install:

1. A JDK 17 (not only a JRE). Check it with `java -version` and `javac -version`.
2. Git, if you want source control and backups.
3. An editor with Java support, such as IntelliJ IDEA, Eclipse, or VS Code with Java extensions.
4. The project’s Gradle wrapper, already included in this repository. Prefer `./gradlew` to a globally installed Gradle so the project uses its pinned version.

Open the project directory as a Gradle project and allow the initial dependency setup to finish. Use the JDK selected by Gradle, not just the terminal’s default Java. In this repo, `./gradlew runClient` launches a development Minecraft client with the mod loaded. `./gradlew runServer` launches a development server; `./gradlew runGameTestServer` is available for game tests.

If starting a new project, download the official MDK/template for the loader and exact Minecraft version you selected. Avoid copying old tutorials wholesale: class names, lifecycle hooks, and APIs change between versions.

## 4. Learn the project layout

This Forge project follows a common layout:

```text
build.gradle                         Gradle plugins, dependencies, and run configs
gradle.properties                   Gradle JVM settings
settings.gradle                     Project name and plugin repositories
src/main/java/                      Java implementation
src/main/resources/META-INF/mods.toml Loader metadata for Forge
src/main/resources/assets/<modid>/   Client assets: models, textures, translations
src/main/resources/data/<modid>/     Data-driven content: recipes, tags, loot, etc.
```

For this project, the mod ID is `siteecho`. The entry point is `com.siteecho.SiteEcho`, annotated with `@Mod(SiteEcho.ID)`. It creates deferred registers for items, blocks, and creative tabs, then attaches them to the Forge mod event bus. Its assets and data live beneath `assets/siteecho` and `data/siteecho`.

Keep the mod ID lowercase, stable, and without spaces. Changing it after release changes every registry ID and resource path, which can break worlds and datapacks.

## 5. Plan a small feature first

Before coding, write down:

- What the player does and what should happen.
- Whether it runs on the client, server, or both.
- What registered objects or data files it needs.
- How it should behave in multiplayer and when dependencies are absent.
- How you will test it in a disposable world.

Build one vertical slice: for example, register an item, give it a texture and translation, add a recipe, launch the game, and confirm it works. Small complete features are easier to debug than many half-finished registrations.

## 6. Register items and blocks

Forge registries hold game objects such as items and blocks. This project uses `DeferredRegister` and `RegistryObject` in `SiteEcho.java`. A simplified item registration looks like:

```java
public static final String MOD_ID = "examplemod";
private static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

public static final RegistryObject<Item> COPPER_TOKEN = ITEMS.register(
        "copper_token",
        () -> new Item(new Item.Properties())
);
```

Attach the register to the mod event bus in your mod constructor:

```java
IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
ITEMS.register(modBus);
```

Registering a block alone does not automatically give it an inventory item. Register a corresponding `BlockItem` when players should be able to hold/place it. Set block properties intentionally: hardness/resistance (`strength`), map color, sound, light level, collision, and whether it occludes neighboring faces. Stateful or interactive blocks may need block states, a block entity, or event-driven behavior.

In this repository, simple decor blocks are made by the `decorative` helper. `StoryBlock` demonstrates a directional block with custom shape and server-side use behavior. These are useful examples, but copy only the parts that suit your own feature.

## 7. Add a model, texture, and translation

For a basic item, typical files include:

```text
assets/examplemod/models/item/copper_token.json
assets/examplemod/textures/item/copper_token.png
assets/examplemod/lang/en_us.json
```

An item model can point at its texture like this:

```json
{
  "parent": "minecraft:item/generated",
  "textures": { "layer0": "examplemod:item/copper_token" }
}
```

The translation file maps a translation key to readable text:

```json
{
  "item.examplemod.copper_token": "Copper Token"
}
```

Blocks commonly need a blockstate file, a block model, a block texture, an item model, and a block/item translation. Use lowercase names matching registry paths. JSON is strict: quote keys and strings, avoid trailing commas, and ensure referenced paths exist. For custom 3D models, use a modeling tool or write JSON carefully; check orientation, UVs, particle texture, and collision separately. A block’s visual model does not define its collision shape.

## 8. Add recipes, loot, and tags with data files

Many features are data-driven, so they can be changed without Java code. This project includes shapeless recipes under `data/siteecho/recipes/`, loot tables under `data/siteecho/loot_tables/blocks/`, and tags under `data/siteecho/tags/`.

A minimal shapeless recipe for the example item:

```json
{
  "type": "minecraft:crafting_shapeless",
  "ingredients": [{ "item": "minecraft:copper_ingot" }],
  "result": { "item": "examplemod:copper_token", "count": 1 }
}
```

Tags let your mod and other packs refer to groups of items or entities instead of hardcoding one exact object. This makes integrations more flexible. Use the correct tag directory and registry type for the loader and Minecraft version. Recipes and loot tables can be validated by loading a test world and inspecting the log for data errors.

## 9. Implement behavior on the right side

Minecraft has a logical **server** and **client**. In single-player, both run in one process; in multiplayer, the authoritative world is on the server. World changes, rewards, combat, persistent progression, and command effects should generally be decided on the server. Client code is for rendering, screens, input, and other presentation.

For an interaction callback, check the side before changing the world or awarding effects. `StoryBlock.use` in this project returns a client response, then dispatches the actual console/core action only on the server. This prevents duplicate effects and client/server disagreement.

Use the loader’s event system for behavior that belongs to lifecycle or game events. Keep handlers focused and register them through the appropriate event bus. Avoid expensive work on every tick; if tick processing is needed, filter early, run only for relevant players/entities, and consider a slower interval. Never assume a client-supplied value is trustworthy: validate requests on the server.

## 10. Commands, persistence, and networking

Commands are useful for diagnostics, admin tools, and content entry points. Register them through the loader’s command registration event, check permissions where appropriate, and give clear success/error feedback. This repo’s `/siteecho start` command is a project-specific example.

For data that must survive a save/reload, use the version-appropriate persistence system (for example, player capabilities or saved data on Forge). Define defaults, serialize and deserialize all relevant fields, and think about old saves when fields or formats change. `StoryCapabilities`, `StoryNbt`, and `StoryStateMachine` in this repo illustrate persistent story state and migration logic.

Client and server do not share arbitrary Java state in multiplayer. Use the loader’s networking API to send small, versioned messages for specific purposes. Validate packet contents and permissions on the receiving server, and perform world operations on the correct main thread. The `StoryNetwork` package shows this project’s synchronization approach. Do not send a packet for data the client can derive locally, and do not trust the client to declare that an action succeeded.

## 11. Add configuration and compatibility

Use configuration for values that players or pack makers may reasonably tune. Separate common/server gameplay settings from client-only display settings. Validate ranges and choose safe defaults. This project registers common and client TOML configs in `SiteEcho` and has a spell data file under `data/siteecho/spells/`.

If integrating with another mod, declare whether it is required or optional in metadata and check its presence before calling its APIs. Prefer tags, public APIs, and documented compatibility hooks. Avoid copying another mod’s code, assets, or identifiers. Test both with and without optional dependencies installed.

## 12. Test the mod

Use a separate development instance and disposable worlds. A practical test loop is:

1. Compile/package: `./gradlew build`.
2. Launch client: `./gradlew runClient`.
3. Create a fresh test world and exercise the feature normally.
4. Check both expected behavior and edge cases: wrong item, empty hand, repeated use, death/reload, dimension changes, multiplayer, and absent optional dependencies.
5. Read the latest log in the run directory when assets, recipes, registries, or networking fail.
6. Re-test a copied world when persistence or migration changes are involved.

Add automated tests for logic that can be tested without rendering or a live world. Game tests can exercise blocks, entities, and lifecycle behavior in a controlled server environment. This repository includes JUnit tests and Forge GameTests; `./gradlew check build` runs its configured checks. Do not test world-generation or destructive commands in a valuable save.

## 13. Debug common problems

- **Mod does not load:** check Java version, loader version, `mods.toml`, dependency ranges, and the first exception in the log.
- **Missing item/block:** verify registration executes, names match, and the deferred register is attached to the mod bus.
- **Purple/black texture or missing model:** inspect the asset path, namespace, case, JSON syntax, and referenced texture name.
- **Recipe not found:** verify it is beneath `data/<modid>/recipes/`, has valid JSON, and uses valid registry IDs.
- **Works in single-player but not on a server:** move authoritative logic to the server, synchronize needed client state, and avoid client-only classes in common code.
- **Crash only in dedicated server:** search for client-only imports or calls in classes loaded on both sides.
- **Changes seem ignored:** stop and restart the development client when needed; resource reloads do not re-register Java objects.
- **Gradle uses the wrong Java:** inspect the IDE’s Gradle JVM and `JAVA_HOME`; the Gradle JVM must meet the project’s toolchain requirement.

Fix the earliest relevant error in the log first. Later stack traces may be consequences of the initial failure.

## 14. Build and share a release

Run `./gradlew build`. For this repository, the distributable JAR is created in `build/libs/` and reobfuscated by the Forge Gradle setup. Install it only in a matching Minecraft/Forge instance, along with required dependencies. Test the built JAR in a clean profile; a development run can hide packaging mistakes.

Before publishing:

- Set a clear version and update metadata/changelog.
- State supported Minecraft and loader versions and list required dependencies.
- Include installation instructions and known limitations.
- Include licenses and attribution for code, textures, sounds, and story material.
- Do not bundle third-party assets or libraries unless their terms allow redistribution.
- Keep source and build instructions available if you want others to contribute or reproduce releases.

World compatibility matters. Removing or renaming registered blocks/items can leave missing content in existing saves. Plan migrations and back up worlds before testing releases that change saved data or generated structures.

## 15. Suggested learning path

Work through these milestones in order:

1. Build and launch the starter project unchanged.
2. Add one item with a name, texture, and creative tab entry.
3. Add a block and its block item, model, blockstate, texture, and loot behavior.
4. Add a recipe and a tag.
5. Give an item or block a simple server-side interaction.
6. Add persistence or a command only when the feature needs it.
7. Add client presentation and multiplayer synchronization.
8. Add tests, verify a clean release JAR, and document supported versions.

The existing `SiteEcho.java`, `StoryBlock.java`, `data/siteecho/recipes/`, `assets/siteecho/`, `StoryCapabilities.java`, and `StoryNetwork.java` provide working examples for these topics in the versions this project targets.

## References

- Forge documentation: <https://docs.minecraftforge.net/en/1.20.x/> (use the documentation branch matching your Minecraft version).
- Minecraft Wiki, resource locations and data pack formats: <https://minecraft.wiki/>.
- Gradle user manual: <https://docs.gradle.org/current/userguide/userguide.html>.

Check current loader documentation and version-specific migration notes before upgrading; APIs and metadata formats can change.
