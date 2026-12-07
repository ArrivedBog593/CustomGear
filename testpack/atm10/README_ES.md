# Testpack de ATM10

Contenido de Custom Gear para un modpack real: **All the Mods 10 – To the Sky**
(NeoForge 21.1.265, Minecraft 1.21.1). Todo se apoya en otros mods — sus
texturas, sus efectos de poción, sus tipos de daño y sus máquinas — para
comprobar que el mod funciona dentro de un pack grande, no solo en el entorno
de desarrollo.

Instalación: copiar `customgear/` a la carpeta de la instancia (junto a
`mods/`), con un jar de Custom Gear 1.1.0 o posterior en `mods/`. No entra en
`installTestPack`: los runs de desarrollo no tienen estos mods.

Cada id se comprobó contra los jars del pack antes de escribirlo (mods,
texturas, modelos, efectos, tipos de daño, tipos de receta).

| Archivo | Cubre |
|---|---|
| `items/atm_sky_gem.json` | El material base. Con la textura de la Gema de Fuente de Ars Nouveau. Se hace en el tamiz de **Ex Deorum** (tierra, malla de hilo, 5%), el fuego espiritual de **Occultism** (fragmento de amatista) y la mezcladora calentada de **Create**. 5% de drop de no-muertos, 25% (1-2) de `#customgear:atm_spirits` y de cualquier mob de Ars Nouveau (`ars_nouveau:*`); en `c:gems/sky` |
| `items/atm_mana_amulet.json` | Collar (Curios `necklace`). Encima: Regeneración de maná II de **Ars Nouveau**. Puesto: además Daño de hechizos. Se hace en el **Aparato de encantamiento** |
| `items/atm_spring_ring.json` | Anillo. Solo puesto: Salto múltiple y Altura de paso de **Occultism**. Se hace por imbuición de **Ars Nouveau** |
| `items/atm_seer_ring.json` | Anillo. Encima: Tercer ojo de **Occultism**. Puesto: además Codicia del dragón. Se hace en la fundidora de aleaciones de **Ender IO** |
| `items/atm_feather_belt.json` | Cinturón. Puesto: Caída suave de **Neo Vitae** y Caída lenta. Se hace en el Empoderador de **Actually Additions** |
| `items/atm_hearth_charm.json` | Talismán. Encima: Comodidad y Nutrición de **Farmer's Delight**. Se corta de una tarta de queso con cuchillo en la **Tabla de cortar** |
| `items/atm_vitality_crystal.json` | Sin espacios. Encima: Vitalidad desbordante de **Apothic Attributes** y Regeneración de maná I — con `atm_mana_amulet` gana el nivel más alto (II). Se hace en el Combinador de **Mekanism** |
| `items/atm_source_pie.json` | Comida: Regeneración de maná II, Comodidad y un 50% de Recuperación. Sin forma con la masa de tarta de Farmer's Delight y una Gema de Fuente |
| `gear/atm_vibranium_blade.json` | Espada con el modelo de la espada de vibranio de Allthemodium. En la mano: Robo de vida de **Occultism** y Vitalidad desbordante. Se hace en el Combinador de Mekanism |
| `gear/atm_faraday_suit.json` | El aspecto de la armadura Faraday de Immersive Engineering (iconos y capas puestas). 80% con el set completo contra daño eléctrico de **IE**, **Create Crafts & Additions**, **Extended Industrialization**, **SecurityCraft**, **Railcraft** y los rayos. Bonus de set: Escudo de Ars Nouveau |
| `gear/atm_hazmat_suit.json` | El aspecto del traje hazmat de Mekanism (iconos y capas puestas). Set completo: 100% contra la radiación de **Mekanism**, menos contra su lanzallamas, el SPS y la fusión, y el ácido de IE y **PneumaticCraft**. 5% contra cualquier mob de **Occultism** (`occultism:*`), fuego extra contra blazes. Máscara: Respiración acuática |
| `blocks/atm_glowing_sourcestone.json` | Textura de la piedra de fuente de Ars Nouveau, luz 12, se rompe en partículas del bloque de Gema de Fuente. Sin forma o por imbuición (4 de golpe) |
| `blocks/atm_vibranium_casing.json` | Direccional, caras de bloques de **Allthemodium**, frente del bloque de Gema de Fuente. Su receta, como la del traje Faraday, pide `#c:gems/sky`, así que también vale una Gema de Fuente |
| `patches/atm_machine_recipes.json` | Ítems de otros mods hechos en la máquina de un tercero: Gemas de Fuente en la Trituradora de **IE** y las ruedas trituradoras de **Create**, lapislázuli en la Cámara de enriquecimiento de **Mekanism**, Gemas del Cielo en el Pulverizador de **Oritech**, botellas de experiencia en la Tabla de cortar con pico |
| `patches/atm_tag_patches.json` | La Gema de Fuente de Ars Nouveau cuenta como `#c:gems/sky` |
| `gear/atm_exo_frame.json` | **Armadura 3D de GeckoLib** con el modelo, la textura y la animación de la exo-armadura de Oritech, leídos desde el jar de Oritech (referencias en `armor_3d`); capas transparentes como respaldo. 100% con el set completo contra `#customgear:atm_machinery`, 10% por pieza contra `#customgear:atm_spirits`. Bonus de set: Altura de paso de Occultism |
| `gear/atm_sky_tools.json` | `tool_set` con los modelos de herramientas de **Allthemodium**, nivel 4, Conocimiento ancestral de Apothic Attributes con el pico en la mano, la azada ara 3×3 |
| `gear/atm_sky_arsenal.json` | `weapon_set`: espada de Allthemodium (herrería), el arco eléctrico de **Mekanism** con sus tres fotogramas (se hace en el Combinador), la ballesta de supremium de **Mystical Agriculture** con sus modelos de tensado, flecha y cohete, y un escudo con la base blanca de vanilla que se rompe en vibranio |
| `fluids/atm_empowered_oil.json` | Fluido con los sprites del aceite empoderado de **Actually Additions**, luz 8, te hundes (y la corriente sigue empujando: `pushes_entities` es true por defecto), efectos de Ars Nouveau al contacto. Sin `bucket`: en NeoForge su cubeta lleva el propio aceite, dibujado por el modelo fluid_container de NeoForge |
| `containers/atm_vibranium_barrel.json` | Barril con texturas de bloques de Allthemodium y Ars Nouveau, tapa abierta incluida |
| `containers/atm_security_chest.json` | Cofre con las texturas de cofre de **SecurityCraft**, sencillo y doble |
| `containers/atm_sky_shulker.json` | Caja de shulker (magenta de vanilla) |
| `containers/atm_infinity_satchel.json` | Mochila con los iconos del morral de **Ars Additions** (lleno cerrada, vacío mientras está abierta), se lleva en la espalda (Curios), se hace en el Aparato de encantamiento. No la mochila infinita de Industrial Foregoing: su ítem es un modelo 3D de bloque, y `item` espera una textura plana |
| `patches/atm_damage_tags.json` | `tag_patch` de **tipos de daño**: el daño de máquinas de Create, IE, Railcraft, Industrial Foregoing, Mob Grinding Utils, Spiky Spikes y Supplementaries bajo `#customgear:atm_machinery` |
| `patches/atm_entity_tags.json` | `tag_patch` de **tipos de entidad**: los espíritus hostiles de Occultism bajo `#customgear:atm_spirits`, que usan la exo-armadura y los drops de la Gema del Cielo |
| `patches/atm_recipe_changes.json` | `recipe_patch` en modo **remove** (cortar tartas en Farmer's Delight), **remove_output** (las manzanas doradas por crafteo, sustituidas por una receta de la mezcladora de Create) y **replace** (la rienda, con su mismo id, da 2) |

## Qué comprobar

1. El log no tiene errores `[CustomGear]`. Una receta passthrough que su mod
   rechace nombraría a ese mod aquí.
2. Todos los ítems y bloques tienen su textura (ninguno morado y negro).
3. JEI muestra cada receta de máquina bajo su máquina.
4. Los efectos de cada amuleto, encima y puesto; Regeneración de maná II con
   el amuleto y el cristal juntos.
5. La hoja da Robo de vida (golpea algo estando herido).
6. Traje Faraday: junto a una bobina Tesla de IE, con y sin el traje. Traje
   hazmat: el daño de radiación de una fuga de Mekanism.
