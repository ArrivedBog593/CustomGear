# Texturas y Modelos

Un valor de textura dice de dónde sale una imagen, y el mod deduce de qué tipo
es a partir del propio valor:

| Si el valor…                | Significa                                            | Ejemplo                          |
|-----------------------------|------------------------------------------------------|----------------------------------|
| contiene `:`                | Un recurso de vanilla o de otro mod                  | `minecraft:item/netherite_sword` |
| termina en una extensión    | Un archivo de tu carpeta `customgear/`       | `textures/mi_espada.png`         |
| ninguna de las dos          | **Error** — no se adivina nada                       | `item/bundle`                    |

La tercera fila importa. `item/bundle` podría ser un resource location al que le
falta el namespace o un archivo al que le falta la extensión, así que el mod lo
rechaza y te dice las dos formas válidas en vez de elegir una.

> ⚠️ **Apuntar a otro mod crea una dependencia dura.** Ese mod pasa a ser
> **obligatorio** para que tu contenido se vea bien: sin él el objeto muestra el
> cuadriculado de textura perdida, y un modelo de armadura 3D declarado así
> simplemente no se dibuja. Las referencias a vanilla (`minecraft:…`) siempre son
> seguras. Si quieres que tu pack se sostenga solo, incluye los PNG dentro.

## Se pueden mezclar

Cada valor decide por sí mismo, así que un mismo objeto puede tomar unas
imágenes de vanilla y otras de tu carpeta:

```json
{
  "texture": {
    "refs": {
      "top":    "textures/block/mi_barril_top.png",
      "bottom": "minecraft:block/barrel_bottom",
      "side":   "minecraft:block/barrel_side"
    }
  }
}
```

Omitir `texture` por completo le da a cada hueco su textura de reserva.

## A qué apunta cada clave

La misma sintaxis significa cosas distintas según qué se esté texturizando, y
esta es la parte que conviene leer dos veces:

| Contenido                | Una referencia nombra… | Se escribe                                  |
|--------------------------|------------------------|---------------------------------------------|
| Caras de bloque          | una textura            | `minecraft:block/stone`                     |
| Partículas al romper     | una textura            | `minecraft:block/gold_block`                |
| Piezas de armadura       | una textura            | `minecraft:item/diamond_helmet`             |
| Capas de armadura        | una textura puesta     | `othermod:su_armadura`                      |
| Objetos y comida         | una textura            | `minecraft:item/apple`                      |
| Fluidos                  | un sprite del atlas    | `minecraft:block/lava_still`                |
| **Herramientas y armas** | **un modelo**          | `minecraft:item/diamond_pickaxe`            |
| Escudos                  | una textura            | `minecraft:entity/shield_base_nopattern`    |
| Cofres y shulkers        | una textura            | `minecraft:entity/chest/christmas`          |
| Armadura 3D de GeckoLib  | un archivo, completo   | `othermod:geckolib/models/armor/su_armadura.geo.json` |

Las herramientas y armas son la excepción a propósito: heredar un modelo trae
consigo las transformaciones de ese objeto, y por eso un pico referenciado se
sostiene en la mano exactamente igual que aquel al que apuntaste. Escribir ahí
una ruta de textura se rechaza con un mensaje que lo explica. Los escudos son
la excepción entre las armas: no tienen un modelo de objeto que heredar, así
que `shield` nombra una textura (ver [Escudos](#escudos)).

Una capa de armadura nombra la textura puesta por su nombre a secas:
`minecraft:diamond` es `textures/entity/equipment/humanoid/diamond.png` para
`layer_1` y `humanoid_leggings/diamond.png` para `layer_2`. Las formas más largas
de versiones anteriores (`minecraft:models/armor/diamond_layer_1`) siguen valiendo.

Todo salvo GeckoLib usa la **forma corta** — sin `textures/`, sin `.png`. El
sistema de modelos añade ambos por su cuenta, así que una ruta completa no
resuelve a nada. Los cofres, shulkers y escudos aceptan cualquiera de las dos,
porque se dibujan sin un modelo de por medio.

## Texturas animadas

Pon un `.mcmeta` junto a tu PNG y ambos viajan al pack, igual que en un resource
pack normal:

```
customgear/
  textures/
    mi_fluido.png
    mi_fluido.png.mcmeta
```

Sin el `.mcmeta`, una tira animada se mete entera en una sola celda y sale
irreconocible — que es lo que pasa si copias la textura de lava de vanilla y te
olvidas de sus metadatos.

## Campos de textura

| Campo                | Tipo   | Descripción                                                                                                                                                                                        |
|----------------------|--------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `texture.refs`       | Mapa   | Valores de textura por clave. Qué claves son válidas depende del tipo de contenido                                                                                                                 |
| `armor_layers`       | Mapa   | (Solo conjuntos de armadura) `layer_1` y `layer_2` para la textura de la armadura puesta. El valor especial `"transparent"` la hace invisible al vestirla, con sus estadísticas y efectos intactos |
| `texture.refs.all`   | Texto  | (Bloques simples) Una textura para las seis caras                                                                                                                                                  |
| `texture.refs.<cara>` | Texto  | (Bloques y barriles) Textura por cara. Claves: `top`, `bottom`, `north`, `south`, `east`, `west`, `side`, `top_open`                                                                              |
| `texture.refs.side`  | Texto  | Atajo: se aplica a `north`, `south`, `east`, `west` cuando no se declaran individualmente                                                                                                          |
| `texture.refs.particle` | Texto  | (Bloques y contenedores) La textura en la que se rompe el bloque. Ver [Bloques](blocks.md#partículas-al-romper)                                                                |
| `texture.refs.shield` | Texto  | (Escudos) La textura del escudo, con la plantilla del escudo de vanilla. Ver [Escudos](#escudos)                                                                                |
| `texture.refs.shield_particle` | Texto  | (Escudos) En qué se rompe el escudo cuando se gasta. Ver [Escudos](#escudos)                                                                                           |
| `texture.refs.helmet_overlay` | Texto  | (Conjuntos de armadura) Una textura sobre toda la pantalla mientras se lleva el casco. Ver [Superposición del casco](#superposición-del-casco)                         |

> **Todo va en `refs`:** una textura única con la clave `all`, o una por cara
> con las claves de cara. El objeto `faces` y la clave `block` de la 1.0.0 se
> quitaron en la 1.1.0 — ver [Migración](migration.md).

## Arcos y ballestas

Los fotogramas de tensado son opcionales, y cada uno cae por su cuenta — si
falta uno se usa el de vanilla en vez de congelar la animación:

```json
{
  "texture": {
    "refs": {
      "bow":           "othermod:item/epic_bow",
      "bow_pulling_0": "othermod:item/epic_bow_pulling_0",
      "bow_pulling_1": "othermod:item/epic_bow_pulling_1",
      "bow_pulling_2": "othermod:item/epic_bow_pulling_2"
    }
  }
}
```

Las ballestas usan `crossbow`, `crossbow_pulling_0` hasta `_2`, más
`crossbow_arrow` y `crossbow_firework` para los estados cargados.

## Escudos

Un escudo se dibuja con el modelo 3D del escudo de vanilla, así que su textura
sigue la plantilla de vanilla: una imagen de 64×64 con la tabla a la izquierda
(el frente y luego el dorso) y el asa arriba a la derecha. Lo más fácil es
partir de una copia de `minecraft:textures/entity/shield_base_nopattern.png` y
pintar encima. Una imagen cuadrada mayor (128×128, 256×256) también sirve.

```json
{
  "texture": {
    "refs": {
      "shield":          "textures/mi_escudo.png",
      "shield_particle": "minecraft:block/iron_block"
    }
  }
}
```

| Clave             | Valor                                                                                                                                                  |
|-------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------|
| `shield`          | La textura del escudo: tu PNG, u otra textura con la misma plantilla (`othermod:entity/su_escudo`). Sin ella, la de vanilla                           |
| `shield_particle` | En qué se rompe cuando se gasta: una textura de bloque u objeto en forma corta (`minecraft:block/iron_block`), o tu PNG. Sin ella, tablas de roble oscuro |

- **Los píxeles transparentes son huecos**, no negros. Aun así, deja la tabla
  entera: es una caja de un píxel de grosor, así que un hueco no tiene paredes
  y de lado sus bordes se ven abiertos, y el modelo sigue siendo un rectángulo
  recortes lo que recortes.
- **Los patrones de estandarte** se pintan sobre el frente dentro del borde,
  como en el escudo de vanilla, huecos incluidos: el borde, el dorso y el asa conservan tu
  textura. Como con el escudo de vanilla, pon el escudo y un estandarte en la
  mesa de crafteo para decorarlo, si el escudo dice
  `"accepts_banners": true` (ver [Armas](weapons.md)).
- Una referencia sin textura detrás mantiene el aspecto de vanilla y deja un
  aviso en el log. `minecraft:item/shield` se lee como el escudo de vanilla, sin
  aviso, como siempre.

Las mismas claves sirven dentro de un `weapon_set`.

## Superposición del casco

`helmet_overlay` en los `refs` de un conjunto de armadura cubre la pantalla con
una textura mientras se lleva su casco, como hace la calabaza tallada: una
máscara de buceo, un visor, unas gafas de visión nocturna.

```json
"texture": {
  "refs": {
    "helmet": "minecraft:item/iron_helmet",
    "helmet_overlay": "textures/diving_mask.png"
  }
}
```

- Se estira a toda la pantalla, sea del tamaño que sea, así que dibújala con
  las proporciones de la pantalla (la de la calabaza de vanilla es de 256×256 y
  también se estira). Los píxeles transparentes dejan ver el mundo; deja libre
  el centro.
- Solo se ve en primera persona, no a través del catalejo, por debajo de la
  barra rápida, y se oculta con F1, como la de la calabaza.
- Un archivo tuyo (`textures/diving_mask.png`) o una textura de otro mod o de
  vanilla en la forma corta, como en cualquier otra clave:
  `minecraft:misc/pumpkinblur`, `hybrid-aquatic:misc/diving_helmet_overlay`.
- Una referencia sin textura detrás no dibuja nada y deja un aviso en el log.
- `refs` puede nombrar solo la superposición: las piezas mantienen entonces
  sus iconos por defecto.

## Modelos de Armadura 3D (GeckoLib)

Con [GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib) instalado,
una armadura puede dibujarse como un modelo 3D completo al vestirla — cuernos,
hombreras, capas, incluso animaciones — en vez de las capas planas de vanilla.

Modela tu armadura en [Blockbench](https://www.blockbench.net/) con el formato
**GeckoLib Animated Model**, usando los nombres de hueso estándar (`armorHead`,
`armorBody`, `armorRightArm`, `armorLeftArm`, `armorRightLeg`, `armorLeftLeg`,
`armorRightBoot`, `armorLeftBoot`), y declara los archivos exportados en
`texture.armor_3d`:

```json
{
  "texture": {
    "refs": {
      "helmet":     "textures/mi_casco_icono.png",
      "chestplate": "textures/mi_pechera_icono.png",
      "leggings":   "textures/mis_pantalones_icono.png",
      "boots":      "textures/mis_botas_icono.png"
    },
    "armor_layers": {
      "layer_1": "textures/mi_armadura_layer_1.png",
      "layer_2": "textures/mi_armadura_layer_2.png"
    },
    "armor_3d": {
      "model":     "models/mi_armadura.geo.json",
      "texture":   "textures/mi_armadura_3d.png",
      "animation": "models/mi_armadura.animation.json"
    }
  }
}
```

| Campo       | Obligatorio | Descripción                                                                     |
|-------------|-------------|---------------------------------------------------------------------------------|
| `model`     | Sí          | El `.geo.json` exportado de Blockbench                                          |
| `texture`   | Sí          | PNG pintado para el desplegado UV de ese modelo (no el icono, no una capa)      |
| `animation` | No          | `.animation.json`; sin él el modelo es estático                                 |

Estos tres usan **rutas completas**, a diferencia de todo lo demás de esta
página. Un archivo se escribe tal como está en tu carpeta, y una referencia al
modelo de otro mod se escribe entera —
`"othermod:geckolib/models/armor/su_armadura.geo.json"`, donde GeckoLib 5 guarda
los modelos (las animaciones van en `geckolib/animations/`). La ruta de versiones
anteriores, `"othermod:geo/armor/su_armadura.geo.json"`, sigue valiendo: nombra
el mismo modelo.

Referenciar el modelo de otro mod no copia nada, y ese es el punto: evita
redistribuir recursos que no son tuyos. El precio es que ese mod pasa a ser
obligatorio para que tu armadura se dibuje.

**Cómo se combinan los tres sistemas de textura:**

| Declarado                                  | Con GeckoLib   | Sin GeckoLib             |
|--------------------------------------------|----------------|--------------------------|
| Solo `armor_layers`                        | Capas planas   | Capas planas             |
| `armor_layers` + `armor_3d`                | **Modelo 3D**  | Capas planas (reserva)   |
| Solo `armor_3d`                            | **Modelo 3D**  | Capas de hierro vanilla  |
| `armor_layers: "transparent"` + `armor_3d` | **Modelo 3D**  | Armadura invisible       |

> Declara siempre `armor_layers` junto a `armor_3d` — es tu red de seguridad
> para instancias sin GeckoLib. Declarar solo `armor_3d` no rompe nada, pero la
> armadura cae a las capas de hierro de vanilla, que casi nunca es lo que
> quieres. `refs` sigue controlando el icono del inventario, que siempre es 2D.
> El modelo 3D sustituye a las capas cuando está activo; nunca se dibujan juntos.

GeckoLib es una dependencia opcional: el mod funciona bien sin ella. El dibujado
3D se fija al registrar — añadir o quitar `armor_3d` requiere reiniciar.
