# Fluidos

## Fluido con Efectos al Contacto — Ejemplo completo

```json
{
  "id": "lago_venenoso",
  "type": "fluid",
  "names": {
    "en_us": "Poison Lake",
    "es_mx": "Lago Venenoso"
  },
  "bucket_names": {
    "en_us": "{fluid_name} Bucket",
    "es_mx": "Cubeta de {fluid_name}"
  },
  "light_level": 3,
  "allow_tint": true,
  "color": "0xFF7FFF3F",
  "flow_delay": 0.5,
  "spread_distance": 6,
  "burns_entities": false,
  "contact_effect_interval": 2.0,
  "contact_effects": [
    { "effect": "minecraft:poison",   "amplifier": 0, "duration": 3 },
    { "effect": "minecraft:slowness", "amplifier": 1, "duration": 3 }
  ]
}
```

Sin `texture`, el fluido usa las texturas del agua, y `color` las tiñe de verde.

## Fluido tipo Lava — Ejemplo completo

```json
{
  "id": "fluido_de_magma",
  "type": "fluid",
  "names": {
    "en_us": "Magma Flow",
    "es_mx": "Flujo de Magma"
  },
  "bucket_names": {
    "en_us": "{fluid_name} Bucket",
    "es_mx": "Cubeta de {fluid_name}"
  },
  "light_level": 15,
  "flow_delay": 1.5,
  "spread_distance": 4,
  "behavior": "lava",
  "burn_duration": 8,
  "contact_effect_interval": 1.0,
  "contact_effects": [
    { "effect": "minecraft:weakness",       "amplifier": 1, "duration": 5 },
    { "effect": "minecraft:mining_fatigue", "amplifier": 0, "duration": 5 }
  ],
  "texture": {
    "refs": {
      "still": "minecraft:block/lava_still",
      "flowing": "minecraft:block/lava_flow"
    }
  }
}
```

> **Las texturas de fluido usan la forma corta** — `minecraft:block/lava_still`,
> no la ruta completa. Un sprite de fluido se cose al atlas de bloques, y así es
> como el atlas lo direcciona.
>
> No declarar ni `still` ni `flowing` convierte al fluido en un reskin del agua,
> que es también lo que le da el tinte azul. Declarar uno y no el otro se
> rechaza: el fluido dibujaría su propia textura estática y la de flujo del agua.
>
> **Tinte.** `color` solo se aplica con `"allow_tint": true`, para que un color
> que quedó de un ejemplo copiado no manche tus propias texturas; el log avisa
> cuando se ignora. El tinte multiplica la textura, no la pinta encima: solo
> puede oscurecer, y el canal que le falta desaparece (amarillo sobre violeta da
> rojo oscuro). Para teñir un fluido a tu gusto, dibuja sus texturas en escala de
> grises, como las del agua.
>
> Sin la clave `bucket`, la cubeta muestra **el propio fluido**: una cubeta vacía
> con este fluido dentro, de su color. En NeoForge es la textura y el tinte del
> fluido, como se dibujan las cubetas de los fluidos de otros mods; en Fabric, que
> no tiene ese modelo, un líquido plano del tinte del fluido o, si su textura
> tiene colores propios, la media de ellos. `bucket` la sustituye por una textura
> de ítem normal (`minecraft:item/lava_bucket` o un PNG tuyo).
>
> Los fluidos animados necesitan su `.mcmeta` junto al PNG — consulta
> [Texturas y Modelos](textures-and-models.md).

`"behavior": "lava"` hace que el fluido queme, que te muevas dentro como en la
lava, que no te ahogue y que amortigüe las caídas como ella. Consulta
[Qué pasa dentro del fluido](#qué-pasa-dentro-del-fluido).

## Manantial curativo — Ejemplo completo

```json
{
  "id": "manantial_curativo",
  "type": "fluid",
  "names": {
    "en_us": "Healing Spring",
    "es_mx": "Manantial Curativo"
  },
  "allow_tint": true,
  "color": "0xFFFF8FD0",
  "can_drown": false,
  "fall_damage": 10,
  "contact_effects": [
    { "effect": "minecraft:regeneration", "amplifier": 0, "duration": 3 }
  ]
}
```

Se nada como en el agua, pero se respira dentro, y hacen falta 10 bloques de
profundidad para que una caída no haga daño.

## Qué pasa dentro del fluido

`behavior` elige un punto de partida y cada campo que declares lo cambia:

| Campo               | `"water"` (por defecto) | `"lava"`   |
|---------------------|-------------------------|------------|
| `movement`          | `"swim"`                | `"lava"`   |
| `can_drown`         | true                    | false      |
| `pushes_entities`   | true                    | true       |
| `extinguishes_fire` | true                    | false      |
| `burns_entities`    | false                   | true       |
| `fall_damage`       | `"water"`               | `"lava"`   |

El preset también elige lo que no tiene campo: los sonidos de la cubeta y la
fuerza de la corriente, los del agua o los de la lava. Los mobs no se meten en
un fluido que quema.

**`movement`** — cómo se mueve una entidad dentro:

| Valor     | Dentro del fluido                                                                                     |
|-----------|-------------------------------------------------------------------------------------------------------|
| `"swim"`  | Como en el agua: se nada, se puede nadar esprintando y se sube manteniendo el salto                   |
| `"lava"`  | Como en la lava: lento y espeso, se sube manteniendo el salto, sin postura de nado                    |
| `"sink"`  | Nadie sube: te hundes aunque mantengas el salto, y sales andando por la orilla                         |

**`fall_damage`** — cuánto te protege de una caída:

| Valor      | Al caer dentro                                                                                                   |
|------------|------------------------------------------------------------------------------------------------------------------|
| `"water"`  | Como el agua: tocarlo anula la caída, aunque solo sea un bloque                                                  |
| `"lava"`   | Como la lava: cada instante dentro la reduce a la mitad, así que una caída alta necesita varios bloques de fondo |
| `"none"`   | No protege: caer en él duele igual que caer al suelo, por profundo que sea. Hundirte o bajar nadando dentro no suma |
| Un número  | La profundidad máxima en bloques que necesita una caída para no hacer daño, caigas desde donde caigas. La protección crece más rápido al final, como en la lava: con un bloque menos te haces poco o nada. Con `10`, 10 bloques te salvan siempre, 9 de casi cualquier caída, y 5 te dejan más o menos una cuarta parte. `0` es igual que `"water"` |

Con un número o `"none"`, el daño se hace al tocar la superficie, según la
profundidad del fluido que tienes debajo; después, nada de lo que hagas dentro
suma, y salir por la orilla es seguro.

Cuando uno de estos fluidos se encuentra con otro distinto (agua, lava, otro de
los tuyos), ninguno ocupa el sitio del otro, ni siquiera cayendo encima: cada
uno se para en el borde del otro.

Un valor que no se entiende se avisa en el log y se usa el del `behavior`. Si
`extinguishes_fire` y `burns_entities` son los dos true, el log avisa y el
fluido quema.

## Campos de fluidos

| Campo                         | Tipo    | Por defecto    | Descripción                                                                                                                          |
|-------------------------------|---------|----------------|--------------------------------------------------------------------------------------------------------------------------------------|
| `light_level`                 | Int     | 0              | Luz emitida por el bloque de fluido (0–15)                                                                                           |
| `allow_tint`                  | Boolean | false          | Aplica `color`. Sin él, `color` se ignora                                                                                            |
| `color`                       | String  | —              | Tinte: `"0xAARRGGBB"`, o `"0xRRGGBB"` / `"#RRGGBB"` para uno opaco, ej. `"0xFF3F76E4"`. Requiere `allow_tint`                        |
| `flow_delay`                  | Float   | 0.25           | Segundos entre cada paso de expansión. Menor = más rápido. Agua=0.25, Lava=1.5 (0.5 en el Nether) |
| `spread_distance`             | Int     | 8              | Bloques que cubre el fluido en suelo plano, contando la fuente. Agua=8, Lava=4. Cualquier valor de 2 a 32 es exacto; pasando de 16 el log avisa del número de bloques |
| `infinite_source`             | Boolean | false          | Dos fuentes convierten en fuente el bloque que fluye entre ellas, como el agua. Respeta la regla de juego `waterSourceConversion`       |
| `behavior`                    | String  | `"water"`      | Punto de partida de los campos de abajo: `"water"` o `"lava"`. Consulta [Qué pasa dentro del fluido](#qué-pasa-dentro-del-fluido)   |
| `movement`                    | String  | el del `behavior` | `"swim"`, `"lava"` o `"sink"`                                                                                                     |
| `can_drown`                   | Boolean | el del `behavior` | Las entidades bajo la superficie pierden aire y se ahogan. Los mobs que respiran bajo el agua en vanilla (no-muertos, ajolotes, tortugas…) nunca |
| `pushes_entities`             | Boolean | true           | La corriente arrastra a las entidades                                                                                                |
| `extinguishes_fire`           | Boolean | el del `behavior` | Apaga a las entidades que arden                                                                                                   |
| `fall_damage`                 | String o número | el del `behavior` | `"water"`, `"lava"`, `"none"` o los bloques de profundidad que anulan una caída                                          |
| `burns_entities`              | Boolean | el del `behavior` | Prende fuego a las entidades como la lava — afecta a jugadores, mobs e ítems tirados (los mobs inmunes al fuego no se ven afectados) |
| `burn_duration`               | Float   | 5              | Segundos que dura el fuego. Solo si el fluido quema                                                                                  |
| `contact_effect_interval`     | Float   | 1.0            | Segundos entre cada aplicación de efectos mientras se está en el fluido                                                              |
| `contact_effects`             | List    | —              | Efectos aplicados a entidades vivas (jugadores y mobs) mientras están sumergidas                                                     |
| `contact_effects[].effect`    | String  | —              | ID del efecto, ej. `"minecraft:poison"`                                                                                              |
| `contact_effects[].amplifier` | Int     | 0              | Nivel del efecto menos 1, 0-255                                                                                                             |
| `contact_effects[].duration`  | Float   | 3              | Duración en segundos por aplicación                                                                                                  |

> Mientras sigues dentro, cada efecto vuelve a su `duration` cada vez que ha bajado `contact_effect_interval`; al salir, dura su `duration`. El veneno, el wither y la regeneración mantienen su ritmo normal. Vanilla hace parpadear el icono de un efecto en sus últimos 10 segundos, y la visión nocturna también parpadea entonces: pon una `duration` de más de 10 segundos para que no parpadeen mientras estás dentro.

> ⚠️ Los ítems tirados dentro de un fluido que quema se prenden fuego y se **destruyen**, exactamente como en la lava — los jugadores que mueran dentro perderán su loot. Diséñalo con eso en mente.
