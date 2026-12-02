# Entidades

Lo que puedes escribir en `entities` (en los [drops de mobs](mob-drops.md)) y
como atacante (en las [resistencias de daño](damage-resistances.md)), con todos
los tags de mobs y los ids de mobs vanilla de Minecraft 1.21.1.

## Formas

| Forma            | Ejemplo                     | Encaja con                                                |
|------------------|-----------------------------|-----------------------------------------------------------|
| Id exacto        | `"minecraft:zombie"`        | solo ese mob, de cualquier mod                            |
| Tag              | `"#minecraft:undead"`       | todos los mobs del tag, de cualquier mod que lo amplíe    |
| Comodín de mod   | `"mekanism:*"`              | todos los mobs de ese mod                                 |
| Todo             | `"all"`                     | cualquier mob                                             |
| Jugador          | `"player:Steve"`, `"player:*"` | (solo resistencias de daño) un jugador, o cualquiera   |

Cuando varias entradas de drops encajan con el mismo mob, gana la forma más
concreta: un ID exacto, luego un tag, luego un comodín de mod y luego `"all"`.
Ver [Drops de mobs](mob-drops.md#varias-tablas-de-drops).

En los tooltips, un tag se lee por su nombre: `#minecraft:undead` sale como
"No-muertos". Un tag para el que el mod no tiene nombre, como uno de otro mod,
muestra su ruta de forma legible: `#mymod:big_bosses` se lee "Big bosses".

## Encontrar un ID

- **En el juego:** escribe `/summon ` y las sugerencias listan todos los ids de
  entidad, vanilla y de mods. Para los tags, escribe `/execute if entity @e[type=#`.
- **Mirando a un mob:** pulsa F3; la columna derecha muestra "Targeted Entity"
  con su id.

El id de un mob no es el de su huevo: el zombi es `minecraft:zombie`, su huevo
`minecraft:zombie_spawn_egg`.

## Tags de mobs vanilla

Los tags que contienen otros tags se listan con lo que suman.

| Tag                                         | Nombre en los tooltips                  | Mobs |
|---------------------------------------------|-----------------------------------------|------|
| `#minecraft:undead`                         | No-muertos                              | los zombis y esqueletos de abajo, wither, phantom |
| `#minecraft:zombies`                        | Zombis                                  | zombi, husk, ahogado, aldeano zombi, piglin zombificado, zoglin, caballo zombi |
| `#minecraft:skeletons`                      | Esqueletos                              | esqueleto, stray, esqueleto wither, bogged, caballo esqueleto |
| `#minecraft:illager`                        | Illagers                                | saqueador, vindicador, evocador, ilusionista |
| `#minecraft:raiders`                        | Asaltantes                              | los illagers, devastador, bruja |
| `#minecraft:arthropod`                      | Artrópodos                              | araña, araña de cueva, abeja, lepisma, endermite |
| `#minecraft:aquatic`                        | Criaturas acuáticas                     | bacalao, salmón, pez globo, pez tropical, calamar, calamar brillante, delfín, tortuga, ajolote, renacuajo, guardián, guardián anciano |
| `#minecraft:sensitive_to_smite`             | Sensibles a Castigo                     | los no-muertos |
| `#minecraft:sensitive_to_bane_of_arthropods`| Sensibles a Perdición de los artrópodos | los artrópodos |
| `#minecraft:sensitive_to_impaling`          | Sensibles a Empalamiento                | las criaturas acuáticas |
| `#minecraft:illager_friends`                | Aliados de los illagers                 | los illagers |
| `#minecraft:wither_friends`                 | Aliados del Wither                      | los no-muertos |
| `#minecraft:ignores_poison_and_regen`       | Inmunes a veneno y regeneración         | los no-muertos |
| `#minecraft:inverted_healing_and_harm`      | Curados con Daño                        | los no-muertos |
| `#minecraft:can_breathe_under_water`        | Respiran bajo el agua                   | los no-muertos, las criaturas acuáticas (salvo el delfín), rana |
| `#minecraft:fall_damage_immune`             | Inmunes al daño por caída               | gólem de hierro, gólem de nieve, shulker, allay, murciélago, abeja, blaze, breeze, gato, gallina, ghast, phantom, cubo de magma, ocelote, loro, wither |
| `#minecraft:freeze_immune_entity_types`     | Inmunes a la congelación                | stray, oso polar, gólem de nieve, wither |
| `#minecraft:freeze_hurts_extra_types`       | Sensibles a la congelación              | strider, blaze, cubo de magma |
| `#minecraft:powder_snow_walkable_mobs`      | Caminan sobre nieve polvo               | conejo, zorro, lepisma, endermite |
| `#minecraft:axolotl_hunt_targets`           | Presas del ajolote                      | bacalao, salmón, pez globo, pez tropical, calamar, calamar brillante, renacuajo |
| `#minecraft:axolotl_always_hostiles`        | Enemigos del ajolote                    | ahogado, guardián, guardián anciano |
| `#minecraft:not_scary_for_pufferfish`       | No asustan al pez globo                 | las criaturas acuáticas salvo el ajolote |
| `#minecraft:frog_food`                      | Comida de rana                          | slime, cubo de magma |
| `#minecraft:beehive_inhabitors`             | Habitantes de colmena                   | abeja |
| `#c:bosses`                                 | Jefes                                   | dragón del End, wither (un tag compartido: NeoForge y Fabric lo traen, y otros mods añaden sus jefes) |

## Ids de mobs vanilla

Todos con el prefijo `minecraft:`, como `minecraft:cow`.

**Animales y criaturas acuáticas:** `armadillo`, `axolotl`, `bat`, `bee`,
`camel`, `cat`, `chicken`, `cod`, `cow`, `dolphin`, `donkey`, `fox`, `frog`,
`glow_squid`, `goat`, `horse`, `llama`, `mooshroom`, `mule`, `ocelot`, `panda`,
`parrot`, `pig`, `polar_bear`, `pufferfish`, `rabbit`, `salmon`, `sheep`,
`skeleton_horse`, `sniffer`, `squid`, `strider`, `tadpole`, `trader_llama`,
`tropical_fish`, `turtle`, `wolf`, `zombie_horse`

**Aldeanos y gólems:** `allay`, `iron_golem`, `snow_golem`, `villager`,
`wandering_trader`

**Monstruos:** `blaze`, `bogged`, `breeze`, `cave_spider`, `creeper`, `drowned`,
`elder_guardian`, `enderman`, `endermite`, `evoker`, `ghast`, `giant`,
`guardian`, `hoglin`, `husk`, `illusioner`, `magma_cube`, `phantom`, `piglin`,
`piglin_brute`, `pillager`, `ravager`, `shulker`, `silverfish`, `skeleton`,
`slime`, `spider`, `stray`, `vex`, `vindicator`, `warden`, `witch`,
`wither_skeleton`, `zoglin`, `zombie`, `zombie_villager`, `zombified_piglin`

**Jefes:** `ender_dragon`, `wither`

Los jugadores y los armor stands nunca sueltan ítems, diga lo que diga `entities`.
