# SpawnTP

A lightweight Paper/Purpur plugin that adds `/spawn` with a configurable combat tag.

## Features

- `/spawn` teleports a player to the configured world's spawn.
- Blocks `/spawn` for a configurable number of seconds after the player is hit by another player.
- Counts melee attacks and player-fired projectiles.
- Configurable messages and spawn world.
- Permission: `spawntp.use` (granted by default).

## Requirements

- A Paper/Purpur-compatible server matching the API version in `pom.xml`.
- Java 25.
- Maven 3.9+ to build locally.

## Build on GitHub

1. Create a GitHub repository.
2. Upload the **contents of this `SpawnTP` folder** so `pom.xml`, `src/`, and `.github/` are at the repository root.
3. Push the files to GitHub.
4. Open the repository's **Actions** tab and select **Build SpawnTP**.
5. Open a completed run and download the **SpawnTP** artifact. The compiled plugin JAR is inside it.

The workflow builds automatically on pushes and pull requests, and can also be started manually from Actions.

## Build locally

Run this from the folder containing `pom.xml`:

```bash
mvn clean package
```

The JAR will be created at `target/SpawnTP-1.0.0.jar`.

## Install

Put the JAR in your server's `plugins` folder and restart the server. The default configuration is created at `plugins/SpawnTP/config.yml`.

## Configuration

```yaml
# Seconds after being hit by another PLAYER during which /spawn is blocked
combat-seconds: 30

# World whose spawn point /spawn uses. Leave empty for the main world.
world: ""

messages:
  combat: "&cYou are in combat!"
  success: "&aTeleported to spawn!"
  failed: "&cCouldn't teleport you to spawn."
  no-world: "&cSpawn world not found."
```

## Command and permission

| Command | Description |
| --- | --- |
| `/spawn` | Teleport to the configured world's spawn |

| Permission | Default |
| --- | --- |
| `spawntp.use` | Everyone |

## Target platform

This project currently targets Purpur API `26.3-R0.1-SNAPSHOT` and Java 25. Change the dependency and Java release in `pom.xml` if targeting a different server version.
