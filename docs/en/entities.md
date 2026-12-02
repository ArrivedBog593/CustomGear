# Entities

What you can write in `entities` (in [mob drops](mob-drops.md)) and as an
attacker (in [damage resistances](damage-resistances.md)), with every vanilla
mob tag and mob id of Minecraft 1.21.1.

## Forms

| Form            | Example                     | Matches                                             |
|-----------------|-----------------------------|-----------------------------------------------------|
| Exact id        | `"minecraft:zombie"`        | that mob only, from any mod                         |
| Tag             | `"#minecraft:undead"`       | every mob in the tag, from any mod that adds to it  |
| Mod wildcard    | `"mekanism:*"`              | every mob of that mod                               |
| Everything      | `"all"`                     | any mob                                             |
| Player          | `"player:Steve"`, `"player:*"` | (damage resistances only) one player, or any player |

When several drop entries match the same mob, the most specific form wins: an
exact id, then a tag, then a mod wildcard, then `"all"`. See
[Mob Drops](mob-drops.md#several-drop-tables).

A tag reads by its name in tooltips: `#minecraft:undead` shows as "Undead". A
tag the mod has no name for, such as another mod's, shows its path made
readable: `#mymod:big_bosses` reads "Big bosses".

## Finding an id

- **In game:** type `/summon ` and the suggestions list every entity id,
  vanilla and modded. For tags, type `/execute if entity @e[type=#`.
- **Looking at a mob:** press F3; the right column shows "Targeted Entity" with
  its id.

The id of a mob is not its spawn egg's: the zombie is `minecraft:zombie`, its
egg `minecraft:zombie_spawn_egg`.

## Vanilla mob tags

Tags that hold other tags are listed with what they add up to.

| Tag                                         | Name in tooltips                       | Mobs |
|---------------------------------------------|----------------------------------------|------|
| `#minecraft:undead`                         | Undead                                 | the zombies and skeletons below, wither, phantom |
| `#minecraft:zombies`                        | Zombies                                | zombie, husk, drowned, zombie villager, zombified piglin, zoglin, zombie horse |
| `#minecraft:skeletons`                      | Skeletons                              | skeleton, stray, wither skeleton, bogged, skeleton horse |
| `#minecraft:illager`                        | Illagers                               | pillager, vindicator, evoker, illusioner |
| `#minecraft:raiders`                        | Raiders                                | the illagers, ravager, witch |
| `#minecraft:arthropod`                      | Arthropods                             | spider, cave spider, bee, silverfish, endermite |
| `#minecraft:aquatic`                        | Aquatic mobs                           | cod, salmon, pufferfish, tropical fish, squid, glow squid, dolphin, turtle, axolotl, tadpole, guardian, elder guardian |
| `#minecraft:sensitive_to_smite`             | Hurt by Smite                          | the undead |
| `#minecraft:sensitive_to_bane_of_arthropods`| Hurt by Bane of Arthropods             | the arthropods |
| `#minecraft:sensitive_to_impaling`          | Hurt by Impaling                       | the aquatic mobs |
| `#minecraft:illager_friends`                | Illager allies                         | the illagers |
| `#minecraft:wither_friends`                 | Wither allies                          | the undead |
| `#minecraft:ignores_poison_and_regen`       | Unaffected by poison and regeneration  | the undead |
| `#minecraft:inverted_healing_and_harm`      | Healed by Harming                      | the undead |
| `#minecraft:can_breathe_under_water`        | Water breathers                        | the undead, the aquatic mobs (except dolphin), frog |
| `#minecraft:fall_damage_immune`             | Immune to fall damage                  | iron golem, snow golem, shulker, allay, bat, bee, blaze, breeze, cat, chicken, ghast, phantom, magma cube, ocelot, parrot, wither |
| `#minecraft:freeze_immune_entity_types`     | Immune to freezing                     | stray, polar bear, snow golem, wither |
| `#minecraft:freeze_hurts_extra_types`       | Hurt more by freezing                  | strider, blaze, magma cube |
| `#minecraft:powder_snow_walkable_mobs`      | Walk on powder snow                    | rabbit, fox, silverfish, endermite |
| `#minecraft:axolotl_hunt_targets`           | Axolotl prey                           | cod, salmon, pufferfish, tropical fish, squid, glow squid, tadpole |
| `#minecraft:axolotl_always_hostiles`        | Axolotl enemies                        | drowned, guardian, elder guardian |
| `#minecraft:not_scary_for_pufferfish`       | Ignored by pufferfish                  | the aquatic mobs except axolotl |
| `#minecraft:frog_food`                      | Frog food                              | slime, magma cube |
| `#minecraft:beehive_inhabitors`             | Beehive dwellers                       | bee |
| `#c:bosses`                                 | Bosses                                 | ender dragon, wither (a shared tag: NeoForge and Fabric both ship it, and other mods add their bosses) |

## Vanilla mob ids

All with the `minecraft:` prefix, as in `minecraft:cow`.

**Animals and water creatures:** `armadillo`, `axolotl`, `bat`, `bee`, `camel`,
`cat`, `chicken`, `cod`, `cow`, `dolphin`, `donkey`, `fox`, `frog`,
`glow_squid`, `goat`, `horse`, `llama`, `mooshroom`, `mule`, `ocelot`, `panda`,
`parrot`, `pig`, `polar_bear`, `pufferfish`, `rabbit`, `salmon`, `sheep`,
`skeleton_horse`, `sniffer`, `squid`, `strider`, `tadpole`, `trader_llama`,
`tropical_fish`, `turtle`, `wolf`, `zombie_horse`

**Villagers and golems:** `allay`, `iron_golem`, `snow_golem`, `villager`,
`wandering_trader`

**Monsters:** `blaze`, `bogged`, `breeze`, `cave_spider`, `creeper`, `drowned`,
`elder_guardian`, `enderman`, `endermite`, `evoker`, `ghast`, `giant`,
`guardian`, `hoglin`, `husk`, `illusioner`, `magma_cube`, `phantom`, `piglin`,
`piglin_brute`, `pillager`, `ravager`, `shulker`, `silverfish`, `skeleton`,
`slime`, `spider`, `stray`, `vex`, `vindicator`, `warden`, `witch`,
`wither_skeleton`, `zoglin`, `zombie`, `zombie_villager`, `zombified_piglin`

**Bosses:** `ender_dragon`, `wither`

Players and armor stands never drop items, whatever `entities` says.
