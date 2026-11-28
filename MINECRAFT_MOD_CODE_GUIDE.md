# Minecraft Mod Code Guide

This is a code-first companion to [How to Write Minecraft Mods](HOW_TO_WRITE_MINECRAFT_MODS.md). It explains how to read and extend the Java code in this repository, which targets **Minecraft 1.20.1, Forge 47.4.28, and Java 17**. Forge APIs differ across Minecraft releases; treat these examples as version-specific.

## 1. Start with the program entry point

The mod entry point is [`SiteEcho.java`](src/main/java/com/siteecho/SiteEcho.java). Forge discovers the class through `@Mod(SiteEcho.ID)`. The constructor wires together registries, configuration, networking, and capability setup.

The class uses `DeferredRegister` for objects that Minecraft must know about before gameplay begins. A `RegistryObject<T>` is a handle to the registered value; use it to refer to content after registration rather than constructing duplicate objects.

When adding a feature, first decide which class owns it. Keep the mod entry point focused on startup wiring. Put block behavior in a block class, item behavior in an item class, progression rules in a small logic class, and event handlers in event classes. This makes the code easier to test and reason about.

## 2. Java basics used in a mod

Mod code uses ordinary Java with Minecraft and Forge libraries. The examples below rely on a few common ideas:

- `public`, `private`, and `protected` control where a class or method can be accessed.
- `static` fields belong to the class and are commonly used for registry declarations.
- `final` means a variable reference or class cannot be reassigned or extended in the usual way.
- A `record` is a compact immutable data holder, used by network packet types here.
- An `enum` represents a fixed set of values, used for story chapters and triggers.
- `Optional<T>` represents a value that may be absent without returning `null`.
- Lambdas such as `() -> new Item(...)` defer object creation until registration.

Learn enough Java to understand constructors, methods, fields, collections, interfaces, exceptions, and generics. When an unfamiliar Minecraft method appears, use your IDE's definition lookup and the version-matched Forge/Minecraft documentation.

## 3. Register a new item

In [`SiteEcho.java`](src/main/java/com/siteecho/SiteEcho.java), items are registered with the `ITEMS` deferred register. A minimal addition is:

```java
public static final RegistryObject<Item> COPPER_TOKEN = ITEMS.register(
        "copper_token",
        () -> new Item(new Item.Properties())
);
```

The registry path becomes `siteecho:copper_token`. Add the related item model, texture, and translation using the same path:

```text
assets/siteecho/models/item/copper_token.json
assets/siteecho/textures/item/copper_token.png
assets/siteecho/lang/en_us.json
```

If a creative tab is populated explicitly, add the item there too. This project fills its Site Echo tab from the registered item entries. For an item with behavior, create a class extending `Item` and override the relevant method instead of adding unrelated conditionals to the entry point. [`TuningForkItem.java`](src/main/java/com/siteecho/magic/TuningForkItem.java) is an example.

## 4. Register a block and its block item

Blocks and items are separate registry types. A basic block plus placeable item can follow the pattern in `SiteEcho.decorative`:

```java
public static final RegistryObject<Block> COPPER_PANEL = BLOCKS.register(
        "copper_panel",
        () -> new Block(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(3.0f, 8.0f))
);

public static final RegistryObject<Item> COPPER_PANEL_ITEM = ITEMS.register(
        "copper_panel",
        () -> new BlockItem(COPPER_PANEL.get(), new Item.Properties())
);
```

The block and its item commonly share the same path. They still belong to different registries. Add blockstate, block model, item model, texture, loot table, and translation files as required. A missing loot table can make a block disappear without dropping itself.

For a directional or interactive block, subclass `Block` or a suitable subclass. [`StoryBlock.java`](src/main/java/com/siteecho/StoryBlock.java) demonstrates a facing property, placement orientation, shape selection, and interaction callback. Keep visual shape, collision, and block-state rotation behavior consistent.

## 5. Put interaction logic in the right place

Override an item method for behavior tied to that item, such as `Item.use`. Override a block method for behavior tied to that block, such as `Block.use`. Use Forge events for cross-cutting events such as player interaction, entity death, ticks, or command registration.

For example, `TuningForkItem.use` follows this shape:

```java
@Override
public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    ItemStack held = player.getItemInHand(hand);
    if (level.isClientSide) return InteractionResultHolder.success(held);

    // Validate and perform authoritative gameplay effects on the server.
    return InteractionResultHolder.consume(held);
}
```

`level.isClientSide` is true on the client. In a multiplayer world, gameplay results must be authoritative on the server. Do not spawn mobs, award items, change progression, or apply costs independently on both sides. Return the appropriate interaction result so the game knows whether the action succeeded, failed, or should pass through.

[`StoryEvents.java`](src/main/java/com/siteecho/StoryEvents.java) is annotated as a Forge bus subscriber. Its methods marked `@SubscribeEvent` respond to events. Read the event type and event bus carefully; mod lifecycle events and gameplay events do not all use the same bus. Filter early so an event handler only acts on relevant players, dimensions, blocks, or entities.

## 6. Separate validation, rules, and world effects

For multi-step gameplay, keep three concerns distinct:

1. **Validate context:** Is this the right dimension, location, player, item, and game state?
2. **Decide the rule:** Is this transition allowed?
3. **Apply effects:** Change the world, give rewards, play sounds, and message the player.

The story code provides an example. `StoryEvents.useConsole` checks the player and console context. [`StoryStateMachine.java`](src/main/java/com/siteecho/story/StoryStateMachine.java) decides which chapter follows a trigger without needing a live Minecraft world. Then the event handler performs server-side effects.

Keeping pure rules separate makes them easier to test. A pure function takes inputs and returns a result without changing the world. For example:

```java
Optional<StoryChapter> next(StoryChapter chapter, StoryTrigger trigger)
```

This function can be tested for allowed and disallowed transitions without launching the client.

## 7. Persistent player and world data

Do not rely on a Java field on a player object to survive logout, death, or server restart. Store persistent state using the version-appropriate Forge mechanism. This project uses player capabilities, with the implementation split across:

- [`StoryCapabilities.java`](src/main/java/com/siteecho/story/StoryCapabilities.java): attach and access player state.
- [`StoryProgress.java`](src/main/java/com/siteecho/story/StoryProgress.java): the in-memory state model.
- [`StoryNbt.java`](src/main/java/com/siteecho/story/StoryNbt.java): serialization to and from NBT.
- [`EncounterRecords.java`](src/main/java/com/siteecho/story/EncounterRecords.java): server-level encounter records.

When adding a persisted field, update its default, read/write serialization, copy behavior if relevant, synchronization if the client needs it, and migration for older saves. Be tolerant of missing fields in old NBT. Give new fields safe defaults, and version formats when an incompatible structural change is necessary.

## 8. Client/server networking

The server and client are separate logical sides, and a dedicated server has no rendering classes. Keep client-only GUI and rendering code in client packages and avoid loading client classes from common initialization paths.

[`StoryNetwork.java`](src/main/java/com/siteecho/network/StoryNetwork.java) registers a Forge `SimpleChannel` and two server-to-client message types. A packet typically has four parts:

1. A small data type describing the message.
2. An encoder that writes fields to `FriendlyByteBuf`.
3. A decoder that reads the fields.
4. A handler that schedules work on the correct thread and marks the packet handled.

The story channel sends snapshots and cues from server to client. If you add client-to-server packets, treat every field as untrusted input. Check sender permissions, inventory, distance, dimension, rate, and current world state on the server. A client request is not proof that an action is allowed. Keep packet data minimal and update the channel version when compatibility requires it.

## 9. Commands and configuration

Commands are registered from `RegisterCommandsEvent`; this project's `/siteecho` commands are in [`StoryEvents.java`](src/main/java/com/siteecho/StoryEvents.java). Use Brigadier builders such as `Commands.literal` and `Commands.argument`. Add `.requires(...)` for privileged operations, and validate the command source before assuming it is a player.

Configuration is registered in the mod constructor. [`SiteConfig.java`](src/main/java/com/siteecho/core/SiteConfig.java) separates common and client settings. Use configuration for values pack makers or players should tune, validate bounds, and read the setting at the point where it affects behavior. Avoid making configuration a hidden substitute for clear code structure.

## 10. Data reloads and datapack-controlled settings

Use data files for content that should be pack-editable, such as recipes, loot tables, tags, and tunable definitions. This project reads Pulse spell settings through [`SpellReload.java`](src/main/java/com/siteecho/magic/SpellReload.java) and models the values in [`SpellSettings.java`](src/main/java/com/siteecho/magic/SpellSettings.java).

When reading datapack JSON, handle absent, malformed, or out-of-range values. Provide defaults and report useful errors. Do not let invalid data cause crashes or unexpectedly extreme gameplay settings. Put the data under the correct namespace and reload listener path for the targeted Minecraft version.

## 11. A safe feature workflow

For each code change:

1. Find the closest existing example in this codebase.
2. Identify the registry, event, or lifecycle hook that owns the behavior.
3. Add the smallest Java change and matching resource/data files.
4. Compile with `./gradlew build` to catch Java and resource issues.
5. Launch `./gradlew runClient` and verify behavior in a disposable world.
6. If relevant, test a dedicated server, multiplayer synchronization, reloads, and an older save.
7. Read the first useful error in the run log and fix that before chasing follow-on errors.

This repository also has automated tests and checks. Run `./gradlew check build` when you want its JUnit and asset validation checks; run `./gradlew runGameTestServer` for its Forge GameTests. Keep valuable worlds backed up when testing structures or migration code.

## 12. Common Java and Forge mistakes

- Registering objects after the registry phase instead of through a deferred register.
- Referring to a registry object before it is available during static initialization.
- Registering a block without a block item, model, loot table, or translation when those are expected.
- Running world-changing logic on both logical sides.
- Importing a client-only class into a common class that loads on a dedicated server.
- Keeping mutable progression only in a transient Java field.
- Trusting packet fields or client state without server validation.
- Doing expensive scans on every tick without filtering or throttling.
- Changing a registry name after release without a save migration plan.
- Copying an API call from a tutorial for a different Minecraft or loader version.

## 13. Where to explore in this repository

| Topic | Example file |
|---|---|
| Mod entry point and registrations | [`SiteEcho.java`](src/main/java/com/siteecho/SiteEcho.java) |
| Directional custom block and interaction | [`StoryBlock.java`](src/main/java/com/siteecho/StoryBlock.java) |
| Commands and gameplay events | [`StoryEvents.java`](src/main/java/com/siteecho/StoryEvents.java) |
| Story enums and pure progression rules | [`StoryStateMachine.java`](src/main/java/com/siteecho/story/StoryStateMachine.java), `StoryChapter.java`, `StoryTrigger.java` |
| Player state and serialization | `StoryProgress.java`, `StoryCapabilities.java`, `StoryNbt.java` |
| Server-to-client packets | [`StoryNetwork.java`](src/main/java/com/siteecho/network/StoryNetwork.java) |
| Stateful item behavior | [`TuningForkItem.java`](src/main/java/com/siteecho/magic/TuningForkItem.java) |
| Client screen and overlay | `CodexScreen.java`, `ResonanceOverlay.java` |
| Forge game tests | `StoryGameTests.java` |

The files are examples of one project's design, not universal requirements. Follow the same separation of responsibilities when it makes your feature clearer, and consult the Forge 1.20.x documentation for API details.
