# Custom Gear 1.2.0

*NeoForge and Fabric 1.21.1*

## ✨ Features

- **Helmet overlays.** `helmet_overlay` in an armor set's `refs` covers the screen with a texture while its helmet is worn, the way the carved pumpkin does: a diving mask, a visor, goggles. A PNG of yours or another mod's texture; first person only, under the hotbar, hidden with F1. See [Textures & Models](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/en/textures-and-models.md#helmet-overlay)
- **Banners on this mod's shields.** A shield with `"accepts_banners": true` takes a banner in the crafting grid, as vanilla's does. Off by default, like `trimmable` on armor, so a shield keeps the look you drew. Before, patterns only showed on a shield given with them already set
- **Names and icons for your own accessory slots.** A slot your pack invents can take `names` in its `accessory_slots` entry, in any language, and Curios, Trinkets and Accessories show that instead of its id; and an `icon`, a PNG of yours or another texture. Without one, Trinkets now shows this mod's generic slot icon instead of the missing texture, as Curios shows its own. See [Accessory Slots](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/en/accessory-slots.md#naming-a-slot-of-your-own)
- **Fluid buckets on Fabric show the fluid's own texture.** A fluid's bucket without a `bucket` texture now holds the fluid's texture on Fabric as on NeoForge: animated if the fluid is, with its tint, and glowing in the dark if it has a `light_level`. Before, Fabric filled it with a flat color

## 🐛 Fixes

- A second `/customgear reload` sent while one is still running (a data pack reload can take seconds in a large modpack) is now refused with a message instead of starting inside the first. The 5 seconds between reloads now count from the end of the last one
- A `tag_patch` `remove` now works on Fabric: removals were written only the way NeoForge reads them

## ⚠️ Breaking changes

- **On Fabric, armor without `trimmable` no longer takes smithing trims**, as on NeoForge and as the docs always said (same fix as the `tag_patch` one above). A set that should take trims needs `"trimmable": true`. See [Migration](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/en/migration.md)
- **Fabric API 0.116.19 or newer** on Fabric; before, any version was accepted. Tag removals need 0.116.14 at least, and the mod is tested on the newest

---

<details>
<summary><b>🇪🇸 Leer en español</b></summary>

## ✨ Funciones

- **Superposición del casco.** `helmet_overlay` en los `refs` de un conjunto de armadura cubre la pantalla con una textura mientras se lleva su casco, como hace la calabaza tallada: una máscara de buceo, un visor, unas gafas. Un PNG tuyo o la textura de otro mod; solo en primera persona, por debajo de la barra rápida, y se oculta con F1. Ver [Texturas y Modelos](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/es/textures-and-models.md#superposición-del-casco)
- **Estandartes en los escudos del mod.** Un escudo con `"accepts_banners": true` acepta un estandarte en la mesa de crafteo, como el de vanilla. Desactivado por defecto, como `trimmable` en las armaduras, para que el escudo mantenga el aspecto que dibujaste. Antes los patrones solo se veían en un escudo que se daba con ellos ya puestos
- **Nombres e iconos para tus propios espacios de accesorio.** Un espacio que inventa tu pack puede llevar `names` en su entrada de `accessory_slots`, en cualquier idioma, y Curios, Trinkets y Accessories muestran eso en vez de su id; y un `icon`, un PNG tuyo u otra textura. Sin él, Trinkets muestra ahora el icono genérico de espacio de este mod en vez de la textura que falta, como Curios muestra el suyo. Ver [Espacios de accesorio](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/es/accessory-slots.md#ponerle-nombre-a-un-espacio-propio)
- **Las cubetas de Fabric muestran la textura del fluido.** La cubeta de un fluido sin textura `bucket` ahora lleva en Fabric la textura del fluido, como en NeoForge: animada si el fluido lo es, con su tinte y brillando en la oscuridad si tiene `light_level`. Antes, Fabric la llenaba de un color liso

## 🐛 Correcciones

- Un segundo `/customgear reload` mientras otro sigue en curso (una recarga de datapacks puede tardar segundos en un modpack grande) ahora se rechaza con un mensaje en vez de empezar dentro del primero. Los 5 segundos entre recargas cuentan ahora desde el final de la anterior
- El `remove` de un `tag_patch` ahora funciona en Fabric: las eliminaciones solo se escribían como las lee NeoForge

## ⚠️ Cambios incompatibles

- **En Fabric, una armadura sin `trimmable` ya no acepta adornos de herrería**, como en NeoForge y como siempre dijo la documentación (el mismo arreglo que el del `tag_patch` de arriba). Un conjunto que deba aceptarlos necesita `"trimmable": true`. Ver [Migración](https://github.com/ArrivedBog593/CustomGear/blob/NeoFabric/1.21.1/docs/es/migration.md)
- **Fabric API 0.116.19 o posterior** en Fabric; antes valía cualquier versión. Quitar de un tag necesita al menos la 0.116.14, y el mod se prueba con la más reciente

</details>
