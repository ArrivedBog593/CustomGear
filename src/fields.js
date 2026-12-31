// What the schema means: which fields a place has, and what a new value is.
// The texts are not here: a field only knows the keys of its texts.

import S from "./schema.js";
import { at, clone, has, isObj } from "./util.js";

/**
 * A field's definition, with "same" followed: the target's definition with this
 * one's keys on top. "texts" are the keys its texts may have, its own first.
 */
function resolve(struct, field) {
  const { same, ...own } = S.structs[struct].fields[field];
  const key = `field.${struct}.${field}`;
  if (!same) return { ...own, texts: [key] };
  const target = resolve(...same.split("."));
  return { ...target, ...own, texts: [key, ...target.texts] };
}

/** A struct with "extends" and "same" already applied. "ignored" gives the key of the text that says why. */
const structs = {};
export function struct(name) {
  if (structs[name]) return structs[name];
  const raw = S.structs[name];
  const parent = raw.extends ? struct(raw.extends) : { fields: {}, ignored: {} };
  const fields = { ...parent.fields };
  for (const key of Object.keys(raw.fields)) fields[key] = resolve(name, key);
  const ignored = Object.fromEntries((raw.ignored || []).map(k => [k, `ignored.${name}.${k}`]));
  return structs[name] = {
    name, fields,
    ignored: { ...parent.ignored, ...ignored },
    variants: raw.variants || parent.variants,
    starter: raw.starter || parent.starter
  };
}

export const typeOf = data => isObj(data) && typeof data.type === "string" && has(S.types, data.type) ? S.types[data.type] : null;

/** The fields of a struct that mean something in this place, in form order. */
export function activeFields(st, value, ctx) {
  let names = Object.keys(st.fields);
  if (ctx.isRoot) names = ctx.type.fields;
  else if (st.variants) {
    const v = isObj(value) ? value[st.variants.by] : undefined;
    const known = typeof v === "string" && v !== "by" && has(st.variants, v);
    names = known ? [...st.variants[v]] : [st.variants.by];
    if (known) for (const [k, d] of Object.entries(st.fields)) {
      if (d.allVariantsBut && !d.allVariantsBut.includes(v)) names.splice(1, 0, k);
    }
  }
  return names.filter(name => {
    const d = st.fields[name];
    if (d.onlyTypes && !d.onlyTypes.includes(ctx.root.type)) return false;
    if (d.onlyKeys && !d.onlyKeys.includes(ctx.key)) return false;
    if (d.notFor && d.notFor.values.includes(at(ctx.root, d.notFor.field))) return false;
    return !d.onlyFor || d.onlyFor.values.includes(at(ctx.root, d.onlyFor.field));
  });
}

export function textureKeys(ctx) {
  const by = ctx.type.texturesBy;
  if (!by) return ctx.type.textures || [];
  const kind = at(ctx.root, by.field);
  return typeof kind === "string" && kind !== "field" && has(by, kind) ? by[kind] : [];
}

/** The name of the fixed keys of a "keyed" field, in the schema's keySets. */
export const keySetOf = (def, ctx) => def.keysOfType ? ctx.type.keys : def.keys;
export const keysOf = (def, ctx) => S.keySets[keySetOf(def, ctx)] || [];

/** Definitions that are only another one under a shorter name. */
export function expand(def) {
  if (def.type === "names") return { ...def, type: "map", keyFormat: "language", of: { type: "string" } };
  if (def.type === "keyedNames") {
    return { ...def, type: "map", keyFormat: "language", of: { type: "keyed", keys: def.keys, inline: true, of: { type: "string" } } };
  }
  return def;
}

/** A map's key, seen as a field of its own. */
export const keyDef = def => ({ type: "string", format: def.keyFormat, ids: def.keyIds });

export function newValue(def, ctx) {
  def = expand(def);
  switch (def.type) {
    case "object": {
      if (def.shorthand) return "";
      return clone(struct(def.struct).starter || {});
    }
    case "list": return def.oneOrMany ? newValue(def.of, ctx) : [];
    case "keyed": case "map": case "json": return {};
    case "float": case "int": return 0;
    default: return "";
  }
}
