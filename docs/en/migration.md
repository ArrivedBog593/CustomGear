# Migration

Breaking changes only — things that make a JSON file that worked in one version
behave differently or stop loading in the next. Everything additive lives in the
[CHANGELOG](../../CHANGELOG.md).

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
