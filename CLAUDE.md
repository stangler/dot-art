# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

DotArt Mod — a Minecraft Java 1.21.1 NeoForge 21.1.172 mod that generates dot-art block placements or map items from image files. The project root is `dot-art-mod-dev-container/`.

## Common commands

All commands are run from the `dot-art-mod-dev-container/` directory.

```bash
./gradlew build          # Build the JAR (build/libs/dotartmod-1.0.0.jar)
./gradlew runClient      # Launch client (for testing)
./gradlew runServer      # Launch dedicated server
./gradlew compileJava    # Compile only
./gradlew test           # Run tests (no mod-specific tests exist yet)
```

Dev Container: `.devcontainer/` uses JDK 21 + Gradle 8.8 + `eclipse-temurin:21-jdk-jammy`. After container creation, run `./gradlew dependencies` to download NeoForge deps, then `./gradlew runClient` to test.

## Architecture

### Entry point

`src/main/java/com/dotartmod/DotArtMod.java` — registers items, listens for network registration events.

### Packages

| Package | Files | Role |
|---------|-------|------|
| `item` | `DotArtWandItem.java`, `ModItems.java` | Wand item; right-click opens GUI. `DotArtWandItem` is the primary reference; `ModItems.java` appears to be a duplicate registration (unused). |
| `client/screen` | `DotArtScreen.java` | All client-side UI: image loading, preview, placement mode toggle, background color controls, packet dispatch. Uses `static` for `placementMode` state across screen re-creation. |
| `client` | `ClientPlaceQueue.java` | Timed client-side packet queue (sends one packet per interval, used for batched block placement). |
| `network` | `ModNetwork.java`, `PlaceBlocksPacket.java`, `GenerateMapPacket.java` | Packet definitions and registration. `PlaceBlocksPacket` carries block position → ResourceLocation pairs (split to batches of 200 on the client). `GenerateMapPacket` carries `byte[] colors` for server-side map item generation. |
| `server` | `ServerPlaceHandler.java`, `ServerPlaceExecutor.java`, `ServerPlaceQueue.java` | `ServerPlaceHandler` — actual block placement logic on server thread. `ServerPlaceExecutor` and `ServerPlaceQueue` are thin wrappers that construct `PlaceBlocksPacket` and delegate to `ServerPlaceHandler`. |
| `util` | `BlockPalette.java`, `DitheringEngine.java`, `BackgroundPalette.java` | `BlockPalette` — RGB → Minecraft block mapping (Wool + Concrete, 32 colors), with weighted Euclidean distance for nearest-match. `DitheringEngine` — Floyd-Steinberg dithering. `BackgroundPalette` — maps background color choice (black/white/gray ARGB) to a block ResourceLocation. |

### Data flow

1. **Player right-clicks wand** → `DotArtWandItem.use()` opens `DotArtScreen`.
2. **Image load** → Client loads image, scales to `artSize` (16–128), applies Floyd-Steinberg dithering, maps each pixel to nearest `ResourceLocation` via `BlockPalette.getNearestBlock()`.
3. **Preview** → `DotArtScreen.render()` draws pixel grid with `GuiGraphics`.
4. **Placement** → Client batches all block positions into `PlaceBlocksPacket` (max 200 per packet), sends to server via `ModNetwork`. Server's `ServerPlaceHandler` places each block at player's Y level.
5. **Map mode** → Client sends `GenerateMapPacket` with `byte[] colors` (each byte = `colorId * 4 + 2`). Server's `GenerateMapPacket.handle()` creates a MapItem, writes colors to `mapData.colors[]`, sets `locked = true` via reflection, and adds to player inventory.

### Key implementation details

- `placementMode` in `DotArtScreen` is `static` (WALL → FLOOR → MAP cycle) — do not change this pattern.
- Map color conversion: `colorId * 4 + 2` (shade 2 = normal brightness). If `colorId == 0` returns `0`.
- Map lock: `mapData.locked = true` is set via reflection on `MapItemSavedData.locked` — required to prevent server from overwriting written colors.
- Background color: When `useBackgroundColor` is true, transparent pixels get the background block's map color. Background colors are limited to black/white/gray toggled via button.
- Transparent pixels (alpha < 128 after scaling) are skipped during block mapping and set to null.

### Resources

- `src/main/resources/assets/dotartmod/` — lang (en_us, ja_jp), item model/texture, recipe
- `src/main/resources/pack.mcmeta` — resource pack metadata
