# BMC3 test pack

Custom Gear content for a real Fabric modpack: **Better MC [FABRIC] BMC3**
(Fabric Loader 0.19.2, Minecraft 1.21.1). Everything here leans on other mods —
their textures, their potion effects, their damage types and their machines —
to check that the mod works inside a large pack, not only in the dev
environment.

The pack's main target is **Accessories**: BMC3 has no plain Trinkets setup
but Accessories with its compatibility layer, which runs the Trinkets and
Curios APIs through Accessories. Custom Gear only speaks Trinkets on Fabric,
so this checks that its slots, sizes and worn effects get through that layer.
It also covers what only Fabric does (fluid physics, tinted fluid buckets,
the bow and crossbow animation) and older GeckoLib (4.8.4) and JEI (19.27)
than the dev environment.

Install: copy `customgear/` into the instance folder (next to `mods/`), with a
Custom Gear jar of 1.1.0 or later in `mods/`. Not part of `installTestPack`: the
dev runs do not have these mods.

Every id was checked against the pack's jars before writing it (textures,
models, items, item tags, effects, damage types, entities, recipe ids), and
each machine recipe copies the format of one of that mod's own recipes.

| File | Covers |
|---|---|
| `items/bmc_sky_shard.json` | The base material. Textured as the Aether's zanite. Made in the **Aether**'s Freezer (amethyst shard) and Altar (ambrosium shard), and **Better End**'s alloying furnace (`bclib:alloying`). 5% drop from undead, 25% (1-2) from `#customgear:bmc_sky_mobs` and any Bumblezone mob (`the_bumblezone:*`); in `c:gems/bmc_sky` |
| `items/bmc_zanite_pendant.json` | Necklace (`necklace` → Trinkets `chest/necklace` → Accessories `necklace`). Carried: **Farmer's Delight** Comfort. Worn: also **Bumblezone** Beenergized. Made at the Altar from the Aether's zanite pendant |
| `items/bmc_ice_ring.json` | Ring with a **size**: `{ "slot": "ring", "size": 3 }`: 2 on the main hand and 1 on the off hand in Trinkets (Accessories joins both hands into one `ring` slot: does the total reach it?). Worn only: **Frostiful** Warmth and Fire Resistance. Frozen from the Aether's zanite ring |
| `items/bmc_feather_belt.json` | Belt. Worn: Slow Falling and **Friends & Foes** Reach |
| `items/bmc_echo_gloves.json` | Gloves (`hands` → Trinkets `hand/glove` and `offhand/glove` → Accessories `hand`). Carried: **Deeper and Darker** Sculk Affinity. Worn: also **Charm** Echolocation. Made by **Better End** infusion |
| `items/bmc_veil_cape.json` | Cape written in the Trinkets form `chest/cape`. Worn: **Better End** End Veil |
| `items/bmc_night_mask.json` | Face slot, Trinkets form `head/face` (Accessories `face`); Curios has no equivalent. Worn: Night Vision |
| `items/bmc_remedy_stone.json` | `charm` and the generic `curio`: with Accessories they are its `charm` and the layer's `pocket`. Carried: **Aether** Remedy. Worn: Regeneration. Made by `bclib:alloying` |
| `items/bmc_hive_tart.json` | Food, stacks to 16: Bumblezone Protection of the Hive, Farmer's Delight Nourishment, 50% Aether Remedy. Made in the **Cooking Pot** with Bumblezone's bee bread |
| `gear/bmc_diving_suit.json` | **GeckoLib 3D armor** with **Hybrid Aquatic**'s diving armor model, texture and animation, read in place from its jar; transparent layers as the fallback. Per worn piece: 25% against Deeper and Darker's bite and Biomes O' Plenty bramble, 20% against Bumblezone spikes; with the full set, immune to the first two and 80% against the spikes. Helmet: Water Breathing. Set bonus: Dolphin's Grace |
| `gear/bmc_valkyrie_guard.json` | The Aether's valkyrie look (icons and worn layers), trimmable. Per worn piece (they add up): 25% against `#customgear:bmc_aether_crystals`, 20% against freezing, 5% against any Aether mob (`aether:*`) and 5% more against `#customgear:bmc_sky_mobs`, extra against zephyr projectiles. With the full set: immune to the crystals, 80% against freezing, 40% against a mob in both (the zephyr). Set bonus: Jump Boost II |
| `gear/bmc_sky_arsenal.json` | `weapon_set`: Aether zanite sword (held: Beenergized), the Aether's phoenix bow with its three pulling frames, **Dragon Loot**'s dragon crossbow with pulling, arrow and firework models, and a shield drawn from **Eternal Nether**'s gilded netherite shield template, breaking into zanite |
| `gear/bmc_gravity_tools.json` | `tool_set` with the Aether's gravitite tool models (their textures sit in a subfolder, so the refs must name the models: `aether:item/gravitite_pickaxe`), harvest level 3, Haste while holding the pickaxe, Friends & Foes Reach with the shovel, hoe tills 3×3 |
| `gear/bmc_echo_blade.json` | Single `sword` with **Deeper and Darker**'s warden sword model. Held: Sculk Affinity and Reach. Made at the smithing table from a diamond sword |
| `fluids/bmc_blood.json` | Fluid drawn with **Biomes O' Plenty**'s blood sprites, light 4, 6 blocks deep cancel a fall. On contact: Hunger and **Supplementaries** Flammable. No `bucket`: on Fabric its bucket is the tinted mask in the sprite's average color |
| `blocks/bmc_sky_forge.json` | Directional, Aether freezer front and top, holystone brick sides, zanite particles, light 10. Asks for `#c:gems/bmc_sky`, so zanite works too |
| `blocks/bmc_drift_sand.json` | Falls like sand, with the Aether's quicksoil texture |
| `containers/bmc_sky_shulker.json` | Shulker box (vanilla cyan), keeps its contents when broken |
| `containers/bmc_frayed_pack.json` | Backpack with **Inmis**' frayed backpack icon (baby backpack while open), worn on the back (`back` → Trinkets `chest/back` → Accessories `back`) |
| `containers/bmc_lotus_chest.json` | Chest with Better End's end lotus chest textures, single and double |
| `containers/bmc_jelly_barrel.json` | Barrel with Better End's jellyshroom barrel textures, open lid included |
| `patches/bmc_entity_tags.json` | `tag_patch` on **entity types**: hostile Aether and Deeper and Darker mobs under `#customgear:bmc_sky_mobs` |
| `patches/bmc_damage_tags.json` | `tag_patch` on **damage types**: the Aether's crystals and crushing blocks under `#customgear:bmc_aether_crystals` |
| `patches/bmc_tag_patches.json` | The Aether's zanite counts as `#c:gems/bmc_sky` |
| `patches/bmc_machine_recipes.json` | Other mods' items in a third mod's machine: zanite (and a chance of ambrosium) on Farmer's Delight's **cutting board** with a pickaxe, ambrosium in Better End's alloying furnace |
| `patches/bmc_recipe_changes.json` | `recipe_patch` **remove** (Farmer's Delight's cake slicing), **remove_output** (crafted golden apples, replaced by a Cooking Pot recipe) and **replace** (the lead, under its own id, makes 2) |

## What to check

1. The log has no `[CustomGear]` errors. A passthrough recipe whose mod
   rejects it would name that mod here.
2. Every item and block has its texture (none magenta and black).
3. Each accessory goes in its slot in the Accessories screen, and its worn
   effects start and stop with it. The ring gives 3 or more ring slots.
4. The backpack opens with B while worn on the back.
5. JEI shows each machine recipe under its machine.
6. The diving suit shows Hybrid Aquatic's 3D model (GeckoLib 4.8.4).
