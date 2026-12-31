// The rules between fields that schema.js cannot say, by struct. say() takes the
// field, the level, the key of the text and its values.

import { isLocation } from "./formats.js";
import S from "./schema.js";
import { at, has, isObj } from "./util.js";

const filled = v => Array.isArray(v) ? v.length > 0 : isObj(v) && Object.keys(v).length > 0;

function recipeRules(r, say) {
  if (r.type === "shaped" && Array.isArray(r.pattern) && isObj(r.key)) {
    const rows = r.pattern;
    if (rows.length > 3 || rows.some(x => typeof x !== "string" || x.length < 1 || x.length > 3)) {
      return say("pattern", "error", "check.recipe.rows");
    }
    if (rows.some(x => x.length !== rows[0].length)) {
      say("pattern", "error", "check.recipe.rowLength");
    }
    const used = new Set(rows.join("").replaceAll(" ", ""));
    if (!used.size) say("pattern", "error", "check.missing");
    for (const c of used) if (!has(r.key, c)) say("pattern", "error", "check.recipe.noKey", { symbol: c });
    for (const c of Object.keys(r.key)) if (c.length === 1 && c !== " " && !used.has(c)) say(`key/${c}`, "error", "check.recipe.unusedKey");
  }
  if (r.type === "shapeless" && Array.isArray(r.ingredients) && r.ingredients.length > 9) {
    say("ingredients", "error", "check.recipe.tooMany");
  }
  if (r.cooking_time === 0) say("cooking_time", "warning", "check.recipe.zeroTime");
  if (r.cooking_time > 60) say("cooking_time", "warning", "check.recipe.longTime");
  if (r.type === "passthrough" && isObj(r.json)) {
    const inner = r.json.type;
    if (typeof inner !== "string" || !inner) say("json", "error", "check.recipe.noType");
    else if (!inner.includes(":") || !isLocation(inner)) say("json", "error", "check.recipe.badType");
  }
}

export const RULES = {
  RecipeData: recipeRules,
  Replacement: recipeRules,
  GearData(d, say) {
    const field = { armor_set: "pieces", tool_set: "tools", weapon_set: "weapons" }[d.type];
    if (field && !filled(d[field])) say(field, "warning", "check.gear.empty");
  },
  GearTextureData(d, say) {
    if (filled(d.armor_3d) && !filled(d.armor_layers)) say("armor_layers", "warning", "check.gear.noLayers");
  },
  ConditionalResistance(d, say) {
    if (!d.damage && !d.attacker) say("", "warning", "check.gear.resistance");
  },
  ItemData(d, say) {
    if (filled(d.worn_effects) && !filled(d.accessory_slots)) say("worn_effects", "warning", "check.item.notWorn");
  },
  MobDropsData(d, say) {
    if (!filled(d.entities)) say("entities", "warning", "check.drops.noMobs");
    const min = d.min ?? 1, max = d.max ?? 1;
    if (max < min) say("max", "error", "check.drops.maxBelowMin");
    else if (max === 0) say("max", "warning", "check.drops.zero");
    if (d.requires_player_kill === undefined) say("requires_player_kill", "warning", "check.drops.playerKill");
    if (d.looting_chance_bonus !== undefined && d.looting_chance_bonus !== 0.01 && d.looting_mode !== "chance") say("looting_chance_bonus", "warning", "check.drops.lootingMode");
  },
  AccessorySlotEntry(d, say) {
    if (d.icon !== undefined && d.size === undefined) say("icon", "warning", "check.slot.iconSize");
    if ((d.icon !== undefined || d.names !== undefined) && S.suggestions.slot.includes(d.slot)) {
      say("slot", "warning", "check.slot.known");
    }
  },
  BlockData(d, say) {
    if (d.directional === true && d.gravity === true) say("gravity", "warning", "check.block.gravity");
    if (d.directional === true && !at(d, "texture.refs.north")) say("directional", "warning", "check.block.north");
    if (d.type === "block" && has(at(d, "texture.refs") || {}, "block")) say("texture/refs/block", "error", "check.block.renamed");
  },
  ContainerContentData(d, say) {
    const c = isObj(d.container) ? d.container : {};
    if (c.slots > 128) say("container/slots", "warning", "check.container.slots");
    if (c.columns > c.slots) say("container/columns", "warning", "check.container.columns");
    if (c.type === "backpack" && c.keeps_contents === false) say("container/keeps_contents", "error", "check.container.keeps");
    if (c.type !== "backpack" && filled(c.accessory_slots)) say("container/accessory_slots", "error", "check.container.worn");
  },
  FluidData(d, say) {
    const refs = at(d, "texture.refs") || {};
    if (!refs.still !== !refs.flowing) say(refs.still ? "texture/refs/flowing" : "texture/refs/still", "error", "check.fluid.textures");
    if (d.color && d.allow_tint !== true) say("color", "warning", "check.fluid.tint");
    if (d.spread_distance > 16 && d.spread_distance <= 32) say("spread_distance", "warning", "check.fluid.spread");
    if (d.extinguishes_fire === true && (d.burns_entities ?? d.behavior === "lava")) say("extinguishes_fire", "warning", "check.fluid.burns");
  },
  TagPatchData(d, say) {
    if (!filled(d.values) && !filled(d.remove)) say("values", "error", "check.tagPatch.empty");
  },
  RecipePatchData(d, say) {
    if (!["add", "remove", "remove_output", "replace"].some(k => filled(d[k]))) say("", "error", "check.recipePatch.empty");
    if (filled(d.recipe_types) && !filled(d.remove_output)) say("recipe_types", "warning", "check.recipePatch.types");
  }
};
