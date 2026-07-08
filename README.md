# DEPRECATED (by cushions in 26.3)

# SaddleChairs

A lightweight Minecraft mod that turns stairs and slabs into functional chairs. Right-click any stair or slab with a saddle to place a chair — sit down, look around freely, and shift to stand up. The saddle drops back when the block is broken.

Supports **Fabric**, **NeoForge**, and **Quilt** (via Fabric compatibility).

## Features

- **Simple interaction** — Right-click with a saddle to create a chair, right-click the chair to sit, break the block to remove
- **Works on stairs and slabs** — Any vanilla or modded stair/slab block
- **Server-side only** — No client mod required; a built-in resource pack server automatically delivers the custom saddle visual to connecting players
- **Optimized entities** — Uses Item Display (visual) and Interaction (seat) entities instead of invisible mobs, eliminating AI ticking, pathfinding, and collision overhead
- **Zero configuration** — Works out of the box with sensible defaults; config file generated on first run for server admins who want to customize

## Installation

### Fabric / Quilt

1. Install [Fabric Loader](https://fabricmc.net/) (or [Quilt Loader](https://quiltmc.org/)) and [Fabric API](https://modrinth.com/mod/fabric-api)
2. Drop the SaddleChairs Fabric `.jar` into your `mods/` folder
3. Start the server — clients connect without needing the mod

### NeoForge

1. Install [NeoForge](https://neoforged.net/)
2. Drop the SaddleChairs NeoForge `.jar` into your `mods/` folder
3. Start the server — clients connect without needing the mod

## Configuration

A config file is generated at `config/saddlechairs.json` on first server start:

```json
{
  "enableResourcePackServer": true,
  "resourcePackPort": -1,
  "chairItem": "minecraft:saddle",
  "fallbackDisplayItem": "minecraft:leather"
}
```

| Field | Default | Description |
|-------|---------|-------------|
| `enableResourcePackServer` | `true` | When enabled, an embedded HTTP server auto-pushes the custom saddle model to clients. When disabled, the fallback display item is shown instead. |
| `resourcePackPort` | `-1` | Port for the resource pack HTTP server. `-1` means auto-detect (Minecraft port + 1). Set a specific port if needed for firewall rules. |
| `chairItem` | `"minecraft:saddle"` | The item players right-click with to create a chair. Also the item dropped when the chair is broken. |
| `fallbackDisplayItem` | `"minecraft:leather"` | The item rendered flat on the block surface when the resource pack server is disabled. |

## How It Works

- **Item Display entity** — A permanent, zero-tick-cost entity renders the saddle visual on the block surface
- **Interaction entity** — An ephemeral, zero-tick-cost entity spawns only while a player is sitting, providing the ride mechanic; discarded on dismount
- **Resource pack server** — A lightweight embedded HTTP server (using `com.sun.net.httpserver`) serves a ~2KB resource pack containing only the custom saddle model; pushed automatically on player join via `ClientboundResourcePackPushPacket`

## Building

```bash
./gradlew build
```

This produces both JARs:
- `fabric/build/libs/` — Fabric JAR (also works on Quilt)
- `neoforge/build/libs/` — NeoForge JAR

## Credits

Inspired by the [GM4 Chairs datapack](https://github.com/Gamemode4Dev/GM4_Datapacks/tree/master/gm4_chairs) — rebuilt from scratch with zero shared code, using optimized vanilla entities (Item Display + Interaction) instead of invisible pigs.

## License

MIT
