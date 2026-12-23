# Pack de prueba

[English](README.md)

Un ejemplo de todo lo que hace el mod, con texturas vanilla y un solo PNG
propio, para que funcione en una instancia de desarrollo sin nada más.
`./gradlew installTestPack` copia `customgear/` en el cliente y el servidor de los
dos loaders y sustituye lo que hubiera (se conservan el `dump/` del servidor y la
caché).

`atm10/` es un segundo pack, para un modpack real (All the Mods 10 – To the Sky):
texturas, efectos, tipos de daño y máquinas de otros mods. Ver su README.
`bmc3/` hace lo mismo en Fabric (Better MC BMC3), centrado en los accesorios a
través del mod Accessories. Ver su README. `bmc5/` es su equivalente en
NeoForge (Better MC BMC5: Curios, Accessories y su capa de compatibilidad
juntos) y solo cubre lo nuevo de 1.1.0. Ver su README.
`storm/` es el pack de ejemplo del vídeo, en un zip listo para instalar. Ver su
README.

| Archivo | Cubre |
|---|---|
| `items/test_gem.json` | `item`, una textura desde archivo, tags, `fire_resistant`, dos entradas de `mob_drops` (no-muertos, y una excepción por id exacto para los aldeanos; muerte por jugador, saqueo por cantidad), sin forma con `result_count`, horno, alto horno |
| `items/test_food.json` | `food`, efectos al comer con probabilidad, `eat_duration`, `max_stack_size` 16, `always_edible`, drops de mobs (saqueo por probabilidad), ahumador, fogata |
| `items/test_amulet.json` | `accessory_slots` (`necklace`): Visión nocturna al llevarlo encima (`inventory_effects`), y Salto II solo puesto (`worn_effects`) |
| `items/test_ring.json` | `accessory_slots` (`ring`, tamaño 4: 2 por mano en Trinkets): Regeneración I al llevarlo encima o puesto |
| `items/test_charm.json` | sin espacios, Regeneración II al llevarlo encima: con `test_ring` gana el nivel más alto (II), sin él el anillo vuelve a dar I |
| `items/test_anklet.json` | `accessory_slots` escrito al estilo Accessories (`anklet`, `shoes`, más `curio`): Curios no trae ninguno de los dos primeros, así que este mod crea allí `anklet` y `feet` (NeoForge); en Fabric son `feet/aglet` y `feet/shoes` de Trinkets, y `curio` crea el genérico `trinket/trinket`, donde también entran `test_amulet` y `test_ring`. Velocidad al llevarla puesta |
| `items/test_pouch.json` | un espacio que no tiene ningún mod, con `size` y `names` (inglés, los dos españoles y francés): `test_pouch` en Curios y Accessories, `legs/test_pouch` en Trinkets. El espacio sale como "Faltriquera" (o "Pouch", "Bourse") en vez de su id. Iconos: en Curios una bolsa con cordón desde un archivo (`icon`: `textures/test_pouch_slot.png`); en Trinkets, sin `icon`, el genérico de este mod (el destello de `trinket/trinket`), nunca el damero de textura que falta. El log avisa de que los dos espacios son desconocidos y de que su tamaño los crea, como es de esperar. Suerte al llevarla puesta |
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
| `gear/test_tools.json` | `tool_set`, efecto al sostener, `till_radius` de la azada, `repair_material` como ítem, `fire_resistant` |
| `gear/test_weapons.json` | `weapon_set`: espada (herrería), arco, ballesta, escudo |
| `gear/test_dagger.json` | una `sword` individual, `damage_multiplier` |
| `gear/test_buckler.json` | un `shield` individual con textura propia (frente azul acero, borde y rombo dorados, dorso oscuro, asa de cuero) y `shield_particle` como referencia (bloque de lapislázuli). El escudo del `weapon_set` mantiene `minecraft:item/shield`, que debe seguir pintando el escudo de vanilla sin aviso. La rodela tiene `accepts_banners: true` y acepta un estandarte en la mesa de crafteo; el escudo del `weapon_set` no lo pone (desactivado por defecto) y lo rechaza |
| `gear/test_armor.json` | `armor_set`, capas de armadura, efectos por pieza, bono de conjunto, las tres capas de resistencia, una sustitución por pieza, `repair_material` como tag, `trimmable`, `helmet_overlay` desde un archivo (`textures/test_visor.png`: un borde verde azulado oscuro alrededor de un óvalo transparente) |
| `gear/test_gecko_armor.json` | armadura 3D de GeckoLib (`geo/test_gecko_armor.geo.json`, una textura vanilla) con capas planas como reserva; `helmet_overlay` como referencia (`minecraft:misc/powder_snow_outline`, la escarcha de la nieve en polvo) |
| `gear/test_invisible_armor.json` | `armor_layers: "transparent"`: puesta, la armadura no dibuja nada; no acepta adornos (el valor por defecto) |
| `containers/test_barrel.json` | barril, textura de tapa abierta, `particle` como referencia (bloque de oro) |
| `containers/test_chest.json` | cofre, cofres dobles, texturas single/left/right |
| `containers/test_shulker.json` | shulker, `columns`, conserva el contenido, `required_tool` por defecto (pico) |
| `containers/test_backpack.json` | mochila, `item` + `item_open` (el saco atado, abierto mientras su pantalla lo está), `accessory_slots` en las dos formas (`back` → Trinkets `chest/back`; `chest/necklace` → Curios `necklace`; `charm`, que este mod crea en Trinkets como `charm/charm`) |
| `containers/test_satchel.json` | una segunda mochila, 9 huecos, con un espacio que le falta a cada mod, que este mod crea allí: Trinkets `head/face` (un espacio `face` nuevo en Curios, NeoForge) y Curios `bracelet` (`hand/wrist` nuevo en Trinkets, Fabric), más `hands`, que Curios tiene una vez y Trinkets una por mano (solo `hand/glove`, porque pide uno); con las dos mochilas en espacios distintos, el tooltip de Trinkets de cada una nombra sus espacios |
| `patches/test_tag_patches.json` | `tag_patch` sobre tipos de daño, que `test_armor` resiste |
| `patches/test_piglin_loved.json` | `tag_patch` que añade y quita a la vez: el palo entra en `#minecraft:piglin_loved` y el reloj sale. `/execute if items entity @s weapon.mainhand #minecraft:piglin_loved` pasa con un palo y falla con un reloj; un piglin recoge un palo que le tires e ignora un reloj. El log avisa de que quita de un tag que no es de este mod, como es de esperar |
| `patches/test_untrimmable_leather.json` | `remove` de un miembro heredado: el casco de cuero sale de `#minecraft:trimmable_armor` (solo estaba por `#minecraft:head_armor`), así que la mesa de herrería no le pone adornos, mientras que el peto de cuero sí. El mismo aviso esperado |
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
- La mochila se abre con B y se puede llevar puesta: Curios en NeoForge (back, necklace, charm), Trinkets en Fabric (back, necklace, charm). El zurrón se pone en la cara y en cualquiera de los dos guantes en Fabric, y en la pulsera y las manos en NeoForge.
- Los no-muertos sueltan gemas de prueba cuando los mata un jugador, la mitad de las veces; un aldeano zombi o un aldeano suelta siempre exactamente 5, porque su id exacto gana al tag de no-muertos. Las vacas y los cerdos a veces sueltan el guiso, sus crías nunca.
- `/customgear reload` funciona y conserva todo lo anterior.
