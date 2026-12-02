# Drops de mobs

Los ítems y la comida pueden caer de los mobs al morir mediante el objeto
`mob_drops`, o una lista de ellos (ver [Varias tablas de drops](#varias-tablas-de-drops)):

```json
{
  "mob_drops": {
    "chance": 0.10,
    "min": 1,
    "max": 3,
    "requires_player_kill": true,
    "looting_mode": "count",
    "entities": ["all"]
  }
}
```

| Campo                  | Tipo    | Por defecto | Descripción                                                                                                                                                                                                                       |
|------------------------|---------|-------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `chance`               | Double  | 0.05        | Probabilidad de drop por muerte (0.0 = 0%, 1.0 = 100%)                                                                                                                                                                            |
| `min` / `max`          | Int     | 1 / 1       | Rango de cantidad soltada                                                                                                                                                                                                         |
| `requires_player_kill` | Boolean | `false`     | Requiere daño reciente de un jugador — no el golpe final. Ponlo en `true` para una economía, o una granja de daño por caída puede imprimir moneda                                                                                 |
| `looting_mode`         | String  | `"count"`   | Cómo afecta el Saqueo a este drop: `"count"`, `"chance"` o `"none"`. Ver abajo                                                                                                                                                    |
| `looting_chance_bonus` | Double  | 0.01        | Probabilidad que suma cada nivel de Saqueo, solo en modo `"chance"`                                                                                                                                                               |
| `entities`             | Lista   | —           | **Obligatorio.** `["all"]` = todos los mobs (vanilla y de mods); IDs exactos (`"minecraft:zombie"`); tags de entidad (`"#minecraft:undead"`); comodines de mod (`"mekanism:*"`). Omitido = drop desactivado (con aviso en el log). Ver [Entidades](entities.md) |

> 💥 **`requires_player_kill` vale `false` por defecto.** Decláralo
> explícitamente si llevas una economía de ítems — el parser avisa por cada ítem
> que lo deje sin declarar.

Los drops siguen las reglas de botín de vanilla: una **cría de animal no suelta
nada** (un ternero o un cerdito), mientras que los monstruos sueltan a cualquier
edad, zombis bebé incluidos. Con la regla de juego `doMobLoot` desactivada, no
cae nada.

**Modos de saqueo.** Vanilla usa dos mecanismos separados y nunca ambos a la
vez, así que eliges uno:

| Modo       | Efecto                                                                                                     | Equivalente en vanilla         |
|------------|------------------------------------------------------------------------------------------------------------|--------------------------------|
| `"count"`  | Suma 0..nivel a la cantidad tirada. Se aplica antes del descarte por cero y **no** se recorta contra `max` | Carne podrida, cuerda, pólvora |
| `"chance"` | Sube la probabilidad de drop, dejando la cantidad intacta                                                  | Cabezas de esqueleto wither    |
| `"none"`   | El Saqueo no hace nada                                                                                     | —                              |

El Saqueo se lee de la mano principal del matador, así que un mob al que
dañaste, pero no remataste no da bonus.

> Con el modo `"chance"` y `max: 0` nunca puede caer nada: subir la
> probabilidad sigue llevando a una tirada de cero. Usa `"count"` si quieres
> que el Saqueo cree ítems desde una base de cero.

`min` puede ser `0`, igual que los drops de vanilla como la carne podrida
(0-2). Recuerda que se compone con `chance`: un 25% de probabilidad de 0-2
suelta algo aproximadamente el 17% de las veces.

## Varias tablas de drops

`mob_drops` puede ser una lista, cada entrada con sus propios mobs y valores.
Úsala cuando un grupo de mobs deba soltar el ítem de forma distinta a otro:

```json
"mob_drops": [
  { "entities": ["#minecraft:undead"],         "chance": 0.5, "min": 1, "max": 2, "looting_mode": "count" },
  { "entities": ["minecraft:zombie_villager"], "chance": 0.1, "min": 1, "max": 1, "looting_mode": "chance" }
]
```

**Especificidad, no orden**, como en las [resistencias de daño](damage-resistances.md):
cuando un mob encaja en varias entradas, gana la que lo nombra de forma más
concreta, aunque sus valores sean menores, y las demás no tiran para él. De más
concreto a más general:

| Nivel | En `entities`                 | Encaja con             |
|-------|-------------------------------|------------------------|
| 1     | `"minecraft:zombie_villager"` | solo ese mob           |
| 2     | `"#minecraft:undead"`         | los mobs del tag       |
| 3     | `"mekanism:*"`                | todos los mobs del mod |
| 4     | `"all"`                       | cualquier mob          |

Con el ejemplo de arriba, en cualquier orden:

| Mob                | Entrada que gana        | Drop                     |
|--------------------|-------------------------|--------------------------|
| Aldeano zombi      | su id exacto (nivel 1)  | 10%, 1, Saqueo: chance   |
| Zombi, esqueleto   | el tag undead (nivel 2) | 50%, 1-2, Saqueo: count  |
| Vaca               | ninguna                 | nada                     |

Si un mob encaja en dos entradas del mismo nivel (dos tags que lo comparten,
como `#minecraft:undead` y `#minecraft:zombies`), gana la primera de la lista.
El parser avisa cuando el mismo id, tag o comodín aparece en dos entradas; no
puede ver solapes entre tags distintos, que solo se llenan al cargar el mundo.

Las condiciones de la entrada ganadora se siguen aplicando: si requiere que mate
un jugador y no fue así, no cae nada, aunque una entrada más general no lo
hubiera requerido.

Los jugadores, armor stands, barcos y vagonetas nunca sueltan ítems. Los cambios aplican en vivo con `/customgear reload` — puedes ajustar la economía de tu servidor sin reiniciar.

Los ítems con `mob_drops` muestran una sección **"Soltado por:"** en su tooltip (manteniendo Shift): cada mob de origen con la cantidad que da un drop y su probabilidad, como `Vaca 0-1 (25%)`, más una nota cuando el Saqueo aumenta alguna de las dos. Cada entrada de una
lista se muestra con sus propios valores, y los tags se leen por su nombre
("No-muertos" para `#minecraft:undead`).
