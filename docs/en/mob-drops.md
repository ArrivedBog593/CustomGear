# Mob Drops

Items and food can drop from mobs on death via the `mob_drops` object, or a
list of them (see [Several drop tables](#several-drop-tables)):

```json
{
  "mob_drops": {
    "chance": 0.10,
    "min": 1,
    "max": 3,
    "requires_player_kill": true,
    "looting_mode": "count",
    "entities": ["all"]
  }
}
```

| Field                  | Type    | Default   | Description                                                                                                                                                                                                   |
|------------------------|---------|-----------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `chance`               | Double  | 0.05      | Drop probability per kill (0.0 representing 0% chance and 1.0 representing 100% chance)                                                                                                                       |
| `min` / `max`          | Int     | 1 / 1     | Dropped count range                                                                                                                                                                                           |
| `requires_player_kill` | Boolean | `false`   | Requires recent player damage — not the killing blow. Set to `true` for an economy, or a fall damage farm can print currency                                                                                  |
| `looting_mode`         | String  | `"count"` | How Looting affects this drop: `"count"`, `"chance"` or `"none"`. See below                                                                                                                                   |
| `looting_chance_bonus` | Double  | 0.01      | Probability added per Looting level, in `"chance"` mode only                                                                                                                                                  |
| `entities`             | List    | —         | **Required.** `["all"]` = every mob (vanilla and modded); exact IDs (`"minecraft:zombie"`); entity tags (`"#minecraft:undead"`); mod wildcards (`"mekanism:*"`). Omitted = drop disabled (with a log warning). See [Entities](entities.md) |

> 💥 **`requires_player_kill` defaults to `false`.** Declare it explicitly if
> you run an item economy — the parser warns on every item that leaves it
> undeclared.

Drops follow vanilla's own rules for loot: a **baby animal drops nothing**
(a calf or a piglet), while monsters drop at any age, baby zombies included.
With the `doMobLoot` game rule off, nothing drops.

**Looting modes.** Vanilla uses two separate mechanisms and never both at
once, so you pick one:

| Mode       | Effect                                                                                           | Vanilla equivalent              |
|------------|--------------------------------------------------------------------------------------------------|---------------------------------|
| `"count"`  | Adds 0..level to the rolled amount. Applied before the empty check, and **not** clamped to `max` | Rotten flesh, string, gunpowder |
| `"chance"` | Raises the drop probability, leaving the amount alone                                            | Wither skeleton skulls          |
| `"none"`   | Looting does nothing                                                                             | —                               |

Looting is read from the killer's main hand, so a mob you damaged but did not
finish gets no bonus.

> With `"chance"` mode and `max: 0` nothing can ever drop: raising the
> probability still leads to a roll of zero. Use `"count"` if you want Looting
> to create items from a zero base.

`min` may be `0`, matching vanilla drops like rotten flesh (0–2). Remember it
compounds with `chance`: a 25% chance of 0–2 drops something roughly 17% of the
time.

## Several drop tables

`mob_drops` can be a list, each entry with its own mobs and values. Use it when
one group of mobs should drop the item differently from another:

```json
"mob_drops": [
  { "entities": ["#minecraft:undead"],         "chance": 0.5, "min": 1, "max": 2, "looting_mode": "count" },
  { "entities": ["minecraft:zombie_villager"], "chance": 0.1, "min": 1, "max": 1, "looting_mode": "chance" }
]
```

**Specificity, not order**, as with [damage resistances](damage-resistances.md):
when a mob matches several entries, the one that names it most closely wins,
even when its values are lower, and the others do not roll for it. From most to
least specific:

| Level | In `entities`                 | Matches              |
|-------|-------------------------------|----------------------|
| 1     | `"minecraft:zombie_villager"` | that mob only        |
| 2     | `"#minecraft:undead"`         | the mobs in the tag  |
| 3     | `"mekanism:*"`                | every mob of the mod |
| 4     | `"all"`                       | any mob              |

With the example above, in any order:

| Mob              | Entry that wins          | Drop                     |
|------------------|--------------------------|--------------------------|
| Zombie villager  | its exact id (level 1)   | 10%, 1, Looting: chance  |
| Zombie, skeleton | the undead tag (level 2) | 50%, 1-2, Looting: count |
| Cow              | none                     | nothing                  |

If a mob matches two entries at the same level (two tags that share it, such as
`#minecraft:undead` and `#minecraft:zombies`), the first in the list wins. The
parser warns when the same id, tag or wildcard appears in two entries; it cannot
see overlaps between different tags, which are only filled once the world
loads.

The winning entry's own conditions still apply: if it requires a player kill
and there was none, nothing drops, even if a more general entry would not have
required one.

Players, armor stands, boats, and minecarts never drop items. Changes apply live with `/customgear reload` — you can tune your server's economy without restarting.

Items with `mob_drops` show a **"Dropped by"** section in their tooltip (hold Shift): each source mob with the amount a drop gives and its chance, such as `Cow 0-1 (25%)`, plus a note when Looting raises either. Each entry of a list is shown with its
own values, and tags read as their name ("Undead" for `#minecraft:undead`).
