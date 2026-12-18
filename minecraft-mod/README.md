# Synth Hitbox

A client-side Fabric mod project targeting **Minecraft Java 26.3** for use with compatible Android Java launchers such as Hyper Launcher.

## Build

The project requires **Java 25** and **Gradle 9.8.2 or newer compatible with the pinned Fabric Loom version**.

From this folder, run:

```sh
gradle build
```

The mod JAR will be created in `build/libs/`.

## Current project foundation

- Fabric client entrypoint and mod metadata.
- Persistent configuration file at `.minecraft/config/synth-hitbox.properties`.
- QoL settings default to enabled on first launch.
- Item scale defaults to 70%.
- Player hitbox and block-search options are represented in config, ready for their client-side UI/render implementations.

## Planned implementation

- Cyan outlines for other-player hitboxes and adjustable dimensions.
- Full Bright, Low Shield, Low Fire, Clean Water, Clean Lava, No Pumpkin Overlay.
- Smaller held/inventory item rendering for golden apples, ender pearls, wind charges and totem-pop effects; dropped items stay unchanged.
- Global item scale and per-item toggles.
- Block-break particle suppression.
- White block-search highlights limited to blocks already loaded and available to the client; no hidden-chunk or server-protection bypass.

Client-side hitbox visuals do not change server-authoritative hit registration. Multiplayer servers may reject attacks that do not satisfy their own hit rules.
