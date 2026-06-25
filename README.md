# AnimateIt

A high-performance, server-authoritative 3D particle rendering engine built as a Minecraft server plugin.

Instead of forcing players to download custom mods or destroying server tick rates with heavy math, AnimateIt uses lightweight vector mathematics and native network streams to animate 7 custom weapons with advanced, shifting 3D matrices of particles.

**Paper 1.21.11** | **Folia-Ready** | **ProtocolLib-powered** | **Java 21**

---

## Features

- **7 unique weapons** with distinct 3D particle patterns (spiral helix, flame orbit, ice shards, void vortex, lightning arcs, prism spheres, shadow waves)
- **360° seamless rotation** using modulo operator — no NaN black holes, no frame drops
- **Multi-ring orbits** with per-ring radius scaling, tilt, and vertical amplitude
- **Perlin noise** displacement for organic, living particle movement
- **Color interpolation** with smoothstep gradient between primary and secondary colors
- **Folia-compatible** regional scheduling for multithreaded servers
- **ProtocolLib packet injection** for per-player rendering when available
- **Bukkit fallback** — works without ProtocolLib using native particle API
- **Runtime config** — tune render distance, view distance, and tick interval without rebuilding
- **Combo system** — swing tracking, sprint boosting, and combat chain detection

---

## Quick Start

### Requirements

- Java 21+
- Paper 1.21.11 (or compatible fork)
- ProtocolLib 5.4.0+ (optional, recommended)

### Install

1. Download the latest `animateit-*.jar` from `build/libs/`
2. Drop it into your server's `plugins/` folder
3. Restart the server
4. Run `/animateit give <player> <weapon>` to grant a weapon

### Build from Source

```bash
git clone https://github.com/jahaziel127g/animateit
cd pulgin
./gradlew build
# JAR output: build/libs/animateit-1.0.0.jar
```

---

## Commands

| Command | Permission | Description |
|---|---|---|
| `/animateit` | `animateit.use` | Show plugin info, active renderers, ProtocolLib/Folia status |
| `/animateit give <player> <weapon>` | `animateit.give` | Grant a custom weapon to a player |
| `/animateit reload` | `animateit.admin` | Reload configuration at runtime |

---

## Weapons

| ID | Name | Material | Particle Shape | Speed | Radius |
|---|---|---|---|---|---|
| `nebula_blade` | Nebula Blade | Netherite Sword | Spiral Helix | 0.8 | 3.0 |
| `solar_scythe` | Solar Scythe | Netherite Hoe | Flame Orbit | 1.2 | 4.5 |
| `frostfang` | Frostfang | Diamond Sword | Ice Shard Ring | 0.6 | 2.5 |
| `void_reaper` | Void Reaper | Wither Skull | Void Vortex | 1.0 | 5.0 |
| `thunderstrike` | Thunderstrike | Trident | Lightning Arc | 1.5 | 3.5 |
| `crystal_spear` | Crystal Spear | End Crystal | Prism Sphere | 0.9 | 4.0 |
| `shadow_sickle` | Shadow Sickle | Iron Hoe | Shadow Wave | 0.7 | 3.8 |

Each weapon has:
- **Primary/secondary colors** — smoothstep interpolation between two RGB values
- **Dust size** — particle scale (0.5–4.0)
- **Orbit rings** — 2–5 concentric rings with independent radius scaling
- **Tilt** — orbital plane rotation in degrees
- **Vertical amplitude** — how high/low particles bob
- **Cooldown** — swing cooldown in milliseconds

---

## Configuration

`plugins/AnimateIt/config.yml`:

```yaml
engine:
  # How often the render loop fires (in server ticks).
  # 1 = every tick (50ms), 2 = every other tick, etc.
  render-interval-ticks: 1

  # Maximum distance (blocks) from weapon owner to still render particles
  max-render-distance: 64

  # Maximum distance (blocks) from weapon owner to send packets to viewers
  max-view-distance: 64
```

Changes take effect after `/animateit reload`.

---

## Architecture

```
io.github.animateit/
├── AnimateItPlugin.java          ← orchestrator, Folia detection, dual render loops
├── combat/
│   ├── PlayerWeaponState.java    ← angle, velocity, swing, combos, regionId
│   ├── ComboManager.java         ← ConcurrentHashMap, tickAll, cleanup
│   └── WeaponListener.java       ← hold, swing, combat, sprint, drop, swap
├── weapons/
│   ├── WeaponType.java           ← 7 weapons, OrbitParams, ParticleStyle records
│   ├── WeaponManager.java        ← active renderers, density tracking
│   └── WeaponOrbit.java          ← multi-ring orbits, shape offsets, color lerp
└── fx/
    ├── VectorMath.java           ← rotateAroundY/X/Z, cubicBezier, Perlin noise 2D/3D
    ├── ParticleRenderer.java     ← 10 particle types, DustOptions mapping
    └── PacketDispatcher.java     ← ProtocolLib WORLD_PARTICLES, nearby-player filtering
```

### The Three Layers

| Layer | Package | Responsibility |
|---|---|---|
| **Core Infrastructure** | `weapons/` | Weapon definitions, orbit math, particle style records |
| **Combat & State** | `combat/` | Player tracking, swing combos, event handling |
| **Visual Engine & Network** | `fx/` | Vector math, particle rendering, packet dispatch |

### The Render Loop

Every tick (configurable):

1. `ComboManager.tickAll()` — advances each player's angle using modulo 360° loop
2. `WeaponOrbit.calculatePoints()` — builds absolute world locations for each particle
3. `PacketDispatcher` — sends `WORLD_PARTICLES` packets to owner + nearby viewers
4. Fallback: `ParticleRenderer` — uses Bukkit's native `world.spawnParticle()` API

### The 360° Modulo Fix

Traditional 3D programming suffers boundary glitches at exactly 360° (or 2π radians). AnimateIt bypasses this with:

```java
angleDeg = ((angleDeg + speed * deltaSec * 60.0) % 360.0 + 360.0) % 360.0;
```

This forces rotation vectors to seamlessly snap back to 0.0 infinitely, creating perfectly smooth, continuous particle rotations without a single frame dropping.

### Folia Compatibility

When running on Folia (Paper's regional multithreading):

- Uses `Player.getScheduler().run()` to tick particles on the exact thread managing the player's chunk
- Tracks region ID per player state
- Falls back to `BukkitRunnable` on legacy Paper servers

---

## Performance

- **Server-authoritative** — all math runs server-side, clients receive vanilla packets
- **Client-side culling** — players running optimization mods (Sodium, Entity Culling) automatically skip rendering when looking away from a weapon
- **O(1) player lookup** — `ConcurrentHashMap<UUID, PlayerWeaponState>` prevents thread corruption
- **Stale cleanup** — disconnecting players are automatically purged every 30 seconds
- **Configurable tick rate** — increase `render-interval-ticks` to reduce CPU load on busy servers

---

## Dependencies

| Dependency | Scope | Required |
|---|---|---|
| Paper API 1.21.11 | compileOnly | Yes |
| ProtocolLib 5.4.0 | compileOnly | No (recommended) |

ProtocolLib enables per-player packet rendering. Without it, particles render via Bukkit's native API (visible to all players in range).

---

## License

GPL-2.0 — same as ProtocolLib.
