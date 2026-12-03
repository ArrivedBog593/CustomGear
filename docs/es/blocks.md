# Bloques

## Bloque — Ejemplo Simple

```json
{
  "id": "mi_mineral",
  "type": "block",
  "names": {
    "en_us": "My Ore",
    "es_mx": "Mi Mineral"
  },
  "light_level": 3,
  "destroy_time": 3.0,
  "explosion_resistance": 3.0,
  "map_color": "deepslate",
  "required_tool": "pickaxe",
  "harvest_level": 2,
  "sound": "stone",
  "texture": {
    "refs": {
      "block": "minecraft:block/diamond_ore"
    }
  }
}
```

## Bloque con Texturas por Cara — Ejemplo

```json
{
  "id": "multi_mineral",
  "type": "block",
  "names": {
    "en_us": "Multi Ore",
    "es_mx": "Mineral Multi"
  },
  "texture": {
    "faces": {
      "top":    "minecraft:block/coal_ore",
      "bottom": "minecraft:block/iron_ore",
      "north":  "minecraft:block/gold_ore",
      "south":  "minecraft:block/redstone_ore",
      "east":   "minecraft:block/emerald_ore",
      "west":   "minecraft:block/diamond_ore"
    }
  }
}
```

Usa `"side"` como atajo para aplicar la misma textura a las 4 caras horizontales.

## Bloque Direccional — Ejemplo

```json
{
  "id": "bloque_direccional",
  "type": "block",
  "directional": true,
  "names": {
    "en_us": "My Machine",
    "es_mx": "Mi Máquina"
  },
  "texture": {
    "faces": {
      "top":    "minecraft:block/stone",
      "bottom": "minecraft:block/stone",
      "side":   "minecraft:block/stone",
      "north":  "minecraft:block/furnace_front_on"
    }
  }
}
```

La cara `"north"` es la cara frontal — apunta hacia el jugador al colocar el bloque.

## Partículas al romper

Los trocitos en los que se rompe un bloque, y el polvo que levanta algo al
caminar o caer sobre él, salen de una sola textura. Si no se le indica, el
bloque elige una de las suyas:

| Bloque                 | Partícula                                                              |
|------------------------|------------------------------------------------------------------------|
| Una textura (`all`)    | Esa textura                                                            |
| Por caras              | La cara `north`: el frente de un bloque direccional, como un horno    |
| Barril                 | Su `side`                                                              |
| Cofre, shulker         | Un trozo de su propia textura (ver [Contenedores](containers.md))      |

Cuando ese trozo no es el adecuado, por ejemplo una máquina cuyo frente es una
pantalla, indícalo con `particle` en `refs`. Admite lo mismo que una cara: una
referencia o un PNG propio.

```json
{
  "texture": {
    "refs": {
      "side":     "minecraft:block/smooth_stone",
      "north":    "textures/pantalla_maquina.png",
      "particle": "minecraft:block/smooth_stone"
    }
  }
}
```

`particle` nunca es una cara, así que funciona con cualquiera de las formas de
arriba, y por sí sola no convierte un bloque de una textura en uno por caras.

## Falling Block — Example

```json
{
  "id": "mi_bloque_con_caida",
  "type": "block",
  "gravity": true,
  "names": {
    "en_us": "My Falling Block",
    "es_mx": "Mi Bloque con Caída"
  },
  "sound": "sand",
  "destroy_time": 0.5,
  "explosion_resistance": 0.5,
  "texture": {
    "refs": { "block": "minecraft:block/sand" }
  }
}
```

## Campos de Bloques

| Campo                  | Tipo    | Por defecto | Descripción                                                                                                                                                                                                                       |
|------------------------|---------|-------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `light_level`          | Int     | 0           | Luz emitida por el bloque (0–15)                                                                                                                                                                                                  |
| `destroy_time`         | Float   | 3.0         | Dureza, como la cuenta vanilla (no son segundos). Piedra=1.5, obsidiana=50, bedrock=-1 (irrompible). Ver [Referencia vanilla](#referencia-vanilla) |
| `explosion_resistance` | Float   | 3.0         | Resistencia a explosiones. Piedra=6.0, Obsidiana=1200.0                                                                                                                                                                           |
| `sound`                | String  | `stone`     | Sonido al colocar/romper/caminar. Ver [Tipos de sonido de bloque](block-sounds.md) para todos los valores disponibles. Por defecto: `stone`                                                                                       |
| `map_color`            | String  | `stone`     | Color del mapa para el bloque. Ver [Colores de mapa](map-colors.md) para todos los valores disponibles. Por defecto: `stone`                                                                                                      |
| `required_tool`        | String  | `none`      | Herramienta que mina el bloque eficientemente: `pickaxe`, `axe`, `shovel`, `hoe`, `sword` o `none`. Solo otorga velocidad de minado — usa `harvest_level` para condicionar los drops                                              |
| `harvest_level`        | Int     | 0           | Nivel de herramienta que condiciona los drops: 0=sin requisito (dropea con cualquier cosa), 1=piedra, 2=hierro, 3=diamante, 4=netherite. El nivel 4 usa el requisito de diamante (vanilla no tiene tag de netherite para bloques) |
| `directional`          | Boolean | false       | Si es true, rota para apuntar al jugador al colocarse. Requiere `texture.faces.north` definido                                                                                                                                    |
| `gravity`              | Boolean | false       | Si es true, cae cuando no tiene soporte, como la arena. No compatible con `directional`                                                                                                                                           |
| `texture.refs.block`   | String  | —           | (Bloques simples) Resource location aplicada a las 6 caras                                                                                                                                                                        |
| `texture.faces`        | Objeto  | —           | Textura por cara. Claves: `top`, `bottom`, `north`, `south`, `east`, `west`, `side`                                                                                                                                               |
| `texture.faces.side`   | String  | —           | Atajo: aplica a `north`, `south`, `east`, `west` si no están definidas individualmente                                                                                                                                            |
| `texture.refs.particle` | String | —           | La textura en la que se rompe el bloque. Ver [Partículas al romper](#partículas-al-romper)                                                                                                                                        |

> Con `harvest_level` ≥ 1, el bloque se comporta como las menas de vanilla: la herramienta equivocada o de nivel menor es lenta Y no suelta nada. Con nivel 0 (u omitido), `required_tool` solo da velocidad de minado — el bloque se obtiene con cualquier cosa, como la arena. Funciona con herramientas de otros mods que sigan los niveles de vanilla. Nota: cambiar `harvest_level` entre 0 y ≥1 requiere reiniciar (el requisito de drops se fija al arrancar); ajustarlo entre 1–4, o cambiar `required_tool`, aplica con `/customgear reload`.

## Referencia vanilla

Valores de Minecraft 1.21.1, para comparar los tuyos.

**Cuánto tarda en romperse un bloque.** Con la herramienta correcta, unos
`destroy_time × 1.5 / mining_speed` segundos: la obsidiana (50) con un pico de
diamante (8.0) tarda 50 × 1.5 / 8 ≈ 9.4 s. A mano, `destroy_time × 1.5` si el
bloque se suelta sin herramienta, y `destroy_time × 5` si la necesita. Eficiencia
y Prisa lo aceleran; picar bajo el agua o en el aire lo ralentiza.

| Bloque                  | `destroy_time` | `explosion_resistance` | Herramienta | Para soltarse       |
|-------------------------|----------------|------------------------|-------------|---------------------|
| Hojas                   | 0.2            | 0.2                    | azada       | —                   |
| Cristal                 | 0.3            | 0.3                    | —           | Toque de seda       |
| Netherrack              | 0.4            | 0.4                    | pico        | cualquier pico      |
| Tierra, arena           | 0.5            | 0.5                    | pala        | —                   |
| Grava, bloque de césped | 0.6            | 0.6                    | pala        | —                   |
| Lana                    | 0.8            | 0.8                    | tijeras     | —                   |
| Piedra                  | 1.5            | 6.0                    | pico        | cualquier pico      |
| Roca                    | 2.0            | 6.0                    | pico        | cualquier pico      |
| Tronco de roble         | 2.0            | 2.0                    | hacha       | —                   |
| Tablones de roble       | 2.0            | 3.0                    | hacha       | —                   |
| Caja de shulker         | 2.0            | 2.0                    | pico        | —                   |
| Cofre, barril           | 2.5            | 2.5                    | hacha       | —                   |
| Mesa de crafteo         | 2.5            | 2.5                    | hacha       | —                   |
| Mena de carbón          | 3.0            | 3.0                    | pico        | cualquier pico      |
| Mena de hierro          | 3.0            | 3.0                    | pico        | pico de piedra      |
| Mena de diamante        | 3.0            | 3.0                    | pico        | pico de hierro      |
| Pizarra profunda        | 3.0            | 6.0                    | pico        | cualquier pico      |
| Horno                   | 3.5            | 3.5                    | pico        | cualquier pico      |
| Menas de pizarra        | 4.5            | 3.0                    | pico        | como la mena normal |
| Bloque de hierro        | 5.0            | 6.0                    | pico        | pico de piedra      |
| Bloque de diamante      | 5.0            | 6.0                    | pico        | pico de hierro      |
| Cofre de ender          | 22.5           | 600                    | pico        | cualquier pico      |
| Escombros ancestrales   | 30             | 1200                   | pico        | pico de diamante    |
| Obsidiana               | 50             | 1200                   | pico        | pico de diamante    |
| Bloque de netherita     | 50             | 1200                   | pico        | pico de diamante    |
| Bedrock                 | -1             | 3600000                | —           | irrompible          |

"Cualquier pico" no tiene equivalente en `harvest_level`: el nivel 0 se suelta con
cualquier cosa, incluso a mano. Para los demás, piedra = 1, hierro = 2,
diamante = 3.

| Fuente de luz                           | `light_level` |
|-----------------------------------------|---------------|
| Piedra luminosa, linterna de mar, farol | 15            |
| Antorcha, vara del End                  | 14            |
| Antorcha y farol de almas               | 10            |
| Antorcha de redstone, liquen luminoso   | 7             |
| Racimo de amatista                      | 5             |
| Bloque de magma                         | 3             |
| Soporte para pociones                   | 1             |
