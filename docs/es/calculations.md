# Cómo se calculan los valores

Qué hace el juego con los números de tus archivos, para que puedas ir al revés:
del resultado que quieres al valor que pones. Las fórmulas son las de Minecraft
1.21.1, más los pocos sitios donde Custom Gear añade las suyas. Para comparar con
valores vanilla, mira las tablas de referencia de [Bloques](blocks.md#referencia-vanilla),
[Herramientas](tools.md#referencia-vanilla), [Armas](weapons.md#referencia-de-daño-de-ataque),
[Sets de armadura](armor-sets.md#referencia-vanilla) y [Comida](food.md#referencia-vanilla).

## Romper un bloque

`destroy_time` es la **dureza**, no segundos. El tiempo depende de lo que lleves
en la mano y de si el bloque se suelta con eso:

```
segundos = destroy_time × 1.5 / velocidad   si el bloque se suelta con lo que usas
segundos = destroy_time × 5   / velocidad   si no se suelta
```

- **velocidad** es 1 a mano o con una herramienta del tipo equivocado. Con el
  tipo que indica el `required_tool` del bloque, es la `mining_speed` de esa
  herramienta, aunque su nivel sea demasiado bajo.
- **Si se suelta** lo decide `harvest_level`. Con 0 el bloque se suelta con
  cualquier cosa, incluida la mano. Con 1 o más solo se suelta con la
  herramienta correcta de nivel suficiente; con cualquier otra cosa se usa la
  fórmula lenta y no suelta nada.

Ejemplo, `destroy_time` 20:

| En la mano                  | `harvest_level` 0, `required_tool` pala | `harvest_level` 2, `required_tool` pico |
|-----------------------------|-----------------------------------------|-----------------------------------------|
| Mano                        | 30 s, se suelta                         | 100 s, no suelta nada                   |
| Herramienta de piedra (4.0) | 7.5 s, se suelta                        | 25 s, no suelta nada (nivel bajo)       |
| Herramienta de hierro (6.0) | 5 s, se suelta                          | 5 s, se suelta                          |
| Herramienta de diamante (8.0) | 3.75 s, se suelta                     | 3.75 s, se suelta                       |

Para apuntar a un tiempo a mano en un bloque que se suelta a mano, usa
`destroy_time = segundos / 1.5`: 20 segundos son 13.3.

Lo que cambia la **velocidad**:

- **Eficiencia** suma nivel² + 1 (Eficiencia V: +26), solo con la herramienta
  correcta.
- **Prisa** la multiplica por 1 + 0.2 × nivel.
- **Fatiga minera** la multiplica por 0.3 por nivel (nivel II: 0.09).
- **Bajo el agua** (sin Afinidad acuática) o **sin pisar el suelo**: × 0.2 cada
  uno.

`destroy_time` 0 se rompe al instante; -1 nunca se rompe.

## Daño cuerpo a cuerpo

Lo que muestra el tooltip, para espadas y herramientas:

```
daño = attack_damage × damage_multiplier + attack_damage_bonus
```

`test_dagger`: 4 × 1.5 + 1 = 7. Encima de eso, al golpear:

- **Filo** suma 1 en nivel I y 0.5 por cada nivel más.
- **Fuerza** suma 3 por nivel; **Debilidad** quita 4.
- Un **golpe crítico** (cayendo, sin esprintar) multiplica el total por 1.5.

## Velocidad de ataque

`attack_speed` son golpes a plena fuerza por segundo. Tras un golpe el arma
necesita `1 / attack_speed` segundos para recargarse: 1.6 (una espada) son
0.625 s, 2.4 son 0.42 s. Golpear antes de que se recargue escala el daño por
`0.2 + 0.8 × p²`, donde `p` es cuánto se recargó: un golpe a media carga hace
el 40 %.

Lo máximo que un arma hace por segundo es `daño × attack_speed`: la daga de
arriba hace 7 × 2.4 = 16.8, una espada de diamante vanilla 7 × 1.6 = 11.2.

## Flechas

Una flecha lleva un daño base, 2.0 en vanilla, y golpea por su velocidad por esa
base, redondeado hacia arriba. Un arco tensado del todo dispara a velocidad 3.0,
así que 3 × 2 = 6. Un disparo tensado del todo es crítico y suma un valor al azar
entre 0 y la mitad de su daño + 1. Una ballesta siempre dispara a plena
potencia, a velocidad 3.15.

Custom Gear reescribe la base de cada flecha que disparan sus arcos y ballestas:

```
base = 2.0 × (arrow_damage / 9) × arrow_damage_multiplier + arrow_damage_bonus
```

Cuando `arrow_damage` es 0 (o no se pone), la parte `arrow_damage / 9` vale 1.
Por tanto:

- **`arrow_damage` no es el daño del golpe.** 9 es el de vanilla; 18 lo duplica.
- **`arrow_damage_bonus` se multiplica por la velocidad de la flecha** como el
  resto de la base: un bonus de 1 suma unos 3 a un disparo de arco completo.

Ejemplo: `arrow_damage` 12 y multiplicador 1.5 dan una base de 2 × 12/9 × 1.5 =
4, y un disparo de arco completo de 3 × 4 = 12.

## Armadura

Cada pieza suma su `defense`, `toughness` y `knockback_resistance` a los totales
de quien la lleva. Un golpe se reduce en este orden:

1. **Resistencias de Custom Gear** (`damage_resistances`, `attacker_resistances`,
   `conditional_resistances`) quitan su porcentaje al daño original. Ver
   [Resistencias de daño](damage-resistances.md).
2. **Armadura**:

   ```
   efectiva = limitar(defense − daño / (2 + toughness / 4), defense / 5, 20)
   daño tras la armadura = daño × (1 − efectiva / 25)
   ```

   Como mucho quita el 80 %. La dureza importa contra golpes fuertes: evita que
   la armadura pierda efecto cuanto mayor es el daño. Un set completo de diamante
   (20 de defensa, 8 de dureza) deja un golpe de 10 en 3.
3. El efecto **Resistencia**: 20 % por nivel.
4. Los encantamientos de **Protección**: 4 % por nivel entre todas las piezas,
   como mucho el 80 %.

La armadura no hace nada contra el daño que la ignora: caídas, ahogarse, hambre,
veneno, magia y similares. Las resistencias del paso 1 sí, si las das para esos
tipos de daño.

`knockback_resistance` se suma entre piezas; 1.0 significa nada de empuje. Un
set de netherita tiene 0.4.

## Durabilidad

- Una **herramienta** pierde 1 por cada bloque que rompe (los que se rompen al
  instante no cuestan) y 2 por golpe si se usa como arma.
- Una **espada** pierde 1 por golpe y 2 por bloque que rompe.
- Una **pieza de armadura** pierde 1 por cada 4 de daño de un golpe que recibió,
  redondeando hacia abajo, pero al menos 1.
- Un **arco** o una **ballesta** pierde 1 por disparo.
- **Irrompibilidad** hace que una herramienta dure unas (nivel + 1) veces más;
  en la armadura ayuda menos.

## Comida

```
hambre restaurada     = nutrition
saturación restaurada = nutrition × saturation × 2   (nunca por encima de tu nivel de hambre)
```

El pan (5, 0.6) da 5 de hambre y 6 de saturación. El hambre y la saturación
llegan como mucho a 20.

Comer tarda `eat_duration` segundos. Sin ponerlo (-1), son 1.6 s, o 0.8 s con
`fast_food`. 0 es instantáneo. Cada uno de los `on_eat_effects` tira su propia
`probability`.

## Fluidos

`spread_distance` es cuántos bloques cubre un fluido en suelo plano en línea
recta, contando su fuente: el agua 8, la lava 4. Cualquier valor de 2 a 32 es
exacto. Expandiéndose en todas direcciones, una fuente llena un rombo de
`2R² + 2R + 1` bloques, donde `R = spread_distance − 1`: 113 con 8, 481 con 16,
1985 con 32. Todos se actualizan mientras fluye, por eso el log avisa pasando
de 16.

Al caer por un desnivel, el fluido recupera todo su alcance desde donde cae.
Quitar la fuente hace que todo el fluido se retire.

`flow_delay` son los segundos entre cada paso hacia fuera. El agua (0.25)
tarda 7 × 0.25 ≈ 1.75 s en llegar a su borde; la lava (1.5), 3 × 1.5 = 4.5 s.
