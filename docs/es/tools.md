# Herramientas

## Set de Herramientas — Ejemplo completo

> **Nota:** `tool_set` solo soporta `pickaxe`, `axe`, `shovel` y `hoe`. Para agregar una espada junto a las herramientas, usa un archivo separado de tipo `weapon_set` o `sword`.

```json
{
  "id": "mis_herramientas",
  "type": "tool_set",
  "tool_names": {
    "en_us": {
      "pickaxe": "My Pickaxe",
      "axe":     "My Axe",
      "shovel":  "My Shovel",
      "hoe":     "My Hoe"
    },
    "es_mx": {
      "pickaxe": "Mi Pico",
      "axe":     "Mi Hacha",
      "shovel":  "Mi Pala",
      "hoe":     "Mi Azada"
    }
  },
  "tools": {
    "pickaxe": {
      "durability": 8000,
      "attack_damage": 5.0,
      "attack_speed": 1.2,
      "mining_speed": 20.0,
      "harvest_level": 4,
      "held_effects": [ { "effect": "minecraft:haste", "amplifier": 1 } ]
    },
    "axe": {
      "durability": 7000,
      "attack_damage": 8.0,
      "attack_speed": 0.9,
      "mining_speed": 15.0,
      "harvest_level": 4
    },
    "shovel": {
      "durability": 6000,
      "attack_damage": 4.0,
      "attack_speed": 1.0,
      "mining_speed": 18.0,
      "harvest_level": 4
    },
    "hoe": {
      "durability": 5000,
      "attack_damage": 3.0,
      "attack_speed": 1.0,
      "mining_speed": 16.0,
      "harvest_level": 4,
      "till_radius": 3
    }
  },
  "enchantable": true,
  "enchantability": 22,
  "texture": {
    "refs": {
      "pickaxe": "minecraft:item/netherite_pickaxe",
      "axe":     "minecraft:item/netherite_axe",
      "shovel":  "minecraft:item/netherite_shovel",
      "hoe":     "minecraft:item/netherite_hoe"
    }
  },
  "recipes": {
    "pickaxe": { "type": "smithing_transform", "template": "minecraft:netherite_upgrade_smithing_template", "base": "mimod:mi_pico_diamante",  "addition": "minecraft:netherite_ingot" },
    "axe":     { "type": "smithing_transform", "template": "minecraft:netherite_upgrade_smithing_template", "base": "mimod:mi_hacha_diamante", "addition": "minecraft:netherite_ingot" },
    "shovel":  { "type": "smithing_transform", "template": "minecraft:netherite_upgrade_smithing_template", "base": "mimod:mi_pala_diamante",  "addition": "minecraft:netherite_ingot" },
    "hoe":     { "type": "smithing_transform", "template": "minecraft:netherite_upgrade_smithing_template", "base": "mimod:mi_azadon_diamante","addition": "minecraft:netherite_ingot" }
  }
}
```

## Campos de herramientas

| Campo                       | Tipo  | Descripción                                                                                                       |
|-----------------------------|-------|-------------------------------------------------------------------------------------------------------------------|
| `tools`                     | Map   | Define cada herramienta. Claves: `pickaxe`, `axe`, `shovel`, `hoe`                                                |
| `tools.durability`          | Int   | Durabilidad de esta herramienta                                                                                   |
| `tools.attack_damage`       | Float | Daño de ataque base                                                                                               |
| `tools.attack_damage_bonus` | Float | Daño adicional sumado a `attack_damage`                                                                           |
| `tools.attack_speed`        | Float | Velocidad de ataque. Espada=1.6, Hacha=0.9, Pala=1.0                                                              |
| `tools.damage_multiplier`   | Float | Multiplica `attack_damage`; `attack_damage_bonus` se suma después. Por defecto: 1.0                               |
| `tools.mining_speed`        | Float | Velocidad de minado. Netherite=9.0, Diamante=8.0, Hierro=6.0                                                      |
| `tools.harvest_level`       | Int   | 0=Madera, 1=Piedra, 2=Hierro, 3=Diamante, 4=Netherite                                                             |
| `tools.held_effects`        | List  | Efectos aplicados al sostener esta herramienta en la mano                                                         |
| `tools.till_radius`         | Int   | (Solo azadón) Radio de bloques a arar alrededor del objetivo. 0 = sin arado en área                               |
| `tool_names`                | Map   | Nombre completo de cada herramienta por idioma. Cada idioma define todas las herramientas de forma independiente. |

## Referencia vanilla

Valores de Minecraft 1.21.1, para comparar los tuyos.

### Por material

| Material  | `mining_speed` | `durability` | `enchantability` | `harvest_level` |
|-----------|----------------|--------------|------------------|-----------------|
| Madera    | 2.0            | 59           | 15               | 0               |
| Piedra    | 4.0            | 131          | 5                | 1               |
| Hierro    | 6.0            | 250          | 14               | 2               |
| Oro       | 12.0           | 32           | 22               | 0               |
| Diamante  | 8.0            | 1561         | 10               | 3               |
| Netherita | 9.0            | 2031         | 15               | 4               |

El oro es el más rápido, pero solo pica lo mismo que la madera. Para ver qué
significa una velocidad con un bloque concreto, mira la fórmula del tiempo de
rotura en [Bloques](blocks.md#referencia-vanilla).

### Daño y velocidad de ataque

Daño y velocidad tal como los muestra el tooltip, que es lo que reciben
`attack_damage` y `attack_speed` (con `attack_damage_bonus` 0).

| Material  | Pico      | Hacha     | Pala      | Azada   |
|-----------|-----------|-----------|-----------|---------|
| Madera    | 2 / 1.2   | 7 / 0.8   | 2.5 / 1.0 | 1 / 1.0 |
| Piedra    | 3 / 1.2   | 9 / 0.8   | 3.5 / 1.0 | 1 / 2.0 |
| Hierro    | 4 / 1.2   | 9 / 0.9   | 4.5 / 1.0 | 1 / 3.0 |
| Oro       | 2 / 1.2   | 7 / 1.0   | 2.5 / 1.0 | 1 / 1.0 |
| Diamante  | 5 / 1.2   | 9 / 1.0   | 5.5 / 1.0 | 1 / 4.0 |
| Netherita | 6 / 1.2   | 10 / 1.0  | 6.5 / 1.0 | 1 / 4.0 |

Cada celda es `attack_damage / attack_speed`.
