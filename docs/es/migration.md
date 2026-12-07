# Migración

Solo cambios incompatibles — cosas que hacen que un JSON que funcionaba en una
versión se comporte distinto o deje de cargar en la siguiente. Todo lo aditivo
está en el [CHANGELOG](../../CHANGELOG_ES.md).

## 1.1.0 → 1.2.0

### Fabric: una armadura sin `trimmable` ya no acepta adornos

En Fabric, un conjunto de armadura sin `"trimmable": true` seguía aceptando
adornos de herrería en 1.1.0 y antes: la eliminación que lo saca de
`#minecraft:trimmable_armor` solo se escribía como la lee NeoForge. Ahora
funciona en los dos loaders, como siempre dijo la documentación. Un conjunto
que deba seguir aceptando adornos en Fabric necesita `"trimmable": true`, como
en NeoForge. El mismo arreglo hace que el `remove` de un `tag_patch` funcione en
Fabric.

### Fabric API 0.116.19 o posterior

En Fabric, Custom Gear pide ahora Fabric API 0.116.19 o posterior para 1.21.1;
antes valía cualquier versión. Con una anterior el juego no arranca y un
mensaje dice qué versión hace falta.

## 1.0.0 → 1.1.0

### Texturas de bloque: todo va en `refs`

El objeto `faces` y la clave `block` desaparecen. Los dos tenían un gemelo en
`refs` que hacía lo mismo, y ahora `refs` es el único sitio, como ya lo era en
ítems, armas, fluidos y contenedores.

| 1.0.0                         | 1.1.0                      |
|-------------------------------|----------------------------|
| `texture.refs.block`          | `texture.refs.all`         |
| `texture.faces.<cara>`        | `texture.refs.<cara>`      |

Los valores no cambian; solo dónde se escriben. Antes:

```json
"texture": {
  "faces": {
    "top":   "minecraft:block/stone",
    "side":  "minecraft:block/stone",
    "north": "minecraft:block/furnace_front_on"
  }
}
```

Después:

```json
"texture": {
  "refs": {
    "top":   "minecraft:block/stone",
    "side":  "minecraft:block/stone",
    "north": "minecraft:block/furnace_front_on"
  }
}
```

Un bloque que aún use cualquiera de las dos carga con la textura por defecto, y
el log nombra el bloque y qué cambiar:

```
[CustomGear] Block 'multi_ore': 'texture.faces' was removed in 1.1.0 — move its keys into 'texture.refs' (see Migration in the docs).
[CustomGear] Block 'my_ore': 'refs.block' was renamed to 'refs.all' in 1.1.0 — the block uses the default texture until it is renamed.
```

Lo mismo vale para los barriles que declaraban sus caras, `top_open` o
`particle` dentro de `faces`.
