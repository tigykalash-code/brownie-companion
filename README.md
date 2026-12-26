# Brownie Companion

A friendly pony companion mod for **Minecraft Java 26.3** using Fabric.

## Current milestone

- First join in a world creates one persistent Brownie companion near the player.
- Brownie now uses a custom Minecraft-native 52-cuboid model converted from the supplied OBJ, with a small idle head motion, tail sway and walking leg animation.
- Three coats use the supplied 256x256 atlases: default, winter and autumn.
- Change appearance with /brownie coat default, /brownie coat winter or /brownie coat autumn.
- Right-click Brownie with an empty hand to open its own persistent 9-slot bag.
- The bag, owner UUID, follow/stay mode and coat selection are saved with Brownie's entity data.
- Shift + right-click switches between follow and stay.
- Other commands: /brownie follow, /brownie stay, /brownie status, /brownie call and /brownie bag.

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
