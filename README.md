# Brownie Companion

A friendly pony companion mod for **Minecraft Java 26.3** using Fabric.

## Current milestone — 0.5.0

- First join in a world creates one persistent Brownie companion near the player.
- Brownie uses a custom Minecraft-native 52-cuboid model converted from the supplied OBJ, with walking, idle head and tail animation.
- Three coats use the supplied 256x256 atlases: default, winter and autumn.
- Four synchronized personality moods: calm, curious, happy and sleepy, each with its own idle head/tail pose.
- Brownie reacts to the owner's presence, becomes happy nearby and occasionally looks toward the owner while following.
- **New bond system:** feed Brownie apples, carrots, wheat, sugar or golden carrots while holding the item and right-clicking.
- Bond is persistent from 0 to 100 with four stages: acquaintance (0–24), pal (25–49), friend (50–74) and best friend (75–100).
- Higher bond levels make Brownie pay attention from farther away and follow a little closer.
- Check the relationship with `/brownie bond`; check the mood with `/brownie mood`.
- Change appearance with `/brownie coat default`, `/brownie coat winter` or `/brownie coat autumn`.
- Right-click Brownie with an empty hand to open its own persistent 9-slot bag; Shift+right-click switches between follow and stay.
- The bag, owner UUID, follow/stay mode, coat selection, mood and bond are saved with Brownie's entity data.
- Other commands: `/brownie follow`, `/brownie stay`, `/brownie status`, `/brownie call` and `/brownie bag`.

## Treat values

| Treat | Bond gained |
|---|---:|
| Wheat | 2 |
| Carrot | 3 |
| Sugar | 4 |
| Apple | 5 |
| Golden carrot | 8 |

Creative players do not consume treats. Once bond reaches 100, extra treats are not consumed.

## Build

Requirements: JDK 25 and Gradle 9.6.

    gradle build

The JAR is written to build/libs/. GitHub Actions builds the mod on each push and pull request.

## Compatibility

- Minecraft Java: 26.3
- Fabric Loader: 0.19.5
- Fabric API: 0.170.0+26.3
- Fabric Loom: 1.17-SNAPSHOT
- Java: 25
- Gradle: 9.6

A successful CI build confirms compilation, not yet in-game gameplay testing.
