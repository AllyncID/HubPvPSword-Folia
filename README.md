# HubPvPSword

HubPvPSword is a clean Folia-ready rebuild of the classic hub PvP sword plugin for modern Minecraft servers. It recreates the core behavior of the original plugin while using the package `me.allync.hubpvpsword` and targeting Folia `1.21.11`.

## Features

- Hold the PvP sword to activate PvP mode with a configurable countdown.
- Stop holding the sword to deactivate PvP mode with a separate countdown.
- Optionally equip and remove PvP armor automatically.
- Block selected commands while a player is in PvP mode.
- Handle join, quit, respawn, world change, damage, death, and item interactions.
- Include an optional magic spell ability with cooldown support.
- Provide API events for entering and leaving PvP mode.
- Support Folia-safe scheduling for modern region-threaded servers.

## Compatibility

- Minecraft: `1.21.11`
- Server software: `Folia`
- Java: `21`

## Commands

- `/hubpvpsword`
- `/hps`
- `/hubpvpsword get`
- `/hubpvpsword reload`

## Permissions

- `hubpvpsword.command`
- `hubpvpsword.magicspell`

## Configuration Files

- `config.yml`
- `items.yml`
- `messages.yml`
- `sounds.yml`
- `sounds-legacy.yml`
- `sounds-super-legacy.yml`

## Build

```bash
mvn -q -DskipTests package
```

If you use the local offline setup prepared for this repository, you can also build with:

```bash
mvn -s maven-settings.xml -o -q package
```

## Installation

1. Build the plugin or use the generated jar from `target/`.
2. Place the jar in your server `plugins` folder.
3. Start or restart your Folia server.
4. Edit the configuration files to match your hub setup.

## Project Info

- Author: `Allync`
- Main class: `me.allync.hubpvpsword.HubPvPSword`
- Version: `6.0`

## License

This project is released under the MIT License. See the `LICENSE` file for details.
