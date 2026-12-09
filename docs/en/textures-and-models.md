# Textures & Models

A texture value says where an image comes from, and the mod works out which kind
it is from the value itself:

| The value…               | Means                                           | Example                          |
|--------------------------|-------------------------------------------------|----------------------------------|
| contains `:`             | An asset from vanilla or another mod            | `minecraft:item/netherite_sword` |
| ends in a file extension | A file inside your `customgear/` folder | `textures/my_sword.png`          |
| neither                  | **Error** — nothing is guessed                  | `item/bundle`                    |

The third row matters. `item/bundle` could be a resource location missing its
namespace or a file missing its extension, so the mod refuses it and tells you
both valid forms instead of picking one.

> ⚠️ **Pointing at another mod creates a hard dependency.** That mod becomes
> **required** for your content to look right: without it the item shows the
> missing-texture checkerboard, and a 3D armor model declared this way simply
> won't render. Vanilla references (`minecraft:…`) are always safe. If you want
> your pack to stand on its own, ship the PNGs inside it.

## Mixing is allowed

Each value decides for itself, so one object can take some images from vanilla
and some from your own folder:

```json
{
  "texture": {
    "refs": {
      "top":    "textures/block/my_barrel_top.png",
      "bottom": "minecraft:block/barrel_bottom",
      "side":   "minecraft:block/barrel_side"
    }
  }
}
```

Leaving `texture` out entirely gives every slot its default placeholder.

## What a key points at

The same syntax means different things depending on what is being textured, and
this is the part worth reading twice:

| Content             | A reference names… | Written as                                  |
|---------------------|--------------------|---------------------------------------------|
| Block faces         | a texture          | `minecraft:block/stone`                     |
| Break particles     | a texture          | `minecraft:block/gold_block`                |
| Armor pieces        | a texture          | `minecraft:item/diamond_helmet`             |
| Armor layers        | a worn texture     | `othermod:their_armor`                      |
| Items and food      | a texture          | `minecraft:item/apple`                      |
| Fluids              | an atlas sprite    | `minecraft:block/lava_still`                |
| **Tools & weapons** | **a model**        | `minecraft:item/diamond_pickaxe`            |
| Shields             | a texture          | `minecraft:entity/shield_base_nopattern`    |
| Chests & shulkers   | a texture          | `minecraft:entity/chest/christmas`          |
| GeckoLib 3D armor   | a file, in full    | `othermod:geckolib/models/armor/their_armor.geo.json` |

Tools and weapons are the odd one out on purpose: inheriting a model brings that
item's display transforms along, which is why a referenced pickaxe sits in the
hand exactly like the one you pointed at. Writing a texture path there is
rejected with a message saying so. Shields are the exception among weapons:
they have no item model to inherit, so `shield` names a texture (see
[Shields](#shields)).

An armor layer names the worn texture by its bare name: `minecraft:diamond` is
`textures/entity/equipment/humanoid/diamond.png` for `layer_1` and
`humanoid_leggings/diamond.png` for `layer_2`. The longer forms of older
versions (`minecraft:models/armor/diamond_layer_1`) still work.

Everything except GeckoLib takes the **short form** — no `textures/`, no `.png`.
The model system adds both itself, so a full path resolves to nothing. Chests,
shulkers and shields accept either, since they are drawn without a model in the
way.

## Animated textures

Put a `.mcmeta` next to your PNG and both travel into the pack, exactly as they
would in an ordinary resource pack:

```
customgear/
  textures/
    my_fluid.png
    my_fluid.png.mcmeta
```

Without the `.mcmeta` an animated strip is stitched into a single cell and comes
out unrecognizable — which is what happens if you copy vanilla's lava texture
and forget its metadata.

## Texture Fields

| Field                | Type   | Description                                                                                                                                                               |
|----------------------|--------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `texture.refs`       | Map    | Texture values by key. Which keys are valid depends on the content type                                                                                                   |
| `armor_layers`       | Map    | (Armor sets only) `layer_1` and `layer_2` for the in-world armor texture. The special value `"transparent"` makes the armor invisible when worn, stats and effects intact |
| `texture.refs.all`   | String | (Simple blocks) One texture for all six faces                                                                                                                             |
| `texture.refs.<face>` | String | (Blocks and barrels) Per-face textures. Keys: `top`, `bottom`, `north`, `south`, `east`, `west`, `side`, `top_open`                                                      |
| `texture.refs.side`  | String | Shortcut: applies to `north`, `south`, `east`, `west` when they are not declared individually                                                                             |
| `texture.refs.particle` | String | (Blocks and containers) The texture the block breaks into. See [Blocks](blocks.md#break-particles)                                                      |
| `texture.refs.shield` | String | (Shields) The shield's texture, in vanilla's shield layout. See [Shields](#shields)                                                                       |
| `texture.refs.shield_particle` | String | (Shields) What the shield breaks into when it wears out. See [Shields](#shields)                                                                |
| `texture.refs.helmet_overlay` | String | (Armor sets) A texture over the whole screen while the helmet is worn. See [Helmet overlay](#helmet-overlay)                                     |

> **Everything goes in `refs`:** a single texture with the `all` key, or one per
> face with the face keys. The `faces` object and the `block` key of 1.0.0 were
> removed in 1.1.0 — see [Migration](migration.md).

## Bows and crossbows

The pulling frames are optional, and each one falls back on its own — a missing
frame uses vanilla's rather than freezing the animation:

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

Crossbows use `crossbow`, `crossbow_pulling_0` through `_2`, plus
`crossbow_arrow` and `crossbow_firework` for the loaded states.

## Shields

A shield is drawn with vanilla's 3D shield model, so its texture follows
vanilla's layout: a 64×64 image with the plate on the left (the front, then the
back) and the handle at the top right. The easiest start is a copy of
`minecraft:textures/entity/shield_base_nopattern.png`, painted over. A larger
square image (128×128, 256×256) works too.

```json
{
  "texture": {
    "refs": {
      "shield":          "textures/my_shield.png",
      "shield_particle": "minecraft:block/iron_block"
    }
  }
}
```

| Key               | Value                                                                                                                                       |
|-------------------|---------------------------------------------------------------------------------------------------------------------------------------------|
| `shield`          | The shield's texture: your PNG, or another texture with the same layout (`othermod:entity/their_shield`). Without it, vanilla's            |
| `shield_particle` | What it breaks into when it wears out: a block or item texture, short form (`minecraft:block/iron_block`), or your PNG. Without it, dark oak planks |

- **Transparent pixels are holes**, not black. Keep the plate whole, though:
  it is a box one pixel thick, so a hole has no walls and its edges look open
  from the side, and the model keeps its rectangle whatever you cut.
- **Banner patterns** paint over the front inside the rim, as on vanilla's
  shield, holes included: the rim, the back and the handle keep your texture.
  As with vanilla's shield, put the shield and a banner in the crafting grid
  to decorate it, when the shield says `"accepts_banners": true` (see
  [Weapons](weapons.md)).
- A reference with no texture behind it keeps vanilla's look and logs a
  warning. `minecraft:item/shield` is read as vanilla's shield, silently, as it
  always was.

The same keys work inside a `weapon_set`.

## Helmet overlay

`helmet_overlay` in an armor set's `refs` covers the screen with a texture
while its helmet is worn, the way the carved pumpkin does: a diving mask, a
visor, night-vision goggles.

```json
"texture": {
  "refs": {
    "helmet": "minecraft:item/iron_helmet",
    "helmet_overlay": "textures/diving_mask.png"
  }
}
```

- It is stretched to the whole screen, whatever its size, so draw it in the
  screen's proportions (vanilla's pumpkin blur is 256×256 and gets stretched
  too). Transparent pixels show the world; keep the middle clear.
- It shows in first person only, not through a spyglass, under the hotbar,
  and hides with F1, as the pumpkin's does.
- A file of yours (`textures/diving_mask.png`) or another mod's or vanilla's
  texture in the short form, as in every other key:
  `minecraft:misc/pumpkinblur`, `hybrid-aquatic:misc/diving_helmet_overlay`.
- A reference with no texture behind it draws nothing and logs a warning.
- `refs` may name only the overlay: the pieces then keep their default icons.

## 3D Armor Models (GeckoLib)

With [GeckoLib](https://www.curseforge.com/minecraft/mc-mods/geckolib) installed,
armor can render as a full 3D model when worn — horns, shoulder pads, capes,
even animations — instead of the flat vanilla layers.

Model your armor in [Blockbench](https://www.blockbench.net/) using the
**GeckoLib Animated Model** format, using the standard armor bone names
(`armorHead`, `armorBody`, `armorRightArm`, `armorLeftArm`, `armorRightLeg`,
`armorLeftLeg`, `armorRightBoot`, `armorLeftBoot`), then declare the exported
files in `texture.armor_3d`:

```json
{
  "texture": {
    "refs": {
      "helmet":     "textures/my_helmet_icon.png",
      "chestplate": "textures/my_chestplate_icon.png",
      "leggings":   "textures/my_leggings_icon.png",
      "boots":      "textures/my_boots_icon.png"
    },
    "armor_layers": {
      "layer_1": "textures/my_armor_layer_1.png",
      "layer_2": "textures/my_armor_layer_2.png"
    },
    "armor_3d": {
      "model":     "models/my_armor.geo.json",
      "texture":   "textures/my_armor_3d.png",
      "animation": "models/my_armor.animation.json"
    }
  }
}
```

| Field       | Required | Description                                                             |
|-------------|----------|-------------------------------------------------------------------------|
| `model`     | Yes      | The `.geo.json` exported from Blockbench                                |
| `texture`   | Yes      | PNG painted for that model's UV layout (not the item icon, not a layer) |
| `animation` | No       | `.animation.json`; without it the model is static                       |

These three take **full paths**, unlike everything else on this page. A file is
written as it sits in your folder, and a reference to another mod's model is
written out in full — `"othermod:geckolib/models/armor/their_armor.geo.json"`,
where GeckoLib 5 keeps models (animations go in `geckolib/animations/`). The
path of older versions, `"othermod:geo/armor/their_armor.geo.json"`, still
works; it names the same model.

Referencing another mod's model copies nothing, which is the point: it avoids
redistributing assets that are not yours. The cost is that the mod becomes
required for your armor to render.

**How the three texture systems combine:**

| Declared                                   | With GeckoLib | Without GeckoLib       |
|--------------------------------------------|---------------|------------------------|
| `armor_layers` only                        | Flat layers   | Flat layers            |
| `armor_layers` + `armor_3d`                | **3D model**  | Flat layers (fallback) |
| `armor_3d` only                            | **3D model**  | Vanilla iron layers    |
| `armor_layers: "transparent"` + `armor_3d` | **3D model**  | Invisible armor        |

> Always declare `armor_layers` alongside `armor_3d` — it is your safety net for
> instances without GeckoLib. Declaring only `armor_3d` will not break anything,
> but the armor falls back to the vanilla iron layers, which is almost never what
> you want. `refs` still controls the inventory icon, which is always 2D. The 3D
> model replaces the layers when active; they are never drawn together.

GeckoLib is an optional dependency: the mod runs fine without it. 3D rendering is
baked at registration — adding or removing `armor_3d` requires a restart.
