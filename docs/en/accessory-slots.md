# Accessory Slots

`accessory_slots` lists the accessory slots something can be worn in. Two
accessory mods are supported, both optional: **Curios** (NeoForge, and
Fabric through its port **Curios Fabric**) and **Trinkets** (Fabric). Two kinds
of content take the list:

- **Items and food**, such as amulets and rings, with their effects while worn.
  See [Items & Accessories](items.md#accessory-slots).
- **Backpacks**, which also open with the keybind while worn. See
  [Containers](containers.md#accessory-slots).

On an item the list sits at the top level; on a backpack, inside `container`:

```json
{
  "id": "night_amulet",
  "type": "item",
  "accessory_slots": ["necklace"]
}
```

```json
{
  "container": {
    "type": "backpack",
    "slots": 27,
    "accessory_slots": ["back", "charm"]
  }
}
```

Everything this page says about Curios is also true of
[Curios Fabric](https://www.curseforge.com/minecraft/mc-mods/curios-refabric):
the slots have the same names. See
[Curios Fabric with Trinkets](#curios-fabric-with-trinkets).

## Slot names

Write a slot the way either mod names it: Curios uses one word (`bracelet`),
Trinkets a group and a slot (`hand/wrist`). The name is translated for the
other one, so the same file works with whichever mod the player has. These are
all the slots the two ship, one per row:

| Meant for                | Curios     | Trinkets                           |
|--------------------------|------------|------------------------------------|
| hats, crowns             | `head`     | `head/hat`                         |
| masks, glasses           | `face` *   | `head/face`                        |
| necklaces, amulets       | `necklace` | `chest/necklace`                   |
| capes, cloaks            | `body`     | `chest/cape`                       |
| backpacks, wings         | `back`     | `chest/back`                       |
| gloves                   | `hands`    | `hand/glove` and `offhand/glove`   |
| rings                    | `ring`     | `hand/ring` and `offhand/ring`     |
| bracelets                | `bracelet` | `hand/wrist` and `offhand/wrist` * |
| belts                    | `belt`     | `legs/belt`                        |
| anklets                  | `anklet` * | `feet/aglet`                       |
| shoes                    | `feet` *   | `feet/shoes`                       |
| charms, trinkets         | `charm`    | `charm/charm` *                    |
| any accessory, generic   | `curio`    | `trinket/trinket` *                |

\* **Created by this mod.** The mod in that column does not ship the slot, so
Custom Gear adds it there, with its own icon and name, as soon as one of your
items declares it. An item for `["bracelet"]` gets a wrist slot on Trinkets, and
one for `["feet/shoes"]` a feet slot on Curios.

The **generic slot** takes anything that fits any other slot, other mods'
accessories included: Curios' `curio` does it on its own, and the one this mod
creates on Trinkets asks every other slot, by its tag and by what it accepts in
code (some mods, like Inmis, pick their items in code).

An item that **declares** the generic slot fits **every** slot, not only the
generic one. That is what `curio` means on Curios, and Custom Gear gives it
the same meaning on Trinkets (through its `trinkets:all` tag). For an item that
goes in a few slots and in the generic one too, declare just those slots: the
generic slot takes it anyway.

Curios' `hands`, `ring` and `bracelet` belong to neither hand, while Trinkets
has one of each per hand. So `hands` fits both glove slots on Trinkets, and
either glove slot fits `hands` on Curios; the same goes for `ring` and
`bracelet`.

Other mods can add more slots to either of them. A name that is in no column is
used as written for the mod whose form it is in, and the log warns about it
rather than rejecting it, in case it is a misspelling. A name with a namespace
(`aether:ring`) is not a slot either mod knows: the entry is ignored, with a
warning, and the rest of the file still loads.

The slots you declare are also **given to the player**, so they exist
without needing another mod to provide them. Only the declared ones — installing
this mod to make a sword does not fill your accessory inventory with empty
slots. Curios Fabric already gives every player all the ones it ships except
`curio`.

### Curios Fabric with Trinkets

Installed together, they are separate inventories, each with its own screen.
Your items go in the slots of both, and a worn effect or a worn backpack works
from either.

**Curios Fabric Compat**, a mod of its own, joins them: the slots and items of
Trinkets show in the Curios Fabric inventory. With it, Custom Gear only uses
Curios Fabric's slots, so none of yours appears twice.

### Icons of the slots this mod creates

The slots marked \* in the table draw icons Custom Gear ships, 16×16 PNGs a
resource pack can replace like any other texture. A GUI pack that recolors
other mods' slot icons (Mandala's GUI and the like) does not know these, so
they keep their default look next to the recolored ones; add these paths to the
pack to match:

| Slot                         | File in a resource pack                                      |
|------------------------------|--------------------------------------------------------------|
| Curios `face`, `anklet`, `feet` | `assets/customgear/textures/gui/slots/curios/<slot>.png`   |
| Trinkets wrist (main hand)   | `assets/customgear/textures/gui/slots/trinkets/wrist.png`    |
| Trinkets wrist (off hand)    | `assets/customgear/textures/gui/slots/trinkets/wrist_mirrored.png` |
| Trinkets `trinket/trinket`   | `assets/customgear/textures/gui/slots/trinkets/trinket.png`  |

Trinkets' `charm/charm` uses the charm icon Trinkets itself ships, so a pack
for Trinkets already covers it.

## How many of a slot

Both mods give one of each slot unless a mod asks for more. To ask for more,
write the entry as an object with a `size`:

```json
"accessory_slots": ["necklace", { "slot": "ring", "size": 4 }]
```

The size is a **minimum**: it raises the slot when nobody else asks for as
many and never takes slots away from another mod. If one already gives 6
rings, the player keeps 6; if one gives 3 and your item asks for 4, the
player gets 4. When several of your items ask for different sizes, the largest
wins too. Curios and Trinkets both keep the largest size any mod declares, so
the size goes in their data files.

Where one slot becomes two on Trinkets — `ring`, `hands` and `bracelet` are one
slot on Curios and one per hand there — Trinkets gets the same number in total,
shared between the hands with the main hand first:

| Entry                           | Curios | Trinkets: main hand + off hand |
|---------------------------------|--------|--------------------------------|
| `"ring"`                        | 1      | 1 + 0                          |
| `{ "slot": "ring", "size": 2 }` | 2      | 1 + 1                          |
| `{ "slot": "ring", "size": 3 }` | 3      | 2 + 1                          |
| `{ "slot": "ring", "size": 4 }` | 4      | 2 + 2                          |

The item still fits either hand, so it also goes in an off-hand slot another
mod provides. Written the Trinkets way, `{ "slot": "hand/ring", "size": 2 }`
gives 2 on the main hand on Trinkets and 2 `ring` slots on Curios.

The size has to be 1 or more. Only the number of slots changes: the icon, the
order and what fits in the slot stay as the mod that ships it defines them.

Use a size only on a slot some mod defines (or this mod creates, see the
table). A size on a slot nobody defines — a misspelling, or a mod that is not
installed — **creates** it, as a slot with no icon of its own. The log warns
about it.

### Naming a slot of your own

A slot you invent shows its id ("Test_pouch") unless you name it, and has no
icon of its own. Add `names` to its entry, in any language, and optionally an
`icon`:

```json
"accessory_slots": [
  { "slot": "test_pouch", "size": 1, "icon": "textures/pouch_slot.png",
    "names": { "en_us": "Pouch", "es_mx": "Faltriquera" } },
  { "slot": "legs/test_pouch", "size": 1, "names": { "en_us": "Pouch", "es_mx": "Faltriquera" } }
]
```

The first entry is the slot on Curios, the second on Trinkets, where every slot
belongs to a group. A language you leave out shows the English name. Both mods
draw slot names and icons themselves, so both take effect after F3+T, not with
`/customgear reload` alone. Until then a new icon can show as the magenta and
black missing texture. When two items name the same slot differently, the
first one loaded wins and the log says so.

`icon` is a 16×16 PNG of yours or another texture in the short form
(`minecraft:item/rabbit_hide`), as in every other texture key. Draw it in the
style of the mod that shows it: Curios' icons are a #555555 outline on
transparency, Trinkets' a #8B8B8B shape with that outline. It needs the `size`
that creates the slot. Without `icon`, Curios shows its generic slot icon, and
Trinkets this mod's generic one if the slot has `names`; with neither, Trinkets
shows the missing-texture checkerboard, since the slot could be another mod's
and an icon from here would replace that mod's.

A slot from the table already has its name and icon: `names` and `icon` on it
are ignored, with a warning.

> `/customgear reload` applies a change to `accessory_slots`, including a slot
> the player did not have before: it appears in the same reload.

Both mods are optional: without either of them `accessory_slots` simply does
nothing.
