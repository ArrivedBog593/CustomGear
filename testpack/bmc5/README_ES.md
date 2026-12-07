# Testpack de BMC5

Contenido de Custom Gear para un modpack real de NeoForge: **Better MC
[NEOFORGE] BMC5** (NeoForge 21.1.234, Minecraft 1.21.1). Lo anterior ya se
probó con el pack de ATM10 (`../atm10/`), así que este solo cubre lo nuevo de
1.1.0 en NeoForge.

El objetivo principal son **los accesorios con Curios, Accessories y su capa
de compatibilidad instalados a la vez**, algo que no tenían ni ATM10 (solo
Curios) ni BMC3 (Fabric, sin Curios). Con Accessories presente, Custom Gear
usa la API de Accessories para lo puesto, escribe sus tags y completa los
tamaños de sus espacios en el juego. Aquí la capa trae su propio espacio
genérico `pocket`, así que Custom Gear no debe crear otro. Los espacios que
Custom Gear crea en Curios (cara, tobillera, zapatos) deben salir una sola vez
en la pantalla de Accessories, no dos.

También cubre los nombres de bloques, contenedores, fluidos y cubetas leídos
del JSON (cambian al momento con `/customgear reload`, en cualquier código de
idioma), la cubeta de NeoForge que dibuja su fluido y la línea en blanco antes
del adorno en el tooltip de la armadura.

Instalación: copia `customgear/` en la carpeta de la instancia (junto a
`mods/`), con un jar de NeoForge de Custom Gear 1.1.0 o posterior en `mods/`.
No entra en `installTestPack`: los runs de desarrollo no tienen estos mods. No
hay recetas: todo se saca de la pestaña del creativo o de JEI (buscar `bmc5_`).

Cada id se comprobó contra los jars del pack antes de escribirlo
(`tools/CheckPackRefs.java`: 36 referencias, todas encontradas).

| Archivo | Qué cubre |
|---|---|
| `items/bmc5_zanite_pendant.json` | Collar (`necklace`, igual en los tres mods). Encima: Comodidad de **Farmer's Delight**. Puesto: además Nutrición |
| `items/bmc5_ice_ring.json` | Anillo con **tamaño**: `{ "slot": "ring", "size": 4 }`. Accessories debe mostrar 4 espacios de anillo, también tras salir y volver a entrar. Puesto: Resistencia al fuego |
| `items/bmc5_skyjade_gloves.json` | Escrito con el nombre de Curios `hands` → Accessories `hand`. Textura de **Deep Aether**. Puestos: Fuerza |
| `items/bmc5_spooky_bracelet.json` | Escrito con el nombre de Curios `bracelet` → Accessories `wrist`. Puesto: Prisa |
| `items/bmc5_cloud_cape.json` | Escrita con el nombre de Accessories `cape` → Curios `body`. Puesta: Caída lenta |
| `items/bmc5_night_mask.json` | Escrita con la forma de Trinkets `head/face` → Accessories `face`; Curios no tiene espacio de cara, así que Custom Gear lo crea. Puesta: Visión nocturna |
| `items/bmc5_chain_anklet.json` | Accessories `anklet`; Custom Gear crea `anklet` en Curios. Puesta: Impulso |
| `items/bmc5_sentry_shoes.json` | Escritos con el nombre de Curios `feet` (lo crea Custom Gear) → Accessories `shoes`. Puestos: Velocidad |
| `items/bmc5_remedy_stone.json` | `charm` y el genérico `curio`: con la capa son el `charm` de Accessories y el `pocket` de la propia capa. Encima: Remedio del **Aether**. Puesta: Regeneración |
| `containers/bmc5_frayed_pack.json` | Mochila con el icono de la mochila deshilachada de **Inmis** (la de bebé mientras está abierta), en la espalda (`back`); se abre con B puesta |
| `containers/bmc5_sky_chest.json` | Cofre con las texturas de vanilla: su nombre, en la mano y como título de la pantalla, cambia con `/customgear reload` |
| `fluids/bmc5_brine.json` | Fluido con los sprites de la salmuera de **Hybrid Aquatic**. Sin `refs.bucket`: en NeoForge la cubeta dibuja el propio fluido (`neoforge:fluid_container`). El nombre del fluido y el de su cubeta cambian al momento |
| `blocks/bmc5_skyjade_block.json` | Bloque normal con la textura de jade celeste de Deep Aether: su nombre cambia al momento, en la mano y en Jade |
| `gear/bmc5_zanite_guard.json` | Aspecto de la armadura de zanita del Aether, acepta adornos, 20 % contra el congelamiento por pieza: con un adorno, línea en blanco antes de "Diseño:" en el tooltip |

## Qué mirar

1. El log no tiene errores `[CustomGear]` ni líneas "Capability is null on the
   Client" o "duplicate entry".
2. Cada accesorio entra en su espacio en la pantalla de Accessories, y sus
   efectos al llevarlo puesto empiezan y acaban con él. 4 espacios de anillo.
3. Los espacios Cara, Tobillera y Zapatos salen una vez cada uno, sin
   duplicarse.
4. La mochila se abre con B estando puesta en la espalda.
5. Cambiar un nombre en el JSON y hacer `/customgear reload` renombra al
   momento el bloque, el cofre, el fluido y su cubeta, sin F3+T.
6. La cubeta de salmuera muestra la salmuera, no una cubeta vacía.
