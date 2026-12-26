# Getting Started

## Installation

1. Install [NeoForge](https://neoforged.net/) or [Fabric](https://fabricmc.net/) for Minecraft 1.21.11 (Fabric API comes inside the mod's jar)
2. Place the jar for your loader, `customgear-neoforge-1.x.x+mc1.21.11.jar` or `customgear-fabric-1.x.x+mc1.21.11.jar`, in your `mods/` folder
3. Launch the game once to generate the `customgear/` folder inside `.minecraft/`
4. Add your JSON files to `.minecraft/customgear/` — or drop a content `.zip` into `.minecraft/customgear/packs/` (see [Content Packs](content-packs.md))
5. Restart the game

> **JSON syntax note:** Standard JSON does not allow trailing commas. A trailing comma after the last element in an object or array will cause the file to be silently skipped on load.

## JSON File Structure

All JSON files go inside `.minecraft/customgear/`. Each file defines one item, set, block, or fluid. Files can be organized in any subfolder structure you prefer.

Content can also be packaged as `.zip` files inside `packs/` — see [Content Packs](content-packs.md).

You can write them by hand or with the [JSON editor](https://arrivedbog593.github.io/CustomGear/), a web page with a form for every type below. It also opens files you already have, and points out mistakes.

### Supported types

| Type         | Description                                                     |
|--------------|-----------------------------------------------------------------|
| `armor_set`  | Full armor set (helmet, chestplate, leggings, boots)            |
| `tool_set`   | Full tool set (pickaxe, axe, shovel, hoe)                       |
| `weapon_set` | Full weapon set (sword, bow, crossbow, shield)                  |
| `sword`      | Individual sword                                                |
| `bow`        | Individual bow                                                  |
| `crossbow`   | Individual crossbow                                             |
| `shield`     | Individual shield                                               |
| `pickaxe`    | Individual pickaxe                                              |
| `axe`        | Individual axe                                                  |
| `shovel`     | Individual shovel                                               |
| `hoe`        | Individual hoe                                                  |
| `food`       | Consumable food item                                            |
| `item`       | Simple item, or an amulet with effects — see [Items & Accessories](items.md) |
| `block`      | Block with optional per-face textures and directional placement |
| `fluid`      | Fluid with bucket, configurable spread and contact effects      |
| `container`    | Barrel, chest, shulker or backpack — see [Containers](containers.md) |
| `tag_patch`    | Adds or removes entries in any tag — see [Tags](tags.md) |
| `recipe_patch` | Adds recipes for other mods' machines or removes existing ones — see [Recipes](recipes.md) |
