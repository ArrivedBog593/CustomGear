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
  "burns_entities": true,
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
> La cubeta tiene su propia clave, `bucket`, una textura de ítem normal
> (`minecraft:item/lava_bucket` o un PNG tuyo). Sin ella, el fluido usa la cubeta
> de lava cuando se dibuja con `minecraft:block/lava_still`, y la de agua en los
> demás casos.
>
> Los fluidos animados necesitan su `.mcmeta` junto al PNG — consulta
> [Texturas y Modelos](textures-and-models.md).

## Campos de fluidos

| Campo                         | Tipo    | Por defecto    | Descripción                                                                                                                          |
|-------------------------------|---------|----------------|--------------------------------------------------------------------------------------------------------------------------------------|
| `light_level`                 | Int     | 0              | Luz emitida por el bloque de fluido (0–15)                                                                                           |
| `allow_tint`                  | Boolean | false          | Aplica `color`. Sin él, `color` se ignora                                                                                            |
| `color`                       | String  | —              | Tinte: `"0xAARRGGBB"`, o `"0xRRGGBB"` / `"#RRGGBB"` para uno opaco, ej. `"0xFF3F76E4"`. Requiere `allow_tint`                        |
| `flow_delay`                  | Float   | 0.25           | Segundos entre cada paso de expansión. Menor = más rápido. Agua=0.25, Lava=1.5 (0.5 en el Nether) |
| `spread_distance`             | Int     | 8              | Bloques que cubre el fluido en suelo plano, contando la fuente. Agua=8, Lava=4. Cualquier valor de 2 a 32 es exacto; pasando de 16 el log avisa del número de bloques |
| `infinite_source`             | Boolean | false          | Dos fuentes convierten en fuente el bloque que fluye entre ellas, como el agua. Respeta la regla de juego `waterSourceConversion`       |
| `burns_entities`              | Boolean | false          | Prende fuego a las entidades como la lava — afecta a jugadores, mobs e ítems tirados (los mobs inmunes al fuego no se ven afectados) |
| `burn_duration`               | Float   | 5              | Segundos que dura el fuego. Solo si `burns_entities` es true                                                                         |
| `contact_effect_interval`     | Float   | 1.0            | Segundos entre cada aplicación de efectos mientras se está en el fluido                                                              |
| `contact_effects`             | List    | —              | Efectos aplicados a entidades vivas (jugadores y mobs) mientras están sumergidas                                                     |
| `contact_effects[].effect`    | String  | —              | ID del efecto, ej. `"minecraft:poison"`                                                                                              |
| `contact_effects[].amplifier` | Int     | 0              | Nivel del efecto menos 1, 0-255                                                                                                             |
| `contact_effects[].duration`  | Float   | 3              | Duración en segundos por aplicación                                                                                                  |

> `contact_effects[].duration` debe ser al menos ~2 segundos mayor que `contact_effect_interval`, o los efectos de daño en el tiempo (veneno, wither) no alcanzan a hacer daño. Los valores por defecto (duration 3, interval 1.0) son seguros.

> ⚠️ Los ítems tirados dentro de un fluido con `burns_entities: true` se prenden fuego y se **destruyen**, exactamente como en la lava — los jugadores que mueran dentro perderán su loot. Diséñalo con eso en mente.
