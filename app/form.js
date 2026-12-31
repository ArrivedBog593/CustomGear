// The form: a control for each kind of field, and the rows they go in.

import { $, chooseFile, h, toast } from "./dom.js";
import { child, edit, itemNode, listNode, shorthandNode } from "./edit.js";
import { t } from "./i18n.js";
import { craftingGrid, gridFits } from "./crafting-grid.js";
import { addAsset, files, previewUrl } from "./pack-files.js";
import { refresh } from "./page.js";
import { drafts } from "./state.js";
import { suggest } from "./suggest.js";
import { choiceText, defaultTextOf, helpOf, labelOf, textOr } from "./texts.js";
import { activeFields, expand, keyDef, keySetOf, keysOf, newValue, struct, textureKeys } from "../src/fields.js";
import { FORMATS } from "../src/formats.js";
import { parseJson } from "../src/json.js";
import S from "../src/schema.js";
import { cleanPath, clone, has, isObj } from "../src/util.js";

export const rows = new Map();      // path → the row that shows its problems
const opened = new Set();    // paths of the open "more options"
export const idOf = path => "f" + path.replace(/[^a-zA-Z0-9_/-]/g, c => "." + c.charCodeAt(0));

function defaultText(def) {
  const own = defaultTextOf(def);
  if (own) return t("form.default", { value: own });
  if (def.default === undefined) return "";
  return t("form.default", { value: typeof def.default === "boolean" ? t(def.default ? "form.yes" : "form.no") : def.default });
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

export const isBlock = def => ["object", "keyed", "map", "list", "refs", "json"].includes(def.type);

export function control(def, node, ctx, opts = {}) {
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
export const assetOf = def => def.asset || { texture: ".png", layer: ".png", file: def.example?.match(/\.[^/]*$/)?.[0] }[def.format] || null;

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
    placeholder: defaultText(def) || (def.example ? t("form.example", { value: def.example }) : ""),
    inputMode: number ? "decimal" : undefined, "aria-label": label,
    autocomplete: "off", spellcheck: false,
    oninput() { edit(node.path, () => node.set(read(input.value))); update(); }
  });
  suggest(input, def);
  let update = () => {};
  if (def.unit) extra.push(h("span.unit", null, def.unit));
  if (def.level) {
    const span = h("span.unit");
    update = () => { const n = read(input.value) ?? 0; span.textContent = Number.isInteger(n) && n >= 0 ? t("form.level", { number: n + 1 }) : ""; };
    extra.push(span);
  }
  if (def.type === "color") {
    const hex = () => FORMATS.color(input.value) === true ? "#" + input.value.trim().slice(-6).toLowerCase() : "#ffffff";
    const picker = h("input", {
      type: "color", value: hex(), "aria-label": labelOf(def),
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
    extra.push(h("button", { type: "button", "aria-label": t("action.uploadNamed", { name: label || labelOf(def) }), onclick: () => chooseFile(kind, async file => {
      const now = cleanPath(String(node.get() ?? ""));
      const path = await addAsset(file, { instead: files.has(now) ? now : null, keep: true });
      if (!path) return;
      edit(node.path, () => node.set(path), true);
      $(idOf(node.path))?.focus();
    }) }, t("action.upload")));
  }
  update();
  return h("div.line", null, preview, input, extra);
}

function choice(def, node, { keep, label } = {}) {
  const v = node.get();
  const options = def.type === "bool" ? [[true, t("form.yes")], [false, t("form.no")]]
    : def.type === "int" ? def.choices.map(k => [k, choiceText(def, k)])
    : S.enums[def.enum].map(k => [k, textOr(`enum.${def.enum}.${k}`, k)]);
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
  }, h("option", { value: "-1" }, def.required ? t("form.choose") : defaultText(def) || "—"),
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

export function rawEditor(node) {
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

/** One field: its name, help and control, and room for its problems. */
export function row(key, def, node, ctx) {
  def = expand(def);
  const block = isBlock(def);
  const msg = h("div");
  const label = labelOf(def) || key;
  const optional = def.optional && node.get() === undefined;
  const el = h(block ? "div.row.wide" : "div.row", null,
    h("div.name", null,
      block && def.type !== "json" ? h("b", null, label) : h("label", { htmlFor: idOf(node.path) }, label),
      h("code", null, key),
      helpOf(def) ? h("p.help", null, helpOf(def)) : null),
    h("div.control", null,
      optional ? h("button", { type: "button", onclick: () => edit(node.path, () => node.set(newValue(def, ctx)), true) }, t("action.add"))
        : [control(def, node, ctx), def.optional ? removeButton(node, label) : null],
      msg));
  rows.set(node.path, { el, msg });
  return el;
}

const removeButton = (node, label) => h("button.link", {
  type: "button", onclick: () => edit(node.path, () => { drafts.delete(node.path); node.set(undefined); }, true)
}, t("action.removeNamed", { name: label }));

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
  if (advanced.length) main.push(more(node.path + "?more", t("form.more"), advanced.some(k => value[k] !== undefined), advanced.map(make)));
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
export function extras(node, keys) {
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
  const make = k => row(k, { type: "string", asset: ".png", label: textOr(`texture.${k}`, k) }, child(node, k, keys), ctx);
  // Bows and crossbows have many optional frames: they start folded.
  const frame = k => /_(pulling_\d|arrow|firework)$/.test(k);
  const value = node.get() || {};
  const frames = keys.filter(frame);
  return h("div.sub", null,
    keys.filter(k => !frame(k)).map(make),
    frames.length ? more(node.path + "?frames", t("form.frames"), frames.some(k => value[k]), frames.map(make)) : null,
    extras(node, Object.keys(value).filter(k => !keys.includes(k))));
}

function keyedFields(def, node, ctx) {
  const keys = keysOf(def, ctx);
  const value = node.get() || {};
  const labelFor = k => t(`keySet.${keySetOf(def, ctx)}.${k}`);
  const inner = { ...ctx, isRoot: false };
  const rest = extras(node, Object.keys(value).filter(k => !keys.includes(k)));
  if (def.inline) {
    return h("div", null, keys.map(k => row(k, { ...def.of, label: labelFor(k) }, child(node, k, keys), { ...inner, key: k })), rest);
  }
  return h("div", null, keys.map(k => {
    const n = child(node, k, keys);
    const label = labelFor(k);
    if (value[k] === undefined) {
      return h("div.sub.off", null, h("div.head", null, h("span.title", null, label),
        h("button", { type: "button", "aria-label": t("action.addNamed", { name: label }), onclick() {
          const field = node.path.slice(1);
          const start = ctx.type.starter[field]?.[k];
          const fresh = start ? clone(start) : def.of.type === "list" && !def.of.oneOrMany ? [newValue(def.of.of, ctx)] : newValue(def.of, ctx);
          edit(n.path, () => n.set(fresh), true);
        } }, t("action.add"))));
    }
    const msg = h("div");
    const el = h("div.sub", null,
      h("div.head", null, h("span.title", null, label, " ", h("code", null, k)),
        h("button.link", { type: "button", "aria-label": t("action.removeNamed", { name: label }), onclick: () => edit(n.path, () => { drafts.clear(); n.set(undefined); }, true) }, t("action.remove"))),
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
      id: idOf(`${node.path}?key${i}`), type: "text", value: k, spellcheck: false, autocomplete: "off", "aria-label": t("form.key"),
      placeholder: def.keyExample || "",
      onchange() {
        const next = key.value;
        const now = node.get();
        if (next === k) return;
        if (has(now, next)) {
          key.value = k;
          toast(t("form.keyTaken", { name: next }));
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
    const drop = h("button.x", { type: "button", "aria-label": t("action.removeNamed", { name: k }), title: t("action.remove"),
      onclick: () => edit(n.path, () => { drafts.clear(); node.prune = !def.required; n.set(undefined); }, true) }, "×");
    let el;
    if (block) {
      el = h("div.sub", null, h("div.head", null, key, h("span.title"), drop), msg, control(of, n, inner));
    } else {
      const line = control(of, n, inner, { keep: true, label: t("form.valueOf", { name: k }) });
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
  } }, languages ? t("form.addLanguage") : t("action.add"));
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
    const drop = h("button.x", { type: "button", "aria-label": t("action.removeNamed", { name: i + 1 }), title: t("action.remove"),
      onclick: () => edit(n.path, () => { drafts.clear(); list.set(list.get().filter((_, j) => j !== i), def.oneOrMany); }, true) }, "×");
    let el;
    if (block) {
      el = h("div.sub", null, h("div.head", null, h("span.title", null, `${i + 1}`), drop), msg, control(of, n, inner));
    } else {
      const line = control(of, n, inner, { keep: true, label: `${labelOf(def)} ${i + 1}` });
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
  return h("div", null, kids, h("button", { type: "button", onclick: add }, t("action.add")));
}
