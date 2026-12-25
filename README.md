# Brownie Companion

A friendly pony companion mod for **Minecraft Java 26.3** using Fabric.

## Current milestone

- The first join on a world creates one persistent companion near that player.
- The prototype companion is currently a clearly temporary vanilla horse stand-in named **Brownie**. The custom pony entity, model and renderer are still in development.
- Use `/brownie follow` to make Brownie follow you.
- Use `/brownie stay` to make Brownie stay in place.
- The first-spawn flag is stored on the player, so reconnecting does not create another companion.

## Build

Requirements: JDK 25 and Gradle 9.6.

```bash
gradle build
```

The JAR is written to `build/libs/`.

GitHub Actions also builds the mod on every push and pull request. Download the `brownie-companion-jar` artifact from the workflow run.

## Compatibility

- Minecraft Java: 26.3
- Fabric Loader: 0.19.5
- Fabric API: 0.170.0+26.3
- Fabric Loom: 1.17-SNAPSHOT
- Java: 25
- Gradle: 9.6

## Planned work

1. Replace the temporary horse with Brownie's custom entity, model, renderer and animations.
2. Add server-synchronised follow/stay state to the custom entity.
3. Add a safe companion inventory.
4. Add the normal, winter and autumn skins with an in-game selector.
5. Persist companion settings and inventory across world reloads.

This repository is an active work in progress. A successful CI build confirms compilation, not yet in-game gameplay testing.
