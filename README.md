[English](README.md) | [日本語](README.ja.md)

# 🎮 DotArt Mod (Forge 1.20.1)

### Minecraft Java Edition 1.20.1 × Forge 47.x

Turn any image file into **block-based pixel art** in your Minecraft world, or into a **map item**, with just a few clicks.

Featuring advanced color matching and chunked packet sending that stays stable even for very large builds.

> This is the **Forge 1.20.1** branch (`forge-1.20.1`). For NeoForge 26.4, see the [`main`](https://github.com/stangler/dot-art-mod/tree/main) branch.

---

## ✨ Features

- 🎨 **High-quality dithering**: Floyd-Steinberg error diffusion reproduces smooth gradients even with a limited block palette.
- 👀 **Real-time preview**: Check the pixelated result in the GUI before placing anything.
- 🧱 **Rich block palette**: Automatically picks the best match from Wool, Concrete, Terracotta and more.
- 📐 **Flexible sizing**: Set the longest side from 16 up to **128** blocks with a slider. The **aspect ratio is preserved**, and moving the slider **updates the preview instantly**.
- 🪄 **Auto-given wand**: The wand is added to your inventory when you join a world. No commands needed.
- 🚀 **Chunked packet sending**: Builds of 10,000+ blocks are placed reliably without hitting server limits.
- 🧭 **Placement modes**: Switch between vertical wall, horizontal floor, and map item from the GUI.
- 🗺 **Map art mode**: Generates a map item with your image directly in your inventory. Just hold it to see the art.
- 🎨 **Optional background**: Choose a black, white or gray background, or leave it fully transparent.
- 🌐 **Localized GUI**: The GUI and item tooltip follow your game language. **English** and **日本語 (Japanese)** are supported; other languages fall back to English.

---

## 📥 Installation

### 📋 Requirements

- **Minecraft Java Edition 1.20.1**
- **Forge 47.x** (47.4.0 or later)
- **Java 17** (bundled with the Minecraft launcher)

### 📝 Steps

1. Download and run the **Forge installer for Minecraft 1.20.1** from the [official Forge website](https://files.minecraftforge.net/).
2. Place `dotartmod-1.0.0.jar` in the following folder:

   ```
   %appdata%\.minecraft\mods\
   ```

3. Launch Minecraft with the **Forge 1.20.1** profile.

---

## 🪄 Usage

### 1. Get the wand

The wand is **given automatically when you join a world**. No command is required.

To get it manually, take it from the creative tab or run:

```
/give @s dotartmod:dot_art_wand
```

### 2. Open the GUI

Hold the wand and **right-click** in the air to open the settings screen.

### 3. Load an image

Enter the absolute path of an image and press **"Load & Preview"**.

Example (Windows): `C:\Users\user\Pictures\pikachu.png`

### 4. Set the size

Use the **size slider** to set the number of blocks on the **longest side** (16–128).

- The shorter side is calculated from the original aspect ratio (e.g. a wide image with a longest side of 32 becomes roughly 32×18).
- After loading an image, moving the slider updates the preview **without pressing the button again**.
- The preview zoom adapts to the chosen size, so size differences are visible.

### 5. Choose a placement mode

Use the **Mode** button at the top of the GUI.

- **WALL**: Places a vertical wall facing the direction you are looking.
- **FLOOR**: Places a flat floor in the direction you are looking.
- **MAP**: Creates a map item in your inventory. The image is placed at the center of the 128×128 map at **1:1 scale**, so a smaller size setting appears smaller on the map.

### 6. Background settings

- Use the **background ON/OFF toggle** to place background blocks or not.
- When ON, use the **background color button** to choose black, white or gray.
- In MAP mode the background color also applies to the margins around the image and to transparent pixels.
- The preview shows how the background will look.

### 7. Preview and place

Check the pixel art shown at the bottom of the screen, then press **"Start Placement"**.

- **WALL / FLOOR**: Placement starts 5 blocks in front of the player.
- **MAP**: The map item is added to your inventory. Hold it to view the image.

> 💡 Placing art over an existing build overwrites those blocks. For best results, try it in an open, empty area.

---

## 🚀 Building from Source

Requires **Java 17**.

```powershell
# Build the JAR
.\gradlew.bat build

# Launch a test client
.\gradlew.bat runClient
```

On Linux / macOS, use `./gradlew` instead of `.\gradlew.bat`.

Output JAR: `build/libs/dotartmod-1.0.0.jar`

> The NeoForge (`main`) and Forge (`forge-1.20.1`) branches produce a JAR with the same file name. Rename them when placing them in your `mods` folder to tell them apart.

---

## 🏗 Source Layout

```
src/main/java/com/dotartmod/
├── DotArtMod.java          ← Entry point (item registration, network, auto-give)
├── client/screen/          ← GUI (image loading, aspect-ratio resize, preview, placement)
├── network/                ← Packets and SimpleChannel registration (C→S)
├── server/                 ← Server-side block placement
├── util/                   ← Block palette, Floyd-Steinberg dithering, background palette
└── item/                   ← Wand item (right-click opens the GUI)
```

---

## 🎨 Algorithm Details

### 1. Scaling

The chosen size is the number of blocks on the **longest side**; the shorter side is derived from the image's aspect ratio (minimum 1).

- **WALL / FLOOR**: The resulting width × height area is placed as is.
- **MAP**: Centered on the 128×128 map at 1:1 scale (no stretching). Outside the image is filled with the background color (if enabled) or left transparent.

### 2. Color Mapping

A nearest-neighbor search using a perceptually weighted RGB distance selects the closest Minecraft block.

### 3. Dithering

Uses **Floyd-Steinberg error diffusion**. Intermediate colors that single-color blocks cannot express are approximated by spreading the error to neighboring pixels, keeping a photo-like texture.

### 4. Map Color Mapping

Each block's map color (`MapColor`) is computed as `colorId * 4 + 2` (shade 2 = normal brightness) and written directly into the map item's color array.

---

## 📄 License

MIT License
