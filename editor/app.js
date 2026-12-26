"use strict";
// The editor of Custom Gear's JSON files. Everything it knows about the format
// is in schema.js; this file turns it into forms, checks and JSON.
//
// The document being edited is the parsed JSON itself, changed in place: what
// the editor does not know is never touched, and keys keep their order.
(() => {

const S = window.CG_SCHEMA;
const VANILLA = window.CG_VANILLA;
const DOCS_URL = "https://github.com/ArrivedBog593/CustomGear/blob/HEAD/docs/";
const STORE = "customgear-editor";

// ── Language ────────────────────────────────────────────────────────────────

const UI = {
  editor: "editor",
  new: "New",
  open: "Open",
  docs: "Documentation",
  translate: "Translate",
  noLanguage: "this language could not be loaded.",
  pickTitle: "What do you want to make?",
  openTitle: "Already have a JSON or a whole pack? Open the .json or the .zip, or drop it anywhere on this page. It stays in your browser: nothing is uploaded.",
  back: "Cancel",
  undo: "Undo",
  redo: "Redo",
  download: "Download",
  copy: "Copy",
  copied: "Copied.",
  copyFailed: "The browser did not allow copying.",
  editText: "Edit as text",
  apply: "Apply",
  cancel: "Cancel",
  close: "Close",
  closed: "Closed",
  remove: "Remove",
  add: "Add",
  addLanguage: "Add language",
  more: "More options",
  addIngredient: "Add ingredient",
  emptySlot: "empty",
  frames: "Animation frames",
  others: "Other fields in the file",
  othersHelp: "The mod does not read these here. They are kept as they are unless you change or remove them.",
  noProblems: "No problems found.",
  errors: "the mod would reject or skip this",
  default: "Default",
  yes: "Yes",
  no: "No",
  choose: "Choose…",
  level: "level",
  where: "Put it in",
  key: "Key",
  value: "Value",
  comments: "It has comments. They are kept only in the files you do not change here.",
  pack: "Pack",
  packName: "Name of the pack",
  packHelp: "Everything open here goes in one .zip. Images and models are kept in this browser until you close them.",
  packContent: "Content",
  packFiles: "Images and other files",
  noFiles: "None yet. Add them here, or with the button next to each texture.",
  downloadPack: "Download pack",
  wherePack: "Without unpacking it, put it in",
  addFiles: "Add files",
  replace: "Replace",
  upload: "Upload",
  unused: "nothing uses it",
  closeAll: "Close everything",
  closeAllAsk: "Close everything that is open? What you have not downloaded is lost.",
  packAsk: "There are files open already. What should happen to them?",
  packTogether: "Keep them, in the same pack",
  packReplace: "Close them",
  packBad: "could not be opened. It must be a normal .zip, without a password.",
  packEmpty: "has no Custom Gear files.",
  packRaw: "Kept as they are, because the editor has no form for them:",
  replaced: "Replaced",
  removed: "Removed",
  notPng: "is not a PNG image.",
  notUsable: "is not a file the mod uses.",
  noStorage: "This browser is not saving your work: download it before closing.",
  notObject: "is not a Custom Gear file: it must be a JSON object.",
  unknownType: "The editor has no form for this file, because its \"type\" is not one it knows. You can still edit it as text."
};
// The English text is the key of its translation, so a missing one shows in
// English. Each language is a file in lang/, loaded when it is chosen.
const LANGUAGES = window.CG_LANGUAGES;
let lang = "en";
let texts = {};

/** The text in the chosen language, with {0}, {1}... filled in. */
const T = (text, ...values) => (has(texts, text) && texts[text] || text).replace(/\{(\d)\}/g, (all, i) => i in values ? values[i] : all);
const t = text => text ? T(text) : "";
const ui = k => T(UI[k]);

/** The best match for the browser's languages: pt-BR takes pt-br, or else pt. */
function browserLanguage() {
  for (const wanted of navigator.languages || []) {
    const code = wanted.toLowerCase();
    for (const c of [code, code.split("-")[0]]) if (has(LANGUAGES, c)) return c;
  }
  return "en";
}

let wantedLanguage = "en";

/** Loads a language and shows it. A script, since a page opened from disk cannot fetch files. */
function chooseLanguage(code) {
  wantedLanguage = code;
  const show = found => { lang = found ? code : "en"; texts = found || {}; stamp++; render(); };
  if (code === "en" || has(window.CG_TEXTS, code)) return show(window.CG_TEXTS[code] || {});
  const script = document.createElement("script");
  script.src = `lang/${code}.js`;
  script.onload = script.onerror = () => {
    if (wantedLanguage !== code) return;
    show(window.CG_TEXTS[code]);
    if (lang !== code) toast(`lang/${code}.js: ${ui("noLanguage")}`);
  };
  document.head.append(script);
}

// ── Schema ──────────────────────────────────────────────────────────────────

const has = (o, k) => Object.prototype.hasOwnProperty.call(o, k);
const isObj = v => v !== null && typeof v === "object" && !Array.isArray(v);
const clone = v => JSON.parse(JSON.stringify(v));

/** Follows "same" links: the target's definition with this one's keys on top. */
function resolve(def) {
  if (!def.same) return def;
  const [struct, field] = def.same.split(".");
  const { same, ...own } = def;
  return { ...resolve(S.structs[struct].fields[field]), ...own };
}

/** Each struct with "extends" and "same" already applied. */
const structs = {};
function struct(name) {
  if (structs[name]) return structs[name];
  const raw = S.structs[name];
  const parent = raw.extends ? struct(raw.extends) : { fields: {}, ignored: {} };
  const fields = { ...parent.fields };
  for (const [key, def] of Object.entries(raw.fields)) fields[key] = resolve(def);
  return structs[name] = {
    name, fields,
    ignored: { ...parent.ignored, ...raw.ignored },
    variants: raw.variants || parent.variants,
    starter: raw.starter || parent.starter
  };
}

const typeOf = data => isObj(data) && typeof data.type === "string" && has(S.types, data.type) ? S.types[data.type] : null;
const at = (data, path) => path.split(".").reduce((o, k) => isObj(o) ? o[k] : undefined, data);

/** The fields of a struct that mean something in this place, in form order. */
function activeFields(st, value, ctx) {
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
    if (d.onlyFor && !d.onlyFor.values.includes(at(ctx.root, d.onlyFor.field))) return false;
    return true;
  });
}

function textureKeys(ctx) {
  const by = ctx.type.texturesBy;
  if (!by) return ctx.type.textures || [];
  const kind = at(ctx.root, by.field);
  return typeof kind === "string" && kind !== "field" && has(by, kind) ? by[kind] : [];
}

/** The fixed keys of a "keyed" field, with their labels. */
const keysOf = (def, ctx) => S.keySets[def.keysOfType ? ctx.type.keys : def.keys] || {};

/** Definitions that are only another one under a shorter name. */
function expand(def) {
  if (def.type === "names") return { ...def, type: "map", keyFormat: "language", of: { type: "string" } };
  if (def.type === "keyedNames") {
    return { ...def, type: "map", keyFormat: "language", of: { type: "keyed", keys: def.keys, inline: true, of: { type: "string" } } };
  }
  return def;
}

/** A map's key, seen as a field of its own. */
const keyDef = def => ({ type: "string", format: def.keyFormat, ids: def.keyIds });

function newValue(def, ctx) {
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

// ── The game's ids ──────────────────────────────────────────────────────────

/** "ids/item" → id → the versions that have it, or "" for all of them. */
const vanilla = Object.fromEntries(Object.entries(VANILLA).filter(([k]) => k !== "versions")
  .map(([k, list]) => [k, new Map(list.map(x => x.split("|")).map(([id, versions]) => [id.includes(":") ? id : "minecraft:" + id, versions || ""]))]));

/** What kind of id a field takes: "item", "effect"… or null. */
function kindOf(def, root) {
  if (def.ids === "registry") return at(root, "registry")?.replace?.(/^minecraft:/, "") ?? null;
  return def.ids || { item: "item", ingredient: "item", tag: "item", entity: "entity_type", effect: "effect" }[def.format] || null;
}

/** Whether a well written id is one the game does not have. Other mods' are never known. */
function unknownId(def, v, root) {
  const kind = kindOf(def, root);
  const isTag = def.format === "tag" || v.startsWith("#");
  const id = v.replace(/^#/, "");
  if (/^(all$|player:)|\*$/.test(id) || !/^(minecraft:|[^:]+$)/.test(id)) return false;
  const known = has(vanilla, `${isTag ? "tags" : "ids"}/${kind}`) && vanilla[`${isTag ? "tags" : "ids"}/${kind}`];
  return known && !known.has(id.includes(":") ? id : "minecraft:" + id);
}

/** The values to suggest, as [value, note]. Which ones depends on the field and, in a tag patch, on the registry. */
function suggestionsFor(def, root) {
  if (def.type === "fall") return S.enums.fall_damage.map(v => [v, ""]);
  if (def.format === "registry") return S.enums.registry.map(v => [v, ""]);
  if (has(S.suggestions, def.format)) return S.suggestions[def.format].map(v => [v, ""]);
  const kind = kindOf(def, root);
  const ids = [...vanilla[`ids/${kind}`] || []], tags = [...vanilla[`tags/${kind}`] || []];
  if (def.format === "tag") return tags;
  if (def.format === "ingredient" || def.format === "entity") ids.push(...tags.map(([id, note]) => ["#" + id, note]));
  if (def.format === "entity") ids.unshift(["all", ""], ["minecraft:*", ""]);
  return ids;
}

/** The id of the <datalist> with a field's suggestions, made the first time it is needed. */
function suggestionList(def, root) {
  const id = `dl-${def.type === "fall" ? "fall" : def.format}-${kindOf(def, root)}`;
  if (!$(id)) {
    const values = suggestionsFor(def, root);
    if (!values.length) return null;
    $("lists").append(h("datalist", { id }, values.map(([value, note]) => h("option", { value }, note))));
  }
  return id;
}

/** Gives a text box its suggestions when it is used: thousands of ids are not worth building before. */
function suggest(input, def) {
  const ending = assetOf(def);
  if (ending) {
    input.addEventListener("focus", () => {
      const id = "dl-files";
      $(id)?.remove();
      $("lists").append(h("datalist", { id }, [...files.keys()].filter(p => p.endsWith(ending)).map(value => h("option", { value }))));
      input.setAttribute("list", id);
    });
    return;
  }
  if (def.type !== "fall" && !["registry", "item", "ingredient", "tag", "entity", "effect"].includes(def.format) && !has(S.suggestions, def.format)) return;
  input.addEventListener("focus", () => {
    const id = suggestionList(def, doc().data);
    if (id) input.setAttribute("list", id); else input.removeAttribute("list");
  });
}

// ── JSON in and out ─────────────────────────────────────────────────────────

/** JSON.parse that also takes // and /* comments, as the mod does. */
function parseJson(text) {
  text = text.replace(/^\uFEFF/, "");
  try {
    return { value: JSON.parse(text), comments: false };
  } catch (first) {
    let comments = false;
    const bare = text.replace(/"(?:\\.|[^"\\\n])*"|\/\/[^\n]*|\/\*[\s\S]*?\*\//g, m => {
      if (m[0] === '"') return m;
      comments = true;
      return m.replace(/[^\n]/g, " ");
    });
    if (!comments) throw first;
    return { value: JSON.parse(bare), comments };
  }
}

const flat = v => v === null || typeof v !== "object";

/** Pretty JSON that keeps short lists and objects on one line. */
function format(v, indent = 0) {
  if (flat(v)) return JSON.stringify(v);
  const list = Array.isArray(v);
  const parts = list ? v.map(x => [null, x]) : Object.entries(v);
  if (!parts.length) return list ? "[]" : "{}";
  const pad = "  ".repeat(indent + 1);
  if (indent > 0 && parts.every(([, x]) => flat(x))) {
    const line = parts.map(([k, x]) => (list ? "" : JSON.stringify(k) + ": ") + JSON.stringify(x)).join(", ");
    if (line.length + indent * 2 <= 96) return list ? `[${line}]` : `{ ${line} }`;
  }
  const body = parts.map(([k, x]) => pad + (list ? "" : JSON.stringify(k) + ": ") + format(x, indent + 1)).join(",\n");
  return (list ? "[\n" : "{\n") + body + "\n" + "  ".repeat(indent) + (list ? "]" : "}");
}

// ── Checks ──────────────────────────────────────────────────────────────────
// "error": the mod rejects the file, or skips the recipe or image. "warning":
// it loads, but something is ignored or replaced. They follow GearParser,
// UniversalParser and RecipeLoader.

const LOCATION = /^([a-z0-9_.-]+:)?[a-z0-9_./-]+$/;
const isLocation = v => LOCATION.test(v);

const FORMATS = {
  contentId: v => /^[a-z][a-z0-9_]{1,63}$/.test(v) || T("Only lowercase letters, numbers and _, starting with a letter, 2 to 64 characters."),
  item: v => isLocation(v) || T("Not a valid ID. It looks like minecraft:diamond, in lowercase."),
  ingredient: v => isLocation(v.replace(/^#/, "")) || T("Not a valid ID. It looks like minecraft:diamond, or #minecraft:planks for a tag."),
  tag: v => isLocation(v.replace(/^#/, "")) || T("Not a valid tag. It looks like c:gems/ruby, in lowercase."),
  modid: v => /^[a-z0-9_.-]+$/.test(v) || T("Not a valid mod ID. It looks like create."),
  effect: v => isLocation(v) || T("Not a valid effect. It looks like minecraft:strength."),
  entity: v => v === "all" || /^player:./.test(v) || /^[a-z0-9_.-]+:\*$/.test(v) || isLocation(v.replace(/^#/, "")) || T("Not valid. Use a mob, #tag, mod:*, player:Name or all."),
  registry: v => /^(minecraft:)?[^:\s]+$/.test(v) || T("Only the game's own registries work: item, block, damage_type…"),
  slot: v => !v.includes("/") || /^[^/]*[^/\s][^/]*\/[^/]*[^/\s][^/]*$/.test(v) || T("One word (ring) or group/slot (hand/ring)."),
  symbol: v => (v.length === 1 && v !== " ") || T("The key must be exactly one character, and not a space."),
  language: v => /^[a-z0-9_]+$/.test(v) || T("A language code of the game, like en_us or es_mx."),
  color: v => /^\s*(#|0[xX])?([0-9a-fA-F]{6}|[0-9a-fA-F]{8})\s*$/.test(v) || T("Not a valid color, so it is ignored. Use 0xAARRGGBB or #RRGGBB.")
};

/** Mirrors TextureRef.kindOf. Returns an [level, message] or null. */
function textureProblem(v, { full = false, model = false } = {}) {
  if (v.includes(":")) {
    if (!isLocation(v)) return ["error", T("Not a valid reference. It looks like minecraft:item/apple, in lowercase.")];
    if (!full && (/:textures\//.test(v) || v.endsWith(".png"))) {
      return ["warning", model
        ? T("This names a model, not a texture: write it as minecraft:item/diamond_sword.")
        : T("Use the short form, without textures/ or .png.")];
    }
    return null;
  }
  if (v.lastIndexOf(".") > v.lastIndexOf("/")) {
    // Without a single file here, the user is only making the JSON.
    const path = cleanPath(v);
    if (!files.size || files.has(path)) return null;
    const other = [...files.keys()].find(p => p.toLowerCase() === path.toLowerCase());
    return ["warning", other ? T("In the pack it is {0}: capitals count.", other) : T("This file is not in the pack.")];
  }
  return ["error", T("Write minecraft:item/name for a game image, or folder/name.png for a file of yours.")];
}

const missing = () => T("This is missing.");
const isNumeric = v => typeof v === "number" || (typeof v === "string" && v.trim() !== "" && Number.isFinite(Number(v)));

/** The problems of an open document, worked out again only after a change. */
function issuesOf(d) {
  if (d.checked !== stamp || !d.issues) { d.issues = check(d.data); d.checked = stamp; }
  const id = d.data.id;
  if (typeof id !== "string" || !id || !docs.some(x => x !== d && x.data.id === id)) return [...d.issues];
  return [...d.issues, { path: "/id", level: "warning", text: T("Another file here has this id, and the mod loads only one of them.") }];
}

function check(data) {
  const issues = [];
  const type = typeOf(data);
  if (!type) return issues;
  const say = (path, level, text) => issues.push({ path, level, text });
  const ctx = { root: data, type, isRoot: true };

  function text(def, v, path) {
    if (def.format === "texture" || def.format === "file" || def.format === "layer") {
      if (def.format === "layer" && v === "transparent") return;
      const p = textureProblem(v, { full: def.format === "file" });
      if (p) say(path, ...p);
      return;
    }
    const verdict = FORMATS[def.format || (def.type === "color" ? "color" : "")]?.(v) ?? true;
    if (verdict !== true) return say(path, def.severity || "error", verdict);
    if (unknownId(def, v, ctx.root)) {
      say(path, "warning", def.format === "effect"
        ? T("Vanilla {0} has no effect with this name. Where it does not exist, the mod rejects the file.", VANILLA.versions.join(", "))
        : T("Vanilla {0} has nothing with this name. Check the spelling.", VANILLA.versions.join(", ")));
    }
    if (def.format === "registry" && !S.enums.registry.includes(v.replace(/^minecraft:/, ""))) {
      say(path, "warning", T("Not a registry the mod knows. Check the spelling."));
    }
  }

  function walk(def, v, path, ctx) {
    def = expand(def);
    const level = def.severity || "error";
    if (v === undefined || v === null || v === "") {
      if (def.required) say(path, level, missing());
      return;
    }
    switch (def.type) {
      case "string": case "color":
        if (typeof v === "object") return say(path, "error", T("This must be text."));
        return text(def, String(v), path);
      case "enum":
        if (!S.enums[def.enum].includes(v)) say(path, level, T("Not a value the mod knows."));
        return;
      case "bool":
        if (typeof v !== "boolean") say(path, "error", T("This must be true or false."));
        return;
      case "int": case "float": {
        if (!isNumeric(v)) return say(path, "error", T("This must be a number."));
        const n = Number(v);
        if (def.type === "int" && !Number.isInteger(n)) return say(path, "error", T("This must be a whole number."));
        if (def.min !== undefined && n < def.min || def.max !== undefined && n > def.max) {
          say(path, level, def.max === undefined ? T("The minimum is {0}.", def.min)
            : T("It goes from {0} to {1}.", def.min, def.max));
        }
        return;
      }
      case "fall":
        if (typeof v === "number" ? v < 0 : !S.enums.fall_damage.includes(String(v).toLowerCase())) {
          say(path, level, T("Use water, lava, none or a number of blocks."));
        }
        return;
      case "pattern":
        if (!Array.isArray(v)) say(path, "error", T("This must be a list of rows."));
        return;
      case "json":
        if (!isObj(v)) say(path, "error", T("This must be a JSON object: { … }."));
        return;
      case "refs": {
        if (!isObj(v)) return say(path, "error", T("This must be a JSON object: { … }."));
        const keys = textureKeys(ctx);
        for (const [k, ref] of Object.entries(v)) {
          const p = `${path}/${k}`;
          if (!keys.includes(k)) {
            say(p, ctx.root.type === "container" ? "error" : "warning", T("This image key means nothing here."));
          } else if (typeof ref !== "string") {
            say(p, "error", T("This must be text."));
          } else if (ref) {
            const own = ["shield", "shield_particle"].includes(k);
            const problem = textureProblem(ref, { full: ["shield", "single", "left", "right"].includes(k), model: ctx.type.modelTextures && !own });
            if (problem) say(p, ...problem);
          }
        }
        return;
      }
      case "list": {
        const items = Array.isArray(v) ? v : def.oneOrMany ? [v] : null;
        if (!items) return say(path, "error", T("This must be a list: [ … ]."));
        if (def.required && !items.length) say(path, level, missing());
        items.forEach((x, i) => walk({ ...def.of, required: true }, x, `${path}/${i}`, ctx));
        return;
      }
      case "map":
        if (!isObj(v)) return say(path, "error", T("This must be a JSON object: { … }."));
        if (def.required && !Object.keys(v).length) say(path, level, missing());
        for (const [k, x] of Object.entries(v)) {
          const verdict = k === "" ? T("The key is missing.") : FORMATS[def.keyFormat](k);
          if (verdict !== true) say(`${path}/${k}`, def.of.severity || (def.keyFormat === "language" ? "warning" : "error"), verdict);
          else if (unknownId(keyDef(def), k, ctx.root)) say(`${path}/${k}`, "warning", T("Vanilla {0} has nothing with this name. Check the spelling.", VANILLA.versions.join(", ")));
          walk({ ...def.of, required: true, severity: def.keyFormat === "language" ? "warning" : def.of.severity }, x, `${path}/${k}`, ctx);
        }
        return;
      case "keyed": {
        if (!isObj(v)) return say(path, "error", T("This must be a JSON object: { … }."));
        const keys = keysOf(def, ctx);
        for (const [k, x] of Object.entries(v)) {
          if (has(keys, k)) walk(def.of, x, `${path}/${k}`, { ...ctx, key: k });
          else say(`${path}/${k}`, "warning", T("Not one of {0}, so it is ignored.", Object.keys(keys).join(", ")));
        }
        return;
      }
      case "object": {
        if (def.shorthand && typeof v === "string") v = { [def.shorthand]: v };
        if (!isObj(v)) return say(path, "error", T("This must be a JSON object: { … }."));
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
      say(`${path}/${k}`, "warning", has(st.ignored, k) ? t(st.ignored[k])
        : known ? T("This does nothing here.")
        : T("The mod does not know this field. Is it a typo?"));
    }
    RULES[st.name]?.(v, (k, level, msg) => say(k ? `${path}/${k}` : path, level, msg), ctx);
  }

  fields(struct(type.struct), data, "", ctx);
  return issues;
}

const filled = v => Array.isArray(v) ? v.length > 0 : isObj(v) && Object.keys(v).length > 0;

function recipeRules(r, say) {
  if (r.type === "shaped" && Array.isArray(r.pattern) && isObj(r.key)) {
    const rows = r.pattern;
    if (rows.length > 3 || rows.some(x => typeof x !== "string" || x.length < 1 || x.length > 3)) {
      return say("pattern", "error", T("Up to 3 rows, each 1 to 3 characters long."));
    }
    if (rows.some(x => x.length !== rows[0].length)) {
      say("pattern", "error", T("All rows must be the same length. Fill with spaces."));
    }
    const used = new Set(rows.join("").replaceAll(" ", ""));
    if (!used.size) say("pattern", "error", missing());
    for (const c of used) if (!has(r.key, c)) say("pattern", "error", T("The pattern uses {0}, but nothing says what it is.", c));
    for (const c of Object.keys(r.key)) if (c.length === 1 && c !== " " && !used.has(c)) say(`key/${c}`, "error", T("The pattern does not use this one, and the mod skips the recipe."));
  }
  if (r.type === "shapeless" && Array.isArray(r.ingredients) && r.ingredients.length > 9) {
    say("ingredients", "error", T("A crafting table only holds 9."));
  }
  if (r.cooking_time === 0) say("cooking_time", "warning", T("0 counts as not set."));
  if (r.cooking_time > 60) say("cooking_time", "warning", T("More than a minute. This is in seconds: divide vanilla's ticks by 20."));
  if (r.type === "passthrough" && isObj(r.json)) {
    const inner = r.json.type;
    if (typeof inner !== "string" || !inner) say("json", "error", T("It needs its own \"type\", like create:mixing."));
    else if (!inner.includes(":") || !isLocation(inner)) say("json", "error", T("Its \"type\" must look like create:mixing."));
  }
}

const RULES = {
  RecipeData: recipeRules,
  Replacement: recipeRules,
  GearData(d, say) {
    const field = { armor_set: "pieces", tool_set: "tools", weapon_set: "weapons" }[d.type];
    if (field && !filled(d[field])) say(field, "warning", T("Without any, the set creates nothing."));
  },
  GearTextureData(d, say) {
    if (filled(d.armor_3d) && !filled(d.armor_layers)) say("armor_layers", "warning", T("Without GeckoLib, this armor would look like vanilla iron. Give it worn textures too."));
  },
  ConditionalResistance(d, say) {
    if (!d.damage && !d.attacker) say("", "warning", T("It needs an attacker, a damage type or both."));
  },
  ItemData(d, say) {
    if (filled(d.worn_effects) && !filled(d.accessory_slots)) say("worn_effects", "warning", T("Without accessory slots it cannot be worn, so these never apply."));
  },
  MobDropsData(d, say) {
    if (!filled(d.entities)) say("entities", "warning", T("Without mobs, this drop is off."));
    const min = d.min ?? 1, max = d.max ?? 1;
    if (max < min) say("max", "error", T("It is lower than the minimum."));
    else if (max === 0) say("max", "warning", T("With 0 and 0 nothing ever drops."));
    if (d.requires_player_kill === undefined) say("requires_player_kill", "warning", T("Choose one: left out it counts as no, and the log says so every time."));
    if (d.looting_chance_bonus !== undefined && d.looting_chance_bonus !== 0.01 && d.looting_mode !== "chance") say("looting_chance_bonus", "warning", T("Only applies with looting_mode chance."));
  },
  AccessorySlotEntry(d, say) {
    if (d.icon !== undefined && d.size === undefined) say("icon", "warning", T("The icon does nothing without a size."));
    if ((d.icon !== undefined || d.names !== undefined) && S.suggestions.slot.includes(d.slot)) {
      say("slot", "warning", T("This slot already has a name and an icon, so yours are ignored."));
    }
  },
  BlockData(d, say) {
    if (d.directional === true && d.gravity === true) say("gravity", "warning", T("Not compatible with facing the player."));
    if (d.directional === true && !at(d, "texture.refs.north")) say("directional", "warning", T("It needs the north image, which is its front."));
    if (d.type === "block" && has(at(d, "texture.refs") || {}, "block")) say("texture/refs/block", "error", T("Renamed to all in 1.1.0."));
  },
  ContainerContentData(d, say) {
    const c = isObj(d.container) ? d.container : {};
    if (c.slots > 128) say("container/slots", "warning", T("Above 128, moving that many at once disconnects the player."));
    if (c.columns > c.slots) say("container/columns", "warning", T("More than there are slots."));
    if (c.type === "backpack" && c.keeps_contents === false) say("container/keeps_contents", "error", T("A backpack always keeps its contents."));
    if (c.type !== "backpack" && filled(c.accessory_slots)) say("container/accessory_slots", "error", T("Only a backpack can be worn, and the mod rejects the file."));
  },
  FluidData(d, say) {
    const refs = at(d, "texture.refs") || {};
    if (!refs.still !== !refs.flowing) say(refs.still ? "texture/refs/flowing" : "texture/refs/still", "error", T("A fluid needs both still and flowing, or neither."));
    if (d.color && d.allow_tint !== true) say("color", "warning", T("It is ignored until you turn on the tint."));
    if (d.spread_distance > 16 && d.spread_distance <= 32) say("spread_distance", "warning", T("Above 16 a single source fills many blocks and costs performance."));
    if (d.extinguishes_fire === true && (d.burns_entities ?? d.behavior === "lava")) say("extinguishes_fire", "warning", T("It also burns, and burning wins."));
  },
  TagPatchData(d, say) {
    if (!filled(d.values) && !filled(d.remove)) say("values", "error", T("Add or take out at least one thing."));
  },
  RecipePatchData(d, say) {
    if (!["add", "remove", "remove_output", "replace"].some(k => filled(d[k]))) say("", "error", T("Add, remove or replace at least one recipe."));
    if (filled(d.recipe_types) && !filled(d.remove_output)) say("recipe_types", "warning", T("Only limits the field above, which is empty."));
  }
};

// ── Documents ───────────────────────────────────────────────────────────────

let docs = [];       // { uid, file, data, past, future }
let current = null;  // uid of the open one
let screen = "doc"; // or "new", the list of types, or "pack"
let asText = null;   // the text being edited in the JSON panel, or null
let nextUid = 1;
let storageWarned = false;

const doc = () => docs.find(d => d.uid === current);

function addDoc(data, file, source) {
  const d = { uid: nextUid++, file: file || null, data, source, past: [], future: [] };
  docs.push(d);
  show(d.uid);
}

function show(uid) {
  current = uid;
  screen = "doc";
  asText = null;
  drafts.clear();
  render();
  window.scrollTo(0, 0);
}

function fileName(d) {
  if (d.file) return d.file.split("/").pop();
  const name = typeof d.data.id === "string" && d.data.id ? d.data.id
    : typeof d.data.tag === "string" && d.data.tag ? "tag_" + d.data.tag : String(d.data.type || "custom_gear");
  return name.replace(/[^a-zA-Z0-9_.-]+/g, "_") + ".json";
}

function save() {
  try {
    localStorage.setItem(STORE, JSON.stringify({ lang: wantedLanguage, current, packName, docs: docs.map(({ uid, file, data, source }) => ({ uid, file, data, source })) }));
  } catch {
    if (!storageWarned) toast(ui("noStorage"));
    storageWarned = true;
  }
}

function load() {
  try {
    const s = JSON.parse(localStorage.getItem(STORE));
    if (!s) return;
    if (has(LANGUAGES, s.lang)) wantedLanguage = s.lang;
    if (typeof s.packName === "string") packName = s.packName;
    docs = (s.docs || []).filter(d => isObj(d.data)).map((d, i) => ({ uid: i + 1, file: d.file, data: d.data, source: d.source, past: [], future: [], was: d.uid }));
    nextUid = docs.length + 1;
    current = (docs.find(d => d.was === s.current) || docs[0])?.uid ?? null;
  } catch { /* nothing saved, or not readable: start empty */ }
}

/** Opens anything the user picks or drops: packs, JSON, images and models. */
async function openFiles(list) {
  let json = false;
  for (const file of list) {
    const name = file.name;
    try {
      if (/\.zip$/i.test(name)) { await openPack(file); continue; }
      if (ASSET.test(name)) { await addAsset(file); continue; }
      if (!/\.json$/i.test(name)) { toast(`${name} ${ui("notUsable")}`); continue; }
      const text = await file.text();
      const { value, comments } = parseJson(text);
      if (!isObj(value)) { toast(`${name} ${ui("notObject")}`); continue; }
      addDoc(value, name, comments ? text : undefined);
      json = true;
      if (comments) toast(ui("comments"));
    } catch (e) {
      toast(`${name}: ${e.message}`);
    }
  }
  if (!json) render();
}

/** The JSON to write: the original text while nothing changed, so its comments survive. */
function textOf(d) {
  if (d.source) {
    try { if (JSON.stringify(parseJson(d.source).value) === JSON.stringify(d.data)) return d.source; } catch { /* write it anew */ }
  }
  return format(d.data) + "\n";
}

// ── The pack ────────────────────────────────────────────────────────────────
// The open documents plus the files they use, with their paths in the zip.
// Files are kept in IndexedDB: localStorage is too small for images.

const ASSET = /\.(png|png\.mcmeta|geo\.json|animation\.json)$/i;
let packName = "";
const files = new Map();   // path → Uint8Array
const urls = new Map();    // path → object URL, for the previews
let stamp = 0;             // changes whenever every document must be checked again

/** A path as the mod resolves it: "/a/./b/../c.png" → "a/c.png" */
function cleanPath(path) {
  const out = [];
  for (const part of path.replaceAll("\\", "/").split("/")) {
    if (part === "..") out.pop(); else if (part && part !== ".") out.push(part);
  }
  return out.join("/");
}

let database;
const openDatabase = () => database ??= new Promise((done, fail) => {
  const request = indexedDB.open(STORE, 1);
  request.onupgradeneeded = () => request.result.createObjectStore("files");
  request.onsuccess = () => done(request.result);
  request.onerror = () => fail(request.error);
});

/** Runs one change on the stored files. The page keeps working without storage. */
async function stored(mode, use) {
  try {
    const db = await openDatabase();
    return await new Promise((done, fail) => {
      const transaction = db.transaction("files", mode);
      const result = use(transaction.objectStore("files"));
      transaction.oncomplete = () => done(result);
      transaction.onerror = transaction.onabort = () => fail(transaction.error);
    });
  } catch {
    if (!storageWarned) toast(ui("noStorage"));
    storageWarned = true;
  }
}

function setFile(path, bytes) {
  if (urls.has(path)) { URL.revokeObjectURL(urls.get(path)); urls.delete(path); }
  if (bytes) files.set(path, bytes); else files.delete(path);
  stamp++;
  return stored("readwrite", s => { if (bytes) s.put(bytes, path); else s.delete(path); });
}

async function loadFiles() {
  const found = await stored("readonly", s => ({ keys: s.getAllKeys(), values: s.getAll() }));
  if (!found?.keys.result.length) return;
  found.keys.result.forEach((path, i) => { if (!files.has(path)) files.set(path, found.values.result[i]); });
  stamp++;
  render();
}

const isPng = bytes => [0x89, 0x50, 0x4e, 0x47].every((b, i) => bytes[i] === b);
const sameBytes = (a, b) => a.length === b.length && a.every((x, i) => x === b[i]);

function previewUrl(path) {
  if (!files.has(path) || !isPng(files.get(path))) return null;
  if (!urls.has(path)) urls.set(path, URL.createObjectURL(new Blob([files.get(path)], { type: "image/png" })));
  return urls.get(path);
}

/** "a/b.png" → "a/b_2.png" until nothing has that path. */
function freePath(path, taken) {
  const [, start, end] = path.match(/^(.*?)(\.[^/]*)?$/);
  let free = path;
  for (let i = 2; taken(free); i++) free = `${start}_${i}${end || ""}`;
  return free;
}

/**
 * Adds an image or model from the user's computer and returns its path. It
 * takes the place of {@code instead}, or of a file with the same name; with
 * {@code keep}, that other file stays, since another item may be using it.
 */
async function addAsset(file, { instead, keep } = {}) {
  const bytes = new Uint8Array(await file.arrayBuffer());
  if (/\.png$/i.test(file.name) && !isPng(bytes)) { toast(`${file.name} ${ui("notPng")}`); return null; }
  const folder = /\.(png|mcmeta)$/i.test(file.name) ? "textures/" : "models/";
  const same = [...files.keys()].filter(p => p.split("/").pop() === file.name);
  let path = instead || (same.length === 1 ? same[0] : folder + file.name);
  if (!instead && files.has(path) && !sameBytes(files.get(path), bytes)) {
    if (keep) path = freePath(path, p => files.has(p));
    else toast(`${ui("replaced")}: ${path}`);
  }
  await setFile(path, bytes);
  return path;
}

async function openPack(file) {
  let entries;
  try {
    entries = await window.CG_ZIP.read(await file.arrayBuffer());
  } catch {
    toast(`${file.name} ${ui("packBad")}`);
    return;
  }
  const fresh = [], assets = [], raw = [];
  let comments = false;
  for (const [name, bytes] of entries) {
    const path = cleanPath(name);
    if (!path || /(^|\/)(__MACOSX\/|\.DS_Store$)/.test(path)) continue;
    if (/\.json$/i.test(path) && !ASSET.test(path)) {
      try {
        const text = new TextDecoder().decode(bytes);
        const parsed = parseJson(text);
        if (typeOf(parsed.value)) {
          fresh.push({ file: path, data: parsed.value, source: parsed.comments ? text : undefined });
          comments ||= parsed.comments;
          continue;
        }
      } catch { /* kept as it is */ }
      raw.push(path);
    }
    assets.push([path, bytes]);
  }
  if (!fresh.length) { toast(`${file.name} ${ui("packEmpty")}`); return; }
  if (docs.length || files.size) {
    const answer = await ask(ui("packAsk"), [["together", ui("packTogether")], ["replace", ui("packReplace")]]);
    if (!answer) return;
    if (answer === "replace") closeEverything();
  }
  packName ||= file.name.replace(/\.zip$/i, "");
  const replaced = assets.filter(([p, bytes]) => files.has(p) && !sameBytes(files.get(p), bytes)).map(([p]) => p);
  for (const [path, bytes] of assets) setFile(path, bytes);
  fresh.sort((a, b) => a.file < b.file ? -1 : 1);
  for (const d of fresh) docs.push({ uid: nextUid++, past: [], future: [], ...d });
  current ??= docs[0].uid;
  showPack();
  const notes = [replaced.length && `${ui("replaced")}: ${replaced.join(", ")}`, raw.length && `${ui("packRaw")} ${raw.join(", ")}`, comments && ui("comments")];
  if (notes.some(Boolean)) toast(notes.filter(Boolean).join(" "));
}

function closeEverything() {
  for (const url of urls.values()) URL.revokeObjectURL(url);
  urls.clear();
  files.clear();
  stored("readwrite", s => { s.clear(); });
  docs = [];
  current = null;
  packName = "";
  asText = null;
  drafts.clear();
  stamp++;
}

function showPack() {
  screen = "pack";
  asText = null;
  render();
  window.scrollTo(0, 0);
}

/** Every document and file with its path, ready for the zip. */
function packEntries() {
  const taken = new Set(files.keys());
  const entries = docs.map(d => {
    const path = freePath(cleanPath(d.file || fileName(d)), p => taken.has(p));
    taken.add(path);
    return [path, new TextEncoder().encode(textOf(d))];
  });
  return [...entries, ...files].sort(([a], [b]) => a < b ? -1 : 1);
}

const packFile = () => (packName.trim().replace(/\.zip$/i, "").replace(/[\\/:*?"<>|]+/g, "_") || "my_pack") + ".zip";

async function downloadPack() {
  saveAs(await window.CG_ZIP.write(packEntries()), packFile());
  toast(`${ui("wherePack")} .minecraft/customgear/packs/`);
}

/** Paths that some document names, wherever it does. */
function usedPaths() {
  const used = new Set();
  const visit = v => {
    if (typeof v === "string") { if (v.includes(".")) used.add(cleanPath(v)); }
    else if (v !== null && typeof v === "object") Object.values(v).forEach(visit);
  };
  docs.forEach(d => visit(d.data));
  return used;
}

/** A question with one button per answer. Resolves to the answer, or null if closed. */
function ask(question, answers) {
  return new Promise(done => {
    const dialog = h("dialog", { onclose() { dialog.remove(); done(dialog.returnValue || null); } },
      h("p", null, question),
      h("div.bar", null, answers.map(([value, label]) => h("button", { type: "button", onclick: () => dialog.close(value) }, label)),
        h("button", { type: "button", onclick: () => dialog.close("") }, ui("cancel"))));
    document.body.append(dialog);
    dialog.showModal();
  });
}

/** Lets the user choose one file. */
function chooseFile(accept, use) {
  const input = h("input", { type: "file", accept, onchange() { if (input.files.length) use(input.files[0]); } });
  input.click();
}

// ── Editing ─────────────────────────────────────────────────────────────────
// A node is a place in the document, looked up every time, so a control stays
// valid while the objects around it come and go.

function put(o, key, v, order) {
  if (v === undefined) { delete o[key]; return; }
  if (Array.isArray(o) || has(o, key) || !order || !order.includes(key)) { o[key] = v; return; }
  // A new key goes where the form shows it, not at the end of the file.
  const before = order.slice(0, order.indexOf(key));
  const entries = Object.entries(o);
  let i = entries.length;
  while (i > 0 && !before.includes(entries[i - 1][0]) && order.includes(entries[i - 1][0])) i--;
  entries.splice(i, 0, [key, v]);
  for (const k of Object.keys(o)) delete o[k];
  for (const [k, x] of entries) o[k] = x;
}

const rootNode = () => ({ path: "", get: () => doc().data, set: v => { if (v !== undefined) doc().data = v; } });

function child(parent, key, order) {
  return {
    parent, path: `${parent.path}/${key}`,
    get() { const o = parent.get(); return o !== null && typeof o === "object" ? o[key] : undefined; },
    set(v) {
      let o = parent.get();
      if (o === null || typeof o !== "object") { if (v === undefined) return; o = {}; }
      put(o, key, v, order);
      parent.set(parent.prune && isObj(o) && !Object.keys(o).length ? undefined : o);
    }
  };
}

/** A list that may be written as its only entry ("oneOrMany"). */
function listNode(node) {
  return {
    path: node.path,
    get() { const v = node.get(); return v === undefined || v === null ? [] : Array.isArray(v) ? v : [v]; },
    set(list, oneOrMany) {
      const raw = node.get();
      if (!list.length) node.set(undefined);
      else node.set(oneOrMany && list.length === 1 && !(Array.isArray(raw) && raw.length === 1) ? list[0] : list);
    }
  };
}

function itemNode(node, i) {
  return {
    path: `${node.path}/${i}`,
    get() { const v = node.get(); return Array.isArray(v) ? v[i] : v; },
    set(v) { const list = node.get(); if (Array.isArray(list)) { list[i] = v; node.set(list); } else node.set(v); }
  };
}

/** An entry written as plain text when only its main field is set. */
function shorthandNode(node, main) {
  return {
    path: node.path,
    get() { const v = node.get(); return typeof v === "string" ? { [main]: v } : v; },
    set(v) { node.set(isObj(v) && Object.keys(v).every(k => k === main) ? v[main] ?? "" : v); }
  };
}

let lastEdit = { path: null, time: 0 };

/** Every change goes through here: undo step, change, refresh. */
function edit(path, change, rebuild) {
  const d = doc();
  const now = Date.now();
  if (rebuild || lastEdit.path !== path || now - lastEdit.time > 1500) {
    d.past.push(JSON.stringify(d.data));
    if (d.past.length > 200) d.past.shift();
  }
  lastEdit = { path: rebuild ? null : path, time: now };
  d.future = [];
  change();
  d.issues = null;
  if (rebuild) render(); else refresh();
}

function travel(from, to) {
  const d = doc();
  if (!d || !d[from].length) return;
  d[to].push(JSON.stringify(d.data));
  d.data = JSON.parse(d[from].pop());
  d.issues = null;
  lastEdit.path = null;
  drafts.clear();
  asText = null;
  render();
}

// ── Building the form ───────────────────────────────────────────────────────

/** h("div.a", { onclick }, child, "text"): an element. */
function h(tag, props, ...kids) {
  const [name, ...classes] = tag.split(".");
  const el = document.createElement(name);
  if (classes.length) el.className = classes.join(" ");
  for (const [k, v] of Object.entries(props || {})) {
    if (v === undefined || v === null || v === false) continue;
    if (k.startsWith("on") || k in el && k !== "list") el[k] = v; else el.setAttribute(k, v);
  }
  el.append(...kids.flat().filter(x => x !== null && x !== undefined && x !== false));
  return el;
}

const $ = id => document.getElementById(id);
const rows = new Map();      // path → the row that shows its problems
const drafts = new Map();    // path → JSON text that does not parse yet
const opened = new Set();    // paths of the open "more options"
const idOf = path => "f" + path.replace(/[^a-zA-Z0-9_/-]/g, c => "." + c.charCodeAt(0));

function defaultText(def) {
  if (def.defaultLabel) return `${ui("default")}: ${t(def.defaultLabel)}`;
  if (def.default === undefined) return "";
  return `${ui("default")}: ${typeof def.default === "boolean" ? ui(def.default ? "yes" : "no") : def.default}`;
}

/** Whether the simple control can show the value; if not, it is edited as JSON. */
const fits = (def, v) => {
  if (v === undefined || v === null) return true;
  switch (def.type) {
    case "object": return isObj(v) || (!!def.shorthand && typeof v === "string");
    case "keyed": case "map": case "refs": return isObj(v);
    case "list": return Array.isArray(v) || (!!def.oneOrMany && isObj(v));
    case "pattern": case "json": return true;
    default: return typeof v !== "object";
  }
};

const isBlock = def => ["object", "keyed", "map", "list", "refs", "json"].includes(def.type);

function control(def, node, ctx, opts = {}) {
  def = expand(def);
  if (!fits(def, node.get())) return rawEditor(node);
  switch (def.type) {
    case "object": return objectFields(def, node, ctx);
    case "keyed": return keyedFields(def, node, ctx);
    case "map": return mapFields(def, node, ctx);
    case "list": return listFields(def, node, ctx);
    case "refs": return refFields(node, ctx);
    case "json": return rawEditor(node);
    case "pattern": return rawEditor(node);
    case "bool": case "enum": return choice(def, node, opts);
    case "int": return def.choices ? choice(def, node, opts) : textInput(def, node, opts);
    default: return textInput(def, node, opts);
  }
}

/** The ending of the pack files a field takes, or null: ".png", ".geo.json"… */
const assetOf = def => def.asset || { texture: ".png", layer: ".png", file: def.example?.match(/\.[^/]*$/)?.[0] }[def.format] || null;

function textInput(def, node, { keep, label } = {}) {
  const number = def.type === "int" || def.type === "float";
  const v = node.get();
  const extra = [];
  const read = raw => {
    if (raw === "" || (number && raw.trim() === "")) return keep ? (number ? null : "") : undefined;
    if (number || def.type === "fall") {
      const n = raw.trim().replace(",", ".");
      if (/^[+-]?(\d+\.?\d*|\.\d+)(e[+-]?\d+)?$/i.test(n)) return Number(n);
    }
    return raw;
  };
  const input = h("input", {
    id: idOf(node.path), type: "text", value: v === undefined || v === null ? "" : String(v),
    placeholder: defaultText(def) || (def.example ? `${T("e.g.")} ${def.example}` : ""),
    inputMode: number ? "decimal" : undefined, "aria-label": label,
    autocomplete: "off", spellcheck: false,
    oninput() { edit(node.path, () => node.set(read(input.value))); update(); }
  });
  suggest(input, def);
  let update = () => {};
  if (def.unit) extra.push(h("span.unit", null, def.unit));
  if (def.level) {
    const span = h("span.unit");
    update = () => { const n = read(input.value) ?? 0; span.textContent = Number.isInteger(n) && n >= 0 ? `= ${ui("level")} ${n + 1}` : ""; };
    extra.push(span);
  }
  if (def.type === "color") {
    const hex = () => FORMATS.color(input.value) === true ? "#" + input.value.trim().slice(-6).toLowerCase() : "#ffffff";
    const picker = h("input", {
      type: "color", value: hex(), "aria-label": t(def.label),
      oninput() {
        const old = input.value.trim().replace(/^(#|0x)/i, "");
        input.value = "0x" + (old.length === 8 ? old.slice(0, 2) : "FF") + picker.value.slice(1).toUpperCase();
        edit(node.path, () => node.set(input.value));
      }
    });
    update = () => { picker.value = hex(); };
    extra.push(picker);
  }
  let preview = null;
  const kind = assetOf(def);
  if (kind) {
    preview = h("img.preview", { alt: "" });
    update = () => {
      const url = previewUrl(cleanPath(input.value));
      preview.hidden = !url;
      if (url) preview.src = url;
    };
    extra.push(h("button", { type: "button", "aria-label": `${ui("upload")}: ${label || t(def.label)}`, onclick: () => chooseFile(kind, async file => {
      const now = cleanPath(String(node.get() ?? ""));
      const path = await addAsset(file, { instead: files.has(now) ? now : null, keep: true });
      if (!path) return;
      edit(node.path, () => node.set(path), true);
      $(idOf(node.path))?.focus();
    }) }, ui("upload")));
  }
  update();
  return h("div.line", null, preview, input, extra);
}

function choice(def, node, { keep, label } = {}) {
  const v = node.get();
  const options = def.type === "bool" ? [[true, ui("yes")], [false, ui("no")]]
    : def.type === "int" ? Object.entries(def.choices).map(([k, l]) => [Number(k), t(l)])
    : S.enums[def.enum].map(k => [k, t(S.enumLabels[def.enum]?.[k]) || k]);
  if (v !== undefined && v !== null && !options.some(([k]) => k === v)) options.push([v, String(v)]);
  const select = h("select", {
    id: idOf(node.path), "aria-label": label,
    onchange() {
      const i = Number(select.value);
      const next = i < 0 ? (keep ? null : undefined) : options[i][0];
      // The kind of recipe or container decides which other fields exist.
      const decides = ctxDecides(node.path);
      edit(node.path, () => { node.set(next); if (decides) dropOtherVariants(node.parent); }, decides);
      if (decides) $(idOf(node.path))?.focus();
    }
  }, h("option", { value: "-1" }, def.required ? ui("choose") : defaultText(def) || "—"),
     options.map(([, l], i) => h("option", { value: String(i) }, l)));
  select.value = String(options.findIndex(([k]) => k === v));
  return h("div.line", null, select);
}

const ctxDecides = path => path !== "/type" && path.endsWith("/type");

/** After changing a recipe's type, removes what only other types use. */
function dropOtherVariants(node) {
  const recipe = node.get();
  if (node.path === "/container" || !isObj(recipe)) return;
  const all = struct("RecipeData");
  const wanted = has(all.variants, recipe.type) ? all.variants[recipe.type] : null;
  if (!wanted) return;
  for (const k of Object.keys(recipe)) if (has(all.fields, k) && !wanted.includes(k)) delete recipe[k];
  if (recipe.type === "passthrough" && !recipe.json) recipe.json = { type: "" };
}

function rawEditor(node) {
  const draft = drafts.get(node.path);
  const v = node.get();
  const area = h("textarea", {
    id: idOf(node.path), spellcheck: false, value: draft ?? (v === undefined ? "" : JSON.stringify(v, null, 2)),
    oninput() {
      if (!area.value.trim()) { drafts.delete(node.path); edit(node.path, () => node.set(undefined)); return; }
      try {
        const { value } = parseJson(area.value);
        drafts.delete(node.path);
        edit(node.path, () => node.set(value));
      } catch (e) {
        drafts.set(node.path, area.value);
        refresh();
      }
    }
  });
  area.rows = Math.min(18, Math.max(3, area.value.split("\n").length + 1));
  return area;
}

// ── The crafting grid ───────────────────────────────────────────────────────
// Shows "pattern" and "key" together. The letters are the editor's business:
// the user picks an ingredient and clicks the squares it goes in.

const LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
const grids = new Map();     // document and path → { text, cells }: where a small pattern was drawn
const brushes = new Map();   // document and path → the letter being placed

const gridFits = r => isObj(r) && (r.key === undefined || isObj(r.key)) && (r.pattern === undefined
  || Array.isArray(r.pattern) && r.pattern.length <= 3 && r.pattern.every(x => typeof x === "string" && x.length <= 3));

/** The pattern without the empty rows and columns around it. */
function patternOf(cells) {
  const used = [...cells.keys()].filter(i => cells[i] !== " ");
  if (!used.length) return undefined;
  const xs = used.map(i => i % 3), ys = used.map(i => Math.floor(i / 3));
  const left = Math.min(...xs), right = Math.max(...xs), top = Math.min(...ys), bottom = Math.max(...ys);
  return [0, 1, 2].slice(top, bottom + 1).map(y => cells.slice(y * 3 + left, y * 3 + right + 1).join(""));
}

/** "minecraft:gold_block" → "gold block" */
const shortName = id => String(id ?? "").replace(/^#?([^:]*:)?/, "").replaceAll("_", " ");

function craftingGrid(def, node, active, st, ctx) {
  const pattern = child(node, "pattern", active), key = child(node, "key", active);
  const place = current + node.path;
  const keyNow = () => key.get() || {};
  const symbols = Object.keys(keyNow());
  const text = JSON.stringify(pattern.get());
  const drawn = grids.get(place);
  const cells = drawn && drawn.text === text ? drawn.cells
    : [0, 1, 2].flatMap(y => [...(pattern.get()?.[y] ?? "").padEnd(3)]);
  let brush = symbols.includes(brushes.get(place)) ? brushes.get(place) : symbols[0];

  const draw = () => {
    const p = patternOf(cells);
    pattern.set(p);
    grids.set(place, { text: JSON.stringify(p), cells });
  };
  const addIngredient = i => {
    const letter = [...LETTERS].find(c => !has(keyNow(), c) && !cells.includes(c));
    edit(key.path, () => {
      key.set({ ...keyNow(), [letter]: "" });
      if (i !== undefined) { cells[i] = letter; draw(); }
      brushes.set(place, letter);
    }, true);
    $(idOf(`${key.path}/${letter}`))?.focus();
  };

  const squares = cells.map((_, i) => h("button.slot", { type: "button", onclick() {
    if (brush === undefined) return addIngredient(i);
    lastEdit.path = null; // each square is an undo step of its own
    edit(pattern.path, () => { cells[i] = cells[i] === brush ? " " : brush; draw(); });
    paint();
  } }));
  const pickers = symbols.map(c => h("button.slot", { type: "button", onclick() { choose(c); } }, c));
  const choose = c => { brush = c; brushes.set(place, c); paint(); };
  const color = (el, c) => {
    el.classList.toggle("on", c !== " ");
    el.classList.toggle("bad", c !== " " && !symbols.includes(c));
    el.style.setProperty("--hue", 40 + symbols.indexOf(c) * 137 % 360);
  };
  function paint() {
    squares.forEach((el, i) => {
      const c = cells[i], name = c === " " ? "" : shortName(keyNow()[c]) || c;
      el.textContent = name;
      el.title = c === " " ? "" : keyNow()[c] || c;
      el.setAttribute("aria-label", `${T("Row")} ${Math.floor(i / 3) + 1}, ${T("Column")} ${i % 3 + 1}: ${name || ui("emptySlot")}`);
      color(el, c);
    });
    pickers.forEach((el, i) => {
      color(el, symbols[i]);
      el.setAttribute("aria-pressed", String(symbols[i] === brush));
      el.setAttribute("aria-label", `${T("Place")}: ${shortName(keyNow()[symbols[i]]) || symbols[i]}`);
    });
  }

  const of = expand(st.fields.key.of);
  const lines = symbols.map((c, i) => {
    const n = child(key, c);
    const line = control(of, n, ctx, { keep: true, label: `${T("Ingredient")} ${c}` });
    line.addEventListener("input", paint);
    line.addEventListener("focusin", e => { if (e.target.tagName === "INPUT") choose(c); });
    const drop = h("button.x", { type: "button", "aria-label": `${ui("remove")}: ${c}`, title: ui("remove"),
      onclick: () => edit(n.path, () => {
        drafts.clear();
        cells.forEach((x, j) => { if (x === c) cells[j] = " "; });
        n.set(undefined);
        draw();
      }, true) }, "×");
    const msg = h("div");
    let el;
    if (line.tagName === "TEXTAREA") el = h("div.ingredient", null, h("div.line", null, pickers[i], drop), line, msg);
    else { line.prepend(pickers[i]); line.append(drop); el = h("div.ingredient", null, line, msg); }
    rows.set(n.path, { el, msg });
    return el;
  });
  const msg = h("div");
  const el = h("div.row.wide", null,
    h("div.name", null, h("b", null, t(def.label)), h("code", null, "pattern, key"), h("p.help", null, t(def.help))),
    h("div.control", null,
      h("div.crafting", null,
        h("div.grid", { role: "group", "aria-label": t(def.label) }, squares),
        h("div.ingredients", null, lines,
          h("button", { type: "button", disabled: symbols.length >= 9, onclick: () => addIngredient() }, ui("addIngredient")))),
      msg));
  rows.set(pattern.path, { el, msg });
  rows.set(key.path, { el, msg });
  paint();
  return el;
}

/** One field: its name, help and control, and room for its problems. */
function row(key, def, node, ctx) {
  def = expand(def);
  const block = isBlock(def);
  const msg = h("div");
  const label = def.label ? t(def.label) : t(S.textureKeys[key]) || key;
  const optional = def.optional && node.get() === undefined;
  const el = h(block ? "div.row.wide" : "div.row", null,
    h("div.name", null,
      block && def.type !== "json" ? h("b", null, label) : h("label", { htmlFor: idOf(node.path) }, label),
      h("code", null, key),
      def.help ? h("p.help", null, t(def.help)) : null),
    h("div.control", null,
      optional ? h("button", { type: "button", onclick: () => edit(node.path, () => node.set(newValue(def, ctx)), true) }, ui("add"))
        : [control(def, node, ctx), def.optional ? removeButton(node, label) : null],
      msg));
  rows.set(node.path, { el, msg });
  return el;
}

const removeButton = (node, label) => h("button.link", {
  type: "button", onclick: () => edit(node.path, () => { drafts.delete(node.path); node.set(undefined); }, true)
}, `${ui("remove")}: ${label}`);

function structRows(st, node, ctx) {
  const value = node.get() || {};
  const active = activeFields(st, value, ctx);
  // The crafting grid stands for two fields.
  const grid = active.includes("pattern") && gridFits(node.get());
  const make = k => {
    if (grid && k === "pattern") return craftingGrid(st.fields[k], node, active, st, ctx);
    const n = child(node, k, active);
    const d = st.fields[k];
    n.prune = isBlock(d) && !d.optional && !d.required && d.type !== "json";
    return row(k, d, n, ctx);
  };
  const main = active.filter(k => !st.fields[k].advanced && !st.fields[k].fixed && !(grid && k === "key")).map(make);
  const advanced = active.filter(k => st.fields[k].advanced);
  if (advanced.length) main.push(more(node.path + "?more", ui("more"), advanced.some(k => value[k] !== undefined), advanced.map(make)));
  main.push(...extras(node, Object.keys(value).filter(k => !active.includes(k))));
  return main;
}

function more(path, title, open, kids) {
  return h("details", {
    open: open || opened.has(path),
    ontoggle(e) { if (e.target.open) opened.add(path); else opened.delete(path); }
  }, h("summary", null, title), kids);
}

/** Whatever the form has no control for, as raw JSON. */
function extras(node, keys) {
  return keys.map(k => {
    const n = child(node, k);
    const msg = h("div");
    const el = h("div.row", null,
      h("div.name", null, h("label", { htmlFor: idOf(n.path) }, k)),
      h("div.control", null, rawEditor(n), msg, removeButton(n, k)));
    rows.set(n.path, { el, msg });
    return el;
  });
}

function objectFields(def, node, ctx) {
  if (def.shorthand) node = shorthandNode(node, def.shorthand);
  return h("div", null, structRows(struct(def.struct), node, { ...ctx, isRoot: false }));
}

function refFields(node, ctx) {
  const keys = textureKeys(ctx);
  const make = k => row(k, { type: "string", asset: ".png" }, child(node, k, keys), ctx);
  // Bows and crossbows have many optional frames: they start folded.
  const frame = k => /_(pulling_\d|arrow|firework)$/.test(k);
  const value = node.get() || {};
  const frames = keys.filter(frame);
  return h("div.sub", null,
    keys.filter(k => !frame(k)).map(make),
    frames.length ? more(node.path + "?frames", ui("frames"), frames.some(k => value[k]), frames.map(make)) : null,
    extras(node, Object.keys(value).filter(k => !keys.includes(k))));
}

function keyedFields(def, node, ctx) {
  const keys = keysOf(def, ctx);
  const value = node.get() || {};
  const order = Object.keys(keys);
  const inner = { ...ctx, isRoot: false };
  const rest = extras(node, Object.keys(value).filter(k => !has(keys, k)));
  if (def.inline) {
    return h("div", null, order.map(k => row(k, { ...def.of, label: keys[k] }, child(node, k, order), { ...inner, key: k })), rest);
  }
  return h("div", null, order.map(k => {
    const n = child(node, k, order);
    const label = t(keys[k]);
    if (value[k] === undefined) {
      return h("div.sub.off", null, h("div.head", null, h("span.title", null, label),
        h("button", { type: "button", "aria-label": `${ui("add")}: ${label}`, onclick() {
          const field = node.path.slice(1);
          const start = ctx.type.starter[field]?.[k];
          const fresh = start ? clone(start) : def.of.type === "list" && !def.of.oneOrMany ? [newValue(def.of.of, ctx)] : newValue(def.of, ctx);
          edit(n.path, () => n.set(fresh), true);
        } }, ui("add"))));
    }
    const msg = h("div");
    const el = h("div.sub", null,
      h("div.head", null, h("span.title", null, label, " ", h("code", null, k)),
        h("button.link", { type: "button", "aria-label": `${ui("remove")}: ${label}`, onclick: () => edit(n.path, () => { drafts.clear(); n.set(undefined); }, true) }, ui("remove"))),
      msg, control(def.of, n, { ...inner, key: k }));
    rows.set(n.path, { el, msg });
    return el;
  }), rest);
}

function mapFields(def, node, ctx) {
  const value = node.get() || {};
  const of = expand(def.of);
  const block = isBlock(of);
  const languages = def.keyFormat === "language";
  const inner = { ...ctx, isRoot: false };
  const entries = Object.keys(value).map((k, i) => {
    const n = child(node, k);
    const msg = h("div");
    const key = h("input.key", {
      id: idOf(`${node.path}?key${i}`), type: "text", value: k, spellcheck: false, autocomplete: "off", "aria-label": ui("key"),
      placeholder: def.keyExample || "",
      onchange() {
        const next = key.value;
        const now = node.get();
        if (next === k) return;
        if (has(now, next)) {
          key.value = k;
          toast(T("There is already one called {0}.", next));
          return;
        }
        edit(n.path, () => {
          drafts.clear();
          node.set(Object.fromEntries(Object.entries(now).map(([a, b]) => [a === k ? next : a, b])));
        }, true);
      }
    });
    if (def.keyFormat === "symbol") key.classList.add("short");
    suggest(key, keyDef(def));
    const drop = h("button.x", { type: "button", "aria-label": `${ui("remove")}: ${k}`, title: ui("remove"),
      onclick: () => edit(n.path, () => { drafts.clear(); node.prune = !def.required; n.set(undefined); }, true) }, "×");
    let el;
    if (block) {
      el = h("div.sub", null, h("div.head", null, key, h("span.title"), drop), msg, control(of, n, inner));
    } else {
      const line = control(of, n, inner, { keep: true, label: `${ui("value")}: ${k}` });
      if (line.tagName === "TEXTAREA") el = h("div", null, h("div.line", null, key, drop), line, msg);
      else { line.prepend(key); line.append(drop); el = h("div", null, line, msg); }
      el.style.marginBottom = "6px";
    }
    rows.set(n.path, { el, msg });
    return el;
  });
  const add = h("button", { type: "button", disabled: has(value, ""), onclick() {
    const next = languages ? S.suggestions.language.find(x => !has(value, x)) || "" : "";
    const i = Object.keys(value).length;
    edit(node.path, () => {
      const o = isObj(node.get()) ? node.get() : {};
      o[next] = newValue(of, ctx);
      node.set(o);
    }, true);
    $(languages && !block ? idOf(`${node.path}/${next}`) : idOf(`${node.path}?key${i}`))?.focus();
  } }, languages ? ui("addLanguage") : ui("add"));
  return h("div", null, entries, add);
}

function listFields(def, node, ctx) {
  const list = listNode(node);
  const of = expand(def.of);
  const items = list.get();
  const inner = { ...ctx, isRoot: false };
  const block = isBlock(of);
  const kids = items.map((_, i) => {
    const n = itemNode(node, i);
    const msg = h("div");
    const drop = h("button.x", { type: "button", "aria-label": `${ui("remove")} ${i + 1}`, title: ui("remove"),
      onclick: () => edit(n.path, () => { drafts.clear(); list.set(list.get().filter((_, j) => j !== i), def.oneOrMany); }, true) }, "×");
    let el;
    if (block) {
      el = h("div.sub", null, h("div.head", null, h("span.title", null, `${i + 1}`), drop), msg, control(of, n, inner));
    } else {
      const line = control(of, n, inner, { keep: true, label: `${t(def.label)} ${i + 1}` });
      if (line.tagName !== "TEXTAREA") line.append(drop);
      el = h("div", null, line, line.tagName === "TEXTAREA" ? drop : null, msg);
      el.style.marginBottom = "6px";
    }
    rows.set(n.path, { el, msg });
    return el;
  });
  const add = () => {
    edit(node.path, () => list.set([...list.get(), newValue(of, ctx)], def.oneOrMany), true);
    rows.get(`${node.path}/${items.length}`)?.el.querySelector("input, select, textarea")?.focus();
  };
  return h("div", null, kids, h("button", { type: "button", onclick: add }, ui("add")));
}

// ── The page ────────────────────────────────────────────────────────────────

function render() {
  const scroll = window.scrollY;
  document.documentElement.lang = lang;
  $("lang").value = lang;
  $("t-editor").textContent = ui("editor");
  $("new").textContent = ui("new");
  $("open").textContent = ui("open");
  $("docs").textContent = ui("docs");
  $("translate").textContent = ui("translate");
  $("translate").href = "https://github.com/ArrivedBog593/CustomGear/blob/HEAD/editor/README.md#translating-the-editor";
  $("docs").href = `${DOCS_URL}${lang === "es" ? "es" : "en"}/index.md`;
  rows.clear();
  const d = doc();
  if (!d && !(screen === "pack" && files.size)) screen = "new";
  const wide = screen !== "doc";
  document.querySelector("main").classList.toggle("picking", wide);
  $("side").hidden = wide;
  $("form").replaceChildren(...(screen === "new" ? picker() : screen === "pack" ? packScreen() : form(d)));
  refresh();
  window.scrollTo(0, scroll);
}

function picker() {
  return [
    h("div.bar", null, h("h2", null, ui("pickTitle")),
      docs.length ? h("button", { type: "button", onclick() { screen = "doc"; render(); } }, ui("back")) : null),
    ...Object.entries(S.families).map(([family, name]) => h("div.card", null, h("h3", null, t(name)),
      h("div.types", null, Object.entries(S.types).filter(([, x]) => x.family === family).map(([k, x]) =>
        h("button", { type: "button", onclick: () => addDoc(clone(x.starter)) }, h("b", null, t(x.label)), h("code", null, k)))))),
    h("div.drop", null, h("p", null, ui("openTitle")),
      h("button", { type: "button", onclick: () => $("files").click() }, ui("open")))
  ];
}

function form(d) {
  const type = typeOf(d.data);
  const bar = h("div.bar", null,
    h("h2", null, type ? t(type.label) : fileName(d)),
    h("button", { type: "button", id: "undo", onclick: () => travel("past", "future") }, ui("undo")),
    h("button", { type: "button", id: "redo", onclick: () => travel("future", "past") }, ui("redo")));
  if (!type) return [bar, h("div.card", null, h("p", null, ui("unknownType")))];

  const node = rootNode();
  const st = struct(type.struct);
  const ctx = { root: d.data, type, isRoot: true };
  const active = activeFields(st, d.data, ctx);
  const cards = Object.entries(S.groups).map(([group, name]) => {
    const keys = active.filter(k => st.fields[k].group === group && !st.fields[k].fixed);
    if (!keys.length) return null;
    return h("div.card", null, h("h3", null, t(name)), keys.map(k => {
      const n = child(node, k, active);
      const def = st.fields[k];
      n.prune = isBlock(def) && !def.optional && !def.required;
      return row(k, def, n, { ...ctx });
    }));
  });
  const rest = Object.keys(d.data).filter(k => !active.includes(k));
  const msg = h("div");
  rows.set("", { el: bar, msg });
  return [bar, msg, ...cards.filter(Boolean),
    ...(rest.length ? [h("div.card", null, h("h3", null, ui("others")), h("p.help", null, ui("othersHelp")), extras(node, rest))] : [])];
}

/** What follows every change: problems, JSON, tabs, saving. */
function refresh() {
  const d = doc();
  if (d && screen === "doc") {
    const issues = issuesOf(d);
    for (const path of drafts.keys()) {
      issues.unshift({ path, level: "error", text: T("Not valid JSON yet: the previous value is still in use.") });
    }
    for (const { el, msg } of rows.values()) { msg.replaceChildren(); el.classList.remove("error"); }
    for (const issue of issues) {
      const r = rowFor(issue.path);
      r.msg.append(h(`p.msg.${issue.level}`, null, issue.text));
      if (issue.level === "error") r.el.classList.add("error");
    }
    if (asText === null || !$("text")) side(d, issues);
    if ($("undo")) { $("undo").disabled = !d.past.length; $("redo").disabled = !d.future.length; }
  }
  tabs();
  save();
}

function rowFor(path) {
  while (path && !rows.has(path)) path = path.slice(0, path.lastIndexOf("/"));
  return rows.get(path) || { el: document.createElement("div"), msg: document.createElement("div") };
}

function tabs() {
  const pack = h(screen === "pack" ? "div.on" : "div", null,
    h("button", { type: "button", "aria-current": screen === "pack" ? "page" : undefined, onclick: showPack },
      h("b", null, ui("pack")), h("small", null, packFile())));
  $("list").replaceChildren(...(docs.length || files.size ? [pack] : []), ...docs.map(d => {
    const type = typeOf(d.data);
    const bad = issuesOf(d).some(x => x.level === "error");
    const name = typeof d.data.id === "string" && d.data.id ? d.data.id : fileName(d);
    return h(d.uid === current && screen === "doc" ? "div.on" : "div", null,
      h("button", { type: "button", "aria-current": d.uid === current && screen === "doc" ? "page" : undefined, onclick: () => show(d.uid) },
        h(bad ? "b.bad" : "b", null, name), h("small", null, type ? t(type.label) : "JSON")),
      h("button.x", { type: "button", "aria-label": `${ui("close")}: ${name}`, title: ui("close"), onclick: () => closeDoc(d) }, "×"));
  }));
}

const sizeOf = bytes => bytes.length < 1024 ? `${bytes.length} B` : `${(bytes.length / 1024).toFixed(bytes.length < 10240 ? 1 : 0)} kB`;

function packScreen() {
  const used = usedPaths();
  const name = h("input", { id: "pack-name", type: "text", value: packName, placeholder: "my_pack", spellcheck: false, autocomplete: "off",
    oninput() { packName = name.value; tabs(); save(); } });
  const content = docs.map(d => {
    const type = typeOf(d.data);
    const found = issuesOf(d);
    const count = level => found.filter(x => x.level === level).length;
    return h("li", null, h("button.entry", { type: "button", onclick: () => show(d.uid) },
      h("b", null, typeof d.data.id === "string" && d.data.id ? d.data.id : fileName(d)),
      h("small", null, type ? t(type.label) : "JSON"), h("code", null, d.file || fileName(d)),
      ["error", "warning"].map(level => count(level) ? h(`span.count.${level}`, null, `${level === "error" ? T("Error") : T("Warning")}: ${count(level)}`) : null)));
  });
  const assets = [...files].sort(([a], [b]) => a < b ? -1 : 1).map(([path, bytes]) => {
    const url = previewUrl(path);
    const checked = /\.(png|geo\.json|animation\.json)$/i.test(path);
    return h("li.asset", null, h("div.thumb", null, url ? h("img", { src: url, alt: "" }) : null),
      h("div.about", null, h("code", null, path), h("small", null, sizeOf(bytes), checked && !used.has(path) ? ` · ${ui("unused")}` : "")),
      h("button.link", { type: "button", "aria-label": `${ui("replace")}: ${path}`, onclick: () => chooseFile(path.match(/\.[^./]*$/)?.[0] || "", async file => {
        if (await addAsset(file, { instead: path })) render();
      }) }, ui("replace")),
      h("button.x", { type: "button", "aria-label": `${ui("remove")}: ${path}`, title: ui("remove"), onclick() {
        setFile(path, null);
        render();
        toast(`${ui("removed")}: ${path}`, ui("undo"), () => { setFile(path, bytes); render(); });
      } }, "×"));
  });
  return [
    h("div.bar", null, h("h2", null, ui("pack")),
      h("button.main", { type: "button", onclick: downloadPack }, ui("downloadPack")),
      h("button", { type: "button", onclick: () => $("files").click() }, ui("addFiles")),
      h("button", { type: "button", async onclick() {
        if (await ask(ui("closeAllAsk"), [["yes", ui("closeAll")]])) { closeEverything(); render(); }
      } }, ui("closeAll"))),
    h("div.card", null, h("div.row", null,
      h("div.name", null, h("label", { htmlFor: "pack-name" }, ui("packName")), h("p.help", null, ui("packHelp"))),
      h("div.control", null, h("div.line", null, name, h("span.unit", null, ".zip"))))),
    h("div.card", null, h("h3", null, `${ui("packContent")} (${docs.length})`), h("ul.entries", null, content)),
    h("div.card", null, h("h3", null, `${ui("packFiles")} (${files.size})`), assets.length ? h("ul.entries", null, assets) : h("p.help", null, ui("noFiles")))
  ];
}

function closeDoc(d) {
  const i = docs.indexOf(d);
  docs.splice(i, 1);
  if (d.uid === current) { current = (docs[i] || docs[i - 1])?.uid ?? null; asText = null; drafts.clear(); }
  render();
  toast(`${ui("closed")}: ${fileName(d)}`, ui("undo"), () => { docs.splice(i, 0, d); show(d.uid); });
}

function side(d, issues) {
  const oldScroll = $("side").querySelector("pre")?.scrollTop || 0;
  if (asText !== null) {
    const error = h("p.msg.error");
    const area = h("textarea", { id: "text", spellcheck: false, value: asText, "aria-label": "JSON", oninput() { asText = area.value; error.textContent = ""; } });
    $("side").replaceChildren(
      h("div.bar", null,
        h("button.main", { type: "button", onclick() {
          try {
            const { value, comments } = parseJson(area.value);
            if (!isObj(value)) throw new Error(`JSON ${ui("notObject")}`);
            asText = null;
            drafts.clear();
            edit("", () => { d.data = value; }, true);
            if (comments) toast(ui("comments"));
          } catch (e) { error.textContent = e.message; }
        } }, ui("apply")),
        h("button", { type: "button", onclick() { asText = null; refresh(); } }, ui("cancel"))),
      error, area);
    return;
  }
  const text = format(d.data);
  const pre = h("pre", { tabIndex: 0, "aria-label": "JSON" });
  pre.append(...highlight(text));
  $("side").replaceChildren(
    h("div.bar", null,
      files.size ? h("button.main", { type: "button", onclick: downloadPack }, ui("downloadPack")) : null,
      h(files.size ? "button" : "button.main", { type: "button", onclick: () => download(d) }, `${ui("download")} ${fileName(d)}`),
      h("button", { type: "button", onclick: () => copy(format(d.data)) }, ui("copy")),
      h("button", { type: "button", onclick() { asText = format(d.data); refresh(); $("text")?.focus(); } }, ui("editText"))),
    problems(d, issues), pre);
  pre.scrollTop = oldScroll;
}

function problems(d, issues) {
  if (!typeOf(d.data)) return h("p.help", null, ui("unknownType"));
  if (!issues.length) return h("p.ok", null, ui("noProblems"));
  const sorted = [...issues].sort((a, b) => (a.level === "error" ? 0 : 1) - (b.level === "error" ? 0 : 1));
  return h("ul.problems", null, sorted.map(x => h("li", null, h("button", {
    type: "button", title: x.level === "error" ? ui("errors") : "",
    onclick() {
      const { el } = rowFor(x.path);
      for (let p = el.parentElement; p; p = p.parentElement) if (p.tagName === "DETAILS") p.open = true;
      el.scrollIntoView({ block: "center" });
      el.querySelector("input, select, textarea, button")?.focus({ preventScroll: true });
    }
  }, h("code", null, x.path.slice(1).replaceAll("/", " › ") || "JSON"),
     h(`span.count.${x.level}`, null, `${x.level === "error" ? T("Error") : T("Warning")}: `), x.text))));
}

/** Colored JSON, as text nodes and spans: a file's content is never markup. */
function highlight(text) {
  const out = [];
  let last = 0;
  for (const m of text.matchAll(/("(?:\\.|[^"\\])*")(\s*:)?|-?\d[\d.eE+-]*|true|false|null/g)) {
    out.push(text.slice(last, m.index));
    const s = m[1] || m[0];
    out.push(h(m[2] ? "span.k" : m[1] ? "span.s" : "span.n", null, s));
    last = m.index + s.length;
  }
  out.push(text.slice(last));
  return out;
}

function saveAs(blob, name) {
  const url = URL.createObjectURL(blob);
  h("a", { href: url, download: name }).click();
  setTimeout(() => URL.revokeObjectURL(url), 10000);
}

function download(d) {
  saveAs(new Blob([textOf(d)], { type: "application/json" }), fileName(d));
  toast(`${ui("where")} .minecraft/customgear/`);
}

async function copy(text) {
  try { await navigator.clipboard.writeText(text); toast(ui("copied")); } catch { toast(ui("copyFailed")); }
}

let toastTimer;
function toast(text, action, onclick) {
  clearTimeout(toastTimer);
  const hide = () => { $("toast").hidden = true; };
  $("toast").replaceChildren(h("span", null, text), ...(action ? [h("button.link", { type: "button", onclick() { hide(); onclick(); } }, action)] : []));
  $("toast").hidden = false;
  toastTimer = setTimeout(hide, 7000);
}

// ── Start ───────────────────────────────────────────────────────────────────

$("new").onclick = () => { screen = "new"; render(); window.scrollTo(0, 0); };
$("open").onclick = () => $("files").click();
$("files").onchange = e => { openFiles([...e.target.files]); e.target.value = ""; };
$("lang").append(...Object.entries(LANGUAGES).map(([code, name]) => h("option", { value: code }, name)));
$("lang").onchange = e => chooseLanguage(e.target.value);
document.addEventListener("dragover", e => { if (e.dataTransfer?.types.includes("Files")) { e.preventDefault(); document.body.classList.add("dragging"); } });
document.addEventListener("dragleave", e => { if (!e.relatedTarget) document.body.classList.remove("dragging"); });
document.addEventListener("drop", e => {
  document.body.classList.remove("dragging");
  if (!e.dataTransfer?.files.length) return;
  e.preventDefault();
  openFiles([...e.dataTransfer.files]);
});
document.addEventListener("keydown", e => {
  // Inside a text box, Ctrl+Z is the browser's own.
  if (!(e.ctrlKey || e.metaKey) || /^(INPUT|TEXTAREA)$/.test(e.target.tagName)) return;
  const key = e.key.toLowerCase();
  if (key === "z" || key === "y") { e.preventDefault(); if (key === "y" || e.shiftKey) travel("future", "past"); else travel("past", "future"); }
});

wantedLanguage = browserLanguage();
load();
chooseLanguage(wantedLanguage);
loadFiles();
window.CG_EDITOR = { files, packEntries, addAsset, docs: () => docs, S, struct, check, format, parseJson, addDoc, openFiles, current: () => doc(), render };
})();
