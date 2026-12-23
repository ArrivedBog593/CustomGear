# Storm pack

[Español](README_ES.md)

The example pack from the Custom Gear video: a sword, a tool set, an armor set
with a 3D model, a gem, a food, an ore, a block, a fluid, a chest and a
backpack. Every texture is its own, so nothing else is needed to try it.

**Install:** download [`storm-example.zip`](storm-example.zip) (do not extract
it), put it in `customgear/packs/` inside your game folder and start the game.

**Look inside:** the same files are in [`customgear/`](customgear). To edit
them, copy that folder's contents into your own `customgear/` folder instead
of using the zip.

| File | What it shows |
|---|---|
| `gear/storm_blade.json` | A sword: names in two languages, stats, an effect while held, a recipe, a repair material |
| `gear/storm_tools.json` | A tool set; the hoe tills 3×3 |
| `gear/storm_armor.json` | An armor set: 3D model, set bonus, fire resistance |
| `items/storm_gem.json` | A material that mobs drop |
| `items/thunder_fruit.json` | A food with effects |
| `blocks/storm_ore.json`, `blocks/storm_block.json` | Blocks |
| `fluids/liquid_storm.json` | A fluid with its bucket |
| `containers/storm_chest.json` | A 54-slot chest |
| `containers/storm_backpack.json` | A 27-slot backpack for the `back` slot |

The 3D armor model needs GeckoLib, and wearing the backpack needs an
accessories mod such as Curios.

You may use, change and share the files of this folder in your own packs.

The modpack part of the video uses [`../atm10`](../atm10).
