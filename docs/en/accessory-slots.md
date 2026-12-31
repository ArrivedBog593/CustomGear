# Accessory Slots

`accessory_slots` lists the accessory slots something can be worn in. Three
accessory mods are supported, all optional: **Curios** (NeoForge, and Fabric
through its port **Curios Fabric**), **Trinkets** (Fabric) and **Accessories**
(both). Two kinds of content take the list:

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
[Curios Fabric with Trinkets or Accessories](#curios-fabric-with-trinkets-or-accessories).

## Slot names

Write a slot the way any of the three mods names it: Curios and Accessories
use one word (`bracelet`, `wrist`), Trinkets a group and a slot
(`hand/wrist`). The name is translated for the other two, so the same file
works with whichever mod the player has. These are all the slots the three
ship, one per row:

| Meant for                | Curios     | Trinkets                         | Accessories |
|--------------------------|------------|----------------------------------|-------------|
| hats, crowns             | `head`     | `head/hat`                       | `hat`       |
| masks, glasses           | `face` *   | `head/face`                      | `face`      |
| necklaces, amulets       | `necklace` | `chest/necklace`                 | `necklace`  |
| capes, cloaks            | `body`     | `chest/cape`                     | `cape`      |
| backpacks, wings         | `back`     | `chest/back`                     | `back`      |
| gloves                   | `hands`    | `hand/glove` and `offhand/glove` | `hand`      |
| rings                    | `ring`     | `hand/ring` and `offhand/ring`   | `ring`      |
| bracelets                | `bracelet` | `hand/wrist` and `offhand/wrist` * | `wrist`   |
| belts                    | `belt`     | `legs/belt`                      | `belt`      |
| anklets                  | `anklet` * | `feet/aglet`                     | `anklet`    |
| shoes                    | `feet` *   | `feet/shoes`                     | `shoes`     |
| charms, trinkets         | `charm`    | `charm/charm` *                  | `charm`     |
| any accessory, generic   | `curio`    | `trinket/trinket` *              | `pocket` *  |

\* **Created by this mod.** The mod in that column does not ship the slot, so
Custom Gear adds it there, with its own icon and name, as soon as one of your
items declares it. An item for `["bracelet"]` gets a wrist slot on Trinkets, and
one for `["shoes"]` a feet slot on Curios.

The **generic slot** takes anything that fits any other slot, other mods'
accessories included: Curios' `curio` does it on its own, and the slots this
mod creates ask every other slot, by its tag and by what it accepts in code
(some mods, like Inmis, pick their items in code). Accessories' unique slots,
which one mod reserves for one use (like its cosmetic armor slots, which take
any armor piece), do not count. Accessories' compatibility
layer adds this slot as `pocket` when Curios is installed too (on NeoForge);
then Custom Gear uses the layer's and does not create its own. The layer only
does it when `"addPocketSlot": true` is set in `config/accessories_compat.json5`
(it is off by default); without it, that setup has no generic slot. The layer
does not sync that option, so on a server set the same value on the server and
every client: the server decides whether the slot exists. With the layer
on Trinkets' side only, Custom Gear creates `pocket` in Accessories but not
`trinket/trinket`, which the layer would turn into a second generic slot.

An item that **declares** the generic slot fits **every** slot, not only the
generic one. That is what `curio` means on Curios, and Custom Gear gives it
the same meaning on Trinkets and Accessories (through their `trinkets:all`
and `accessories:any` tags). For an item that goes in a few slots and in the
generic one too, declare just those slots: the generic slot takes it anyway.

Curios' `hands`, `ring` and `bracelet` belong to neither hand, while Trinkets
has one of each per hand. So `hands` fits both glove slots on Trinkets, and
either glove slot fits `hands` on Curios; the same goes for `ring` and
`bracelet`. Accessories, like Curios, has one slot for both hands.

Other mods can add more slots to any of them. A name that is in no column is
used as written for the mod whose form it is in, and the log warns about it
rather than rejecting it, in case it is a misspelling. Another mod's
Accessories slot can be written with its namespace (`aether:ring`).

The slots you declare are also **given to the player**, so they exist
without needing another mod to provide them. Only the declared ones — installing
this mod to make a sword does not fill your accessory inventory with empty
slots. Accessories already gives every player all twelve of its slots, and
Curios Fabric all the ones it ships except `curio`.

### With Accessories and Curios or Trinkets together

Accessories ships a compatibility layer that makes Curios and Trinkets items
work in its slots. Custom Gear writes the files of all three mods, so its items
go in the right Accessories slot with or without that layer. With the layer
installed, Curios and Trinkets are views of Accessories, and the slots a worn
backpack or amulet is looked for in are Accessories' own.

### Curios Fabric with Trinkets or Accessories

Installed together, they are separate inventories, each with its own screen.
Your items go in the slots of all of them, and a worn effect or a worn backpack
works from any.

**Curios Fabric Compat**, a mod of its own, joins them: the slots and items of
Trinkets and Accessories show in the Curios Fabric inventory. With it, Custom
Gear only uses Curios Fabric's slots, so none of yours appears twice. The ones
Compat brings from the other mods stay: with Accessories there is a second
anklet and a second shoe slot, Accessories' own, if one of your items declares
those.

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
| Accessories `pocket`         | `assets/customgear/textures/gui/slots/accessories/pocket.png` |

Trinkets' `charm/charm` uses the charm icon Trinkets itself ships, and with
Accessories' compatibility layer installed `pocket` uses the layer's, so a pack
for those mods already covers both.

## How many of a slot

The three mods give one of each slot unless a mod asks for more (Accessories
gives two rings and two glove slots). To ask for more, write the entry as an
object with a `size`:

```json
"accessory_slots": ["necklace", { "slot": "ring", "size": 4 }]
```

The size is a **minimum**: it raises the slot when nobody else asks for as
many and never takes slots away from another mod. If one already gives 6
rings, the player keeps 6; if one gives 3 and your item asks for 4, the
player gets 4. When several of your items ask for different sizes, the largest
wins too.

- **Curios and Trinkets** keep the largest size any mod declares, so the size
  goes in their data files.
- **Accessories** does not: each of its files sets a number or adds to it. So
  Custom Gear tops the player up in game instead, adding only the slots that
  are missing, when the player joins, respawns, and after every reload.

Where one slot becomes two on Trinkets — `ring`, `hands` and `bracelet` are one
slot elsewhere and one per hand there — Trinkets gets the same number in total,
shared between the hands with the main hand first:

| Entry                           | Curios and Accessories | Trinkets: main hand + off hand |
|---------------------------------|------------------------|--------------------------------|
| `"ring"`                        | 1                      | 1 + 0                          |
| `{ "slot": "ring", "size": 2 }` | 2                      | 1 + 1                          |
| `{ "slot": "ring", "size": 3 }` | 3                      | 2 + 1                          |
| `{ "slot": "ring", "size": 4 }` | 4                      | 2 + 2                          |

The item still fits either hand, so it also goes in an off-hand slot another
mod provides. Written the Trinkets way, `{ "slot": "hand/ring", "size": 2 }`
gives 2 on the main hand on Trinkets and 2 `ring` slots on Curios and
Accessories.

The size has to be 1 or more. Only the number of slots changes: the icon, the
order and what fits in the slot stay as the mod that ships it defines them.

Use a size only on a slot some mod defines (or this mod creates, see the
table). On Curios and Trinkets, a size on a slot nobody defines — a
misspelling, or a mod that is not installed — **creates** it, as a slot with
no icon of its own. The log warns about it.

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

The first entry is the slot on Curios and Accessories, the second on Trinkets,
where every slot belongs to a group. A language you leave out shows the
English name. The three mods draw slot names and icons themselves, so both take
effect after F3+T, not with `/customgear reload` alone. Until then a new icon
can show as the magenta and black missing texture. When two items name the same
slot differently, the first one loaded wins and the log says so.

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

All three mods are optional: without any of them `accessory_slots` simply does
nothing.
