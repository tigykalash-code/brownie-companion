# Brownie Companion

A friendly pony companion mod for **Minecraft Java 26.3** using Fabric.

## Current milestone

- The first join on a world creates one persistent Brownie companion near that player.
- Brownie is a dedicated entity type. Its visual model and renderer are still being replaced; the current preview uses the vanilla horse renderer.
- Right-click Brownie with an empty hand to open its own **9-slot bag**.
- The bag contents, owner UUID and follow/stay mode are saved with Brownie's entity data.
- Shift + right-click switches between follow and stay modes.
- Commands: /brownie follow, /brownie stay, /brownie status, /brownie call and /brownie bag.
- The bag can only be opened by the owner and while standing nearby.

## Build

Requirements: JDK 25 and Gradle 9.6.

    gradle build

The JAR is written to build/libs/.

GitHub Actions builds the mod on every push and pull request. Download the brownie-companion-jar artifact from the workflow run.

## Compatibility

- Minecraft Java: 26.3
- Fabric Loader: 0.19.5
- Fabric API: 0.170.0+26.3
- Fabric Loom: 1.17-SNAPSHOT
- Java: 25
- Gradle: 9.6

## Planned work

1. Replace the temporary horse visuals with Brownie's custom pony model, renderer and animations.
2. Add the normal, winter and autumn coats with an in-game selector.
3. Build a dedicated Brownie menu with mode and appearance buttons.
4. Add companion personality and small ambient behaviours.

This repository is an active work in progress. A successful CI build confirms compilation, not yet in-game gameplay testing.
