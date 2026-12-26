# Primeros pasos

## Instalación

1. Instala [NeoForge](https://neoforged.net/) o [Fabric](https://fabricmc.net/) para Minecraft 1.21.11 (Fabric API viene dentro del jar del mod)
2. Coloca el jar de tu loader, `customgear-neoforge-1.x.x+mc1.21.11.jar` o `customgear-fabric-1.x.x+mc1.21.11.jar`, en tu carpeta `mods/`
3. Lanza el juego una vez para que se genere la carpeta `customgear/` dentro de `.minecraft/`
4. Agrega tus archivos JSON en `.minecraft/customgear/` — o coloca un `.zip` de contenido en `.minecraft/customgear/packs/` (ver [Packs de contenido](content-packs.md))
5. Reinicia el juego

> **Nota de sintaxis JSON:** El JSON estándar no permite comas al final del último elemento. Una coma sobrante al final de un objeto o lista hará que el archivo sea ignorado silenciosamente al cargar.

## Estructura de archivos JSON

Todos los archivos JSON van dentro de `.minecraft/customgear/`. Cada archivo define un ítem, set, bloque o fluido. Los archivos pueden organizarse en cualquier estructura de subcarpetas.

El contenido también puede empaquetarse como archivos `.zip` dentro de `packs/` — ver [Packs de contenido](content-packs.md).

Puedes escribirlos a mano o con el [editor de JSON](https://arrivedbog593.github.io/CustomGear/), una página web con un formulario para cada tipo de abajo. También abre archivos que ya tengas y señala los errores.

### Tipos soportados

| Tipo         | Descripción                                                      |
|--------------|------------------------------------------------------------------|
| `armor_set`  | Set de armadura completo (casco, pechera, pantalones, botas)     |
| `tool_set`   | Set de herramientas completo (pico, hacha, pala, azadón)         |
| `weapon_set` | Set de armas completo (espada, arco, ballesta, escudo)           |
| `sword`      | Espada individual                                                |
| `bow`        | Arco individual                                                  |
| `crossbow`   | Ballesta individual                                              |
| `shield`     | Escudo individual                                                |
| `pickaxe`    | Pico individual                                                  |
| `axe`        | Hacha individual                                                 |
| `shovel`     | Pala individual                                                  |
| `hoe`        | Azadón individual                                                |
| `food`       | Ítem comestible                                                  |
| `item`       | Ítem simple, o un amuleto con efectos — ver [Ítems y accesorios](items.md) |
| `block`      | Bloque con texturas por cara opcionales y colocación direccional |
| `fluid`      | Fluido con cubeta                                                |
| `container`    | Barril, cofre, shulker o mochila — ver [Contenedores](containers.md) |
| `tag_patch`    | Añade o quita entradas de cualquier etiqueta — ver [Etiquetas](tags.md) |
| `recipe_patch` | Añade recetas para máquinas de otros mods o quita recetas existentes — ver [Recetas](recipes.md) |
