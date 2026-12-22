# Commands

| Command                      | Permission | Description                                                                                                                                                  |
|------------------------------|------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `/customgear reload`         | OP level 2 | Reloads all JSON files and textures without restarting                                                                                                       |
| `/customgear recipes [item]` | Everyone   | Lists the recipes that make an item (the one in hand by default), with click-to-copy IDs. See [recipe_patch](recipes.md#changing-other-recipes-recipe_patch) |
| `/customgear dump`           | OP level 2 | Writes everything the mod generates from your files (models, blockstates, lang, recipes, loot tables, tags) to `.minecraft/customgear/dump/<date-time>/`, to inspect it. Changes nothing in the game, and the mod never reads that folder as content |

## What the reload command updates

- Names of everything: items, food, armor, tools, weapons, blocks, containers (backpacks included), fluids and their buckets — at once
- Held effects (weapons and tools)
- Piece effects and set bonuses (armor)
- Fluid contact effects and burning behavior
- Recipes, tags, block loot tables and accessory slots (see below)
- Block mining tags — `required_tool` changes and `harvest_level` adjustments (1–4)
- Durability display
- Textures and models, and the icon and name of an accessory slot — **after pressing F3+T** (the game only reloads client resources on demand)
- Mob drop settings (`chance`, `min`/`max`, `entities`)
- Damage, attacker, and conditional resistance (including `show_player_resistances`)

Recipes, tags, block loot tables, `recipe_patch` and accessory slots are data
pack files, and only a data pack reload applies them. The command runs that
reload **only when one of them changed**, and says so in the chat before it
starts. In a large modpack it can freeze the game for a few seconds, as
`/reload` does. When you only changed names, effects, resistances or drops,
the command skips it and finishes at once. There is no need to run `/reload`
after it.

On a server, the command reloads the server's files. What a player sees —
names, textures, models — comes from their own copy of the files, so it
changes for them when they restart the game with the new ones.

## What requires a full game restart

- Attack damage and attack speed
- Armor defense, toughness, and knockback resistance
- Tool mining speed and tool tier (tool sets)
- Enabling/disabling a block's drop requirement (`harvest_level` 0 ↔ ≥1)
- Adding or removing items (new or deleted JSON files)
- Changing item IDs
- `fire_resistant` changes
- `max_stack_size` (and the default it takes when an item gains or loses accessory slots or effects)
- A fluid's flow and look: `flow_delay`, `spread_distance`, `infinite_source`, `light_level`, its textures and its tint (`allow_tint`, `color`)
- Switching an armor layer between mechanisms (reference ↔ custom ↔ transparent)
- Adding or removing the `armor_3d` block (3D rendering is baked at registration)
