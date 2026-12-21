# 🎮 DotArt Mod

### Minecraft Java Edition 26.4 × NeoForge 26.4.0.25-beta
> This is the **NeoForge 26.4** branch (`main`). For Forge 1.20.1, see the [`forge-1.20.1`](https://github.com/stangler/dot-art-mod/tree/forge-1.20.1) branch.

**English** | [日本語](#-日本語)

Turn any image file into **block-based pixel art** in your Minecraft world, or into a **map item**, with just a few clicks.


Featuring advanced color matching and chunked packet sending that stays stable even for very large builds.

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

## 📋 Requirements

| Item | Version |
|---|---|
| Java | 25 or later |
| Minecraft | 26.4 |
| NeoForge | 26.4.0.25-beta |

---

## 📦 Installation

1. Install NeoForge 26.4.0.25-beta.
2. Put `dotartmod-1.0.0.jar` into your `.minecraft/mods/` folder.
3. Launch Minecraft.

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

---

## 🚀 Building from Source

Make sure Java 25 is installed (the Gradle toolchain resolves it automatically).

```bash
# Compile only
./gradlew compileJava

# Build the JAR
./gradlew build

# Launch a test client
./gradlew runClient

# Launch a test server
./gradlew runServer
```

Output JAR: `build/libs/dotartmod-1.0.0.jar`

---

## 🏗 Source Layout

```
src/main/java/com/dotartmod/
├── DotArtMod.java          ← Entry point (item/network registration, auto-give)
├── client/
│   ├── screen/DotArtScreen.java   ← GUI (image loading, aspect-ratio resize, preview, placement)
│   └── ClientPlaceQueue.java      ← Client-side packet send queue
├── network/
│   ├── ModNetwork.java            ← Packet registration
│   ├── PlaceBlocksPacket.java     ← Block placement packet (C→S)
│   └── GenerateMapPacket.java     ← Map generation packet (C→S)
├── server/
│   └── ServerPlaceHandler.java    ← Server-side block placement
├── util/
│   ├── BlockPalette.java          ← Color → block mapping (32 colors)
│   ├── DitheringEngine.java       ← Floyd-Steinberg dithering
│   └── BackgroundPalette.java     ← Background color → block mapping
└── item/
    └── DotArtWandItem.java        ← Wand item (right-click opens the GUI)

src/main/resources/assets/dotartmod/lang/
├── en_us.json                     ← English strings (default)
└── ja_jp.json                     ← Japanese strings
```

---

## 🎨 Algorithm Details

### 1. Scaling

The chosen size is the number of blocks on the **longest side**; the shorter side is derived from the image's aspect ratio (minimum 1). Downscaling uses Graphics2D **bicubic interpolation**.

- **WALL / FLOOR**: The resulting width × height area is placed as is.
- **MAP**: Centered on the 128×128 map at 1:1 scale (no stretching). Outside the image is filled with the background color (if enabled) or left transparent.

### 2. Color Mapping

A nearest-neighbor search using a perceptually weighted RGB distance selects the closest Minecraft block.

### 3. Dithering

Uses **Floyd-Steinberg error diffusion**. Intermediate colors that single-color blocks cannot express are approximated by spreading the error to neighboring pixels, keeping a photo-like texture.

### 4. Map Color Mapping

Each block's map color (`MapColor`) is computed as `colorId * 4 + 2` (shade 2 = normal brightness) and written directly into the map item's `colors[]` array. The map data is created in a locked state so the server does not overwrite it with terrain.

---

## 🔮 Roadmap

- [x] Chunked packet sending (stabilized)
- [x] Floyd-Steinberg dithering
- [x] Preview before placement
- [x] Placement direction switch (wall / floor)
- [x] Up to 128×128 size
- [x] Background on/off selection
- [x] **Map art mode** 🗺
- [x] **Auto-give wand on login**
- [x] **Size setting fix** (aspect ratio preserved, 1:1 MAP placement, instant slider update)
- [x] **GUI localization** (English / Japanese)
- [ ] Undo placement
- [ ] Required block count and type list

---

## 📄 License

MIT License

---

# 🇯🇵 日本語

[English](#-dotart-mod) | **日本語**

画像ファイルを指定するだけで、マイクラの世界に
**高品質なブロックドットアートを自動生成・設置**、または**マップアイテム化**できるModです。

高度な色再現アルゴリズムと、大規模設置でも安定動作する分割パケット送信を備えています。

## ✨ 主な特徴

- 🎨 **高品質ディザリング**: Floyd-Steinberg法により、限られたブロック数でも滑らかなグラデーションを再現。
- 👀 **リアルタイムプレビュー**: 設置前にGUI上でドット化の結果を確認可能。
- 🧱 **豊富なブロックパレット**: Wool、Concrete、Terracotta等から最適な色を自動選別。
- 📐 **柔軟なサイズ調整**: 長辺 16 から最大 **128** ブロックまでスライダーで変更。画像の**縦横比を維持**し、スライダー操作は**プレビューへ即時反映**。
- 🪄 **自動配布**: ワールド参加時に杖（Wand）が自動でインベントリに配布。コマンド不要。
- 🚀 **パケット分割送信**: 1万ブロックを超える設置でも、サーバー制限に抵触せず安定して配置。
- 🧭 **設置方向モード**: 壁状（垂直）・床状（水平）・マップアイテムの3種類をGUIから切り替え可能。
- 🗺 **マップアートモード**: 画像をドットアート化したマップアイテムをインベントリに直接生成。手に持つだけで画像が表示される。
- 🎨 **背景色あり／なしの選択**: 背景に黒・白・灰色を敷くか、完全に透過にするかをGUIから切り替え可能。
- 🌐 **GUI多言語対応**: GUIとアイテムのツールチップがゲーム内の言語設定に追従。**English** と **日本語** に対応（その他の言語は英語表示）。

## 📋 動作環境

| 項目 | バージョン |
|---|---|
| Java | 25 以上 |
| Minecraft | 26.4 |
| NeoForge | 26.4.0.25-beta |

Forge 1.20.1版は [`forge-1.20.1` ブランチ](https://github.com/stangler/dot-art-mod/tree/forge-1.20.1) を見てください。

## 📦 インストール

1. NeoForge 26.4.0.25-beta をインストール。
2. `dotartmod-1.0.0.jar` を `.minecraft/mods/` フォルダに配置。
3. Minecraft を起動。

## 🪄 使い方

1. **杖を入手**: ワールド参加時に自動配布されます。手動の場合はクリエイティブタブ、または `/give @s dotartmod:dot_art_wand`。
2. **GUIを開く**: 杖を持って空中で右クリック。
3. **画像を読み込む**: 画像の絶対パスを入力し「読み込み & プレビュー」（英語表示では「Load & Preview」）を押す。例（Windows）：`C:\Users\user\Pictures\pikachu.png`
4. **サイズを指定**: スライダーで**長辺のブロック数**（16〜128）を指定。短辺は元画像の縦横比から自動計算されます。読み込み後にスライダーを動かすと、ボタンを押し直さなくてもプレビューが即時更新されます。
5. **設置方向モードを選択**: 「Mode」ボタンで切り替え。
   - **WALL**: 向いている方向に対して垂直な壁状に設置
   - **FLOOR**: 向いている方向に対して水平な床状に設置
   - **MAP**: マップアイテムを生成。128×128のマップ中央に**等倍**で配置されるため、サイズ指定が小さいほどマップ上でも小さく表示されます
6. **背景色の設定**: 「背景色あり／なし」トグルと「背景色選択」ボタン（黒・白・灰色）。MAPモードでは画像外側の余白と透明ピクセルにも適用されます。
7. **設置**: プレビューを確認し「設置開始」を押す。WALL / FLOOR はプレイヤー前方5ブロック先を起点に設置、MAP はインベントリにマップが追加されます。

## 🚀 ビルド方法

Java 25 が必要です（Gradle toolchainが自動で解決します）。

```bash
./gradlew compileJava   # コンパイルのみ
./gradlew build         # ビルド（JAR生成）
./gradlew runClient     # クライアント起動（動作テスト用）
./gradlew runServer     # サーバー起動（動作テスト用）
```

生成されるJAR: `build/libs/dotartmod-1.0.0.jar`

## 🎨 アルゴリズム概要

- **リサイズ**: 指定サイズを長辺とし、短辺は縦横比から算出。縮小はバイキュービック補間。MAPは128×128中央に等倍配置（引き伸ばしなし）。
- **色変換**: 人間の視覚特性に基づく重み付きRGB距離の最近傍探索で、最も近いブロックを選択。
- **ディザリング**: Floyd-Steinberg誤差拡散法で中間色を疑似再現。
- **マップカラー変換**: `colorId * 4 + 2`（シェード2＝通常輝度）で算出し、ロック状態のマップデータへ直接書き込み。

## 🔮 今後の予定

- [x] パケット分割送信 / ディザリング / プレビュー / 壁・床切替 / 128×128対応 / 背景色選択
- [x] マップアートモード / ログイン時自動配布
- [x] サイズ指定の反映修正（縦横比維持・MAP等倍配置・スライダー即時反映）
- [x] GUI多言語対応（English / 日本語）
- [ ] Undo（設置取り消し）機能
- [ ] 必要なブロック数と種類のリスト表示機能

## 📄 ライセンス

MIT License
