# Custom Gear 1.1.0

*NeoForge and Fabric 1.21.1*

## ✨ Features

- **Amulets and accessories.** Any item can give effects while carried (`inventory_effects`) or only while worn in an accessory slot (`worn_effects`), and declare those slots with `accessory_slots`, as backpacks do, each with an optional `size` that raises how many of that slot the player has (never lowering another mod's). Worn counts as carried, every item adds its effects, and when two give the same one the highest level wins. Accessories and items with effects stack one at a time by default, and `max_stack_size` sets any item's or food's stack from 1 to 99. Effects from other mods work in these and in every other effect list, which no longer rejects an effect the parser cannot see yet
- **Accessories support, and every slot on every accessory mod.** Besides Curios (NeoForge) and Trinkets (Fabric), items and backpacks now go in the slots of **Accessories**, on both loaders: worn effects, the backpack keybind and slot sizes, with or without its compatibility layer. A slot can be written the way any of the three names it (`bracelet`, `hand/wrist` or `wrist`); before, such an entry only worked on one loader. Where a mod lacks a slot the others have, Custom Gear now creates it there, with its own icon and name: face, anklet and feet on Curios, wrist and charm on Trinkets. Trinkets and Accessories also get a generic slot that takes any accessory, like Curios' `curio` (with Curios installed, Accessories' compatibility layer brings its own when its `addPocketSlot` option is on), and an item that declares it fits every slot on all three mods, as it already did on Curios. In Mexican Spanish, Trinkets' and Curios' own slots and tooltips are now in Spanish too: those mods only ship Spain's Spanish, and the game fell back to English. See [Accessory Slots](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/en/accessory-slots.md), a page of its own now
- **Shields with their own texture.** `shield` in `texture.refs` takes a PNG or another texture drawn in vanilla's shield layout, on single shields and in a `weapon_set`. Banner patterns paint over the front as on vanilla's shield. `shield_particle` sets what it breaks into when it wears out. Packs that wrote `minecraft:item/shield` there still get vanilla's shield
- **Fluid buckets show their fluid.** Without a `bucket` texture, a fluid's bucket now holds the fluid itself, in its color: on NeoForge its own texture and tint, as other mods' fluid buckets look; on Fabric a flat liquid in its tint, or the average of its texture's colors. Before, every bucket was the water one, or the lava one for fluids drawn like lava
- **Faster `/customgear reload`.** It reloads data packs only when recipes, tags, block loot, `recipe_patch` or accessory slots changed, and says so in the chat first. That reload is what can freeze a large modpack for seconds, as `/reload` does. Changing names, effects, resistances or drops now applies at once. Names of blocks, containers, fluids and buckets change at once too, with no F3+T: the chat only asks for it after changing textures
- **Translate or retexture a server's content and still join.** The content check when joining a server now leaves out names and textures, so a player can add their own language to the JSONs, or point them at other textures, under `ENFORCE`. Stats, effects, resistances and recipes still have to match. See [Multiplayer](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/en/multiplayer.md)

## 🐛 Fixes

- `/customgear reload` now changes the name of plain items and food. It kept the name they had at startup; armor, tools and weapons already changed
- A slot an item or backpack gives the player for the first time now shows up in Curios after one `/customgear reload`; before, it took a second reload. Tags and `accessory_slots` never needed the extra `/reload` the docs asked for
- `attacker_resistances` written as `mod:*` or `player:Name` no longer log a warning saying they are malformed and ignored: they always worked
- A `tag_patch` that adds another mod's items no longer warns at startup that each of them looks like a typo
- The Spanish tooltips name armor and held effects as "Al equiparse" and "Al sostenerse", in line with the new carried and worn ones
- Blocks, containers, fluids and buckets now take their names in any language, as items already did; before, only English and the two Spanish ones counted
- An armor piece with a smithing trim no longer shows the trim lines stuck to its last tooltip section
- A server where `/customgear dump` had been run no longer turns every player away under `ENFORCE`: the dumps in `customgear/dump/` counted in the server's content check, and players never have them

## ⚠️ Breaking changes

- **Block textures go only in `refs`.** The `faces` object and the `block` key are gone: write the faces in `texture.refs` and the single texture as `refs.all`. A block that still uses them loads with the default texture and the log says what to change. See [Migration](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/en/migration.md)
- **`ring` and `hands` give as many slots on Fabric as on NeoForge.** Trinkets has one of each per hand; the total now matches Curios, main hand first: `"ring"` is one ring slot on the main hand (before, one on each hand), and a `size` of 3 is two on the main hand and one on the offhand. The item still fits either hand

---

<details>
<summary><b>🇪🇸 Leer en español</b></summary>

# Custom Gear 1.1.0

*NeoForge y Fabric 1.21.1*

## ✨ Funciones

- **Amuletos y accesorios.** Cualquier ítem puede dar efectos al llevarlo encima (`inventory_effects`) o solo puesto en un espacio de accesorio (`worn_effects`), y declarar esos espacios con `accessory_slots`, como las mochilas, cada uno con un `size` opcional que sube cuántos de ese espacio tiene el jugador (sin bajar nunca lo que dé otro mod). Puesto cuenta como llevado, cada ítem suma sus efectos y, si dos dan el mismo, gana el nivel más alto. Los accesorios y los ítems con efectos se apilan de uno en uno por defecto, y `max_stack_size` pone el stack de cualquier ítem o comida de 1 a 99. Los efectos de otros mods funcionan en estas listas y en todas las demás de efectos, que ya no rechazan un efecto que el parser aún no puede ver
- **Soporte de Accessories, y todos los espacios en todos los mods de accesorios.** Además de Curios (NeoForge) y Trinkets (Fabric), los ítems y las mochilas entran ahora en los espacios de **Accessories**, en los dos loaders: efectos puestos, la tecla de la mochila y tamaños de espacio, con su capa de compatibilidad o sin ella. Un espacio se puede escribir como lo nombre cualquiera de los tres (`bracelet`, `hand/wrist` o `wrist`); antes, esa entrada solo funcionaba en un loader. Cuando a un mod le falta un espacio que los otros tienen, Custom Gear ahora lo crea allí, con su propio icono y nombre: cara, tobillera y zapatos en Curios, muñeca y amuleto en Trinkets. Trinkets y Accessories reciben además un espacio genérico que acepta cualquier accesorio, como el `curio` de Curios (con Curios instalado, la capa de compatibilidad de Accessories trae el suyo si su opción `addPocketSlot` está activada), y un ítem que lo declara entra en todos los espacios de los tres mods, como ya pasaba en Curios. En español de México, los espacios y tooltips propios de Trinkets y Curios ahora también salen en español: esos mods solo traen español de España, y el juego pasaba a inglés. Ver [Espacios de accesorio](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/es/accessory-slots.md), ahora en su propia página
- **Escudos con textura propia.** `shield` en `texture.refs` acepta un PNG u otra textura dibujada con la plantilla del escudo de vanilla, en escudos sueltos y en un `weapon_set`. Los patrones de estandarte se pintan sobre el frente como en el escudo de vanilla. `shield_particle` decide en qué se rompe cuando se gasta. Los packs que pusieron ahí `minecraft:item/shield` siguen teniendo el escudo de vanilla
- **Las cubetas muestran su fluido.** Sin textura `bucket`, la cubeta de un fluido ahora lleva el propio fluido, de su color: en NeoForge su textura y su tinte, como se ven las cubetas de los fluidos de otros mods; en Fabric un líquido plano de su tinte, o la media de los colores de su textura. Antes todas eran la de agua, o la de lava en los fluidos dibujados como lava
- **`/customgear reload` más rápido.** Solo recarga los datapacks cuando cambiaron recetas, tags, botín de bloques, `recipe_patch` o espacios de accesorio, y antes lo avisa en el chat. Esa recarga es la que puede congelar unos segundos un modpack grande, como `/reload`. Cambiar nombres, efectos, resistencias o drops se aplica al momento. Los nombres de bloques, contenedores, fluidos y cubetas también cambian al momento, sin F3+T: el chat solo lo pide al cambiar texturas
- **Traduce o cambia las texturas del contenido de un servidor y entra igual.** La verificación al entrar a un servidor ya no mira los nombres ni las texturas, así que un jugador puede añadir su idioma a los JSON, o apuntarlos a otras texturas, con `ENFORCE`. Stats, efectos, resistencias y recetas tienen que seguir coincidiendo. Ver [Multijugador](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/es/multiplayer.md)

## 🐛 Correcciones

- `/customgear reload` ya cambia el nombre de los ítems normales y la comida. Se quedaban con el que tenían al arrancar; las armaduras, herramientas y armas ya lo cambiaban
- Un espacio que un ítem o una mochila da al jugador por primera vez ya aparece en Curios con un solo `/customgear reload`; antes hacía falta una segunda recarga. Los tags y `accessory_slots` nunca necesitaron el `/reload` extra que pedían las docs
- Los `attacker_resistances` escritos como `mod:*` o `player:Nombre` ya no dejan un aviso diciendo que están mal formados y se ignoran: siempre funcionaron
- Un `tag_patch` que añade ítems de otro mod ya no avisa al arrancar de que cada uno parece una errata
- Los tooltips en español nombran los efectos de armadura y en mano como "Al equiparse" y "Al sostenerse", en línea con los nuevos de llevar encima y puesto
- Los bloques, contenedores, fluidos y cubetas ya toman su nombre en cualquier idioma, como ya hacían los ítems; antes solo contaban el inglés y los dos españoles
- Una pieza de armadura con plantilla de herrería ya no muestra las líneas de la plantilla pegadas a la última sección del tooltip
- Un servidor donde se usó `/customgear dump` ya no rechaza a todos los jugadores con `ENFORCE`: los volcados de `customgear/dump/` contaban en su verificación de contenido, y los jugadores nunca los tienen

## ⚠️ Cambios incompatibles

- **Las texturas de bloque van solo en `refs`.** El objeto `faces` y la clave `block` desaparecen: escribe las caras en `texture.refs` y la textura única como `refs.all`. Un bloque que aún los use carga con la textura por defecto y el log dice qué cambiar. Ver [Migración](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/es/migration.md)
- **`ring` y `hands` dan en Fabric tantos espacios como en NeoForge.** Trinkets tiene uno de cada por mano; el total ahora es el de Curios, empezando por la mano principal: `"ring"` es un espacio de anillo en la mano principal (antes, uno en cada mano), y un `size` de 3 son dos en la principal y uno en la secundaria. El ítem sigue cabiendo en cualquiera de las dos manos

</details>
