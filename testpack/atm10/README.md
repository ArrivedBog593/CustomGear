# ATM10 test pack

Custom Gear content for a real modpack: **All the Mods 10 – To the Sky**
(NeoForge 21.1.265, Minecraft 1.21.1). Everything here leans on other mods —
their textures, their potion effects, their damage types and their machines —
to check that the mod works inside a large pack, not only in the dev
environment.

Install: copy `customgear/` into the instance folder (next to `mods/`), with a
Custom Gear jar of 1.1.0 or later in `mods/`. Not part of `installTestPack`: the
dev runs do not have these mods.

Every id was checked against the pack's jars before writing it (mods, textures,
models, effects, damage types, recipe types).

| File | Covers |
|---|---|
| `items/atm_sky_gem.json` | The base material. Textured as Ars Nouveau's Source Gem. Made in **Ex Deorum**'s sieve (dirt, string mesh, 5%), **Occultism**'s spirit fire (amethyst shard) and **Create**'s heated mixer. 5% drop from undead, 25% (1-2) from `#customgear:atm_spirits` and any Ars Nouveau mob (`ars_nouveau:*`); in `c:gems/sky` |
| `items/atm_mana_amulet.json` | Necklace (Curios `necklace`). Carried: **Ars Nouveau** Mana Regeneration II. Worn: also Spell Damage. Made in the **Enchanting Apparatus** |
| `items/atm_spring_ring.json` | Ring. Worn only: **Occultism** Multi Jump and Step Height. Made by **Ars Nouveau** imbuement |
| `items/atm_seer_ring.json` | Ring. Carried: **Occultism** Third Eye. Worn: also Dragon's Greed. Made in the **Ender IO** alloy smelter |
| `items/atm_feather_belt.json` | Belt. Worn: **Neo Vitae** Soft Fall and Slow Falling. Made in the **Actually Additions** Empowerer |
| `items/atm_hearth_charm.json` | Charm. Carried: **Farmer's Delight** Comfort and Nourishment. Cut from a cheesecake with a knife on the **Cutting Board** |
| `items/atm_vitality_crystal.json` | No slots. Carried: **Apothic Attributes** Bursting Vitality and Mana Regeneration I — with `atm_mana_amulet` the highest level wins (II). Made in the **Mekanism** Combiner |
| `items/atm_source_pie.json` | Food: Mana Regeneration II, Comfort, and a 50% chance of Recovery. Shapeless with Farmer's Delight's pie crust and a Source Gem |
| `gear/atm_vibranium_blade.json` | Sword with Allthemodium's vibranium sword model. Held: **Occultism** Lifesteal and Bursting Vitality. Made in the Mekanism Combiner |
| `gear/atm_faraday_suit.json` | Immersive Engineering's Faraday armor look (icons and worn layers). 80% with the full set against electric damage from **IE**, **Create Crafts & Additions**, **Extended Industrialization**, **SecurityCraft**, **Railcraft** and lightning. Set bonus: Ars Nouveau Shielding |
| `gear/atm_hazmat_suit.json` | Mekanism's hazmat look (icons and worn layers). Full set: 100% against **Mekanism** radiation, less against its flamethrower, the SPS and fusion, and acid from IE and **PneumaticCraft**. 5% against any **Occultism** mob (`occultism:*`), extra fire resistance against blazes. Mask: Water Breathing |
| `blocks/atm_glowing_sourcestone.json` | Ars Nouveau's sourcestone texture, light 12, breaks into Source Gem block particles. Shapeless or by imbuement (4 at a time) |
| `blocks/atm_vibranium_casing.json` | Directional, faces from **Allthemodium** blocks, Source Gem block front. Its recipe, like the Faraday suit's, asks for `#c:gems/sky`, so a Source Gem works too |
| `patches/atm_machine_recipes.json` | Other mods' items made in a third mod's machine: Source Gems in the **IE** Crusher and **Create** crushing wheels, lapis in the **Mekanism** Enrichment Chamber, Sky Gems in the **Oritech** Pulverizer, experience bottles on the Cutting Board with a pickaxe |
| `patches/atm_tag_patches.json` | Ars Nouveau's Source Gem counts as `#c:gems/sky` |
| `gear/atm_exo_frame.json` | **GeckoLib 3D armor** with Oritech's exo armor model, texture and animation, read in place from Oritech's jar (`armor_3d` references); transparent layers as the fallback. 100% with the full set against `#customgear:atm_machinery`, 10% per piece against `#customgear:atm_spirits`. Set bonus: Occultism Step Height |
| `gear/atm_sky_tools.json` | `tool_set` with **Allthemodium**'s tool models, harvest level 4, Apothic Attributes Ancient Knowledge while holding the pickaxe, hoe tills 3×3 |
| `gear/atm_sky_arsenal.json` | `weapon_set`: Allthemodium sword (smithing), **Mekanism**'s electric bow with its three pulling frames (made in the Combiner), **Mystical Agriculture**'s supremium crossbow with its pulling, arrow and firework models, a white vanilla-base shield that breaks into vibranium |
| `fluids/atm_empowered_oil.json` | Fluid drawn with **Actually Additions**' empowered oil sprites, light 8, you sink in it (and the current still pushes, as `pushes_entities` defaults to true), Ars Nouveau effects on contact. No `bucket`: on NeoForge its bucket holds the oil itself, drawn by NeoForge's fluid_container model |
| `containers/atm_vibranium_barrel.json` | Barrel with Allthemodium and Ars Nouveau block textures, open lid included |
| `containers/atm_security_chest.json` | Chest with **SecurityCraft**'s chest textures, single and double |
| `containers/atm_sky_shulker.json` | Shulker box (vanilla magenta) |
| `containers/atm_infinity_satchel.json` | Backpack with **Ars Additions**' haversack icons (filled while closed, empty while open), worn on the back (Curios), made in the Enchanting Apparatus. Not Industrial Foregoing's infinity backpack: its item is a 3D block model, and `item` takes a flat texture |
| `patches/atm_damage_tags.json` | `tag_patch` on **damage types**: machine damage from Create, IE, Railcraft, Industrial Foregoing, Mob Grinding Utils, Spiky Spikes and Supplementaries under `#customgear:atm_machinery` |
| `patches/atm_entity_tags.json` | `tag_patch` on **entity types**: Occultism's hostile spirits under `#customgear:atm_spirits`, used by the exo armor and by the Sky Gem's drops |
| `patches/atm_recipe_changes.json` | `recipe_patch` **remove** (Farmer's Delight's cake slicing), **remove_output** (crafted golden apples, replaced by a Create mixer recipe) and **replace** (the lead, under its own id, makes 2) |

## What to check

1. The log has no `[CustomGear]` errors. A passthrough recipe whose mod
   rejects it would name that mod here.
2. Every item and block has its texture (none magenta and black).
3. JEI shows each machine recipe under its machine.
4. Each amulet's effects, carried and worn; Mana Regeneration II with the
   amulet and the crystal together.
5. The blade gives Lifesteal (hit something while hurt).
6. Faraday suit: stand by an IE Tesla coil, with and without the suit.
   Hazmat suit: the radiation damage from a Mekanism radiation leak.
