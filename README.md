# SpecCam

SpecCam is a client-only Fabric mod for Minecraft Java Edition 26.2. It attaches the local camera to another player entity already loaded in the current client world, producing that entity's first-person viewpoint.

SpecCam does not change game mode, create a camera entity, send custom packets, request remote players, or load chunks. The server does not need the mod.

## Requirements

- Minecraft Java Edition 26.2
- Fabric Loader 0.19.3 or newer
- Fabric API 0.152.2+26.2
- Java 25

## Installation

1. Install Fabric Loader for Minecraft 26.2.
2. Put Fabric API and `speccam-1.0.0.jar` in the Minecraft `mods` folder.
3. Start the Fabric client.

## Commands

All commands are client-side, need no operator permission, and are not sent to the server.

| Command | Action |
| --- | --- |
| `/speccam` | Show brief help and current status. |
| `/speccam <player>` | Observe the named loaded player. Name matching is complete and case-insensitive. |
| `/speccam stop` | Stop observing and restore the original camera entity and perspective. |
| `/speccam next` | Observe the next loaded player in alphabetical order. Starts with the first player when disabled. |
| `/speccam previous` | Observe the previous loaded player. Starts with the last player when disabled. |
| `/speccam list` | List loaded players currently available as targets. |
| `/speccam status` | Show whether SpecCam is active and its current target. |

Player-name completion is generated dynamically from `Minecraft.level.players()`. The local player is excluded.

## Behavior

- The target is stored by UUID and resolved again every client tick.
- A recreated target entity with the same UUID is picked up automatically.
- Eight consecutive missing-target ticks stop observation.
- Camera perspective is forced to first person while active.
- Original camera entity and perspective are restored on stop when still valid.
- Local movement, jump, crouch, sprint, mouse turning, attacks, block breaking, item use, entity interaction, and pick-block are blocked while active.
- First-person hand and item rendering are hidden.
- Disconnect, world replacement, local-player replacement, and target loss clear the mode safely.

## Limitations and warnings

1. SpecCam can see only player entities already loaded in the current client world and dimension.
2. Observation stops when the target leaves the server's entity tracking range or otherwise unloads.
3. Your body stays at its original location and can still fall, drown, be pushed, teleported, or take damage.
4. Health, food, armor, experience, and hotbar belong to your local player.
5. The observed player's hand, held-item animation, inventory, and real HUD are not rendered.
6. Some servers may prohibit camera or spectator-style client mods.
7. You are responsible for checking and following the server's rules.

## Building

The included Gradle Wrapper uses Gradle 9.6.1.

On Windows PowerShell:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.3"
.\gradlew.bat clean build
```

The production JAR is written to:

```text
build\libs\speccam-1.0.0.jar
```

Minecraft 26.2 ships with named, unobfuscated classes. Fabric Loom 1.17 therefore uses its no-remap plugin (`net.fabricmc.fabric-loom`) and does not accept an `officialMojangMappings()` dependency for this version.

## License and attribution

SpecCam is licensed under the MIT License. Camera switching, immediate eye-height synchronization, input blocking, interaction blocking, and disconnect cleanup were informed by the MIT-licensed [MinecraftFreecam/Freecam](https://github.com/MinecraftFreecam/Freecam) project. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and [licenses/FREECAM-LICENSE.txt](licenses/FREECAM-LICENSE.txt).

