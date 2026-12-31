# Ítems y accesorios

Un `item` es todo lo que no es comida, herramienta ni armadura: una gema, una
moneda, una pieza para craftear — o un amuleto que da efectos mientras lo
llevas encima o puesto en un espacio de accesorio.

## Ítem simple — Ejemplo

```json
{
  "id": "rubi",
  "type": "item",
  "names": {
    "en_us": "Ruby",
    "es_mx": "Rubí"
  },
  "tags": ["c:gems", "c:gems/ruby"],
  "texture": {
    "refs": { "item": "textures/rubi.png" }
  }
}
```

## Amuleto — Ejemplo

```json
{
  "id": "amuleto_nocturno",
  "type": "item",
  "names": {
    "en_us": "Night Amulet",
    "es_mx": "Amuleto Nocturno"
  },
  "accessory_slots": ["necklace"],
  "inventory_effects": [ { "effect": "minecraft:night_vision", "amplifier": 0 } ],
  "worn_effects":      [ { "effect": "minecraft:jump_boost",   "amplifier": 1 } ],
  "texture": {
    "refs": { "item": "minecraft:item/heart_of_the_sea" }
  }
}
```

Llevado en cualquier parte del inventario, da Visión nocturna. Puesto en el
espacio de collar, da Visión nocturna **y** Salto II.

## Efectos al llevarlo encima o puesto

| Campo               | Cuándo se aplican los efectos                                                             |
|---------------------|-------------------------------------------------------------------------------------------|
| `inventory_effects` | El ítem está en cualquier parte del inventario (barra rápida, armadura y mano secundaria incluidas) **o puesto** en un espacio de accesorio |
| `worn_effects`      | Solo mientras el ítem está puesto en un espacio de accesorio                              |

Cada uno es una lista de [objetos de efecto](common-fields.md#objeto-de-efecto),
así que los efectos de otros mods funcionan igual que los de vanilla.

- **Puesto cuenta como llevado.** Meter un amuleto en su espacio de accesorio
  libera el hueco del inventario y conserva todos sus efectos. Usa
  `worn_effects` solo para lo que deba exigir llevarlo equipado.
- **Cada ítem suma sus efectos.** Lleva un amuleto de Visión nocturna, otro de
  Regeneración y otro de Salto, y tendrás los tres.
- **Gana el nivel más alto.** Dos ítems con Regeneración I dan Regeneración I,
  no II; con uno de Regeneración I y otro de Regeneración II tienes II. Un stack
  cuenta una vez: diez amuletos en un hueco son un amuleto.
- **Las pociones no se tocan.** Una poción de verdad más fuerte o más larga que
  el efecto del ítem sigue su curso, y quitarse el ítem no la corta.
- Los efectos duran unos segundos y se renuevan cada segundo, como los de un
  faro, así que acaban poco después de que el ítem desaparezca aunque algo
  falle.
- También funcionan en `food`, aunque solo al llevarla encima: la comida no
  tiene espacios de accesorio salvo que se los des.

El tooltip muestra los dos grupos al mantener Shift.

## Espacios de accesorio

`accessory_slots` lista los espacios donde se puede llevar puesto el ítem:
Curios en NeoForge, Trinkets o Curios Fabric en Fabric, Accessories en los
dos. Es la misma lista que aceptan las mochilas, y `/customgear reload` aplica
sus cambios. Los nombres de los espacios, cómo se traducen entre los tres mods y cómo pedir más espacios están
en [Espacios de accesorio](accessory-slots.md).

```json
"accessory_slots": ["ring"]
```

Una entrada también puede pedir más de un espacio, para un pack donde los
anillos se acumulan: `{ "slot": "ring", "size": 4 }`. Ver
[Cuántos de un espacio](accessory-slots.md#cuántos-de-un-espacio).

Los dos mods son opcionales. Sin ellos no se puede llevar nada puesto:
`inventory_effects` sigue funcionando al llevar el ítem encima, y
`worn_effects` no se aplica nunca. `worn_effects` sin `accessory_slots` carga,
pero el log avisa de que no se puede aplicar nunca.

## Tamaño del stack

Un ítem con `accessory_slots`, `inventory_effects` o `worn_effects` se apila
**de uno en uno**, como los anillos y amuletos de otros mods: cada uno es una
pieza única. Todo lo demás se apila hasta 64, como en vanilla.
`max_stack_size` pone cualquier otro valor de 1 a 99:

```json
"max_stack_size": 16
```

Se fija al arrancar el juego, como todas las propiedades de un ítem, así que
cambiarlo — o darle a un ítem su primer efecto — necesita reiniciar.
`/customgear reload` lo deja como estaba.

## Campos

| Campo               | Tipo    | Por defecto | Descripción                                                                 |
|---------------------|---------|-------------|-----------------------------------------------------------------------------|
| `max_stack_size`    | Int     | 64, o 1 con espacios o efectos | Cuántos caben en un stack, de 1 a 99. Ver [Tamaño del stack](#tamaño-del-stack) |
| `accessory_slots`   | Lista   | vacía       | Espacios de accesorio donde se puede llevar puesto (Curios, Trinkets o Accessories), cada uno un nombre o `{slot, size}` |
| `inventory_effects` | Lista   | —           | [Efectos](common-fields.md#objeto-de-efecto) al llevarlo encima o puesto     |
| `worn_effects`      | Lista   | —           | [Efectos](common-fields.md#objeto-de-efecto) solo puesto en un espacio de accesorio |

El resto de campos — `names`, `texture`, `tags`, `fire_resistant`, `recipe`,
`mob_drops` — están en [Campos comunes](common-fields.md),
[Texturas y modelos](textures-and-models.md), [Recetas](recipes.md) y
[Drops de mobs](mob-drops.md).
