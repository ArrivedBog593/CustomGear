# Migration

Breaking changes only — things that make a JSON file that worked in one version
behave differently or stop loading in the next. Everything additive lives in the
[CHANGELOG](../../CHANGELOG.md).

## Minecraft 1.21.11 → 26.1.2

Minecraft 26.1.2 runs on Java 25. Content files need no change, with one
exception.

### `recipe_patch`: vanilla recipes with a new ID

Minecraft renamed some of its recipes. A `recipe_patch` that removes or replaces
one by its old ID does nothing on 26.1.2, and the log says the recipe was not
found. All are in the `minecraft` namespace; `<x>` is `slab`, `stairs` or `wall`:

| 1.21.11 | 26.1.2 |
|---------|--------|
| `chiseled_stone_bricks_stone_from_stonecutting` | `chiseled_stone_bricks_from_stone_stonecutting` |
| `quartz_slab_from_stonecutting` | `quartz_slab_from_quartz_block_stonecutting` |
| `stone_brick_walls_from_stone_stonecutting` | `stone_brick_wall_from_stone_stonecutting` |
| `end_stone_brick_<x>_from_end_stone_brick_stonecutting` | `end_stone_brick_<x>_from_end_stone_bricks_stonecutting` |
| `mossy_stone_brick_<x>_from_mossy_stone_brick_stonecutting` | `mossy_stone_brick_<x>_from_mossy_stone_bricks_stonecutting` |
| `prismarine_brick_<x>_from_prismarine_stonecutting` | `prismarine_brick_<x>_from_prismarine_bricks_stonecutting` |

`armor_dye` and `banner_duplicate` are now one recipe per item:
`leather_helmet_dyed`, `red_banner_duplicate`… `/customgear recipes` lists the
IDs of any item. Removing by `remove_output` works the same on every version.

## Minecraft 1.21.1 → 1.21.11

### Accessory slots: Curios and Trinkets only

The Accessories mod does not exist for Minecraft 1.21.11, so on 1.21.11 Custom
Gear works with Curios (NeoForge) and Trinkets (Fabric) only. In
`accessory_slots`, the names only Accessories used no longer translate to the
other two; write the Curios or Trinkets name instead:

| Accessories name | Curios     | Trinkets                         |
|------------------|------------|----------------------------------|
| `hat`            | `head`     | `head/hat`                       |
| `cape`           | `body`     | `chest/cape`                     |
| `hand`           | `hands`    | `hand/glove`                     |
| `wrist`          | `bracelet` | `hand/wrist`                     |
| `shoes`          | `feet`     | `feet/shoes`                     |
| `pocket`         | `curio`    | `trinket/trinket`                |

The names Accessories shares with Curios (`face`, `necklace`, `back`, `ring`,
`belt`, `anklet`, `charm`) keep working. An old name is not rejected: like any
name the two mods do not ship, it is used as written and the log warns about
it. A name with a namespace (`aether:ring`) is ignored, with a warning.

## 1.1.0 → 1.2.0

### Fabric: armor without `trimmable` no longer takes trims

On Fabric, an armor set without `"trimmable": true` still took smithing trims
in 1.1.0 and before: the removal that keeps it out of
`#minecraft:trimmable_armor` was written only the way NeoForge reads it. It now
works on both loaders, as the docs always said. A set that should keep taking
trims on Fabric needs `"trimmable": true`, as on NeoForge. The same fix makes a
`tag_patch` `remove` work on Fabric.

### Fabric API 0.116.19 or newer

On Fabric, Custom Gear now asks for Fabric API 0.116.19 or newer for 1.21.1;
before, any version was accepted. An older one stops the game from starting
with a message naming the version.

## 1.0.0 → 1.1.0

### Block textures: everything goes in `refs`

The `faces` object and the `block` key are gone. Both had a twin in `refs` that
did the same thing, and now `refs` is the only place, as it already was for
items, weapons, fluids and containers.

| 1.0.0                         | 1.1.0                      |
|-------------------------------|----------------------------|
| `texture.refs.block`          | `texture.refs.all`         |
| `texture.faces.<face>`        | `texture.refs.<face>`      |

The values stay the same; only where they are written changes. Before:

```json
"texture": {
  "faces": {
    "top":   "minecraft:block/stone",
    "side":  "minecraft:block/stone",
    "north": "minecraft:block/furnace_front_on"
  }
}
```

After:

```json
"texture": {
  "refs": {
    "top":   "minecraft:block/stone",
    "side":  "minecraft:block/stone",
    "north": "minecraft:block/furnace_front_on"
  }
}
```

A block that still uses either one loads with the default texture, and the log
names the block and what to change:

```
[CustomGear] Block 'multi_ore': 'texture.faces' was removed in 1.1.0 — move its keys into 'texture.refs' (see Migration in the docs).
[CustomGear] Block 'my_ore': 'refs.block' was renamed to 'refs.all' in 1.1.0 — the block uses the default texture until it is renamed.
```

The same goes for barrels that declared their faces, `top_open` or `particle`
inside `faces`.
