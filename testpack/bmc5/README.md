# BMC5 test pack

Custom Gear content for a real NeoForge modpack: **Better MC [NEOFORGE] BMC5**
(NeoForge 21.1.234, Minecraft 1.21.1). Older features were already tested in
the ATM10 pack (`../atm10/`), so this one only covers what is new in 1.1.0 on
NeoForge.

The pack's main target is **accessories with Curios, Accessories and its
compatibility layer installed together**, which neither ATM10 (Curios only)
nor BMC3 (Fabric, no Curios) had. With Accessories present, Custom Gear goes
through the Accessories API for worn items, writes its tags and fills its slot
sizes in game. The layer brings its own generic `pocket` slot here, so Custom
Gear must not create one. The slots Custom Gear creates in Curios (face,
anklet, shoes) must show up once in the Accessories screen, not twice.

It also covers names of blocks, containers, fluids and buckets read from the
JSON (they change at once with `/customgear reload`, in any language code),
the NeoForge bucket that draws its fluid, and the blank line before the trim
in the armor tooltip.

Install: copy `customgear/` into the instance folder (next to `mods/`), with a
Custom Gear NeoForge jar of 1.1.0 or later in `mods/`. Not part of
`installTestPack`: the dev runs do not have these mods. There are no recipes:
take everything from the creative tab or JEI (search `bmc5_`).

Every id was checked against the pack's jars before writing it
(`tools/CheckPackRefs.java`: 36 references, all found).

| File | Covers |
|---|---|
| `items/bmc5_zanite_pendant.json` | Necklace (`necklace`, the same in all three mods). Carried: Comfort from **Farmer's Delight**. Worn: also Nourishment |
| `items/bmc5_ice_ring.json` | Ring with **size**: `{ "slot": "ring", "size": 4 }`. Accessories must show 4 ring slots, also after leaving and rejoining. Worn: Fire Resistance |
| `items/bmc5_skyjade_gloves.json` | Written with the Curios name `hands` → Accessories `hand`. Texture from **Deep Aether**. Worn: Strength |
| `items/bmc5_spooky_bracelet.json` | Written with the Curios name `bracelet` → Accessories `wrist`. Worn: Haste |
| `items/bmc5_cloud_cape.json` | Written with the Accessories name `cape` → Curios `body`. Worn: Slow Falling |
| `items/bmc5_night_mask.json` | Written with the Trinkets form `head/face` → Accessories `face`; Curios has no face slot, so Custom Gear creates it. Worn: Night Vision |
| `items/bmc5_chain_anklet.json` | Accessories `anklet`; Custom Gear creates `anklet` in Curios. Worn: Jump Boost |
| `items/bmc5_sentry_shoes.json` | Written with the Curios name `feet` (created by Custom Gear) → Accessories `shoes`. Worn: Speed |
| `items/bmc5_remedy_stone.json` | `charm` and the generic `curio`: with the layer they are Accessories `charm` and the layer's own `pocket`. Carried: Remedy from the **Aether**. Worn: Regeneration |
| `containers/bmc5_frayed_pack.json` | Backpack with the **Inmis** frayed backpack icon (the baby one while open), worn on the back (`back`); opens with B while worn |
| `containers/bmc5_sky_chest.json` | Chest with the vanilla textures: its name, in hand and as the screen title, changes with `/customgear reload` |
| `fluids/bmc5_brine.json` | Fluid with the brine sprites of **Hybrid Aquatic**. No `refs.bucket`: on NeoForge the bucket draws the fluid itself (`neoforge:fluid_container`). Name of the fluid and its bucket change at once |
| `blocks/bmc5_skyjade_block.json` | Plain block with the Deep Aether skyjade texture: its name changes at once, in hand and in Jade |
| `gear/bmc5_zanite_guard.json` | Aether zanite armor look, accepts trims, 20 % against freezing per piece: with a trim, a blank line before "Upgrade:" in the tooltip |

## What to look at

1. The log has no `[CustomGear]` errors and no "Capability is null on the
   Client" or "duplicate entry" lines.
2. Every accessory goes into its slot in the Accessories screen, and its worn
   effects start and stop with it. 4 ring slots.
3. The Face, Anklet and Shoes slots appear once each, not duplicated.
4. The backpack opens with B while worn on the back.
5. Changing a name in the JSON and running `/customgear reload` renames the
   block, the chest, the fluid and its bucket at once, without F3+T.
6. The brine bucket shows the brine, not an empty bucket.
