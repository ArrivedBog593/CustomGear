# Items & Accessories

An `item` is anything that is not food, a tool or armor: a gem, a coin, a crafting
part — or an amulet that gives effects while you carry it or wear it in an
accessory slot.

## Simple Item — Example

```json
{
  "id": "ruby",
  "type": "item",
  "names": {
    "en_us": "Ruby",
    "es_mx": "Rubí"
  },
  "tags": ["c:gems", "c:gems/ruby"],
  "texture": {
    "refs": { "item": "textures/ruby.png" }
  }
}
```

## Amulet — Example

```json
{
  "id": "night_amulet",
  "type": "item",
  "names": {
    "en_us": "Night Amulet",
    "es_mx": "Amuleto Nocturno"
  },
  "accessory_slots": ["necklace"],
  "inventory_effects": [ { "effect": "minecraft:night_vision", "amplifier": 0 } ],
  "worn_effects":      [ { "effect": "minecraft:jump_boost",   "amplifier": 1 } ],
  "texture": {
    "refs": { "item": "minecraft:item/heart_of_the_sea" }
  }
}
```

Carried anywhere in the inventory, it gives Night Vision. Worn in the necklace
slot, it gives Night Vision **and** Jump Boost II.

## Effects While Carried or Worn

| Field               | When the effects apply                                                                    |
|---------------------|-------------------------------------------------------------------------------------------|
| `inventory_effects` | The item is anywhere in the inventory (hotbar, armor and offhand included) **or worn** in an accessory slot |
| `worn_effects`      | Only while the item is worn in an accessory slot                                          |

Each is a list of [effect objects](common-fields.md#effect-object), so another
mod's effects work as well as vanilla's.

- **Worn counts as carried.** Putting an amulet in its accessory slot frees the
  inventory space and keeps every effect. Use `worn_effects` only for what
  should need the item equipped.
- **Every item adds its effects.** Carry an amulet of Night Vision, another of
  Regeneration and one of Jump Boost, and you get all three.
- **The highest level wins.** Two items with Regeneration I give Regeneration I,
  not II; with one Regeneration I and one Regeneration II you get II. A stack
  counts once: ten amulets in one slot are one amulet.
- **Potions are left alone.** A real potion stronger or longer than the item's
  effect keeps running, and taking the item off does not cut it short.
- The effects last a few seconds and are renewed every second, like a beacon's,
  so they end shortly after the item is gone even if something goes wrong.
- They also work on `food`, though carrying is the only way: food has no
  accessory slots of its own unless you give it some.

The tooltip lists both groups when Shift is held.

## Accessory Slots

`accessory_slots` lists the slots the item can be worn in: Curios on NeoForge,
Trinkets or Curios Fabric on Fabric, Accessories on both. It is the same list
backpacks take, and `/customgear reload` applies a change to it. The
slot names, how they translate between the three mods and how to ask for more slots are in
[Accessory Slots](accessory-slots.md).

```json
"accessory_slots": ["ring"]
```

An entry can also ask for more of a slot, for a pack where rings are meant to
be stacked up: `{ "slot": "ring", "size": 4 }`. See
[How many of a slot](accessory-slots.md#how-many-of-a-slot).

Both mods are optional. Without them nothing can be worn: `inventory_effects`
still work while the item is carried, and `worn_effects` never apply.
`worn_effects` without `accessory_slots` loads, but the log warns that it can
never apply.

## Stack size

An item with `accessory_slots`, `inventory_effects` or `worn_effects` stacks
**one at a time**, like other mods' rings and amulets: each one is meant to be
a single piece. Everything else stacks to 64, as in vanilla. `max_stack_size`
sets any other value from 1 to 99:

```json
"max_stack_size": 16
```

It is fixed when the game starts, like every item property, so changing it —
or giving an item its first effect — needs a restart. `/customgear reload`
leaves it as it was.

## Fields

| Field               | Type    | Default | Description                                                                 |
|---------------------|---------|---------|-----------------------------------------------------------------------------|
| `max_stack_size`    | Int     | 64, or 1 with slots or effects | How many fit in one stack, 1 to 99. See [Stack size](#stack-size) |
| `accessory_slots`   | List    | empty   | Accessory slots the item can be worn in (Curios, Trinkets or Accessories), each a name or `{slot, size}` |
| `inventory_effects` | List    | —       | [Effects](common-fields.md#effect-object) while carried or worn             |
| `worn_effects`      | List    | —       | [Effects](common-fields.md#effect-object) only while worn in an accessory slot |

Every other field — `names`, `texture`, `tags`, `fire_resistant`, `recipe`,
`mob_drops` — is in [Common Fields](common-fields.md),
[Textures & Models](textures-and-models.md), [Recipes](recipes.md) and
[Mob Drops](mob-drops.md).
