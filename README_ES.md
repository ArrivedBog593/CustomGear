# Custom Gear

**Custom Gear** es un mod basado en datos para NeoForge y Fabric, Minecraft 26.1.2, que permite a administradores de servidores, creadores de modpacks y jugadores agregar sets de armadura, armas, herramientas, comida, ítems, bloques, fluidos y almacenamiento completamente personalizados — todo mediante simples archivos JSON. No se requiere programar.

[**Documentación**](docs/es/index.md) · [**Editor de JSON**](https://arrivedbog593.github.io/CustomGear/) · [Pack de ejemplo](https://github.com/ArrivedBog593/CustomGear/blob/HEAD/testpack/storm/README_ES.md) · [English](README.md)

[<img src="https://i.ytimg.com/vi/vDzWUrRqjDY/maxresdefault.jpg" alt="Ver el vídeo de Custom Gear" width="480">](https://youtu.be/vDzWUrRqjDY)

---

## Instalación

1. Instala [NeoForge](https://neoforged.net/) o [Fabric](https://fabricmc.net/) para Minecraft 26.1.2 (Fabric API viene dentro del jar del mod)
2. Coloca el jar de tu loader en tu carpeta `mods/`: `customgear-neoforge-1.x.x+mc26.1.2.jar` o `customgear-fabric-1.x.x+mc26.1.2.jar`
3. Lanza el juego una vez para que se genere la carpeta `customgear/` dentro de `.minecraft/`
4. Agrega tus archivos JSON en `.minecraft/customgear/`, o coloca un `.zip` de contenido en `.minecraft/customgear/packs/`
5. Reinicia

El [editor de JSON](https://arrivedbog593.github.io/CustomGear/) crea y edita estos archivos con formularios, en tu navegador.

## Un ítem completo

```json
{
  "id": "magic_apple",
  "type": "food",
  "names": { "en_us": "Magic Apple", "es_mx": "Manzana Mágica" },
  "nutrition": 4,
  "saturation": 1.2,
  "always_edible": true,
  "mob_drops": {
    "entities": ["#minecraft:undead"],
    "chance": 0.15,
    "min": 1,
    "max": 2
  },
  "on_eat_effects": [
    { "effect": "minecraft:regeneration", "amplifier": 1, "duration": 10 }
  ],
  "texture": {
    "refs": { "item": "minecraft:item/golden_apple" }
  },
  "recipe": {
    "type": "shaped",
    "pattern": ["GGG", "GAG", "GGG"],
    "key": { "G": "minecraft:gold_block", "A": "minecraft:apple" }
  }
}
```

Ese es el archivo entero. Los no muertos ya lo sueltan, es fabricable, y JEI lo conoce.

## Documentación

|                                                                                                                           |                                                         |
|---------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------|
| [Primeros pasos](docs/es/getting-started.md)                                                                              | Instalación, dónde van los archivos, tipos de contenido |
| [Campos comunes](docs/es/common-fields.md)                                                                                | Campos compartidos, objeto de efecto, patrones de ID    |
| [Sets de armadura](docs/es/armor-sets.md) · [Armas](docs/es/weapons.md) · [Herramientas](docs/es/tools.md)                | Equipamiento                                            |
| [Comida](docs/es/food.md) · [Bloques](docs/es/blocks.md) · [Fluidos](docs/es/fluids.md) · [Contenedores](docs/es/containers.md) | Todo lo demás                                     |
| [Texturas y modelos](docs/es/textures-and-models.md)                                                                      | Valores de textura, capas de armadura, GeckoLib         |
| [Recetas](docs/es/recipes.md) · [Ejemplos de recetas](docs/es/recipe-examples.md) · [Tags](docs/es/tags.md)               | Crafteo e interoperabilidad                             |
| [Drops de mobs](docs/es/mob-drops.md) · [Resistencias de daño](docs/es/damage-resistances.md)                             | Sistemas de gameplay                                    |
| [Packs de contenido](docs/es/content-packs.md) · [Multijugador](docs/es/multiplayer.md) · [Comandos](docs/es/commands.md) | Servidores                                              |
| [Migración](docs/es/migration.md)                                                                                         | Cambios incompatibles, versión por versión              |

**Listas de referencia** — [Tipos de sonido de bloque](docs/es/block-sounds.md) · [Colores de mapa](docs/es/map-colors.md) · [Tipos de daño](docs/es/damage-types.md)

## Compatibilidad

- Minecraft 26.1.2 · NeoForge 26.1.2.71+, o Fabric (Fabric API incluida)
- **JEI** — opcional, recomendado. Las recetas son completamente visibles
- **GeckoLib** — opcional, requerido solo para modelos de armadura en 3D
- **Curios** (NeoForge), **Trinkets** o **Curios Fabric** (Fabric) — opcional, para los espacios de accesorio: amuletos, anillos, mochilas puestas
- Referencia modelos, usa ingredientes y etiqueta contenido de cualquier mod instalado
- Los encantamientos de otros mods funcionan automáticamente en ítems encantables
- El servidor y los clientes deben usar la misma versión del mod, el mismo loader y archivos coincidentes (verificado al conectar)

## Compilar

El código está en `common/`, compartido por los dos loaders; `neoforge/` y `fabric/` solo lo conectan con cada loader.

- `./gradlew build` genera los dos jars en `neoforge/build/libs` y `fabric/build/libs`
- El IDE tiene configuraciones de ejecución para cada loader (NeoForge Client, Fabric Client, …)
- `./gradlew installTestPack` instala [`testpack/`](testpack/README.md), un ejemplo de cada función, en el cliente y el servidor de ambos loaders
- `java tools/CheckDocsParity.java` comprueba que la documentación en inglés y en español siga coincidiendo

## Licencia

Todos los derechos reservados — ver [LICENSE](LICENSE) para más detalles.
