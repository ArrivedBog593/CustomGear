# Fluids

## Fluid with Contact Effects — Full Example

```json
{
  "id": "poison_lake",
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

With no `texture`, the fluid draws water's sprites, and `color` dyes them green.

## Lava-like Fluid — Full Example

```json
{
  "id": "magma_fluid",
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

> **Fluid textures take the short form** — `minecraft:block/lava_still`, not the
> full path. A fluid sprite is stitched into the block atlas, and that is how the
> atlas addresses it.
>
> Declaring neither `still` nor `flowing` makes the fluid a water reskin, which
> is also what gives it water's blue tint. Declaring one and not the other is
> rejected: the fluid would draw its own still texture and water's flowing one.
>
> **Tint.** `color` only applies with `"allow_tint": true`, so a color left over
> from a copied example cannot stain your own textures; the log warns when it is
> ignored. The tint multiplies the texture, it does not paint over it: it can
> only darken, and a channel it lacks disappears (yellow on violet comes out dark
> red). To dye a fluid freely, draw its textures in grayscale, as water's are.
>
> The bucket has its own key, `bucket`, a normal item texture
> (`minecraft:item/lava_bucket` or a PNG of yours). Without it the fluid gets the
> lava bucket when it is drawn with `minecraft:block/lava_still`, and the water
> bucket otherwise.
>
> Animated fluids need their `.mcmeta` beside the PNG — see
> [Textures & Models](textures-and-models.md).

## Fluid Fields

| Field                         | Type    | Default        | Description                                                                                                 |
|-------------------------------|---------|----------------|-------------------------------------------------------------------------------------------------------------|
| `light_level`                 | Int     | 0              | Light emitted by the fluid block (0–15)                                                                     |
| `allow_tint`                  | Boolean | false          | Applies `color`. Without it `color` is ignored                                                              |
| `color`                       | String  | —              | Tint: `"0xAARRGGBB"`, or `"0xRRGGBB"` / `"#RRGGBB"` for an opaque one, e.g. `"0xFF3F76E4"`. Needs `allow_tint` |
| `flow_delay`                  | Float   | 0.25           | Seconds between each spread step. Lower = faster. Water=0.25, Lava=1.5 (0.5 in the Nether) |
| `spread_distance`             | Int     | 8              | Blocks the fluid covers on flat ground, counting the source. Water=8, Lava=4. Any value from 2 to 32 is exact; past 16 the log warns about the block count |
| `infinite_source`             | Boolean | false          | Two sources turn the flowing block between them into a source, like water. Follows the `waterSourceConversion` game rule |
| `burns_entities`              | Boolean | false          | Sets entities on fire like lava — affects players, mobs and dropped items (fire-immune mobs are unaffected) |
| `burn_duration`               | Float   | 5              | Seconds the entity burns. Only if `burns_entities` is true                                                  |
| `contact_effect_interval`     | Float   | 1.0            | Seconds between each effect application while in the fluid                                                  |
| `contact_effects`             | List    | —              | Effects applied to living entities (players and mobs) while submerged                                       |
| `contact_effects[].effect`    | String  | —              | Effect ID, e.g. `"minecraft:poison"`                                                                        |
| `contact_effects[].amplifier` | Int     | 0              | Effect level minus 1, 0-255                                                                                        |
| `contact_effects[].duration`  | Float   | 3              | Duration in seconds per application                                                                         |

> `contact_effects[].duration` should be at least ~2 seconds longer than `contact_effect_interval`, or damage-over-time effects (poison, wither) won't get the chance to tick. The defaults (duration 3, interval 1.0) are safe.

> ⚠️ Dropped items inside a fluid with `burns_entities: true` catch fire and are **destroyed**, exactly like in lava — players who die in it will lose their drops. Design accordingly.
