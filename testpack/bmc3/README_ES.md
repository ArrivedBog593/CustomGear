# Testpack de BMC3

Contenido de Custom Gear para un modpack real de Fabric: **Better MC [FABRIC]
BMC3** (Fabric Loader 0.19.2, Minecraft 1.21.1). Todo se apoya en otros mods —
sus texturas, sus efectos de poción, sus tipos de daño y sus máquinas — para
comprobar que el mod funciona dentro de un pack grande, no solo en el entorno
de desarrollo.

El objetivo principal es **Accessories**: BMC3 no lleva Trinkets a secas sino
Accessories con su capa de compatibilidad, que hace pasar las APIs de Trinkets
y de Curios por Accessories. Custom Gear en Fabric solo habla Trinkets, así que
esto comprueba que sus espacios, tamaños y efectos al llevarlos puestos pasan
por esa capa. También cubre lo que solo hace Fabric (física de los fluidos,
cubetas teñidas, la animación del arco y la ballesta) y versiones de GeckoLib
(4.8.4) y JEI (19.27) más viejas que las del entorno de desarrollo.

Instalación: copia `customgear/` en la carpeta de la instancia (junto a
`mods/`), con un jar de Custom Gear 1.1.0 o posterior en `mods/`. No entra en
`installTestPack`: los runs de desarrollo no tienen estos mods.

Cada id se comprobó contra los jars del pack antes de escribirlo (texturas,
modelos, ítems, tags de ítem, efectos, tipos de daño, entidades, ids de
receta), y cada receta de máquina copia el formato de una receta del propio mod.

| Archivo | Qué cubre |
|---|---|
| `items/bmc_sky_shard.json` | El material base. Con la textura de la zanita del Aether. Se hace en el Congelador del **Aether** (fragmento de amatista) y en su Altar (fragmento de ambrosio), y en el horno de aleación de **Better End** (`bclib:alloying`). 5 % de los no-muertos, 25 % (1-2) de `#customgear:bmc_sky_mobs` y de cualquier mob de Bumblezone (`the_bumblezone:*`); en `c:gems/bmc_sky` |
| `items/bmc_zanite_pendant.json` | Collar (`necklace` → Trinkets `chest/necklace` → Accessories `necklace`). Encima: Comodidad de **Farmer's Delight**. Puesto: además Beenergized de **Bumblezone**. Se hace en el Altar con el colgante de zanita del Aether |
| `items/bmc_ice_ring.json` | Anillo con **tamaño**: `{ "slot": "ring", "size": 3 }`: 2 en la mano principal y 1 en la secundaria en Trinkets (Accessories junta las dos manos en un solo espacio `ring`: ¿le llega el total?). Solo puesto: Calor de **Frostiful** y Resistencia al fuego. Se congela a partir del anillo de zanita del Aether |
| `items/bmc_feather_belt.json` | Cinturón. Puesto: Caída lenta y Alcance de **Friends & Foes** |
| `items/bmc_echo_gloves.json` | Guantes (`hands` → Trinkets `hand/glove` y `offhand/glove` → Accessories `hand`). Encima: Afinidad con el sculk de **Deeper and Darker**. Puesto: además Ecolocalización de **Charm**. Se hacen por infusión de **Better End** |
| `items/bmc_veil_cape.json` | Capa escrita con la forma de Trinkets `chest/cape`. Puesta: Velo del End de **Better End** |
| `items/bmc_night_mask.json` | Espacio de cara, forma de Trinkets `head/face` (Accessories `face`); Curios no tiene equivalente. Puesta: Visión nocturna |
| `items/bmc_remedy_stone.json` | `charm` y el genérico `curio`: con Accessories son su `charm` y el `pocket` de la capa. Encima: Remedio del **Aether**. Puesta: Regeneración. Se hace con `bclib:alloying` |
| `items/bmc_hive_tart.json` | Comida, en stacks de 16: Protección de la colmena de Bumblezone, Nutrición de Farmer's Delight y 50 % de Remedio del Aether. Se hace en la **Olla** con el pan de abeja de Bumblezone |
| `gear/bmc_diving_suit.json` | **Armadura 3D de GeckoLib** con el modelo, la textura y la animación del traje de buzo de **Hybrid Aquatic**, leídos de su jar; capas transparentes de respaldo. Por cada pieza puesta: 25 % contra el mordisco de Deeper and Darker y la zarza de Biomes O' Plenty, 20 % contra los pinchos de Bumblezone; con el set completo, inmune a los dos primeros y 80 % contra los pinchos. Casco: Respiración acuática. Bono de set: Gracia de delfín |
| `gear/bmc_valkyrie_guard.json` | El aspecto de valquiria del Aether (iconos y capas puestas), acepta adornos. Por cada pieza puesta (se suman): 25 % contra `#customgear:bmc_aether_crystals`, 20 % contra el congelamiento, 5 % contra cualquier mob del Aether (`aether:*`) y 5 % más contra `#customgear:bmc_sky_mobs`, extra contra los proyectiles del céfiro. Con el set completo: inmune a los cristales, 80 % contra el congelamiento, 40 % contra un mob de los dos (el céfiro). Bono de set: Salto II |
| `gear/bmc_sky_arsenal.json` | `weapon_set`: espada de zanita del Aether (en mano: Beenergized), el arco fénix del Aether con sus tres fotogramas de tensado, la ballesta de dragón de **Dragon Loot** con sus modelos de tensado, flecha y cohete, y un escudo con la plantilla del escudo de netherita dorada de **Eternal Nether**, que se rompe en zanita |
| `gear/bmc_gravity_tools.json` | `tool_set` con los modelos de las herramientas de gravitita del Aether (sus texturas están en una subcarpeta, así que las refs tienen que nombrar los modelos: `aether:item/gravitite_pickaxe`), nivel de cosecha 3, Prisa con el pico en la mano, Alcance de Friends & Foes con la pala, la azada ara 3×3 |
| `gear/bmc_echo_blade.json` | `sword` suelta con el modelo de la espada del warden de **Deeper and Darker**. En mano: Afinidad con el sculk y Alcance. Se hace en la mesa de herrería a partir de una espada de diamante |
| `fluids/bmc_blood.json` | Fluido con los sprites de sangre de **Biomes O' Plenty**, luz 4, 6 bloques de fondo anulan una caída. Al contacto: Hambre e Inflamable de **Supplementaries**. Sin `bucket`: en Fabric su cubeta es la máscara teñida con el color medio del sprite |
| `blocks/bmc_sky_forge.json` | Direccional, frente y techo del congelador del Aether, lados de ladrillo de piedra sagrada, partículas de zanita, luz 10. Pide `#c:gems/bmc_sky`, así que la zanita también vale |
| `blocks/bmc_drift_sand.json` | Cae como la arena, con la textura de la arena rápida del Aether |
| `containers/bmc_sky_shulker.json` | Caja de shulker (cian de vanilla), conserva el contenido al romperla |
| `containers/bmc_frayed_pack.json` | Mochila con el icono de la mochila deshilachada de **Inmis** (la de bebé mientras está abierta), en la espalda (`back` → Trinkets `chest/back` → Accessories `back`) |
| `containers/bmc_lotus_chest.json` | Cofre con las texturas del cofre de loto del End de Better End, simple y doble |
| `containers/bmc_jelly_barrel.json` | Barril con las texturas del barril de medusahongo de Better End, tapa abierta incluida |
| `patches/bmc_entity_tags.json` | `tag_patch` de **tipos de entidad**: mobs hostiles del Aether y de Deeper and Darker en `#customgear:bmc_sky_mobs` |
| `patches/bmc_damage_tags.json` | `tag_patch` de **tipos de daño**: los cristales del Aether y sus bloques que aplastan en `#customgear:bmc_aether_crystals` |
| `patches/bmc_tag_patches.json` | La zanita del Aether cuenta como `#c:gems/bmc_sky` |
| `patches/bmc_machine_recipes.json` | Ítems de otros mods en la máquina de un tercero: zanita (y a veces ambrosio) en la **tabla de cortar** de Farmer's Delight con un pico, y ambrosio en el horno de aleación de Better End |
| `patches/bmc_recipe_changes.json` | `recipe_patch` **remove** (cortar tartas de Farmer's Delight), **remove_output** (manzanas doradas por crafteo, que pasan a la Olla) y **replace** (la rienda, con su propio id, da 2) |

## Qué mirar

1. El log no tiene errores `[CustomGear]`. Una receta passthrough que su mod
   rechace nombraría ese mod aquí.
2. Todos los ítems y bloques tienen su textura (ninguno morado y negro).
3. Cada accesorio entra en su espacio en la pantalla de Accessories, y sus
   efectos al llevarlo puesto empiezan y acaban con él. El anillo da 3 o más
   espacios de anillo.
4. La mochila se abre con B estando puesta en la espalda.
5. JEI muestra cada receta de máquina en su máquina.
6. El traje de buzo muestra el modelo 3D de Hybrid Aquatic (GeckoLib 4.8.4).
