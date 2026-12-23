# Common Fields

| Field            | Type    | Description                                                                                                                                                                                               |
|------------------|---------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `id`             | String  | Unique identifier. Lowercase letters, numbers, and underscores only. 2–64 characters.                                                                                                                     |
| `type`           | String  | Item type (see Supported Types table)                                                                                                                                                                     |
| `names`          | Map     | Full item name per language, in any of the game's language codes (`en_us`, `fr_fr`, `ja_jp`...); without the player's, `en_us` is used (individual items only — sets use `piece_names`, `tool_names`, or `weapon_names`)                                                                                             |
| `enchantable`    | Boolean | Whether the item can be enchanted                                                                                                                                                                         |
| `enchantability` | Int     | Higher = better enchantments. Iron = 9, Gold = 25, Diamond = 10                                                                                                                                           |
| `repair_material` | String | What repairs the item at an anvil: an item ID (`"minecraft:diamond"`) or a tag with `#` (`"#c:gems/ruby"`). Each one gives back a quarter of the durability, as in vanilla. In a set it applies to every piece. Gear only (armor, tools, weapons, shields). Without it, only two of the same item can be combined |
| `tags`           | List    | Tags this content belongs to, WITHOUT `#` (e.g. `["c:ingots", "c:ingots/ruby"]`). Lets recipes that accept `#that_tag` use it. See [Tags](tags.md). Works on items, food, blocks, fluids and containers (not on sets) |
| `fire_resistant` | Boolean | The dropped item survives fire and lava, like netherite (on fluids: the filled bucket). Does not protect the wearer from fire. Requires restart                                                           |

## Effect Object

| Field       | Type   | Description                                                             |
|-------------|--------|-------------------------------------------------------------------------|
| `effect`    | String | Effect ID in `namespace:effect_name` format (e.g. `minecraft:strength`) |
| `amplifier` | Int    | Effect level minus 1, from 0 to 255. `0` = Level I, `1` = Level II, etc. The parser rejects anything outside that range, the most the game can save |

Another mod's effects work too (`othermod:some_effect`). If that mod is not
installed, the effect is skipped and the log says so once; the rest of the
definition still loads. Vanilla ids are checked when the pack loads, so a typo
in one is reported straight away.

In the mod's tooltips, levels are written as Roman numerals up to X and as plain
numbers from 11, where vanilla has no numeral left. Each player can change that
with `level_numerals` under `[tooltips]` in `config/customgear-client.toml`:
`MIXED` (the default), `ROMAN` (Roman numerals at every level: XI, XII…) or
`ARABIC` (plain numbers at every level). It is also in the mod's config screen
(the Config button in NeoForge's Mods list, or Mod Menu on Fabric), where the
change shows at once; edited by hand, the file is read when the game starts.
Vanilla's own enchantment and potion levels are not affected.

## Item ID Reference

| Type               | ID pattern                     | Example                       |
|--------------------|--------------------------------|-------------------------------|
| Armor set pieces   | `customgear:<set_id>_<piece>`  | `customgear:my_armor_helmet`  |
| Tool set tools     | `customgear:<set_id>_<tool>`   | `customgear:my_tools_pickaxe` |
| Weapon set weapons | `customgear:<set_id>_<weapon>` | `customgear:my_weapons_sword` |
| Individual items   | `customgear:<id>`              | `customgear:my_sword`         |
| Blocks             | `customgear:<id>`              | `customgear:my_ore`           |
| Fluid buckets      | `customgear:<id>_bucket`       | `customgear:my_fluid_bucket`  |
