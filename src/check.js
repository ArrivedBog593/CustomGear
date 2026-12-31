// The problems of a file. "error": the mod rejects the file, or skips the
// recipe or image. "warning": it loads, but something is ignored or replaced.
// They follow the mod's GearParser, UniversalParser and RecipeLoader.
//
// A problem is { path, level, text, vars }: text is a key of app/locales/, so
// the page can show it in any language.

import { activeFields, expand, keyDef, keysOf, struct, textureKeys, typeOf } from "./fields.js";
import { FORMATS, textureProblem } from "./formats.js";
import { VERSIONS, unknownId } from "./ids.js";
import { RULES } from "./rules.js";
import S from "./schema.js";
import { has, isObj } from "./util.js";

const isNumeric = v => typeof v === "number" || (typeof v === "string" && v.trim() !== "" && Number.isFinite(Number(v)));
const versions = { versions: VERSIONS.join(", ") };

/** The problems of a document. {@code files} is a map of the files in its pack. */
export function check(data, files) {
  const issues = [];
  const type = typeOf(data);
  if (!type) return issues;
  const say = (path, level, text, vars) => issues.push({ path, level, text, vars });
  const ctx = { root: data, type, isRoot: true };

  function text(def, v, path) {
    if (def.format === "texture" || def.format === "file" || def.format === "layer") {
      if (def.format === "layer" && v === "transparent") return;
      const p = textureProblem(v, files, { full: def.format === "file" });
      if (p) say(path, ...p);
      return;
    }
    const verdict = FORMATS[def.format || (def.type === "color" ? "color" : "")]?.(v) ?? true;
    if (verdict !== true) return say(path, def.severity || "error", verdict);
    if (unknownId(def, v, ctx.root)) {
      say(path, "warning", def.format === "effect" ? "check.unknownEffect" : "check.unknownId", versions);
    }
    if (def.format === "registry" && !S.enums.registry.includes(v.replace(/^minecraft:/, ""))) {
      say(path, "warning", "check.unknownRegistry");
    }
  }

  function walk(def, v, path, ctx) {
    def = expand(def);
    const level = def.severity || "error";
    if (v === undefined || v === null || v === "") {
      if (def.required) say(path, level, "check.missing");
      return;
    }
    switch (def.type) {
      case "string": case "color":
        if (typeof v === "object") return say(path, "error", "check.notText");
        return text(def, String(v), path);
      case "enum":
        if (!S.enums[def.enum].includes(v)) say(path, level, "check.notOption");
        return;
      case "bool":
        if (typeof v !== "boolean") say(path, "error", "check.notBool");
        return;
      case "int": case "float": {
        if (!isNumeric(v)) return say(path, "error", "check.notNumber");
        const n = Number(v);
        if (def.type === "int" && !Number.isInteger(n)) return say(path, "error", "check.notWhole");
        if (def.min !== undefined && n < def.min || def.max !== undefined && n > def.max) {
          say(path, level, def.max === undefined ? "check.min" : "check.range", { min: def.min, max: def.max });
        }
        return;
      }
      case "fall":
        if (typeof v === "number" ? v < 0 : !S.enums.fall_damage.includes(String(v).toLowerCase())) {
          say(path, level, "check.fallDamage");
        }
        return;
      case "pattern":
        if (!Array.isArray(v)) say(path, "error", "check.notRows");
        return;
      case "json":
        if (!isObj(v)) say(path, "error", "check.notObject");
        return;
      case "refs": {
        if (!isObj(v)) return say(path, "error", "check.notObject");
        const keys = textureKeys(ctx);
        for (const [k, ref] of Object.entries(v)) {
          const p = `${path}/${k}`;
          if (!keys.includes(k)) {
            say(p, ctx.root.type === "container" ? "error" : "warning", "check.textureKey");
          } else if (typeof ref !== "string") {
            say(p, "error", "check.notText");
          } else if (ref) {
            const own = ["shield", "shield_particle"].includes(k);
            const problem = textureProblem(ref, files, { full: ["shield", "single", "left", "right"].includes(k), model: ctx.type.modelTextures && !own });
            if (problem) say(p, ...problem);
          }
        }
        return;
      }
      case "list": {
        const items = Array.isArray(v) ? v : def.oneOrMany ? [v] : null;
        if (!items) return say(path, "error", "check.notList");
        if (def.required && !items.length) say(path, level, "check.missing");
        items.forEach((x, i) => walk({ ...def.of, required: true }, x, `${path}/${i}`, ctx));
        return;
      }
      case "map":
        if (!isObj(v)) return say(path, "error", "check.notObject");
        if (def.required && !Object.keys(v).length) say(path, level, "check.missing");
        for (const [k, x] of Object.entries(v)) {
          const verdict = k === "" ? "check.keyMissing" : FORMATS[def.keyFormat](k);
          if (verdict !== true) say(`${path}/${k}`, def.of.severity || (def.keyFormat === "language" ? "warning" : "error"), verdict);
          else if (unknownId(keyDef(def), k, ctx.root)) say(`${path}/${k}`, "warning", "check.unknownId", versions);
          walk({ ...def.of, required: true, severity: def.keyFormat === "language" ? "warning" : def.of.severity }, x, `${path}/${k}`, ctx);
        }
        return;
      case "keyed": {
        if (!isObj(v)) return say(path, "error", "check.notObject");
        const keys = keysOf(def, ctx);
        for (const [k, x] of Object.entries(v)) {
          if (keys.includes(k)) walk(def.of, x, `${path}/${k}`, { ...ctx, key: k });
          else say(`${path}/${k}`, "warning", "check.notOneOf", { names: keys.join(", ") });
        }
        return;
      }
      case "object": {
        if (def.shorthand && typeof v === "string") v = { [def.shorthand]: v };
        if (!isObj(v)) return say(path, "error", "check.notObject");
        fields(struct(def.struct), v, path, { ...ctx, isRoot: false });
      }
    }
  }

  function fields(st, v, path, ctx) {
    const active = activeFields(st, v, ctx);
    for (const k of active) walk(st.fields[k], v[k], `${path}/${k}`, ctx);
    for (const k of Object.keys(v)) {
      if (active.includes(k)) continue;
      const known = has(st.fields, k) || has(st.ignored, k);
      say(`${path}/${k}`, "warning", has(st.ignored, k) ? st.ignored[k]
        : known ? "check.uselessField"
        : "check.unknownField");
    }
    RULES[st.name]?.(v, (k, level, text, vars) => say(k ? `${path}/${k}` : path, level, text, vars), ctx);
  }

  fields(struct(type.struct), data, "", ctx);
  return issues;
}
