# Custom Gear 1.0.0

*NeoForge and Fabric 1.21.1*

> **First release.** Add armor sets, weapons, tools, food, items, blocks, fluids and storage to Minecraft with JSON files. No coding required.

## ✨ Features

- **NeoForge and Fabric.** The same features and the same content files on both loaders, Minecraft 1.21.1
- **Content types**: armor sets, weapons (swords, bows, crossbows, shields), tools, food, items, blocks, fluids and containers (barrels, chests, shulkers, backpacks). Armor can accept smithing trims, shown worn and on the icon, as in vanilla, and can be a 3D model with GeckoLib. Armor pieces, full sets (`set_bonus`) and held weapons can give effects. Blocks and containers can name the texture they break into (`particle`)
- **Wearable backpacks** in Curios slots on NeoForge and Trinkets slots on Fabric, through `accessory_slots`. Slots can be written the Curios way (`back`) or the Trinkets way (`chest/back`); the ones both mods ship are translated for the other
- **Fluids made to measure**: an exact reach from 2 to 32 blocks (8 like water, 4 like lava), flow speed in seconds, optional infinite sources like water, optional tint with `allow_tint`, contact effects and lava-like burning. A fluid drawn with lava's texture gets the lava bucket by default. A `behavior` preset (water or lava) sets how you move inside (swim, lava or sink), whether you drown, whether it pushes or puts out fire, and how it cushions falls: like water, like lava, not at all, or over the depth in blocks you choose. Mobs float in the ones you swim in and make for the shore, as in water
- **Containers that act like vanilla's**: they break with the tool and at the speed of their vanilla counterpart, and chests join exactly as vanilla's do, crouching against another's side included. A backpack is drawn open while its screen is open (`item_open`); by default it uses vanilla's bundle, tied shut and open. Their screen has a search field (by name, `@mod` or `#tag`) and a sort button, and holding Shift over one in the inventory shows what it holds
- **Recipes, tags, mob drops and damage resistances**, all from JSON, with recipes shown in JEI. An item's tooltip says which mobs drop it, how many and how often. An item can have several drop tables, one per group of mobs; the most specific one wins, as with resistances. `recipe_patch` adds, removes or replaces recipes of vanilla or any mod, `passthrough` uses another mod's recipe types, and `tag_patch` puts content that is not yours into a tag
- **Content packs**: ship everything as a single `.zip` in `.minecraft/customgear/packs/`
- **Multiplayer verification** of content files at login, and `/customgear reload` to apply changes without restarting. `/customgear recipes` lists the recipes that make an item, with copyable ids, and `/customgear dump` writes out everything the mod generates, to inspect it
- **Config files**: `config/customgear-common.toml` and `config/customgear-client.toml`, the client one also editable in game: the Config button in the Mods list (NeoForge) or Mod Menu (Fabric). Among its options, how effect levels are written in tooltips: Roman up to X then numbers (the default), always Roman, or always numbers
- **Documentation in English and Spanish**, with a page on how every value is calculated (break time, damage, armor, arrows, food, fluids), vanilla reference tables to compare yours against, and a list of every vanilla mob id and mob tag. Every time in the JSON files is in seconds

---

<details>
<summary><b>🇪🇸 Leer en español</b></summary>

# Custom Gear 1.0.0

*NeoForge y Fabric 1.21.1*

> **Primera versión.** Añade sets de armadura, armas, herramientas, comida, ítems, bloques, fluidos y almacenamiento a Minecraft con archivos JSON. No se requiere programar.

## ✨ Funciones

- **NeoForge y Fabric.** Las mismas funciones y los mismos archivos de contenido en ambos loaders, Minecraft 1.21.1
- **Tipos de contenido**: sets de armadura, armas (espadas, arcos, ballestas, escudos), herramientas, comida, ítems, bloques, fluidos y contenedores (barriles, cofres, shulkers, mochilas). Las armaduras pueden aceptar adornos de herrería, que se ven puestos y en el icono, como en vanilla, y pueden ser un modelo 3D con GeckoLib. Las piezas de armadura, los sets completos (`set_bonus`) y las armas en la mano pueden dar efectos. Los bloques y contenedores pueden indicar la textura en la que se rompen (`particle`)
- **Mochilas que se pueden llevar puestas** en espacios de Curios en NeoForge y de Trinkets en Fabric, mediante `accessory_slots`. Los espacios se pueden escribir a la manera de Curios (`back`) o de Trinkets (`chest/back`); los que traen ambos mods se traducen para el otro
- **Fluidos a medida**: alcance exacto de 2 a 32 bloques (8 como el agua, 4 como la lava), velocidad de flujo en segundos, fuentes infinitas opcionales como el agua, tinte opcional con `allow_tint`, efectos al contacto y quemaduras como la lava. Un fluido con la textura de la lava usa la cubeta de lava por defecto. Un preset `behavior` (agua o lava) decide cómo te mueves dentro (nadar, como en la lava o hundirte), si te ahogas, si empuja o apaga el fuego y cómo amortigua las caídas: como el agua, como la lava, nada, o con la profundidad en bloques que elijas. Los mobs flotan en los que se nada y buscan la orilla, como en el agua
- **Contenedores como los de vanilla**: se rompen con la herramienta y a la velocidad de su equivalente vanilla, y los cofres se unen igual que los vanilla, también agachado contra el lateral de otro. La mochila se dibuja abierta mientras su pantalla está abierta (`item_open`); por defecto usa el saco de vanilla, atado y abierto. Su pantalla tiene un campo de búsqueda (por nombre, `@mod` o `#tag`) y un botón de ordenar, y con Shift sobre uno en el inventario se ve lo que lleva
- **Recetas, tags, drops de mobs y resistencias al daño**, todo desde JSON, con las recetas visibles en JEI. El tooltip de un ítem dice qué mobs lo sueltan, cuántos y con qué probabilidad. Un ítem puede tener varias tablas de drops, una por grupo de mobs; gana la más concreta, como en las resistencias. `recipe_patch` añade, quita o reemplaza recetas de vanilla o de cualquier mod, `passthrough` usa los tipos de receta de otro mod, y `tag_patch` mete en un tag contenido que no es tuyo
- **Packs de contenido**: distribuye todo como un único `.zip` en `.minecraft/customgear/packs/`
- **Verificación en multijugador** de los archivos de contenido al conectarse, y `/customgear reload` para aplicar cambios sin reiniciar. `/customgear recipes` lista las recetas que fabrican un ítem, con ids copiables, y `/customgear dump` escribe todo lo que genera el mod, para revisarlo
- **Archivos de configuración**: `config/customgear-common.toml` y `config/customgear-client.toml`; el del cliente también se edita en el juego: el botón Config de la lista de mods (NeoForge) o Mod Menu (Fabric). Entre sus opciones, cómo se escriben los niveles de los efectos en los tooltips: romanos hasta el X y luego números (por defecto), siempre romanos o siempre números
- **Documentación en inglés y español**, con una página de cómo se calcula cada valor (tiempo de rotura, daño, armadura, flechas, comida, fluidos), tablas de referencia vanilla para comparar los tuyos, y una lista de todos los ids y tags de mobs vanilla. Todos los tiempos de los archivos JSON van en segundos

</details>
