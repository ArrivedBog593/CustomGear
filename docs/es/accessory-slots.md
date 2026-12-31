# Espacios de accesorio

`accessory_slots` lista los espacios de accesorio donde se puede llevar algo
puesto. Funciona con dos mods de accesorios, los dos opcionales: **Curios**
(NeoForge, y Fabric con su port **Curios Fabric**) y **Trinkets** (Fabric). Lo
aceptan dos tipos de contenido:

- **Ítems y comida**, como amuletos y anillos, con sus efectos al llevarlos
  puestos. Ver [Ítems y accesorios](items.md#espacios-de-accesorio).
- **Mochilas**, que además se abren con la tecla estando puestas. Ver
  [Contenedores](containers.md#espacios-de-accesorio).

En un ítem la lista va en el nivel superior; en una mochila, dentro de
`container`:

```json
{
  "id": "night_amulet",
  "type": "item",
  "accessory_slots": ["necklace"]
}
```

```json
{
  "container": {
    "type": "backpack",
    "slots": 27,
    "accessory_slots": ["back", "charm"]
  }
}
```

Todo lo que esta página dice de Curios vale también para
[Curios Fabric](https://www.curseforge.com/minecraft/mc-mods/curios-refabric):
los espacios se llaman igual. Ver
[Curios Fabric junto con Trinkets](#curios-fabric-junto-con-trinkets).

## Nombres de los espacios

Un espacio se escribe como lo nombre cualquiera de los dos mods: Curios usa una
palabra (`bracelet`), Trinkets un grupo y un espacio (`hand/wrist`). El nombre
se traduce para el otro, así que el mismo archivo funciona con el mod que tenga
el jugador. Estos son todos los espacios que traen los dos, uno por fila:

| Para                       | Curios     | Trinkets                           |
|----------------------------|------------|------------------------------------|
| sombreros, coronas         | `head`     | `head/hat`                         |
| máscaras, gafas            | `face` *   | `head/face`                        |
| collares, amuletos         | `necklace` | `chest/necklace`                   |
| capas                      | `body`     | `chest/cape`                       |
| mochilas, alas             | `back`     | `chest/back`                       |
| guantes                    | `hands`    | `hand/glove` y `offhand/glove`     |
| anillos                    | `ring`     | `hand/ring` y `offhand/ring`       |
| pulseras                   | `bracelet` | `hand/wrist` y `offhand/wrist` *   |
| cinturones                 | `belt`     | `legs/belt`                        |
| tobilleras                 | `anklet` * | `feet/aglet`                       |
| calzado                    | `feet` *   | `feet/shoes`                       |
| talismanes                 | `charm`    | `charm/charm` *                    |
| cualquier accesorio, genérico | `curio` | `trinket/trinket` *                |

\* **Lo crea este mod.** El mod de esa columna no trae el espacio, así que
Custom Gear lo añade allí, con su propio icono y nombre, en cuanto uno de tus
ítems lo declara. Un ítem con `["bracelet"]` recibe un espacio de muñeca en
Trinkets, y uno con `["feet/shoes"]` un espacio de pies en Curios.

El **espacio genérico** acepta todo lo que valga en cualquier otro espacio,
también los accesorios de otros mods: el `curio` de Curios lo hace por sí
solo, y el que crea este mod en Trinkets pregunta a todos los demás espacios,
por su tag y por lo que aceptan en código (algunos mods, como Inmis, eligen sus
ítems en código).

Un ítem que **declara** el espacio genérico entra en **todos** los espacios, no
solo en el genérico. Es lo que significa `curio` en Curios, y Custom Gear le da
el mismo sentido en Trinkets (con su tag `trinkets:all`). Para un ítem que vaya
en unos espacios concretos y además en el genérico, basta con declarar esos
espacios: el genérico ya lo acepta.

`hands`, `ring` y `bracelet` de Curios no son de ninguna mano en concreto,
mientras que Trinkets tiene uno de cada por mano. Por eso `hands` cabe en los
dos espacios de guante en Trinkets, y cualquiera de los dos cabe en `hands` en
Curios; con `ring` y `bracelet` pasa lo mismo.

Otros mods pueden añadir más espacios a cualquiera de los dos. Un nombre que no
está en ninguna columna se usa tal como está escrito para el mod de su forma, y
el log avisa en vez de rechazarlo, por si es una errata. Un nombre con
namespace (`aether:ring`) no es un espacio que conozca ninguno de los dos: la
entrada se ignora, con un aviso, y el resto del archivo carga igual.

Los espacios que declaras también se **dan al jugador**, así que existen sin
que otro mod tenga que aportarlos. Solo los declarados — instalar este mod para
hacer una espada no te llena el inventario de accesorios de espacios vacíos.
Curios Fabric ya da a todos los jugadores los que trae menos `curio`.

### Curios Fabric junto con Trinkets

Instalados a la vez son inventarios separados, cada uno con su pantalla. Tus
ítems entran en los espacios de los dos, y un efecto o una mochila puestos
funcionan desde cualquiera.

**Curios Fabric Compat**, un mod aparte, los une: los espacios y los ítems de
Trinkets salen en el inventario de Curios Fabric. Con él, Custom Gear solo usa
los espacios de Curios Fabric, así que ninguno de los tuyos sale dos veces.

### Iconos de los espacios que crea este mod

Los espacios marcados con \* en la tabla pintan iconos que trae Custom Gear,
PNG de 16×16 que un resource pack puede sustituir como cualquier otra textura.
Un pack de interfaz que recolorea los iconos de los espacios de otros mods
(Mandala's GUI y similares) no conoce estos, así que se quedan con su aspecto
por defecto al lado de los recoloreados; añade estas rutas al pack para que
combinen:

| Espacio                      | Archivo en un resource pack                                  |
|------------------------------|--------------------------------------------------------------|
| Curios `face`, `anklet`, `feet` | `assets/customgear/textures/gui/slots/curios/<espacio>.png` |
| Trinkets muñeca (mano principal) | `assets/customgear/textures/gui/slots/trinkets/wrist.png` |
| Trinkets muñeca (mano secundaria) | `assets/customgear/textures/gui/slots/trinkets/wrist_mirrored.png` |
| Trinkets `trinket/trinket`   | `assets/customgear/textures/gui/slots/trinkets/trinket.png`  |

El `charm/charm` de Trinkets usa el icono de amuleto que trae el propio
Trinkets, así que un pack para Trinkets ya lo cubre.

## Cuántos de un espacio

Los dos mods dan uno de cada espacio salvo que un mod pida más. Para pedir más,
escribe la entrada como un objeto con `size`:

```json
"accessory_slots": ["necklace", { "slot": "ring", "size": 4 }]
```

El tamaño es un **mínimo**: sube el espacio cuando nadie más pide tantos y
nunca le quita espacios a otro mod. Si uno ya da 6 anillos, el jugador sigue
teniendo 6; si uno da 3 y tu ítem pide 4, el jugador tiene 4. Si varios de tus
ítems piden tamaños distintos, también gana el mayor. Curios y Trinkets se
quedan con el mayor tamaño que declare cualquier mod, así que el tamaño va en
sus archivos de datos.

Cuando un espacio son dos en Trinkets — `ring`, `hands` y `bracelet` son un
espacio en Curios y uno por mano allí — Trinkets recibe el mismo número en
total, repartido entre las manos empezando por la principal:

| Entrada                         | Curios | Trinkets: mano principal + secundaria |
|---------------------------------|--------|---------------------------------------|
| `"ring"`                        | 1      | 1 + 0                                 |
| `{ "slot": "ring", "size": 2 }` | 2      | 1 + 1                                 |
| `{ "slot": "ring", "size": 3 }` | 3      | 2 + 1                                 |
| `{ "slot": "ring", "size": 4 }` | 4      | 2 + 2                                 |

El ítem sigue cabiendo en cualquiera de las dos manos, así que también entra
en un espacio de la mano secundaria que dé otro mod. Escrito al estilo
Trinkets, `{ "slot": "hand/ring", "size": 2 }` da 2 en la mano principal en
Trinkets y 2 espacios `ring` en Curios.

El tamaño tiene que ser 1 o más. Solo cambia el número de espacios: el icono, el
orden y lo que cabe en el espacio siguen como los define el mod que lo trae.

Usa un tamaño solo en un espacio que algún mod defina (o que cree este mod, ver
la tabla). Un tamaño en un espacio que nadie define — una errata, o un mod que
no está instalado — lo **crea**, como un espacio sin icono propio. El log lo
avisa.

### Ponerle nombre a un espacio propio

Un espacio que inventas muestra su id ("Test_pouch") si no le pones nombre, y
no tiene icono propio. Añade `names` a su entrada, en cualquier idioma, y si
quieres un `icon`:

```json
"accessory_slots": [
  { "slot": "test_pouch", "size": 1, "icon": "textures/pouch_slot.png",
    "names": { "en_us": "Pouch", "es_mx": "Faltriquera" } },
  { "slot": "legs/test_pouch", "size": 1, "names": { "en_us": "Pouch", "es_mx": "Faltriquera" } }
]
```

La primera entrada es el espacio en Curios; la segunda, en Trinkets, donde todo
espacio va en un grupo. Un idioma que no pongas muestra el nombre en inglés.
Los dos mods pintan ellos mismos el nombre y el icono de los espacios, así que
se aplican tras F3+T, no solo con `/customgear reload`. Hasta entonces,
un icono nuevo puede verse como la textura que falta (magenta y negro). Si dos ítems nombran el
mismo espacio de forma distinta, gana el primero que se carga y el log lo dice.

`icon` es un PNG tuyo de 16×16 o una textura en la forma corta
(`minecraft:item/rabbit_hide`), como en cualquier otra clave de textura.
Dibújalo con el estilo del mod que lo muestra: los iconos de Curios son un
contorno #555555 sobre transparente, los de Trinkets una forma #8B8B8B con ese
contorno. Necesita el `size` que crea el espacio. Sin `icon`, Curios muestra su
icono genérico de espacio, y Trinkets el genérico de este mod si el espacio
tiene `names`; sin ninguno de los dos, Trinkets muestra el damero de textura
que falta, porque el espacio podría ser de otro mod y un icono de aquí
taparía el suyo.

Un espacio de la tabla ya tiene su nombre y su icono: `names` e `icon` en él se
ignoran, con un aviso.

> `/customgear reload` aplica un cambio de `accessory_slots`, también un espacio
> que el jugador no tenía: aparece en la misma recarga.

Los dos mods son opcionales: sin ninguno, `accessory_slots` simplemente no
hace nada.
