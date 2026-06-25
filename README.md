# AnimateIt

A high-performance 3D particle rendering engine for custom Minecraft weapons.

Built for Paper 1.21.11 | Folia-Ready | ProtocolLib-powered

## Setup

1. Install Java 21 or later
2. Clone this repository
3. Run `./gradlew build` to compile the plugin

## Development

The plugin JAR will be located in `build/libs/` after building.

To test the plugin:
1. Download Paper 1.21.11 from https://papermc.io/downloads/all
2. Start the Paper server (ProtocolLib recommended for per-player particles)
3. Place the plugin JAR in the `plugins/` folder
4. Restart the server
5. Use `/animateit give <player> <weapon>` to grant weapons

## Architecture

```
io.github.animateit/
├── AnimateItPlugin.java       ← orchestrator, Folia detection
├── combat/                    ← PlayerWeaponState, ComboManager, WeaponListener
├── weapons/                   ← WeaponType, WeaponManager, WeaponOrbit
└── fx/                        ← VectorMath, ParticleRenderer, PacketDispatcher
```

## Commands

- `/animateit` - Show plugin info
- `/animateit give <player> <weapon>` - Give a weapon
- `/animateit reload` - Reload config

## Weapons

| ID | Name | Shape |
|---|---|---|
| `nebula_blade` | Nebula Blade | Spiral Helix |
| `solar_scythe` | Solar Scythe | Flame Orbit |
| `frostfang` | Frostfang | Ice Shard Ring |
| `void_reaper` | Void Reaper | Void Vortex |
| `thunderstrike` | Thunderstrike | Lightning Arc |
| `crystal_spear` | Crystal Spear | Prism Sphere |
| `shadow_sickle` | Shadow Sickle | Shadow Wave |

## Build

- `./gradlew build` - Build the plugin
- `./gradlew clean` - Clean build artifacts
