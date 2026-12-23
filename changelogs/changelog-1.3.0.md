# Custom Gear 1.3.0

*NeoForge and Fabric, Minecraft 1.21.1 and 1.21.11*

## ✨ Features

- **Minecraft 1.21.11.** Custom Gear is now also available for 1.21.11, on NeoForge and Fabric, and the same content packs work on both versions. The one difference is accessories: the Accessories mod does not exist for 1.21.11, so there the slots come from Curios (NeoForge) or Trinkets Updated (Fabric). See [Migration](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.11/docs/en/migration.md)
- **Repair gear with a material.** `repair_material` in any armor, tool, weapon or shield names what repairs it at an anvil: an item (`"minecraft:diamond"`) or a tag (`"#c:gems/ruby"`). Each one gives back a quarter of the durability, as in vanilla, and `/customgear reload` applies a change. Without it, as before, only two of the same item can be combined. See [Common Fields](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.11/docs/en/common-fields.md)

## 🔧 Changes

- **Fabric API comes inside the Fabric jar.** You no longer need to install or update Fabric API for Custom Gear. If your modpack already has Fabric API, the newer copy of it is used, so nothing changes for packs that keep it up to date
- The contents tooltip shortens counts from 1000 up: 3456 shows as `3.4k` instead of running over the item next to it
- `/customgear reload` now says when a changed accessory slot icon or name needs F3+T to show
- On 1.21.1, planks no longer repair this mod's shields: vanilla lets them repair any shield, and the docs never said so. `"repair_material": "#minecraft:planks"` brings it back
- On 1.21.1, `armor_layers` takes the texture's bare name (`minecraft:diamond`) or its path from either Minecraft version, as on 1.21.11

## 🐛 Fixes

- `fire_resistant` did nothing on a `tool_set` or a `weapon_set`. Their items now survive fire and lava, as armor sets and single items already did
- On Fabric, a hopper against one half of a double chest put items where the screen never showed them, and took nothing out from below. Hoppers, and mods that read inventories, now reach the whole chest from either half
- A comparator against one half of a double chest did not update when the contents changed
- On a dedicated server, the title of a container's screen was always in English. It now follows each player's language

---

<details>
<summary><b>🇪🇸 Leer en español</b></summary>

## ✨ Funciones

- **Minecraft 1.21.11.** Custom Gear está ahora también para la 1.21.11, en NeoForge y Fabric, y los mismos packs de contenido funcionan en las dos versiones. La única diferencia son los accesorios: el mod Accessories no existe para la 1.21.11, así que allí los espacios vienen de Curios (NeoForge) o de Trinkets Updated (Fabric). Ver [Migración](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.11/docs/es/migration.md)
- **Reparar el equipo con un material.** `repair_material` en cualquier armadura, herramienta, arma o escudo indica qué lo repara en un yunque: un ítem (`"minecraft:diamond"`) o un tag (`"#c:gems/ruby"`). Cada uno devuelve una cuarta parte de la durabilidad, como en vanilla, y `/customgear reload` aplica los cambios. Sin él, como antes, solo se pueden combinar dos ítems iguales. Ver [Campos comunes](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.11/docs/es/common-fields.md)

## 🔧 Cambios

- **Fabric API viene dentro del jar de Fabric.** Ya no hace falta instalar ni actualizar Fabric API para Custom Gear. Si tu modpack ya tiene Fabric API, se usa la copia más nueva de las dos, así que nada cambia en los packs que la tienen al día
- El tooltip de contenido abrevia las cantidades desde 1000: 3456 sale como `3.4k` en vez de pisar el ítem de al lado
- `/customgear reload` avisa ahora cuando el icono o el nombre cambiado de un espacio de accesorio necesita F3+T para verse
- En la 1.21.1, los tablones ya no reparan los escudos del mod: vanilla deja reparar con ellos cualquier escudo, y los docs nunca lo dijeron. `"repair_material": "#minecraft:planks"` lo recupera
- En la 1.21.1, `armor_layers` acepta el nombre de la textura a secas (`minecraft:diamond`) o su ruta de cualquiera de las dos versiones de Minecraft, como en la 1.21.11

## 🐛 Correcciones

- `fire_resistant` no hacía nada en un `tool_set` ni en un `weapon_set`. Sus ítems sobreviven ahora al fuego y a la lava, como ya hacían los conjuntos de armadura y los ítems sueltos
- En Fabric, una tolva contra una mitad de un cofre doble metía los ítems donde la pantalla nunca los enseñaba, y por debajo no sacaba nada. Las tolvas, y los mods que leen inventarios, llegan ahora al cofre entero desde cualquiera de las dos mitades
- Un comparador contra una mitad de un cofre doble no se actualizaba al cambiar el contenido
- En un servidor dedicado, el título de la pantalla de un contenedor salía siempre en inglés. Ahora sigue el idioma de cada jugador

</details>
