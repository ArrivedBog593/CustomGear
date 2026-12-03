# Pack de prueba

[English](README.md)

Un ejemplo de todo lo que hace el mod, con texturas vanilla y un solo PNG
propio, para que funcione en una instancia de desarrollo sin nada más.
`./gradlew installTestPack` copia `customgear/` en el cliente de los dos loaders y
sustituye lo que hubiera.

| Archivo | Cubre |
|---|---|
| `items/test_gem.json` | `item`, una textura desde archivo, tags, `fire_resistant`, dos entradas de `mob_drops` (no-muertos, y una excepción por id exacto para los aldeanos; muerte por jugador, saqueo por cantidad), sin forma con `result_count`, horno, alto horno |
| `items/test_food.json` | `food`, efectos al comer con probabilidad, `eat_duration`, `always_edible`, drops de mobs (saqueo por probabilidad), ahumador, fogata |
| `blocks/test_ore.json` | `block`, luz, `harvest_level` (pico de hierro o mejor para soltarse), sonido, color de mapa, tags, se funde en `test_gem` |
| `blocks/test_machine.json` | bloque direccional, texturas por cara, una receta que pide tags (`#c:ingots/iron`, `#c:gems/test`) |
| `blocks/test_sand.json` | bloque con gravedad, cortapiedras |
| `blocks/test_dice.json` | un PNG propio en cada cara (un dado: 1 arriba, 2 al frente, las caras opuestas suman 7) y su propio PNG de `particle`, un damero rojo y negro que no tiene ninguna cara |
| `fluids/test_fluid.json` | `fluid`, tinte (`allow_tint` + `color`), luz, `spread_distance` mayor que el del agua (12), `flow_delay`, `infinite_source`, efectos al contacto, nombres de la cubeta, tag de fluido |
| `fluids/test_lava.json` | `"behavior": "lava"`: quema (`burn_duration`), se mueve y amortigua caídas como la lava, no ahoga, sonidos de cubeta de lava, `flow_delay` lento, alcance corto, luz máxima, las texturas de la lava (sin tinte), cubeta resistente al fuego, sin fuente infinita |
| `fluids/test_spring.json` | manantial curativo: `can_drown` false, `fall_damage` 10 (diez bloques de profundidad anulan cualquier caída), regeneración y visión nocturna, teñido de rosa |
| `fluids/test_sludge.json` | `movement` sink, `pushes_entities` false, `extinguishes_fire` false, `fall_damage` none, teñido de marrón |
| `fluids/test_water_reach.json` | `spread_distance` 8, el alcance del agua, teñido de amarillo: para compararlo con los demás |
| `fluids/test_max_reach.json` | `spread_distance` 32, el máximo, teñido de magenta. Deja en el log el aviso esperado "covers about 1985 blocks" |
| `gear/test_tools.json` | `tool_set`, efecto al sostener, `till_radius` de la azada |
| `gear/test_weapons.json` | `weapon_set`: espada (herrería), arco, ballesta, escudo |
| `gear/test_dagger.json` | una `sword` individual, `damage_multiplier` |
| `gear/test_armor.json` | `armor_set`, capas de armadura, efectos por pieza, bono de conjunto, las tres capas de resistencia, una sustitución por pieza, `trimmable` |
| `gear/test_gecko_armor.json` | armadura 3D de GeckoLib (`geo/test_gecko_armor.geo.json`, una textura vanilla) con capas planas como reserva |
| `gear/test_invisible_armor.json` | `armor_layers: "transparent"`: puesta, la armadura no dibuja nada; no acepta adornos (el valor por defecto) |
| `containers/test_barrel.json` | barril, textura de tapa abierta, `particle` como referencia (bloque de oro) |
| `containers/test_chest.json` | cofre, cofres dobles, texturas single/left/right |
| `containers/test_shulker.json` | shulker, `columns`, conserva el contenido, `required_tool` por defecto (pico) |
| `containers/test_backpack.json` | mochila, `item` + `item_open` (el saco atado, abierto mientras su pantalla lo está), `accessory_slots` en las dos formas (`back` → Trinkets `chest/back`; `chest/necklace` → Curios `necklace`; `charm` es solo de Curios) |
| `containers/test_satchel.json` | una segunda mochila, 9 huecos, con un espacio que le falta a cada mod: Trinkets `head/face` (en la cara en Fabric) y Curios `bracelet` (en la pulsera en NeoForge), más `hands`, que Curios tiene una vez y Trinkets una por mano (`hand/glove` y `offhand/glove`); con las dos mochilas en espacios distintos, el tooltip de Trinkets de cada una nombra sus espacios |
| `patches/test_tag_patches.json` | `tag_patch` sobre tipos de daño, que `test_armor` resiste |
| `patches/test_item_tag_patch.json` | `tag_patch` sobre ítems: la amatista entra en `#c:gems/test` |
| `patches/test_recipe_patch.json` | `recipe_patch`: añadir (más un passthrough de Create que debe saltarse sin Create), quitar, remove_output, reemplazar |
| `packs/test_pack.zip` | un pack de contenido: `test_coin`, con su JSON y su textura dentro del zip. Se construye desde `zip-src/test_pack` |

## Qué comprobar

- Todos los ítems están en la pestaña creativa de Custom Gear con su nombre (en inglés y en español) y su textura.
- El log no tiene errores ni avisos de `[CustomGear]`, salvo el aviso esperado de `spread_distance` de `test_max_reach`. La receta passthrough de Create lleva una condición `mod_loaded`, así que el loader la descarta sin escribir nada en el log.
- `/customgear recipes` sobre una tolva muestra la receta reemplazada; las manzanas doradas no tienen receta de crafteo; las sillas de montar y las etiquetas se pueden craftear.
- `test_ore` solo se suelta con un pico de hierro o mejor; `test_sand` cae; `test_machine` mira hacia el jugador.
- El dado muestra el 1 arriba y el 2 hacia ti al colocarlo, y se rompe en trocitos de damero rojo y negro; el barril se rompe en trocitos de oro.
- El fluido se coloca, cubre 12 bloques en línea recta en suelo plano contando su fuente (`test_lava`: 4), brilla, se ve verde, envenena y ralentiza; dos fuentes crean una tercera. Se nada en él como en el agua, en los dos loaders.
- En suelo plano, en línea recta y contando la fuente: `test_water_reach` cubre 8 bloques, como el agua puesta a su lado; `test_max_reach` cubre 32.
- El magma cubre 4 bloques despacio, da luz 15, se ve como la lava, te prende fuego 8 segundos con debilidad y fatiga minera, y nunca crea una fuente nueva. Dentro te mueves como en la lava (lento, subes saltando, sin postura de nado), nunca te ahogas, y una piscina de un bloque no te salva de una caída alta. Su cubeta sobrevive a la lava y suena como la de lava.
- El manantial curativo nunca te ahoga y te cura; cayendo desde muy alto, una piscina de 10 de profundidad te salva siempre, una de 9 casi siempre, y una de 5 te deja más o menos una cuarta parte de la caída.
- En el lodo te hundes, aunque mantengas el salto, y sales andando por la orilla; no empuja, no apaga el fuego, y caer en él duele igual que caer al suelo, por profundo que sea.
- La armadura da visión nocturna, salto y, con las cuatro piezas, Resistencia; el daño del cactus se reduce.
- La armadura 3D muestra cuernos y hombreras hechas de bloques de diamante.
- Los contenedores se abren, ordenan y buscan; dos cofres se unen; un shulker conserva sus ítems al romperse.
- La mochila se abre con B y se puede llevar puesta: Curios en NeoForge (back, necklace, charm), Trinkets en Fabric (back, necklace). El zurrón se pone en la cara y en cualquiera de los dos guantes en Fabric, y en la pulsera y las manos en NeoForge.
- Los no-muertos sueltan gemas de prueba cuando los mata un jugador, la mitad de las veces; un aldeano zombi o un aldeano suelta siempre exactamente 5, porque su id exacto gana al tag de no-muertos. Las vacas y los cerdos a veces sueltan el guiso, sus crías nunca.
- `/customgear reload` funciona y conserva todo lo anterior.
