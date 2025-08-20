# OneWayTeleportBow

A Paper plugin that gives players a special bow that teleports them to wherever their arrow lands. Designed for lobby and minigame servers.

## Features

- **Teleport on impact** — shoot an arrow and instantly teleport to the impact point
- **Lobby mode** — automatically place the bow in a fixed hotbar slot on join and respawn
- **World whitelist** — restrict auto-give to specific worlds
- **Item protection** — the lobby bow cannot be dropped, moved, or placed in containers
- **Cooldown** — configurable delay between shots
- **Customizable item** — name, lore, material, and enchantment glow are all configurable
- **Give command** — `/teleportbow` to issue the bow manually

## Requirements

| Requirement | Version |
|---|---|
| Java | 21+ |
| Server software | [Paper](https://papermc.io/) 1.21+ |

> **Folia is not supported.** The plugin relies on a synchronous `player.teleport()` call triggered from `ProjectileHitEvent`, which runs on the projectile's region thread. This is incompatible with Folia's regional threading model. Support may be added in a future release.

## Installation

1. Download the latest `.jar` from [Releases](../../releases).
2. Place it in your server's `plugins/` folder.
3. Restart the server.
4. Edit `plugins/OneWayTeleportBow/config.yml` to your liking.
5. Restart again (or use `/reload confirm` — not recommended for production).

## Configuration

`config.yml` is generated on first run with the following defaults:

```yaml
bow:
  material: BOW                        # Any valid Minecraft material
  display-name: "&bArco de Teleporte"  # Supports & color codes
  lore:
    - "&7Teleporta você para onde"
    - "&7a flecha acertar."
  unbreakable: true
  glowing: true                        # Adds an enchantment glow

teleport:
  cooldown-seconds: 3                  # Seconds between shots per player
  prevent-fall-damage: true            # Zero fall damage on teleport
  play-sound: true                     # Enderman teleport sound

command:
  give-name: "teleportbow"
  permission: "onewayteleportbow.give"

auto-give:
  enabled: false                       # Set to true to enable lobby mode
  slot: 4                              # Hotbar slot (0–8); 4 = center
  worlds:                              # Worlds where auto-give is active
    - "world"
    - "lobby"
  permission: "onewayteleportbow.autogive"
```

### Lobby mode

Set `auto-give.enabled: true` to have the bow automatically placed in the player's inventory on join and respawn. The bow will only be issued in worlds listed under `auto-give.worlds`.

When lobby mode is active:
- Players cannot drop, move, or place the bow in containers.
- The bow is removed from death drops and re-issued on respawn.
- If the configured slot is occupied, the existing item is moved to the first free slot.

## Permissions

| Permission | Description | Default |
|---|---|---|
| `onewayteleportbow.give` | Allows use of the `/teleportbow` command | `op` |
| `onewayteleportbow.autogive` | Receives the bow automatically in lobby mode | `true` |

## Commands

| Command | Description | Permission |
|---|---|---|
| `/teleportbow` | Gives the teleport bow to the caller | `onewayteleportbow.give` |

## Language

All player-facing messages are defined in `plugins/OneWayTeleportBow/lang.yml` and support `&` color codes. Edit this file to translate or customize any message.

## Building from source

```bash
git clone https://github.com/lucas-santoro/OneWayTeleportBow.git
cd OneWayTeleportBow
./gradlew build
```

The compiled jar will be at `build/libs/OneWayTeleportBow-<version>.jar`.

## License

This project is licensed under the [MIT License](LICENSE).
