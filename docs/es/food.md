# Comida

## Ítem Comestible — Ejemplo completo

```json
{
  "id": "magic_apple",
  "type": "food",
  "names": {
    "en_us": "Magic Apple",
    "es_mx": "Manzana Mágica"
  },
  "nutrition": 4,
  "saturation": 1.2,
  "always_edible": true,
  "fire_resistant": true,
  "mob_drops": {
    "entities": ["minecraft:zombie", "#minecraft:undead"],
    "chance": 0.15,
    "min": 1,
    "max": 2
  },
  "on_eat_effects": [
    { "effect": "minecraft:regeneration",    "amplifier": 1, "duration": 10,  "probability": 1.0 },
    { "effect": "minecraft:absorption",      "amplifier": 0, "duration": 120, "probability": 1.0 },
    { "effect": "minecraft:fire_resistance", "amplifier": 0, "duration": 30,  "probability": 1.0 },
    { "effect": "minecraft:resistance",      "amplifier": 0, "duration": 300, "probability": 1.0 }
  ],
  "texture": {
    "refs": { "item": "minecraft:item/golden_apple" }
  },
  "recipe": {
    "type": "shaped",
    "pattern": ["GGG","GAG","GGG"],
    "key": { "G": "minecraft:gold_block", "A": "minecraft:apple" }
  }
}
```

Este objeto sobrevive al fuego y la lava cuando se deja caer, y los zombis y otros no muertos tienen un 
15% de probabilidad de soltar 1-2 de ellos al morir.

También se soporta comida instantánea (`eat_duration: 0`) y comida lenta (`eat_duration: 10` = 10 segundos).

## Campos de comida

| Campo                          | Tipo    | Por defecto | Descripción                                                                               |
|--------------------------------|---------|-------------|-------------------------------------------------------------------------------------------|
| `nutrition`                    | Int     | 0           | Puntos de hambre restaurados. Pan=5, Carne cocida=8, Manzana de oro=4                     |
| `saturation`                   | Float   | 0.6         | Modificador de saturación. Pan=0.6, Carne=0.8, Manzana de oro=1.2                         |
| `always_edible`                | Boolean | false       | Se puede comer aunque la barra de hambre esté llena                                       |
| `max_stack_size`               | Int     | 64          | Cuántos caben en un stack, de 1 a 99. 1 por defecto en comida con espacios de accesorio o efectos al llevarla. Ver [Ítems y accesorios](items.md#tamaño-del-stack) |
| `fast_food`                    | Boolean | false       | Se consume más rápido como el alga seca (0.8 s)                                        |
| `eat_duration`                 | Float   | -1          | Tiempo de consumo en segundos. 0=instantáneo, 1.6=velocidad vanilla normal, 10=muy lento. |
| `on_eat_effects`               | List    | —           | Efectos aplicados al consumir                                                             |
| `on_eat_effects[].effect`      | String  | —           | ID del efecto, ej. `"minecraft:regeneration"`                                             |
| `on_eat_effects[].amplifier`   | Int     | 0           | Nivel del efecto menos 1, 0-255. 0=Nivel I, 1=Nivel II                                           |
| `on_eat_effects[].duration`    | Float   | 5           | Duración en segundos                                                                      |
| `on_eat_effects[].probability` | Float   | 1.0         | Probabilidad de aplicarse (0.0–1.0)                                                       |

## Referencia vanilla

Valores de Minecraft 1.21.1, para comparar los tuyos. Una comida restaura
`nutrition` puntos de hambre y `nutrition × saturation × 2` de saturación, así que
el pan da 5 de hambre y 6 de saturación. La comida normal tarda 1.6 s en
comerse; las algas secas, la rápida, 0.8 s.

| Comida                                 | `nutrition` | `saturation` |
|----------------------------------------|-------------|--------------|
| Algas secas                            | 1           | 0.3          |
| Galleta                                | 2           | 0.1          |
| Bayas dulces                           | 2           | 0.1          |
| Rodaja de sandía                       | 2           | 0.3          |
| Zanahoria                              | 3           | 0.6          |
| Ternera cruda                          | 3           | 0.3          |
| Manzana                                | 4           | 0.3          |
| Carne podrida                          | 4           | 0.1          |
| Manzana dorada                         | 4           | 1.2          |
| Pan, patata asada, bacalao cocinado    | 5           | 0.6          |
| Pollo cocinado                         | 6           | 0.6          |
| Cordero cocinado, salmón cocinado      | 6           | 0.8          |
| Zanahoria dorada                       | 6           | 1.2          |
| Filete, chuleta de cerdo cocinada      | 8           | 0.8          |
| Tarta de calabaza                      | 8           | 0.3          |

La manzana dorada además es `always_edible`, y da Regeneración II durante 5 s y
Absorción I durante 2 min.
