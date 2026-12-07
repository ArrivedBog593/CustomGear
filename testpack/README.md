# Test pack

[Español](README_ES.md)

One example of everything the mod does, using only vanilla textures and one
PNG of its own, so it runs in a bare dev instance. `./gradlew installTestPack`
copies `customgear/` into the client and server runs of both loaders,
replacing whatever was there (the server's `dump/` and the cache are kept).

`atm10/` is a second pack, for a real modpack (All the Mods 10 – To the Sky):
other mods' textures, effects, damage types and machines. See its README.
`bmc3/` does the same on Fabric (Better MC BMC3), centered on accessories
through the Accessories mod. See its README. `bmc5/` is the NeoForge
counterpart (Better MC BMC5: Curios, Accessories and its compatibility layer
together), and only covers what is new in 1.1.0. See its README.

| File | Covers |
|---|---|
| `items/test_gem.json` | `item`, a texture from a file, tags, `fire_resistant`, two `mob_drops` entries (undead, and an exact-id exception for villagers; player kill, looting count), shapeless with `result_count`, smelting, blasting |
| `items/test_food.json` | `food`, eat effects with probability, `eat_duration`, `max_stack_size` 16, `always_edible`, mob drops (looting chance), smoking, campfire |
| `items/test_amulet.json` | `accessory_slots` (`necklace`): Night Vision while carried (`inventory_effects`), plus Jump Boost II only while worn (`worn_effects`) |
| `items/test_ring.json` | `accessory_slots` (`ring`, size 4: 2 per hand on Trinkets): Regeneration I while carried or worn |
| `items/test_charm.json` | no slots, Regeneration II while carried: with `test_ring` the highest level wins (II), without it the ring gives I again |
| `items/test_anklet.json` | `accessory_slots` written the Accessories way (`anklet`, `shoes`, plus `curio`): Curios ships neither of the first two, so this mod creates `anklet` and `feet` there (NeoForge); on Fabric they are Trinkets' `feet/aglet` and `feet/shoes`, and `curio` creates the generic `trinket/trinket`, which `test_amulet` and `test_ring` also fit. Speed while worn |
| `blocks/test_ore.json` | `block`, light, `harvest_level` (iron pickaxe or better to drop), sound, map colour, tags, smelted into `test_gem` |
| `blocks/test_machine.json` | directional block, per-face textures, a recipe that asks for tags (`#c:ingots/iron`, `#c:gems/test`) |
| `blocks/test_sand.json` | falling block, stonecutting |
| `blocks/test_dice.json` | a PNG of its own on every face (a die: 1 on top, 2 at the front, opposite faces add up to 7) and its own `particle` PNG, a red and black checker no face has |
| `fluids/test_fluid.json` | `fluid`, tint (`allow_tint` + `color`), light, `spread_distance` past water's (12), `flow_delay`, `infinite_source`, contact effects, bucket names, fluid tag |
| `fluids/test_lava.json` | `"behavior": "lava"`: burns (`burn_duration`), moves and cushions falls like lava, no drowning, lava's bucket sounds, slow `flow_delay`, short spread, full light, lava's own textures (untinted), fire-resistant bucket, no infinite source |
| `fluids/test_spring.json` | healing spring: `can_drown` false, `fall_damage` 10 (ten blocks of depth cancel any fall), regeneration and night vision, tinted pink |
| `fluids/test_sludge.json` | `movement` sink, `pushes_entities` false, `extinguishes_fire` false, `fall_damage` none, tinted brown |
| `fluids/test_water_reach.json` | `spread_distance` 8, water's reach, tinted yellow: to compare against the others |
| `fluids/test_max_reach.json` | `spread_distance` 32, the maximum, tinted magenta. Logs the expected "covers about 1985 blocks" warning |
| `gear/test_tools.json` | `tool_set`, held effect, hoe `till_radius` |
| `gear/test_weapons.json` | `weapon_set`: sword (smithing), bow, crossbow, shield |
| `gear/test_dagger.json` | an individual `sword`, `damage_multiplier` |
| `gear/test_buckler.json` | an individual `shield` with its own texture (steel-blue front, gold rim and diamond, dark back, leather handle) and `shield_particle` as a reference (lapis block). The `weapon_set` shield keeps `minecraft:item/shield`, which must still draw vanilla's shield with no warning |
| `gear/test_armor.json` | `armor_set`, armor layers, piece effects, set bonus, all three resistance layers, a per-piece override, `trimmable` |
| `gear/test_gecko_armor.json` | GeckoLib 3D armor (`geo/test_gecko_armor.geo.json`, a vanilla texture) with flat layers as the fallback |
| `gear/test_invisible_armor.json` | `armor_layers: "transparent"`: worn, the armor draws nothing; not trimmable (the default) |
| `containers/test_barrel.json` | barrel, open-lid texture, `particle` as a reference (gold block) |
| `containers/test_chest.json` | chest, double chests, single/left/right textures |
| `containers/test_shulker.json` | shulker, `columns`, keeps its contents, default `required_tool` (pickaxe) |
| `containers/test_backpack.json` | backpack, `item` + `item_open` (the tied bundle, open while its screen is), `accessory_slots` in both forms (`back` → Trinkets `chest/back`; `chest/necklace` → Curios `necklace`; `charm`, which this mod creates on Trinkets as `charm/charm`) |
| `containers/test_satchel.json` | a second backpack, 9 slots, with one slot each mod lacks, which this mod creates there: Trinkets `head/face` (a new Curios `face` slot on NeoForge) and Curios `bracelet` (new Trinkets `hand/wrist` on Fabric), plus `hands`, which Curios has once and Trinkets once per hand (`hand/glove` only, as it asks for one); with the two backpacks on different slots, each Trinkets tooltip names its own slots |
| `patches/test_tag_patches.json` | `tag_patch` on damage types, which `test_armor` resists |
| `patches/test_item_tag_patch.json` | `tag_patch` on items: amethyst joins `#c:gems/test` |
| `patches/test_recipe_patch.json` | `recipe_patch`: add (plus a Create passthrough that must be skipped without Create), remove, remove_output, replace |
| `packs/test_pack.zip` | a content pack: `test_coin`, with its JSON and texture inside the zip. Built from `zip-src/test_pack` |

## What to check

- Every item is in the Custom Gear creative tab with its name (English and Spanish) and texture.
- The log has no `[CustomGear]` errors or warnings, except the expected `spread_distance` warning for `test_max_reach`. The Create passthrough recipe carries a `mod_loaded` condition, so the loader drops it without logging anything.
- `/customgear recipes` on a hopper shows the replaced recipe; golden apples have no crafting recipe; saddles and name tags can be crafted.
- `test_ore` drops only to an iron pickaxe or better; `test_sand` falls; `test_machine` faces the player.
- The die shows 1 on top and 2 facing you when placed, and breaks into red and black checkered bits; the barrel breaks into gold bits.
- The fluid places, covers 12 blocks in a straight line on flat ground, counting its source (`test_lava`: 4), glows, tints green, poisons and slows; two sources make a third. You swim in it as in water, on both loaders.
- On flat ground, in a straight line and counting the source: `test_water_reach` covers 8 blocks, like water placed beside it; `test_max_reach` covers 32.
- The magma covers 4 blocks slowly, lights level 15, looks like lava, sets you on fire for 8 seconds with weakness and mining fatigue, and never makes a new source. Inside it you move as in lava (slow, rising with jump, no swimming pose), never drown, and a one-block-deep pool does not save you from a high fall. Its bucket survives lava and sounds like lava's.
- The healing spring never drowns you and heals you; falling from high into it, a pool 10 deep always saves you, one 9 deep almost always, and one 5 deep leaves about a quarter of the fall.
- In the sludge you sink, even holding jump, and walk out at the shore; it does not push, does not put out fire, and a fall into it hurts as much as onto the ground, however deep.
- The armor gives night vision, jump boost and, with all four pieces, Resistance; cactus damage is reduced.
- The 3D armor shows horns and shoulder pads made of diamond blocks.
- Containers open, sort and search; two chests join; a shulker keeps its items when broken.
- The backpack opens with B and can be worn: Curios on NeoForge (back, necklace, charm), Trinkets on Fabric (back, necklace, charm). The satchel is worn on the face and either glove on Fabric, and on the bracelet and hands on NeoForge.
- Undead drop test gems when killed by a player, half the time; a zombie villager or a villager always drops exactly 5, because its exact id beats the undead tag. Cows and pigs sometimes drop the stew, their young never.
- `/customgear reload` works and keeps everything above.
