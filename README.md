# Colorful Redstone

**15 colored redstone systems for Minecraft, on Fabric and NeoForge.**

Colorful Redstone adds colored variants of redstone dust, torches, repeaters, comparators and blocks. Each color is its own signal channel, so you can run many circuits right next to each other without cross-talk.

Download: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/colorful-redstone)

## Supported Versions

The `main` branch always holds the newest version. Every Minecraft version has its own branch with the code that matches it.

| Minecraft | Branch | Java | Needs |
|---|---|---|---|
| 26.4 | `26.x/26.4` | 25 | Fabric API on Fabric |
| 26.1, 26.1.1, 26.1.2, 26.2, 26.3 | `26.x/<version>` | 25 | Architectury API, plus Fabric API on Fabric |
| 1.21.1 to 1.21.11 | `1.21.x/<version>` | 21 | Architectury API, plus Fabric API on Fabric |

Loaders: **Fabric** and **NeoForge**. On NeoForge 26.1 and 26.1.1 the jar already contains Architectury API.

## What It Adds
For every dye color except red (15 colors, 75 items):
- Colored Dust
- Block of Colored Redstone
- Colored Torch
- Colored Repeater
- Colored Comparator

Vanilla redstone is the red channel and stays vanilla.

## How It Behaves
- Parts of the same color connect and transmit signals like vanilla redstone, with the same strength, timing and rules.
- Dust of different colors never connects or passes signals to each other, not even through solid blocks.
- Repeaters, comparators and torches work inside their own color.
- Vanilla redstone dust bridges between colors, but every step costs one signal level like normal dust.

## Crafting
All recipes follow vanilla progression, with colored ingredients and results, and show up in the recipe book.

| Result | Recipe |
|---|---|
| 8 Colored Dust | 8 redstone dust around 1 dye |
| 1 Redstone Dust | 1 colored dust |
| Block of Colored Redstone | 9 matching colored dust |
| 9 Colored Dust | 1 matching block |
| Colored Torch | matching colored dust above a stick |
| Colored Repeater | vanilla repeater recipe with colored torches |
| Colored Comparator | vanilla comparator recipe with colored torches |

## Installation
1. Install Minecraft and Fabric Loader or NeoForge.
2. Install the libraries from the table above.
3. Put the Colorful Redstone jar into your `mods` folder.

## Building
Check out the branch of the Minecraft version you need and run `./gradlew build`. The jars appear in `fabric/build/libs` and `neoforge/build/libs`.

## Modpacks
You may include Colorful Redstone in modpacks.

## Reporting Bugs
Please include the Minecraft version, the loader and its version, the mod version, steps to reproduce, and the log or crash report if there is one.

## License
[MIT](LICENSE)
